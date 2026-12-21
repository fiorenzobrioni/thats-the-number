package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.share.longDate
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.slideModeName
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.share.ShareText
import com.callbackdev.thatsthenumber.core.domain.share.SlideShareWords
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** The text of [game] shared (PLANNING.md §7.26), in the interface's language. */
@Composable
internal fun shareText(game: SlideState): String {
    val moves = movesText(game.moves)
    return ShareText.of(
        game,
        SlideShareWords(
            app = stringResource(DSR.string.share_app_name),
            game = stringResource(DSR.string.slide_name),
            mode = stringResource(slideModeName(game.setup.mode)),
            level = game.setup.level?.let { stringResource(levelName(it)) },
            freePlay = stringResource(DSR.string.share_free_play),
            built = when (game.setup.mode) {
                SlideMode.QUOTIENTS -> stringResource(R.string.slide_share_emptied, game.moves, game.setup.fewest ?: 0)
                else -> moves
            },
        ),
    )
}

/**
 * The picture's words and shape for [game] (PLANNING.md §7.19, §7.26): the board as it ended, a
 * Quotients board as it stood at its start (Open 81), blank tiles in their tones. Never the way.
 */
@Composable
internal fun pictureSpec(game: SlideState): PictureSpec {
    val setup = game.setup
    val number = setup.date?.let(Dailies::number)
    val board = (setup.puzzle as? QuotientsBoard)?.board ?: game.board
    val emptied = setup.mode == SlideMode.QUOTIENTS && game.status == SlideStatus.WON
    return PictureSpec(
        line = listOfNotNull(
            stringResource(DSR.string.slide_name),
            stringResource(slideModeName(setup.mode)),
            stringResource(DSR.string.share_free_play).takeIf { number == null },
            setup.level?.let { stringResource(levelName(it)) },
            number?.let { "#$it" },
        ).joinToString(" · "),
        date = setup.date?.let { longDate(it) },
        shape = PictureShape.Board(board.cells.map { value -> if (value == 0) null else toneOf(value) }),
        score = ShareText.slideScore(game, movesText(game.moves)),
        extras = if (emptied) stringResource(R.string.slide_share_fewest, setup.fewest ?: 0) else null,
        starred = ShareText.starred(game),
    )
}
