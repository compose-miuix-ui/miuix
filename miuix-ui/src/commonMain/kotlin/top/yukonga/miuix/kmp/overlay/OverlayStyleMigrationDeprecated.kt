// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.overlay

// Temporary one-release compatibility overloads for legacy visual-parameter overlay signatures.
// Partitioned overloads necessarily place required legacy parameters after optional defaults, so
// compose:param-order-check is suppressed only in this file and stays active on all primary
// component files. Remove this file wholesale when dropping the deprecated overloads.

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.legacyDropdownColorsStyle
import top.yukonga.miuix.kmp.layout.BottomSheetContentLayout
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.BottomSheetSurfaceScope
import top.yukonga.miuix.kmp.layout.DialogContentLayout
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.layout.DialogSurfaceScope
import top.yukonga.miuix.kmp.layout.SheetMotion
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.DialogLayout

private const val OVERLAY_DIALOG_DEPRECATION_MESSAGE =
    "Use the style-based OverlayDialog(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val OVERLAY_BOTTOM_SHEET_DEPRECATION_MESSAGE =
    "Use the style-based OverlayBottomSheet(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val OVERLAY_CASCADING_POPUP_DEPRECATION_MESSAGE =
    "Use the style-based OverlayCascadingListPopup(..., style, dropdownStyle) overload instead. " +
        "This compatibility overload will be removed in a future release."

// region OverlayDialog

internal fun legacyDialogStyle(
    titleColor: Color? = null,
    summaryColor: Color? = null,
    backgroundColor: Color? = null,
    insideMargin: DpSize? = null,
    cornerRadius: Dp? = null,
): MiuixStyle = MiuixStyle {
    if (backgroundColor != null) background(backgroundColor)
    if (insideMargin != null) contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
    if (cornerRadius != null) cornerRadius(cornerRadius)
    if (titleColor != null) {
        part(DialogDefaults.TitlePart) {
            contentColor(titleColor)
        }
    }
    if (summaryColor != null) {
        part(DialogDefaults.SummaryPart) {
            contentColor(summaryColor)
        }
    }
}

@Composable
private fun OverlayDialogLegacyBridge(
    show: Boolean,
    title: String?,
    summary: String?,
    enableWindowDim: Boolean,
    onDismissRequest: (() -> Unit)?,
    onDismissFinished: (() -> Unit)?,
    outsideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    renderInRootScaffold: Boolean,
    maxWidth: Dp,
    largeScreen: Boolean?,
    cornerRadius: Dp?,
    dimColor: Color,
    motion: DialogMotion,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)?,
    legacyStyle: MiuixStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    DialogContentLayout(
        show = show,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            val visibleState = remember { mutableStateOf(false) }
            SideEffect { visibleState.value = visible }
            DialogLayout(
                visible = visibleState,
                enableWindowDim = false,
                enterTransition = EnterTransition.None,
                exitTransition = ExitTransition.None,
                enableAutoLargeScreen = false,
                renderInRootScaffold = renderInRootScaffold,
            ) {
                hostContent()
            }
        },
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color,
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    backgroundColor: Color = DialogDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor, summaryColor, backgroundColor, insideMargin, cornerRadius) {
        legacyDialogStyle(titleColor, summaryColor, backgroundColor, insideMargin, cornerRadius)
    }
    OverlayDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    summaryColor: Color,
    backgroundColor: Color = DialogDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(summaryColor, backgroundColor, insideMargin, cornerRadius) {
        legacyDialogStyle(
            summaryColor = summaryColor,
            backgroundColor = backgroundColor,
            insideMargin = insideMargin,
            cornerRadius = cornerRadius,
        )
    }
    OverlayDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    backgroundColor: Color,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, insideMargin, cornerRadius) {
        legacyDialogStyle(
            backgroundColor = backgroundColor,
            insideMargin = insideMargin,
            cornerRadius = cornerRadius,
        )
    }
    OverlayDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin, cornerRadius) {
        legacyDialogStyle(insideMargin = insideMargin, cornerRadius = cornerRadius)
    }
    OverlayDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp?,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyDialogStyle(cornerRadius = cornerRadius)
    }
    OverlayDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

// endregion

// region OverlayBottomSheet

internal fun legacyBottomSheetStyle(
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    insideMargin: DpSize? = null,
    dragHandleColor: Color? = null,
): MiuixStyle = MiuixStyle {
    if (backgroundColor != null) background(backgroundColor)
    if (cornerRadius != null) {
        cornerRadius(
            topStart = cornerRadius,
            topEnd = cornerRadius,
            bottomEnd = 0.dp,
            bottomStart = 0.dp,
        )
    }
    if (insideMargin != null) {
        contentPadding(
            start = insideMargin.width,
            top = 0.dp,
            end = insideMargin.width,
            bottom = insideMargin.height,
        )
    }
    if (dragHandleColor != null) {
        part(BottomSheetDefaults.DragHandlePart) {
            contentColor(dragHandleColor.copy(alpha = 0.2f))
        }
    }
}

@Composable
private fun OverlayBottomSheetLegacyBridge(
    show: Boolean,
    title: String?,
    startAction: @Composable (() -> Unit)?,
    endAction: @Composable (() -> Unit)?,
    enableWindowDim: Boolean,
    cornerRadius: Dp,
    sheetMaxWidth: Dp,
    onDismissRequest: (() -> Unit)?,
    onDismissFinished: (() -> Unit)?,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    allowDismiss: Boolean,
    enableNestedScroll: Boolean,
    renderInRootScaffold: Boolean,
    dimColor: Color,
    motion: SheetMotion,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)?,
    legacyStyle: MiuixStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BottomSheetContentLayout(
        show = show,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            val visibleState = remember { mutableStateOf(false) }
            SideEffect { visibleState.value = visible }
            DialogLayout(
                visible = visibleState,
                enableWindowDim = false,
                enterTransition = EnterTransition.None,
                exitTransition = ExitTransition.None,
                enableAutoLargeScreen = false,
                renderInRootScaffold = renderInRootScaffold,
            ) {
                hostContent()
            }
        },
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = cornerRadius,
        insideMargin = insideMargin,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    backgroundColor: Color,
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(backgroundColor, cornerRadius, insideMargin, dragHandleColor)
    }
    OverlayBottomSheetLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    enableWindowDim: Boolean = true,
    cornerRadius: Dp,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            dragHandleColor = dragHandleColor,
        )
    }
    OverlayBottomSheetLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(insideMargin = insideMargin, dragHandleColor = dragHandleColor)
    }
    OverlayBottomSheetLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = BottomSheetDefaults.cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = OVERLAY_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(dragHandleColor) {
        legacyBottomSheetStyle(dragHandleColor = dragHandleColor)
    }
    OverlayBottomSheetLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = BottomSheetDefaults.cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = BottomSheetDefaults.insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        legacyStyle = legacyStyle,
        content = content,
    )
}

// endregion

// region OverlayCascadingListPopup

@Deprecated(message = OVERLAY_CASCADING_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayCascadingListPopup(
    show: Boolean,
    entries: List<DropdownEntry>,
    onDismissRequest: () -> Unit,
    popupModifier: Modifier = Modifier,
    onDismissFinished: (() -> Unit)? = null,
    popupPositionProvider: PopupPositionProvider = ListPopupDefaults.DropdownPositionProvider,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.End,
    enableWindowDim: Boolean = true,
    maxHeight: Dp? = null,
    minWidth: Dp = 200.dp,
    renderInRootScaffold: Boolean = true,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
) {
    val legacyDropdownStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    OverlayCascadingListPopup(
        show = show,
        entries = entries,
        onDismissRequest = onDismissRequest,
        popupModifier = popupModifier,
        onDismissFinished = onDismissFinished,
        popupPositionProvider = popupPositionProvider,
        alignment = alignment,
        enableWindowDim = enableWindowDim,
        maxHeight = maxHeight,
        minWidth = minWidth,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = OVERLAY_CASCADING_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayCascadingListPopup(
    show: Boolean,
    entries: List<DropdownEntry>,
    onDismissRequest: () -> Unit,
    surface: (@Composable (Shape) -> Modifier)?,
    popupModifier: Modifier = Modifier,
    onDismissFinished: (() -> Unit)? = null,
    popupPositionProvider: PopupPositionProvider = ListPopupDefaults.DropdownPositionProvider,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.End,
    enableWindowDim: Boolean = true,
    maxHeight: Dp? = null,
    minWidth: Dp = 200.dp,
    renderInRootScaffold: Boolean = true,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
) {
    val legacyDropdownStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    OverlayCascadingListPopup(
        show = show,
        entries = entries,
        onDismissRequest = onDismissRequest,
        surface = surface,
        popupModifier = popupModifier,
        onDismissFinished = onDismissFinished,
        popupPositionProvider = popupPositionProvider,
        alignment = alignment,
        enableWindowDim = enableWindowDim,
        maxHeight = maxHeight,
        minWidth = minWidth,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        dropdownStyle = legacyDropdownStyle,
    )
}

// endregion
