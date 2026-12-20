package com.callbackdev.thatsthenumber.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.callbackdev.thatsthenumber.core.domain.card.CardFit
import com.callbackdev.thatsthenumber.core.domain.card.CardForm
import com.callbackdev.thatsthenumber.core.domain.card.CardPlan
import com.callbackdev.thatsthenumber.core.domain.card.CardSpec
import com.callbackdev.thatsthenumber.core.domain.card.Eyebrow
import com.callbackdev.thatsthenumber.core.domain.card.RowLabel
import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.card.WidgetType
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * «Today's numbers», the home-screen card (PLANNING.md §4.18, §8): a row a game, Target then the
 * Riddle, at the player's level, each with its standing's mark as the calendar draws it and in words;
 * the eyebrow with the day's number, the date and the streaks around them. Its forms and their
 * arithmetic are [CardFit]'s; this file draws them. A game's row opens that game of today; the rest of
 * the card, the start page.
 *
 * | rank | what | size | weight | ink |
 * |---|---|---|---|---|
 * | 1 | the marks: found, missed, under way, to play | 8 to 24 dp | – | the pieces' own; the ink |
 * | 2 | a game's name (its initial where narrow) | [WidgetType.BODY] | Medium | strong |
 * | 3 | its standing in words ("Found with help") | [WidgetType.LABEL] | Regular | quiet |
 * | 4 | the eyebrow, the date, the level, the streaks | [WidgetType.CAPTION], [WidgetType.BODY], [WidgetType.LABEL] | Medium; Regular | quiet; strong |
 */
class TodayCardWidget : GlanceAppWidget() {
    /** Exact, so [LocalSize] is the size the launcher granted: every form is read off it. */
    override val sizeMode: SizeMode = SizeMode.Exact

    /** The picker's generated preview (API 35+): the placement it lands at, and a narrow card. */
    override val previewSizeMode = SizeMode.Responsive(setOf(WidgetSamples.FourByTwo, WidgetSamples.TwoByTwo))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrDefault(0)
        val models = CardModels(context, appWidgetId)
        // Read before the load, so only a change after it reloads (WidgetRefresh).
        val loadedAt = WidgetRefresh.revision.value
        val initial = models.load()
        provideContent {
            TodayCardContent(rememberWidgetModel(appWidgetId, initial, loadedAt) { models.load() })
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { TodayCardContent(WidgetSamples.model()) }
    }

    /** The app's card that says so, and the reason in the app's log, instead of Glance's blank box. */
    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        WidgetFailure.show(context, appWidgetId, throwable)
    }
}

/**
 * The card's receiver, and its own duties: a removed card takes its look with it, and the last card
 * gone takes the midnight alarm with it, so nothing of the app waits on a midnight no card shows.
 */
class TodayCardReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayCardWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext
        WidgetRefresh.forget(appWidgetIds)
        // Glance's own onDeleted has already held the broadcast open with goAsync, which hands its
        // pending result out once: here it may be null, and finishing a null crashes the process.
        // The look is forgotten in the time Glance's own work keeps the broadcast open; if the
        // process went first, a few bytes stay under an id never reused.
        val pending: PendingResult? = goAsync()
        Cleanup.launch {
            try {
                runCatching { app.widgetEntryPoint().looks().forget(appWidgetIds) }
            } finally {
                pending?.finish()
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        runCatching { context.widgetEntryPoint().midnight().disarm() }
    }

    private companion object {
        val Cleanup = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}

/**
 * The whole card for [model] at [LocalSize]: split off the widget so the settings page's preview and
 * the tests draw the same composition the launcher does.
 */
@Composable
fun TodayCardContent(model: WidgetModel) {
    val context = LocalContext.current
    val size = LocalSize.current
    val form = CardFit.form(size.width.value, size.height.value)
    val (horizontal, vertical) = when (form) {
        CardForm.CELL -> CardFit.CELL_PADDING to CardFit.CARD_PADDING_SNUG
        CardForm.ROW -> CardFit.CARD_PADDING to CardFit.CARD_PADDING_SNUG
        CardForm.TALL -> CardFit.CARD_PADDING to CardFit.CARD_PADDING
    }
    WidgetCard(model, horizontal.dp, vertical.dp) { palette ->
        val today = model.today
        if (today == null) {
            MessageContent(
                context.getString(R.string.widget_unavailable_title),
                context.getString(R.string.widget_unavailable_hint).takeIf { form != CardForm.CELL },
                palette,
            )
        } else {
            val parts =
                remember(today, palette, size, model.look) { CardParts(context, today, palette, size, model.look) }
            when (parts.plan.form) {
                CardForm.TALL -> TallContent(parts)
                CardForm.ROW -> RowContent(parts)
                CardForm.CELL -> CellContent(parts)
            }
        }
    }
}

/** What every form draws from: the day, its words measured in the launcher's face, and the plan. */
private class CardParts(
    val context: Context,
    val today: TodayCard,
    val palette: CardPalette,
    size: DpSize,
    look: WidgetLook,
) {
    val texts = CardTexts(context, today)
    val scale = fontScale(context)
    val density = context.resources.displayMetrics.density
    private val words = texts.measured()
    val plan: CardPlan = CardFit.plan(
        CardSpec(
            size.width.value,
            size.height.value,
            scale,
            words,
            showDate = look.showDate,
            showStreak = look.showStreak,
        ),
    )

    fun label(row: DayRow): String = if (plan.label == RowLabel.NAME) texts.name(row.kind) else texts.initial(row.kind)

    /**
     * The label's column on a tall card, as wide as the widest name (or initial) and level line, so
     * the two rows' marks stand aligned.
     */
    val labelWidth: Float = maxOf(
        (if (plan.label == RowLabel.NAME) words.nameEm else words.initialEm) * plan.labelSp * scale,
        if (plan.level) words.levelEm * WidgetType.CAPTION * scale else 0f,
    )

    fun mark(row: DayRow) = ImageProvider(MarkPainter.paint(row.result, plan.mark, density, palette))

    fun open(row: DayRow): GlanceModifier =
        WidgetIntents.today(context, row.kind)?.let { GlanceModifier.clickable(actionStartActivity(it)) }
            ?: GlanceModifier
}

/**
 * Two rows high and up: the eyebrow and the date; a row a game, its name over its level, its mark and
 * its standing; the streaks' line at the foot. Five children at most in a column (Glance drops the
 * eleventh child of a container silently).
 */
@Composable
private fun TallContent(parts: CardParts) {
    val plan = parts.plan
    val palette = parts.palette
    val texts = parts.texts
    Column(modifier = GlanceModifier.fillMaxSize()) {
        if (plan.eyebrow != Eyebrow.NONE) {
            Text(
                text = if (plan.eyebrow == Eyebrow.WHOLE) texts.eyebrow else texts.eyebrowShort,
                style = TextStyle(
                    color = palette.secondaryInk,
                    fontSize = WidgetType.CAPTION.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                modifier = GlanceModifier.semantics { contentDescription = texts.eyebrowWords },
            )
        }
        if (plan.date) {
            Text(
                text = texts.date,
                style = TextStyle(
                    color = palette.primaryInk,
                    fontSize = WidgetType.BODY.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
        Column(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight().padding(top = CardFit.SECTION_GAP.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            parts.today.rows.forEachIndexed { index, row ->
                Row(
                    modifier = parts.open(row)
                        .fillMaxWidth()
                        .padding(top = if (index == 0) 0.dp else plan.rowGap.dp)
                        .semantics { contentDescription = texts.rowDescription(row) },
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.width((parts.labelWidth + CardFit.COLUMN_GAP).dp)) {
                        Text(
                            text = parts.label(row),
                            style = TextStyle(
                                color = palette.primaryInk,
                                fontSize = plan.labelSp.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                        if (plan.level) {
                            Text(
                                text = texts.level(row),
                                style = TextStyle(color = palette.secondaryInk, fontSize = WidgetType.CAPTION.sp),
                                maxLines = 1,
                                modifier = GlanceModifier.padding(top = CardFit.STACK_GAP.dp),
                            )
                        }
                    }
                    Image(
                        provider = parts.mark(row),
                        contentDescription = null,
                        modifier = GlanceModifier.size(plan.mark.dp),
                    )
                    if (plan.standing) {
                        Text(
                            text = texts.standing(row),
                            style = TextStyle(
                                color = palette.secondaryInk,
                                fontSize = WidgetType.LABEL.sp,
                                textAlign = TextAlign.End,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight().padding(start = CardFit.COLUMN_GAP.dp),
                        )
                    }
                }
            }
        }
        if (plan.streak) {
            Text(
                text = if (plan.streakShort) texts.streakShort else texts.streakLong,
                style = TextStyle(color = palette.primaryInk, fontSize = WidgetType.LABEL.sp),
                maxLines = 1,
                modifier = GlanceModifier
                    .padding(top = CardFit.SECTION_GAP.dp)
                    .semantics { contentDescription = texts.streakLong },
            )
        }
    }
}

/** One row high: a column a game, its label over its mark over its standing; the streaks' own column. */
@Composable
private fun RowContent(parts: CardParts) {
    val plan = parts.plan
    val palette = parts.palette
    val texts = parts.texts
    val size = LocalSize.current
    val columns = parts.today.rows.size + if (plan.streak) 1 else 0
    val inner = size.width.value - CardFit.CARD_PADDING * 2
    val column = (inner - (columns - 1) * CardFit.COLUMN_GAP) / columns
    Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) {
        parts.today.rows.forEachIndexed { index, row ->
            Column(
                modifier = parts.open(row)
                    .width(column.dp + if (index == 0) 0.dp else CardFit.COLUMN_GAP.dp)
                    .padding(start = if (index == 0) 0.dp else CardFit.COLUMN_GAP.dp)
                    .semantics { contentDescription = texts.rowDescription(row) },
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                if (plan.label != RowLabel.NONE) {
                    Text(
                        text = parts.label(row),
                        style = TextStyle(
                            color = palette.primaryInk,
                            fontSize = plan.labelSp.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
                Image(
                    provider = parts.mark(row),
                    contentDescription = null,
                    modifier = GlanceModifier
                        .padding(top = if (plan.label != RowLabel.NONE) CardFit.STACK_GAP.dp else 0.dp)
                        .size(
                            plan.mark.dp,
                            (plan.mark + if (plan.label != RowLabel.NONE) CardFit.STACK_GAP else 0f).dp,
                        ),
                )
                if (plan.standing) {
                    Text(
                        text = texts.standing(row),
                        style = TextStyle(
                            color = palette.secondaryInk,
                            fontSize = WidgetType.CAPTION.sp,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.padding(top = CardFit.STACK_GAP.dp),
                    )
                }
            }
        }
        if (plan.streak) {
            Column(
                modifier = GlanceModifier
                    .width((column + CardFit.COLUMN_GAP).dp)
                    .padding(start = CardFit.COLUMN_GAP.dp)
                    .semantics { contentDescription = texts.streakLong },
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                Text(
                    text = texts.streakFigure,
                    style = TextStyle(
                        color = palette.primaryInk,
                        fontSize = WidgetType.TITLE.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = texts.streakWord,
                    style = TextStyle(
                        color = palette.secondaryInk,
                        fontSize = WidgetType.CAPTION.sp,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/** One cell: the day's number over each game's initial and mark, side by side, Target first. */
@Composable
private fun CellContent(parts: CardParts) {
    val plan = parts.plan
    val palette = parts.palette
    val texts = parts.texts
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        if (plan.eyebrow != Eyebrow.NONE) {
            Text(
                text = texts.eyebrowShort,
                style = TextStyle(
                    color = palette.secondaryInk,
                    fontSize = WidgetType.CAPTION.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = GlanceModifier
                    .padding(bottom = CardFit.STACK_GAP.dp)
                    .semantics { contentDescription = texts.eyebrowWords },
            )
        }
        Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
            parts.today.rows.forEachIndexed { index, row ->
                Column(
                    modifier = parts.open(row)
                        .padding(start = if (index == 0) 0.dp else CardFit.COLUMN_GAP.dp)
                        .semantics { contentDescription = texts.rowDescription(row) },
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                ) {
                    if (plan.label != RowLabel.NONE) {
                        Text(
                            text = texts.initial(row.kind),
                            style = TextStyle(
                                color = palette.primaryInk,
                                fontSize = plan.labelSp.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.padding(bottom = CardFit.STACK_GAP.dp),
                        )
                    }
                    Image(
                        provider = parts.mark(row),
                        contentDescription = null,
                        modifier = GlanceModifier.size(plan.mark.dp),
                    )
                }
            }
        }
    }
}
