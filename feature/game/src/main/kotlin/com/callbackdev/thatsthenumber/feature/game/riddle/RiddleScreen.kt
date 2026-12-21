package com.callbackdev.thatsthenumber.feature.game.riddle

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.Announcer
import com.callbackdev.thatsthenumber.core.designsystem.page.DayLevels
import com.callbackdev.thatsthenumber.core.designsystem.page.GameTopBar
import com.callbackdev.thatsthenumber.core.designsystem.page.LIFT_MILLIS
import com.callbackdev.thatsthenumber.core.designsystem.page.LeaveQuestion
import com.callbackdev.thatsthenumber.core.designsystem.page.RisingEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.SETTLE_MILLIS
import com.callbackdev.thatsthenumber.core.designsystem.page.TellEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.TellQuestion
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.page.rememberVoice
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberHaptics
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberSounds
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.clueText
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.R
import com.callbackdev.thatsthenumber.feature.game.RuleOrLesson
import com.callbackdev.thatsthenumber.feature.game.SaidLine
import com.callbackdev.thatsthenumber.feature.game.gameLine
import com.callbackdev.thatsthenumber.feature.game.lessonText
import com.callbackdev.thatsthenumber.feature.game.share.ShareSheet
import kotlinx.coroutines.delay

/** What a touch, or a key, on the Riddle's page asks of its view model. */
class RiddleActions(
    val onBack: () -> Unit = {},
    val onNumber: (Int) -> Unit = {},
    val onCrossOut: () -> Unit = {},
    val onDigit: (Int) -> Unit = {},
    val onDelete: () -> Unit = {},
    val onTry: () -> Unit = {},
    val onLevel: (Level) -> Unit = {},
    val onLeave: () -> Unit = {},
    val onKeep: () -> Unit = {},
    val onPractice: () -> Unit = {},
    val onAnother: () -> Unit = {},
)

/**
 * The Riddle's page (PLANNING.md §7.4 to §7.8), drawn from its state alone, top to bottom in the
 * page's column: the top bar, a daily's three levels, the rule, the clues with the next one's
 * place, where the player stands, the line; then the board with "Cross out" under it, or, at the
 * level that types, the keypad fixed at the page's foot. Once the game is over, every clue and the
 * end card in the board's or the keypad's place.
 *
 * Above the keypad the page scrolls, opened scrolled to its end so that the newest clue is seen; a
 * hardware keyboard types there the digits, Backspace and Enter. The page moves with what happens
 * on it and never for its own sake: what it saw when it was drawn is at rest. Under reduced motion
 * every movement is a fade, at the same moment, and nothing waits for one to be known.
 */
@Composable
fun RiddleScreen(state: RiddleUiState, actions: RiddleActions, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    // The view's own constants (PLANNING.md §7.7), and the sounds (§6.6), each under its switch.
    val haptic = rememberHaptics()
    val sound = rememberSounds()
    val tap: () -> Unit = {
        haptic(HapticFeedbackConstants.KEYBOARD_TAP)
        sound(GameSound.KEY)
    }

    // What the page saw when it was drawn: the moments after it are played here.
    val attemptsAtStart = remember { state.attempts.size }
    val cluesAtStart = remember { state.clues.size }
    val saidAtStart = remember { state.said?.id }
    val endedHere = remember { !state.finished } && state.finished
    // "Share the result" opens the sheet (PLANNING.md §7.19), kept open through a turn of the phone.
    var sharing by rememberSaveable { mutableStateOf(false) }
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
            if (won) {
                haptic(HapticFeedbackConstants.CONFIRM)
                sound(GameSound.WIN)
            }
            ending = true
        }
    }

    // What TalkBack is told (PLANNING.md §7.8), by the page's voice, as it happens: an attempt
    // missed, its direction and the clue it brought; the line's moments; how the game ended.
    val voice = rememberVoice()
    var cluesBefore by remember { mutableIntStateOf(state.clues.size) }
    val last = state.attempts.lastOrNull()
    val lastRead = last?.let { attemptRead(it) }
    val newClue = state.clues.lastOrNull()?.let { stringResource(R.string.riddle_new_clue, clueText(it)) }
    LaunchedEffect(state.attempts.size) {
        val direction = last?.direction
        val brought = !state.finished && state.clues.size > cluesBefore
        cluesBefore = state.clues.size
        if (state.attempts.size > attemptsAtStart && direction != null && lastRead != null) {
            voice.tell(if (brought && newClue != null) "$lastRead $newClue" else lastRead)
            // The direction is heard, and the clue it brought a moment after (PLANNING.md §6.6).
            sound(if (direction == Direction.HIGHER) GameSound.HIGHER else GameSound.LOWER)
            if (brought) {
                delay(CLUE_SOUND_MILLIS)
                sound(GameSound.CLUE)
            }
        }
    }
    // A refusal, said each time it comes though its words repeat.
    val lineSaid = state.said?.let { lineText(it.line) }
    LaunchedEffect(state.said?.id) {
        val said = state.said
        if (said != null && said.id != saidAtStart) {
            voice.tell(lineSaid)
            haptic(HapticFeedbackConstants.REJECT)
            sound(GameSound.REFUSAL)
        }
    }
    TellEnd(
        voice = voice,
        ending = ending,
        endedHere = endedHere,
        line = state.end?.let { end ->
            if (end.won) {
                stringResource(R.string.end_found)
            } else {
                stringResource(R.string.riddle_lost, numberFormat().format(end.number))
            }
        },
        milestones = state.milestones,
    )
    TellQuestion(voice, state.asking)

    val typing = state.keypad && !ending && !state.asking
    val keys = remember { FocusRequester() }
    LaunchedEffect(typing) { if (typing) runCatching { keys.requestFocus() } }
    val scroll = rememberScrollState()
    // Above the keypad the newest clue is at the end: the page is opened there, and kept there.
    LaunchedEffect(scroll.maxValue, typing) { if (typing) scroll.scrollTo(scroll.maxValue) }

    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .focusRequester(keys)
                .onPreviewKeyEvent { event ->
                    if (!typing || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val digit = digitOf(event.key)
                    when {
                        digit != null -> actions.onDigit(digit)
                        event.key == Key.Backspace || event.key == Key.Delete -> actions.onDelete()
                        event.key == Key.Enter || event.key == Key.NumPadEnter -> actions.onTry()
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                }
                .focusable(enabled = typing),
        ) {
            GameTopBar(gameLine(state.setup, state.practice), actions.onBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(GameTags.PAGE)
                        .verticalScroll(scroll)
                        .padding(pageGutter(sideInsets = false))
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
                    Rule(state, reduced, voice)
                    Spacer(Modifier.height(12.dp))
                    Clues(state, cluesAtStart, reduced)
                    Spacer(Modifier.height(10.dp))
                    Standing(state)
                    when {
                        ending -> RisingEnd(endedHere, reduced) { place ->
                            val end = state.end
                            if (end != null) {
                                RiddleEndCard(
                                    state = state,
                                    end = end,
                                    onLevel = actions.onLevel,
                                    onPractice = actions.onPractice,
                                    onAnother = actions.onAnother,
                                    modifier = place,
                                    onShare = { sharing = true },
                                    arriving = endedHere,
                                )
                            }
                        }

                        state.asking -> LeaveQuestion(
                            onLeave = actions.onLeave,
                            onKeep = actions.onKeep,
                            modifier = Modifier.padding(top = 12.dp),
                        )

                        else -> {
                            SaidLine(
                                state.said?.let {
                                    lineText(it.line)
                                }.orEmpty(),
                                state.said?.id,
                                saidAtStart,
                                reduced,
                            )
                            if (!state.keypad) {
                                Board(
                                    state = state,
                                    saidAtStart = saidAtStart,
                                    celebrate = celebrating,
                                    reduced = reduced,
                                    onNumber = {
                                        tap()
                                        actions.onNumber(it)
                                    },
                                )
                                CrossOut(state.crossOut) {
                                    tap()
                                    actions.onCrossOut()
                                }
                            }
                        }
                    }
                }
                Announcer(voice)
            }
            if (typing) {
                Keypad(
                    state = state,
                    saidAtStart = saidAtStart,
                    celebrate = celebrating,
                    reduced = reduced,
                    onDigit = {
                        tap()
                        actions.onDigit(it)
                    },
                    onDelete = {
                        tap()
                        actions.onDelete()
                    },
                    onTry = {
                        tap()
                        actions.onTry()
                    },
                )
            }
        }
    }
    if (sharing && state.shareable) ShareSheet(state.game, onDismiss = { sharing = false })
}

/** The rule, one sentence: "A number from 1 to 100, in 6 attempts. …", read with the page's heading. */
@Composable
private fun Rule(state: RiddleUiState, reduced: Boolean, voice: Voice) {
    val numbers = numberFormat()
    // The player's first Riddle says the moment's rule in the rule's place (PLANNING.md §7.21).
    RuleOrLesson(
        rule = pluralStringResource(
            R.plurals.riddle_rule,
            state.attemptsTotal,
            numbers.format(state.range.first),
            numbers.format(state.range.last),
            state.attemptsTotal,
        ),
        lessons = state.lessons.map { lessonText(it, range = state.range) },
        teaching = state.teaching,
        reduced = reduced,
        voice = voice,
    )
}

/**
 * The clues (PLANNING.md §7.4), numbered, one a line on the card's ground; under them, while one is
 * still to come, its place, dashed: "At the next attempt missed.". A clue that comes on this page
 * rises into its place. TalkBack reads the list a clue at a time.
 */
@Composable
private fun Clues(state: RiddleUiState, cluesAtStart: Int, reduced: Boolean) {
    val locale = LocalConfiguration.current.locales[0]
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(GameTags.CLUES)
            .semantics { isTraversalGroup = true },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val title = stringResource(R.string.riddle_clues)
        Text(
            text = title.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = title
                heading()
            },
        )
        state.clues.forEachIndexed { index, clue ->
            key(index) { ClueLine(index, clue, fresh = index >= cluesAtStart, reduced = reduced) }
        }
        if (state.clueToCome) NextClue(state.clues.size + 1)
    }
}

@Composable
private fun ClueLine(index: Int, clue: Clue, fresh: Boolean, reduced: Boolean) {
    val text = clueText(clue)
    val read = stringResource(R.string.riddle_clue_read, index + 1, text)
    val rise = remember { Animatable(if (fresh) 0f else 1f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, ThatsTheNumberMotion.playful(reduced)) }
    val distance = with(LocalDensity.current) { CLUE_RISE.toPx() }
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rise.value.coerceIn(0f, 1f)
                if (!reduced) translationY = (1f - rise.value) * distance
            }
            .testTag(GameTags.clue(index))
            .clearAndSetSemantics { contentDescription = read },
    ) {
        Number(index + 1)
        Text(text = text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/** The next clue's place, dashed: it comes at the next attempt missed. */
@Composable
private fun NextClue(number: Int) {
    val dash = MaterialTheme.colorScheme.outline
    val text = stringResource(R.string.riddle_next_clue)
    Row(
        Modifier
            .fillMaxWidth()
            .testTag(GameTags.NEXT_CLUE)
            .drawBehind {
                val width = 1.dp.toPx()
                drawRoundRect(
                    color = dash,
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(
                        width,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = text },
    ) {
        Number(number, quiet = true)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

/** A clue's number, in its own narrow column. */
@Composable
private fun Number(number: Int, quiet: Boolean = false) {
    Text(
        text = numberFormat().format(number),
        style = MaterialTheme.typography.bodyLarge.tabular(),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (quiet) 0.7f else 1f),
        modifier = Modifier.widthIn(min = CLUE_NUMBER).padding(end = 4.dp),
    )
}

/**
 * Where the player stands, one line: the attempts with their arrows at its start, "50 ↓ · 25 ↑";
 * the attempts left at its end, "4 of 6 left", while the game is played.
 */
@Composable
private fun Standing(state: RiddleUiState) {
    val numbers = numberFormat()
    val attempts = if (state.attempts.isEmpty()) {
        stringResource(R.string.riddle_no_attempt)
    } else {
        state.attempts.joinToString(BETWEEN) { attempt ->
            numbers.format(attempt.number) + (attempt.direction?.let { " " + arrow(it) }.orEmpty())
        }
    }
    val reads = state.attempts.map { attemptRead(it) }.joinToString(" ").ifEmpty { attempts }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp)
            .testTag(GameTags.STANDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Read as sentences, one an attempt: "50: the number is lower."
        Text(
            text = attempts,
            style = MaterialTheme.typography.titleSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = reads },
        )
        if (!state.finished) {
            Text(
                text = pluralStringResource(
                    R.plurals.riddle_left,
                    state.attemptsLeft,
                    state.attemptsLeft,
                    state.attemptsTotal,
                ),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
        }
    }
}

/**
 * "Cross out", under the board: while it is on, a touch crosses a number out or back and plays
 * nothing. The switch wears the page's ink, never the dress's primary: on the game page a colour
 * is a piece's.
 */
@Composable
private fun CrossOut(on: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .heightIn(min = 48.dp)
            .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() })
            .testTag(GameTags.CROSS_OUT)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.riddle_cross_out),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = on,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.surface,
                checkedTrackColor = colors.onSurface,
                checkedBorderColor = colors.onSurface,
                uncheckedThumbColor = colors.onSurfaceVariant,
                uncheckedTrackColor = colors.surfaceContainerHighest,
                uncheckedBorderColor = colors.onSurfaceVariant,
            ),
        )
    }
}

/** A digit from a hardware keyboard's key, the row's or the number pad's. */
private fun digitOf(key: Key): Int? {
    val row = DIGIT_KEYS.indexOf(key)
    if (row >= 0) return row
    val pad = PAD_KEYS.indexOf(key)
    return pad.takeIf { it >= 0 }
}

private val DIGIT_KEYS = listOf(
    Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
)
private val PAD_KEYS = listOf(
    Key.NumPad0, Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4,
    Key.NumPad5, Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9,
)

/** Between two attempts on the line where the player stands. */
private const val BETWEEN = " \u00B7 "

/** How long after an attempt's direction its clue is heard: the two never sound as one. */
private const val CLUE_SOUND_MILLIS = 180L
private val CLUE_NUMBER = 24.dp
private val CLUE_RISE = 24.dp
