package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A choice among more than a row holds (PLANNING.md §7.17): rows of two, every cell a tab as wide as
 * the others and 48dp high at the least, one chosen at a time.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class SegmentsBlockTest {
    @get:Rule val compose = createComposeRule()

    private val words = listOf("Classic", "Make the 256", "Problems", "Quotients")

    @Test
    fun `four options stand in two rows of two, and a touch chooses one`() {
        val chosen = mutableStateOf(words.first())
        compose.setContent {
            ThatsTheNumberTheme {
                SegmentsBlock(words, chosen.value, { it }, { chosen.value = it }, { it }, Modifier.width(320.dp))
            }
        }
        val bounds = words.map { compose.onNodeWithTag(it).getUnclippedBoundsInRoot() }
        assertThat(bounds[0].top).isEqualTo(bounds[1].top)
        assertThat(bounds[2].top).isEqualTo(bounds[0].bottom)
        assertThat(bounds[2].left).isEqualTo(bounds[0].left)
        words.forEach {
            compose.onNodeWithTag(it).assertHeightIsAtLeast(48.dp)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            compose.onNodeWithTag(it).performClick().assertIsSelected()
            (words - it).forEach { other -> compose.onNodeWithTag(other).assertIsNotSelected() }
        }
    }
}
