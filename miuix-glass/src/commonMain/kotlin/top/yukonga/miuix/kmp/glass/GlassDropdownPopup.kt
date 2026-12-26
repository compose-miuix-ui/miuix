// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Default values for [GlassDropdownPopup]. */
object GlassDropdownDefaults {

    /** Expanded panel corner radius. */
    val CornerRadius: Dp = 24.dp

    /** Initial panel corner radius. */
    val StartCornerRadius: Dp = 4.dp

    /**
     * Built-in [MiuixStyle] for [GlassDropdownPopup]: the expanded [CornerRadius] and vertical
     * [GlassPopupDefaults.ContentPaddingVertical] around the rows. The panel's fill comes from
     * [GlassPopupVisuals], not from `background`.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        cornerRadius(CornerRadius)
        contentPadding(vertical = GlassPopupDefaults.ContentPaddingVertical)
    }
}

/**
 * A glass dropdown menu anchored to a settings row.
 *
 * Keep it composed until the exit animation finishes.
 *
 * @param show Whether the panel is open. Row input and accessibility actions stop immediately
 *   when this becomes false, while the exit animation finishes.
 * @param onDismissRequest Called when an outside tap or Back requests dismissal.
 * @param anchorBounds Row bounds in window coordinates (`boundsInWindow()`).
 * @param backdrop Background sampled by the panel. Exclude the popup itself. `null` uses an
 *   opaque fill while retaining the configured bloom stroke and shadow.
 * @param modifier The modifier applied to the panel.
 * @param anchor Optional row anchor. Hides the displayed value while open and aligns the panel
 *   to bounds reported by [glassPopupAnchorValue], or [anchorBounds] if unavailable.
 * @param sizing Panel size limits and window margin.
 * @param visuals Panel surface appearance.
 * @param style The [MiuixStyle] for the panel: the expanded `cornerRadius` and `contentPadding`
 *   around the rows, merged over [GlassDropdownDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.glassDropdownPopup`.
 * @param onDismissFinished Called after the collapse animation finishes following an opening.
 * @param content The rows. [GlassPopupItem] with `selected` shows a tick.
 */
@Composable
fun BoxScope.GlassDropdownPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    anchor: GlassPopupAnchor? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    style: MiuixStyle = MiuixStyle,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassDropdownPopupContent(
        show = show,
        onDismissRequest = onDismissRequest,
        anchorBounds = anchorBounds,
        backdrop = backdrop,
        modifier = modifier,
        anchor = anchor,
        sizing = sizing,
        visuals = visuals,
        style = style,
        onDismissFinished = onDismissFinished,
        content = content,
    )
}

/**
 * A glass dropdown menu showing one [DropdownEntry].
 *
 * Item clicks invoke [top.yukonga.miuix.kmp.basic.DropdownItem.onClick] and dismiss the menu
 * when [collapseOnSelection] is true. The displayed selection and item state come from the
 * entry.
 *
 * @param entry Entry supplying the menu items.
 * @param show Whether the panel is open. Row input and accessibility actions stop immediately
 *   when this becomes false, while the exit animation finishes.
 * @param onDismissRequest Called when an outside tap, Back, or a collapsing selection requests
 *   dismissal.
 * @param anchorBounds Row bounds in window coordinates (`boundsInWindow()`).
 * @param backdrop Background sampled by the panel. Exclude the popup itself. `null` uses an
 *   opaque fill while retaining the configured bloom stroke and shadow.
 * @param modifier The modifier applied to the panel.
 * @param anchor Optional row anchor. Hides the displayed value while open and aligns the panel
 *   to bounds reported by [glassPopupAnchorValue], or [anchorBounds] if unavailable.
 * @param sizing Panel size limits and window margin.
 * @param visuals Panel surface appearance.
 * @param style The [MiuixStyle] for the panel: the expanded `cornerRadius` and `contentPadding`
 *   around the rows, merged over [GlassDropdownDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.glassDropdownPopup`.
 * @param collapseOnSelection Whether a click dismisses the menu.
 * @param onDismissFinished Called after the collapse animation finishes following an opening.
 */
@Composable
fun BoxScope.GlassDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    anchor: GlassPopupAnchor? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    style: MiuixStyle = MiuixStyle,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    val entries = remember(entry) { listOf(entry) }
    GlassDropdownPopup(
        entries = entries,
        show = show,
        onDismissRequest = onDismissRequest,
        anchorBounds = anchorBounds,
        backdrop = backdrop,
        modifier = modifier,
        anchor = anchor,
        sizing = sizing,
        visuals = visuals,
        style = style,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
    )
}

/**
 * A glass dropdown menu showing [DropdownEntry] groups separated by dividers.
 *
 * Item clicks invoke [top.yukonga.miuix.kmp.basic.DropdownItem.onClick] and dismiss the menu
 * when [collapseOnSelection] is true. The displayed selection and item state come from the
 * entries. Disabled entries and items ignore clicks.
 *
 * @param entries Entry groups shown in the menu. Empty groups are skipped.
 * @param show Whether the panel is open. Row input and accessibility actions stop immediately
 *   when this becomes false, while the exit animation finishes.
 * @param onDismissRequest Called when an outside tap, Back, or a collapsing selection requests
 *   dismissal.
 * @param anchorBounds Row bounds in window coordinates (`boundsInWindow()`).
 * @param backdrop Background sampled by the panel. Exclude the popup itself. `null` uses an
 *   opaque fill while retaining the configured bloom stroke and shadow.
 * @param modifier The modifier applied to the panel.
 * @param anchor Optional row anchor. Hides the displayed value while open and aligns the panel
 *   to bounds reported by [glassPopupAnchorValue], or [anchorBounds] if unavailable.
 * @param sizing Panel size limits and window margin.
 * @param visuals Panel surface appearance.
 * @param style The [MiuixStyle] for the panel: the expanded `cornerRadius` and `contentPadding`
 *   around the rows, merged over [GlassDropdownDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.glassDropdownPopup`.
 * @param collapseOnSelection Whether a click dismisses the menu. Defaults to closing when there
 *   is at most one group.
 * @param onDismissFinished Called after the collapse animation finishes following an opening.
 */
@Composable
fun BoxScope.GlassDropdownPopup(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    anchor: GlassPopupAnchor? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    style: MiuixStyle = MiuixStyle,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
) {
    val nonEmptyEntries = remember(entries) { entries.filter { it.items.isNotEmpty() } }
    val onItemClick = rememberGlassDropdownItemClickHandler(
        entries = nonEmptyEntries,
        collapseOnSelection = collapseOnSelection,
        onDismissRequest = onDismissRequest,
    )
    GlassDropdownPopupContent(
        show = show,
        onDismissRequest = onDismissRequest,
        anchorBounds = anchorBounds,
        backdrop = backdrop,
        modifier = modifier,
        anchor = anchor,
        sizing = sizing,
        visuals = visuals,
        style = style,
        onDismissFinished = onDismissFinished,
    ) {
        GlassDropdownEntriesContent(
            entries = nonEmptyEntries,
            onItemClick = onItemClick,
        )
    }
}

/** Shared dropdown renderer; the surface maps window bounds into the host. */
@Composable
internal fun BoxScope.GlassDropdownPopupContent(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    anchor: GlassPopupAnchor? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    style: MiuixStyle = MiuixStyle,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Scaffold hosts compose after opening is requested; start closed to retain the enter transition.
    val visibility = remember { MutableTransitionState(false) }
    LaunchedEffect(show) {
        visibility.targetState = show
    }
    val transition = rememberTransition(visibility, label = "glassDropdown")
    val size = transition.animateFloat(
        transitionSpec = { GlassMotion.popupProgressSpring(GlassMotion.arcBounds(targetState)) },
        label = "glassDropdownSize",
    ) { if (it) 1f else 0f }
    val position = transition.animateFloat(
        transitionSpec = { GlassMotion.popupProgressSpring(GlassMotion.arcPosition(targetState)) },
        label = "glassDropdownPosition",
    ) { if (it) 1f else 0f }
    val fade = transition.animateFloat(
        transitionSpec = { GlassMotion.arcFade(targetState) },
        label = "glassDropdownFade",
    ) { if (it) 1f else 0f }
    val sharpness = transition.animateFloat(
        transitionSpec = { GlassMotion.arcBlur(targetState) },
        label = "glassDropdownBlur",
    ) { if (it) 1f else 0f }
    val active by remember(show, size) {
        computedStateOf { show || size.value > 0.0001f }
    }
    val currentOnDismissFinished by rememberUpdatedState(onDismissFinished)
    var hasOpened by remember { mutableStateOf(false) }
    LaunchedEffect(show, active) {
        if (show) {
            hasOpened = true
        } else if (hasOpened && !active) {
            hasOpened = false
            currentOnDismissFinished?.invoke()
        }
    }
    val layoutDirection = LocalLayoutDirection.current
    val backProgress = rememberGlassPopupBackProgress(
        show = show,
        active = active,
        enabled = show,
        retainWhenInactive = true,
        resetSpec = GlassMotion.popupProgressSpring(GlassMotion.arcBounds(true)),
        onDismissRequest = onDismissRequest,
    )
    DisposableEffect(anchor, backProgress) {
        anchor?.dropdownBackProgressState = backProgress
        anchor?.dropdownRetainedValueAlpha = 0f
        onDispose {
            if (anchor?.dropdownBackProgressState === backProgress) {
                // The anchor's fade continues after the Scaffold removes this popup host.
                anchor.dropdownRetainedValueAlpha = backProgress.value.coerceIn(0f, 1f)
                anchor.dropdownBackProgressState = null
            }
        }
    }
    fun geometryProgress() = popupFractionWithBack(size.value, backProgress.value)
    fun positionProgress() = popupFractionWithBack(position.value, backProgress.value)
    fun fadeProgress() = fade.value * (1f - backProgress.value.coerceIn(0f, 1f))
    fun sharpnessProgress() = sharpness.value * (1f - backProgress.value.coerceIn(0f, 1f))
    val standingDown = active
    DisposableEffect(anchor, standingDown) {
        anchor?.contentHidden = standingDown
        onDispose { anchor?.contentHidden = false }
    }
    if (!standingDown) return

    val startRadius = GlassDropdownDefaults.StartCornerRadius
    val popupStyle = rememberGlassPopupStyle(
        defaultStyle = GlassDropdownDefaults.DefaultStyle,
        themeStyle = MiuixTheme.styles.glassDropdownPopup,
        style = style,
        fallbackRadius = GlassDropdownDefaults.CornerRadius,
    )
    GlassPopupSurface(
        onDismissRequest = onDismissRequest,
        backdrop = backdrop,
        sizing = sizing,
        visuals = visuals,
        contentPadding = popupStyle.contentPadding,
        panelLayer = {
            alpha = if (show && geometryProgress() <= GlassMotion.ARC_VISIBLE_FRACTION) 0f else fadeProgress()
            val blur = (1f - sharpnessProgress()) * GlassMotion.ARC_EXIT_BLUR_DP * this.density
            renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
        },
        overlay = {},
        frame = { end, windowBounds ->
            arcFrame(
                anchorBounds,
                anchor?.dropdownValueBounds,
                end,
                windowBounds,
                sizing.safeMargin.toPx(),
                geometryProgress(),
                positionProgress(),
                startRadius,
                popupStyle.cornerRadius(),
                layoutDirection,
            )
        },
        contentLayer = { _, _ ->
            val fraction = GlassMotion.ARC_START_WIDTH + (1f - GlassMotion.ARC_START_WIDTH) * geometryProgress()
            val scale = fraction.coerceAtLeast(0f)
            scaleX = scale
            scaleY = scale
        },
        modifier = popupStyle.bind(modifier),
        interactive = show,
        scrollable = true,
        content = content,
    )
}

/** Interpolates size and center independently for the dropdown's curved motion. */
internal fun arcFrame(
    anchor: Rect,
    valueAnchor: Rect?,
    end: Size,
    window: Rect,
    margin: Float,
    sizeFraction: Float,
    positionFraction: Float,
    startRadius: Dp,
    endRadius: Dp,
    layoutDirection: LayoutDirection,
): GlassPopupFrame {
    val placement = placeGlassDropdownPopup(anchor, valueAnchor, end, margin, window, layoutDirection)
    val startWidth = end.width * GlassMotion.ARC_START_WIDTH
    val startHeight = startWidth * GlassMotion.ARC_START_RATIO
    val width = startWidth + (end.width - startWidth) * sizeFraction
    val endRatio = if (end.width > 0f) end.height / end.width else 1f
    val ratio = GlassMotion.ARC_START_RATIO + (endRatio - GlassMotion.ARC_START_RATIO) * sizeFraction
    val height = ratio * width

    val alignLeft = valueAnchor?.let { it.center.x <= window.center.x } ?: (layoutDirection == LayoutDirection.Rtl)
    val startCenterX = if (alignLeft) {
        placement.rect.left + startWidth / 2f
    } else {
        placement.rect.right - startWidth / 2f
    }
    val targetAnchor = valueAnchor ?: anchor
    val clampedAnchor = targetAnchor.top > placement.rect.top && targetAnchor.bottom < placement.rect.bottom
    val minStartCenterY = placement.rect.top + startHeight / 2f
    val maxStartCenterY = (placement.rect.bottom - startHeight / 2f).coerceAtLeast(minStartCenterY)
    val startCenterY = when {
        clampedAnchor -> targetAnchor.center.y.coerceIn(minStartCenterY, maxStartCenterY)
        placement.alignTop -> minStartCenterY
        else -> maxStartCenterY
    }
    val centerX = startCenterX + (placement.rect.center.x - startCenterX) * positionFraction
    val centerY = startCenterY + (placement.rect.center.y - startCenterY) * positionFraction
    val radius = startRadius + (endRadius - startRadius) * sizeFraction
    return GlassPopupFrame(
        rect = Rect(
            left = centerX - width / 2f,
            top = centerY - height / 2f,
            right = centerX + width / 2f,
            bottom = centerY + height / 2f,
        ),
        cornerRadius = radius,
    )
}

internal fun placeGlassDropdownPopup(
    row: Rect,
    valueAnchor: Rect?,
    size: Size,
    margin: Float,
    window: Rect,
    direction: LayoutDirection = LayoutDirection.Ltr,
): GlassPopupPlacement {
    if (valueAnchor == null) return placeGlassPopup(row, size, margin, window, direction)
    // Like the MIUI Spinner, anchor to the value on both axes, aligned to its nearest window edge.
    val wantedLeft = if (valueAnchor.center.x <= window.center.x) {
        valueAnchor.left
    } else {
        valueAnchor.right - size.width
    }
    val minLeft = window.left + margin
    val left = wantedLeft.coerceIn(minLeft, (window.right - size.width - margin).coerceAtLeast(minLeft))
    val verticalPlacement = placeGlassPopup(valueAnchor, size, margin, window, LayoutDirection.Ltr)
    return GlassPopupPlacement(
        rect = Rect(left, verticalPlacement.rect.top, left + size.width, verticalPlacement.rect.bottom),
        alignTop = verticalPlacement.alignTop,
    )
}
