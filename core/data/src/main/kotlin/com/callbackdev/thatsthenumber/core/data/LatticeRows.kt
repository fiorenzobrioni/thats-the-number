package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.data.db.LatticeEntity
import com.callbackdev.thatsthenumber.core.data.db.LatticeRecordRow
import com.callbackdev.thatsthenumber.core.data.db.LatticeStandingRow
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeState
import java.time.LocalDate

/*
 * The Lattice's rows and the domain's types, each made of the other (PLANNING.md §5), for the repository and for the
 * backup's check alike. A row that cannot be a game is an error, never a game made up.
 */

/** The grid a game was begun on, from its row: it is its own, never asked of the files again. */
internal fun latticeGridOf(game: LatticeEntity): LatticeGrid {
    check(game.number in LatticeLadder.NUMBERS) { "Lattice ${game.id} is a grid of ${game.number}" }
    return LatticeGrid(
        number = game.number,
        level = Stored.level(game.level),
        place = game.place,
        solution = Stored.solution(game.number, game.grid),
        given = Stored.given(game.given),
    )
}

/** A game of the Lattice played again from its row's moves, into the status it was kept with. */
internal fun latticeStateOf(game: LatticeEntity): LatticeState {
    val state = Lattice.resume(latticeGridOf(game), Stored.latticeMoves(game.number, game.moves), game.helps)
    check(state.status == Stored.latticeStatus(game.status)) {
        "Lattice ${game.id} was kept as ${game.status}, its moves lead to ${state.status}"
    }
    return state
}

/** The row of a game of the Lattice just begun, [start], with its grid whole. */
internal fun latticeEntityOf(start: LatticeState, practice: Int, startedAt: Long, startedOn: LocalDate): LatticeEntity {
    val grid = start.grid
    return LatticeEntity(
        number = grid.number,
        level = Stored.of(grid.level),
        place = grid.place,
        grid = Stored.solution(grid.number, grid.solution),
        given = Stored.given(grid.given),
        moves = Stored.latticeMoves(grid.number, start.moves),
        helps = start.helps,
        status = Stored.of(start.status),
        startedAt = startedAt,
        startedOn = startedOn.toEpochDay(),
        playedAt = null,
        finishedAt = null,
        practice = practice,
    )
}

/** A counted grid (PLANNING.md §4.11), as the records and the milestones read it. */
internal fun latticeRecordOf(row: LatticeRecordRow): LatticeRecord = LatticeRecord(
    id = row.id,
    number = row.number,
    level = Stored.level(row.level),
    place = row.place,
    helps = row.helps,
    finishedAt = checkNotNull(row.finishedAt) { "Lattice ${row.id} is solved and was kept without its end" },
)

/** A grid opened, as the Lattice's page reads it. */
internal fun latticeStandingOf(row: LatticeStandingRow): LatticeStanding = LatticeStanding(
    id = row.id,
    number = row.number,
    level = Stored.level(row.level),
    place = row.place,
    helps = row.helps,
    status = Stored.latticeStatus(row.status),
    playedAt = row.playedAt,
)
