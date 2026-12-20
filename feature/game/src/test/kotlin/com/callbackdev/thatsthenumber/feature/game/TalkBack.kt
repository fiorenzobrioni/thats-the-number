package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot

/**
 * What TalkBack hears of a page as it is played (PLANNING.md §7.8), as the phone tells it: Compose
 * looks at the page's words every [TICK_MILLIS] and sends a change of a node's words as an event
 * from that node; TalkBack speaks an event whose node is a polite live region, with the node's
 * words as they are then. A node that appears tells its parent only that something below it
 * changed, which TalkBack does not speak: so what is said is said by a node that stays, and a
 * sentence written over by another before the next look is never heard.
 *
 * [listen] moves the page's clock a look at a time and writes down, in order, every sentence a
 * live region that was already there says; [appeared] keeps the live regions that came with words
 * already in them, which the phone would not speak.
 */
internal class TalkBack(private val compose: ComposeTestRule) {
    private var before: Map<Int, Voice> = voices()

    /** What every node on the page says now, and whether it is a live region. */
    private fun voices(): Map<Int, Voice> = compose
        .onAllNodes(SemanticsMatcher("anything") { true }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
        .associate { it.id to Voice(it.words(), it.config.contains(SemanticsProperties.LiveRegion)) }

    /** Every live region that appeared with words, since the page was drawn. */
    val appeared = mutableListOf<String>()

    /**
     * The page's clock moved by [millis], a look at a time: every sentence heard meanwhile, in
     * the order the looks found them. A node's words that changed are heard if it is a live region
     * as they change.
     */
    fun listen(millis: Long = LISTEN_MILLIS): List<String> {
        val heard = mutableListOf<String>()
        var left = millis
        while (left > 0) {
            compose.mainClock.advanceTimeBy(TICK_MILLIS)
            left -= TICK_MILLIS
            val now = voices()
            for ((id, voice) in now) {
                if (!voice.live || voice.words.isEmpty()) continue
                val was = before[id]
                when {
                    was == null -> appeared += voice.words
                    voice.words != was.words -> heard += voice.words
                }
            }
            before = now
        }
        return heard
    }

    private data class Voice(val words: String, val live: Boolean)

    /**
     * What TalkBack reads swiping through the part of the page tagged [tag], a stop at a time: each
     * node that speaks on its own (a node merged into another is read with it), its words.
     */
    fun read(tag: String): List<String> = compose.onNodeWithTag(tag).fetchSemanticsNode().stops()

    /** What TalkBack reads swiping through the whole page. */
    fun readPage(): List<String> = compose.onRoot().fetchSemanticsNode().stops()

    private companion object {
        /** How often Compose looks at the page's words for what changed. */
        const val TICK_MILLIS = 100L

        /** Long enough for a move's every moment: a number found lifts for 900 ms before its end. */
        const val LISTEN_MILLIS = 3_000L
    }
}

/** A node's words as TalkBack reads them: what describes it, else its text. */
internal fun SemanticsNode.words(): String {
    val description = config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
    if (description.isNotEmpty()) return description.joinToString(" ")
    return config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }
}

/** The stops of TalkBack's swipe under this node, in the page's order. */
private fun SemanticsNode.stops(): List<String> {
    val stops = mutableListOf<String>()
    fun walk(node: SemanticsNode) {
        if (node.config.contains(SemanticsProperties.HideFromAccessibility)) return
        val words = node.words()
        if (words.isNotEmpty()) stops += words
        node.children.forEach(::walk)
    }
    walk(this)
    return stops
}

/** What the page's voice says now, or nothing: the words of the one of its nodes that speaks. */
internal fun ComposeTestRule.spoken(): String? = onAllNodesWithTag(GameTags.ANNOUNCER)
    .fetchSemanticsNodes()
    .map { it.words() }
    .filter { it.isNotEmpty() }
    .joinToString(" ")
    .ifEmpty { null }

/** Whether every node the page's voice speaks from is a polite live region. */
internal fun ComposeTestRule.voiceIsPolite(): Boolean = onAllNodesWithTag(GameTags.ANNOUNCER)
    .fetchSemanticsNodes()
    .all { it.config.getOrNull(SemanticsProperties.LiveRegion) == androidx.compose.ui.semantics.LiveRegionMode.Polite }
