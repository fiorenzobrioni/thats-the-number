package com.callbackdev.thatsthenumber.core.testing

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assume.assumeTrue
import java.io.File

/**
 * The README's pictures (`docs/screenshots`), drawn by each module's `ReadmeScreenshots` and only on
 * request: `./gradlew test -PupdateScreenshots`. The property's one effect is the folder below; an
 * ordinary run has none, skips those tests, and never writes over a committed picture.
 */
object ReadmePicture {
    /**
     * The phone every picture is drawn on: 411 by 891 dp, the one the screens' own tests are drawn
     * on, at twice the picture's pixels, which are then halved. Drawn at once at the picture's own
     * 306 dpi, the letters' widths are rounded: lines break elsewhere, and a last letter is cut.
     */
    const val PHONE = "en-rGB-w411dp-h891dp-612dpi"

    internal const val WIDTH = 786
    internal const val HEIGHT = 1704

    internal val folder: File? get() = System.getProperty("thatsthenumber.readmeScreenshots")?.let(::File)

    /** For a `@Before`: without the property the test is skipped. */
    fun onlyOnRequest() = assumeTrue("Run with -PupdateScreenshots", folder != null)
}

/**
 * Writes the README's picture [name], whole and at the README's size, or fails: unlike
 * [writeScreenshot]'s, this one is committed.
 */
fun ComposeContentTestRule.writeReadmePicture(name: String) {
    waitForIdle()
    val drawn = onRoot().captureToImage().asAndroidBitmap()
    assertWithMessage("«$name»'s size").that(drawn.width to drawn.height)
        .isEqualTo(2 * ReadmePicture.WIDTH to 2 * ReadmePicture.HEIGHT)
    // Exactly half, filtered: each pixel is the mean of the four it stands for.
    val bitmap = Bitmap.createScaledBitmap(drawn, ReadmePicture.WIDTH, ReadmePicture.HEIGHT, true)
    val file = File(checkNotNull(ReadmePicture.folder).apply { mkdirs() }, "$name.png")
    file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
}

/** Takes the page to its foot, for a picture of what stands there. */
fun ComposeContentTestRule.scrollToFoot(scrollable: SemanticsMatcher) {
    waitForIdle()
    val range = onNode(scrollable).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
    onNode(scrollable).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, range.maxValue() - range.value()) }
    waitForIdle()
}
