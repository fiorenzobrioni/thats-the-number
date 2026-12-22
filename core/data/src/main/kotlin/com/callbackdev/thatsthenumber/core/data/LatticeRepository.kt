package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.MilestoneEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Provider

/**
 * The Lattice's games (PLANNING.md §4.11, §5), kept as the other games are: the grid, the moves, the
 * helps. A game is saved after every move and taken up by playing its moves again.
 *
 * A grid has one counted game, begun when it is first opened and never lost: any number of them can be
 * under way, and none asks to be left. The time is read afresh at every call ([calendar]).
 */
class LatticeRepository @Inject constructor(
    private val database: ThatsTheNumberDatabase,
    private val calendar: Provider<DailyCalendar>,
) {
    private val dao = database.lattices()

    /**
     * The id of the counted game of [number]'s grid at [level] and [place]: the one under way or the one
     * solved, or, for a grid never opened, a new one on the file's. One a grid, whoever asks.
     *
     * @throws IllegalArgumentException for a grid the ladder has not.
     */
    suspend fun grid(number: Int, level: Level, place: Int): Long = database.withTransaction {
        dao.counted(number, Stored.of(level), place)?.id
            ?: begin(LatticeGrids.at(number, level, place), practice = 0)
    }

    /**
     * A replay of a grid solved, as practice (PLANNING.md §4.11): the one under way is taken up;
     * otherwise one is begun on the counted game's own grid, numbered after the others. A replay counts
     * nowhere: the first result stays.
     *
     * Refused for a grid not solved: it has no result to replay.
     */
    suspend fun practice(number: Int, level: Level, place: Int): Long = database.withTransaction {
        val counted = dao.counted(number, Stored.of(level), place)
        require(counted != null && Stored.latticeStatus(counted.status).finished) {
            "grid ${place + 1} of $number at $level is not solved yet"
        }
        dao.practiceUnderWayId(number, counted.level, place, PLAYING) ?: run {
            val last = dao.lastPractice(number, counted.level, place) ?: 0
            begin(latticeGridOf(counted), practice = last + 1)
        }
    }

    /** A game as it is now, played again from its moves; null when there is none. */
    suspend fun load(id: Long): SavedLattice? = dao.game(id)?.let { game ->
        SavedLattice(game.id, latticeStateOf(game), LocalDate.ofEpochDay(game.startedOn), game.practice)
    }

    /**
     * Saves [state], game [id] played on, in one transaction: its moves as the line stands, one added or
     * taken back, or all of them; its helps; when it was last played; and, with the move that solves
     * it, its end and the milestones it reaches, unlocked once each with their instant, and answered, so
     * the page that made the move says them (§7.29). A practice reaches none. Saving the same state
     * twice changes nothing.
     *
     * [state] must be game [id]'s: the same grid; its helps never fewer; and a grid kept as solved is
     * not played on. The kept moves are compared, not played again. What the help is showing
     * (`LatticeState.hint`) is the page's, and is not kept.
     */
    suspend fun save(id: Long, state: LatticeState): Set<Milestone> = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no Lattice game $id to save" }
        require(latticeGridOf(kept) == state.grid) { "Lattice game $id is another grid: ${state.grid}" }
        val moves = Stored.latticeMoves(kept.number, state.moves)
        val changed = moves != kept.moves || state.helps != kept.helps
        if (kept.status != PLAYING) {
            require(!changed && kept.status == Stored.of(state.status)) {
                "Lattice game $id is solved: it is not played on"
            }
            return@withTransaction emptySet()
        }
        require(state.helps >= kept.helps) {
            "Lattice game $id asked for ${kept.helps} helps: they are not taken back"
        }
        if (!changed) return@withTransaction emptySet()
        val now = calendar.get().now().toEpochMilli()
        dao.setLine(id, moves, state.helps, playedAt = now.takeIf { moves.isNotEmpty() })
        if (!state.status.finished) return@withTransaction emptySet()
        dao.finish(id, Stored.of(state.status), now)
        if (kept.practice > 0) emptySet() else unlock(now)
    }

    /**
     * Which of the Lattice's first lines a grid opened now says (PLANNING.md §4.17), read from the grids
     * solved: a phone that has solved one, or has brought back a copy that has, is past them.
     */
    suspend fun linesDue(): LatticeLinesDue = LatticeLinesDue.of(dao.solvedNumbers(PLAYING).toSet())

    /** How each grid opened stands, solved or not, as it changes: the ladder, with never a practice. */
    fun observeLadder(): Flow<List<LatticeStanding>> =
        dao.observeLadder().distinctUntilChanged().map { rows -> rows.map(::latticeStandingOf) }

    /** Every counted grid (solved, and not a practice), as they change: what the Lattice's records read. */
    fun observeCounted(): Flow<List<LatticeRecord>> =
        dao.observeRecords().distinctUntilChanged().map { rows -> rows.map(::latticeRecordOf) }

    /** The milestones the counted grids reach, one of them solved in this transaction, unlocked [now]. */
    private suspend fun unlock(now: Long): Set<Milestone> {
        val games = database.games()
        val unlocked = games.milestones().map { Stored.milestone(it.id) }.toSet()
        // A grid reaches none of the daily's milestones nor of Slide's, which read their own games alone.
        val reached =
            Milestones.newlyReached(emptyList(), emptyList(), dao.records().map(::latticeRecordOf), unlocked)
        games.insertMilestones(reached.map { MilestoneEntity(Stored.of(it), now) })
        return reached
    }

    private suspend fun begin(grid: LatticeGrid, practice: Int): Long {
        val calendar = calendar.get()
        return dao.insert(
            latticeEntityOf(
                Lattice.start(grid),
                practice = practice,
                startedAt = calendar.now().toEpochMilli(),
                startedOn = calendar.today(),
            ),
        )
    }

    private companion object {
        val PLAYING = Stored.of(LatticeStatus.PLAYING)
    }
}
