package com.callbackdev.thatsthenumber.feature.settings.data

import android.icu.text.ListFormatter
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.data.DataContents
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.Announcer
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.page.rememberVoice
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.onDate
import com.callbackdev.thatsthenumber.feature.settings.R

/** What the page's buttons ask for: the file pickers are the page's, their answers the view model's. */
@Immutable
class DataActions(
    val save: (Uri) -> Unit = {},
    val read: (Uri) -> Unit = {},
    val confirmRestore: () -> Unit = {},
    val cancelRestore: () -> Unit = {},
    val dismissOutcome: () -> Unit = {},
    val fileName: () -> String = { "thatsthenumber-backup.json" },
)

/**
 * Your data (PLANNING.md §7.18), drawn from its state alone: why nothing leaves unless the player
 * moves it; what this phone holds; a copy to keep; a copy to bring back. The system's file picker
 * chooses where a copy goes and which is opened, so no permission is asked. While a copy is being
 * saved or read its button says so; what it came to is said under its card, a refusal in the
 * dress's error ink. A copy read and checked is asked about before anything is written.
 */
@Composable
fun DataScreen(state: DataUiState, onBack: () -> Unit, actions: DataActions, modifier: Modifier = Modifier) {
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JSON)) { uri ->
        if (uri != null) actions.save(uri)
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) actions.read(uri)
    }
    val idle = state.task == null
    val voice = rememberVoice()
    TellOutcome(voice, state.outcome)
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        ) {
            TopBar(onBack)
            Box(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .testTag(DataTags.PAGE)
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(pageGutter())
                        .padding(horizontal = ScreenMargin)
                        .padding(top = 4.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.data_intro),
                        style = MaterialTheme.typography.bodyLarge.balanced(),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    PhoneCard(state.contents)
                    ActionCard(
                        title = stringResource(R.string.data_keep),
                        line = stringResource(R.string.data_keep_line),
                        button = stringResource(R.string.data_keep_button),
                        busy = if (state.task == DataTask.SAVING) stringResource(R.string.data_saving) else null,
                        enabled = idle,
                        filled = true,
                        // No file app to take the request is no crash: the button does nothing.
                        onClick = { runCatching { create.launch(actions.fileName()) } },
                        outcome = state.outcome?.takeIf { it.saving },
                        onDismiss = actions.dismissOutcome,
                        tag = DataTags.KEEP,
                    )
                    ActionCard(
                        title = stringResource(R.string.data_bring),
                        line = stringResource(R.string.data_bring_line),
                        button = stringResource(R.string.data_bring_button),
                        busy = when (state.task) {
                            DataTask.READING -> stringResource(R.string.data_reading)
                            DataTask.RESTORING -> stringResource(R.string.data_restoring)
                            else -> null
                        },
                        enabled = idle,
                        filled = false,
                        // Some file apps call a .json file text, or nothing at all: all three are offered.
                        onClick = {
                            runCatching { open.launch(arrayOf(JSON, "text/plain", "application/octet-stream")) }
                        },
                        outcome = state.outcome?.takeUnless { it.saving },
                        onDismiss = actions.dismissOutcome,
                        tag = DataTags.BRING,
                    )
                }
                Announcer(voice)
            }
        }
    }
    state.preview?.let { preview ->
        RestoreDialog(
            preview,
            here = state.contents,
            onRestore = actions.confirmRestore,
            onDismiss = actions.cancelRestore,
        )
    }
}

/**
 * What a copy came to, told as it comes (PLANNING.md §7.8, §7.18): its line appears with its words, which
 * the phone does not speak. One there when the page is drawn is read with the page.
 */
@Composable
private fun TellOutcome(voice: Voice, outcome: DataOutcome?) {
    val words = outcome?.let { outcomeText(it) }
    val drawn = remember { booleanArrayOf(false) }
    LaunchedEffect(outcome) {
        if (drawn[0]) voice.tell(words)
        drawn[0] = true
    }
}

/** The page's top: back, and the title, the page's heading. */
@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(DataTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.data_back))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.data_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
    }
}

/** A section of the page on the family's group ground, its words from the start. */
@Composable
private fun Group(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
            .padding(20.dp),
        content = content,
    )
}

/** What this phone holds, as one list: "31 games played, 24 numbers in the notebook, 2 milestones". */
@Composable
private fun PhoneCard(contents: DataContents) {
    val eyebrow = stringResource(R.string.data_phone)
    val locale = LocalConfiguration.current.locales[0]
    Group(Modifier.testTag(DataTags.PHONE)) {
        Text(
            text = eyebrow.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = eyebrow
                heading()
            },
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (contents.nothingToLose) stringResource(R.string.data_phone_nothing) else contentsWords(contents),
            style = MaterialTheme.typography.bodyLarge.balanced(),
        )
    }
}

/**
 * A thing to do with a copy: what it is, what it carries, and its button, which says what it is
 * doing while it does it and holds until it is done; under it, what the last one came to.
 */
@Composable
private fun ActionCard(
    title: String,
    line: String,
    button: String,
    busy: String?,
    enabled: Boolean,
    filled: Boolean,
    onClick: () -> Unit,
    outcome: DataOutcome?,
    onDismiss: () -> Unit,
    tag: String,
) {
    Group(Modifier.testTag(tag)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        Text(
            text = line,
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        val content: @Composable () -> Unit = {
            if (busy != null) {
                CircularProgressIndicator(
                    Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(busy ?: button, style = MaterialTheme.typography.titleMedium)
        }
        val buttonModifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics { if (busy != null) liveRegion = LiveRegionMode.Polite }
            .testTag(DataTags.button(tag))
        if (filled) {
            Button(onClick = onClick, enabled = enabled, colors = inkButtonColors(), modifier = buttonModifier) {
                content()
            }
        } else {
            OutlinedButton(onClick = onClick, enabled = enabled, modifier = buttonModifier) { content() }
        }
        if (outcome != null) {
            Spacer(Modifier.height(12.dp))
            Outcome(outcome, onDismiss)
        }
    }
}

/**
 * What a copy came to, or why not: a refusal in the dress's error ink, a copy done in the page's.
 * "Close" puts it away.
 */
@Composable
private fun Outcome(outcome: DataOutcome, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = outcomeText(outcome),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = if (outcome is DataOutcome.Failed) colors.error else colors.onSurface,
            modifier = Modifier
                .weight(1f)
                .testTag(DataTags.OUTCOME),
        )
        TextButton(
            onClick = onDismiss,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface),
            modifier = Modifier.testTag(DataTags.CLOSE),
        ) {
            Text(stringResource(R.string.data_close))
        }
    }
}

@Composable
private fun outcomeText(outcome: DataOutcome): String = when (outcome) {
    is DataOutcome.Saved -> outcome.file?.let { stringResource(R.string.data_saved_as, it) }
        ?: stringResource(R.string.data_saved)

    is DataOutcome.Restored -> if (outcome.contents.nothingToLose) {
        stringResource(R.string.data_restored_choices)
    } else {
        stringResource(R.string.data_restored, contentsWords(outcome.contents))
    }

    is DataOutcome.Failed -> stringResource(
        when (outcome.reason) {
            DataFailure.WRITE -> R.string.data_failed_write
            DataFailure.READ -> R.string.data_failed_read
            DataFailure.NOT_A_BACKUP -> R.string.data_failed_not_a_backup
            DataFailure.TOO_NEW -> R.string.data_failed_too_new
            DataFailure.DAMAGED -> R.string.data_failed_damaged
            DataFailure.RESTORE -> R.string.data_failed_restore
        },
    )
}

/**
 * The question before a copy takes the phone's place (PLANNING.md §4.15, §7.18): when it was saved
 * and what it holds, and what it takes the place of here. Nothing is written before the yes.
 */
@Composable
private fun RestoreDialog(preview: RestorePreview, here: DataContents, onRestore: () -> Unit, onDismiss: () -> Unit) {
    val saved = onDate(preview.savedOn, withYear = true)
    val holds = if (preview.contents.nothingToLose) {
        stringResource(R.string.data_question_holds_choices, saved)
    } else {
        stringResource(R.string.data_question_holds, saved, contentsWords(preview.contents))
    }
    // Nothing is lost only on a phone with no game at all; with no game over, the ones under way are
    // said too, a classic's hundreds of pushes among them (Open 77).
    val replaces = when {
        here.nothingToLose -> stringResource(R.string.data_question_nothing_lost)
        here.empty -> pluralStringResource(R.plurals.data_question_under_way, here.underWay, here.underWay)
        else -> stringResource(R.string.data_question_replaces, contentsWords(here))
    }
    val ink = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.data_question_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(holds, style = MaterialTheme.typography.bodyMedium)
                Text(replaces, style = MaterialTheme.typography.bodyMedium)
            }
        },
        // In the dress's ink, as the app's buttons: its primary would stand beside the pieces' colours.
        confirmButton = {
            TextButton(onClick = onRestore, colors = ink, modifier = Modifier.testTag(DataTags.CONFIRM)) {
                Text(stringResource(R.string.data_question_yes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = ink, modifier = Modifier.testTag(DataTags.CANCEL)) {
                Text(stringResource(R.string.data_question_no))
            }
        },
        modifier = Modifier.testTag(DataTags.QUESTION),
    )
}

/**
 * "31 games played, 24 numbers in the notebook, 2 milestones": the language's own list of
 * measures, a count of none left out. The games under way are said only while no game is over, so what
 * holds nothing else is not said to hold nothing (Open 84).
 */
@Composable
private fun contentsWords(contents: DataContents): String {
    val resources = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    val parts = buildList {
        if (contents.games > 0) {
            add(resources.getQuantityString(R.plurals.data_games, contents.games, contents.games))
        } else if (contents.underWay > 0) {
            add(resources.getQuantityString(R.plurals.data_under_way, contents.underWay, contents.underWay))
        }
        if (contents.numbers > 0) {
            add(resources.getQuantityString(R.plurals.data_numbers, contents.numbers, contents.numbers))
        }
        if (contents.milestones > 0) {
            add(resources.getQuantityString(R.plurals.data_milestones, contents.milestones, contents.milestones))
        }
    }
    return remember(parts, locale) {
        ListFormatter.getInstance(locale, ListFormatter.Type.UNITS, ListFormatter.Width.WIDE).format(parts)
    }
}

/** What the tests find the page's parts by. */
object DataTags {
    const val PAGE = "data_page"
    const val BACK = "data_back"
    const val PHONE = "data_phone"
    const val KEEP = "data_keep"
    const val BRING = "data_bring"
    const val OUTCOME = "data_outcome"
    const val CLOSE = "data_close"
    const val QUESTION = "data_question"
    const val CONFIRM = "data_confirm"
    const val CANCEL = "data_cancel"

    fun button(card: String) = "${card}_button"
}

private const val JSON = "application/json"
