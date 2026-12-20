package com.callbackdev.thatsthenumber.feature.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import kotlinx.coroutines.delay

/*
 * The settings' rows, in the family's shape (PLANNING.md §7.22, the twin's parts): a section's short
 * name in capitals above its group, the group on the family's ground, each row a title and the line
 * that says what it does, the control at the row's end. A whole row is the touch target, so a
 * finger never has to find the switch itself, and TalkBack reads it as one control with its state.
 */

/** The page's top: back, and the title, the page's heading. */
@Composable
internal fun SettingsTopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(SettingsTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.settings_back))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
    }
}

/** A section: its name in capitals above its group of rows, the name read as written. */
@Composable
internal fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Column(modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
                .clearAndSetSemantics {
                    contentDescription = title
                    heading()
                },
        )
        Column(
            Modifier
                .fillMaxWidth()
                .clip(GroupShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
            content = content,
        )
    }
}

/** The hairline between two rows of a group, inset to the rows' words. */
@Composable
internal fun RowDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** A row's words: its title, and the line under it when there is one. */
@Composable
internal fun RowWords(title: String, line: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        if (line != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A choice that is on or off: the whole row toggles it. */
@Composable
internal fun SwitchRow(title: String, line: String?, checked: Boolean, onChange: (Boolean) -> Unit, tag: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(value = checked, onValueChange = onChange, role = Role.Switch)
            .testTag(tag)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowWords(title, line, Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/**
 * A row that opens something: a page of the app (a chevron) or one outside it, the system's or the
 * browser's (an arrow leaving its box, [external]). Its [line] says what is there.
 */
@Composable
internal fun LinkRow(title: String, line: String?, onClick: () -> Unit, tag: String, external: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowWords(title, line, Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))
        Icon(
            imageVector = if (external) GameIcons.External else GameIcons.Open,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** A row that only says something: its words, no control. TalkBack reads the two as one line. */
@Composable
internal fun TextRow(title: String, line: String?, tag: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .semantics(mergeDescendants = true) {}
            .testTag(tag)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowWords(title, line, Modifier.weight(1f))
    }
}

/** A choice's name above its segments or its rows, inside a group. */
@Composable
internal fun ChoiceBlock(title: String, line: String?, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RowWords(title, line)
        content()
    }
}

/**
 * A section arriving (the twin's): it rises a little and appears, [index] steps after the first,
 * the first time the page is drawn; at rest at once under reduced motion, and when it already
 * arrived once. [arrived] is the page's, saved, so the sections arrive once in its life, not at
 * every return to it. Nothing waits for it: the section is there, and touchable, from the start.
 */
@Composable
internal fun Modifier.arrive(index: Int, arrived: MutableState<Boolean>): Modifier {
    val reduced = reducedMotion()
    val progress = remember { Animatable(if (arrived.value || reduced) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * SECTION_STAGGER_MILLIS)
            progress.animateTo(1f, ThatsTheNumberMotion.spatial())
        }
        arrived.value = true
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * ARRIVAL_RISE.toPx()
    }
}

private val ARRIVAL_RISE = 16.dp
private const val SECTION_STAGGER_MILLIS = 60L
