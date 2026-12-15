// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.window

// Temporary one-release compatibility overloads for legacy visual-parameter window signatures.
// Partitioned overloads necessarily place required legacy parameters after optional defaults, so
// compose:param-order-check is suppressed only in this file and stays active on all primary
// component files. Remove this file wholesale when dropping the deprecated overloads.

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import top.yukonga.miuix.kmp.layout.DialogContentLayout
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.layout.SheetMotion
import top.yukonga.miuix.kmp.overlay.legacyBottomSheetStyle
import top.yukonga.miuix.kmp.overlay.legacyDialogStyle
import top.yukonga.miuix.kmp.style.MiuixStyle

private const val WINDOW_DIALOG_DEPRECATION_MESSAGE =
    "Use the style-based WindowDialog(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val WINDOW_BOTTOM_SHEET_DEPRECATION_MESSAGE =
    "Use the style-based WindowBottomSheet(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val WINDOW_CASCADING_POPUP_DEPRECATION_MESSAGE =
    "Use the style-based WindowCascadingListPopup(..., style, dropdownStyle) overload instead. " +
        "This compatibility overload will be removed in a future release."

// region WindowDialog

@Composable
private fun WindowDialogLegacyBridge(
    show: Boolean,
    title: String?,
    summary: String?,
    enableWindowDim: Boolean,
    onDismissRequest: (() -> Unit)?,
    onDismissFinished: (() -> Unit)?,
    outsideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    maxWidth: Dp,
    largeScreen: Boolean?,
    cornerRadius: Dp?,
    motion: DialogMotion,
    legacyStyle: MiuixStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val currentOnDismissRequest = rememberUpdatedState(onDismissRequest)
    DialogContentLayout(
        show = show,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            if (visible) {
                WindowComponentHost(
                    onDismissRequest = { currentOnDismissRequest.value?.invoke() },
                    content = hostContent,
                )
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
        motion = motion,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDialog(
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
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    motion: DialogMotion = DialogMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor, summaryColor, backgroundColor, insideMargin, cornerRadius) {
        legacyDialogStyle(titleColor, summaryColor, backgroundColor, insideMargin, cornerRadius)
    }
    WindowDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDialog(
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
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    motion: DialogMotion = DialogMotion.Default,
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
    WindowDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDialog(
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
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    motion: DialogMotion = DialogMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, insideMargin, cornerRadius) {
        legacyDialogStyle(
            backgroundColor = backgroundColor,
            insideMargin = insideMargin,
            cornerRadius = cornerRadius,
        )
    }
    WindowDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDialog(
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
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    motion: DialogMotion = DialogMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin, cornerRadius) {
        legacyDialogStyle(insideMargin = insideMargin, cornerRadius = cornerRadius)
    }
    WindowDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_DIALOG_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp?,
    motion: DialogMotion = DialogMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyDialogStyle(cornerRadius = cornerRadius)
    }
    WindowDialogLegacyBridge(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

// endregion

// region WindowBottomSheet

@Composable
private fun WindowBottomSheetLegacyBridge(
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
    motion: SheetMotion,
    legacyStyle: MiuixStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val currentOnDismissRequest = rememberUpdatedState(onDismissRequest)
    BottomSheetContentLayout(
        show = show,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            if (visible) {
                WindowComponentHost(
                    onDismissRequest = {
                        if (allowDismiss) {
                            currentOnDismissRequest.value?.invoke()
                        }
                    },
                    content = hostContent,
                )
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
        motion = motion,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowBottomSheet(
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
    motion: SheetMotion = SheetMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(backgroundColor, cornerRadius, insideMargin, dragHandleColor)
    }
    WindowBottomSheetLegacyBridge(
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
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowBottomSheet(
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
    motion: SheetMotion = SheetMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            dragHandleColor = dragHandleColor,
        )
    }
    WindowBottomSheetLegacyBridge(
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
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowBottomSheet(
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
    motion: SheetMotion = SheetMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin, dragHandleColor) {
        legacyBottomSheetStyle(insideMargin = insideMargin, dragHandleColor = dragHandleColor)
    }
    WindowBottomSheetLegacyBridge(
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
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

@Deprecated(message = WINDOW_BOTTOM_SHEET_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowBottomSheet(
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
    motion: SheetMotion = SheetMotion.Default,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(dragHandleColor) {
        legacyBottomSheetStyle(dragHandleColor = dragHandleColor)
    }
    WindowBottomSheetLegacyBridge(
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
        motion = motion,
        legacyStyle = legacyStyle,
        content = content,
    )
}

// endregion

// region WindowCascadingListPopup

@Deprecated(message = WINDOW_CASCADING_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowCascadingListPopup(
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
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
) {
    val legacyDropdownStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    WindowCascadingListPopup(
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
        collapseOnSelection = collapseOnSelection,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = WINDOW_CASCADING_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowCascadingListPopup(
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
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
) {
    val legacyDropdownStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    WindowCascadingListPopup(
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
        collapseOnSelection = collapseOnSelection,
        dropdownStyle = legacyDropdownStyle,
    )
}

// endregion
