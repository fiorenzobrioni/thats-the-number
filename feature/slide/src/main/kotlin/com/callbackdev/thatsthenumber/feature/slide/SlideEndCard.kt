package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.EndCard
import com.callbackdev.thatsthenumber.core.designsystem.page.EndHow
import com.callbackdev.thatsthenumber.core.designsystem.page.NextWords
import com.callbackdev.thatsthenumber.core.designsystem.page.RisingEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.share.ShareSheet
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState

/**
 * The end of a game of Slide under its board (PLANNING.md §7.26), the same for the four modes: its
 * line, the number it ends on, how it went, what comes next. When the game ended on this page
 * ([endedHere]) it rises from near, and only its head is brought into sight: the board it ended on
 * stays there to be looked at. [arriving] says that a milestone comes with it, not greeted before.
 */
@Composable
internal fun End(state: SlideUiState, endedHere: Boolean, arriving: Boolean, reduced: Boolean, actions: SlideActions) {
    val end = state.end ?: return
    var sharing by rememberSaveable { mutableStateOf(false) }
    RisingEnd(endedHere, reduced, head = END_HEAD) { modifier ->
        EndCard(
            line = endLine(LocalResources.current, end.line),
            won = end.won,
            // A tile is named as it is drawn, with no thousands separator.
            number = end.number?.toString(),
            card = remember(end) { end.number?.takeIf { end.carded }?.let { NumberCard.of(it) } },
            practice = state.practice,
            next = end.next,
            words = nextWords(state.mode),
            onLevel = actions.onLevel,
            onPractice = actions.onPractice,
            onAnother = actions.onAnother,
            modifier = modifier,
            milestones = state.milestones,
            arriving = arriving,
            onShare = { sharing = true }.takeIf { state.shareable },
        ) {
            if (state.mode == SlideMode.CLASSIC) EndHow(classicHow(state.game))
            end.way?.let { Way(it, named = end.line !is EndLine.TheWay) }
        }
    }
    if (sharing && state.shareable) {
        ShareSheet(
            spec = pictureSpec(state.game),
            text = shareText(state.game),
            onDismiss = { sharing = false },
            line = stringResource(R.string.slide_share_line),
            description = stringResource(R.string.slide_share_picture_description),
        )
    }
}

/** The classic's result: "Score 3,544 · Highest tile 256 · 293 moves", broken only after a dot. */
@Composable
private fun classicHow(game: SlideState): String = stringResource(
    R.string.slide_how_classic,
    numberFormat().format(game.score),
    game.top.toString(),
    movesText(game.moves),
).brokenAtDots()

/** "293 moves", the count written as the language writes it. */
@Composable
internal fun movesText(moves: Int): String =
    pluralStringResource(R.plurals.slide_moves, moves, numberFormat().format(moves))

/**
 * The fewest way, its pushes as arrows, read as words: "left, up, left" (PLANNING.md §7.25). Under a
 * win it is [named] by its own line; when the way is what ends the game, the end's line names it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Way(way: List<Push>, named: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (named) {
            Text(
                text = pluralStringResource(R.plurals.slide_the_way, way.size, way.size),
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        val read = wayRead(LocalResources.current, way)
        FlowRow(
            Modifier.testTag(SlideTags.WAY).clearAndSetSemantics { contentDescription = read },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (push in way) Icon(arrowOf(push), contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}

/**
 * What comes next in the game's own words: in Italian and in Spanish a Problem and a board to empty
 * have not one gender; the classic's next one is "A new game".
 */
private fun nextWords(mode: SlideMode): NextWords = when (mode) {
    SlideMode.CLASSIC -> NextWords(another = R.string.slide_new_game)

    SlideMode.DAY -> NextWords()

    SlideMode.PROBLEM -> NextWords(another = R.string.slide_next_another_problem)

    SlideMode.QUOTIENTS ->
        NextWords(practice = R.string.slide_next_practice_board, another = R.string.slide_next_another_board)
}

/** What is brought into sight as the end comes: its line and its number, the board staying over them. */
private val END_HEAD = 200.dp
