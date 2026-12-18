// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.glass

// Temporary one-release compatibility overloads for legacy glass color/margin/size signatures.
// Remove this file wholesale when dropping the deprecated overloads.

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

private const val GLASS_TEXT_FIELD_DEPRECATION =
    "Use the style-based GlassTextField(state, modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val GLASS_DROPDOWN_PREFERENCE_DEPRECATION =
    "Use the style-based GlassDropdownPreference(..., style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val GLASS_DIALOG_DEPRECATION =
    "Use the style-based GlassDialog(..., style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val GLASS_BOTTOM_SHEET_DEPRECATION =
    "Use the style-based GlassBottomSheet(..., style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val GLASS_DIALOG_BUTTON_DEPRECATION =
    "Use the style-based GlassDialogButton(..., style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val GLASS_CARD_DEPRECATION =
    "Use the style-based GlassCard(modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

// region GlassCard

@Deprecated(message = GLASS_CARD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    insideMargin: PaddingValues = GlassCardDefaults.InsideMargin,
    colors: CardColors,
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin, colors) {
        MiuixStyle {
            background(colors.color)
            contentColor(colors.contentColor)
            cornerRadius(cornerRadius)
            contentPadding(insideMargin)
        }
    }
    GlassCard(
        modifier = modifier,
        style = legacyStyle,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}

@Deprecated(message = GLASS_CARD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp,
    insideMargin: PaddingValues = GlassCardDefaults.InsideMargin,
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            contentPadding(insideMargin)
        }
    }
    GlassCard(
        modifier = modifier,
        style = legacyStyle,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}

@Deprecated(message = GLASS_CARD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues,
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(insideMargin) {
        MiuixStyle {
            contentPadding(insideMargin)
        }
    }
    GlassCard(
        modifier = modifier,
        style = legacyStyle,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}

// endregion

// region GlassTextField

private fun legacyGlassTextFieldStyle(
    colors: TextFieldColors,
    cornerRadius: Dp,
    insideMargin: DpSize,
): MiuixStyle = MiuixStyle {
    background(colors.backgroundColor)
    cornerRadius(cornerRadius)
    contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
    animate {
        border(0.dp, colors.backgroundColor)
    }
    focused {
        animate {
            borderColor(colors.borderColor)
        }
    }
    part(TextFieldDefaults.LabelPart) {
        contentColor(colors.labelColor)
    }
}

@Deprecated(message = GLASS_TEXT_FIELD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = GlassTextFieldDefaults.InsideMargin,
    colors: TextFieldColors,
    cornerRadius: Dp = GlassTextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = remember(colors.borderColor) { SolidColor(colors.borderColor) },
    outputTransformation: OutputTransformation? = null,
    scrollState: ScrollState = rememberScrollState(),
) {
    val legacyStyle = remember(colors, cornerRadius, insideMargin) {
        legacyGlassTextFieldStyle(colors, cornerRadius, insideMargin)
    }
    GlassTextField(
        state = state,
        modifier = modifier,
        style = legacyStyle,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
    )
}

@Deprecated(message = GLASS_TEXT_FIELD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = GlassTextFieldDefaults.InsideMargin,
    cornerRadius: Dp,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush? = null,
    outputTransformation: OutputTransformation? = null,
    scrollState: ScrollState = rememberScrollState(),
) {
    val legacyStyle = remember(cornerRadius, insideMargin) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
        }
    }
    GlassTextField(
        state = state,
        modifier = modifier,
        style = legacyStyle,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
    )
}

@Deprecated(message = GLASS_TEXT_FIELD_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush? = null,
    outputTransformation: OutputTransformation? = null,
    scrollState: ScrollState = rememberScrollState(),
) {
    val legacyStyle = remember(insideMargin) {
        MiuixStyle {
            contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
        }
    }
    GlassTextField(
        state = state,
        modifier = modifier,
        style = legacyStyle,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
    )
}

// endregion

// region GlassDropdownPreference

private fun legacyGlassPreferenceRowStyle(
    titleColor: BasicComponentColors? = null,
    summaryColor: BasicComponentColors? = null,
    insideMargin: PaddingValues? = null,
): MiuixStyle = MiuixStyle {
    if (insideMargin != null) {
        contentPadding(insideMargin)
    }
    if (titleColor != null) {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(titleColor.color)
            disabled {
                contentColor(titleColor.disabledColor)
            }
        }
    }
    if (summaryColor != null) {
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(summaryColor.color)
            disabled {
                contentColor(summaryColor.disabledColor)
            }
        }
    }
}

@Deprecated(message = GLASS_DROPDOWN_PREFERENCE_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor) {
        legacyGlassPreferenceRowStyle(titleColor = titleColor)
    }
    GlassDropdownPreference(
        onSelectedIndexChange = onSelectedIndexChange,
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        sizing = sizing,
        visuals = visuals,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DROPDOWN_PREFERENCE_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor) {
        legacyGlassPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor)
    }
    GlassDropdownPreference(
        onSelectedIndexChange = onSelectedIndexChange,
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        sizing = sizing,
        visuals = visuals,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DROPDOWN_PREFERENCE_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyGlassPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    GlassDropdownPreference(
        onSelectedIndexChange = onSelectedIndexChange,
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        sizing = sizing,
        visuals = visuals,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
    )
}

// endregion

// region GlassDialog

private fun legacyGlassDialogStyle(
    titleColor: Color? = null,
    summaryColor: Color? = null,
    cornerRadius: Dp? = null,
    insideMargin: DpSize? = null,
): MiuixStyle = MiuixStyle {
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

@Deprecated(message = GLASS_DIALOG_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    titleColor: Color,
    summary: String? = null,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    containerColor: Color = GlassDialogDefaults.containerColor(),
    dimColor: Color = GlassDialogDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor) {
        legacyGlassDialogStyle(titleColor = titleColor)
    }
    GlassDialog(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        largeScreen = largeScreen,
        title = title,
        summary = summary,
        maxWidth = maxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    containerColor: Color = GlassDialogDefaults.containerColor(),
    dimColor: Color = GlassDialogDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor, summaryColor) {
        legacyGlassDialogStyle(titleColor = titleColor, summaryColor = summaryColor)
    }
    GlassDialog(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        largeScreen = largeScreen,
        title = title,
        summary = summary,
        maxWidth = maxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    cornerRadius: Dp?,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    containerColor: Color = GlassDialogDefaults.containerColor(),
    dimColor: Color = GlassDialogDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor, summaryColor, cornerRadius) {
        legacyGlassDialogStyle(titleColor = titleColor, summaryColor = summaryColor, cornerRadius = cornerRadius)
    }
    GlassDialog(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        largeScreen = largeScreen,
        title = title,
        summary = summary,
        maxWidth = maxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    cornerRadius: Dp? = null,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    containerColor: Color = GlassDialogDefaults.containerColor(),
    dimColor: Color = GlassDialogDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(titleColor, summaryColor, cornerRadius, insideMargin) {
        legacyGlassDialogStyle(titleColor = titleColor, summaryColor = summaryColor, cornerRadius = cornerRadius, insideMargin = insideMargin)
    }
    GlassDialog(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        largeScreen = largeScreen,
        title = title,
        summary = summary,
        maxWidth = maxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        content = content,
        style = legacyStyle,
    )
}

// endregion

// region GlassBottomSheet

private fun legacyGlassBottomSheetStyle(
    cornerRadius: Dp? = null,
    insideMargin: DpSize? = null,
    dragHandleColor: Color? = null,
): MiuixStyle = MiuixStyle {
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

@Deprecated(message = GLASS_BOTTOM_SHEET_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    progressiveBlur: Boolean = false,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    cornerRadius: Dp,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    material: GlassMaterial = GlassBottomSheetDefaults.material(),
    stroke: EdgeStroke? = GlassBottomSheetDefaults.stroke(),
    containerColor: Color = if (backdrop != null && isRuntimeShaderSupported()) {
        MiuixTheme.colorScheme.background
    } else {
        GlassBottomSheetDefaults.containerColor()
    },
    dimColor: Color = GlassBottomSheetDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyGlassBottomSheetStyle(cornerRadius = cornerRadius)
    }
    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        progressiveBlur = progressiveBlur,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_BOTTOM_SHEET_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    progressiveBlur: Boolean = false,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize,
    material: GlassMaterial = GlassBottomSheetDefaults.material(),
    stroke: EdgeStroke? = GlassBottomSheetDefaults.stroke(),
    containerColor: Color = if (backdrop != null && isRuntimeShaderSupported()) {
        MiuixTheme.colorScheme.background
    } else {
        GlassBottomSheetDefaults.containerColor()
    },
    dimColor: Color = GlassBottomSheetDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin) {
        legacyGlassBottomSheetStyle(cornerRadius = cornerRadius, insideMargin = insideMargin)
    }
    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        progressiveBlur = progressiveBlur,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_BOTTOM_SHEET_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    progressiveBlur: Boolean = false,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = GlassBottomSheetDefaults.InsideMargin,
    dragHandleColor: Color,
    material: GlassMaterial = GlassBottomSheetDefaults.material(),
    stroke: EdgeStroke? = GlassBottomSheetDefaults.stroke(),
    containerColor: Color = if (backdrop != null && isRuntimeShaderSupported()) {
        MiuixTheme.colorScheme.background
    } else {
        GlassBottomSheetDefaults.containerColor()
    },
    dimColor: Color = GlassBottomSheetDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val legacyStyle = remember(cornerRadius, insideMargin, dragHandleColor) {
        legacyGlassBottomSheetStyle(cornerRadius = cornerRadius, insideMargin = insideMargin, dragHandleColor = dragHandleColor)
    }
    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = backdrop,
        modifier = modifier,
        enableWindowDim = enableWindowDim,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        progressiveBlur = progressiveBlur,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        material = material,
        stroke = stroke,
        containerColor = containerColor,
        dimColor = dimColor,
        onDismissFinished = onDismissFinished,
        scrollOffset = scrollOffset,
        content = content,
        style = legacyStyle,
    )
}

// endregion

// region GlassDialogButton

private fun legacyGlassDialogButtonStyle(
    cornerRadius: Dp? = null,
    minWidth: Dp? = null,
    minHeight: Dp? = null,
    colors: ButtonColors? = null,
    insideMargin: PaddingValues? = null,
): MiuixStyle = MiuixStyle {
    if (cornerRadius != null) cornerRadius(cornerRadius)
    if (minWidth != null) minWidth(minWidth)
    if (minHeight != null) minHeight(minHeight)
    if (insideMargin != null) contentPadding(insideMargin)
    if (colors != null) {
        background(colors.color)
        contentColor(colors.contentColor)
        disabled {
            background(colors.disabledColor)
            contentColor(colors.disabledContentColor)
        }
    }
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius, minWidth = minWidth)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp = GlassDialogButtonDefaults.MinWidth,
    minHeight: Dp,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius, minWidth = minWidth, minHeight = minHeight)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp = GlassDialogButtonDefaults.MinWidth,
    minHeight: Dp = GlassDialogButtonDefaults.MinHeight,
    colors: ButtonColors,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, colors) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius, minWidth = minWidth, minHeight = minHeight, colors = colors)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
    )
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp = GlassDialogButtonDefaults.MinWidth,
    minHeight: Dp = GlassDialogButtonDefaults.MinHeight,
    colors: ButtonColors = GlassDialogButtonDefaults.buttonColors(role),
    pressedColor: Color,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, colors) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius, minWidth = minWidth, minHeight = minHeight, colors = colors)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
        indication = GlassDialogButtonDefaults.indication(pressedColor),
    )
}

@Deprecated(message = GLASS_DIALOG_BUTTON_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp = GlassDialogButtonDefaults.MinWidth,
    minHeight: Dp = GlassDialogButtonDefaults.MinHeight,
    colors: ButtonColors = GlassDialogButtonDefaults.buttonColors(role),
    pressedColor: Color = GlassDialogButtonDefaults.pressedColor(),
    insideMargin: PaddingValues,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, colors, insideMargin) {
        legacyGlassDialogButtonStyle(cornerRadius = cornerRadius, minWidth = minWidth, minHeight = minHeight, colors = colors, insideMargin = insideMargin)
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        content = content,
        style = legacyStyle,
        indication = GlassDialogButtonDefaults.indication(pressedColor),
    )
}

// endregion
