package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceRow
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.components.GameTile
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accentButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.scriptName
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate
import java.time.YearMonth

/**
 * The start page (PLANNING.md §7.12), drawn from [state]: the name, today's card with its streaks,
 * the calendar (§7.13), free play and Hard, one column in a scrolling page, centred on an open
 * foldable. Nothing on it moves when it is drawn: a number found in the game is found here at
 * rest; what moves is what is touched.
 *
 * @param onDaily a script's counted game of a date: today's from its row or the card's button, a
 *   day's from the calendar.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onDaily: (Script, LocalDate) -> Unit,
    onMonth: (YearMonth) -> Unit,
    onDay: (LocalDate) -> Unit,
    onLevel: (Script, Level) -> Unit,
    onTakeUpFree: (Script) -> Unit,
    onNewFree: (Script) -> Unit,
    onHard: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .testTag(HomeTags.PAGE)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(pageGutter())
                .padding(horizontal = ScreenMargin)
                .padding(top = 28.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(SECTION_GAP),
        ) {
            Header(state.date)
            state.today?.let { TodayCard(it, state, onDaily) }
            Calendar(state, onMonth, onDay, onDaily)
            FreeCard(state.free, onLevel, onTakeUpFree, onNewFree)
            HardRow(state.hard, onHard)
        }
    }
}

@Composable
private fun Header(date: LocalDate) {
    val locale = locale()
    val name = stringResource(R.string.home_name)
    val subtitle = stringResource(R.string.home_subtitle)
    val today = fullDate(date)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name.uppercase(locale),
            style = ThatsTheNumberTheme.type.wordmark,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = name
                heading()
            },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = today.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics { contentDescription = today },
        )
    }
}

/** A section of the page on the family's group ground, its content centred. */
@Composable
internal fun Group(
    modifier: Modifier = Modifier,
    horizontal: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
            .padding(horizontal = horizontal, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/** A short line in capitals above a section: drawn so, read as words. */
@Composable
internal fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(locale()),
        style = ThatsTheNumberTheme.type.eyebrow,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.clearAndSetSemantics { contentDescription = text },
    )
}

@Composable
private fun TodayCard(today: TodayUi, state: HomeUiState, onDaily: (Script, LocalDate) -> Unit) {
    Group(Modifier.testTag(HomeTags.TODAY), horizontal = 12.dp) {
        Eyebrow(withHard(stringResource(R.string.home_today, today.number), today.hard))
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            today.rows.forEach { row ->
                DayRow(
                    row = row,
                    withAction = false,
                    onClick = { onDaily(row.script, today.date) },
                    modifier = Modifier.testTag(HomeTags.today(row.script)),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        val next = today.next
        if (next != null) {
            val name = stringResource(scriptName(next.script))
            Button(
                onClick = { onDaily(next.script, today.date) },
                colors = accentButtonColors(),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .testTag(HomeTags.TODAY_BUTTON),
            ) {
                Text(
                    text = stringResource(
                        if (next.result ==
                            DayResult.UNDER_WAY
                        ) {
                            R.string.home_take_up_script
                        } else {
                            R.string.home_play_script
                        },
                        name,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Text(
                text = stringResource(R.string.home_day_over),
                style = MaterialTheme.typography.bodyLarge.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(16.dp))
        Streaks(state)
    }
}

/**
 * A script's game of a day (PLANNING.md §7.12): its name, what is hidden in short, the number's
 * tiles in small, and how it stands, with what a touch does on a day opened ([withAction]). The
 * whole row is the button, heard as one sentence.
 */
@Composable
internal fun DayRow(row: DayRowUi, withAction: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val said = rowSaid(row, withAction)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics { contentDescription = said }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .clearAndSetSemantics {},
        ) {
            Text(stringResource(scriptName(row.script)), style = MaterialTheme.typography.titleMedium)
            Text(
                text = hiddenShort(row),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            SmallTiles(row)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.clearAndSetSemantics {}) {
            Text(
                text = standing(row),
                style = MaterialTheme.typography.labelLarge,
                color = if (row.result == DayResult.FOUND || row.result == DayResult.UNDER_WAY) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.End,
            )
            if (withAction) {
                Text(
                    text = stringResource(actionText(row.action)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                )
            }
        }
        Icon(
            GameIcons.Open,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * A day's number in small: as many tiles as it has, without symbols; each the right place's for one
 * found, sunk for one missed, empty otherwise. Its shape is seen, nothing of it is told. The tiles
 * keep their size whatever the text size.
 */
@Composable
private fun SmallTiles(row: DayRowUi) {
    val mark = when (row.result) {
        DayResult.FOUND -> Mark.RIGHT
        DayResult.MISSED -> Mark.ABSENT
        DayResult.UNDER_WAY, DayResult.NOT_PLAYED -> null
    }
    Row(horizontalArrangement = Arrangement.spacedBy(SMALL_TILE_GAP)) {
        repeat(row.setup.tiles) { GameTile(symbol = null, mark = mark, size = SMALL_TILE) }
    }
}

/** The streaks, at today's card's foot (PLANNING.md §4.8, §7.12): not a button, as nothing is behind it yet. */
@Composable
private fun Streaks(state: HomeUiState) {
    if (!state.streakRunning) {
        Text(
            text = stringResource(R.string.home_streaks_none),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .testTag(HomeTags.STREAKS),
        )
        return
    }
    Column(Modifier.testTag(HomeTags.STREAKS), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.home_streaks),
            style = MaterialTheme.typography.titleSmall.balanced(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            Script.entries.forEachIndexed { i, script ->
                val n = state.streaks[i]
                val name = stringResource(scriptName(script))
                val said = pluralStringResource(R.plurals.home_streak_said, n, name, n)
                Column(
                    Modifier
                        .weight(1f)
                        .clearAndSetSemantics { contentDescription = said },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = n.toString(),
                        style = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = 36.sp, lineHeight = 40.sp),
                        color = if (n == 0) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (state.keepGoing) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.home_streaks_keep),
                style = MaterialTheme.typography.bodySmall.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Free play (PLANNING.md §7.12, §4.14): the scripts as segments, the chosen one's levels as choice
 * rows, the level kept at a touch, and the buttons. The script shown first is the free play's own
 * ([FreeUi.first]); the one chosen is kept across a game.
 */
@Composable
private fun FreeCard(
    free: FreeUi,
    onLevel: (Script, Level) -> Unit,
    onTakeUpFree: (Script) -> Unit,
    onNewFree: (Script) -> Unit,
) {
    var script by rememberSaveable { mutableStateOf(free.first) }
    val level = free.level(script)
    Group(Modifier.testTag(HomeTags.FREE)) {
        Eyebrow(withHard(stringResource(R.string.home_free), free.hard))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_free_line),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        ChoiceSegments(
            options = Script.entries,
            selected = script,
            label = { stringResource(scriptName(it)) },
            onSelect = { script = it },
            tag = HomeTags::freeScript,
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.selectableGroup()) {
            Level.entries.forEach { option ->
                ChoiceRow(
                    title = stringResource(levelName(option)),
                    line = stringResource(levelLine(script, option)),
                    selected = option == level,
                    onClick = { onLevel(script, option) },
                    modifier = Modifier.testTag(HomeTags.level(option)),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val underWay = free.underWay[script]
        if (underWay != null) {
            Text(
                text = pluralStringResource(
                    R.plurals.home_free_under_way,
                    underWay.used,
                    stringResource(levelName(underWay.level)),
                    underWay.used,
                    underWay.attempts,
                ),
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onTakeUpFree(script) },
                colors = inkButtonColors(),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .testTag(HomeTags.FREE_TAKE_UP),
            ) {
                Text(
                    stringResource(R.string.home_free_take_up),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onNewFree(script) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(HomeTags.FREE_NEW),
            ) {
                Text(
                    stringResource(R.string.home_free_new, stringResource(levelName(level))),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Button(
                onClick = { onNewFree(script) },
                colors = inkButtonColors(),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .testTag(HomeTags.FREE_PLAY),
            ) {
                Text(
                    stringResource(R.string.home_free_play),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Hard, the page's last row (PLANNING.md §7.12, Open 21): the whole row is the switch's target. */
@Composable
private fun HardRow(hard: Boolean, onHard: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(GroupShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .toggleable(value = hard, role = Role.Switch, onValueChange = onHard)
            .testTag(HomeTags.HARD)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.home_hard), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.home_hard_line),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(16.dp))
        Switch(
            checked = hard,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.inverseSurface,
                checkedThumbColor = MaterialTheme.colorScheme.inverseOnSurface,
                checkedBorderColor = MaterialTheme.colorScheme.inverseSurface,
            ),
        )
    }
}

/** What the tests find the page's parts by. */
object HomeTags {
    const val PAGE = "home_page"
    const val TODAY = "home_today"
    const val TODAY_BUTTON = "home_today_button"
    const val STREAKS = "home_streaks"
    const val CALENDAR = "home_calendar"
    const val MONTH_PREVIOUS = "home_month_previous"
    const val MONTH_NEXT = "home_month_next"
    const val OPENED = "home_opened"
    const val FREE = "home_free"
    const val FREE_PLAY = "home_free_play"
    const val FREE_TAKE_UP = "home_free_take_up"
    const val FREE_NEW = "home_free_new"
    const val HARD = "home_hard"

    fun today(script: Script) = "home_today_${script.name.lowercase()}"

    fun opened(script: Script) = "home_opened_${script.name.lowercase()}"

    fun day(date: LocalDate) = "home_day_$date"

    fun freeScript(script: Script) = "home_free_${script.name.lowercase()}"

    fun level(level: Level) = "home_level_${level.name.lowercase()}"
}

private val SECTION_GAP = 16.dp

/** The tiles of a day's number in small (PLANNING.md §7.12, the twin's start card's). */
private val SMALL_TILE = 18.dp
private val SMALL_TILE_GAP = 3.dp
