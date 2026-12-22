package com.callbackdev.thatsthenumber.feature.slide

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideDay
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The game begun from this page (a level of the day, a practice, another free one, a new classic), to
 * take this one's place. [askToLeave] when it is a free one with a push still under way, which its
 * page asks about before another is drawn.
 */
data class NextSlide(val id: Long, val askToLeave: Boolean = false)

/**
 * One game of Slide on screen, whatever its mode (PLANNING.md §4.10, §7.25): each push asked of the
 * engine and saved as it is made, one after the other; an undo and a start again of a Problem or a
 * board; the way seen; the classic's new game, asked about first. The game is the database's: taken
 * up from its pushes, wherever it was left.
 *
 * What a push did ([SlideMoment]) is the page's to move and to say once, and is not kept: a game
 * taken up is at rest. The question asked and the milestones reached live in [SavedStateHandle].
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = SlideViewModel.Factory::class)
class SlideViewModel @AssistedInject constructor(
    @Assisted private val gameId: Long,
    @Assisted askToLeave: Boolean,
    private val savedState: SavedStateHandle,
    private val slides: SlideRepository,
    private val settings: SettingsRepository,
    private val ticker: DayTicker,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long, askToLeave: Boolean): SlideViewModel
    }

    private val game = MutableStateFlow<Kept?>(null)
    private val asking = MutableStateFlow(savedState.get<Boolean>(ASKING) ?: askToLeave)
    private val gone = MutableStateFlow(false)
    private val nextGame = MutableStateFlow<NextSlide?>(null)
    private var opening = false
    private val saving = Mutex()
    private var moments = 0

    /** Every milestone this page's pushes reached (PLANNING.md §7.25), said again on its end card. */
    private val reached = MutableStateFlow(
        savedState.get<ArrayList<String>>(MILESTONES).orEmpty().mapNotNull { name ->
            Milestone.entries.firstOrNull { it.name == name }
        },
    )

    /** The milestone said in the line's place, and whether it has stood long enough for a push to put it away. */
    private val note = MutableStateFlow<Milestone?>(null)
    private var noteRead: Job? = null

    /**
     * The levels the day's segments offer: today's three; of a day that is past (the page left open
     * over midnight) the ones it began, since no past day's is begun (Open 68).
     */
    private val levels: Flow<DayLevelsOf> = game.map {
        it?.state?.setup
    }.distinctUntilChanged().flatMapLatest { setup ->
        val date = setup?.date
        if (setup == null || date == null || setup.level == null) {
            flowOf(DayLevelsOf(setup, emptyList()))
        } else {
            ticker.dates.map { today ->
                val open = Level.entries.filter {
                    it == setup.level || date == today || slides.begun(setup, it) != null
                }
                DayLevelsOf(setup, open)
            }.flatMapLatest { levels ->
                val level = setup.level ?: return@flatMapLatest flowOf(levels)
                slides.dayGames(date).map { games ->
                    val day = SlideDay(games.map { it.state })
                    levels.copy(toPlay = day.nearestToPlay(setup.mode, level, levels.open))
                }
            }
        }
    }

    /** The page; null until the game is read. */
    val state: StateFlow<SlideUiState?> = combine(game, asking, note, reached, levels) {
            kept,
            asking,
            note,
            reached,
            levels,
        ->
        // Drawn once its levels are known: a page never opens without its segments to grow them after.
        kept?.takeIf { it.state.setup == levels.setup }?.let {
            SlideUiState.of(
                game = it.state,
                pieces = it.pieces,
                practice = it.practice,
                moment = it.moment,
                note = note,
                milestones = reached,
                levels = levels.open,
                asking = asking,
                dayToPlay = levels.toPlay,
                teaching = it.teaching,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    /** The game begun from this page, once it is: the page gives it this one's place. */
    val next: StateFlow<NextSlide?> = nextGame.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = slides.load(gameId)
            if (saved == null) {
                gone.value = true
                return@launch
            }
            // Read once, as the page opens: a first game says its lines to its end (PLANNING.md §4.17).
            val practice = saved.practice > 0
            val teaching = !practice && slides.linesDue(saved.state.setup.mode)
            game.value = Kept(saved.state, piecesOf(saved.state), practice, teaching)
            // Only a free one with a push, or the classic, is asked about; anything else, never again.
            if (asking.value && !canLeave(saved.state)) setAsking(false)
        }
    }

    /**
     * A push, by a swipe, a key or a keyboard's arrow. One that moves nothing nudges the board and is
     * no move; a Problem's asked once its moves are spent is refused, and the line said again.
     */
    fun push(push: Push) {
        val kept = playable() ?: return
        when (val play = Slide.push(kept.state, push)) {
            is SlidePlay.Moved -> {
                putNoteAway()
                val top = play.state.top.takeIf { it > kept.state.top }
                moved(
                    kept.copy(state = play.state, pieces = kept.pieces.after(play)),
                    SlideMoment.Moved(push, play.pushed.joins, play.entered, top),
                )
            }

            SlidePlay.Still -> game.value = kept.copy(moment = moment(SlideMoment.Still(push)))

            SlidePlay.Refused -> game.value = kept.copy(moment = moment(SlideMoment.Refused(push)))
        }
    }

    /** Undo, a Problem's or a board's: the last push taken back, and the tile that entered with it. */
    fun undo() {
        val last = game.value?.state?.pushes?.lastOrNull() ?: return
        takeBack(SlideMoment.Undone(last)) { Slide.undo(it) }
    }

    /** Start again: every push taken back. */
    fun startAgain() = takeBack(SlideMoment.StartedAgain) { Slide.startAgain(it) }

    /** See the way: the game ends lost, and its way is shown. */
    fun seeTheWay() {
        val kept = playable()?.takeIf { it.state.setup.way != null } ?: return
        moved(kept.copy(state = Slide.seeTheWay(kept.state), pieces = kept.pieces.atRest()), null)
    }

    /**
     * "A new game", the classic's (PLANNING.md §4.10): asked about first over one with a push; one
     * with none gives way at once.
     */
    fun newGame() {
        val kept = playable()?.takeIf { it.state.setup.mode == SlideMode.CLASSIC } ?: return
        if (kept.state.moves > 0) setAsking(true) else beginClassic()
    }

    /** "Keep playing": the question goes, and the game is played where it was. */
    fun keep() = setAsking(false)

    /** The question's yes: the classic ended as it stands and a new one begun; a free one left, lost. */
    fun leave() {
        val kept = game.value ?: return
        if (!asking.value) return
        setAsking(false)
        if (kept.state.setup.mode == SlideMode.CLASSIC) {
            beginClassic()
            return
        }
        viewModelScope.launch {
            val left = withContext(NonCancellable) {
                saving.withLock {
                    slides.leave(gameId)
                    slides.load(gameId)
                }
            } ?: return@launch
            game.value = kept.copy(state = left.state, pieces = kept.pieces.atRest(), moment = null)
        }
    }

    /**
     * One of the day's levels (PLANNING.md §7.25): the day's counted game at [level], begun if it was
     * not, and the level kept as the player's. The one on screen asks nothing.
     */
    fun playLevel(level: Level) {
        val kept = game.value ?: return
        val setup = kept.state.setup
        if (setup.date == null || setup.level == null || (level == setup.level && !kept.practice)) return
        open {
            slides.begun(setup, level)?.let {
                settings.setLevel(setup.mode, level)
                NextSlide(it)
            }
        }
    }

    /** "Play it again, as practice" (PLANNING.md §4.13): the day's game over, on its own tiles, counting nowhere. */
    fun playPractice() {
        val setup = over()?.state?.setup ?: return
        val date = setup.date ?: return
        open { NextSlide(slides.practice(setup.mode, setup.level, date)) }
    }

    /**
     * After a game of no day: another free one, at the player's level; after the classic, a new one. A
     * game begun meanwhile elsewhere is not lost to it: the classic is taken up, a free one asked about.
     */
    fun playAnother() {
        val setup = over()?.state?.setup?.takeIf { it.date == null } ?: return
        open {
            when (setup.mode) {
                SlideMode.CLASSIC -> NextSlide(slides.classic())
                SlideMode.PROBLEM -> nextOf(slides.newFreeProblem(settings.current().level(setup.mode)))
                SlideMode.QUOTIENTS -> nextOf(slides.newFreeQuotients(settings.current().level(setup.mode)))
                SlideMode.DAY -> null
            }
        }
    }

    private fun nextOf(free: NewFree) = NextSlide(free.id, askToLeave = free is NewFree.Tried)

    private fun over(): Kept? = game.value?.takeIf { it.state.status.finished }

    /** Whether a push can be asked for now: the game read, not over, and no question asked over it. */
    private fun playable(): Kept? = game.value?.takeIf { !it.state.status.finished && !asking.value }

    /** The game changed by [move], a push or all of them taken back. Nothing done is nothing saved. */
    private fun takeBack(what: SlideMoment.What, move: (SlideState) -> SlideState) {
        val kept = playable()?.takeIf { it.state.setup.way != null } ?: return
        val state = move(kept.state)
        if (state == kept.state) return
        moved(kept.copy(state = state, pieces = piecesOf(state)), what)
    }

    private fun moved(kept: Kept, what: SlideMoment.What?) {
        game.value = kept.copy(moment = what?.let(::moment))
        save(kept.state)
    }

    /**
     * A push is kept even if the page is left before it is written, and the pushes are written in
     * order. The milestones it reached are kept for the end card, and in the middle of a game said.
     */
    private fun save(state: SlideState) {
        viewModelScope.launch {
            val unlocked = withContext(NonCancellable) { saving.withLock { slides.save(gameId, state) } }
            if (unlocked.isEmpty()) return@launch
            val all = (reached.value + unlocked).distinct().sortedBy { it.ordinal }
            reached.value = all
            savedState[MILESTONES] = ArrayList(all.map { it.name })
            if (!state.status.finished) say(unlocked.maxBy { it.ordinal })
        }
    }

    /**
     * A milestone said in the line's place. It stands [NOTE_MILLIS] at the least, so that the next
     * pushes, which come fast, do not take it away unread; the first push after that does.
     */
    private fun say(milestone: Milestone) {
        note.value = milestone
        noteRead?.cancel()
        noteRead = viewModelScope.launch { delay(NOTE_MILLIS) }
    }

    private fun putNoteAway() {
        if (noteRead?.isActive != true) note.value = null
    }

    /** A new classic begun, the one under way ended with its score, or gone if it had no push. */
    private fun beginClassic() = open { NextSlide(slides.newClassic()) }

    /** A game begun from here, once: a second touch before it has opened begins nothing more. */
    private fun open(begin: suspend () -> NextSlide?) {
        if (opening) return
        opening = true
        viewModelScope.launch {
            // The last push is written before anything else is asked for.
            saving.withLock { }
            nextGame.value = withContext(NonCancellable) { begin() }
            opening = nextGame.value != null
        }
    }

    private fun moment(what: SlideMoment.What) = SlideMoment(++moments, what)

    private fun canLeave(state: SlideState): Boolean =
        !state.status.finished && state.moves > 0 && (state.setup.free || state.setup.mode == SlideMode.CLASSIC)

    private fun setAsking(ask: Boolean) {
        asking.value = ask
        savedState[ASKING] = ask
    }

    /**
     * The tiles of a game taken up or taken back. A Problem's and a board's are numbered from the
     * start, a few pushes away, so an undo finds each as it was; a classic, which has no undo and may
     * be a thousand pushes long, is numbered as it stands.
     */
    private fun piecesOf(state: SlideState): Pieces =
        if (state.setup.mode.leveled) Pieces.replayed(state.setup, state.pushes) else Pieces.of(state.board)

    /** The levels the day of [setup] can open, and the nearest of them still to play. */
    private data class DayLevelsOf(val setup: SlideSetup?, val open: List<Level>, val toPlay: Level? = null)

    /** The game as it is, its tiles, what was last done to it, and whether it is a practice replay or a first game. */
    private data class Kept(
        val state: SlideState,
        val pieces: Pieces,
        val practice: Boolean,
        val teaching: Boolean,
        val moment: SlideMoment? = null,
    )

    internal companion object {
        private const val ASKING = "asking"
        private const val MILESTONES = "milestones"

        /** A page the phone turned is back before this: the wait for midnight goes on (PLANNING.md §9). */
        private const val STOP_MILLIS = 5_000L

        /** How long a milestone's note stands before a push puts it away. */
        const val NOTE_MILLIS = 3_000L
    }
}

/** The day's counted game of [setup]'s mode and day at [level]: begun, or given back; null when it cannot be begun any more. */
private suspend fun SlideRepository.begun(setup: SlideSetup, level: Level): Long? {
    val date = setup.date ?: return null
    return when (setup.mode) {
        SlideMode.PROBLEM -> problem(level, date)
        SlideMode.QUOTIENTS -> quotients(level, date)
        SlideMode.CLASSIC, SlideMode.DAY -> null
    }
}
