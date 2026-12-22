package com.callbackdev.thatsthenumber.core.designsystem.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * The figure of a number's divisors (PLANNING.md §7.29), read off the drawing for every number of the
 * ladder: each divisor's tile in its column, a line half way between the two of each pair joined and
 * none between two that are not, within the width of a narrow phone's card.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class DivisorFigureTest {
    @get:Rule val compose = createComposeRule()

    private var number by mutableStateOf(8)
    private var ink = Color.Unspecified

    private fun draw(width: Dp) = compose.setContent {
        ThatsTheNumberTheme {
            ink = MaterialTheme.colorScheme.outline
            val net = NETS.getValue(number)
            Box(Modifier.background(Color.White).width(width).testTag("figure").padding(4.dp)) {
                DivisorFigure(net.columns, net.lines, "The divisors of $number.")
            }
        }
    }

    /** The middle of [divisor]'s tile in the figure, in dp from the middle of its width and its top. */
    private fun places(net: Net, width: Float): Map<Int, Pair<Float, Float>> {
        val across = minOf((width - 8f - 40f) / (net.columns.size - 1), 84f)
        val rows = net.columns.maxOf { it.size }
        return net.columns.flatMapIndexed { column, divisors ->
            divisors.mapIndexed { row, divisor ->
                val x = width / 2 + across * (column - (net.columns.size - 1) / 2f)
                divisor to (x to 4f + 20f + 56f * (row + (rows - divisors.size) / 2f))
            }
        }.toMap()
    }

    private fun check(width: Dp) {
        draw(width)
        for (next in NETS.keys) {
            number = next
            compose.waitForIdle()
            val net = NETS.getValue(next)
            val node = compose.onNodeWithTag("figure")
            val map = node.captureToImage().asAndroidBitmap()
            val places = places(net, width.value)
            for ((divisor, place) in places) {
                map.expect("$next: $divisor's tile", place.first - 16f, place.second, PieceColors.Number)
            }
            for ((first, second) in net.lines) {
                val (x, y) = half(places, first, second)
                map.expect("$next: the line from $first to $second", x, y, ink)
            }
            if (width == 312.dp) save("divisors-$next", map)
        }
    }

    private fun half(places: Map<Int, Pair<Float, Float>>, first: Int, second: Int): Pair<Float, Float> {
        val (a, b) = places.getValue(first) to places.getValue(second)
        return (a.first + b.first) / 2 to (a.second + b.second) / 2
    }

    @Test
    fun `every number's figure in a phone's card`() = check(312.dp)

    @Test
    fun `on a narrow phone the columns come nearer and stay apart`() = check(256.dp)

    @Test
    fun `on a wide page the columns keep their step`() = check(360.dp)

    @Test
    fun `it is one sentence, and none of its numbers is read`() {
        draw(312.dp)
        compose.onNodeWithText("8").assertDoesNotExist()
        val node = compose.onNodeWithTag("figure").fetchSemanticsNode().children.single()
        assertThat(node.config[SemanticsProperties.ContentDescription]).containsExactly("The divisors of 8.")
        assertThat(node.children).isEmpty()
    }

    private fun Bitmap.expect(what: String, x: Float, y: Float, color: Color) {
        val at = getPixel((x * 3).toInt(), (y * 3).toInt())
        val wanted = color.toArgb()
        for (shift in listOf(16, 8, 0)) {
            assertWithMessage("$what at $x, $y: ${Integer.toHexString(at)}, not ${Integer.toHexString(wanted)}")
                .that(abs((at shr shift and 0xFF) - (wanted shr shift and 0xFF))).isAtMost(6)
        }
    }

    private fun save(name: String, map: Bitmap) {
        val file = File("build/screenshots/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { map.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** A number's divisors by how many primes make them; one is joined to those of the next column it divides. */
    private class Net(val columns: List<List<Int>>) {
        val lines = columns.zipWithNext().flatMap { (near, far) ->
            near.flatMap { small -> far.filter { it % small == 0 }.map { small to it } }
        }
    }

    private companion object {
        val NETS = mapOf(
            8 to Net(listOf(listOf(1), listOf(2), listOf(4), listOf(8))),
            6 to Net(listOf(listOf(1), listOf(2, 3), listOf(6))),
            12 to Net(listOf(listOf(1), listOf(2, 3), listOf(4, 6), listOf(12))),
            18 to Net(listOf(listOf(1), listOf(2, 3), listOf(6, 9), listOf(18))),
            24 to Net(listOf(listOf(1), listOf(2, 3), listOf(4, 6), listOf(8, 12), listOf(24))),
            30 to Net(listOf(listOf(1), listOf(2, 3, 5), listOf(6, 10, 15), listOf(30))),
            36 to Net(listOf(listOf(1), listOf(2, 3), listOf(4, 6, 9), listOf(12, 18), listOf(36))),
        )
    }
}
