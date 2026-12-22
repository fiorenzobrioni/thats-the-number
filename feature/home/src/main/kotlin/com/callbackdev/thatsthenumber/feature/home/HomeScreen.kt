package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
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
import com.callbackdev.thatsthenumber.core.designsystem.components.StandingCell
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accentButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelLine
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.standingName
import com.callbackdev.thatsthenumber.core.designsystem.words.standingSaid
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate
import java.time.YearMonth
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/**
 * The start page (PLANNING.md §7.11), drawn from [state]: the name, today's card with its streaks,
 * the calendar (§7.12), free play, the Notebook's card, Slide's and the Lattice's, one column in a
 * scrolling page, centred on an open foldable.
 * The streaks are the door to the progress page ([onProgress]).
 * Nothing on it moves when it is drawn: a number found in a game is found here at rest; what moves
 * is what is touched.
 *
 * @param onDaily a game's counted game of a date at a level: today's from its row or the card's
 *   button, a day's from the calendar, at the level the row showed.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onDaily: (GameKind, Level, LocalDate) -> Unit,
    onMonth: (YearMonth) -> Unit,
    onDay: (LocalDate) -> Unit,
    onLevel: (GameKind, Level) -> Unit,
    onTakeUpFree: (GameKind) -> Unit,
    onNewFree: (GameKind) -> Unit,
    onNotebook: () -> Unit,
    onProgress: () -> Unit,
    onSettings: () -> Unit,
    onSlide: () -> Unit,
    onLattice: () -> Unit,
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
                .padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(SECTION_GAP),
        ) {
            Header(state.date, onSettings)
            state.today?.let { TodayCard(it, state, onDaily, onProgress) }
            Calendar(state, onMonth, onDay, onDaily)
            FreeCard(state.free, onLevel, onTakeUpFree, onNewFree)
            state.notebook?.let { NotebookCard(it, onNotebook) }
            SlideCard(state.slide, onSlide)
            LatticeCard(state.lattice, onLattice)
        }
    }
}

/**
 * The name, the line under it and the day: capitals drawn, the words kept for TalkBack. Settings is
 * the quiet button in the page's upper corner, above the name, so the name keeps the page's middle
 * (PLANNING.md §7.22, as the twin's).
 */
@Composable
private fun Header(date: LocalDate, onSettings: () -> Unit) {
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
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            IconButton(onClick = onSettings, modifier = Modifier.testTag(HomeTags.SETTINGS)) {
                Icon(
                    GameIcons.Settings,
                    contentDescription = stringResource(R.string.home_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
private fun TodayCard(
    today: TodayUi,
    state: HomeUiState,
    onDaily: (GameKind, Level, LocalDate) -> Unit,
    onProgress: () -> Unit,
) {
    Group(Modifier.testTag(HomeTags.TODAY), horizontal = 12.dp) {
        Eyebrow(stringResource(R.string.home_today, today.number))
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            today.rows.forEach { row ->
                DayRow(
                    row = row,
                    withAction = false,
                    onClick = { onDaily(row.kind, row.level, today.date) },
                    modifier = Modifier.testTag(HomeTags.today(row.kind)),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        val next = today.next
        if (next != null) {
            val name = stringResource(gameName(next.kind))
            // The one button of the page that wears the pavone (PLANNING.md §7.13): there only while
            // a game of today is to play or to take up.
            Button(
                onClick = { onDaily(next.kind, next.level, today.date) },
                colors = accentButtonColors(),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .testTag(HomeTags.TODAY_BUTTON),
            ) {
                Text(
                    text = stringResource(
                        if (next.result == DayResult.UNDER_WAY) R.string.home_take_up_game else R.string.home_play_game,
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
        Spacer(Modifier.height(8.dp))
        Streaks(state, onProgress)
    }
}

/**
 * A game of a day at the player's level (PLANNING.md §7.11): its name, under it the level alone,
 * quiet, and at its end how it stands, with what a touch does on a day opened ([withAction]), and
 * a chevron. The whole row is the button, heard as one sentence.
 */
@OptIn(ExperimentalLayoutApi::class)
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
        // The name and the standing side by side while both fit; at a large text size the standing
        // goes under the name rather than breaking either inside a word.
        FlowRow(
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.padding(end = 8.dp)) {
                Text(stringResource(gameName(row.kind)), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(levelName(row.level)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = standing(row),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (row.result == DayResult.WON || row.result == DayResult.UNDER_WAY) {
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
 * The streaks, at today's card's foot (PLANNING.md §4.8, §7.11): one sentence, the two numbers over
 * their games' names, a 0 drawn quiet, and under them what keeps them going or how one begins. The
 * whole foot is the door to the progress page (Phase 2), a chevron at its end: TalkBack hears its
 * sentences as one, and "See your progress" as the action.
 */
@Composable
private fun Streaks(state: HomeUiState, onProgress: () -> Unit) {
    val heading = stringResource(R.string.home_streaks)
    val counts = GameKind.entries.mapIndexed { i, kind ->
        pluralStringResource(
            R.plurals.home_streak_said,
            state.streaks[i],
            stringResource(gameName(kind)),
            state.streaks[i],
        )
    }
    val line = when {
        state.keepGoing -> R.string.home_streaks_keep
        !state.streakRunning -> R.string.home_streaks_none
        else -> null
    }?.let { stringResource(it) }
    val said = listOfNotNull(heading, counts.joinToString(", "), line).joinToString(". ")
    val action = stringResource(R.string.home_progress_open)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .testTag(HomeTags.STREAKS)
            .semantics { contentDescription = said }
            .clickable(role = Role.Button, onClickLabel = action, onClick = onProgress)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The foot says its sentences as one: its figures are not read a second time.
        Column(
            Modifier
                .weight(1f)
                .clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall.balanced(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                GameKind.entries.forEachIndexed { i, kind ->
                    val n = state.streaks[i]
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = numberFormat().format(n),
                            style = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = 36.sp, lineHeight = 40.sp),
                            color = if (n == 0) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = stringResource(gameName(kind)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            if (line != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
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
 * Free play (PLANNING.md §7.11, §4.6): the two games as segments, the chosen one's levels as choice
 * rows, the level kept at a touch, and the buttons. The game shown first is free play's own
 * ([FreeUi.first]); the one chosen is kept across a game.
 */
@Composable
private fun FreeCard(
    free: FreeUi,
    onLevel: (GameKind, Level) -> Unit,
    onTakeUpFree: (GameKind) -> Unit,
    onNewFree: (GameKind) -> Unit,
) {
    var kind by rememberSaveable { mutableStateOf(free.first) }
    val level = free.level(kind)
    Group(Modifier.testTag(HomeTags.FREE)) {
        Eyebrow(stringResource(R.string.home_free))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_free_line),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        ChoiceSegments(
            options = GameKind.entries,
            selected = kind,
            label = { stringResource(gameName(it)) },
            onSelect = { kind = it },
            tag = HomeTags::freeGame,
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.selectableGroup()) {
            Level.entries.forEach { option ->
                ChoiceRow(
                    title = stringResource(levelName(option)),
                    line = stringResource(levelLine(kind, option)),
                    selected = option == level,
                    onClick = { onLevel(kind, option) },
                    modifier = Modifier.testTag(HomeTags.level(option)),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val underWay = free.underWay[kind]
        if (underWay != null) {
            val at = stringResource(levelName(underWay.level))
            Text(
                text = when (kind) {
                    GameKind.TARGET -> pluralStringResource(
                        R.plurals.home_free_under_way_target,
                        underWay.moves,
                        at,
                        underWay.moves,
                    )

                    GameKind.RIDDLE -> pluralStringResource(
                        R.plurals.home_free_under_way_riddle,
                        underWay.moves,
                        at,
                        underWay.moves,
                        underWay.attempts,
                    )
                },
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onTakeUpFree(kind) },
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
                onClick = { onNewFree(kind) },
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
                onClick = { onNewFree(kind) },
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

/**
 * The Notebook's card (PLANNING.md §7.11), drawn only once a number is in it: how many it holds,
 * the number met last as a cell in its standing, and the ink button that opens the notebook on it.
 */
@Composable
private fun NotebookCard(notebook: NotebookCardUi, onNotebook: () -> Unit) {
    val number = numberFormat().format(notebook.latest)
    val said = stringResource(standingSaid(notebook.standing), number)
    Group(Modifier.testTag(HomeTags.NOTEBOOK)) {
        Eyebrow(stringResource(R.string.home_notebook))
        Spacer(Modifier.height(8.dp))
        Text(
            text = pluralStringResource(R.plurals.home_notebook_line, notebook.size, notebook.size),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .testTag(HomeTags.NOTEBOOK_LATEST)
                .clearAndSetSemantics { contentDescription = said },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StandingCell(notebook.latest, notebook.standing, LATEST_CELL)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(standingName(notebook.standing)), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onNotebook,
            colors = inkButtonColors(),
            modifier = Modifier
                .heightIn(min = 56.dp)
                .testTag(HomeTags.NOTEBOOK_OPEN),
        ) {
            Text(
                stringResource(R.string.home_notebook_open),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Slide's card (PLANNING.md §7.11): its line, how its day stands, and its page's door. */
@Composable
private fun SlideCard(slide: SlideCardUi?, onSlide: () -> Unit) {
    val day = slide?.let {
        stringResource(R.string.home_slide_day, stringResource(slideStanding(it.make)), it.problems, it.quotients)
    }
    GameCard(
        name = stringResource(DSR.string.slide_name),
        line = stringResource(R.string.home_slide_line),
        standing = day,
        standingRead = day?.replace(" · ", ", ")?.plus("."),
        open = stringResource(R.string.home_slide_open),
        onOpen = onSlide,
        tag = HomeTags.SLIDE,
        standingTag = HomeTags.SLIDE_DAY,
        openTag = HomeTags.SLIDE_OPEN,
    )
}

/**
 * The Lattice's card (PLANNING.md §7.11), the last: its line, how many of its grids are solved, or the
 * one under way played last, and its page's door.
 */
@Composable
private fun LatticeCard(lattice: LatticeCardUi, onLattice: () -> Unit) {
    val standing = latticeStanding(lattice)
    GameCard(
        name = stringResource(DSR.string.lattice_name),
        line = stringResource(R.string.home_lattice_line),
        standing = standing,
        standingRead = "${standing.removeSuffix(".")}.",
        open = stringResource(R.string.home_lattice_open),
        onOpen = onLattice,
        tag = HomeTags.LATTICE,
        standingTag = HomeTags.LATTICE_STANDING,
        openTag = HomeTags.LATTICE_OPEN,
    )
}

/**
 * A game with a page of its own (PLANNING.md §7.11), after the daily, which is the first thing seen:
 * its [name], its [line], how it stands, and the ink button that opens its page. TalkBack hears the
 * line and the [standingRead] as one sentence.
 */
@Composable
private fun GameCard(
    name: String,
    line: String,
    standing: String?,
    standingRead: String?,
    open: String,
    onOpen: () -> Unit,
    tag: String,
    standingTag: String,
    openTag: String,
) {
    val said = listOfNotNull(line, standingRead).joinToString(" ")
    Group(Modifier.testTag(tag)) {
        Eyebrow(name)
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier
                .testTag(standingTag)
                .clearAndSetSemantics { contentDescription = said },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (standing != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    // Its parts hold together while they fit a line; written large they break where they must.
                    text = if (LocalDensity.current.fontScale <= HELD_UP_TO) standing.brokenAtDots() else standing,
                    style = MaterialTheme.typography.titleSmall.balanced(),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onOpen,
            colors = inkButtonColors(),
            modifier = Modifier
                .heightIn(min = 56.dp)
                .testTag(openTag),
        ) {
            Text(open, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
    }
}

/** What the tests find the page's parts by. */
object HomeTags {
    const val PAGE = "home_page"
    const val SETTINGS = "home_settings"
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
    const val NOTEBOOK = "home_notebook"
    const val NOTEBOOK_LATEST = "home_notebook_latest"
    const val NOTEBOOK_OPEN = "home_notebook_open"
    const val SLIDE = "home_slide"
    const val SLIDE_DAY = "home_slide_day"
    const val SLIDE_OPEN = "home_slide_open"
    const val LATTICE = "home_lattice"
    const val LATTICE_STANDING = "home_lattice_standing"
    const val LATTICE_OPEN = "home_lattice_open"

    fun today(kind: GameKind) = "home_today_${kind.name.lowercase()}"

    fun opened(kind: GameKind) = "home_opened_${kind.name.lowercase()}"

    fun day(date: LocalDate) = "home_day_$date"

    fun freeGame(kind: GameKind) = "home_free_${kind.name.lowercase()}"

    fun level(level: Level) = "home_level_${level.name.lowercase()}"
}

private val SECTION_GAP = 16.dp

/** The number met last, on the Notebook's card: a cell of the notebook, large enough to read at a glance. */
private val LATEST_CELL = 48.dp

/** Past this text size a card's standing no longer holds its parts together on a line. */
private const val HELD_UP_TO = 1.15f
