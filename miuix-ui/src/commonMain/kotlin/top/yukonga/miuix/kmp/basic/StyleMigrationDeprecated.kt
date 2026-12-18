// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.basic

// Temporary one-release compatibility overloads for legacy visual-parameter signatures.
// Partitioned overloads necessarily place required legacy parameters after optional defaults, so
// compose:param-order-check is suppressed only in this file and stays active on all primary
// component files. Remove this file wholesale when dropping the deprecated overloads.

import androidx.annotation.IntRange
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

private const val BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based Button(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TEXT_BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based TextButton(text, onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val CARD_DEPRECATION_MESSAGE =
    "Use the style-based Card(modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SWITCH_DEPRECATION_MESSAGE =
    "Use the style-based Switch(checked, onCheckedChange, modifier, enabled, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val CHECKBOX_DEPRECATION_MESSAGE =
    "Use the style-based Checkbox(state, onClick, modifier, enabled, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val RADIO_BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based RadioButton(selected, onClick, modifier, enabled, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val ICON_BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based IconButton(onClick, modifier, enabled, holdDownState, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val FAB_DEPRECATION_MESSAGE =
    "Use the style-based FloatingActionButton(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SURFACE_DEPRECATION_MESSAGE =
    "Use the style-based Surface(modifier, style, content) or Surface(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TAB_ROW_DEPRECATION_MESSAGE =
    "Use the style-based TabRow(tabs, selectedTabIndex, onTabSelected, modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TAB_ROW_CONTOUR_DEPRECATION_MESSAGE =
    "Use the style-based TabRowWithContour(tabs, selectedTabIndex, onTabSelected, modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TEXT_FIELD_STYLE_DEPRECATION_MESSAGE =
    "Use the style-based TextField(state, modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val BADGE_DEPRECATION_MESSAGE =
    "Use the style-based Badge(modifier, style, content) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val DIVIDER_DEPRECATION_MESSAGE =
    "Use the style-based HorizontalDivider(modifier, style) / VerticalDivider(modifier, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SMALL_TITLE_DEPRECATION_MESSAGE =
    "Use the style-based SmallTitle(text, modifier, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val PROGRESS_INDICATOR_DEPRECATION_MESSAGE =
    "Use the style-based progress indicator overload with style = MiuixStyle { ... } instead. " +
        "This compatibility overload will be removed in a future release."

private const val SNACKBAR_DEPRECATION_MESSAGE =
    "Use the style-based Snackbar(data, modifier, style) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SLIDER_DEPRECATION_MESSAGE =
    "Use the style-based Slider / VerticalSlider / RangeSlider overload with style = MiuixStyle { ... } instead. " +
        "This compatibility overload will be removed in a future release."

private const val BASIC_COMPONENT_DEPRECATION_MESSAGE =
    "Use the style-based BasicComponent(..., style = MiuixStyle { ... }) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val BREADCRUMB_BAR_DEPRECATION_MESSAGE =
    "Use the style-based BreadcrumbBar(items, onItemClick, modifier, highlightIndex, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val FLOATING_TOOLBAR_DEPRECATION_MESSAGE =
    "Use the style-based FloatingToolbar(modifier, showDivider, outSidePadding, style, content) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SEARCH_BAR_DEPRECATION_MESSAGE =
    "Use the style-based SearchBar / InputField overload with style = MiuixStyle { ... } instead. " +
        "This compatibility overload will be removed in a future release."

private const val TOP_APP_BAR_DEPRECATION_MESSAGE =
    "Use the style-based TopAppBar / SmallTopAppBar overload with style = MiuixStyle { ... } instead. " +
        "This compatibility overload will be removed in a future release."

private const val NAVIGATION_BAR_DEPRECATION_MESSAGE =
    "Use the style-based NavigationBar / FloatingNavigationBar / NavigationBarItem / FloatingNavigationBarItem overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val NAVIGATION_RAIL_DEPRECATION_MESSAGE =
    "Use the style-based NavigationRail(..., style = MiuixStyle { ... }) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TOOLTIP_DEPRECATION_MESSAGE =
    "Use the style-based Tooltip overload with style: MiuixStyle instead. " +
        "This compatibility overload will be removed in a future release."

private const val DROPDOWN_IMPL_DEPRECATION_MESSAGE =
    "Use the style-based DropdownImpl(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val NUMBER_PICKER_DEPRECATION_MESSAGE =
    "Use the style-based NumberPicker(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val PULL_TO_REFRESH_DEPRECATION_MESSAGE =
    "Use the style-based PullToRefresh(..., style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val SCROLL_BAR_DEPRECATION_MESSAGE =
    "Use the style-based ScrollBar overload with style: MiuixStyle instead. " +
        "This compatibility overload will be removed in a future release."

// region Button & TextButton

@Deprecated(message = BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: ButtonColors,
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, colors, insideMargin) {
        MiuixStyle {
            background(colors.color)
            contentColor(colors.contentColor)
            cornerRadius(cornerRadius)
            minSize(width = minWidth, height = minHeight)
            contentPadding(insideMargin)
            disabled {
                background(colors.disabledColor)
                contentColor(colors.disabledContentColor)
            }
        }
    }
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = legacyStyle,
            interactionSource = interactionSource,
            indication = indication,
            content = content,
        )
    }
}

@Deprecated(message = BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, insideMargin) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            minSize(width = minWidth, height = minHeight)
            contentPadding(insideMargin)
        }
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    insideMargin: PaddingValues,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(minWidth, minHeight, insideMargin) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
            contentPadding(insideMargin)
        }
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp,
    minHeight: Dp = ButtonDefaults.MinHeight,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
        }
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(minHeight) {
        MiuixStyle {
            minHeight(minHeight)
        }
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = TEXT_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: TextButtonColors,
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val mappedColors = remember(colors) {
        ButtonColors(
            color = colors.color,
            disabledColor = colors.disabledColor,
            contentColor = colors.textColor,
            disabledContentColor = colors.disabledTextColor,
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = cornerRadius,
        minWidth = minWidth,
        minHeight = minHeight,
        colors = mappedColors,
        insideMargin = insideMargin,
        interactionSource = interactionSource,
        indication = indication,
    ) {
        Text(
            text = text,
            style = textStyle ?: MiuixTheme.textStyles.button,
        )
    }
}

@Deprecated(message = TEXT_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(cornerRadius, minWidth, minHeight, insideMargin) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            minSize(width = minWidth, height = minHeight)
            contentPadding(insideMargin)
        }
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        textStyle = textStyle,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TEXT_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    insideMargin: PaddingValues,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(minWidth, minHeight, insideMargin) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
            contentPadding(insideMargin)
        }
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        textStyle = textStyle,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TEXT_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp,
    minHeight: Dp = ButtonDefaults.MinHeight,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
        }
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        textStyle = textStyle,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TEXT_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(minHeight) {
        MiuixStyle {
            minHeight(minHeight)
        }
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        textStyle = textStyle,
        interactionSource = interactionSource,
        indication = indication,
    )
}

// endregion

// region Card

@Deprecated(message = CARD_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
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
    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
        Card(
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
}

@Deprecated(message = CARD_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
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
    Card(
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

@Deprecated(message = CARD_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Card(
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
    Card(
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

// region Switch, Checkbox & RadioButton

@Deprecated(message = SWITCH_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
fun SwitchColors.toMiuixStyle(): MiuixStyle = MiuixStyle {
    animate(TrackColorStyleSpring) {
        background(uncheckedTrackColor(enabled = true))
    }
    checked {
        animate(TrackColorStyleSpring) {
            background(checkedTrackColor(enabled = true))
        }
    }
    disabled {
        background(uncheckedTrackColor(enabled = false))
        checked {
            background(checkedTrackColor(enabled = false))
        }
    }
    part(SwitchDefaults.ThumbPart) {
        animate {
            background(uncheckedThumbColor(enabled = true))
        }
        checked {
            animate {
                background(checkedThumbColor(enabled = true))
            }
        }
        disabled {
            background(uncheckedThumbColor(enabled = false))
            checked {
                background(checkedThumbColor(enabled = false))
            }
        }
    }
}

@Deprecated(message = CHECKBOX_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
fun CheckboxColors.toMiuixStyle(): MiuixStyle = MiuixStyle {
    animate(CheckboxColorAnimationSpec) {
        background(uncheckedBackgroundColor(enabled = true))
        contentColor(uncheckedForegroundColor(enabled = true))
    }
    triStateToggleOn {
        animate(CheckboxColorAnimationSpec) {
            background(checkedBackgroundColor(enabled = true))
            contentColor(checkedForegroundColor(enabled = true))
        }
    }
    triStateToggleIndeterminate {
        animate(CheckboxColorAnimationSpec) {
            background(checkedBackgroundColor(enabled = true))
            contentColor(checkedForegroundColor(enabled = true))
        }
    }
    disabled {
        background(uncheckedBackgroundColor(enabled = false))
        contentColor(uncheckedForegroundColor(enabled = false))
        triStateToggleOn {
            background(checkedBackgroundColor(enabled = false))
            contentColor(checkedForegroundColor(enabled = false))
        }
        triStateToggleIndeterminate {
            background(checkedBackgroundColor(enabled = false))
            contentColor(checkedForegroundColor(enabled = false))
        }
    }
}

@Deprecated(message = RADIO_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
fun RadioButtonColors.toMiuixStyle(): MiuixStyle = MiuixStyle {
    contentColor(color(enabled = true))
    disabled {
        contentColor(color(enabled = false))
    }
}

@Deprecated(message = SWITCH_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    colors: SwitchColors,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(colors) { colors.toMiuixStyle() }
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
    )
}

@Deprecated(message = CHECKBOX_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: CheckboxColors,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(colors) { colors.toMiuixStyle() }
    Checkbox(
        state = state,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
    )
}

@Deprecated(message = RADIO_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: RadioButtonColors,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(colors) { colors.toMiuixStyle() }
    RadioButton(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
    )
}

// endregion

// region IconButton & FloatingActionButton

@Deprecated(message = ICON_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    backgroundColor: Color,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        MiuixStyle {
            background(if (backgroundColor.isSpecified) backgroundColor else Color.Transparent)
            cornerRadius(cornerRadius)
            minSize(width = minWidth, height = minHeight)
        }
    }
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        holdDownState = holdDownState,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    cornerRadius: Dp,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            minSize(width = minWidth, height = minHeight)
        }
    }
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        holdDownState = holdDownState,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    minHeight: Dp,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
        }
    }
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        holdDownState = holdDownState,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_BUTTON_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        MiuixStyle {
            minWidth(minWidth)
        }
    }
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        holdDownState = holdDownState,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape,
    containerColor: Color = MiuixTheme.colorScheme.primary,
    shadowElevation: Dp = FloatingActionButtonDefaults.ShadowElevation,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .semantics { role = Role.Button },
        shape = shape,
        color = containerColor,
        contentColor = MiuixTheme.colorScheme.onPrimary,
        shadowElevation = shadowElevation,
    ) {
        Box(
            modifier = Modifier.defaultMinSize(
                minWidth = minWidth,
                minHeight = minHeight,
            ),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    shadowElevation: Dp = FloatingActionButtonDefaults.ShadowElevation,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(containerColor, shadowElevation, minWidth, minHeight) {
        MiuixStyle {
            background(containerColor)
            minSize(width = minWidth, height = minHeight)
            dropShadow(fabShadow(shadowElevation))
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shadowElevation: Dp,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation, minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
            dropShadow(fabShadow(shadowElevation))
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight) {
        MiuixStyle {
            minHeight(minHeight)
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

// endregion

// region Surface

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    LegacySurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = shadowElevation,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    color: Color,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, contentColor, border, shadowElevation) {
        MiuixStyle {
            background(color)
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    contentColor: Color,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor, border, shadowElevation) {
        MiuixStyle {
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    border: BorderStroke?,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(border, shadowElevation) {
        MiuixStyle {
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shadowElevation: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        MiuixStyle {
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    LegacyClickableSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = shadowElevation,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, contentColor, border, shadowElevation) {
        MiuixStyle {
            background(color)
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = legacyStyle,
            interactionSource = interactionSource,
            indication = indication,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor, border, shadowElevation) {
        MiuixStyle {
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = legacyStyle,
            interactionSource = interactionSource,
            indication = indication,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    border: BorderStroke?,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(border, shadowElevation) {
        MiuixStyle {
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shadowElevation: Dp,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        MiuixStyle {
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Composable
private fun LegacySurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    content: @Composable () -> Unit,
) {
    val shadowElevationPx = with(LocalDensity.current) { shadowElevation.toPx() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .semantics(mergeDescendants = false) { isTraversalGroup = true }
                .surface(
                    shape = shape,
                    backgroundColor = color,
                    border = border,
                    shadowElevation = shadowElevationPx,
                ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Composable
private fun LegacyClickableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    content: @Composable () -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val shadowElevationPx = with(LocalDensity.current) { shadowElevation.toPx() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .surface(
                    shape = shape,
                    backgroundColor = color,
                    border = border,
                    shadowElevation = shadowElevationPx,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = onClick,
                ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Stable
private fun Modifier.surface(
    shape: Shape,
    backgroundColor: Color,
    border: BorderStroke?,
    shadowElevation: Float,
) = this.then(
    if (shadowElevation > 0f) {
        Modifier.graphicsLayer(
            shadowElevation = shadowElevation,
            shape = shape,
            clip = false,
        )
    } else {
        Modifier
    },
)
    .then(if (border != null) Modifier.border(border, shape) else Modifier)
    .clip(shape)
    .background(color = backgroundColor)

private fun surfaceShadow(elevation: Dp): Shadow = Shadow(
    radius = elevation * 2f,
    color = Color.Black.copy(alpha = 0.2f),
    offset = DpOffset(0.dp, elevation * 0.25f),
)

// endregion

// region TabRow & TabRowWithContour

@Deprecated(message = TAB_ROW_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors,
    minWidth: Dp = TabRowDefaults.TabRowMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowMaxWidth,
    height: Dp = TabRowDefaults.TabRowHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowCornerRadius,
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(colors, height, cornerRadius) {
        MiuixStyle {
            height(height)
            background(colors.backgroundColor(false))
            part(TabRowDefaults.IndicatorPart) {
                background(colors.backgroundColor(true))
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
                contentColor(colors.contentColor(false))
                selected {
                    contentColor(colors.contentColor(true))
                }
            }
        }
    }
    TabRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TAB_ROW_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = TabRowDefaults.TabRowMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowMaxWidth,
    height: Dp,
    cornerRadius: Dp = TabRowDefaults.TabRowCornerRadius,
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(height, cornerRadius) {
        MiuixStyle {
            height(height)
            part(TabRowDefaults.IndicatorPart) {
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
            }
        }
    }
    TabRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TAB_ROW_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = TabRowDefaults.TabRowMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowMaxWidth,
    cornerRadius: Dp,
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(cornerRadius) {
        MiuixStyle {
            part(TabRowDefaults.IndicatorPart) {
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
            }
        }
    }
    TabRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TAB_ROW_CONTOUR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors,
    minWidth: Dp = TabRowDefaults.TabRowWithContourMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowWithContourMaxWidth,
    height: Dp = TabRowDefaults.TabRowWithContourHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowWithContourCornerRadius,
    itemSpacing: Dp = 5.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(colors, height, cornerRadius) {
        MiuixStyle {
            height(height)
            background(colors.backgroundColor(false))
            cornerRadius(cornerRadius + ContourPadding)
            part(TabRowDefaults.IndicatorPart) {
                background(colors.backgroundColor(true))
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
                contentColor(colors.contentColor(false))
                selected {
                    contentColor(colors.contentColor(true))
                }
            }
        }
    }
    TabRowWithContour(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TAB_ROW_CONTOUR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = TabRowDefaults.TabRowWithContourMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowWithContourMaxWidth,
    height: Dp,
    cornerRadius: Dp = TabRowDefaults.TabRowWithContourCornerRadius,
    itemSpacing: Dp = 5.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(height, cornerRadius) {
        MiuixStyle {
            height(height)
            cornerRadius(cornerRadius + ContourPadding)
            part(TabRowDefaults.IndicatorPart) {
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
            }
        }
    }
    TabRowWithContour(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = TAB_ROW_CONTOUR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = TabRowDefaults.TabRowWithContourMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowWithContourMaxWidth,
    cornerRadius: Dp,
    itemSpacing: Dp = 5.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val legacyStyle = remember(cornerRadius) {
        MiuixStyle {
            cornerRadius(cornerRadius + ContourPadding)
            part(TabRowDefaults.IndicatorPart) {
                cornerRadius(cornerRadius)
            }
            part(TabRowDefaults.TabPart) {
                cornerRadius(cornerRadius)
            }
        }
    }
    TabRowWithContour(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = legacyStyle,
        minWidth = minWidth,
        maxWidth = maxWidth,
        itemSpacing = itemSpacing,
        contentAlignment = contentAlignment,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

// endregion

// region TextField

@Deprecated(message = TEXT_FIELD_STYLE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors,
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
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
        legacyTextFieldStyle(colors, cornerRadius, insideMargin)
    }
    TextField(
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

@Deprecated(message = TEXT_FIELD_STYLE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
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
    TextField(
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

@Deprecated(message = TEXT_FIELD_STYLE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TextField(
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
    TextField(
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

// region Badge, Divider & SmallTitle

@Deprecated(message = BADGE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color = BadgeDefaults.contentColor,
    content: @Composable (RowScope.() -> Unit)? = null,
) {
    val legacyStyle = remember(containerColor, contentColor) {
        MiuixStyle {
            background(containerColor)
            contentColor(contentColor)
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Badge(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = BADGE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    contentColor: Color,
    content: @Composable (RowScope.() -> Unit)? = null,
) {
    val legacyStyle = remember(contentColor) {
        MiuixStyle {
            contentColor(contentColor)
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Badge(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = DIVIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp,
    color: Color = DividerDefaults.DividerColor,
) {
    val legacyStyle = remember(thickness, color) {
        MiuixStyle {
            height(if (thickness == Dp.Hairline) (1f / density).dp else thickness)
            background(color)
        }
    }
    HorizontalDivider(modifier = modifier, style = legacyStyle)
}

@Deprecated(message = DIVIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    HorizontalDivider(modifier = modifier, style = legacyStyle)
}

@Deprecated(message = DIVIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun VerticalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp,
    color: Color = DividerDefaults.DividerColor,
) {
    val legacyStyle = remember(thickness, color) {
        MiuixStyle {
            width(if (thickness == Dp.Hairline) (1f / density).dp else thickness)
            background(color)
        }
    }
    VerticalDivider(modifier = modifier, style = legacyStyle)
}

@Deprecated(message = DIVIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun VerticalDivider(
    modifier: Modifier = Modifier,
    color: Color,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    VerticalDivider(modifier = modifier, style = legacyStyle)
}

@Deprecated(message = SMALL_TITLE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SmallTitle(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color,
    insideMargin: PaddingValues = SmallTitleDefaults.InsideMargin,
) {
    val legacyStyle = remember(textColor, insideMargin) {
        MiuixStyle {
            contentColor(textColor)
            contentPadding(insideMargin)
        }
    }
    SmallTitle(text = text, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = SMALL_TITLE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SmallTitle(
    text: String,
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues,
) {
    val legacyStyle = remember(insideMargin) {
        MiuixStyle {
            contentPadding(insideMargin)
        }
    }
    SmallTitle(text = text, modifier = modifier, style = legacyStyle)
}

// endregion

// region ProgressIndicator

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors,
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    val legacyStyle = remember(colors, height) {
        MiuixStyle {
            height(height)
            background(colors.backgroundColor())
            contentColor(colors.foregroundColor(true))
        }
    }
    LinearProgressIndicator(progress = progress, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp,
) {
    val legacyStyle = remember(height) {
        MiuixStyle {
            height(height)
        }
    }
    LinearProgressIndicator(progress = progress, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors,
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    val legacyStyle = remember(colors, height) {
        MiuixStyle {
            height(height)
            background(colors.backgroundColor())
            contentColor(colors.foregroundColor(true))
        }
    }
    LinearProgressIndicator(modifier = modifier, progress = progress, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    height: Dp,
) {
    val legacyStyle = remember(height) {
        MiuixStyle {
            height(height)
        }
    }
    LinearProgressIndicator(modifier = modifier, progress = progress, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val legacyStyle = remember(colors, strokeWidth, size) {
        MiuixStyle {
            size(size)
            borderWidth(strokeWidth)
            background(colors.backgroundColor())
            contentColor(colors.foregroundColor(true))
        }
    }
    CircularProgressIndicator(progress = progress, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val legacyStyle = remember(strokeWidth, size) {
        MiuixStyle {
            size(size)
            borderWidth(strokeWidth)
        }
    }
    CircularProgressIndicator(progress = progress, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    size: Dp,
) {
    val legacyStyle = remember(size) {
        MiuixStyle {
            size(size)
        }
    }
    CircularProgressIndicator(progress = progress, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val legacyStyle = remember(colors, strokeWidth, size) {
        MiuixStyle {
            size(size)
            borderWidth(strokeWidth)
            background(colors.backgroundColor())
            contentColor(colors.foregroundColor(true))
        }
    }
    CircularProgressIndicator(modifier = modifier, progress = progress, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    strokeWidth: Dp,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val legacyStyle = remember(strokeWidth, size) {
        MiuixStyle {
            size(size)
            borderWidth(strokeWidth)
        }
    }
    CircularProgressIndicator(modifier = modifier, progress = progress, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    size: Dp,
) {
    val legacyStyle = remember(size) {
        MiuixStyle {
            size(size)
        }
    }
    CircularProgressIndicator(modifier = modifier, progress = progress, style = legacyStyle)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color,
    size: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorSize,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorStrokeWidth,
    orbitingDotSize: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize,
) {
    val legacyStyle = remember(color, size, strokeWidth) {
        MiuixStyle {
            size(size)
            contentColor(color)
            borderWidth(strokeWidth)
        }
    }
    InfiniteProgressIndicator(modifier = modifier, style = legacyStyle, orbitingDotSize = orbitingDotSize)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorStrokeWidth,
    orbitingDotSize: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize,
) {
    val legacyStyle = remember(size, strokeWidth) {
        MiuixStyle {
            size(size)
            borderWidth(strokeWidth)
        }
    }
    InfiniteProgressIndicator(modifier = modifier, style = legacyStyle, orbitingDotSize = orbitingDotSize)
}

@Deprecated(message = PROGRESS_INDICATOR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    strokeWidth: Dp,
    orbitingDotSize: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize,
) {
    val legacyStyle = remember(strokeWidth) {
        MiuixStyle {
            borderWidth(strokeWidth)
        }
    }
    InfiniteProgressIndicator(modifier = modifier, style = legacyStyle, orbitingDotSize = orbitingDotSize)
}

// endregion

// region Snackbar

@Deprecated(message = SNACKBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Snackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SnackbarDefaults.CornerRadius,
    colors: SnackbarColors,
    insideMargin: PaddingValues = SnackbarDefaults.InsideMargin,
) {
    val legacyStyle = remember(cornerRadius, colors, insideMargin) {
        MiuixStyle {
            background(colors.containerColor)
            contentColor(colors.contentColor)
            cornerRadius(cornerRadius)
            contentPadding(insideMargin)
            part(SnackbarDefaults.ActionPart) {
                background(colors.actionContainerColor)
                contentColor(colors.actionContentColor)
            }
            part(SnackbarDefaults.DismissActionPart) {
                contentColor(colors.dismissActionContentColor)
            }
        }
    }
    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
        Snackbar(data = data, modifier = modifier, style = legacyStyle)
    }
}

@Deprecated(message = SNACKBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Snackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    cornerRadius: Dp,
    insideMargin: PaddingValues = SnackbarDefaults.InsideMargin,
) {
    val legacyStyle = remember(cornerRadius, insideMargin) {
        MiuixStyle {
            cornerRadius(cornerRadius)
            contentPadding(insideMargin)
        }
    }
    Snackbar(data = data, modifier = modifier, style = legacyStyle)
}

@Deprecated(message = SNACKBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Snackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues,
) {
    val legacyStyle = remember(insideMargin) {
        MiuixStyle {
            contentPadding(insideMargin)
        }
    }
    Snackbar(data = data, modifier = modifier, style = legacyStyle)
}

// endregion

// region Slider, VerticalSlider & RangeSlider

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
fun SliderColors.toMiuixStyle(): MiuixStyle = legacySliderColorsStyle(this)

private fun legacySliderColorsStyle(colors: SliderColors): MiuixStyle = MiuixStyle {
    background(colors.backgroundColor(enabled = true))
    contentColor(colors.foregroundColor(enabled = true))
    disabled {
        background(colors.backgroundColor(enabled = false))
        contentColor(colors.foregroundColor(enabled = false))
    }
    part(SliderDefaults.ThumbPart) {
        background(colors.thumbColor(enabled = true))
        disabled {
            background(colors.thumbColor(enabled = false))
        }
    }
    part(SliderDefaults.KeyPointPart) {
        background(colors.keyPointColor(enabled = true))
        contentColor(colors.keyPointForegroundColor(enabled = true))
        disabled {
            background(colors.keyPointColor(enabled = false))
            contentColor(colors.keyPointForegroundColor(enabled = false))
        }
    }
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    height: Dp = SliderDefaults.MinHeight,
    colors: SliderColors,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(height, colors) {
        MiuixStyle {
            height(height)
        } then legacySliderColorsStyle(colors)
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        style = legacyStyle,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    height: Dp,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(height) {
        MiuixStyle {
            height(height)
        }
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        style = legacyStyle,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun VerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    width: Dp = SliderDefaults.MinHeight,
    colors: SliderColors,
    effect: Boolean = false,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(width, colors) {
        MiuixStyle {
            width(width)
        } then legacySliderColorsStyle(colors)
    }
    VerticalSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        style = legacyStyle,
        effect = effect,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun VerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    width: Dp,
    effect: Boolean = false,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(width) {
        MiuixStyle {
            width(width)
        }
    }
    VerticalSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        style = legacyStyle,
        effect = effect,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    height: Dp = SliderDefaults.MinHeight,
    colors: SliderColors,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(height, colors) {
        MiuixStyle {
            height(height)
        } then legacySliderColorsStyle(colors)
    }
    RangeSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        style = legacyStyle,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

@Deprecated(message = SLIDER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    height: Dp,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val legacyStyle = remember(height) {
        MiuixStyle {
            height(height)
        }
    }
    RangeSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        style = legacyStyle,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
    )
}

// endregion

// region BasicComponent

private fun legacyBasicComponentStyle(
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

@Deprecated(message = BASIC_COMPONENT_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyBasicComponentStyle(
            titleColor = titleColor,
            summaryColor = summaryColor,
            insideMargin = insideMargin,
        )
    }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
    )
}

@Deprecated(message = BASIC_COMPONENT_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyBasicComponentStyle(
            summaryColor = summaryColor,
            insideMargin = insideMargin,
        )
    }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
    )
}

@Deprecated(message = BASIC_COMPONENT_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyBasicComponentStyle(insideMargin = insideMargin)
    }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
    )
}

@Deprecated(message = BASIC_COMPONENT_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(insideMargin) {
        legacyBasicComponentStyle(insideMargin = insideMargin)
    }
    BasicComponent(
        modifier = modifier,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        content = content,
    )
}

// endregion

// region BreadcrumbBar

private fun legacyBreadcrumbBarStyle(
    colors: BreadcrumbBarColors? = null,
    insideMargin: PaddingValues? = null,
): MiuixStyle = MiuixStyle {
    if (insideMargin != null) {
        contentPadding(insideMargin)
    }
    if (colors != null) {
        part(BreadcrumbBarDefaults.ItemPart) {
            background(colors.backgroundColor)
            contentColor(colors.color)
            selected {
                background(colors.highlightBackgroundColor)
                contentColor(colors.highlightColor)
            }
            disabled {
                background(colors.disabledBackgroundColor)
                contentColor(colors.disabledColor)
            }
        }
        part(BreadcrumbBarDefaults.SeparatorPart) {
            contentColor(colors.separatorColor)
            disabled {
                contentColor(colors.disabledColor)
            }
        }
    }
}

@Deprecated(message = BREADCRUMB_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BreadcrumbBar(
    items: List<BreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightIndex: Int = items.lastIndex,
    enabled: Boolean = true,
    colors: BreadcrumbBarColors,
    insideMargin: PaddingValues? = null,
    itemMaxWidth: Dp = BreadcrumbBarDefaults.ItemMaxWidth,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(colors, insideMargin) {
        legacyBreadcrumbBarStyle(colors = colors, insideMargin = insideMargin)
    }
    BreadcrumbBar(
        items = items,
        onItemClick = onItemClick,
        modifier = modifier,
        highlightIndex = highlightIndex,
        enabled = enabled,
        style = legacyStyle,
        itemMaxWidth = itemMaxWidth,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

@Deprecated(message = BREADCRUMB_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun BreadcrumbBar(
    items: List<BreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightIndex: Int = items.lastIndex,
    enabled: Boolean = true,
    insideMargin: PaddingValues,
    itemMaxWidth: Dp = BreadcrumbBarDefaults.ItemMaxWidth,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val legacyStyle = remember(insideMargin) {
        legacyBreadcrumbBarStyle(insideMargin = insideMargin)
    }
    BreadcrumbBar(
        items = items,
        onItemClick = onItemClick,
        modifier = modifier,
        highlightIndex = highlightIndex,
        enabled = enabled,
        style = legacyStyle,
        itemMaxWidth = itemMaxWidth,
        listState = listState,
        interactionSource = interactionSource,
        indication = indication,
    )
}

// endregion

// region FloatingToolbar

private fun legacyFloatingToolbarStyle(
    color: Color = Color.Unspecified,
    cornerRadius: Dp = Dp.Unspecified,
    shadowElevation: Dp = Dp.Unspecified,
): MiuixStyle = MiuixStyle {
    if (color.isSpecified) {
        background(color)
    }
    if (cornerRadius != Dp.Unspecified) {
        cornerRadius(cornerRadius)
    }
    if (shadowElevation != Dp.Unspecified && shadowElevation <= 0.dp) {
        dropShadow()
    }
}

@Deprecated(message = FLOATING_TOOLBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingToolbar(
    modifier: Modifier = Modifier,
    color: Color,
    cornerRadius: Dp = Dp.Unspecified,
    outSidePadding: PaddingValues = FloatingToolbarDefaults.OutSidePadding,
    shadowElevation: Dp = Dp.Unspecified,
    showDivider: Boolean = false,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, cornerRadius, shadowElevation) {
        legacyFloatingToolbarStyle(
            color = color,
            cornerRadius = cornerRadius,
            shadowElevation = shadowElevation,
        )
    }
    FloatingToolbar(
        modifier = modifier,
        showDivider = showDivider,
        outSidePadding = outSidePadding,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FLOATING_TOOLBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingToolbar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp,
    outSidePadding: PaddingValues = FloatingToolbarDefaults.OutSidePadding,
    shadowElevation: Dp = Dp.Unspecified,
    showDivider: Boolean = false,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, shadowElevation) {
        legacyFloatingToolbarStyle(
            cornerRadius = cornerRadius,
            shadowElevation = shadowElevation,
        )
    }
    FloatingToolbar(
        modifier = modifier,
        showDivider = showDivider,
        outSidePadding = outSidePadding,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FLOATING_TOOLBAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingToolbar(
    modifier: Modifier = Modifier,
    outSidePadding: PaddingValues = FloatingToolbarDefaults.OutSidePadding,
    shadowElevation: Dp,
    showDivider: Boolean = false,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        legacyFloatingToolbarStyle(shadowElevation = shadowElevation)
    }
    FloatingToolbar(
        modifier = modifier,
        showDivider = showDivider,
        outSidePadding = outSidePadding,
        style = legacyStyle,
        content = content,
    )
}

// endregion

// region SearchBar & InputField

@Deprecated(message = SEARCH_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize,
    expanded: Boolean = false,
    outsideEndAction: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(insideMargin) {
        MiuixStyle {
            contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
        }
    }
    SearchBar(
        inputField = inputField,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
        expanded = expanded,
        style = legacyStyle,
        outsideEndAction = outsideEndAction,
        content = content,
    )
}

@Deprecated(message = SEARCH_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun InputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    enabled: Boolean = true,
    textStyle: TextStyle? = null,
    color: Color,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = onSearch,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
        label = label,
        enabled = enabled,
        textStyle = textStyle,
        style = legacyStyle,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        interactionSource = interactionSource,
    )
}

// endregion

// region TopAppBar & SmallTopAppBar

private fun legacyTopAppBarStyle(
    color: Color = Color.Unspecified,
    titleColor: Color = Color.Unspecified,
    largeTitleColor: Color = Color.Unspecified,
    subtitleColor: Color = Color.Unspecified,
): MiuixStyle = MiuixStyle {
    if (color.isSpecified) {
        background(color)
    }
    if (titleColor.isSpecified) {
        contentColor(titleColor)
    }
    if (largeTitleColor.isSpecified) {
        part(TopAppBarDefaults.LargeTitlePart) {
            contentColor(largeTitleColor)
        }
    }
    if (subtitleColor.isSpecified) {
        part(TopAppBarDefaults.SubtitlePart) {
            contentColor(subtitleColor)
        }
    }
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    color: Color,
    titleColor: Color = Color.Unspecified,
    largeTitle: String = title,
    largeTitleColor: Color = Color.Unspecified,
    subtitle: String = "",
    subtitleColor: Color = Color.Unspecified,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(color, titleColor, largeTitleColor, subtitleColor) {
        legacyTopAppBarStyle(
            color = color,
            titleColor = titleColor,
            largeTitleColor = largeTitleColor,
            subtitleColor = subtitleColor,
        )
    }
    TopAppBar(
        title = title,
        modifier = modifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    titleColor: Color,
    largeTitle: String = title,
    largeTitleColor: Color = Color.Unspecified,
    subtitle: String = "",
    subtitleColor: Color = Color.Unspecified,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(titleColor, largeTitleColor, subtitleColor) {
        legacyTopAppBarStyle(
            titleColor = titleColor,
            largeTitleColor = largeTitleColor,
            subtitleColor = subtitleColor,
        )
    }
    TopAppBar(
        title = title,
        modifier = modifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    largeTitle: String = title,
    largeTitleColor: Color,
    subtitle: String = "",
    subtitleColor: Color = Color.Unspecified,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(largeTitleColor, subtitleColor) {
        legacyTopAppBarStyle(
            largeTitleColor = largeTitleColor,
            subtitleColor = subtitleColor,
        )
    }
    TopAppBar(
        title = title,
        modifier = modifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    largeTitle: String = title,
    subtitle: String = "",
    subtitleColor: Color,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(subtitleColor) {
        legacyTopAppBarStyle(subtitleColor = subtitleColor)
    }
    TopAppBar(
        title = title,
        modifier = modifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color,
    titleColor: Color = Color.Unspecified,
    subtitle: String = "",
    subtitleColor: Color = Color.Unspecified,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(color, titleColor, subtitleColor) {
        legacyTopAppBarStyle(
            color = color,
            titleColor = titleColor,
            subtitleColor = subtitleColor,
        )
    }
    SmallTopAppBar(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: Color,
    subtitle: String = "",
    subtitleColor: Color = Color.Unspecified,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(titleColor, subtitleColor) {
        legacyTopAppBarStyle(
            titleColor = titleColor,
            subtitleColor = subtitleColor,
        )
    }
    SmallTopAppBar(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

@Deprecated(message = TOP_APP_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun SmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    subtitleColor: Color,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp = TopAppBarDefaults.TitlePadding,
    navigationIconPadding: Dp = TopAppBarDefaults.NavigationIconPadding,
    actionIconPadding: Dp = TopAppBarDefaults.ActionIconPadding,
    centerObstructionStart: Dp = Dp.Unspecified,
    bottomContent: @Composable () -> Unit = {},
) {
    val legacyStyle = remember(subtitleColor) {
        legacyTopAppBarStyle(subtitleColor = subtitleColor)
    }
    SmallTopAppBar(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        titlePadding = titlePadding,
        navigationIconPadding = navigationIconPadding,
        actionIconPadding = actionIconPadding,
        centerObstructionStart = centerObstructionStart,
        bottomContent = bottomContent,
    )
}

// endregion

// region NavigationBar & FloatingNavigationBar

private fun legacyNavigationBarItemStyle(colors: NavigationBarItemColors): MiuixStyle = MiuixStyle {
    contentColor(colors.contentColor(selected = false, isPressed = false))
    pressed {
        contentColor(colors.contentColor(selected = false, isPressed = true))
    }
    selected {
        contentColor(colors.contentColor(selected = true, isPressed = false))
        pressed {
            contentColor(colors.contentColor(selected = true, isPressed = true))
        }
    }
}

private fun legacyFloatingNavigationBarStyle(
    color: Color = Color.Unspecified,
    cornerRadius: Dp = Dp.Unspecified,
    shadowElevation: Dp = Dp.Unspecified,
): MiuixStyle = MiuixStyle {
    if (color.isSpecified) {
        background(color)
    }
    if (cornerRadius != Dp.Unspecified) {
        cornerRadius(cornerRadius)
    }
    if (shadowElevation != Dp.Unspecified && shadowElevation <= 0.dp) {
        dropShadow()
    }
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun NavigationBar(
    modifier: Modifier = Modifier,
    color: Color,
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    mode: NavigationBarDisplayMode = NavigationBarDisplayMode.IconAndText,
    content: @Composable RowScope.() -> Unit,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    NavigationBar(
        modifier = modifier,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        mode = mode,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun RowScope.NavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationBarItemColors,
    badge: (@Composable () -> Unit)? = null,
) {
    val legacyStyle = remember(colors) { legacyNavigationBarItemStyle(colors) }
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = label,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        badge = badge,
    )
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    color: Color,
    cornerRadius: Dp = Dp.Unspecified,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    shadowElevation: Dp = Dp.Unspecified,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, cornerRadius, shadowElevation) {
        legacyFloatingNavigationBarStyle(
            color = color,
            cornerRadius = cornerRadius,
            shadowElevation = shadowElevation,
        )
    }
    FloatingNavigationBar(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        horizontalOutSidePadding = horizontalOutSidePadding,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    shadowElevation: Dp = Dp.Unspecified,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, shadowElevation) {
        legacyFloatingNavigationBarStyle(
            cornerRadius = cornerRadius,
            shadowElevation = shadowElevation,
        )
    }
    FloatingNavigationBar(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        horizontalOutSidePadding = horizontalOutSidePadding,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    shadowElevation: Dp,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        legacyFloatingNavigationBarStyle(shadowElevation = shadowElevation)
    }
    FloatingNavigationBar(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        horizontalOutSidePadding = horizontalOutSidePadding,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = NAVIGATION_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationBarItemColors,
    badge: (@Composable () -> Unit)? = null,
) {
    val legacyStyle = remember(colors) { legacyNavigationBarItemStyle(colors) }
    FloatingNavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = label,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        badge = badge,
    )
}

// endregion

// region NavigationRail

@Deprecated(message = NAVIGATION_RAIL_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    header: @Composable (ColumnScope.() -> Unit)? = null,
    color: Color,
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    NavigationRail(
        modifier = modifier,
        expanded = expanded,
        header = header,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        minWidth = minWidth,
        expandedWidth = expandedWidth,
        scrollState = scrollState,
        content = content,
    )
}

@Deprecated(message = NAVIGATION_RAIL_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun NavigationRail(
    state: NavigationRailState,
    modifier: Modifier = Modifier,
    header: @Composable (ColumnScope.() -> Unit)? = null,
    color: Color,
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    expandContentDescription: String = NavigationRailDefaults.ExpandContentDescription,
    collapseContentDescription: String = NavigationRailDefaults.CollapseContentDescription,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val legacyStyle = remember(color) {
        MiuixStyle {
            background(color)
        }
    }
    NavigationRail(
        state = state,
        modifier = modifier,
        header = header,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        style = legacyStyle,
        minWidth = minWidth,
        expandedWidth = expandedWidth,
        expandContentDescription = expandContentDescription,
        collapseContentDescription = collapseContentDescription,
        scrollState = scrollState,
        content = content,
    )
}

// endregion

// region Tooltip

private fun legacyPlainTooltipStyle(
    cornerRadius: Dp? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    insideMargin: PaddingValues? = null,
): MiuixStyle = MiuixStyle {
    if (cornerRadius != null) cornerRadius(cornerRadius)
    if (containerColor != null) background(containerColor)
    if (contentColor != null) contentColor(contentColor)
    if (insideMargin != null) contentPadding(insideMargin)
}

private fun legacyRichTooltipStyle(
    cornerRadius: Dp? = null,
    colors: RichTooltipColors? = null,
    insideMargin: PaddingValues? = null,
): MiuixStyle = MiuixStyle {
    if (cornerRadius != null) cornerRadius(cornerRadius)
    if (insideMargin != null) contentPadding(insideMargin)
    if (colors != null) {
        background(colors.containerColor)
        contentColor(colors.contentColor)
        part(TooltipDefaults.TitlePart) {
            contentColor(colors.titleContentColor)
        }
        part(TooltipDefaults.ActionPart) {
            contentColor(colors.actionContentColor)
        }
    }
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    cornerRadius: Dp,
    containerColor: Color = TooltipDefaults.plainTooltipContainerColor,
    contentColor: Color = TooltipDefaults.plainTooltipContentColor,
    insideMargin: PaddingValues = TooltipDefaults.PlainTooltipInsideMargin,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, containerColor, contentColor, insideMargin) {
        legacyPlainTooltipStyle(cornerRadius, containerColor, contentColor, insideMargin)
    }
    PlainTooltip(
        modifier = modifier,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    containerColor: Color,
    contentColor: Color = TooltipDefaults.plainTooltipContentColor,
    insideMargin: PaddingValues = TooltipDefaults.PlainTooltipInsideMargin,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(containerColor, contentColor, insideMargin) {
        legacyPlainTooltipStyle(containerColor = containerColor, contentColor = contentColor, insideMargin = insideMargin)
    }
    PlainTooltip(
        modifier = modifier,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    contentColor: Color,
    insideMargin: PaddingValues = TooltipDefaults.PlainTooltipInsideMargin,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor, insideMargin) {
        legacyPlainTooltipStyle(contentColor = contentColor, insideMargin = insideMargin)
    }
    PlainTooltip(
        modifier = modifier,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    insideMargin: PaddingValues,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPlainTooltipStyle(insideMargin = insideMargin)
    }
    PlainTooltip(
        modifier = modifier,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    cornerRadius: Dp,
    colors: RichTooltipColors = TooltipDefaults.richTooltipColors(),
    insideMargin: PaddingValues = TooltipDefaults.RichTooltipInsideMargin,
    text: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, colors, insideMargin) {
        legacyRichTooltipStyle(cornerRadius, colors, insideMargin)
    }
    RichTooltip(
        modifier = modifier,
        title = title,
        action = action,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        text = text,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    colors: RichTooltipColors,
    insideMargin: PaddingValues = TooltipDefaults.RichTooltipInsideMargin,
    text: @Composable () -> Unit,
) {
    val legacyStyle = remember(colors, insideMargin) {
        legacyRichTooltipStyle(colors = colors, insideMargin = insideMargin)
    }
    RichTooltip(
        modifier = modifier,
        title = title,
        action = action,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        text = text,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    insideMargin: PaddingValues,
    text: @Composable () -> Unit,
) {
    val legacyStyle = remember(insideMargin) {
        legacyRichTooltipStyle(insideMargin = insideMargin)
    }
    RichTooltip(
        modifier = modifier,
        title = title,
        action = action,
        caretShape = caretShape,
        maxWidth = maxWidth,
        style = legacyStyle,
        text = text,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = false),
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    containerColor: Color,
    contentColor: Color = TooltipDefaults.plainTooltipContentColor,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(containerColor, contentColor) {
        legacyPlainTooltipStyle(containerColor = containerColor, contentColor = contentColor)
    }
    TooltipBox(
        text = text,
        modifier = modifier,
        state = state,
        enabled = enabled,
        positioning = positioning,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun TooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = false),
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor) {
        legacyPlainTooltipStyle(contentColor = contentColor)
    }
    TooltipBox(
        text = text,
        modifier = modifier,
        state = state,
        enabled = enabled,
        positioning = positioning,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = TOOLTIP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun RichTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = true),
    title: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    colors: RichTooltipColors,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(colors) {
        legacyRichTooltipStyle(colors = colors)
    }
    RichTooltipBox(
        text = text,
        modifier = modifier,
        state = state,
        title = title,
        actionText = actionText,
        onActionClick = onActionClick,
        enabled = enabled,
        positioning = positioning,
        style = legacyStyle,
        content = content,
    )
}

// endregion

// region DropdownImpl

@Deprecated(message = DROPDOWN_IMPL_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
fun DropdownColors.toMiuixStyle(): MiuixStyle = legacyDropdownColorsStyle(this)

internal fun legacyDropdownColorsStyle(dropdownColors: DropdownColors): MiuixStyle = MiuixStyle {
    background(dropdownColors.containerColor)
    contentColor(dropdownColors.contentColor)
    selected {
        background(dropdownColors.selectedContainerColor)
        contentColor(dropdownColors.selectedContentColor)
    }
    disabled {
        contentColor(colors.disabledOnSecondaryVariant)
    }
    part(DropdownDefaults.SummaryPart) {
        contentColor(dropdownColors.summaryColor)
        selected {
            contentColor(dropdownColors.selectedSummaryColor)
        }
        disabled {
            contentColor(colors.disabledOnSecondaryVariant)
        }
    }
    part(DropdownDefaults.IndicatorPart) {
        contentColor(Color.Transparent)
        selected {
            contentColor(dropdownColors.selectedIndicatorColor)
        }
        disabled {
            contentColor(Color.Transparent)
            selected {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
    }
}

@Deprecated(message = DROPDOWN_IMPL_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun DropdownImpl(
    item: DropdownItem,
    optionSize: Int,
    isSelected: Boolean,
    index: Int,
    dropdownColors: DropdownColors,
    enabled: Boolean = item.enabled,
    dialogMode: Boolean = false,
    hasSubmenu: Boolean = false,
    isFirst: Boolean = index == 0,
    isLast: Boolean = index == optionSize - 1,
    onSelectedIndexChange: (Int) -> Unit,
) {
    val legacyStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    DropdownImpl(
        item = item,
        optionSize = optionSize,
        isSelected = isSelected,
        index = index,
        enabled = enabled,
        dialogMode = dialogMode,
        hasSubmenu = hasSubmenu,
        isFirst = isFirst,
        isLast = isLast,
        style = legacyStyle,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_IMPL_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun DropdownImpl(
    text: String,
    optionSize: Int,
    isSelected: Boolean,
    index: Int,
    dropdownColors: DropdownColors,
    enabled: Boolean = true,
    dialogMode: Boolean = false,
    onSelectedIndexChange: (Int) -> Unit,
) {
    val legacyStyle = remember(dropdownColors) { legacyDropdownColorsStyle(dropdownColors) }
    DropdownImpl(
        text = text,
        optionSize = optionSize,
        isSelected = isSelected,
        index = index,
        enabled = enabled,
        dialogMode = dialogMode,
        style = legacyStyle,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

// endregion

// region NumberPicker

@Deprecated(message = NUMBER_PICKER_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    range: kotlin.ranges.IntRange = 0..10,
    label: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    wrapAround: Boolean = false,
    colors: NumberPickerColors,
    textStyle: TextStyle = MiuixTheme.textStyles.title1,
    itemHeight: Dp = NumberPickerDefaults.ItemHeight,
) {
    val legacyStyle = remember(colors) {
        MiuixStyle {
            contentColor(colors.unselectedTextColor)
            selected {
                contentColor(colors.selectedTextColor)
            }
            disabled {
                contentColor(colors.disabledUnselectedTextColor)
                selected {
                    contentColor(colors.disabledSelectedTextColor)
                }
            }
        }
    }
    NumberPicker(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        range = range,
        label = label,
        visibleItemCount = visibleItemCount,
        wrapAround = wrapAround,
        style = legacyStyle,
        textStyle = textStyle,
        itemHeight = itemHeight,
    )
}

// endregion

// region PullToRefresh

@Deprecated(message = PULL_TO_REFRESH_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    pullToRefreshState: PullToRefreshState = rememberPullToRefreshState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topAppBarScrollBehavior: ScrollBehavior? = null,
    color: Color,
    circleSize: Dp = PullToRefreshDefaults.circleSize,
    refreshTexts: List<String> = PullToRefreshDefaults.refreshTexts,
    refreshTextStyle: TextStyle = PullToRefreshDefaults.refreshTextStyle,
    onPullProgress: ((Float) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, circleSize) {
        MiuixStyle {
            contentColor(color)
            size(circleSize)
        }
    }
    PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        pullToRefreshState = pullToRefreshState,
        contentPadding = contentPadding,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
        style = legacyStyle,
        refreshTexts = refreshTexts,
        refreshTextStyle = refreshTextStyle,
        onPullProgress = onPullProgress,
        content = content,
    )
}

@Deprecated(message = PULL_TO_REFRESH_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    pullToRefreshState: PullToRefreshState = rememberPullToRefreshState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topAppBarScrollBehavior: ScrollBehavior? = null,
    circleSize: Dp,
    refreshTexts: List<String> = PullToRefreshDefaults.refreshTexts,
    refreshTextStyle: TextStyle = PullToRefreshDefaults.refreshTextStyle,
    onPullProgress: ((Float) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(circleSize) {
        MiuixStyle {
            size(circleSize)
        }
    }
    PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        pullToRefreshState = pullToRefreshState,
        contentPadding = contentPadding,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
        style = legacyStyle,
        refreshTexts = refreshTexts,
        refreshTextStyle = refreshTextStyle,
        onPullProgress = onPullProgress,
        content = content,
    )
}

// endregion

// region ScrollBar

@OptIn(ExperimentalScrollBarApi::class)
private fun legacyScrollBarStyle(
    colors: ScrollBarColors? = null,
    thumbWidth: Dp? = null,
    cornerRadius: Dp? = null,
): MiuixStyle = MiuixStyle {
    if (colors != null) {
        if (colors.thumbColor.isSpecified) {
            contentColor(colors.thumbColor)
            hovered { contentColor(colors.thumbColor) }
            dragging { contentColor(colors.thumbColor) }
        }
        if (colors.trackColor.isSpecified) {
            background(colors.trackColor)
        }
    }
    if (thumbWidth != null) {
        width(thumbWidth)
    }
    if (cornerRadius != null && cornerRadius.isSpecified) {
        cornerRadius(cornerRadius)
    }
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    return verticalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    return verticalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    return verticalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    return verticalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    return verticalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    return verticalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    return horizontalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    return horizontalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    return horizontalScrollBar(
        state = state,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    return horizontalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    return horizontalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun Modifier.horizontalScrollBar(
    adapter: ScrollBarAdapter,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
): Modifier {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    return horizontalScrollBar(
        adapter = adapter,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun VerticalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
) {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    VerticalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun VerticalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
) {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    VerticalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun VerticalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    VerticalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun HorizontalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors,
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
) {
    val legacyStyle = remember(colors, thumbWidth, cornerRadius) {
        legacyScrollBarStyle(colors, thumbWidth, cornerRadius)
    }
    HorizontalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun HorizontalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbWidth: Dp,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
) {
    val legacyStyle = remember(thumbWidth, cornerRadius) {
        legacyScrollBarStyle(thumbWidth = thumbWidth, cornerRadius = cornerRadius)
    }
    HorizontalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

@Deprecated(message = SCROLL_BAR_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@ExperimentalScrollBarApi
@Composable
fun HorizontalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    cornerRadius: Dp,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
) {
    val legacyStyle = remember(cornerRadius) {
        legacyScrollBarStyle(cornerRadius = cornerRadius)
    }
    HorizontalScrollBar(
        adapter = adapter,
        modifier = modifier,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        style = legacyStyle,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
    )
}

// endregion
