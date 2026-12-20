package com.callbackdev.thatsthenumber.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceRow
import com.callbackdev.thatsthenumber.core.designsystem.components.GameTile
import com.callbackdev.thatsthenumber.core.designsystem.components.TileLook
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level

/** The first run's pages (PLANNING.md §7.20), in their order. */
enum class OnboardingStep {
    WELCOME,
    LEVEL,
    FIRST_GAME,
}

/**
 * The first run, from its model. [onDone] hears the guided game's id, to open over the start page,
 * or null when the player knows the game and goes to the start page.
 */
@Composable
fun OnboardingRoute(onDone: (Long?) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<OnboardingViewModel>()
    val finishing by viewModel.isFinishing.collectAsStateWithLifecycle()
    OnboardingRun(
        finishing = finishing,
        onKeepLevel = viewModel::keepLevel,
        onFinish = { guided -> viewModel.finish(guided, onDone) },
        modifier = modifier,
    )
}

/**
 * The run's own state: the page it stands on and the level chosen, kept through the process gone,
 * so the run starts again where it was (PLANNING.md §4.12). "Continue" keeps the level ([onKeepLevel]);
 * the last page ends the run ([onFinish], with the guided game or not).
 */
@Composable
internal fun OnboardingRun(
    finishing: Boolean,
    onKeepLevel: (Level) -> Unit,
    onFinish: (guided: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableStateOf(OnboardingStep.WELCOME) }
    var level by rememberSaveable { mutableStateOf(Level.INTERMEDIATE) }
    OnboardingScreen(
        step = step,
        level = level,
        finishing = finishing,
        actions = OnboardingActions(
            next = {
                if (step == OnboardingStep.LEVEL) onKeepLevel(level)
                step = OnboardingStep.entries.getOrElse(step.ordinal + 1) { step }
            },
            back = { step = OnboardingStep.entries.getOrElse(step.ordinal - 1) { step } },
            level = { level = it },
            finish = onFinish,
        ),
        modifier = modifier,
    )
}

/** What the pages can ask for, as functions: the screen is a plain composable a test can draw. */
class OnboardingActions(
    val next: () -> Unit = {},
    val back: () -> Unit = {},
    val level: (Level) -> Unit = {},
    /** The run's end: with the guided first game (true), or straight to the start page. */
    val finish: (guided: Boolean) -> Unit = {},
)

/**
 * The first run in the family's frame (PLANNING.md §7.20, as the twin's): one page at a time, its
 * words centred above one wide ink button that stands in the same place on every page, the quiet
 * way past under it on the last; at the top a row of three small tiles that says where the run
 * stands. A page arrives sliding a sixth of the width with a fade, a fade alone under reduced
 * motion; the system's back goes a page back. On an open foldable the pages are a centred column.
 * Nothing is asked that the run does not use.
 */
@Composable
fun OnboardingScreen(
    step: OnboardingStep,
    level: Level,
    actions: OnboardingActions,
    modifier: Modifier = Modifier,
    finishing: Boolean = false,
) {
    val reduced = reducedMotion()
    val gutter = pageGutter(sideInsets = false)
    val count = OnboardingStep.entries.size
    BackHandler(enabled = step != OnboardingStep.WELCOME, onBack = actions.back)
    Surface(modifier.fillMaxSize().testTag(OnboardingTags.ROOT)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            StepTiles(current = step.ordinal, count = count, modifier = Modifier.padding(top = 20.dp))
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (reduced) {
                        fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
                    } else {
                        val sign = if (targetState.ordinal > initialState.ordinal) 1 else -1
                        val enter = fadeIn(ThatsTheNumberMotion.spatial()) +
                            slideInHorizontally(ThatsTheNumberMotion.spatial()) { sign * it / PAGE_SLIDE }
                        val exit = fadeOut(ThatsTheNumberMotion.spatial()) +
                            slideOutHorizontally(ThatsTheNumberMotion.spatial()) { -sign * it / PAGE_SLIDE }
                        enter togetherWith exit
                    }
                },
                label = "firstRun",
                modifier = Modifier.weight(1f),
            ) { page ->
                // The page's words, centred in the room above the buttons; a page taller than the
                // room (twice the text size, a small phone) scrolls from its top.
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val room = maxHeight
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag(OnboardingTags.PAGE)
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = room)
                            .padding(gutter)
                            .padding(horizontal = PAGE_MARGIN, vertical = 24.dp),
                    ) {
                        val where = stringResource(R.string.onboarding_progress, page.ordinal + 1, count)
                        when (page) {
                            OnboardingStep.WELCOME -> WelcomePage(where)
                            OnboardingStep.LEVEL -> LevelPage(level, actions.level, where)
                            OnboardingStep.FIRST_GAME -> FirstGamePage(where)
                        }
                    }
                }
            }
            Box(Modifier.padding(gutter)) { BottomBar(step, finishing, actions) }
        }
    }
}

/**
 * Where the run stands (PLANNING.md §7.20), drawn with the game's colours: a small tile a page, the
 * page's own in amber as a number chosen, those passed in the ink blue, those to come an outline.
 * TalkBack hears it with each page's heading instead ("Step 2 of 3").
 */
@Composable
private fun StepTiles(current: Int, count: Int, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    val outline = MaterialTheme.colorScheme.outline
    // On a dark page the ink blue carries its rim, as the game's tiles do.
    val rim = numberRim() ?: Color.Transparent
    Row(
        modifier
            .fillMaxWidth()
            .testTag(OnboardingTags.STEPS)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) { i ->
            val ground by animateColorAsState(
                when {
                    i < current -> PieceColors.Number
                    i == current -> PieceColors.Chosen
                    else -> Color.Transparent
                },
                ThatsTheNumberMotion.effects(reduced),
                label = "stepGround",
            )
            val frame by animateColorAsState(
                when {
                    i > current -> outline
                    i < current -> rim
                    else -> Color.Transparent
                },
                ThatsTheNumberMotion.effects(reduced),
                label = "stepFrame",
            )
            Box(
                Modifier
                    .size(STEP_TILE)
                    .clip(StepShape)
                    .background(ground)
                    .border(1.5.dp, frame, StepShape),
            )
        }
    }
}

/**
 * The buttons under every page: one wide ink button that moves on, in the same place on every page,
 * and on the run's last page the quiet way past the guided game. The way back is the system's.
 */
@Composable
private fun BottomBar(step: OnboardingStep, finishing: Boolean, actions: OnboardingActions) {
    val last = step == OnboardingStep.FIRST_GAME
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = PAGE_MARGIN, end = PAGE_MARGIN, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val label = when (step) {
            OnboardingStep.WELCOME -> R.string.onboarding_begin
            OnboardingStep.LEVEL -> R.string.onboarding_continue
            OnboardingStep.FIRST_GAME -> R.string.onboarding_play_first
        }
        Button(
            onClick = if (last) ({ actions.finish(true) }) else actions.next,
            enabled = !finishing,
            colors = inkButtonColors(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag(OnboardingTags.PRIMARY),
        ) {
            Text(stringResource(label), textAlign = TextAlign.Center)
        }
        if (last) {
            TextButton(
                onClick = { actions.finish(false) },
                enabled = !finishing,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(OnboardingTags.SKIP),
            ) {
                Text(stringResource(R.string.onboarding_skip), textAlign = TextAlign.Center)
            }
        } else {
            // The same height, so the wide button stays in its place from page to page.
            Spacer(Modifier.height(48.dp))
        }
    }
}

/** A page's heading, announced with where the run stands ([where]). */
private fun Modifier.stepHeading(where: String): Modifier = semantics {
    heading()
    stateDescription = where
}

@Composable
private fun PageTitle(text: String, where: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium.balanced(),
        textAlign = TextAlign.Center,
        modifier = Modifier.stepHeading(where),
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun PageBody(text: String) {
    Text(
        text = text,
        // Centred, so balanced: a centred paragraph with one word on its last line reads as a slip.
        style = MaterialTheme.typography.bodyLarge.balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/**
 * The welcome (PLANNING.md §7.20): the mark drawn with the game's own tiles, at rest; the name, the
 * page's heading, and the subtitle; three promises, each a title and its line.
 */
@Composable
private fun WelcomePage(where: String) {
    val locale = LocalConfiguration.current.locales[0]
    Mark()
    Spacer(Modifier.height(32.dp))
    val name = stringResource(R.string.onboarding_name)
    Text(
        text = name.uppercase(locale),
        style = ThatsTheNumberTheme.type.wordmark,
        textAlign = TextAlign.Center,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = name
            heading()
            stateDescription = where
        },
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.onboarding_subtitle),
        style = MaterialTheme.typography.bodyLarge.balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(32.dp))
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Promise(R.string.onboarding_promise_daily, R.string.onboarding_promise_daily_line)
        Promise(R.string.onboarding_promise_true, R.string.onboarding_promise_true_line)
        Promise(R.string.onboarding_promise_nothing, R.string.onboarding_promise_nothing_line)
    }
}

/**
 * The mark (PLANNING.md §7.10) in the game's pieces: 2 and 3 side by side, and on them the 6 they
 * make in amber, turned as if just set down. Drawn at rest, as a page is; a picture TalkBack passes.
 */
@Composable
private fun Mark() {
    val gap = MARK_TILE * MARK_GAP
    Box(
        Modifier
            .size(width = MARK_TILE * 2 + gap, height = MARK_TILE * 2 + gap)
            .testTag(OnboardingTags.MARK)
            .clearAndSetSemantics {},
    ) {
        val numbers = numberFormat()
        GameTile(numbers.format(2), TileLook.NUMBER, Modifier.align(Alignment.BottomStart), size = MARK_TILE)
        GameTile(numbers.format(3), TileLook.NUMBER, Modifier.align(Alignment.BottomEnd), size = MARK_TILE)
        GameTile(
            numbers.format(6),
            TileLook.FOUND,
            Modifier
                .align(Alignment.TopCenter)
                .rotate(MARK_TURN),
            size = MARK_TILE,
        )
    }
}

@Composable
private fun Promise(@StringRes title: Int, @StringRes line: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(line),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * The level (PLANNING.md §7.20; Open 59): one choice for both games, each level with a line said for
 * both, Intermediate chosen until changed.
 */
@Composable
private fun LevelPage(level: Level, onPick: (Level) -> Unit, where: String) {
    PageTitle(stringResource(R.string.onboarding_level_title), where)
    PageBody(stringResource(R.string.onboarding_level_body))
    Spacer(Modifier.height(24.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Level.entries.forEach { option ->
            ChoiceRow(
                title = stringResource(levelName(option)),
                line = stringResource(levelLine(option)),
                selected = option == level,
                onClick = { onPick(option) },
                modifier = Modifier.testTag(OnboardingTags.level(option)),
            )
        }
    }
}

/**
 * The first game (PLANNING.md §7.20; Open 65): its title and line, and under them the guided game
 * at rest, drawn with the game's pieces, the target over its four numbers, so the page shows what its
 * button opens. The picture is the button's to say; TalkBack passes it.
 */
@Composable
private fun FirstGamePage(where: String) {
    PageTitle(stringResource(R.string.onboarding_first_title), where)
    PageBody(stringResource(R.string.onboarding_first_body))
    Spacer(Modifier.height(28.dp))
    GuidedAtRest()
}

@Composable
private fun GuidedAtRest() {
    val locale = LocalConfiguration.current.locales[0]
    val numbers = numberFormat()
    val puzzle = Guided.PUZZLE
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(OnboardingTags.GUIDED)
            .clearAndSetSemantics {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(PanelShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(gameName(GameKind.TARGET)).uppercase(locale),
                style = ThatsTheNumberTheme.type.eyebrow,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            val hero = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = TARGET_SIZE, lineHeight = TARGET_LINE)
            Text(
                text = numbers.format(puzzle.target),
                style = hero,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(minFontSize = TARGET_MIN, maxFontSize = TARGET_SIZE),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) {
            for (number in puzzle.numbers) {
                GameTile(numbers.format(number), TileLook.NUMBER, size = GUIDED_TILE)
            }
        }
    }
}

/** A level's line on the run's level page, said for both games. */
@StringRes
private fun levelLine(level: Level): Int = when (level) {
    Level.BASE -> R.string.onboarding_level_base_line
    Level.INTERMEDIATE -> R.string.onboarding_level_intermediate_line
    Level.ADVANCED -> R.string.onboarding_level_advanced_line
}

/** What the tests find the run's parts by. */
object OnboardingTags {
    const val ROOT = "onboarding"
    const val PAGE = "onboarding_page"
    const val STEPS = "onboarding_steps"
    const val PRIMARY = "onboarding_primary"
    const val SKIP = "onboarding_skip"
    const val MARK = "onboarding_mark"
    const val GUIDED = "onboarding_guided"

    fun level(level: Level) = "onboarding_level_${level.name.lowercase()}"
}

/** A page slides by this share of its width as it arrives or leaves, as the shell's do. */
private const val PAGE_SLIDE = 6

private val PAGE_MARGIN = ScreenMargin + 8.dp
private val STEP_TILE = 12.dp
private val StepShape = RoundedCornerShape(percent = TILE_CORNER_PERCENT)

/** The mark's tiles: their side, the gap between them as a share of it, and the last one's turn. */
private val MARK_TILE = 64.dp
private const val MARK_GAP = 0.166f
private const val MARK_TURN = 10f

/** The guided game at rest: its target's panel and its tiles, as Target's page draws them. */
private val PanelShape = RoundedCornerShape(20.dp)
private val TARGET_SIZE = 52.sp
private val TARGET_LINE = 56.sp
private val TARGET_MIN = 28.sp
private val GUIDED_TILE = 56.dp
private val TILE_GAP = 12.dp
