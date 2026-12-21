package com.callbackdev.thatsthenumber.feature.game.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.share.ShareSheet
import com.callbackdev.thatsthenumber.core.designsystem.share.longDate
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.share.ShareText
import com.callbackdev.thatsthenumber.core.domain.share.ShareWords
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.game.R
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** The share sheet of [game] (PLANNING.md §4.16, §7.19): its picture and its text. */
@Composable
internal fun ShareSheet(game: GameState, onDismiss: () -> Unit) =
    ShareSheet(spec = pictureSpec(game), text = shareText(game), onDismiss = onDismiss)

/** The text of [game] shared (PLANNING.md §4.16), in the interface's language. */
@Composable
internal fun shareText(game: GameState): String {
    val built = (game as? TargetState)?.let { target ->
        pluralStringResource(R.plurals.target_built, target.steps.size, target.steps.size) +
            if (target.helps > 0) pluralStringResource(R.plurals.target_with_helps, target.helps, target.helps) else ""
    }.orEmpty()
    val words = ShareWords(
        app = stringResource(DSR.string.share_app_name),
        game = stringResource(gameName(game.setup.kind)),
        level = stringResource(levelName(game.setup.level)),
        freePlay = stringResource(DSR.string.share_free_play),
        built = built,
    )
    return remember(game, words) { ShareText.of(game, words) }
}

/** The picture's words and shape for [game] (PLANNING.md §7.19), in the interface's language. */
@Composable
internal fun pictureSpec(game: GameState): PictureSpec {
    val setup = game.setup
    val parts = buildList {
        val name = stringResource(gameName(setup.kind))
        add(setup.dailyNumber?.let { "$name · #$it" } ?: name)
        if (setup.dailyNumber == null) add(stringResource(DSR.string.share_free_play))
        add(stringResource(levelName(setup.level)))
    }
    val won = game.status == GameStatus.WON
    return when (game) {
        is TargetState -> PictureSpec(
            line = parts.joinToString(" · "),
            date = setup.date?.let { longDate(it) },
            shape = PictureShape.Steps(if (won) game.equations.map { it.operation } else emptyList()),
            score = if (won) pluralStringResource(R.plurals.share_steps, game.steps.size, game.steps.size) else "X",
            extras = if (won && game.helps > 0) {
                pluralStringResource(R.plurals.share_helps, game.helps, game.helps)
            } else {
                null
            },
        )

        is RiddleState -> {
            val total = Riddle.rules(setup).attempts
            PictureSpec(
                line = parts.joinToString(" · "),
                date = setup.date?.let { longDate(it) },
                shape = PictureShape.Attempts(game.attempts.map { Riddle.direction(game.puzzle, it) }, total),
                score = "${if (won) game.attempts.size else "X"}/$total",
            )
        }
    }
}
