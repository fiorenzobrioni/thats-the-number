package com.callbackdev.thatsthenumber.feature.notebook

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.NumberCardView
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.Announcer
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.page.rememberVoice
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.Notes
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.NumberFact

/**
 * The Notebook (PLANNING.md §7.16), drawn from [state]: the top bar with the count, the sentence,
 * the find field, the lenses in a row that scrolls sideways, the hundred with its numbers and the
 * key, and the number opened with its history, its card and, for one of the Lattice's numbers, the
 * door to its grids. One column that scrolls, centred on an
 * open foldable. Nothing moves when it is drawn: a hundred turned slides, a number opened fades in.
 *
 * @param onFind the number typed looked for; true when it was met, and opened.
 * @param onHundred a hundred turned to, by its place among the pages.
 * @param onNumber a number met touched: opened, or closed when it was.
 * @param onGrids the number whose grids are asked for, from the door under its card.
 */
@Composable
fun NotebookScreen(
    state: NotebookUiState,
    onBack: () -> Unit,
    onType: (String) -> Unit,
    onFind: () -> Boolean,
    onLens: (NumberFact) -> Unit,
    onHundred: (Int) -> Unit,
    onNumber: (Int) -> Unit,
    onGrids: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = reducedMotion()
    val voice = rememberVoice()
    TellLens(voice, state)
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        ) {
            TopBar(state.size, onBack)
            Box(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(NotebookTags.PAGE)
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(pageGutter())
                        .padding(horizontal = ScreenMargin)
                        .padding(top = 4.dp, bottom = 32.dp),
                ) {
                    Text(
                        text = stringResource(if (state.empty) R.string.notebook_empty else R.string.notebook_line),
                        style = MaterialTheme.typography.bodyLarge.balanced(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Find(state, voice, onType, onFind)
                    Spacer(Modifier.height(12.dp))
                    Lenses(state.lens?.fact, onLens)
                    Spacer(Modifier.height(12.dp))
                    HundredHeader(state, onHundred)
                    Spacer(Modifier.height(8.dp))
                    Hundred(state.page, reduced, onNumber)
                    state.lens?.let { lens ->
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = lensSentence(lens, state.page.range),
                            style = MaterialTheme.typography.bodyMedium.balanced(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(NotebookTags.LENS_SENTENCE),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    NotebookKey()
                    Opened(state.opened, reduced, onGrids)
                }
                Announcer(voice)
            }
        }
    }
}

/**
 * What a lens says of the hundred, told as it is chosen, as another takes its place and as the hundred
 * turns under it (PLANNING.md §7.8, §7.16); one there when the page is drawn is read with the page.
 */
@Composable
private fun TellLens(voice: Voice, state: NotebookUiState) {
    val sentence = state.lens?.let { lensSentence(it, state.page.range) }
    val drawn = remember { booleanArrayOf(false) }
    LaunchedEffect(sentence) {
        if (drawn[0]) voice.tell(sentence)
        drawn[0] = true
    }
}

/** The page's top: back, the count in capitals over the title, the page's heading. */
@Composable
private fun TopBar(size: Int, onBack: () -> Unit) {
    val count = pluralStringResource(R.plurals.notebook_count, size, size)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(NotebookTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.notebook_back))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.uppercase(locale()),
                style = ThatsTheNumberTheme.type.eyebrow,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .testTag(NotebookTags.COUNT)
                    .clearAndSetSemantics { contentDescription = count },
            )
            Text(
                text = stringResource(R.string.notebook_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
        }
        // The back button's width again, so the title stands in the middle of the page.
        Spacer(Modifier.width(48.dp))
    }
}

/**
 * Find a number (PLANNING.md §7.16): one to three digits on the phone's number keyboard; its search
 * key, or Enter on a hardware keyboard, turns to the number's hundred and opens it, or the line
 * under the field says it is not met yet, and the page's voice with it: as often as it is looked for.
 */
@Composable
private fun Find(state: NotebookUiState, voice: Voice, onType: (String) -> Unit, onFind: () -> Boolean) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val notMet = state.query.toIntOrNull()?.let { notMet(it) }
    val find = {
        if (onFind()) {
            // The keyboard goes, so the hundred and the card it opened are seen.
            keyboard?.hide()
            focus.clearFocus()
        } else {
            voice.tell(notMet)
        }
    }
    OutlinedTextField(
        value = state.query,
        onValueChange = onType,
        label = { Text(stringResource(R.string.notebook_find)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { find() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(NotebookTags.FIND)
            .onPreviewKeyEvent {
                val enter = it.key == Key.Enter || it.key == Key.NumPadEnter
                if (enter && it.type == KeyEventType.KeyDown) find()
                enter
            },
    )
    state.missing?.let { number ->
        Text(
            text = notMet(number),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 6.dp)
                .testTag(NotebookTags.MISSING),
        )
    }
}

@Composable
private fun notMet(number: Int): String = stringResource(R.string.notebook_not_met, numberFormat().format(number))

/**
 * The lenses (PLANNING.md §4.14, §7.16; Open 56): the card's facts as filter chips, one at a time,
 * in one row that scrolls sideways. The chosen one wears the inverse ground, never a standing's
 * colour; touched again, it lets go.
 */
@Composable
private fun Lenses(chosen: NumberFact?, onLens: (NumberFact) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .testTag(NotebookTags.LENSES)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NumberFact.entries.forEach { fact ->
            FilterChip(
                selected = fact == chosen,
                onClick = { onLens(fact) },
                label = { Text(stringResource(lensName(fact))) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.inverseSurface,
                    selectedLabelColor = colors.inverseOnSurface,
                ),
                modifier = Modifier.testTag(NotebookTags.lens(fact)),
            )
        }
    }
}

/** The hundred's name, the page's second heading, between the buttons that turn it, and how many of it are met. */
@Composable
private fun HundredHeader(state: NotebookUiState, onHundred: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HundredButton(state.previous, previous = true, onHundred)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = hundredName(state.page.range),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .testTag(NotebookTags.HUNDRED)
                    .semantics { heading() },
            )
            Text(
                text = pluralStringResource(R.plurals.notebook_met, state.page.met, state.page.met),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        HundredButton(state.next, previous = false, onHundred)
    }
}

/** A hundred's arrow; none at the pages' ends, where there is nowhere to go. */
@Composable
private fun HundredButton(target: Int?, previous: Boolean, onHundred: (Int) -> Unit) {
    if (target == null) {
        Spacer(Modifier.width(48.dp))
        return
    }
    IconButton(
        onClick = { onHundred(target) },
        modifier = Modifier.testTag(if (previous) NotebookTags.HUNDRED_PREVIOUS else NotebookTags.HUNDRED_NEXT),
    ) {
        Icon(
            GameIcons.Open,
            contentDescription = stringResource(
                if (previous) R.string.notebook_hundred_previous else R.string.notebook_hundred_next,
            ),
            // The chevron points to the hundred it turns to, in either direction of writing.
            modifier = Modifier
                .size(24.dp)
                .rotate(if (previous) 180f else 0f),
        )
    }
}

/**
 * The number opened (PLANNING.md §7.16), under the key: its card with its head, the history over
 * it. It fades in; one opened by a touch or found by typing is brought into view by its head, so
 * the card is seen without losing the hundred. Nothing moves when the page is drawn.
 */
@Composable
private fun Opened(opened: OpenedNumberUi?, reduced: Boolean, onGrids: (Int) -> Unit) {
    val requester = remember { BringIntoViewRequester() }
    val head = with(LocalDensity.current) { HEAD.toPx() }
    // The number opened when the page was drawn is at rest; only a later one is brought into view.
    val drawn = remember { booleanArrayOf(false) }
    LaunchedEffect(opened?.number) {
        if (drawn[0] && opened != null) requester.bringIntoView(Rect(0f, 0f, 1f, head))
        drawn[0] = true
    }
    AnimatedContent(
        targetState = opened,
        contentKey = { it?.number },
        transitionSpec = {
            val spec = if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.spatial<Float>()
            fadeIn(spec) togetherWith fadeOut(spec) using
                SizeTransform(clip = true) { _, _ -> if (reduced) snap() else ThatsTheNumberMotion.spatial() }
        },
        modifier = Modifier.bringIntoViewRequester(requester),
        label = "opened",
    ) { number ->
        if (number != null) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberCardView(
                    card = number.card,
                    note = Notes.noteOf(number.number),
                    head = true,
                    history = history(number.entry),
                    modifier = Modifier.testTag(NotebookTags.OPENED),
                )
                number.grids?.let { GridsDoor(number.number, it, onGrids) }
            }
        } else {
            Spacer(Modifier.fillMaxWidth())
        }
    }
}

/**
 * The door to [number]'s grids in the Lattice (PLANNING.md §7.16; Open 108), a row on the card's ground
 * under it: which grids, how many of them are solved, and a chevron. The whole row is the button,
 * heard as one sentence.
 */
@Composable
private fun GridsDoor(number: Int, grids: GridsUi, onGrids: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(GroupShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .testTag(NotebookTags.GRIDS)
            .clickable(role = Role.Button) { onGrids(number) }
            .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = gridsOf(number),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = pluralStringResource(R.plurals.notebook_grids_solved, grids.solved, grids.solved, grids.grids),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            GameIcons.Open,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** What the tests find the page's parts by. */
object NotebookTags {
    const val PAGE = "notebook_page"
    const val BACK = "notebook_back"
    const val COUNT = "notebook_count"
    const val FIND = "notebook_find"
    const val MISSING = "notebook_missing"
    const val LENSES = "notebook_lenses"
    const val LENS_SENTENCE = "notebook_lens_sentence"
    const val HUNDRED = "notebook_hundred"
    const val HUNDRED_PREVIOUS = "notebook_hundred_previous"
    const val HUNDRED_NEXT = "notebook_hundred_next"
    const val KEY = "notebook_key"
    const val OPENED = "notebook_opened"
    const val GRIDS = "notebook_grids"

    fun lens(fact: NumberFact) = "notebook_lens_${fact.name.lowercase()}"

    fun cell(number: Int) = "notebook_cell_$number"
}

/** How much of the card is brought into view when a number opens: its number, factors and history. */
private val HEAD = 180.dp
