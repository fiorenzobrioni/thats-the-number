package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.Milestone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

/**
 * What a game leaves, as the pages read it (PLANNING.md §4.8, §4.14, §5): the counted games, from
 * which the statistics, the streaks and the Notebook are computed every time, and the milestones
 * unlocked with their instants. Nothing here is kept apart from the games: a restore, an undo or a
 * game left can never leave it behind.
 */
class ProgressRepository @Inject constructor(database: ThatsTheNumberDatabase) {
    private val dao = database.games()

    /** Every counted game (over, and not a practice), oldest first, as it changes. */
    val games: Flow<List<GameRecord>> = dao.observeRecords()
        .distinctUntilChanged()
        .map { rows -> rows.map(::recordOf) }

    /** The milestones unlocked, each with when, in the list's order. */
    val milestones: Flow<Map<Milestone, Instant>> = dao.observeMilestones()
        .distinctUntilChanged()
        .map { rows ->
            rows.associate { Stored.milestone(it.id) to Instant.ofEpochMilli(it.unlockedAt) }
                .toSortedMap(compareBy { it.ordinal })
        }
}
