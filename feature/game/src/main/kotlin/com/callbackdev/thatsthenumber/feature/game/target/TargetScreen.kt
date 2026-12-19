package com.callbackdev.thatsthenumber.feature.game.target

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameKey
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyGap
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.feature.game.Announcer
import com.callbackdev.thatsthenumber.feature.game.DayLevels
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.LeaveQuestion
import com.callbackdev.thatsthenumber.feature.game.QuietAction
import com.callbackdev.thatsthenumber.feature.game.R
import com.callbackdev.thatsthenumber.feature.game.TopBar
import com.callbackdev.thatsthenumber.feature.game.gameLine
import kotlinx.coroutines.delay

/** What a touch on Target's page asks of its view model. */
class TargetActions(
    val onBack: () -> Unit = {},
    val onNumber: (Int) -> Unit = {},
    val onOperation: (Operation) -> Unit = {},
    val onUndo: () -> Unit = {},
    val onStartAgain: () -> Unit = {},
    val onHelp: () -> Unit = {},
    val onGiveUp: () -> Unit = {},
    val onLevel: (Level) -> Unit = {},
    val onLeave: () -> Unit = {},
    val onKeep: () -> Unit = {},
    val onPractice: () -> Unit = {},
    val onAnother: () -> Unit = {},
)

/**
 * Target's page (PLANNING.md §7.3, §7.5 to §7.8), drawn from its state alone, top to bottom in the
 * page's column: the top bar, a daily's three levels, the rule, the target, the numbers, the
 * operations, the line, the steps, the actions; once the game is over, its table at rest and the
 * end card in the operations' and actions' place. A free game the player wants to leave is asked
 * about there too.
 *
 * Nothing scrolls on a 640dp phone; at a larger text size the column scrolls, and whatever the line
 * says is brought into sight. The page moves with what happens on it and never for its own sake:
 * what it saw when it was drawn is at rest, a game taken up or a page the phone turned. A number
 * found lifts with the target's panel before the end card rises. Under reduced motion every
 * movement is a fade, at the same moment, and nothing waits for one to be known.
 */
@Composable
fun TargetScreen(state: TargetUiState, actions: TargetActions, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    val view = LocalView.current
    // The view's own constants (PLANNING.md §7.7): the phone's setting for touch feedback is
    // followed, and no permission is asked.
    val haptic: (Int) -> Unit = { view.performHapticFeedback(it) }
    val tap: () -> Unit = { haptic(HapticFeedbackConstants.KEYBOARD_TAP) }

    // What the page saw when it was drawn: the moments after it are played here.
    val stepsAtStart = remember { state.equations.size }
    val saidAtStart = remember { state.said?.id }
    val endedHere = remember { !state.finished } && state.finished
    val won = state.status == GameStatus.WON

    // The play leaves when the end card arrives: a number found here lifts first.
    var ending by remember { mutableStateOf(state.finished) }
    var celebrating by remember { mutableStateOf(false) }
    LaunchedEffect(state.finished) {
        if (state.finished && !ending) {
            if (won && !reduced) {
                delay(SETTLE_MILLIS)
                celebrating = true
                delay(LIFT_MILLIS)
            }
            if (won) haptic(HapticFeedbackConstants.CONFIRM)
            ending = true
        }
    }

    // What TalkBack is told (PLANNING.md §7.8): a step, as it is made. The line and the end say
    // what they say in their own live regions.
    var announcement by remember { mutableStateOf("") }
    val lastStep = state.equations.lastOrNull()?.let { equationRead(it) }
    LaunchedEffect(state.equations.size) {
        if (state.equations.size > stepsAtStart && lastStep != null) announcement = lastStep
    }
    LaunchedEffect(state.said?.id) {
        val said = state.said
        if (said != null && said.id != saidAtStart && said.line.refuses) haptic(HapticFeedbackConstants.REJECT)
    }

    Surface(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopBar(gameLine(state.setup, state.practice), actions.onBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val gutter = pageGutter(sideInsets = false)
                val endCard = remember { BringIntoViewRequester() }
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(GameTags.PAGE)
                        .verticalScroll(rememberScrollState())
                        .padding(gutter)
                        .padding(horizontal = ScreenMargin)
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (state.daily) {
                        DayLevels(
                            level = state.level,
                            onLevel = {
                                tap()
                                actions.onLevel(it)
                            },
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                    Text(
                        text = stringResource(R.string.target_rule),
                        style = MaterialTheme.typography.bodyMedium.balanced(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    TargetPanel(state.target, celebrating && !reduced)
                    Spacer(Modifier.height(18.dp))
                    Table(
                        state = state,
                        saidAtStart = saidAtStart,
                        celebrate = celebrating,
                        reduced = reduced,
                        onNumber = {
                            tap()
                            actions.onNumber(it)
                        },
                    )
                    Spacer(Modifier.height(18.dp))
                    when {
                        ending -> {
                            Steps(state)
                            End(state, endedHere, reduced, endCard, actions)
                        }

                        state.asking -> {
                            Steps(state)
                            LeaveQuestion(
                                onLeave = actions.onLeave,
                                onKeep = actions.onKeep,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }

                        else -> Play(state, saidAtStart, reduced, tap, actions)
                    }
                }
                Announcer(announcement)
            }
        }
    }
}

/** The target, large, under its word, on the card's ground: read as one heading. */
@Composable
private fun TargetPanel(target: Int, celebrate: Boolean) {
    val number = numberFormat().format(target)
    val word = stringResource(R.string.target_word)
    val read = stringResource(R.string.target_read, number)
    val locale = LocalConfiguration.current.locales[0]
    val lift = remember { Animatable(0f) }
    val height = with(LocalDensity.current) { PANEL_LIFT.toPx() }
    LaunchedEffect(celebrate) {
        if (celebrate) {
            lift.animateTo(1f, spring(dampingRatio = 1f, stiffness = 900f))
            lift.animateTo(0f, ThatsTheNumberMotion.playful())
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = -lift.value * height }
            .clip(PanelShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(GameTags.TARGET)
            .clearAndSetSemantics {
                contentDescription = read
                heading()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = word.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        val hero = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = TARGET_SIZE, lineHeight = TARGET_LINE)
        Text(
            text = number,
            style = hero,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = TARGET_MIN, maxFontSize = TARGET_SIZE),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** The play: the operations, the line, the steps and the actions. */
@Composable
private fun Play(state: TargetUiState, saidAtStart: Int?, reduced: Boolean, tap: () -> Unit, actions: TargetActions) {
    Operations(state) {
        tap()
        actions.onOperation(it)
    }
    Spacer(Modifier.height(8.dp))
    Line(state, saidAtStart, reduced)
    Steps(state)
    Spacer(Modifier.height(12.dp))
    Row(
        Modifier.fillMaxWidth().testTag(GameTags.ACTIONS),
        horizontalArrangement = Arrangement.spacedBy(ACTION_GAP),
    ) {
        val playing = !state.finished
        QuietAction(
            text = stringResource(R.string.target_undo),
            onClick = {
                tap()
                actions.onUndo()
            },
            enabled = playing && state.hasSteps,
            modifier = Modifier.weight(1f).testTag(GameTags.UNDO),
        )
        QuietAction(
            text = stringResource(R.string.target_start_again),
            onClick = {
                tap()
                actions.onStartAgain()
            },
            enabled = playing && state.hasSteps,
            modifier = Modifier.weight(1f).testTag(GameTags.START_AGAIN),
        )
        QuietAction(
            text = stringResource(R.string.target_help_action),
            onClick = {
                tap()
                actions.onHelp()
            },
            enabled = playing,
            modifier = Modifier.weight(1f).testTag(GameTags.HELP),
        )
        QuietAction(
            text = stringResource(R.string.target_give_up),
            onClick = {
                tap()
                actions.onGiveUp()
            },
            enabled = playing,
            modifier = Modifier.weight(1f).testTag(GameTags.GIVE_UP),
        )
    }
}

/** The level's operations, four keys across (the base level's three): one held until the next number. */
@Composable
private fun Operations(state: TargetUiState, onOperation: (Operation) -> Unit) {
    Row(
        Modifier.fillMaxWidth().testTag(GameTags.OPERATIONS),
        horizontalArrangement = Arrangement.spacedBy(KeyGap),
    ) {
        for (operation in state.operations) {
            val name = stringResource(operationName(operation))
            val chosen = operation == state.operation
            GameKey(
                symbol = sign(operation),
                label = if (chosen) stringResource(R.string.operation_chosen, name) else name,
                onClick = { onOperation(operation) },
                chosen = chosen,
                modifier = Modifier.weight(1f).testTag(GameTags.operation(operation.name)),
            )
        }
    }
}

/**
 * The line (PLANNING.md §7.3): a refusal, the help's step, the table's one number left, or nothing,
 * in two lines' room whether it speaks or not, so nothing under it moves when it does. One node
 * whose words change, so TalkBack is told each as it is said; what is said on this page arrives in
 * a fade, and on a page that scrolls it is brought into sight.
 */
@Composable
private fun Line(state: TargetUiState, saidAtStart: Int?, reduced: Boolean) {
    val line = state.line
    val text = line?.let { lineText(it) }.orEmpty()
    val style = MaterialTheme.typography.bodyMedium.balanced()
    val room = with(LocalDensity.current) { (style.lineHeight * 2).toDp() }
    val said = state.said
    val fresh = said != null && said.id != saidAtStart
    val arrived = key(said?.id) { remember { Animatable(if (fresh) 0f else 1f) } }
    val sight = remember { BringIntoViewRequester() }
    LaunchedEffect(arrived) {
        if (fresh) runCatching { sight.bringIntoView() }
        arrived.animateTo(1f, ThatsTheNumberMotion.effects(reduced))
    }
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = room)
            .padding(vertical = 4.dp)
            .bringIntoViewRequester(sight),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .testTag(GameTags.LINE)
                .graphicsLayer { alpha = arrived.value.coerceIn(0f, 1f) }
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

/** The steps made, one a line, in tabular figures: "8 × 7 = 56"; TalkBack reads each as a sentence. */
@Composable
private fun Steps(state: TargetUiState) {
    if (state.equations.isEmpty()) return
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(GameTags.STEPS)
            .semantics { isTraversalGroup = true },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (equation in state.equations) {
            val read = equationRead(equation)
            Text(
                text = equationText(equation),
                style = MaterialTheme.typography.titleMedium.tabular(),
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics { contentDescription = read },
            )
        }
    }
}

/**
 * The end, in the play's place: its line arrives first and from near, the card rises behind it,
 * and on a page too short for both the card is brought into sight.
 */
@Composable
private fun End(
    state: TargetUiState,
    endedHere: Boolean,
    reduced: Boolean,
    endCard: BringIntoViewRequester,
    actions: TargetActions,
) {
    val end = state.end ?: return
    val rise = remember { Animatable(if (endedHere) 0f else 1f) }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful())
    }
    val distance = with(LocalDensity.current) { RISE.toPx() }
    TargetEndCard(
        state = state,
        end = end,
        onLevel = actions.onLevel,
        onPractice = actions.onPractice,
        onAnother = actions.onAnother,
        modifier = Modifier
            .padding(top = 12.dp)
            .bringIntoViewRequester(endCard)
            .graphicsLayer {
                val shown = rise.value
                alpha = shown.coerceIn(0f, 1f)
                if (!reduced) translationY = (1f - shown) * distance
            },
    )
    LaunchedEffect(Unit) {
        if (endedHere) {
            withFrameNanos { }
            runCatching { endCard.bringIntoView() }
        }
    }
}

/** Whether a line is a refusal, felt as one. */
private val TargetLine.refuses: Boolean
    get() = this is TargetLine.MakesZero || this is TargetLine.NotWhole || this is TargetLine.ChooseFirst

private val PanelShape = RoundedCornerShape(20.dp)
private val PANEL_LIFT = 10.dp
private val TARGET_SIZE = 52.sp
private val TARGET_LINE = 56.sp
private val TARGET_MIN = 28.sp
private val ACTION_GAP = 6.dp

/** How far the end card rises from as it arrives. */
private val RISE = 48.dp

/** A number found: the result settles in its place before the lift. */
private const val SETTLE_MILLIS = 350L

/** A number found: the lift of the target's panel and its tile, before the end card rises. */
private const val LIFT_MILLIS = 550L
