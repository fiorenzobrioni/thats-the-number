package com.callbackdev.thatsthenumber.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.R
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.scriptName
import com.callbackdev.thatsthenumber.core.model.Script
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The provisional start page (PLANNING.md §7.9), until the start page proper takes its place: the
 * name, today's date, and one row a script with its name, the daily's number and how it stands. A
 * touch opens the script's game of today. A page to reach the game from, and nothing more.
 *
 * The capitals are drawn, not written, so TalkBack reads the lines as words and the strings stay in
 * sentence case for the translators.
 */
@Composable
internal fun StartPage(state: StartUiState, onOpen: (Script) -> Unit, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val name = stringResource(R.string.app_name)
    // The date in full, as the language writes it: "Friday 18 December 2026", "venerdì 18 dicembre 2026".
    val date = remember(state.date, locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(state.date)
    }
    // The page is its own ground, as the game page is: drawn alone, it is still in its dress.
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .testTag(ShellTags.PAGE)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(pageGutter())
                .padding(horizontal = ScreenMargin, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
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
            Spacer(Modifier.height(12.dp))
            Text(
                text = date.uppercase(locale),
                style = ThatsTheNumberTheme.type.eyebrow,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics { contentDescription = date },
            )
            Spacer(Modifier.height(40.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (daily in state.dailies) {
                    DailyRow(daily, onClick = { onOpen(daily.script) })
                }
            }
        }
    }
}

/**
 * A script's daily: its name, and under it its number and how it stands. The whole row is the
 * button, read as one: "Factors, #1 · To play".
 */
@Composable
private fun DailyRow(daily: DailyUi, onClick: () -> Unit) {
    val standing = when (val state = daily.state) {
        DailyState.ToPlay -> stringResource(R.string.daily_to_play)
        DailyState.UnderWay -> stringResource(R.string.daily_under_way)
        is DailyState.Found -> pluralStringResource(R.plurals.daily_found_in, state.attempts, state.attempts)
        DailyState.Missed -> stringResource(R.string.daily_missed)
    }
    val shape = MaterialTheme.shapes.large
    Row(
        Modifier
            .fillMaxWidth()
            .testTag(ShellTags.daily(daily.script))
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = stringResource(scriptName(daily.script)), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.daily_line, daily.number, standing),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            GameIcons.Open,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** What the shell's tests find the page and its rows by. */
internal object ShellTags {
    const val PAGE = "start_page"

    fun daily(script: Script) = "start_daily_${script.name.lowercase()}"
}
