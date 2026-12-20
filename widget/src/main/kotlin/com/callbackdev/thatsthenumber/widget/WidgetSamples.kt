package com.callbackdev.thatsthenumber.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import java.time.LocalDate

/**
 * The picker's sample day (Android 15+, `providePreview`, PLANNING.md §8) and the settings page's
 * when the games cannot be read: the 13th daily, Target found with help, the Riddle under way with
 * two attempts used, streaks of 6 and 2, both at the intermediate level. The words are the player's
 * language's, as the picker draws them.
 */
object WidgetSamples {
    val FourByTwo = DpSize(340.dp, 189.dp)
    val TwoByTwo = DpSize(159.dp, 189.dp)

    /** The 13th daily: the first daily and twelve days. */
    private val Day: LocalDate = Dailies.FIRST.plusDays(12)

    val today = TodayCard(
        date = Day,
        number = Dailies.number(Day),
        rows = listOf(
            DayRow(GameKind.TARGET, Level.INTERMEDIATE, DayResult.WON, moves = 3, helped = true, today = true),
            DayRow(
                GameKind.RIDDLE,
                Level.INTERMEDIATE,
                DayResult.UNDER_WAY,
                moves = 2,
                attempts = RiddleLevel.of(Level.INTERMEDIATE).attempts,
                today = true,
            ),
        ),
        streaks = mapOf(GameKind.TARGET to 6, GameKind.RIDDLE to 2),
    )

    fun model(
        look: WidgetLook = WidgetLook(),
        palette: AppPalette = UserSettings().palette,
        today: TodayCard = this.today,
    ): WidgetModel = WidgetModel(look = look, palette = palette, today = today)
}
