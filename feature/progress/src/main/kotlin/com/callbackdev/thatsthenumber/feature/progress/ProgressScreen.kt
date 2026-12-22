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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.components.SegmentsBlock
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
import com.callbackdev.thatsthenumber.core.designsystem.words.slideGamesName
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode

/**
 * The progress page (PLANNING.md §7.17), drawn from [state]: the top bar, the streaks, a game's
 * statistics, the milestones, and the way to your data. One column that scrolls, centred on an open foldable.
 * Nothing moves when it is drawn: a game or a level chosen changes the distribution in place, its
 * bars growing or shrinking into the new ones; under reduced motion the new figures fade in.
 */
@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onBack: () -> Unit,
    onGame: (ProgressGame) -> Unit,
    onMode: (SlideMode) -> Unit,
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
                StatisticsCard(state, onGame, onMode, onLevel)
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
    val style = MaterialTheme.typography.titleSmall
    val measurer = rememberTextMeasurer()
    // A name's line at its full size, as it is drawn.
    val line = with(LocalDensity.current) {
        measurer.measure(stringResource(gameName(GameKind.TARGET)), style, softWrap = false).size.height.toDp()
    }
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
                    // One word, never broken: a long one steps down to fit its half of a small phone.
                    Text(
                        text = name,
                        style = style,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = SMALLEST_NAME, maxFontSize = style.fontSize),
                        // A line's own height whatever its size, so the two figures stand level.
                        modifier = Modifier
                            .height(line)
                            .wrapContentHeight(unbounded = true),
                    )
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
 * A game's statistics (PLANNING.md §4.8, §7.17): the four games in a block of two rows (Open 96),
 * Slide's four modes in another while it is the one shown (Open 80), and the three levels of what is
 * played at one; then its figures, [DailyFigures], [SlideFigures] or [LatticeFigures]. With nothing
 * played at all, the sentence that says how they gather, alone.
 */
@Composable
private fun StatisticsCard(
    state: ProgressUiState,
    onGame: (ProgressGame) -> Unit,
    onMode: (SlideMode) -> Unit,
    onLevel: (Level) -> Unit,
) {
    Group(Modifier.testTag(ProgressTags.STATISTICS)) {
        if (state.nothingPlayed) {
            Text(
                text = stringResource(R.string.progress_nothing),
                style = MaterialTheme.typography.bodyLarge.balanced(),
                modifier = Modifier.testTag(ProgressTags.NOTHING),
            )
            return@Group
        }
        SegmentsBlock(
            options = ProgressGame.entries,
            selected = state.game,
            label = { stringResource(progressGameName(it)) },
            onSelect = onGame,
            tag = ProgressTags::game,
        )
        val shown = state.shown
        if (shown is SlideStatisticsUi) {
            Spacer(Modifier.height(8.dp))
            SegmentsBlock(
                options = SlideMode.entries,
                selected = shown.mode,
                label = { stringResource(slideGamesName(it)) },
                onSelect = onMode,
                tag = ProgressTags::mode,
            )
        }
        shown.level?.let { level ->
            Spacer(Modifier.height(8.dp))
            ChoiceSegments(
                options = Level.entries,
                selected = level,
                label = { stringResource(levelName(it)) },
                onSelect = onLevel,
                tag = ProgressTags::level,
            )
        }
        Spacer(Modifier.height(16.dp))
        val reduced = reducedMotion()
        // The figures change in place, the bars growing into their new lengths. Rows that count
        // something else (another mode of Slide's, the Lattice's numbers, or a daily game after them) fade in instead, as
        // every choice does under reduced motion, where the card takes its new height at once.
        AnimatedContent(
            targetState = shown,
            contentKey = {
                val rows: Any? = when (it) {
                    is SlideStatisticsUi -> it.mode
                    is LatticeStatisticsUi -> ProgressGame.LATTICE
                    is DailyStatisticsUi -> null
                }
                if (reduced) Triple(rows, (it as? DailyStatisticsUi)?.kind, it.level) else rows
            },
            transitionSpec = {
                val fade = fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
                if (reduced) fade.using(null) else fade
            },
            label = "statistics",
        ) { figures ->
            when (figures) {
                is DailyStatisticsUi -> DailyFigures(figures, reduced)
                is SlideStatisticsUi -> SlideFigures(figures, reduced)
                is LatticeStatisticsUi -> LatticeFigures(figures, reduced)
            }
        }
    }
}

/**
 * Target's or the Riddle's figures at a level: the sentence, the share found, the games of the day
 * and the free ones when there are both, the distribution with the latest game's row lit, and
 * Target's games counted apart.
 */
@Composable
private fun DailyFigures(shown: DailyStatisticsUi, reduced: Boolean) {
    val statistics = shown.statistics
    Column(Modifier.fillMaxWidth()) {
        val share = shown.share
        if (share == null) {
            Sentence(stringResource(R.string.progress_level_nothing), Modifier.testTag(ProgressTags.LEVEL_NOTHING))
        } else {
            Sentence(
                pluralStringResource(
                    R.plurals.progress_sentence,
                    statistics.won,
                    stringResource(gameName(shown.kind)),
                    stringResource(levelName(shown.level)),
                    statistics.won,
                    statistics.played,
                ),
            )
            Spacer(Modifier.height(12.dp))
            Hero(percent(share), stringResource(R.string.progress_share))
            if (shown.bothModes) {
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
        val target = shown.kind == GameKind.TARGET
        Eyebrow(stringResource(if (target) R.string.progress_built_in else R.string.progress_found_in))
        Spacer(Modifier.height(12.dp))
        Distribution(shown, reduced, Modifier.testTag(ProgressTags.DISTRIBUTION))
        if (target && share != null) {
            Spacer(Modifier.height(20.dp))
            Eyebrow(stringResource(R.string.progress_apart))
            Spacer(Modifier.height(8.dp))
            Sentence(
                stringResource(R.string.progress_apart_line, statistics.withHelp, statistics.shortest),
                Modifier.testTag(ProgressTags.APART),
            )
        }
    }
}

/**
 * A mode of Slide's (PLANNING.md §4.10, §7.17; Open 71), in the same frame: its sentence, its share
 * large, or the classic's best score, then its rows, each named in words, the latest game's lit; the
 * classic's highest tile and Make the 256's fewest moves said apart. A free one left is among the
 * games played and in no row (Open 75).
 */
@Composable
private fun SlideFigures(shown: SlideStatisticsUi, reduced: Boolean) {
    val numbers = numberFormat()
    val classic = shown.records.classic
    val day = shown.records.day
    Column(Modifier.fillMaxWidth()) {
        if (shown.empty) {
            val nothing = if (shown.mode.leveled) R.string.progress_level_nothing else R.string.progress_mode_nothing
            Sentence(stringResource(nothing), Modifier.testTag(ProgressTags.LEVEL_NOTHING))
        } else {
            Sentence(slideSentence(shown))
            Spacer(Modifier.height(12.dp))
            when (shown.mode) {
                SlideMode.CLASSIC -> {
                    Hero(numbers.format(classic.bestScore ?: 0), stringResource(R.string.progress_slide_best))
                    Spacer(Modifier.height(12.dp))
                    // A tile's numeral has no thousands separator, on the board and here (§7.2).
                    Sentence(stringResource(R.string.progress_slide_highest, (classic.highest ?: 0).toString()))
                }

                SlideMode.DAY -> Hero(percent(shown.share ?: 0.0), stringResource(R.string.progress_slide_days_share))

                SlideMode.PROBLEM, SlideMode.QUOTIENTS ->
                    Hero(percent(shown.share ?: 0.0), stringResource(R.string.progress_slide_fewest_share))
            }
        }
        Spacer(Modifier.height(20.dp))
        if (shown.mode == SlideMode.CLASSIC) {
            Eyebrow(stringResource(R.string.progress_slide_reached))
            Spacer(Modifier.height(12.dp))
        }
        SlideRows(shown, reduced, Modifier.testTag(ProgressTags.DISTRIBUTION))
        val fewest = day.fewest
        if (shown.mode == SlideMode.DAY && fewest != null) {
            Spacer(Modifier.height(16.dp))
            Sentence(stringResource(R.string.progress_slide_fewest_moves, numbers.format(fewest)))
        }
    }
}

/**
 * The Lattice's figures (PLANNING.md §4.11, §7.17; Open 96), in the same frame: the grids solved, of the
 * ladder's, said and then large; a row a number, the latest's lit; the ones solved without help apart. No
 * share won, since no grid is lost, and no time.
 */
@Composable
private fun LatticeFigures(shown: LatticeStatisticsUi, reduced: Boolean) {
    val records = shown.records
    Column(Modifier.fillMaxWidth()) {
        if (shown.empty) {
            Sentence(stringResource(R.string.progress_lattice_nothing), Modifier.testTag(ProgressTags.LEVEL_NOTHING))
        } else {
            Sentence(
                pluralStringResource(
                    R.plurals.progress_lattice_sentence,
                    records.solved,
                    records.solved,
                    records.grids,
                ),
            )
            Spacer(Modifier.height(12.dp))
            Hero(
                numberFormat().format(records.solved),
                pluralStringResource(R.plurals.progress_lattice_solved, records.solved),
            )
        }
        Spacer(Modifier.height(20.dp))
        LatticeRows(shown, reduced, Modifier.testTag(ProgressTags.DISTRIBUTION))
        if (!shown.empty) {
            Spacer(Modifier.height(20.dp))
            Eyebrow(stringResource(R.string.progress_apart))
            Spacer(Modifier.height(8.dp))
            Sentence(
                stringResource(R.string.progress_lattice_alone, records.withoutHelp),
                Modifier.testTag(ProgressTags.APART),
            )
        }
    }
}

@Composable
private fun Sentence(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = MaterialTheme.typography.bodyLarge.balanced(), modifier = modifier)
}

/** The figure a game's statistics say large, over what it is; one phrase for TalkBack. */
@Composable
private fun Hero(figure: String, line: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(ProgressTags.SHARE)
            .clearAndSetSemantics { contentDescription = "$figure, $line" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val style = ThatsTheNumberTheme.type.heroNumber
        // A score of five or six figures steps down to stay whole on a small phone's large text.
        Text(
            text = figure,
            style = style,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = SMALLEST_FIGURE, maxFontSize = style.fontSize),
        )
        Text(
            text = line,
            style = MaterialTheme.typography.bodyLarge.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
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

    fun game(game: ProgressGame) = "progress_game_${game.name.lowercase()}"

    fun mode(mode: SlideMode) = "progress_mode_${mode.name.lowercase()}"

    fun level(level: Level) = "progress_level_${level.name.lowercase()}"

    /** A row of the distribution, by its moves; "x" for the games not found. */
    fun row(moves: Int?) = "progress_row_${moves ?: "x"}"

    /** A row of Slide's: "progress_slide_256", "progress_slide_made", "progress_slide_one_more". */
    fun row(row: SlideRow) = "progress_slide_" + when (row) {
        is SlideRow.Reached -> row.tile.toString()
        is SlideRow.Day -> if (row.made) "made" else "missed"
        is SlideRow.Puzzle -> row.row.name.lowercase()
    }

    /** A row of the Lattice's, by its number: "progress_lattice_12". */
    fun lattice(number: Int) = "progress_lattice_$number"

    fun milestone(name: String) = "progress_milestone_${name.lowercase()}"
}

private val SECTION_GAP = 16.dp

/** A large figure is drawn no smaller than this to fit whole. */
private val SMALLEST_FIGURE = 24.sp

/** A game's name over its streak, the same way. */
private val SMALLEST_NAME = 7.sp
