// Copyright 2027, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlurBand
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun GlassHeaderBand(
    sceneBackdrop: Backdrop?,
    containerColor: Color,
    maskProgress: () -> Float,
    headerHeightPx: () -> Int,
) {
    val density = LocalDensity.current
    val overhangPx = with(density) { GlassBottomSheetDefaults.ProgressiveBlurOverhang.roundToPx().coerceAtLeast(0) }
    val scrimColor = MiuixTheme.colorScheme.surfaceContainer
    val scrimBrush = remember(scrimColor) {
        Brush.verticalGradient(
            0f to scrimColor.copy(alpha = 0.36f),
            0.25f to scrimColor.copy(alpha = 0.31f),
            0.5f to scrimColor.copy(alpha = 0.22f),
            0.75f to scrimColor.copy(alpha = 0.11f),
            0.9f to scrimColor.copy(alpha = 0.03f),
            1f to Color.Transparent,
        )
    }
    val bandActive by remember(maskProgress) {
        computedStateOf { maskProgress() > 0.001f }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val heightPx = (headerHeightPx() + overhangPx).coerceIn(0, constraints.maxHeight)
                val placeable = measurable.measure(constraints.copy(minHeight = heightPx, maxHeight = heightPx))
                layout(placeable.width, heightPx) {
                    placeable.placeRelative(0, 0)
                }
            }
            .graphicsLayer {
                alpha = maskProgress()
            }
            .then(
                if (sceneBackdrop != null) {
                    @OptIn(InternalGraphicsResourceApi::class)
                    Modifier
                        .progressiveTextureBlurBand(
                            backdrop = sceneBackdrop,
                            shape = RectangleShape,
                            blurRadius = GlassBottomSheetDefaults.ProgressiveBlurRadius.value,
                            enabled = bandActive,
                        )
                        .drawBehind {
                            if (bandActive) drawRect(brush = scrimBrush)
                        }
                } else {
                    Modifier.drawWithCache {
                        val headerFraction = (headerHeightPx().toFloat() / size.height.coerceAtLeast(1f)).coerceIn(0f, 0.9f)
                        val fadeBrush = Brush.verticalGradient(
                            0f to containerColor,
                            (headerFraction * 0.75f) to containerColor,
                            headerFraction to containerColor.copy(alpha = 0.85f),
                            1f to Color.Transparent,
                        )
                        onDrawBehind {
                            if (bandActive) drawRect(fadeBrush)
                        }
                    }
                },
            ),
    )
}
