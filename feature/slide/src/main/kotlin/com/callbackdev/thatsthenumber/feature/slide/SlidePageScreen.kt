package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.slideGamesName
import com.callbackdev.thatsthenumber.core.designsystem.words.slideModeName
import com.callbackdev.thatsthenumber.core.domain.slide.SlideStanding
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What a touch on Slide's page asks of its view model. */
class SlidePageActions(
    val onBack: () -> Unit = {},
    val onMake: () -> Unit = {},
    val onMakePractice: () -> Unit = {},
    val onPuzzle: (SlideMode, Level) -> Unit = { _, _ -> },
    val onLevel: (SlideMode, Level) -> Unit = { _, _ -> },
    val onTakeUpFree: (SlideMode) -> Unit = {},
    val onNewFree: (SlideMode) -> Unit = {},
    val onClassic: () -> Unit = {},
    val onNewClassic: () -> Unit = {},
)

/**
 * Slide's page (PLANNING.md §7.24), drawn from [state], one column that scrolls: its sentence, Make
 * the 256, the day's three Problems and the free ones, Quotients the same, the classic. At rest when
 * it is drawn. Its buttons are the page's ink: the pavone's is the start page's alone (§7.13).
 */
@Composable
fun SlidePageScreen(state: SlidePageUiState, actions: SlidePageActions, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopBar(actions.onBack)
            Column(
                Modifier
                    .fillMaxSize()
                    .testTag(SlidePageTags.PAGE)
                    .verticalScroll(rememberScrollState())
                    .padding(pageGutter(sideInsets = false))
                    .padding(horizontal = ScreenMargin)
                    .padding(top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.slide_page_line),
                    style = MaterialTheme.typography.bodyLarge.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                state.make?.let { MakeCard(it, actions) }
                PuzzlesCard(state.problems, actions)
                PuzzlesCard(state.quotients, actions)
                ClassicCard(state.classic, actions)
            }
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(PageTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(DSR.string.page_back))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(DSR.string.slide_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
    }
}

/** A card of the page: its eyebrow, a heading, its line, and what it holds. */
@Composable
private fun Card(title: String, line: String, tag: String, content: @Composable ColumnScope.() -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(tag)
            .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
            .padding(horizontal = 12.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = title
                heading()
            },
        )
        Spacer(Modifier.height(8.dp))
        Quiet(line)
        content()
    }
}

/** Make the 256 (PLANNING.md §7.24): how it stands today, and its one button. */
@Composable
private fun MakeCard(make: MakeUi, actions: SlidePageActions) {
    Card(
        title = stringResource(R.string.slide_page_make, make.number),
        line = stringResource(R.string.slide_page_make_line),
        tag = SlidePageTags.MAKE,
    ) {
        Spacer(Modifier.height(12.dp))
        Standing(makeStanding(LocalResources.current, make))
        Spacer(Modifier.height(14.dp))
        when (make.standing) {
            SlideStanding.WAITING -> Main(stringResource(R.string.slide_play), actions.onMake, SlidePageTags.MAKE_PLAY)

            SlideStanding.UNDER_WAY ->
                Main(stringResource(R.string.slide_take_up), actions.onMake, SlidePageTags.MAKE_PLAY)

            SlideStanding.WON, SlideStanding.LOST -> Second(
                stringResource(DSR.string.next_practice),
                actions.onMakePractice,
                SlidePageTags.MAKE_PRACTICE,
            )
        }
    }
}

/**
 * The Problems, or Quotients (PLANNING.md §7.24): the day's three as rows, then under a hairline the
 * free ones, their level kept at a touch, one under way at a time.
 */
@Composable
private fun PuzzlesCard(puzzles: PuzzlesUi, actions: SlidePageActions) {
    val mode = puzzles.mode
    val problems = mode == SlideMode.PROBLEM
    Card(
        title = stringResource(slideGamesName(mode)),
        line = stringResource(if (problems) R.string.slide_page_problems_line else R.string.slide_page_quotients_line),
        tag = SlidePageTags.puzzles(mode),
    ) {
        if (puzzles.rows.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in puzzles.rows) PuzzleRow(row, onClick = { actions.onPuzzle(mode, row.level) })
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(16.dp))
        ChoiceSegments(
            options = Level.entries,
            selected = puzzles.level,
            label = { stringResource(levelName(it)) },
            onSelect = { actions.onLevel(mode, it) },
            tag = { SlidePageTags.level(mode, it) },
        )
        Spacer(Modifier.height(14.dp))
        val level = stringResource(levelName(puzzles.level))
        val underWay = puzzles.underWay
        if (underWay == null) {
            val another = if (problems) R.string.slide_free_another_problem else R.string.slide_free_another_board
            Main(stringResource(another, level), { actions.onNewFree(mode) }, SlidePageTags.free(mode))
        } else {
            Quiet(
                pluralStringResource(
                    if (problems) R.plurals.slide_free_under_way_problem else R.plurals.slide_free_under_way_board,
                    underWay.moves,
                    stringResource(levelName(underWay.level)),
                    underWay.moves,
                ),
            )
            Spacer(Modifier.height(14.dp))
            val takeUp = if (problems) R.string.slide_free_take_up_problem else R.string.slide_free_take_up_board
            Main(stringResource(takeUp), { actions.onTakeUpFree(mode) }, SlidePageTags.takeUp(mode))
            Spacer(Modifier.height(8.dp))
            val new = if (problems) R.string.slide_free_new_problem else R.string.slide_free_new_board
            Second(stringResource(new, level), { actions.onNewFree(mode) }, SlidePageTags.free(mode))
        }
    }
}

/**
 * One of the day's three (PLANNING.md §7.24): its level over what it asks, how it stands at its end,
 * a chevron. The whole row is the button, heard as one sentence: "Problem, Advanced: solved in 10."
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PuzzleRow(row: PuzzleRowUi, onClick: () -> Unit) {
    val resources = LocalResources.current
    val level = stringResource(levelName(row.level))
    val standing = rowStanding(resources, row)
    val said = rowRead(resources, stringResource(slideModeName(row.mode)), level, standing)
    Row(
        Modifier
            .fillMaxWidth()
            .testTag(SlidePageTags.row(row.mode, row.level))
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics { contentDescription = said }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Side by side while both fit; at a large text size the standing goes under the name.
        FlowRow(
            modifier = Modifier.weight(1f).clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.padding(end = 8.dp)) {
                Text(level, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (row.mode == SlideMode.PROBLEM) {
                        stringResource(R.string.slide_row_problem, row.fewest, row.allowed)
                    } else {
                        stringResource(R.string.slide_row_quotients, row.tiles)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = standing.brokenAtDots(),
                style = MaterialTheme.typography.labelLarge,
                color = if (row.standing == SlideStanding.WON || row.standing == SlideStanding.UNDER_WAY) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        Icon(
            GameIcons.Open,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** The classic (PLANNING.md §7.24): its records, the one under way, a new one asked about over it. */
@Composable
private fun ClassicCard(classic: ClassicUi, actions: SlidePageActions) {
    Card(
        title = stringResource(DSR.string.slide_mode_classic),
        line = stringResource(R.string.slide_page_classic_line),
        tag = SlidePageTags.CLASSIC,
    ) {
        Spacer(Modifier.height(12.dp))
        val score = classic.bestScore
        val underWay = classic.underWay
        when {
            score != null -> Standing(
                stringResource(
                    R.string.slide_classic_best,
                    numberFormat().format(score),
                    (classic.highest ?: 0).toString(),
                ),
            )

            // With a first game under way there is one: its own sentence says it.
            underWay == null -> Quiet(stringResource(R.string.slide_classic_none))
        }
        if (underWay != null) {
            Quiet(stringResource(R.string.slide_classic_under_way, numberFormat().format(underWay)).brokenAtDots())
        }
        Spacer(Modifier.height(14.dp))
        Main(
            stringResource(if (underWay == null) R.string.slide_play else R.string.slide_take_up),
            actions.onClassic,
            SlidePageTags.CLASSIC_PLAY,
        )
        if (underWay != null) {
            Spacer(Modifier.height(8.dp))
            Second(stringResource(R.string.slide_new_game), actions.onNewClassic, SlidePageTags.CLASSIC_NEW)
        }
    }
}

/** How a card stands, in the page's ink, broken only after a dot. */
@Composable
private fun Standing(text: String) = Text(
    text = text.brokenAtDots(),
    style = MaterialTheme.typography.titleMedium.balanced(),
    textAlign = TextAlign.Center,
    modifier = Modifier.padding(horizontal = 8.dp),
)

@Composable
private fun Quiet(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.bodyMedium.balanced(),
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    modifier = Modifier.padding(horizontal = 8.dp),
)

/** A card's first button. */
@Composable
private fun Main(text: String, onClick: () -> Unit, tag: String) = Button(
    onClick = onClick,
    colors = inkButtonColors(),
    modifier = Modifier.heightIn(min = 56.dp).testTag(tag),
) {
    Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
}

/** A card's second button, quiet. */
@Composable
private fun Second(text: String, onClick: () -> Unit, tag: String) = OutlinedButton(
    onClick = onClick,
    modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
) {
    Text(text, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
}

/** What the tests find the page's parts by. */
object SlidePageTags {
    const val PAGE = "slides_page"
    const val MAKE = "slides_make"
    const val MAKE_PLAY = "slides_make_play"
    const val MAKE_PRACTICE = "slides_make_practice"
    const val CLASSIC = "slides_classic"
    const val CLASSIC_PLAY = "slides_classic_play"
    const val CLASSIC_NEW = "slides_classic_new"

    fun puzzles(mode: SlideMode) = "slides_${mode.name.lowercase()}"

    fun row(mode: SlideMode, level: Level) = "slides_row_${mode.name.lowercase()}_${level.name.lowercase()}"

    fun level(mode: SlideMode, level: Level) = "slides_level_${mode.name.lowercase()}_${level.name.lowercase()}"

    /** "Another one", or "A new one" over one under way. */
    fun free(mode: SlideMode) = "slides_free_${mode.name.lowercase()}"

    fun takeUp(mode: SlideMode) = "slides_take_up_${mode.name.lowercase()}"
}
