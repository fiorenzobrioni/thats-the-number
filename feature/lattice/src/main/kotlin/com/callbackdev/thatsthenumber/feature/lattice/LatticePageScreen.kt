package com.callbackdev.thatsthenumber.feature.lattice

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.components.DENSE_TARGETS_TAG
import com.callbackdev.thatsthenumber.core.designsystem.components.StandingCell
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What a touch on the Lattice's page asks of its view model. */
class LatticePageActions(
    val onBack: () -> Unit = {},
    val onNumber: (Int) -> Unit = {},
    val onLevel: (Level) -> Unit = {},
    /** A grid of the number and level shown, by its place from 0. */
    val onGrid: (Int) -> Unit = {},
    val onNotes: (LatticeNotes) -> Unit = {},
)

/**
 * The Lattice's page (PLANNING.md §7.27), drawn from [state], one column that scrolls: its sentence, the
 * ladder of the seven numbers, the number chosen with its levels, its grids and the one button, who
 * writes the notes. At rest when it is drawn. Its button is the page's ink: the pavone's is the start
 * page's alone (§7.13).
 */
@Composable
fun LatticePageScreen(state: LatticePageUiState, actions: LatticePageActions, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopBar(actions.onBack)
            Column(
                Modifier
                    .fillMaxSize()
                    .testTag(LatticePageTags.PAGE)
                    .verticalScroll(rememberScrollState())
                    .padding(pageGutter(sideInsets = false))
                    .padding(horizontal = ScreenMargin)
                    .padding(top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.lattice_page_line),
                    style = MaterialTheme.typography.bodyLarge.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                Ladder(state.ladder, actions.onNumber)
                NumberCard(state, actions)
                NotesCard(state.notes, actions.onNotes)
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
            text = stringResource(DSR.string.lattice_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
    }
}

/** The seven numbers, four over three, a choice of one: every tile of a row as high as its highest. */
@Composable
private fun Ladder(ladder: List<RungUi>, onNumber: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().testTag(LatticePageTags.LADDER).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (row in ladder.chunked(LADDER_ROW)) {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (rung in row) Rung(rung, { onNumber(rung.number) }, Modifier.weight(1f).fillMaxHeight())
                repeat(LADDER_ROW - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * A number of the ladder over its grids' size; the one chosen in the dress's ink, as a segment is. One
 * whose every grid is solved carries a check, and says so: "8, 4 by 4, all solved".
 */
@Composable
private fun Rung(rung: RungUi, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val reduced = reducedMotion()
    val ground by animateColorAsState(
        if (rung.chosen) colors.inverseSurface else colors.surfaceContainerHighest,
        ThatsTheNumberMotion.effects(reduced),
        label = "rung",
    )
    val ink = if (rung.chosen) colors.inverseOnSurface else colors.onSurface
    val size = stringResource(R.string.lattice_page_size, rung.side)
    val said = stringResource(
        if (rung.whole) R.string.lattice_page_number_whole else R.string.lattice_page_number,
        rung.number,
        size,
    )
    Box(
        modifier
            .testTag(LatticePageTags.number(rung.number))
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ground)
            .semantics { contentDescription = said }
            .selectable(selected = rung.chosen, role = Role.RadioButton, onClick = onClick),
    ) {
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 4.dp, vertical = 8.dp)
                .clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rung.number.toString(),
                style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                color = ink,
            )
            Text(
                text = size,
                style = MaterialTheme.typography.bodySmall,
                color = if (rung.chosen) ink else colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (rung.whole) {
            Icon(
                GameIcons.Check,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 4.dp).size(16.dp),
            )
        }
    }
}

@Composable
private fun Card(tag: String, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier
        .fillMaxWidth()
        .testTag(tag)
        .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
        .padding(horizontal = 12.dp, vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    content = content,
)

/** The number chosen: its divisors, its levels, its grids there, how many are solved, and one button. */
@Composable
private fun NumberCard(state: LatticePageUiState, actions: LatticePageActions) = Card(LatticePageTags.NUMBER) {
    // The numbers hold together and the line breaks after its colon; written large it breaks where it must.
    val held = LocalDensity.current.fontScale <= HELD_UP_TO
    val divisors = state.divisors.joinToString(if (held) ",\u00A0" else ", ")
    Text(
        text = stringResource(R.string.lattice_page_divisors, state.number, divisors),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
    )
    Spacer(Modifier.height(16.dp))
    if (state.levels.size > 1) {
        ChoiceSegments(
            options = state.levels,
            selected = state.level,
            label = { stringResource(levelName(it)) },
            onSelect = actions.onLevel,
            tag = LatticePageTags::level,
        )
        Spacer(Modifier.height(12.dp))
    }
    Quiet(stringResource(levelAsks(state.level)))
    Spacer(Modifier.height(16.dp))
    Grids(state.grids, actions.onGrid)
    Spacer(Modifier.height(18.dp))
    val door = state.door
    Text(
        text = if (door == null) {
            stringResource(R.string.lattice_page_all, state.grids.size)
        } else {
            pluralStringResource(R.plurals.lattice_page_solved, state.solved, state.solved, state.grids.size)
        },
        style = MaterialTheme.typography.titleMedium.balanced(),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp).testTag(LatticePageTags.COUNT),
    )
    if (door != null) {
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { actions.onGrid(door.place) },
            colors = inkButtonColors(),
            modifier = Modifier.heightIn(min = 56.dp).testTag(LatticePageTags.OPEN),
        ) {
            Text(
                text = stringResource(
                    if (door.takeUp) R.string.lattice_page_take_up else R.string.lattice_page_play,
                    door.place + 1,
                ),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** What a level asks of the player (PLANNING.md §4.11, §7.27). */
@StringRes
private fun levelAsks(level: Level): Int = when (level) {
    Level.BASE -> R.string.lattice_page_base
    Level.INTERMEDIATE -> R.string.lattice_page_intermediate
    Level.ADVANCED -> R.string.lattice_page_advanced
}

/**
 * The grids of the number and level, in rows of ten, dense targets as the calendar's days (Open 40): one
 * solved as the notebook draws a number found, one to play an open cell, one under way ringed in amber.
 */
@Composable
private fun Grids(grids: List<GridUi>, onGrid: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val slot = minOf(maxWidth / GRIDS_ROW, SLOT_MAX)
        Column(Modifier.testTag(DENSE_TARGETS_TAG)) {
            for (row in grids.chunked(GRIDS_ROW)) {
                Row { for (grid in row) GridSlot(grid, slot, onClick = { onGrid(grid.place) }) }
            }
        }
    }
}

@Composable
private fun GridSlot(grid: GridUi, slot: Dp, onClick: () -> Unit) {
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    val said = stringResource(gridSaid(grid.standing), grid.place + 1)
    val ring = if (grid.standing == GridStanding.UNDER_WAY) {
        Modifier.border(RING, PieceColors.Chosen, shape)
    } else {
        Modifier
    }
    Box(
        Modifier
            .size(slot)
            .testTag(LatticePageTags.grid(grid.place))
            .clip(shape)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = said
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .padding(RING_OUTSIDE)
            .then(ring)
            .padding(RING),
        contentAlignment = Alignment.Center,
    ) {
        val size = slot - (RING_OUTSIDE + RING) * 2
        when (grid.standing) {
            GridStanding.SOLVED -> StandingCell(grid.place + 1, NumberStanding.FOUND, size)
            GridStanding.SOLVED_WITH_HELP -> StandingCell(grid.place + 1, NumberStanding.FOUND_WITH_HELP, size)
            GridStanding.TO_PLAY, GridStanding.UNDER_WAY -> OpenCell(grid.place + 1, size)
        }
    }
}

/** A grid not solved, as an open cell of the board: its number in the page's ink, sized by the cell. */
@Composable
private fun OpenCell(number: Int, size: Dp) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(size)
            .background(colors.surfaceContainerLowest, RoundedCornerShape(TILE_CORNER_PERCENT)),
        contentAlignment = Alignment.Center,
    ) {
        val figure = with(LocalDensity.current) { (size * NUMERAL).toSp() }
        Text(
            text = number.toString(),
            style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(fontSize = figure, lineHeight = figure),
            color = colors.onSurface,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@StringRes
private fun gridSaid(standing: GridStanding): Int = when (standing) {
    GridStanding.TO_PLAY -> R.string.lattice_page_grid_to_play
    GridStanding.UNDER_WAY -> R.string.lattice_page_grid_under_way
    GridStanding.SOLVED -> R.string.lattice_page_grid_solved
    GridStanding.SOLVED_WITH_HELP -> R.string.lattice_page_grid_helped
}

/** Who writes the notes (PLANNING.md §4.11), the setting kept at a touch. */
@Composable
private fun NotesCard(notes: LatticeNotes, onNotes: (LatticeNotes) -> Unit) = Card(LatticePageTags.NOTES) {
    val title = stringResource(R.string.lattice_page_notes)
    Text(
        text = title.uppercase(LocalConfiguration.current.locales[0]),
        style = ThatsTheNumberTheme.type.eyebrow,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = title
            heading()
        },
    )
    Spacer(Modifier.height(14.dp))
    ChoiceSegments(
        options = LatticeNotes.entries,
        selected = notes,
        label = {
            stringResource(
                when (it) {
                    LatticeNotes.HAND -> R.string.lattice_page_by_hand
                    LatticeNotes.APP -> R.string.lattice_page_by_app
                },
            )
        },
        onSelect = onNotes,
        tag = LatticePageTags::notes,
    )
    Spacer(Modifier.height(12.dp))
    Quiet(stringResource(R.string.lattice_page_notes_line))
}

@Composable
private fun Quiet(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.bodyMedium.balanced(),
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    modifier = Modifier.padding(horizontal = 8.dp),
)

/** What the tests find the page's parts by. */
object LatticePageTags {
    const val PAGE = "lattices_page"
    const val LADDER = "lattices_ladder"
    const val NUMBER = "lattices_number"
    const val COUNT = "lattices_count"
    const val OPEN = "lattices_open"
    const val NOTES = "lattices_notes"

    fun number(number: Int) = "lattices_number_$number"

    fun level(level: Level) = "lattices_level_${level.name.lowercase()}"

    /** By its place, from 0. */
    fun grid(place: Int) = "lattices_grid_$place"

    fun notes(notes: LatticeNotes) = "lattices_notes_${notes.name.lowercase()}"
}

private const val LADDER_ROW = 4
private const val GRIDS_ROW = 10

/** Past this text size the divisors no longer hold together on one line. */
private const val HELD_UP_TO = 1.15f

/** A grid's slot at its widest, on an open foldable: a finger's width. */
private val SLOT_MAX = 48.dp

/** The ring of a grid under way, in its slot's margin, and what is left free around it. */
private val RING = 2.dp
private val RING_OUTSIDE = 1.dp

/** A numeral's height as a share of its cell, the notebook's. */
private const val NUMERAL = 0.42f
