package com.callbackdev.thatsthenumber.feature.lattice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeRefusal
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Milestone
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Where a keyboard's arrow moves the cell chosen. */
enum class Step { LEFT, UP, RIGHT, DOWN }

/**
 * One grid of the Lattice on screen (PLANNING.md §4.11, §7.28): each touch made into a move, asked of
 * the engine and saved as it is made, one after the other. The game is the database's: taken up from
 * its moves, wherever it was left.
 *
 * The hand is in [SavedStateHandle]: the cell chosen, whether the notes are on, the question asked, and
 * whether the help or a check has spoken since the last move, which the game does not keep. Found
 * again, what it said costs nothing more. The milestones the grid reached are there too, for its end card.
 */
@HiltViewModel(assistedFactory = LatticeViewModel.Factory::class)
class LatticeViewModel @AssistedInject constructor(
    @Assisted private val gameId: Long,
    private val savedState: SavedStateHandle,
    private val lattices: LatticeRepository,
    settings: SettingsRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long): LatticeViewModel
    }

    /** The game and the hand together, so that a move and what is said of it are drawn at once. */
    private val table = MutableStateFlow(
        Table(
            chosen = savedState[CHOSEN],
            notesOn = savedState[NOTES] ?: false,
            asking = savedState[ASKING] ?: false,
        ),
    )
    private val writer = MutableStateFlow<LatticeNotes?>(null)
    private val gone = MutableStateFlow(false)
    private val nextGame = MutableStateFlow<Long?>(null)
    private var opening = false
    private val saving = Mutex()
    private var moments = 0

    /** The milestones the grid reached as it was solved here (PLANNING.md §7.29), said on its end card. */
    private val reached = MutableStateFlow(
        savedState.get<ArrayList<String>>(MILESTONES).orEmpty().mapNotNull { name ->
            Milestone.entries.firstOrNull { it.name == name }
        },
    )

    /** The grids of the ladder solved: what comes after this one is read from them. */
    private val solved = lattices.observeLadder().map { ladder ->
        ladder.filter { it.solved }.map { LatticeSpot(it.number, it.level, it.place) }.toSet()
    }.distinctUntilChanged()

    /** The page; null until the game, who writes its notes and the ladder are read. */
    val state: StateFlow<LatticeUiState?> = combine(table, writer, reached, solved) {
            table,
            writer,
            reached,
            solved,
        ->
        if (table.game == null || writer == null) return@combine null
        LatticeUiState.of(
            game = table.game,
            practice = table.practice,
            chosen = table.chosen,
            notesOn = table.notesOn,
            writer = writer,
            answer = table.answer,
            moment = table.moment,
            asking = table.asking,
            milestones = reached,
            next = if (table.game.status.finished) LatticeLadder.next(table.game.spot, solved) else null,
            due = table.due,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    /** The grid opened from this one's end, once it is: the page gives it this one's place. */
    val next: StateFlow<Long?> = nextGame.asStateFlow()

    init {
        viewModelScope.launch {
            settings.settings.map { it.latticeNotes }.distinctUntilChanged().collect { writer.value = it }
        }
        viewModelScope.launch {
            val saved = lattices.load(gameId)
            if (saved == null) {
                gone.value = true
                return@launch
            }
            val game = saved.state
            // Told again from the same moves, which tell the same; the helps are the game's own count.
            val spoken = savedState.get<Int>(HINTED) == game.moves.size && !game.status.finished
            val hint = if (spoken) Lattice.help(game).hint else null
            // Read once, as the page opens: a first grid says its lines to its end (PLANNING.md §4.17).
            val practice = saved.practice > 0
            val due = if (practice) LatticeLinesDue.NONE else lattices.linesDue()
            table.value = table.value.copy(game = game.copy(hint = hint), practice = practice, due = due)
        }
    }

    /** A touch on a cell, a given one too: it is the one chosen. */
    fun choose(cell: Int) = choose(cell, stepped = false)

    private fun choose(cell: Int, stepped: Boolean) {
        val game = playable() ?: return
        if (cell !in game.numbers.indices) return
        turn(LatticeMoment.What.Chosen(cell, stepped)) { it.copy(chosen = cell) }
    }

    /** A keyboard's arrow: the cell beside the one chosen, which stays where the grid ends; the first with none. */
    fun step(step: Step) {
        val game = playable() ?: return
        val frame = Lattices.of(game.grid)
        val at = table.value.chosen ?: return choose(0, stepped = true)
        val last = frame.side - 1
        val row = frame.row(at) + if (step == Step.DOWN) {
            1
        } else if (step == Step.UP) {
            -1
        } else {
            0
        }
        val column = frame.column(at) + if (step == Step.RIGHT) {
            1
        } else if (step == Step.LEFT) {
            -1
        } else {
            0
        }
        if (row in 0..last && column in 0..last) choose(row * frame.side + column, stepped = true)
    }

    /** A key: the number set in the cell chosen; with the notes on, a note, or one of the app's struck. */
    fun touch(divisor: Int) {
        val game = playable() ?: return
        val writer = writer.value ?: return
        val cell = table.value.chosen ?: return answer(LatticeSaying.ChooseFirst)
        val move = when {
            !table.value.notesOn -> LatticeMove.Put(cell, divisor)
            writer == LatticeNotes.HAND -> LatticeMove.Note(cell, divisor)
            else -> LatticeMove.Strike(cell, divisor)
        }
        play(game, move)
    }

    /** "Clear": the number of the cell chosen, or its notes. */
    fun clear() {
        val game = playable() ?: return
        val cell = table.value.chosen ?: return answer(LatticeSaying.ChooseFirst)
        play(game, LatticeMove.Clear(cell))
    }

    /** "Notes": what the keys write from now on. */
    fun toggleNotes() {
        if (playable() == null) return
        turn(null) { it.copy(notesOn = !it.notesOn) }
    }

    /**
     * "Help" (PLANNING.md §4.11): where the next number is and why, its cell chosen; the numbers that are
     * wrong before that. Touched again while it says a number, "Set it": the number is set.
     */
    fun help() {
        val game = playable() ?: return
        val spoken = table.value
        val hint = game.hint as? LatticeHint.Next
        if (hint != null && spoken.chosen == hint.cell && spoken.answer == null) {
            play(game, LatticeMove.Put(hint.cell, hint.divisor))
            return
        }
        told(Lattice.help(game))
    }

    /** "Check": the numbers that are wrong, marked; or that all is right so far. */
    fun check() {
        val game = playable() ?: return
        val checked = Lattice.check(game)
        if (checked.hint is LatticeHint.Wrong) told(checked) else answer(LatticeSaying.RightSoFar, refused = false)
    }

    /** "Undo": the last move taken back, whichever it was. */
    fun undo() {
        val game = playable() ?: return
        val last = game.moves.lastOrNull() ?: return answer(LatticeSaying.NothingToUndo)
        moved(Lattice.undo(game), LatticeMoment.What.Undone(last))
    }

    /** "Start again": asked about first, over a grid with a move. */
    fun askToStartAgain() {
        val game = playable() ?: return
        if (game.moves.isNotEmpty()) turn(null) { it.copy(asking = true) }
    }

    /** "Keep playing": the question goes, and the grid is played where it was. */
    fun keep() = turn(null) { it.copy(asking = false) }

    /** The question's yes: every move taken back, the helps still counted. */
    fun startAgain() {
        val game = table.value.game ?: return
        if (!table.value.asking) return
        turn(LatticeMoment.What.StartedAgain) { it.copy(asking = false, game = Lattice.startAgain(game)) }
    }

    /** "Next: grid 8" (PLANNING.md §7.29): the first not solved after this one, begun or taken up. */
    fun playNext() {
        val next = state.value?.next ?: return
        open { lattices.grid(next.number, next.level, next.place) }
    }

    /** "Play it again, as practice": this grid from its start, counting nowhere. */
    fun playPractice() {
        val spot = table.value.game?.takeIf { it.status.finished }?.spot ?: return
        open { lattices.practice(spot.number, spot.level, spot.place) }
    }

    /** A grid opened from here, once: a second touch before it has opened opens nothing more. */
    private fun open(begin: suspend () -> Long) {
        if (opening) return
        opening = true
        viewModelScope.launch {
            // The move that solved this one is written before another is asked for.
            saving.withLock { }
            nextGame.value = withContext(NonCancellable) { begin() }
        }
    }

    /** The game when it can be played now: read, not solved, and no question asked over it. */
    private fun playable(): LatticeState? = table.value.game?.takeIf { !it.status.finished && !table.value.asking }

    private fun play(game: LatticeState, move: LatticeMove) {
        when (val play = Lattice.play(game, move)) {
            is LatticePlay.Moved -> {
                val what = when (move) {
                    is LatticeMove.Put -> if (play.state.numbers[move.cell] == 0) {
                        LatticeMoment.What.Cleared(move.cell)
                    } else {
                        LatticeMoment.What.Set(
                            cell = move.cell,
                            divisor = move.divisor,
                            clash = LatticeUiState.clashAt(move.cell, play.state),
                        )
                    }

                    is LatticeMove.Clear -> LatticeMoment.What.Cleared(move.cell)

                    is LatticeMove.Note, is LatticeMove.Strike -> LatticeMoment.What.Noted(move.cell)
                }
                moved(play.state, what)
            }

            is LatticePlay.Refused -> when (play.refusal) {
                LatticeRefusal.GIVEN -> answer(LatticeSaying.Given)

                LatticeRefusal.HOLDS_A_NUMBER -> answer(LatticeSaying.ClearFirst)

                LatticeRefusal.NOTHING_TO_CLEAR -> answer(LatticeSaying.AlreadyEmpty)

                LatticeRefusal.NO_SUCH_NOTE ->
                    answer(LatticeSaying.NoSuchNote((move as LatticeMove.Strike).divisor))

                LatticeRefusal.SOLVED -> Unit
            }
        }
    }

    /** What the help or a check found, said: its cell chosen, when it is one, and a help more saved. */
    private fun told(game: LatticeState) {
        val hint = game.hint
        turn(LatticeMoment.What.Helped) {
            it.copy(game = game, chosen = if (hint is LatticeHint.Next) hint.cell else it.chosen)
        }
    }

    private fun moved(game: LatticeState, what: LatticeMoment.What) = turn(what) { it.copy(game = game) }

    private fun answer(answer: LatticeSaying.Answer, refused: Boolean = true) {
        turn(LatticeMoment.What.Answered(refused)) { it.copy(answer = answer) }
    }

    /**
     * The table after a touch: what the page was answered with before goes, [change] is made to it, and
     * the page is told [what] happened, if anything did that it moves, sounds or tells.
     */
    private fun turn(what: LatticeMoment.What?, change: (Table) -> Table) {
        val before = table.value
        val after = change(before.copy(answer = null))
            .copy(moment = what?.let { LatticeMoment(++moments, it) } ?: before.moment)
        table.value = after
        savedState[CHOSEN] = after.chosen
        savedState[NOTES] = after.notesOn
        savedState[ASKING] = after.asking
        savedState[HINTED] = after.game?.takeIf { it.hint != null }?.moves?.size
        if (after.game != null) save(before.game, after.game)
    }

    /**
     * The game as it is now, kept even if the page is left before it is written; what is played after it
     * is written after it. The milestones the move that solves it reaches are kept for its end card.
     */
    private fun save(before: LatticeState?, game: LatticeState) {
        if (game.moves == before?.moves && game.helps == before.helps) return
        viewModelScope.launch {
            val unlocked = withContext(NonCancellable) { saving.withLock { lattices.save(gameId, game) } }
            if (unlocked.isEmpty()) return@launch
            val all = unlocked.sortedBy { it.ordinal }
            reached.value = all
            savedState[MILESTONES] = ArrayList(all.map { it.name })
        }
    }

    /**
     * The game, null until it is read, with the first lines it has to say, and what the hand holds; what
     * the last touch was answered with, and what it did.
     */
    private data class Table(
        val chosen: Int?,
        val notesOn: Boolean,
        val asking: Boolean,
        val game: LatticeState? = null,
        val practice: Boolean = false,
        val due: LatticeLinesDue = LatticeLinesDue.NONE,
        val answer: LatticeSaying.Answer? = null,
        val moment: LatticeMoment? = null,
    )

    private companion object {
        const val CHOSEN = "chosen"
        const val NOTES = "notes"
        const val ASKING = "asking"
        const val MILESTONES = "milestones"

        /** How many moves the grid had when the help or a check spoke, while what it said stands. */
        const val HINTED = "hinted"

        /** A page the phone turned is back before this. */
        const val STOP_MILLIS = 5_000L
    }
}

/** Where the game's grid stands on the ladder. */
private val LatticeState.spot: LatticeSpot get() = LatticeSpot(grid.number, grid.level, grid.place)
