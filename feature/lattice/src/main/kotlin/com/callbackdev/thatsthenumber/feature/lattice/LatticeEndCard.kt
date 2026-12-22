package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.DivisorFigure
import com.callbackdev.thatsthenumber.core.designsystem.page.EndCard
import com.callbackdev.thatsthenumber.core.designsystem.page.EndHow
import com.callbackdev.thatsthenumber.core.designsystem.page.NextWords
import com.callbackdev.thatsthenumber.core.designsystem.page.Onward
import com.callbackdev.thatsthenumber.core.designsystem.page.RisingEnd
import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.designsystem.share.ShareSheet
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.lattice.DivisorNet
import com.callbackdev.thatsthenumber.core.model.NumberCard

/**
 * The end of a grid under its board (PLANNING.md §7.29): its line, the grid's number with its factors,
 * how it went, the figure of its divisors, what comes next, the number's card. When it was solved on
 * this page ([endedHere]) it rises from near, and only its head is brought into sight: the lattice
 * whole stays there to be looked at.
 */
@Composable
internal fun End(state: LatticeUiState, endedHere: Boolean, reduced: Boolean, actions: LatticeActions) {
    val resources = LocalResources.current
    var sharing by rememberSaveable { mutableStateOf(false) }
    RisingEnd(endedHere, reduced, head = END_HEAD) { modifier ->
        EndCard(
            line = stringResource(R.string.lattice_solved),
            won = true,
            number = state.number.toString(),
            factors = remember(state.number) { primeFactors(state.number.toLong()) },
            card = remember(state.number) { NumberCard.of(state.number) },
            practice = state.practice,
            next = WhatNext(practice = true, level = null, another = false),
            words = NextWords(practice = R.string.lattice_next_practice, kept = R.string.lattice_end_practice),
            onward = state.next?.let { Onward(nextText(resources, state, it), actions.onNext) },
            onLevel = {},
            onPractice = actions.onPractice,
            onAnother = {},
            modifier = modifier,
            milestones = state.milestones,
            arriving = endedHere,
            onShare = { sharing = true }.takeIf { state.shareable },
        ) {
            EndHow("${howText(resources, state.game.helps)}.")
            Figure(state.number)
        }
    }
    if (sharing && state.shareable) {
        ShareSheet(
            spec = pictureSpec(state.game),
            text = shareText(state.game),
            onDismiss = { sharing = false },
            line = stringResource(R.string.lattice_share_line),
            description = stringResource(R.string.lattice_share_picture_description),
        )
    }
}

/** The number's divisors, each joined to its next multiples, and what the lines say (PLANNING.md §7.29). */
@Composable
private fun Figure(number: Int) {
    val net = remember(number) { DivisorNet.of(number) }
    DivisorFigure(
        columns = net.columns,
        lines = net.lines,
        said = stringResource(R.string.lattice_figure_read, number),
        modifier = Modifier.padding(vertical = 6.dp).testTag(LatticeTags.FIGURE),
    )
    Text(
        text = figureText(LocalResources.current, net),
        style = MaterialTheme.typography.bodyMedium.balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** What is brought into sight as the end comes: its line and its number, the board staying over them. */
private val END_HEAD = 200.dp
