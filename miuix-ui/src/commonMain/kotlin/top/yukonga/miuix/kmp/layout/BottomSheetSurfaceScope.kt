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
 * Geometry and animated state supplied to a bottom sheet's surface.
 *
 * Read [scrimColor] during drawing. Backdrop coordinates follow the host's slide, drag and back
 * gesture translation; the supplied backdrop should exclude the sheet and its scrim.
 *
 * Build the surface shape from [cornerTopStart] and [cornerTopEnd] so a `cornerRadius` set through
 * the sheet's `style` reaches the surface.
 *
 * @property cornerRadius The host's default top-corner radius. It does not include a
 *   `cornerRadius` set through `style`. The bottom corners are square.
 * @property scrimColor Current dimming color, including opening, closing and drag progress.
 *   Transparent when window dimming is disabled.
 * @property isOverscroll Whether this surface fills the exposed bottom edge during an upward
 *   overscroll. This extra surface has zero corner radius and should not draw an edge stroke.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Stable
class BottomSheetSurfaceScope internal constructor(
    val cornerRadius: Dp,
    val scrimColor: State<Color>,
    val isOverscroll: Boolean,
    styleResolver: MiuixStyleResolver? = null,
) {
    /** Top-start corner, resolved from the sheet's `style` during layout and drawing. */
    val cornerTopStart: CornerSize = StyleCornerSize(styleResolver, MiuixStyleProperties.CornerTopStart, cornerRadius)

    /** Top-end corner, resolved from the sheet's `style` during layout and drawing. */
    val cornerTopEnd: CornerSize = StyleCornerSize(styleResolver, MiuixStyleProperties.CornerTopEnd, cornerRadius)

    internal fun withStyleResolver(resolver: MiuixStyleResolver?): BottomSheetSurfaceScope = if (resolver == null) {
        this
    } else {
        BottomSheetSurfaceScope(cornerRadius, scrimColor, isOverscroll, resolver)
    }
}
