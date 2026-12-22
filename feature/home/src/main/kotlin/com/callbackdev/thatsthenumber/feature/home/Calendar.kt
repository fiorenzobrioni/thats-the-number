package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.DENSE_TARGETS_TAG
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveDay
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields

/**
 * The calendar (PLANNING.md §7.12, the first plan's A): a month of the dailies, turned with two
 * buttons beside its name; each day its date and two small marks, Target then the Riddle, each the
 * best of the game's three levels; a day touched opens under the month with its two rows, touched
 * again it closes. Under the days the month's sentence and the key.
 */
@Composable
internal fun Calendar(
    state: HomeUiState,
    onMonth: (YearMonth) -> Unit,
    onDay: (LocalDate) -> Unit,
    onDaily: (GameKind, Level, LocalDate) -> Unit,
) {
    val reduced = reducedMotion()
    Group(Modifier.testTag(HomeTags.CALENDAR), horizontal = CARD_MARGIN) {
        Eyebrow(stringResource(R.string.home_calendar))
        Spacer(Modifier.height(4.dp))
        MonthHeader(state.month, onMonth)
        Spacer(Modifier.height(4.dp))
        Weekdays()
        // A month turned slides its days in from the side it was turned to; a fade under reduced
        // motion. The same month with a result more is drawn in place.
        AnimatedContent(
            targetState = state.month,
            contentKey = { it.month },
            transitionSpec = {
                if (reduced) {
                    fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
                } else {
                    val sign = if (targetState.month > initialState.month) 1 else -1
                    (
                        fadeIn(ThatsTheNumberMotion.spatial()) +
                            slideInHorizontally(ThatsTheNumberMotion.spatial()) { sign * it / MONTH_SLIDE }
                        ) togetherWith (
                        fadeOut(ThatsTheNumberMotion.spatial()) +
                            slideOutHorizontally(ThatsTheNumberMotion.spatial()) { -sign * it / MONTH_SLIDE }
                        )
                } using SizeTransform(clip = false) { _, _ -> if (reduced) snap() else ThatsTheNumberMotion.spatial() }
            },
            label = "month",
        ) { month ->
            Weeks(month, state.date, state.opened?.date, onDay)
        }
        // The day opened, under the month: it opens and closes in place, its size on the family's spring.
        AnimatedContent(
            targetState = state.opened,
            contentKey = { it?.date },
            transitionSpec = {
                val spec = if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.spatial<Float>()
                fadeIn(spec) togetherWith fadeOut(spec) using
                    SizeTransform(clip = true) { _, _ -> if (reduced) snap() else ThatsTheNumberMotion.spatial() }
            },
            label = "day",
        ) { opened ->
            if (opened != null) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    OpenedDay(opened, onDaily)
                }
            } else {
                Spacer(Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = monthSentence(state.month),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
        Spacer(Modifier.height(12.dp))
        CalendarKey()
    }
}

@Composable
private fun MonthHeader(month: ArchiveMonth, onMonth: (YearMonth) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonthButton(month.previous, previous = true, onMonth)
        Text(
            text = monthTitle(month.month),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        MonthButton(month.next, previous = false, onMonth)
    }
}

/** A month's arrow; none at the archive's ends, where there is nowhere to go. */
@Composable
private fun MonthButton(target: YearMonth?, previous: Boolean, onMonth: (YearMonth) -> Unit) {
    if (target == null) {
        Spacer(Modifier.size(48.dp))
        return
    }
    IconButton(
        onClick = { onMonth(target) },
        modifier = Modifier.testTag(if (previous) HomeTags.MONTH_PREVIOUS else HomeTags.MONTH_NEXT),
    ) {
        Icon(
            GameIcons.Open,
            contentDescription = stringResource(
                if (previous) R.string.home_month_previous else R.string.home_month_next,
            ),
            // The chevron points to the month it turns to, in either direction of writing.
            modifier = Modifier
                .size(24.dp)
                .rotate(if (previous) 180f else 0f),
        )
    }
}

/** The weekdays' initials: the days themselves say their whole date to TalkBack. */
@Composable
private fun Weekdays() {
    val locale = locale()
    val first = WeekFields.of(locale).firstDayOfWeek
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .clearAndSetSemantics {},
    ) {
        repeat(DAYS_A_WEEK) { i ->
            Text(
                text = first.plus(i.toLong()).getDisplayName(TextStyle.NARROW, locale),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * The month's days in weeks starting on the locale's first day, each a seventh of the column:
 * targets under a finger's 48dp on a narrow phone, packed on purpose as the keyboard's keys are.
 */
@Composable
private fun Weeks(month: ArchiveMonth, today: LocalDate, opened: LocalDate?, onDay: (LocalDate) -> Unit) {
    val first = WeekFields.of(locale()).firstDayOfWeek
    val lead = (month.days.first().date.dayOfWeek.value - first.value + DAYS_A_WEEK) % DAYS_A_WEEK
    val weeks = (List<ArchiveDay?>(lead) { null } + month.days).chunked(DAYS_A_WEEK)
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(DENSE_TARGETS_TAG),
    ) {
        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(DAYS_A_WEEK) { i ->
                    Box(Modifier.weight(1f)) {
                        week.getOrNull(i)?.let { Day(it, it.date == today, it.date == opened, onDay) }
                    }
                }
            }
        }
    }
}

/**
 * A day: its date and its two marks. Today is ringed; a day opened takes the card's higher ground; a day before the first daily
 * or ahead is faint and takes no touch. Heard as one sentence.
 */
@Composable
private fun Day(day: ArchiveDay, today: Boolean, opened: Boolean, onDay: (LocalDate) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val said = daySaid(day)
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .height(DAY_HEIGHT)
            .padding(1.5.dp)
            .testTag(HomeTags.day(day.date))
            .semantics {
                contentDescription = said
                // Said of the day opened alone: of every other the phone would say "not selected" first.
                if (day.playable && opened) selected = true
            }
            .clip(shape)
            .then(if (day.playable) Modifier.clickable { onDay(day.date) } else Modifier)
            // The ground of the day opened is the panel's under the month, one step above the
            // card, and below a missed mark's: the sunk mark keeps its edge on it.
            .then(if (opened) Modifier.background(colors.surfaceContainerHigh, shape) else Modifier)
            .then(if (today) Modifier.border(2.dp, colors.onSurface, shape) else Modifier)
            .padding(top = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The date is sized by the cell, not by the text size, as a tile's symbol is.
        val size = with(LocalDensity.current) { DATE_SIZE.toSp() }
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelLarge.tabular().copy(
                fontSize = size,
                lineHeight = size,
                fontWeight = if (today) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (day.playable) colors.onSurface else colors.onSurface.copy(alpha = FAINT),
            modifier = Modifier.clearAndSetSemantics {},
        )
        if (day.place == DayPlace.PAST || day.place == DayPlace.TODAY) {
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(MARK_GAP)) {
                day.games.forEach { ResultMark(it.result, it.caughtUp, MARK) }
            }
        }
    }
}

/**
 * A game's result on a day (PLANNING.md §7.12), colour and shape together, as the pieces are
 * coloured: found, the number's ink blue square, rimmed on a dark page; missed, a square sunk into
 * the page; under way, the amber circle; not played, an empty outline. A result caught up later
 * carries a small dot in its corner.
 */
@Composable
private fun ResultMark(result: DayResult, caughtUp: Boolean, size: Dp) {
    val colors = MaterialTheme.colorScheme
    val square = RoundedCornerShape(percent = TILE_CORNER_PERCENT)
    val mark = Modifier
        .size(size)
        .clearAndSetSemantics {}
    when (result) {
        DayResult.WON -> {
            val rim = numberRim()
            Box(
                mark
                    .background(PieceColors.Number, square)
                    .then(if (rim != null) Modifier.border(1.dp, rim, square) else Modifier),
                contentAlignment = Alignment.TopEnd,
            ) {
                if (caughtUp) LaterDot(PieceColors.OnNumber, size)
            }
        }

        DayResult.LOST -> Box(
            mark
                .graphicsLayer {
                    scaleX = SUNK
                    scaleY = SUNK
                }
                .background(colors.surfaceContainerHighest, square),
            contentAlignment = Alignment.TopEnd,
        ) {
            if (caughtUp) LaterDot(colors.onSurfaceVariant, size)
        }

        DayResult.UNDER_WAY -> Box(mark.background(PieceColors.Chosen, CircleShape))

        DayResult.NOT_PLAYED -> Box(mark.border(1.dp, colors.outline, square))
    }
}

/** The dot of a result caught up later, in its mark's top corner. */
@Composable
private fun LaterDot(color: Color, size: Dp) {
    Box(
        Modifier
            .padding(size * DOT_INSET)
            .size(size * DOT)
            .background(color, CircleShape),
    )
}

/** A day opened (PLANNING.md §7.12): its date and number, and its two rows, each "Play", "Take up" or "See". */
@Composable
private fun OpenedDay(opened: OpenedDayUi, onDaily: (GameKind, Level, LocalDate) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(18.dp))
            .testTag(HomeTags.OPENED)
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_opened, dayDate(opened.date), opened.number),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        opened.rows.forEach { row ->
            DayRow(
                row = row,
                withAction = true,
                onClick = { onDaily(row.kind, row.level, opened.date) },
                modifier = Modifier.testTag(HomeTags.opened(row.kind)),
            )
        }
    }
}

/** What a day's marks mean, each beside its mark. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarKey() {
    @Composable
    fun item(label: String, glyph: @Composable () -> Unit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            glyph()
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        item(stringResource(R.string.home_key_found)) { ResultMark(DayResult.WON, caughtUp = false, KEY_MARK) }
        item(stringResource(R.string.home_key_missed)) { ResultMark(DayResult.LOST, caughtUp = false, KEY_MARK) }
        item(stringResource(R.string.home_key_under_way)) {
            ResultMark(DayResult.UNDER_WAY, caughtUp = false, KEY_MARK)
        }
        item(stringResource(R.string.home_key_not_played)) {
            ResultMark(DayResult.NOT_PLAYED, caughtUp = false, KEY_MARK)
        }
        item(stringResource(R.string.home_key_later)) { ResultMark(DayResult.WON, caughtUp = true, KEY_MARK) }
    }
}

private const val DAYS_A_WEEK = 7

/** A month turned slides by this share of its width. */
private const val MONTH_SLIDE = 6

/** The calendar card's inner margin: narrow, so that a day's cell stays wide on a 320dp phone. */
private val CARD_MARGIN = 6.dp
private val DAY_HEIGHT = 54.dp
private val DATE_SIZE = 15.dp

/** A day's two marks (the owner, Open 45): at 11dp a found and a not played stand apart on a dark page. */
private val MARK = 11.dp
private val MARK_GAP = 4.dp
private val KEY_MARK = 12.dp

/** A missed mark sinks: a little smaller, on the quietest ground, without an outline. */
private const val SUNK = 0.96f

/** The dot of a result caught up later, as shares of its mark's side. */
private const val DOT = 0.3f
private const val DOT_INSET = 0.12f

/** A day that takes no touch: before the first daily, or ahead. */
private const val FAINT = 0.38f
