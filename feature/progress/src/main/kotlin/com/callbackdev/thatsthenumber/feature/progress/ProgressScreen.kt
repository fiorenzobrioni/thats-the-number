package com.callbackdev.thatsthenumber.feature.progress

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The progress page (PLANNING.md §7.17), drawn from [state]: the top bar, the streaks, a game's
 * statistics at a level, the milestones, and the way to your data. One column that scrolls, centred on an open foldable.
 * Nothing moves when it is drawn: a game or a level chosen changes the distribution in place, its
 * bars growing or shrinking into the new ones; under reduced motion the new figures fade in.
 */
@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onBack: () -> Unit,
    onKind: (GameKind) -> Unit,
    onLevel: (Level) -> Unit,
    onData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        ) {
            TopBar(onBack)
            Column(
                Modifier
                    .fillMaxSize()
                    .testTag(ProgressTags.PAGE)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(pageGutter())
                    .padding(horizontal = ScreenMargin)
                    .padding(top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(SECTION_GAP),
            ) {
                StreaksCard(state.streaks)
                StatisticsCard(state, onKind, onLevel)
                MilestonesCard(state)
                DataCard(onData)
            }
        }
    }
}

/** The page's top: back, and the title, the page's heading. */
@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(ProgressTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.progress_back))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.progress_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
    }
}

/** A section of the page on the family's group ground, its words from the start. */
@Composable
private fun Group(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        content = content,
    )
}

/** A section's line in capitals: drawn so, read as words, and a heading TalkBack can move by. */
@Composable
private fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(locale()),
        style = ThatsTheNumberTheme.type.eyebrow,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.clearAndSetSemantics {
            contentDescription = text
            heading()
        },
    )
}

/**
 * The streaks (PLANNING.md §4.8, §7.17): each game's name, the streak running large, a 0 quiet,
 * and the longest under it. Each game is one sentence: "Target: 4, current streak. 12, longest
 * streak."
 */
@Composable
private fun StreaksCard(streaks: List<StreakUi>) {
    val numbers = numberFormat()
    Group(Modifier.testTag(ProgressTags.STREAKS)) {
        Eyebrow(stringResource(R.string.progress_streaks))
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            streaks.forEach { streak ->
                val name = stringResource(gameName(streak.kind))
                val said = stringResource(R.string.progress_streak_said, name, streak.current, streak.longest)
                Column(
                    Modifier
                        .weight(1f)
                        .testTag(ProgressTags.streak(streak.kind))
                        .clearAndSetSemantics { contentDescription = said },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(name, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                    Text(
                        text = numbers.format(streak.current),
                        style = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = 48.sp, lineHeight = 54.sp),
                        color = if (streak.current == 0) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    Text(
                        text = stringResource(R.string.progress_longest, streak.longest),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * A game's statistics at a level (PLANNING.md §4.8, §7.17): the two games and the three levels as
 * segments, then the sentence, the share found, the games of the day and the free ones when there
 * are both, the distribution with the latest game's row lit, and Target's games counted apart. With
 * nothing played at all, the sentence that says how they gather, alone.
 */
@Composable
private fun StatisticsCard(state: ProgressUiState, onKind: (GameKind) -> Unit, onLevel: (Level) -> Unit) {
    Group(Modifier.testTag(ProgressTags.STATISTICS)) {
        if (state.nothingPlayed) {
            Text(
                text = stringResource(R.string.progress_nothing),
                style = MaterialTheme.typography.bodyLarge.balanced(),
                modifier = Modifier.testTag(ProgressTags.NOTHING),
            )
            return@Group
        }
        ChoiceSegments(
            options = GameKind.entries,
            selected = state.kind,
            label = { stringResource(gameName(it)) },
            onSelect = onKind,
            tag = ProgressTags::kind,
        )
        Spacer(Modifier.height(8.dp))
        ChoiceSegments(
            options = Level.entries,
            selected = state.level,
            label = { stringResource(levelName(it)) },
            onSelect = onLevel,
            tag = ProgressTags::level,
        )
        Spacer(Modifier.height(16.dp))
        val reduced = reducedMotion()
        // The figures change in place, the bars growing into their new lengths; under reduced
        // motion a game or a level chosen fades its figures in instead.
        AnimatedContent(
            targetState = state,
            contentKey = { if (reduced) it.kind to it.level else Unit },
            transitionSpec = { fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade()) },
            label = "statistics",
        ) { shown ->
            Figures(shown, reduced)
        }
    }
}

@Composable
private fun Figures(state: ProgressUiState, reduced: Boolean) {
    val statistics = state.statistics
    Column(Modifier.fillMaxWidth()) {
        val share = state.share
        if (share == null) {
            Text(
                text = stringResource(R.string.progress_level_nothing),
                style = MaterialTheme.typography.bodyLarge.balanced(),
                modifier = Modifier.testTag(ProgressTags.LEVEL_NOTHING),
            )
        } else {
            Text(
                text = pluralStringResource(
                    R.plurals.progress_sentence,
                    statistics.won,
                    stringResource(gameName(state.kind)),
                    stringResource(levelName(state.level)),
                    statistics.won,
                    statistics.played,
                ),
                style = MaterialTheme.typography.bodyLarge.balanced(),
            )
            Spacer(Modifier.height(12.dp))
            val shareText = percent(share)
            val shareLine = stringResource(R.string.progress_share)
            Column(
                Modifier
                    .fillMaxWidth()
                    .testTag(ProgressTags.SHARE)
                    .clearAndSetSemantics { contentDescription = "$shareText, $shareLine" },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(shareText, style = ThatsTheNumberTheme.type.heroNumber)
                Text(
                    text = shareLine,
                    style = MaterialTheme.typography.bodyLarge.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (state.bothModes) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.progress_modes, statistics.dailies, statistics.free),
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(ProgressTags.MODES),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Eyebrow(
            stringResource(
                if (state.kind ==
                    GameKind.TARGET
                ) {
                    R.string.progress_built_in
                } else {
                    R.string.progress_found_in
                },
            ),
        )
        Spacer(Modifier.height(12.dp))
        Distribution(state, reduced, Modifier.testTag(ProgressTags.DISTRIBUTION))
        if (state.kind == GameKind.TARGET && share != null) {
            Spacer(Modifier.height(20.dp))
            Eyebrow(stringResource(R.string.progress_apart))
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.progress_apart_line, statistics.withHelp, statistics.shortest),
                style = MaterialTheme.typography.bodyLarge.balanced(),
                modifier = Modifier.testTag(ProgressTags.APART),
            )
        }
    }
}

/**
 * The milestones (PLANNING.md §4.8, §7.17): how many are reached, then each with its badge, its
 * name, what it asks, and the day it was reached or how near it is. Recognition, never a key.
 */
@Composable
private fun MilestonesCard(state: ProgressUiState) {
    Group(Modifier.testTag(ProgressTags.MILESTONES)) {
        Eyebrow(stringResource(R.string.progress_milestones))
        Spacer(Modifier.height(8.dp))
        val reached = state.reached
        Text(
            text = if (reached == 0) {
                stringResource(R.string.progress_milestones_none)
            } else {
                pluralStringResource(R.plurals.progress_milestones_sentence, reached, reached, state.milestones.size)
            },
            style = MaterialTheme.typography.bodyLarge.balanced(),
        )
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.milestones.forEach { MilestoneRow(it, state.today) }
        }
    }
}

/** The way to your data (PLANNING.md §7.17, §7.18): a copy to keep, or one to bring back. */
@Composable
private fun DataCard(onData: () -> Unit) {
    Group(Modifier.testTag(ProgressTags.DATA)) {
        Eyebrow(stringResource(R.string.progress_data))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.progress_data_line),
            style = MaterialTheme.typography.bodyLarge.balanced(),
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onData,
            colors = inkButtonColors(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag(ProgressTags.OPEN_DATA),
        ) {
            Text(stringResource(R.string.progress_data_open), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** What the tests find the page's parts by. */
object ProgressTags {
    const val PAGE = "progress_page"
    const val BACK = "progress_back"
    const val STREAKS = "progress_streaks"
    const val STATISTICS = "progress_statistics"
    const val NOTHING = "progress_nothing"
    const val LEVEL_NOTHING = "progress_level_nothing"
    const val SHARE = "progress_share"
    const val MODES = "progress_modes"
    const val DISTRIBUTION = "progress_distribution"
    const val APART = "progress_apart"
    const val MILESTONES = "progress_milestones"
    const val DATA = "progress_data"
    const val OPEN_DATA = "progress_open_data"

    fun streak(kind: GameKind) = "progress_streak_${kind.name.lowercase()}"

    fun kind(kind: GameKind) = "progress_kind_${kind.name.lowercase()}"

    fun level(level: Level) = "progress_level_${level.name.lowercase()}"

    /** A row of the distribution, by its moves; "x" for the games not found. */
    fun row(moves: Int?) = "progress_row_${moves ?: "x"}"

    fun milestone(name: String) = "progress_milestone_${name.lowercase()}"
}

private val SECTION_GAP = 16.dp
