package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.data.db.RecordRow
import com.callbackdev.thatsthenumber.core.model.GameRecord
import java.time.LocalDate

/**
 * A counted game as it is kept (PLANNING.md §4.8), read into the domain's record: the names by
 * [Stored]'s, a Target's numbers read back. A row that cannot be one is an error, never a record
 * made up.
 */
internal fun recordOf(row: RecordRow): GameRecord = GameRecord(
    id = row.id,
    kind = Stored.kind(row.kind),
    mode = Stored.mode(row.mode),
    level = Stored.level(row.level),
    date = row.dailyDate?.let(LocalDate::ofEpochDay),
    startedOn = LocalDate.ofEpochDay(row.startedOn),
    number = row.number,
    numbers = row.numbers?.let(Stored::numbers),
    status = Stored.status(row.status),
    left = row.left,
    moves = row.moves,
    helps = row.helps,
    finishedAt = checkNotNull(row.finishedAt) { "game ${row.id} is over and was kept without its end" },
)
