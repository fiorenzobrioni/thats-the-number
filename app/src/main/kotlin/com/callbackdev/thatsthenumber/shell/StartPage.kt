package com.callbackdev.thatsthenumber.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.R
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The provisional start page (PLANNING.md §15, Open 41): the name, one line saying the new daily
 * is being built, and a provisional way into today's Target and Riddle at each level, while their pages are;
 * the start page of the two games takes its place with Phase 1's step 6. The capitals are drawn,
 * not written, so TalkBack reads the lines as words and the strings stay in sentence case for the
 * translators.
 */
@Composable
internal fun StartPage(onGame: (GameKind, Level) -> Unit, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val name = stringResource(R.string.app_name)
    val status = stringResource(R.string.start_status)
    Column(
        modifier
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
            text = status.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics { contentDescription = status },
        )
        for (kind in GameKind.entries) {
            Spacer(Modifier.height(40.dp))
            Today(kind, onGame)
        }
    }
}

/** Today's game of [kind]: its heading, and a button a level. */
@Composable
private fun Today(kind: GameKind, onGame: (GameKind, Level) -> Unit) {
    Text(
        text = stringResource(R.string.start_today, stringResource(gameName(kind))),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
    Spacer(Modifier.height(16.dp))
    Column(
        Modifier.widthIn(max = BUTTONS_WIDTH),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Level.entries.forEach { level ->
            Button(
                onClick = { onGame(kind, level) },
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(ShellTags.game(kind, level)),
            ) {
                Text(stringResource(levelName(level)), textAlign = TextAlign.Center)
            }
        }
    }
}

/** The way in's buttons stand no wider than this, so an open foldable does not stretch them. */
private val BUTTONS_WIDTH = 320.dp

/** What the shell's tests find the page by. */
internal object ShellTags {
    const val PAGE = "start_page"

    fun game(kind: GameKind, level: Level) = "start_${kind.name.lowercase()}_${level.name.lowercase()}"
}
