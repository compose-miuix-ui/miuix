// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection

@RequiresOptIn
@Retention(AnnotationRetention.BINARY)
annotation class InternalPopupApi

private val EmptyClipShape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Rectangle(Rect.Zero)
}

/**
 * Suppresses minimum-touch-target expansion inside [content] when [interactive] is `false`, so an
 * empty-clipped coordinator in [rememberInertPopupModifier] never hit-tests descendants even if a
 * closing panel shrinks below `48.dp`.
 *
 * [content] keeps a single call site so toggling [interactive] never recreates it, which would drop
 * its scroll offset and remembered state as soon as the popup starts closing.
 */
@Composable
@InternalPopupApi
fun ProvidePopupContentInteractive(
    interactive: Boolean,
    content: @Composable () -> Unit,
) {
    val baseViewConfiguration = LocalViewConfiguration.current
    val zeroTouchTargetConfiguration = remember(baseViewConfiguration) {
        object : ViewConfiguration by baseViewConfiguration {
            override val minimumTouchTargetSize: DpSize
                get() = DpSize.Zero
        }
    }
    CompositionLocalProvider(
        LocalViewConfiguration provides if (interactive) baseViewConfiguration else zeroTouchTargetConfiguration,
        content = content,
    )
}

/**
 * Cuts off pointer hit-testing, semantics, and focus for a closing popup subtree while keeping its
 * visual output (including custom clickable rows and scrollbars) and layout coordinates intact.
 *
 * Content is recorded into an offscreen display-list [rememberGraphicsLayer] inside an empty
 * [EmptyClipShape] layer (which rejects `NodeCoordinator.withinLayerBounds` so hit-testing skips
 * all descendants and falls through to underlying siblings) and replayed outside that clip.
 */
@Composable
@InternalPopupApi
fun rememberInertPopupModifier(interactive: Boolean): Modifier {
    if (interactive) return Modifier
    val exitLayer = rememberGraphicsLayer()
    return remember(exitLayer) {
        Modifier
            .clearAndSetSemantics { }
            .focusProperties { canFocus = false }
            .drawWithContent {
                drawContent()
                drawLayer(exitLayer)
            }
            .graphicsLayer {
                clip = true
                shape = EmptyClipShape
            }
            .drawWithContent {
                exitLayer.record {
                    this@drawWithContent.drawContent()
                }
            }
    }
}
