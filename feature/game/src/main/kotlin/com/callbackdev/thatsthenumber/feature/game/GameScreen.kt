package com.callbackdev.thatsthenumber.feature.game

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.callbackdev.thatsthenumber.core.designsystem.components.GameTile
import com.callbackdev.thatsthenumber.core.designsystem.components.MarkSample
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The game page (PLANNING.md §7.3 to §7.7), drawn from its state alone: the page's line, what is
 * hidden, the grid with each row's value at its end, the key of the marks, the line that says why
 * a row was refused, the keyboard; once the game is over, its rows and the end card. A free number
 * the player wants to leave is asked about in the keyboard's place (PLANNING.md §7.14).
 *
 * The page moves with what happens on it and never for its own sake: a symbol typed is set down, a
 * row played is revealed tile by tile, a row refused shakes, a number found lifts its row in a
 * wave before the card rises. What it saw when it was drawn is at rest: a game taken up, or a page
 * the phone turned, replays nothing. Under reduced motion every movement is a fade, at the same
 * moment. Nothing waits for a movement to be known: a row's marks are in its sentence the moment
 * it is played.
 */
@Composable
fun GameScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onKey: (Int) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
    onHardwareChar: (Char) -> Boolean = { false },
    onLeave: () -> Unit = {},
    onKeep: () -> Unit = {},
    onNext: () -> Unit = {},
) {
    val reduced = reducedMotion()
    val view = LocalView.current
    // The view's own constants (PLANNING.md §7.6): the phone's setting for touch feedback is
    // followed, and no permission is asked.
    val haptic: (Int) -> Unit = { view.performHapticFeedback(it) }
    val tap: () -> Unit = { haptic(HapticFeedbackConstants.KEYBOARD_TAP) }

    // What the page saw when it was drawn: the rows after these are revealed here.
    val rowsAtStart = remember { state.rows.size }
    val refusalAtStart = remember { state.refusalId }
    val endedHere = remember { !state.finished } && state.finished
    val won = state.status == GameStatus.WON
    val revealMillis = revealMillis(state.tiles)
    // A number left has no row to reveal: its card comes at once.
    val endMillis = if (endedHere && !state.left) revealMillis + if (won && !reduced) WAVE_MILLIS else 0L else 0L

    // The keyboard leaves when the end card arrives, not before: the last row is revealed above it.
    var ending by remember { mutableStateOf(state.finished) }
    LaunchedEffect(state.finished) {
        if (state.finished && !ending) {
            delay(endMillis)
            ending = true
        }
    }

    // What TalkBack is told (PLANNING.md §7.7): the row played, once it is revealed. The row is
    // there to be read from the moment it is played; this is the page speaking first.
    var announcement by remember { mutableStateOf("") }
    val lastRow = state.rows.lastOrNull()?.let { rowSentence(it, state.showsValue) }
    LaunchedEffect(state.rows.size) {
        if (state.rows.size > rowsAtStart && lastRow != null) {
            delay(revealMillis)
            announcement = lastRow
            if (won) haptic(HapticFeedbackConstants.CONFIRM)
        }
    }
    LaunchedEffect(state.refusalId) {
        if (state.refusal != null && state.refusalId != refusalAtStart) haptic(HapticFeedbackConstants.REJECT)
    }

    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val currentState by rememberUpdatedState(state)

    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .focusRequester(focus)
                .focusable()
                .onKeyEvent { event ->
                    // A hardware keyboard types too (PLANNING.md §7.3); its keys are felt already.
                    val typing = !currentState.finished && !currentState.asking
                    if (event.type != KeyEventType.KeyDown || !typing) return@onKeyEvent false
                    when (event.key) {
                        Key.Enter, Key.NumPadEnter -> {
                            onEnter()
                            true
                        }

                        Key.Backspace, Key.Delete -> {
                            onDelete()
                            true
                        }

                        else -> event.utf16CodePoint.takeIf { it > 0 }?.let { onHardwareChar(it.toChar()) } ?: false
                    }
                },
        ) {
            TopBar(state, onBack)
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val gutter = pageGutter(sideInsets = false)
                val valueStyle = valueStyle()
                val valueWidth = if (state.showsValue) valueWidth(state.widestValue, valueStyle) else 0.dp
                val density = LocalDensity.current
                // A row's room is counted in whole pixels, as the row will be laid out: a tile a
                // pixel too wide, seven times over, would push the value off the row's end.
                val across = with(density) {
                    val column = constraints.maxWidth - gutter.start.roundToPx() - gutter.end.roundToPx() -
                        ScreenMargin.roundToPx() * 2
                    val beside = if (state.showsValue) VALUE_GAP.roundToPx() + valueWidth.roundToPx() else 0
                    val gaps = TILE_GAP.roundToPx() * (state.tiles - 1)
                    ((column - beside - gaps) / state.tiles).toDp()
                }
                // The keys' room is counted whether they are there or not, so the tiles keep their
                // size when the keyboard leaves, and a game opened when it is over has the grid it
                // was played on. What stands around the grid grows with the text size; the tiles do not.
                val keys = keyboardHeight(state.keyboard.size) + if (state.refuses) refusalRoom() else 0.dp
                val lines = (HIDDEN_LINE + MARKS_KEY) * density.fontScale
                val tile = tileSize(across, maxHeight - keys - lines - PAGE_PADDING * 2, state.attempts)

                // While the game is played the grid stands in the middle of its room; once it is
                // over it goes up under the page's line, and the end card follows it down the page.
                val rise by animateFloatAsState(
                    targetValue = if (ending) 0f else 1f,
                    animationSpec = if (reduced) snap() else ThatsTheNumberMotion.spatial(),
                    label = "rise",
                )
                val endCard = remember { BringIntoViewRequester() }
                Column(Modifier.fillMaxSize()) {
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag(GameTags.PAGE)
                            // What scrolls is as tall as its room at the least: the weights below
                            // share what the grid leaves.
                            .verticalScroll(rememberScrollState())
                            .padding(gutter)
                            .padding(horizontal = ScreenMargin, vertical = PAGE_PADDING),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Hidden(state)
                        Spacer(Modifier.height(END_GAP * (1f - rise).coerceIn(0f, 1f)))
                        Spacer(Modifier.weight(rise.coerceAtLeast(NO_WEIGHT)))
                        Grid(
                            state = state,
                            tile = tile,
                            valueWidth = valueWidth,
                            valueStyle = valueStyle,
                            rowsAtStart = rowsAtStart,
                            refusalAtStart = refusalAtStart,
                            wave = endedHere && won,
                            revealMillis = revealMillis,
                            ending = ending,
                            reduced = reduced,
                        )
                        AnimatedVisibility(
                            visible = !ending,
                            enter = EnterTransition.None,
                            exit = ThatsTheNumberMotion.exit(reduced),
                        ) {
                            MarksKey()
                        }
                        AnimatedVisibility(
                            visible = ending,
                            enter = fadeIn(ThatsTheNumberMotion.effects(reduced)),
                            modifier = Modifier.bringIntoViewRequester(endCard),
                        ) {
                            // The line arrives first and from near, the card rises behind it.
                            val line = if (reduced) {
                                Modifier
                            } else {
                                Modifier.animateEnterExit(
                                    enter = slideInVertically(ThatsTheNumberMotion.playful()) { it },
                                )
                            }
                            val card = if (reduced) {
                                Modifier
                            } else {
                                Modifier.animateEnterExit(
                                    enter = fadeIn(ThatsTheNumberMotion.spatial()) +
                                        slideInVertically(ThatsTheNumberMotion.playful()) { it / 3 },
                                )
                            }
                            state.end?.let { end ->
                                EndCard(state, end, onNext, Modifier.padding(top = 20.dp, bottom = 24.dp), line, card)
                            }
                            // On a page too short for both, the card is what the player came for.
                            LaunchedEffect(Unit) {
                                if (endedHere) {
                                    withFrameNanos { }
                                    runCatching { endCard.bringIntoView() }
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    AnimatedVisibility(
                        visible = !ending,
                        enter = EnterTransition.None,
                        exit = if (reduced) {
                            fadeOut(ThatsTheNumberMotion.fade())
                        } else {
                            fadeOut(ThatsTheNumberMotion.spatial()) +
                                shrinkVertically(ThatsTheNumberMotion.spatial(), shrinkTowards = Alignment.Top)
                        },
                    ) {
                        Column {
                            if (state.asking) {
                                LeaveQuestion(
                                    onLeave = onLeave,
                                    onKeep = onKeep,
                                    modifier = Modifier
                                        .heightIn(min = keys)
                                        .padding(gutter)
                                        .padding(horizontal = ScreenMargin)
                                        .padding(top = KEYBOARD_ABOVE, bottom = KEYBOARD_BELOW),
                                )
                            } else {
                                // Outside what scrolls: where the page is longer than its room (a large
                                // text, a short window) the line is still there to be read, above the keys.
                                if (state.refuses) {
                                    RefusalLine(
                                        state = state,
                                        refusalAtStart = refusalAtStart,
                                        reduced = reduced,
                                        modifier = Modifier.padding(gutter).padding(horizontal = ScreenMargin),
                                    )
                                }
                                Keyboard(
                                    state = state,
                                    onKey = {
                                        tap()
                                        onKey(it)
                                    },
                                    onDelete = {
                                        tap()
                                        onDelete()
                                    },
                                    onEnter = {
                                        tap()
                                        onEnter()
                                    },
                                    modifier = Modifier
                                        .padding(gutter)
                                        .padding(horizontal = KEYBOARD_MARGIN)
                                        .padding(top = KEYBOARD_ABOVE, bottom = KEYBOARD_BELOW),
                                )
                            }
                        }
                    }
                }
                // The page's own voice: a node that is always there, whose words change.
                Box(
                    Modifier
                        .size(ANNOUNCER)
                        .testTag(GameTags.ANNOUNCER)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            if (announcement.isNotEmpty()) contentDescription = announcement
                        },
                )
            }
        }
    }
}

/**
 * The page's top: back, and the game's line (PLANNING.md §7.3, §7.14): "Factors · #12", "Factors ·
 * #12 · practice", "Factors · Advanced", each with "· Hard" at its end in Hard.
 */
@Composable
private fun TopBar(state: GameUiState, onBack: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val line = lineText(state)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.game_back))
        }
        Text(
            text = line.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics {
                    contentDescription = line
                    heading()
                },
        )
        // The back button's width again, so the line stands in the middle of the page.
        Spacer(Modifier.width(48.dp))
    }
}

/** What is hidden, one sentence under the page's line. */
@Composable
private fun Hidden(state: GameUiState) {
    Text(
        text = hiddenText(state.hidden),
        style = MaterialTheme.typography.titleSmall.balanced(),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag(GameTags.HIDDEN),
    )
}

/**
 * The grid: the rows played, the row being typed, the rows still to come. Once the game is over the
 * rows not played close, all of them as one, so the grid is the game as it went and the end card
 * comes up to it; a game opened when it was over never shows them.
 *
 * @param rowsAtStart the rows the page was drawn with: they are at rest, the later ones revealed.
 * @param wave whether the last row is the number, found on this page: its tiles lift one by one.
 */
@Composable
private fun Grid(
    state: GameUiState,
    tile: Dp,
    valueWidth: Dp,
    valueStyle: TextStyle,
    rowsAtStart: Int,
    refusalAtStart: Int,
    wave: Boolean,
    revealMillis: Long,
    ending: Boolean,
    reduced: Boolean,
) {
    // A page that scrolls (a large text, a short window) keeps the row being typed in sight.
    val typingRow = remember { BringIntoViewRequester() }
    LaunchedEffect(state.rows.size) { if (!state.finished) runCatching { typingRow.bringIntoView() } }
    // Each row keeps its own gap above it, so the rows that close leave none behind.
    fun gap(index: Int) = Modifier.padding(top = if (index > 0) TILE_GAP else 0.dp)
    Column(Modifier.padding(vertical = GRID_PADDING).testTag(GameTags.GRID)) {
        state.rows.forEachIndexed { index, row ->
            key(index, "played") {
                PlayedRow(
                    row = row,
                    state = state,
                    tile = tile,
                    valueWidth = valueWidth,
                    valueStyle = valueStyle,
                    reveal = index >= rowsAtStart,
                    wave = wave && index == state.rows.lastIndex,
                    revealMillis = revealMillis,
                    reduced = reduced,
                    modifier = gap(index),
                )
            }
        }
        val next = state.rows.size
        if (!state.finished) {
            key(next, "typing") {
                TypingRow(
                    state = state,
                    tile = tile,
                    valueWidth = valueWidth,
                    valueStyle = valueStyle,
                    refusalAtStart = refusalAtStart,
                    reduced = reduced,
                    modifier = gap(next).bringIntoViewRequester(typingRow),
                )
            }
        }
        val open = (if (state.finished) next else next + 1) until state.attempts
        AnimatedVisibility(
            visible = !ending && !open.isEmpty(),
            enter = EnterTransition.None,
            exit = ThatsTheNumberMotion.exit(reduced),
        ) {
            Column {
                for (index in open) {
                    GridRow(valueWidth, gap(index).clearAndSetSemantics {}, value = {}) {
                        repeat(state.tiles) { GameTile(symbol = null, mark = null, size = tile) }
                    }
                }
            }
        }
    }
}

/**
 * A row played (PLANNING.md §7.5): revealed tile by tile, each mark's colour filling its tile while
 * the tile takes its shape; then the row's value settles, from quiet to ink. A row the number was
 * found on lifts its tiles in a [wave] after that. TalkBack reads the row as one sentence, from
 * the moment it is played.
 */
@Composable
private fun PlayedRow(
    row: RowUi,
    state: GameUiState,
    tile: Dp,
    valueWidth: Dp,
    valueStyle: TextStyle,
    reveal: Boolean,
    wave: Boolean,
    revealMillis: Long,
    reduced: Boolean,
    modifier: Modifier = Modifier,
) {
    val sentence = rowSentence(row, state.showsValue)
    val settled = remember { Animatable(if (reveal) 0f else 1f) }
    val bump = remember { Animatable(1f) }
    if (reveal && state.showsValue) {
        LaunchedEffect(Unit) {
            delay(revealMillis - REVEAL_SETTLE_MILLIS / 2)
            launch { settled.animateTo(1f, ThatsTheNumberMotion.effects(reduced)) }
            if (!reduced) {
                bump.animateTo(VALUE_BUMP, spring(dampingRatio = 1f, stiffness = 2400f))
                bump.animateTo(1f, ThatsTheNumberMotion.playful())
            }
        }
    }
    val stagger = ThatsTheNumberMotion.TILE_STAGGER_MILLIS
    GridRow(
        valueWidth = valueWidth,
        modifier = modifier.clearAndSetSemantics { contentDescription = sentence },
        value = {
            val quiet = MaterialTheme.colorScheme.onSurfaceVariant
            val ink = MaterialTheme.colorScheme.onSurface
            val end = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 0f else 1f
            BasicText(
                text = numberFormat().format(row.value),
                style = valueStyle,
                color = { lerp(quiet, ink, settled.value.coerceIn(0f, 1f)) },
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        // From its own end, where it is written: it never reaches over the tiles.
                        transformOrigin = TransformOrigin(end, 0.5f)
                        scaleX = bump.value
                        scaleY = bump.value
                    },
            )
        },
    ) {
        row.symbols.forEachIndexed { i, symbol ->
            GameTile(
                symbol = symbol,
                mark = row.marks[i],
                size = tile,
                revealDelayMillis = if (reveal) i * stagger else null,
                celebrateDelayMillis = if (wave) revealMillis + i * stagger else null,
            )
        }
    }
}

/**
 * The row being typed (PLANNING.md §7.5, §7.7). A symbol typed is set down on its tile; where the
 * script arranges the row (Factors keeps it ascending) the tiles already there make room for it,
 * each sliding to its new place, and the row's value turns to its new one. Refused, the row shakes
 * sideways on a spring.
 *
 * A tile is followed by what it is, not by where it stands: the second 7 of a row is the same tile
 * wherever the row puts it. The page only follows the row its state gives it, and never arranges one.
 *
 * TalkBack is told where the player stands and hears the row read back as it changes, as a text
 * field reads back what is typed in it.
 */
@Composable
private fun TypingRow(
    state: GameUiState,
    tile: Dp,
    valueWidth: Dp,
    valueStyle: TextStyle,
    refusalAtStart: Int,
    reduced: Boolean,
    modifier: Modifier = Modifier,
) {
    val typing = state.typing
    val shake = remember { Animatable(0f) }
    val velocity = with(LocalDensity.current) { SHAKE_VELOCITY.toPx() }
    LaunchedEffect(state.refusalId) {
        if (state.refusal != null && state.refusalId != refusalAtStart && !reduced) {
            shake.snapTo(0f)
            shake.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 1400f), initialVelocity = velocity)
        }
    }
    val sentence = typingSentence(typing, state.showsValue, state.rows.size + 1, state.attempts)
    val tiles = tilesOf(typing.symbols)
    // The symbols the row was drawn with stand on their tiles already: they were not typed here.
    val standing = remember { tiles.toHashSet() }
    standing.retainAll(tiles.toSet())
    val step = with(LocalDensity.current) { (tile + TILE_GAP).toPx() }
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    GridRow(
        valueWidth = valueWidth,
        modifier = modifier
            .graphicsLayer { translationX = shake.value }
            .clearAndSetSemantics {
                contentDescription = sentence
                liveRegion = LiveRegionMode.Polite
            },
        value = { TurningValue(typing.value.takeIf { state.showsValue }, valueStyle, reduced) },
    ) {
        repeat(state.tiles) { place ->
            val symbol = typing.symbols.getOrNull(place)
            // One key for every tile of the row, the empty ones too: a tile is only followed from
            // one place to another among the keys of the same call, so a key in each branch would
            // make the tile anew in its new place, with nowhere to come from.
            key(if (symbol == null) "$EMPTY_TILE$place" else tiles[place]) {
                if (symbol == null) {
                    GameTile(symbol = null, mark = null, size = tile, active = place == typing.symbols.size)
                } else {
                    // Where the tile was a moment ago, on its way to where it is: the layout has
                    // put it in its new place already, and the layer brings it there.
                    val stood = remember { Animatable(place.toFloat()) }
                    LaunchedEffect(place) {
                        stood.animateTo(place.toFloat(), ThatsTheNumberMotion.spatialFast(reduced))
                    }
                    GameTile(
                        symbol = symbol,
                        mark = null,
                        size = tile,
                        setDown = tiles[place] !in standing,
                        modifier = Modifier.graphicsLayer {
                            translationX = if (reduced) 0f else (stood.value - place) * step * forward
                        },
                    )
                }
            }
        }
    }
}

/**
 * Each tile of a row by what it is: its symbol, and which of the row's tiles with that symbol it
 * is. So a tile keeps its name when the row puts another before it.
 */
internal fun tilesOf(symbols: List<String>): List<String> {
    val seen = HashMap<String, Int>()
    return symbols.map { symbol ->
        val nth = seen.merge(symbol, 1, Int::plus)
        "$symbol#$nth"
    }
}

/**
 * The value of the row being typed, quiet: it turns to its new one as a counter does, upwards as it
 * grows and downwards as a key is taken back. A fade under reduced motion.
 */
@Composable
private fun TurningValue(value: Long?, style: TextStyle, reduced: Boolean) {
    val numbers = numberFormat()
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (reduced) {
                fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
            } else {
                val up = (targetState ?: 0L) >= (initialState ?: 0L)
                val arrive = slideInVertically(ThatsTheNumberMotion.spatialFast()) { if (up) it / 2 else -it / 2 } +
                    fadeIn(ThatsTheNumberMotion.effects())
                val leave = slideOutVertically(ThatsTheNumberMotion.spatialFast()) { if (up) -it / 2 else it / 2 } +
                    fadeOut(ThatsTheNumberMotion.effects())
                arrive togetherWith leave using SizeTransform(clip = false)
            }
        },
        contentAlignment = Alignment.CenterEnd,
        label = "value",
        modifier = Modifier.fillMaxWidth(),
    ) { shown ->
        Text(
            text = shown?.let(numbers::format).orEmpty(),
            style = style,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * A row of the grid: its tiles, and its [value] at its end with no sign before it, in a column as
 * wide as the largest value a row can have, so the tiles never move as a row is typed
 * (PLANNING.md §7.2). A grid without values (Digits) has no column.
 */
@Composable
private fun GridRow(
    valueWidth: Dp,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
    tiles: @Composable () -> Unit,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) { tiles() }
        if (valueWidth > 0.dp) {
            Spacer(Modifier.width(VALUE_GAP))
            Box(Modifier.width(valueWidth), contentAlignment = Alignment.CenterEnd) { value() }
        }
    }
}

/**
 * A row's value is written at the grid's own size, as a tile's symbol is, and not at the text
 * size's: its column takes its room from the tiles, and twice the text would halve them. TalkBack
 * reads the value with its row, and the end card writes the number large.
 */
@Composable
private fun valueStyle(): TextStyle = with(LocalDensity.current) {
    MaterialTheme.typography.titleMedium.tabular().copy(
        fontSize = VALUE_SIZE.toSp(),
        lineHeight = VALUE_LINE.toSp(),
        textAlign = TextAlign.End,
    )
}

/** The width of the values' column: the largest value's own, in the language's figures. */
@Composable
private fun valueWidth(widest: Long, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val numbers = numberFormat()
    val density = LocalDensity.current
    return remember(widest, style, numbers, density) {
        val width = measurer.measure(numbers.format(widest), style, maxLines = 1, softWrap = false).size.width
        // A pixel to spare: a figure's own width is not always a whole one.
        with(density) { (width + 1).toDp() }
    }
}

/**
 * The key of the marks, under the grid while a game is played (PLANNING.md §7.3): each mark's tile
 * in small with its words, quiet. A line on a phone; at a larger text size it wraps.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarksKey() {
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 4.dp).testTag(GameTags.MARKS_KEY),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        for (mark in listOf(Mark.RIGHT, Mark.ELSEWHERE, Mark.ABSENT)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MarkSample(mark)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(markName(mark)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Whether to leave this free number (PLANNING.md §4.14, §7.14), asked over its rows in the keyboard's
 * place, with as much room as the keyboard: the grid does not move while it asks. "Keep playing"
 * puts the keyboard back; "Leave it" ends the game as missed, and its end card says so.
 *
 * TalkBack is told the question as it arrives, the page opened to ask it.
 */
@Composable
private fun LeaveQuestion(onLeave: () -> Unit, onKeep: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().testTag(GameTags.LEAVE),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.leave_title),
            style = MaterialTheme.typography.titleLarge.balanced(),
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        Text(
            text = stringResource(R.string.leave_text),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onKeep,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(GameTags.LEAVE_NO),
            ) {
                Text(stringResource(R.string.leave_no), textAlign = TextAlign.Center)
            }
            Button(
                onClick = onLeave,
                colors = inkButtonColors(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(GameTags.LEAVE_YES),
            ) {
                Text(stringResource(R.string.leave_yes), textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * Why the last row was refused, in one line above the keyboard, never a toast (PLANNING.md §7.3).
 * It keeps the room of two lines whether it speaks or not, so the grid does not move when it does;
 * a game that refuses nothing (Factors, out of Hard) has no line to keep room for.
 *
 * The line is one node whose words change, so TalkBack is told each refusal as it is said; a
 * refusal said on this page arrives in a fade, the same row refused again too.
 */
@Composable
private fun RefusalLine(state: GameUiState, refusalAtStart: Int, reduced: Boolean, modifier: Modifier = Modifier) {
    val text = state.refusal?.let { refusalText(it) }.orEmpty()
    val style = MaterialTheme.typography.titleSmall.balanced()
    // Made with its refusal, at nothing: the line is never seen whole before it fades in.
    val arrived = key(state.refusalId) {
        remember { Animatable(if (state.refusal != null && state.refusalId != refusalAtStart) 0f else 1f) }
    }
    LaunchedEffect(arrived) { arrived.animateTo(1f, ThatsTheNumberMotion.effects(reduced)) }
    Box(modifier.fillMaxWidth().heightIn(min = refusalRoom()), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .testTag(GameTags.REFUSAL)
                .graphicsLayer { alpha = arrived.value.coerceIn(0f, 1f) }
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

/** The room the refusal's line keeps: two lines of its text, at the text's size. */
@Composable
private fun refusalRoom(): Dp = with(LocalDensity.current) {
    (MaterialTheme.typography.titleSmall.lineHeight * 2).toDp()
}

/**
 * The tiles' side (PLANNING.md §7.3): as large as their room allows, 56dp at the most. Across, a
 * row is always whole, however small that makes a tile. Down, never under 44dp: where the rows have
 * too little room the page scrolls.
 *
 * @param across the room one tile has across, once the gaps and the row's value have theirs.
 * @param height the room the grid has down.
 */
internal fun tileSize(across: Dp, height: Dp, attempts: Int): Dp {
    val down = (height - GRID_PADDING * 2 - TILE_GAP * (attempts - 1)) / attempts
    return min(MAX_TILE, min(across, max(down, MIN_TILE_DOWN))).coerceAtLeast(1.dp)
}

/** How long a row of [tiles] takes to be revealed: the last tile's turn, and its colour settling. */
internal fun revealMillis(tiles: Int): Long =
    (tiles - 1) * ThatsTheNumberMotion.TILE_STAGGER_MILLIS + REVEAL_SETTLE_MILLIS

/** What the tests find the page's parts by. */
object GameTags {
    const val PAGE = "game_page"
    const val HIDDEN = "game_hidden"
    const val GRID = "game_grid"
    const val MARKS_KEY = "game_marks_key"
    const val REFUSAL = "game_refusal"
    const val KEYBOARD = "game_keyboard"
    const val END_CARD = "game_end_card"
    const val END_NUMBER = "game_end_number"
    const val NEXT = "game_next"
    const val LEAVE = "game_leave"
    const val LEAVE_YES = "game_leave_yes"
    const val LEAVE_NO = "game_leave_no"
    const val ANNOUNCER = "game_announcer"
}

private val MAX_TILE = 56.dp
private val MIN_TILE_DOWN = 44.dp
internal val TILE_GAP = 6.dp
private val VALUE_GAP = 8.dp
private val VALUE_SIZE = 16.dp
private val VALUE_LINE = 24.dp
private val GRID_PADDING = 8.dp
private val PAGE_PADDING = 8.dp

/** Between what is hidden and the grid, once the game is over and the grid has gone up to it. */
private val END_GAP = 12.dp

/** A weight cannot be nothing: the room above the grid, once the grid has gone up. */
private const val NO_WEIGHT = 0.0001f

/** What the lines around the grid take at the usual text size: the page's sums, before it is laid out. */
private val HIDDEN_LINE = 24.dp
private val MARKS_KEY = 28.dp

/** The page's voice takes no room of its own. */
private val ANNOUNCER = 1.dp

/** An empty tile's name, before its place: no symbol begins with it, so it is never a tile's own ([tilesOf]). */
private const val EMPTY_TILE = "empty#"

/** A row refused: how fast it leaves its place, before the spring brings it back. */
private val SHAKE_VELOCITY = 900.dp

/** A row's value settling: how much it swells before it comes back. */
private const val VALUE_BUMP = 1.12f

/** A mark's colour filling its tile, from the tile's turn to the tile at rest. */
internal const val REVEAL_SETTLE_MILLIS = 420L

/** A number found: the wave of its row, before the end card rises. */
internal const val WAVE_MILLIS = 650L
