package com.callbackdev.thatsthenumber.feature.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneLine
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import java.time.LocalDate

/**
 * The distribution (PLANNING.md §4.8, §7.17): a row each from the level's fewest moves to its most,
 * then the games not found, each its label on a small tile, a bar drawn against the longest row,
 * and its count. The latest game's bar is lit in the ink blue (on this page, as on the board, the
 * blue says found), the others on the keys' ground; a row with no game keeps a sliver, so the rows
 * stay a column. The bars are at rest when the page is drawn, and grow or shrink into their new
 * lengths when a game or a level is chosen; at once under reduced motion.
 *
 * Each row is one sentence for TalkBack: "In 3 steps: 12 games. Your latest game."
 */
@Composable
internal fun Distribution(shown: DailyStatisticsUi, reduced: Boolean, modifier: Modifier = Modifier) {
    val longest = shown.longest.coerceAtLeast(1)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        shown.rows.forEach { row ->
            val said = rowSaid(rowHeading(shown.kind, row.moves), row.count, row.latest)
            Row(
                Modifier.countedRow(ProgressTags.row(row.moves), said),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowLabel(
                    row.moves?.let {
                        numberFormat().format(it)
                    } ?: stringResource(R.string.progress_not_found_mark),
                )
                Spacer(Modifier.width(12.dp))
                BarAndCount(row.count, longest, row.latest, reduced)
            }
        }
    }
}

/**
 * Slide's rows (PLANNING.md §7.17), as [Distribution]'s but for their labels, which are words ("One
 * more") and stand in a column of their own; at a large text size each stands over its bar instead,
 * so no word is broken and the bar keeps its room.
 */
@Composable
internal fun SlideRows(shown: SlideStatisticsUi, reduced: Boolean, modifier: Modifier = Modifier) {
    val longest = shown.longest.coerceAtLeast(1)
    val density = LocalDensity.current
    val over = density.fontScale > LABEL_BESIDE
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        shown.rows.forEach { row ->
            val label = slideRowName(row.row)
            val counted = Modifier.countedRow(ProgressTags.row(row.row), rowSaid(label, row.count, row.latest))
            val words = @Composable { place: Modifier ->
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = place)
            }
            if (over) {
                Column(counted, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    words(Modifier)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BarAndCount(row.count, longest, row.latest, reduced)
                    }
                }
            } else {
                Row(counted, verticalAlignment = Alignment.CenterVertically) {
                    words(Modifier.width(with(density) { LABEL_WORDS.toDp() }))
                    Spacer(Modifier.width(8.dp))
                    BarAndCount(row.count, longest, row.latest, reduced)
                }
            }
        }
    }
}

/**
 * The Lattice's rows (PLANNING.md §7.17; Open 96): a number each, in the ladder's order, its label tile the
 * number, its bar the share of its own grids that are solved, then "12 of 150". Every bar has the same room,
 * the widest count's words left to it, so that the shares are read one against the other. At a large text
 * size the words stand under their bar, as Slide's stand over theirs.
 */
@Composable
internal fun LatticeRows(shown: LatticeStatisticsUi, reduced: Boolean, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val counts = shown.rows.map { stringResource(R.string.progress_near, it.solved, it.grids) }
    val style = MaterialTheme.typography.labelLarge.tabular()
    val measurer = rememberTextMeasurer()
    val widest = counts.maxOf { measurer.measure(it, style, softWrap = false).size.width }
    val room = with(density) { widest.toDp() }
    val under = density.fontScale > LABEL_BESIDE
    // Words under a bar stand nearer to it than to the next one.
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (under) 20.dp else 8.dp)) {
        shown.rows.forEachIndexed { index, row ->
            Row(
                Modifier.countedRow(ProgressTags.lattice(row.number), latticeRowSaid(row)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowLabel(numberFormat().format(row.number))
                Spacer(Modifier.width(12.dp))
                if (under) {
                    Column(Modifier.weight(1f)) {
                        Bar(row.share, row.latest, reduced, Modifier.fillMaxWidth())
                        Count(counts[index], quiet = row.solved == 0)
                    }
                } else {
                    Bar(row.share, row.latest, reduced, Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    Count(counts[index], quiet = row.solved == 0, Modifier.width(room))
                }
            }
        }
    }
}

/** A row that counts games: one sentence for TalkBack, a label tile's height at the least. */
private fun Modifier.countedRow(tag: String, said: String): Modifier = fillMaxWidth()
    .heightIn(min = LABEL_TILE)
    .testTag(tag)
    .clearAndSetSemantics { contentDescription = said }

/** A row's bar, drawn against the [longest] row's, lit when the latest game is in it, and its [count]. */
@Composable
private fun RowScope.BarAndCount(count: Int, longest: Int, lit: Boolean, reduced: Boolean) {
    Bar(count.toFloat() / longest, lit, reduced, Modifier.weight(1f))
    Spacer(Modifier.width(12.dp))
    Count(numberFormat().format(count), quiet = count == 0, Modifier.widthIn(min = COUNT_ROOM))
}

/** A bar [share] of its room long, a sliver at the least. */
@Composable
private fun Bar(share: Float, lit: Boolean, reduced: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    // A row stays in its place as a game or a level is chosen, and grows from its old length.
    val length by animateFloatAsState(
        targetValue = share,
        animationSpec = if (reduced) snap() else ThatsTheNumberMotion.spatial(),
        label = "bar",
    )
    BoxWithConstraints(modifier) {
        val shape = RoundedCornerShape(BAR_CORNER)
        val rim = if (lit) numberRim() else null
        Box(
            Modifier
                .width((maxWidth * length).coerceAtLeast(MIN_BAR))
                .height(BAR_HEIGHT)
                .background(if (lit) PieceColors.Number else colors.surfaceContainerHighest, shape)
                .then(if (rim != null) Modifier.border(RIM_WIDTH, rim, shape) else Modifier),
        )
    }
}

/** What a row counts, in words; [quiet] when it counts nothing. */
@Composable
private fun Count(words: String, quiet: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = words,
        style = MaterialTheme.typography.labelLarge.tabular(),
        color = if (quiet) colors.onSurfaceVariant else colors.onSurface,
        textAlign = TextAlign.End,
        modifier = modifier,
    )
}

/** A row's label on a small tile of the keys' ground, its figure sized by the tile, never by the text size. */
@Composable
private fun RowLabel(label: String) {
    Box(
        Modifier
            .size(LABEL_TILE)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(TILE_CORNER_PERCENT)),
        contentAlignment = Alignment.Center,
    ) {
        val size = with(LocalDensity.current) { (LABEL_TILE * LABEL_SHARE).toSp() }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.tabular().copy(fontSize = size, lineHeight = size),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * A milestone (PLANNING.md §4.8, §7.17): its badge (the ink blue tile with a check once reached, an
 * empty outline until then), its name and what it asks, then the day it was reached, or how near it
 * is: as tiles filled up to the count when it asks for seven or fewer, as a thin line past that, and
 * "Not yet" when it asks for one. Read as one phrase.
 */
@Composable
internal fun MilestoneRow(milestone: MilestoneUi, today: LocalDate) {
    val colors = MaterialTheme.colorScheme
    val reachedOn = milestone.reachedOn
    Row(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .testTag(ProgressTags.milestone(milestone.milestone.name))
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Badge(reached = reachedOn != null)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(milestoneName(milestone.milestone)), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(milestoneLine(milestone.milestone)),
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            if (reachedOn != null) {
                Text(
                    text = stringResource(R.string.progress_reached_on, reachedDate(reachedOn, today)),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
            } else {
                Nearness(milestone)
            }
        }
    }
}

@Composable
private fun Badge(reached: Boolean) {
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    Box(
        Modifier
            .size(BADGE)
            .then(if (reached) Modifier.inkBlue(shape) else Modifier.border(2.dp, outline(), shape)),
        contentAlignment = Alignment.Center,
    ) {
        if (reached) {
            Icon(
                GameIcons.Check,
                contentDescription = null,
                tint = PieceColors.OnNumber,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * How near a milestone is: its tiles filled so far, or its line, and the words "3 of 7"; "Not yet" for
 * one of one. A tile of Slide's has its line, in doublings, and says the highest tile made (Open 85).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Nearness(milestone: MilestoneUi) {
    val colors = MaterialTheme.colorScheme
    val near = milestone.nearness
    val highest = milestone.highestTile
    val words = when {
        // A tile's numeral has no thousands separator (§7.2).
        highest != null -> stringResource(R.string.progress_slide_highest, highest.toString())

        near.target <= 1 || milestone.tile -> stringResource(R.string.progress_not_yet)

        else -> stringResource(R.string.progress_near, near.count, near.target)
    }
    val label = @Composable {
        Text(words, style = MaterialTheme.typography.labelLarge.tabular(), color = colors.onSurfaceVariant)
    }
    when {
        near.target <= 1 -> label()

        near.target <= MAX_TILES -> FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
                repeat(near.target) { i ->
                    Box(
                        Modifier
                            .size(MINI_TILE)
                            .then(
                                if (i < near.count) {
                                    Modifier.inkBlue(shape)
                                } else {
                                    Modifier.border(1.5.dp, outline(), shape)
                                },
                            ),
                    )
                }
            }
            label()
        }

        else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .height(LINE_HEIGHT)
                    .background(colors.surfaceContainerHighest, CircleShape)
                    .clearAndSetSemantics {},
            ) {
                if (near.count > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth(near.count.toFloat() / near.target)
                            .fillMaxHeight()
                            .inkBlue(CircleShape),
                    )
                }
            }
            label()
        }
    }
}

/** The ink blue of a number found, with its rim on a dark page. */
@Composable
private fun Modifier.inkBlue(shape: Shape): Modifier {
    val rim = numberRim()
    return background(PieceColors.Number, shape).then(if (rim != null) Modifier.border(1.dp, rim, shape) else Modifier)
}

/** An outline still to fill: the page's ink, quiet, so it is seen on the group's ground. */
@Composable
private fun outline(): Color = MaterialTheme.colorScheme.outline

private val LABEL_TILE = 36.dp

/** A row label's figure, as a share of its tile's side. */
private const val LABEL_SHARE = 0.44f

/** The room of a label in words, grown with the text, and the text size past which it stands over its bar. */
private val LABEL_WORDS = 96.sp
private const val LABEL_BESIDE = 1.3f
private val BAR_HEIGHT = 24.dp
private val BAR_CORNER = 6.dp
private val MIN_BAR = 4.dp

/** What a bar leaves after it for its count. */
private val COUNT_ROOM = 24.dp
private val BADGE = 40.dp
private val MINI_TILE = 14.dp
private val LINE_HEIGHT = 6.dp

/** A milestone of up to seven is drawn as its tiles; past that, as a line. */
private const val MAX_TILES = 7
