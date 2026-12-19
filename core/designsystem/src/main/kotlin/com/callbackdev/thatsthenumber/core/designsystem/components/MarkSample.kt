package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.markGround
import com.callbackdev.thatsthenumber.core.designsystem.theme.markStyle
import com.callbackdev.thatsthenumber.core.model.scripts.Mark

/**
 * A mark's tile in small, with nothing on it (PLANNING.md §7.3): what the key of the marks sets
 * beside each mark's words. Its colour and its shape are the tile's own (`markStyle`), so the key
 * can never say something the grid does not. It draws only: the words beside it are what is read.
 */
@Composable
fun MarkSample(mark: Mark, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    val style = markStyle(mark)
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                scaleX = style.scale
                scaleY = style.scale
            }
            .markGround(style.ground, RoundedCornerShape(percent = style.cornerPercent.toInt()), style.rim, 1.dp)
            .clearAndSetSemantics {},
    )
}
