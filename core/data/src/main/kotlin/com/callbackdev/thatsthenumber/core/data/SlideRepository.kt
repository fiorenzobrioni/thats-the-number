package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.MilestoneEntity
import com.callbackdev.thatsthenumber.core.data.db.SlideEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Provider

/**
 * Slide's games (PLANNING.md §4.10, §5), kept as the other games are: the puzzle, what was done, and
 * the one fact it cannot say, a free one left. A game is saved after every push and taken up by
 * playing its pushes again.
 *
 * Slide's day is today's only (Open 68): a day's game is begun on its own date, and one begun can be
 * finished whenever; no past day is caught up. The time is read afresh at every call ([calendar]).
 */
class SlideRepository @Inject constructor(
    private val database: ThatsTheNumberDatabase,
    private val calendar: Provider<DailyCalendar>,
) {
    private val dao = database.slides()

    /** The classic under way, or, with none, a new one begun from a seed of its own. */
    suspend fun classic(): Long = database.withTransaction {
        dao.underWay(CLASSIC, PLAYING)?.id ?: beginClassic()
    }

    /**
     * A new classic (PLANNING.md §4.10). The one under way is ended as it stands, its score and its
     * highest tile kept; one with no push gives way and leaves no trace, as a free game untried does.
     * The page asks first.
     */
    suspend fun newClassic(): Long = database.withTransaction {
        dao.underWay(CLASSIC, PLAYING)?.let { kept ->
            // Its tiles reached their milestones at the pushes that made them: its end reaches none.
            if (kept.pushes.isEmpty()) dao.delete(kept.id) else finish(kept.id, Slide.end(slideStateOf(kept)))
        }
        beginClassic()
    }

    /**
     * The id of [date]'s Make the 256, begun now if it was not: one a date, whoever asks. One already
     * begun is given back whatever the clock says now; null when there is none and [date] is not
     * today, whose game alone can be begun, or when no day had begun yet (before the first daily).
     */
    suspend fun dayGame(date: LocalDate): Long? = ofDay(SlideMode.DAY, null, date) { SlideGames.day(date) }

    /** The id of [date]'s Problem at [level], begun or given back as [dayGame] does. */
    suspend fun problem(level: Level, date: LocalDate): Long? = puzzleOfDay(SlideMode.PROBLEM, level, date)

    /** The id of [date]'s Quotients board at [level], begun or given back as [dayGame] does. */
    suspend fun quotients(level: Level, date: LocalDate): Long? = puzzleOfDay(SlideMode.QUOTIENTS, level, date)

    /** The free Problem under way, whatever its level, or, with none, the next of [level] begun. */
    suspend fun freeProblem(level: Level): Free = free(SlideMode.PROBLEM, level)

    /** The free Quotients board under way, whatever its level, or, with none, the next of [level] begun. */
    suspend fun freeQuotients(level: Level): Free = free(SlideMode.QUOTIENTS, level)

    /**
     * A new free Problem at [level]. The one under way gives way when it has no push: it is deleted,
     * so its puzzle comes again as the next of its level. One with a push is not touched: its page
     * asks whether to leave it ([NewFree.Tried]), and [leave] does.
     */
    suspend fun newFreeProblem(level: Level): NewFree = newFree(SlideMode.PROBLEM, level)

    /** A new free Quotients board at [level], as [newFreeProblem]. */
    suspend fun newFreeQuotients(level: Level): NewFree = newFree(SlideMode.QUOTIENTS, level)

    /**
     * A free Problem or board under way with a push, left ([Slide.leave]): kept as lost and marked as
     * left, apart from one whose way was seen (Open 75). A day's is never left.
     */
    suspend fun leave(id: Long) = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no Slide game $id to leave" }
        finish(id, Slide.leave(slideStateOf(kept)))
    }

    /**
     * A replay of [date]'s game of [mode] at [level] (null for Make the 256), as practice (PLANNING.md
     * §4.13): the one under way is taken up; otherwise one is begun on the counted game's own puzzle,
     * numbered after the others. A replay counts nowhere.
     *
     * Refused for a game that is not over: it has no result to replay.
     */
    suspend fun practice(mode: SlideMode, level: Level?, date: LocalDate): Long = database.withTransaction {
        val day = date.toEpochDay()
        val counted = dao.counted(Stored.of(mode), Stored.slideLevel(level), day)
        require(counted != null && Stored.slideStatus(counted.status).finished) {
            "$mode at $level on $date has no result yet"
        }
        dao.practiceUnderWayId(counted.mode, counted.level, day, PLAYING) ?: run {
            val last = dao.lastPractice(counted.mode, counted.level, day) ?: 0
            begin(slideSetupOf(counted), practice = last + 1)
        }
    }

    /** A game as it is now, played again from its pushes; null when there is none. */
    suspend fun load(id: Long): SavedSlide? = dao.game(id)?.let(::savedOf)

    /** The counted games of [date] that were begun, Make the 256 and the puzzles, as they change: how Slide's day stands. */
    fun dayGames(date: LocalDate): Flow<List<SavedSlide>> =
        dao.observeDay(date.toEpochDay()).distinctUntilChanged().map { games -> games.map(::savedOf) }

    /** The games of no day under way, by their mode, as they change: the classic, a free Problem, a free board. */
    fun underWay(): Flow<Map<SlideMode, SavedSlide>> = dao.observeUnderWay(PLAYING).distinctUntilChanged()
        .map { games -> games.map(::savedOf).associateBy { it.state.setup.mode } }

    /**
     * Saves [state], game [id] played on, in one transaction: its pushes as the line stands, a push
     * added or taken back, with the score and the highest tile they make; how it ended, when it has;
     * and the milestones it reaches, unlocked once each with their instant, and answered, so the page
     * that made the push says them. Saving the same state twice changes nothing.
     *
     * A counted game that ends unlocks what Slide's counted games now reach. **A classic unlocks its
     * tiles at the push that makes them**, its end perhaps hundreds of pushes away (PLANNING.md
     * §7.25). A practice reaches none.
     *
     * [state] must be game [id]'s: the same setup; for the classic and Make the 256, which have no
     * undo, the pushes kept as its first; and a game kept as over is not played on. The kept pushes
     * are compared, not played again: a save costs the same at the first push and at the thousandth.
     */
    suspend fun save(id: Long, state: SlideState): Set<Milestone> = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no Slide game $id to save" }
        require(slideSetupOf(kept) == state.setup) { "Slide game $id is another game: ${state.setup}" }
        val pushes = Stored.pushes(state.pushes)
        if (kept.status != PLAYING) {
            require(kept.status == Stored.of(state.status) && kept.left == state.left && kept.pushes == pushes) {
                "Slide game $id is over: it is not played on"
            }
            return@withTransaction emptySet()
        }
        require(state.setup.mode.leveled || pushes.startsWith(kept.pushes)) {
            "Slide game $id has no undo: its pushes are final"
        }
        if (pushes != kept.pushes) dao.setLine(id, pushes, state.score, state.top)
        if (state.status.finished) finish(id, state)
        if (kept.practice > 0) emptySet() else unlock(state, before = kept.top)
    }

    /**
     * Whether a game of [mode] opened now says its first lines (PLANNING.md §4.17): until one of its
     * kind is over, however it ended. The classic and Make the 256 are one kind, their rule one. Read
     * from the games kept, so a phone that has played, or has brought back a copy, is past them.
     */
    suspend fun linesDue(mode: SlideMode): Boolean {
        val kind = when (mode) {
            SlideMode.CLASSIC, SlideMode.DAY -> listOf(SlideMode.CLASSIC, SlideMode.DAY)
            SlideMode.PROBLEM, SlideMode.QUOTIENTS -> listOf(mode)
        }
        return !dao.hasEnded(kind.map(Stored::of), PLAYING)
    }

    /** Every counted Slide game (over, and not a practice), oldest first, as it changes: what its records read. */
    fun observeCounted(): Flow<List<SlideRecord>> =
        dao.observeRecords().distinctUntilChanged().map { rows -> rows.map(::slideRecordOf) }

    /** The milestones [state] reaches, a counted game saved in this transaction, unlocked now. */
    private suspend fun unlock(state: SlideState, before: Int): Set<Milestone> {
        val ended = state.status.finished
        if (!ended && (state.setup.mode != SlideMode.CLASSIC || state.top == before)) return emptySet()
        val games = database.games()
        val unlocked = games.milestones().map { Stored.milestone(it.id) }.toSet()
        val reached = if (ended) {
            // A Slide game that ends reaches none of the daily's milestones nor of the Lattice's, which
            // read their own games alone.
            Milestones.newlyReached(emptyList(), dao.records().map(::slideRecordOf), emptyList(), unlocked)
        } else {
            Milestones.tilesMade(state.top) - unlocked
        }
        val now = calendar.get().now().toEpochMilli()
        games.insertMilestones(reached.map { MilestoneEntity(Stored.of(it), now) })
        return reached
    }

    private fun savedOf(game: SlideEntity): SavedSlide =
        SavedSlide(game.id, slideStateOf(game), LocalDate.ofEpochDay(game.startedOn), game.practice)

    private suspend fun finish(id: Long, state: SlideState) =
        dao.finish(id, Stored.of(state.status), calendar.get().now().toEpochMilli(), state.left)

    private suspend fun puzzleOfDay(mode: SlideMode, level: Level, date: LocalDate): Long? =
        ofDay(mode, level, date) { SlideGames.daily(mode, level, date) }

    private suspend fun ofDay(mode: SlideMode, level: Level?, date: LocalDate, setup: () -> SlideSetup): Long? =
        database.withTransaction {
            val kept = dao.counted(Stored.of(mode), Stored.slideLevel(level), date.toEpochDay())
            when {
                kept != null -> kept.id
                date == calendar.get().today() && Dailies.has(date) -> begin(setup(), practice = 0)
                else -> null
            }
        }

    private suspend fun free(mode: SlideMode, level: Level): Free = database.withTransaction {
        dao.underWay(Stored.of(mode), PLAYING)?.let { Free.UnderWay(it.id) } ?: Free.Begun(beginFree(mode, level))
    }

    private suspend fun newFree(mode: SlideMode, level: Level): NewFree = database.withTransaction {
        val underWay = dao.underWay(Stored.of(mode), PLAYING)
        if (underWay != null && underWay.pushes.isNotEmpty()) {
            NewFree.Tried(underWay.id)
        } else {
            underWay?.let { dao.delete(it.id) }
            NewFree.Drawn(beginFree(mode, level))
        }
    }

    /** The [level]'s next free puzzle of [mode] begun: its n is counted in the caller's transaction. */
    private suspend fun beginFree(mode: SlideMode, level: Level): Long {
        val n = dao.freeCount(Stored.of(mode), Stored.of(level))
        return begin(SlideGames.free(mode, level, n.toLong()), practice = 0)
    }

    private suspend fun beginClassic(): Long = begin(SlideGames.classic(SecureRandom().nextLong()), practice = 0)

    private suspend fun begin(setup: SlideSetup, practice: Int): Long {
        val calendar = calendar.get()
        return dao.insert(
            slideEntityOf(
                Slide.start(setup),
                practice = practice,
                startedAt = calendar.now().toEpochMilli(),
                startedOn = calendar.today(),
            ),
        )
    }

    private companion object {
        val CLASSIC = Stored.of(SlideMode.CLASSIC)
        val PLAYING = Stored.of(SlideStatus.PLAYING)
    }
}
