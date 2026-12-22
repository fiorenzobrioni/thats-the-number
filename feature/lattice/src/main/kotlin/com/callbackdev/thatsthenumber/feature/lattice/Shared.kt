package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.share.LatticeSign
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.domain.share.LatticeShareWords
import com.callbackdev.thatsthenumber.core.domain.share.ShareText
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Relation
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** The text of a grid solved, shared (PLANNING.md §7.29), in the interface's language. */
@Composable
internal fun shareText(game: LatticeState): String = ShareText.of(
    game,
    LatticeShareWords(
        app = stringResource(DSR.string.share_app_name),
        game = stringResource(DSR.string.lattice_name),
        level = stringResource(levelName(game.grid.level)),
        grid = stringResource(R.string.lattice_share_grid, game.grid.place + 1),
        solved = howText(LocalResources.current, game.helps),
    ),
)

/**
 * The picture's words and shape for a grid (PLANNING.md §7.19, §7.29): the grid as it begins, its signs
 * and its cells blank, those given blue. No date and no star: the grids belong to no day.
 */
@Composable
internal fun pictureSpec(game: LatticeState): PictureSpec {
    val frame = Lattices.of(game.grid)
    return PictureSpec(
        line = listOf(
            stringResource(DSR.string.lattice_name),
            game.grid.number.toString(),
            stringResource(levelName(game.grid.level)),
            stringResource(R.string.lattice_share_grid, game.grid.place + 1),
        ).joinToString(" · "),
        date = null,
        shape = PictureShape.Lattice(
            side = frame.side,
            given = game.grid.given,
            signs = frame.borders.zip(frame.relations(game.grid))
                .filter { (_, says) -> says != Relation.NEITHER }
                .map { (border, says) ->
                    LatticeSign(
                        first = border.first,
                        across = frame.row(border.first) == frame.row(border.second),
                        divides = says == Relation.DIVIDES,
                    )
                },
        ),
        score = howText(LocalResources.current, game.helps),
    )
}
