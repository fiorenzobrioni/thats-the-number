package com.callbackdev.thatsthenumber.feature.slide

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.callbackdev.thatsthenumber.core.designsystem.page.DayLevels
import com.callbackdev.thatsthenumber.core.designsystem.page.GameTopBar
import com.callbackdev.thatsthenumber.core.designsystem.page.LeaveQuestion
import com.callbackdev.thatsthenumber.core.designsystem.page.PageQuestion
import com.callbackdev.thatsthenumber.core.designsystem.page.SETTLE_MILLIS
import com.callbackdev.thatsthenumber.core.designsystem.page.TellEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.TellLesson
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.page.milestoneSaid
import com.callbackdev.thatsthenumber.core.designsystem.page.rememberVoice
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.PageSounds
import com.callbackdev.thatsthenumber.core.designsystem.sound.SlideNote
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberHaptics
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberSounds
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What a touch on the board's page asks of its view model. */
class SlideActions(
    val onBack: () -> Unit = {},
    val onPush: (Push) -> Unit = {},
    val onUndo: () -> Unit = {},
    val onStartAgain: () -> Unit = {},
    val onSeeTheWay: () -> Unit = {},
    /** "A new game", the classic's: asked about first over a game with a push. */
    val onNewGame: () -> Unit = {},
    val onLevel: (Level) -> Unit = {},
    val onLeave: () -> Unit = {},
    val onKeep: () -> Unit = {},
    /** The day's game over, played again as practice. */
    val onPractice: () -> Unit = {},
    /** Another free one after one over; after the classic, a new game. */
    val onAnother: () -> Unit = {},
)

/**
 * Slide's board (PLANNING.md §7.25), one page for the four modes, drawn from its state alone, top to
 * bottom in the page's column: the top bar, a day's three levels, what counts, the board, the rule or
 * the line, the four keys, the actions. A question stands in the line's, the keys' and the actions'
 * place; a game over shows its board at rest and, in the same place, its end (§7.26).
 *
 * The board is pushed by a swipe on it, by the keys and by a keyboard's arrows, all three the same
 * push. What the page saw when it was drawn is at rest: only what happens on it moves, sounds, is felt
 * and is told to TalkBack.
 */
@Composable
fun SlideScreen(state: SlideUiState, actions: SlideActions, modifier: Modifier = Modifier) {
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
    HearMoment(state, momentAtStart, reduced, haptic, sound)

    // The end comes once the last push has been seen: its tiles slide, meet and settle first.
    val overAtStart = remember { state.finished }
    var ending by remember { mutableStateOf(state.finished) }
    LaunchedEffect(state.finished) {
        if (state.finished && !ending) {
            if (!reduced && state.moment?.what is SlideMoment.Moved) delay(SETTLE_MILLIS)
            ending = true
        }
    }
    // A milestone greeted in the middle of the game stands on its end card, and its bells do not
    // sound for it again.
    val greeted = remember { mutableStateSetOf<Milestone>() }
    LaunchedEffect(state.note) { state.note?.let(greeted::add) }
    val resources = LocalResources.current
    TellEnd(
        voice = voice,
        ending = ending,
        endedHere = !overAtStart,
        line = state.end?.let { endRead(resources, it) },
        milestones = state.milestones,
    )

    val playing = !state.finished && !state.asking
    val focus = remember { FocusRequester() }
    LaunchedEffect(playing) { if (playing) runCatching { focus.requestFocus() } }

    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .focusRequester(focus)
                .onPreviewKeyEvent { event ->
                    val push = if (playing) pushOf(event) else null
                    // An arrow held down repeats itself: a push is asked for once a press.
                    if (push != null && event.nativeKeyEvent.repeatCount == 0) actions.onPush(push)
                    push != null
                }
                .focusable(enabled = playing),
        ) {
            GameTopBar(gameLine(state), actions.onBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(SlideTags.PAGE)
                        .verticalScroll(rememberScrollState())
                        .padding(pageGutter(sideInsets = false))
                        .padding(horizontal = ScreenMargin)
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val level = state.level
                    if (level != null && state.levels.size > 1) {
                        DayLevels(
                            level = level,
                            levels = state.levels,
                            onLevel = {
                                tap()
                                actions.onLevel(it)
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Counts(state.counts)
                    Spacer(Modifier.height(10.dp))
                    Board(
                        state = state,
                        momentAtStart = momentAtStart,
                        reduced = reduced,
                        onPush = actions.onPush.takeIf { playing },
                    )
                    Spacer(Modifier.height(10.dp))
                    when {
                        ending -> End(
                            state = state,
                            endedHere = !overAtStart,
                            arriving = !overAtStart && state.milestones.any { it !in greeted },
                            reduced = reduced,
                            actions = actions,
                        )

                        state.asking -> Question(state, actions, tap)

                        else -> {
                            Saying(state, momentAtStart, reduced)
                            Spacer(Modifier.height(10.dp))
                            PushKeys(actions.onPush)
                            Actions(state, actions, tap)
                        }
                    }
                }
                Announcer(voice)
            }
        }
    }
}

/**
 * The question in the play's place (PLANNING.md §7.25): the classic ended for a new one, its score
 * kept; a free Problem or board left, which counts as missed, as every free game's.
 */
@Composable
private fun Question(state: SlideUiState, actions: SlideActions, tap: () -> Unit) {
    val leave = {
        tap()
        actions.onLeave()
    }
    val keep = {
        tap()
        actions.onKeep()
    }
    val place = Modifier.padding(top = 12.dp)
    if (state.mode == SlideMode.CLASSIC) {
        PageQuestion(
            title = stringResource(R.string.slide_end_title),
            text = stringResource(
                R.string.slide_end_text,
                numberFormat().format(state.game.score),
                state.game.top.toString(),
            ),
            yes = stringResource(R.string.slide_end_yes),
            no = stringResource(DSR.string.leave_no),
            onYes = leave,
            onNo = keep,
            modifier = place,
        )
    } else {
        LeaveQuestion(onLeave = leave, onKeep = keep, modifier = place)
    }
}

/**
 * What TalkBack is told (PLANNING.md §7.8, §7.25), as it happens: a push with what met and what
 * entered, then the line it brought; a push that moves nothing; one refused, its line again; a push
 * taken back; a first game's lesson, after the push it comes with; a milestone in the middle of the
 * game; the question.
 */
@Composable
private fun TellMoment(state: SlideUiState, momentAtStart: Int?, voice: Voice) {
    val resources = LocalResources.current
    LaunchedEffect(state.moment?.id) {
        val moment = state.moment
        if (moment == null || moment.id == momentAtStart) return@LaunchedEffect
        voice.tell(momentRead(resources, moment.what))
        if (moment.what is SlideMoment.Moved || moment.what is SlideMoment.Refused) {
            state.line?.let { voice.tell(lineText(resources, it)) }
        }
    }
    TellLesson(voice, state.lesson?.let { stringResource(lessonRead(it)) })
    val noteAtStart = remember { state.note }
    val note = state.note?.let { milestoneSaid(it) }
    LaunchedEffect(state.note) { if (state.note != noteAtStart) voice.tell(note) }
    val question = stringResource(
        if (state.mode == SlideMode.CLASSIC) R.string.slide_end_title else DSR.string.leave_title,
    )
    LaunchedEffect(state.asking) { if (state.asking) voice.tell(question) }
}

/**
 * What is felt and heard (PLANNING.md §6.6, §7.25): a push that changes the board, the keyboard's tap
 * and the tiles' brush, then one note as two meet, the highest join's; a push that moves nothing, a
 * rejection alone, silent; the goal made, once it is seen, a confirmation and the win; a milestone in
 * the middle of the game, its bells.
 */
@Composable
private fun HearMoment(
    state: SlideUiState,
    momentAtStart: Int?,
    reduced: Boolean,
    haptic: (Int) -> Unit,
    sound: PageSounds,
) {
    // Apart from the moment's own effect, which the next push cancels: a note is heard to its end.
    val scope = rememberCoroutineScope()
    LaunchedEffect(state.moment?.id) {
        val moment = state.moment
        if (moment == null || moment.id == momentAtStart) return@LaunchedEffect
        when (val what = moment.what) {
            is SlideMoment.Moved -> {
                haptic(HapticFeedbackConstants.KEYBOARD_TAP)
                sound(GameSound.SLIDE)
                val won = state.status == SlideStatus.WON
                scope.launch {
                    if (!reduced) delay(ThatsTheNumberMotion.SLIDE_MILLIS)
                    what.highest?.let { made ->
                        if (made == 0) {
                            sound(GameSound.JOIN, SlideNote.rate(0), SlideNote.VANISH_VOLUME)
                        } else {
                            sound(GameSound.JOIN, SlideNote.rate(toneOf(made) - 1), 1f)
                        }
                    }
                    if (won) {
                        haptic(HapticFeedbackConstants.CONFIRM)
                        sound(GameSound.WIN)
                    }
                }
            }

            is SlideMoment.Still, is SlideMoment.Refused -> haptic(HapticFeedbackConstants.REJECT)

            is SlideMoment.Undone, SlideMoment.StartedAgain -> Unit
        }
    }
    val noteAtStart = remember { state.note }
    LaunchedEffect(state.note) {
        if (state.note != null && state.note != noteAtStart) sound(GameSound.MILESTONE)
    }
}

/** A keyboard's arrow as a push. */
private fun pushOf(event: KeyEvent): Push? = when {
    event.type != KeyEventType.KeyDown -> null
    event.key == Key.DirectionLeft -> Push.LEFT
    event.key == Key.DirectionUp -> Push.UP
    event.key == Key.DirectionRight -> Push.RIGHT
    event.key == Key.DirectionDown -> Push.DOWN
    else -> null
}
