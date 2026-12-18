// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import top.yukonga.miuix.kmp.overlay.legacyBottomSheetStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val BOTTOM_SHEET_OVERLAY_LAYOUT_DEPRECATION =
    "Use the style-based BottomSheetOverlayLayout(..., style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

@Deprecated(message = BOTTOM_SHEET_OVERLAY_LAYOUT_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun BottomSheetOverlayLayout(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    backgroundColor: Color,
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(backgroundColor) {
        legacyBottomSheetStyle(backgroundColor = backgroundColor)
    }
    BottomSheetOverlayLayout(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        overlayHeader = overlayHeader,
        surface = surface,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        bodyModifier = bodyModifier,
        backgroundModifier = backgroundModifier,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = BOTTOM_SHEET_OVERLAY_LAYOUT_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun BottomSheetOverlayLayout(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    backgroundColor: Color = BottomSheetDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius) {
        legacyBottomSheetStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius)
    }
    BottomSheetOverlayLayoutImpl(
        cornerRadius = cornerRadius,
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        overlayHeader = overlayHeader,
        surface = surface,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        bodyModifier = bodyModifier,
        backgroundModifier = backgroundModifier,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = BOTTOM_SHEET_OVERLAY_LAYOUT_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun BottomSheetOverlayLayout(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    backgroundColor: Color = BottomSheetDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, insideMargin) {
        legacyBottomSheetStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, insideMargin = insideMargin)
    }
    BottomSheetOverlayLayoutImpl(
        cornerRadius = cornerRadius,
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        overlayHeader = overlayHeader,
        surface = surface,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        bodyModifier = bodyModifier,
        backgroundModifier = backgroundModifier,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = BOTTOM_SHEET_OVERLAY_LAYOUT_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun BottomSheetOverlayLayout(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    backgroundColor: Color = BottomSheetDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, insideMargin = insideMargin, dragHandleColor = dragHandleColor)
    }
    BottomSheetOverlayLayoutImpl(
        cornerRadius = cornerRadius,
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        overlayHeader = overlayHeader,
        surface = surface,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        bodyModifier = bodyModifier,
        backgroundModifier = backgroundModifier,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}
