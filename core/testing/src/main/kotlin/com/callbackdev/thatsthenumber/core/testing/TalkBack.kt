package com.callbackdev.thatsthenumber.core.testing

import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags

/**
 * What TalkBack hears of a page as it is played (PLANNING.md §7.8), as the phone tells it: Compose
 * looks at the page's words every [TICK_MILLIS] and sends a change of a node's words as an event
 * from that node; TalkBack speaks an event whose node is a polite live region, with the node's
 * words as they are then. A node that appears tells its parent only that something below it
 * changed, which TalkBack does not speak: so what is said is said by a node that stays, and a
 * sentence written over by another before the next look is never heard.
 *
 * Nor is a node heard that the phone does not hand over: one lying whole under others drawn after it
 * is not on the page for TalkBack, though it is in Compose's own tree. So every live region is asked
 * for as TalkBack asks for it, of the page's view ([handedOver]).
 *
 * [listen] moves the page's clock a look at a time and writes down, in order, every sentence a
 * live region that was already there says; [appeared] keeps the live regions that came with words
 * already in them, which the phone would not speak.
 */
class TalkBack(private val compose: ComposeTestRule) {
    private var before: Map<Int, Voice> = voices()

    /** What every node on the page says now, and whether it is a live region; one covered is not there. */
    private fun voices(): Map<Int, Voice> = nodes()
        .map { it to Voice(it.words(), it.config.contains(SemanticsProperties.LiveRegion)) }
        .filter { (node, voice) -> !voice.live || node.handedOver() }
        .associate { (node, voice) -> node.id to voice }

    private fun nodes(): List<SemanticsNode> = compose
        .onAllNodes(SemanticsMatcher("anything") { true }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)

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

    /**
     * How the part of the page tagged [tag] stands, as the phone puts it before its words: "Selected",
     * "Off"; null when it says nothing.
     */
    fun state(tag: String): String? {
        val node = compose.onNodeWithTag(tag).fetchSemanticsNode()
        val view = (node.root as ViewRootForTest).view
        return view.accessibilityNodeProvider?.createAccessibilityNodeInfo(node.id)?.stateDescription?.toString()
    }

    /**
     * The words on screen that TalkBack never comes to, their node lying whole under others: none, on
     * a page made well. What is scrolled out of sight is not counted, since a swipe scrolls to it.
     */
    fun covered(): List<String> = compose.onAllNodes(isRoot()).fetchSemanticsNodes().flatMap { it.coveredWords() }

    private companion object {
        /** How often Compose looks at the page's words for what changed. */
        const val TICK_MILLIS = 100L

        /** Long enough for a move's every moment: a number found lifts for 900 ms before its end. */
        const val LISTEN_MILLIS = 3_000L
    }
}

/**
 * Whether the phone gives this node to an accessibility service that asks the page's view for it. For
 * one it does not give, the view answers with nothing, or, while no service is on, with an empty node:
 * a node of the page always has its class.
 */
private fun SemanticsNode.handedOver(): Boolean {
    val view = (root as ViewRootForTest).view
    return view.accessibilityNodeProvider?.createAccessibilityNodeInfo(id)?.className != null
}

/**
 * The words on screen under this node, of the merged tree, whose own node the phone does not give: it
 * lies whole under others. The merged tree, since words a parent says in its own sentence are read
 * with it, wherever they lie.
 */
internal fun SemanticsNode.coveredWords(): List<String> {
    val covered = mutableListOf<String>()
    fun walk(node: SemanticsNode) {
        if (node.config.contains(SemanticsProperties.HideFromAccessibility)) return
        val onScreen = node.layoutInfo.isPlaced && !node.boundsInRoot.isEmpty
        if (onScreen && node.words().isNotEmpty() && !node.handedOver()) covered += node.words()
        node.children.forEach(::walk)
    }
    walk(this)
    return covered
}

/** A node's words as TalkBack reads them: what describes it, else its text. */
fun SemanticsNode.words(): String {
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
fun ComposeTestRule.spoken(): String? = onAllNodesWithTag(PageTags.ANNOUNCER)
    .fetchSemanticsNodes()
    .map { it.words() }
    .filter { it.isNotEmpty() }
    .joinToString(" ")
    .ifEmpty { null }

/** Whether every node the page's voice speaks from is a polite live region. */
fun ComposeTestRule.voiceIsPolite(): Boolean = onAllNodesWithTag(PageTags.ANNOUNCER)
    .fetchSemanticsNodes()
    .all { it.config.getOrNull(SemanticsProperties.LiveRegion) == LiveRegionMode.Polite }
