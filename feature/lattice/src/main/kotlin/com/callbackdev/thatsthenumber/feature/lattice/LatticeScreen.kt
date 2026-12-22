package com.callbackdev.thatsthenumber.feature.lattice

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.Announcer
import com.callbackdev.thatsthenumber.core.designsystem.page.GameTopBar
import com.callbackdev.thatsthenumber.core.designsystem.page.PageQuestion
import com.callbackdev.thatsthenumber.core.designsystem.page.TellEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.TellLesson
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.page.rememberVoice
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.PageSounds
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberHaptics
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberSounds
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import kotlinx.coroutines.delay
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What a touch on the grid's page asks of its view model. */
class LatticeActions(
    val onBack: () -> Unit = {},
    val onCell: (Int) -> Unit = {},
    /** A keyboard's arrow, from the cell chosen to the one beside it. */
    val onStep: (Step) -> Unit = {},
    /** A key: its number set, or a note of it while the notes are on. */
    val onDivisor: (Int) -> Unit = {},
    val onUndo: () -> Unit = {},
    val onClear: () -> Unit = {},
    val onNotes: () -> Unit = {},
    /** "Help", and "Set it" once it has told a number. */
    val onHelp: () -> Unit = {},
    val onCheck: () -> Unit = {},
    /** "Start again", asked about first. */
    val onAskAgain: () -> Unit = {},
    val onStartAgain: () -> Unit = {},
    val onKeep: () -> Unit = {},
    /** The grid that comes after the one solved. */
    val onNext: () -> Unit = {},
    val onPractice: () -> Unit = {},
)

/**
 * A grid of the Lattice (PLANNING.md §7.28), drawn from its state alone, top to bottom in the page's
 * column: the top bar, the cells still to fill, the board, the rule or the line, the keys in the
 * number's shape, the six actions. The question before a grid is begun again stands in the line's, the
 * keys' and the actions' place, and so does the end of a grid solved.
 *
 * It is played by touch and by a keyboard alike. What the page saw when it was drawn is at rest: only
 * what happens on it moves, sounds, is felt and is told to TalkBack. A grid solved shows itself whole.
 */
@Composable
fun LatticeScreen(state: LatticeUiState, actions: LatticeActions, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    val haptic = rememberHaptics()
    val sound = rememberSounds()
    val tap: () -> Unit = {
        haptic(HapticFeedbackConstants.KEYBOARD_TAP)
        sound(GameSound.KEY)
    }
    val momentAtStart = remember { state.moment?.id }
    val voice = rememberVoice()
    TellMoment(state, momentAtStart, voice)
    HearMoment(state, momentAtStart, haptic, sound)

    // The end comes once the lattice has shown itself whole, its numbers lifted one after another.
    val overAtStart = remember { state.solved }
    var ending by remember { mutableStateOf(state.solved) }
    LaunchedEffect(state.solved) {
        if (state.solved && !ending) {
            if (!reduced && state.moment?.what is LatticeMoment.What.Set) delay(WAVE_MILLIS)
            ending = true
        }
    }
    TellEnd(
        voice = voice,
        ending = ending,
        endedHere = !overAtStart,
        line = stringResource(R.string.lattice_solved),
        milestones = state.milestones,
    )

    val playing = !state.solved && !state.asking
    val focus = remember { FocusRequester() }
    LaunchedEffect(playing) { if (playing) runCatching { focus.requestFocus() } }
    val heights = remember(state.number) { Heights(state.keys.size) }

    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .focusRequester(focus)
                .onPreviewKeyEvent { event -> playing && played(event, state.divisors, actions, tap) }
                .focusable(enabled = playing),
        ) {
            GameTopBar(gameLine(state), actions.onBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(LatticeTags.PAGE)
                        .verticalScroll(rememberScrollState())
                        .padding(pageGutter(sideInsets = false))
                        .padding(horizontal = ScreenMargin)
                        .padding(bottom = if (ending) END_FOOT else heights.foot),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Fill(state.fill, heights.smallFill)
                    Gap(heights.underFill)
                    Board(state, momentAtStart, reduced, onCell = actions.onCell.takeIf { playing })
                    Gap(heights.gap)
                    when {
                        ending -> End(state, endedHere = !overAtStart, reduced, actions)

                        state.asking -> Question(actions, tap)

                        else -> {
                            Saying(state, momentAtStart, reduced)
                            Gap(heights.gap)
                            Keys(state, heights.key, actions.onDivisor)
                            Gap(heights.gap)
                            Actions(state, actions, tap)
                        }
                    }
                }
                Announcer(voice)
            }
        }
    }
}

/** What the page leaves free under a grid's end. */
private val END_FOOT = 24.dp

/** Whether to begin the grid again (PLANNING.md §7.28), in the play's place. */
@Composable
private fun Question(actions: LatticeActions, tap: () -> Unit) = PageQuestion(
    title = stringResource(R.string.lattice_again_title),
    text = stringResource(R.string.lattice_again_text),
    yes = stringResource(DSR.string.action_start_again),
    no = stringResource(DSR.string.leave_no),
    onYes = {
        tap()
        actions.onStartAgain()
    },
    onNo = {
        tap()
        actions.onKeep()
    },
    modifier = Modifier.padding(top = 12.dp),
)

/**
 * What TalkBack is told (PLANNING.md §7.8, §7.28), as it happens: a number set and the clash it brought,
 * a cell cleared or noted as it now is, why a touch was no move, what the help and the check say, an
 * undo; a first grid's lesson, after the move it comes with; the question. The grid solved is told with its end. A cell chosen is told by its own label.
 */
@Composable
private fun TellMoment(state: LatticeUiState, momentAtStart: Int?, voice: Voice) {
    val resources = LocalResources.current
    LaunchedEffect(state.moment?.id) {
        val moment = state.moment
        if (moment == null || moment.id == momentAtStart) return@LaunchedEffect
        momentRead(resources, state, moment.what).forEach(voice::tell)
    }
    TellLesson(voice, state.lesson?.let { lessonText(resources, it, state.number, read = true) })
    val question = stringResource(R.string.lattice_again_title)
    LaunchedEffect(state.asking) { if (state.asking) voice.tell(question) }
}

/**
 * What is felt and heard (PLANNING.md §6.6, §7.28): a cell chosen, a number set, a note, an undo, the
 * keyboard's tap and the tick; a number that clashes, a rejection and the two low notes; a touch that is
 * no move, the rejection alone; the help or the check speaking, the bell; the grid solved, a
 * confirmation and the win.
 */
@Composable
private fun HearMoment(state: LatticeUiState, momentAtStart: Int?, haptic: (Int) -> Unit, sound: PageSounds) {
    LaunchedEffect(state.moment?.id) {
        val moment = state.moment
        if (moment == null || moment.id == momentAtStart) return@LaunchedEffect
        val what = moment.what
        when {
            what is LatticeMoment.What.Set && state.solved -> {
                haptic(HapticFeedbackConstants.CONFIRM)
                sound(GameSound.WIN)
            }

            what is LatticeMoment.What.Set && what.clash != null -> {
                haptic(HapticFeedbackConstants.REJECT)
                sound(GameSound.REFUSAL)
            }

            what is LatticeMoment.What.Answered && what.refused -> haptic(HapticFeedbackConstants.REJECT)

            what is LatticeMoment.What.Answered || what is LatticeMoment.What.Helped -> {
                haptic(HapticFeedbackConstants.KEYBOARD_TAP)
                sound(GameSound.CLUE)
            }

            // Begun again by its question's yes, which was felt and heard as it was touched.
            what is LatticeMoment.What.StartedAgain -> Unit

            else -> {
                haptic(HapticFeedbackConstants.KEYBOARD_TAP)
                sound(GameSound.KEY)
            }
        }
    }
}

/**
 * A hardware keyboard (PLANNING.md §7.28): the arrows move the cell chosen, 1 to 9 are the [divisors] by
 * size, N the notes, Backspace clears. Held down, only an arrow repeats: a number set twice is taken away.
 */
private fun played(event: KeyEvent, divisors: List<Int>, actions: LatticeActions, tap: () -> Unit): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val step = STEPS[event.key]
    if (step != null) {
        actions.onStep(step)
        return true
    }
    val digit = DIGITS.indexOf(event.key).takeIf { it >= 0 } ?: DIGITS_ASIDE.indexOf(event.key)
    val play: () -> Unit = when {
        digit in divisors.indices -> ({ actions.onDivisor(divisors[digit]) })

        event.key == Key.N -> (
            {
                tap()
                actions.onNotes()
            }
            )

        event.key == Key.Backspace -> actions.onClear

        else -> return false
    }
    if (event.nativeKeyEvent.repeatCount == 0) play()
    return true
}

private val STEPS = mapOf(
    Key.DirectionLeft to Step.LEFT,
    Key.DirectionUp to Step.UP,
    Key.DirectionRight to Step.RIGHT,
    Key.DirectionDown to Step.DOWN,
)

private val DIGITS =
    listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)

/** The same on the pad at a keyboard's side. */
private val DIGITS_ASIDE = listOf(
    Key.NumPad1,
    Key.NumPad2,
    Key.NumPad3,
    Key.NumPad4,
    Key.NumPad5,
    Key.NumPad6,
    Key.NumPad7,
    Key.NumPad8,
    Key.NumPad9,
)
