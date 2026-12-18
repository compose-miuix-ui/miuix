// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.MiuixStyleResolver

/**
 * Geometry and animated state supplied to a dialog's surface.
 *
 * Read [scrimColor] and [scale] during drawing to keep a sampled surface in step with the
 * dialog's opening, closing and predictive-back animations without recomposing every frame.
 *
 * Build the surface shape from [cornerTopStart], [cornerTopEnd], [cornerBottomEnd] and
 * [cornerBottomStart] so a `cornerRadius` set through the dialog's `style` reaches the surface.
 *
 * @property cornerRadius The host's default radius, including its screen-dependent default. It
 *   does not include a `cornerRadius` set through `style`.
 * @property scrimColor The current dimming color, including animation progress. Transparent when
 *   window dimming is disabled. A backdrop supplied to the surface should exclude this scrim.
 * @property scale The combined scale applied by the host. Backdrop sampling can invert it to
 *   keep the background aligned with the screen while the panel scales.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Stable
class DialogSurfaceScope internal constructor(
    val cornerRadius: Dp,
    val scrimColor: State<Color>,
    val scale: State<Float>,
    styleResolver: MiuixStyleResolver? = null,
) {
    /** Top-start corner, resolved from the dialog's `style` during layout and drawing. */
    val cornerTopStart: CornerSize = StyleCornerSize(styleResolver, MiuixStyleProperties.CornerTopStart, cornerRadius)

    /** Top-end corner, resolved from the dialog's `style` during layout and drawing. */
    val cornerTopEnd: CornerSize = StyleCornerSize(styleResolver, MiuixStyleProperties.CornerTopEnd, cornerRadius)

    /** Bottom-end corner, resolved from the dialog's `style` during layout and drawing. */
    val cornerBottomEnd: CornerSize = StyleCornerSize(styleResolver, MiuixStyleProperties.CornerBottomEnd, cornerRadius)

    /** Bottom-start corner, resolved from the dialog's `style` during layout and drawing. */
    val cornerBottomStart: CornerSize =
        StyleCornerSize(styleResolver, MiuixStyleProperties.CornerBottomStart, cornerRadius)
}
