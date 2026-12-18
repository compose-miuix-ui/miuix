// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.flow.first
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A glass submenu that expands from a primary menu row, aligned to its start edge in LTR and RTL.
 *
 * Rows retain their size during the transition and stop accepting input as soon as dismissal is
 * requested. Predictive Back previews collapse, restores on cancellation and dismisses on completion.
 *
 * @param show Whether the secondary menu is expanded. Keep this call composed during collapse.
 * @param onDismissRequest Called by a tap outside or Back to return to the primary menu.
 * @param anchorBounds Resting trigger-row bounds in window coordinates (`boundsInWindow()`).
 *   Freeze them before setting the primary [GlassTransformPopup]'s `stacked` flag.
 * @param backdrop Background sampled by the menu. Include the primary popup but exclude this
 *   submenu. `null` uses the anchor's backdrop.
 * @param modifier Modifier applied to the panel.
 * @param materialAnchor The primary popup's button anchor. Passing the same anchor shares its
 *   expanded popup appearance across both levels.
 * @param sizing Panel limits. Set `minWidth` to the primary panel's measured width.
 * @param visuals Surface appearance, used when no primary popup appearance is available.
 * @param style The [MiuixStyle] for the panel: the `cornerRadius` kept throughout the transition
 *   and the `contentPadding` around the rows (also around the collapsed row), merged over
 *   [GlassPopupDefaults.DefaultStyle] and `MiuixTheme.styles.glassPopup`.
 * @param onDismissFinished Called when the collapse animation has finished.
 * @param content Header row followed by secondary choices. The header should request collapse.
 */
@Composable
fun BoxScope.GlassSecondaryPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    materialAnchor: GlassPopupAnchor? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    style: MiuixStyle = MiuixStyle,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = remember { MutableTransitionState(false) }
    state.targetState = show
    val transition = rememberTransition(state, label = "glassSecondaryPopup")
    val progress = transition.animateFloat(
        transitionSpec = { GlassMotion.secondaryPopup(targetState) },
        label = "glassSecondaryBounds",
    ) { if (it) 1f else 0f }
    val active = show || state.currentState || !state.isIdle
    val backProgress = rememberGlassPopupBackProgress(
        show = show,
        active = active,
        enabled = show,
        retainWhenInactive = false,
        resetSpec = GlassMotion.secondaryPopup(true),
        onDismissRequest = onDismissRequest,
    )
    DisposableEffect(materialAnchor, backProgress) {
        materialAnchor?.secondaryBackProgressState = backProgress
        onDispose {
            if (materialAnchor?.secondaryBackProgressState === backProgress) {
                materialAnchor.secondaryBackProgressState = null
            }
        }
    }
    val onFinished by rememberUpdatedState(onDismissFinished)
    var hasOpened by remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (show) {
            hasOpened = true
        } else if (hasOpened) {
            snapshotFlow { state.isIdle }.first { it }
            hasOpened = false
            onFinished?.invoke()
        }
    }
    if (!active) return
    val direction = LocalLayoutDirection.current
    val source = materialAnchor?.surface
    val resolvedVisuals = materialAnchor?.popupVisuals ?: visuals
    val popupStyle = rememberGlassPopupStyle(
        defaultStyle = GlassPopupDefaults.DefaultStyle,
        themeStyle = MiuixTheme.styles.glassPopup,
        style = style,
        fallbackRadius = GlassPopupDefaults.CornerRadius,
    )
    val contentPadding = popupStyle.contentPadding
    GlassPopupSurface(
        onDismissRequest = onDismissRequest,
        backdrop = backdrop ?: source?.backdrop,
        sizing = sizing,
        visuals = resolvedVisuals,
        contentPadding = contentPadding,
        panelLayer = {},
        overlay = {},
        frame = { end, windowBounds ->
            val settled = placeGlassSecondaryPopup(anchorBounds, end, sizing.safeMargin.toPx(), windowBounds, direction)
            GlassPopupFrame(
                secondaryPopupRect(
                    anchorBounds,
                    settled,
                    contentPadding.calculateTopPadding().toPx(),
                    contentPadding.calculateBottomPadding().toPx(),
                    popupFractionWithBack(progress.value, backProgress.value),
                ),
                popupStyle.cornerRadius(),
            )
        },
        contentLayer = { _, _ -> },
        modifier = popupStyle.bind(modifier),
        interactive = show,
        scrollable = true,
        content = content,
    )
}

/** Start-edge alignment, then a shift upward to fit the window's safe area. */
internal fun placeGlassSecondaryPopup(anchor: Rect, size: Size, margin: Float, window: Rect, direction: LayoutDirection): Rect {
    val width = size.width.coerceAtMost((window.width - margin * 2f).coerceAtLeast(0f))
    val height = size.height.coerceAtMost((window.height - margin * 2f).coerceAtLeast(0f))
    val x = if (direction == LayoutDirection.Ltr) anchor.left else anchor.right - width
    val minLeft = window.left + margin
    val left = x.coerceIn(minLeft, (window.right - margin - width).coerceAtLeast(minLeft))
    val minTop = window.top + margin
    val top = anchor.top.coerceIn(minTop, (window.bottom - margin - height).coerceAtLeast(minTop))
    return Rect(left, top, left + width, top + height)
}

/** Full-size content moves with a rounded clip grown from the padded trigger row. */
internal fun secondaryPopupRect(anchor: Rect, end: Rect, topPadding: Float, bottomPadding: Float, fraction: Float): Rect {
    val t = fraction.coerceIn(0f, 1f)
    return Rect(
        lerp(anchor.left, end.left, t),
        lerp(anchor.top - topPadding, end.top, t),
        lerp(anchor.right, end.right, t),
        lerp(anchor.bottom + bottomPadding, end.bottom, t),
    )
}
