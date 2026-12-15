// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.preference

// Temporary one-release compatibility overloads for legacy preference color/margin/height signatures.
// Remove this file wholesale when dropping the deprecated overloads.

import androidx.annotation.IntRange
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CheckboxColors
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.RadioButtonColors
import top.yukonga.miuix.kmp.basic.SliderColors
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SwitchColors
import top.yukonga.miuix.kmp.basic.toMiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.then

private const val ARROW_PREF_DEPRECATION =
    "Use the style-based ArrowPreference(style = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val SWITCH_PREF_DEPRECATION =
    "Use the style-based SwitchPreference(style = ..., switchStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val CHECKBOX_PREF_DEPRECATION =
    "Use the style-based CheckboxPreference(style = ..., checkboxStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val RADIO_PREF_DEPRECATION =
    "Use the style-based RadioButtonPreference(style = ..., radioButtonStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val SLIDER_PREF_DEPRECATION =
    "Use the style-based SliderPreference / RangeSliderPreference(style = ..., sliderStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val DROPDOWN_PREF_DEPRECATION =
    "Use the style-based OverlayDropdownPreference / WindowDropdownPreference(style = ..., dropdownStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val SPINNER_PREF_DEPRECATION =
    "Use the style-based OverlaySpinnerPreference / WindowSpinnerPreference(style = ..., dropdownStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

internal fun legacyPreferenceRowStyle(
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

private fun legacySliderControlStyle(
    sliderHeight: Dp? = null,
    sliderColors: SliderColors? = null,
): MiuixStyle {
    val heightStyle = if (sliderHeight != null) {
        MiuixStyle { height(sliderHeight) }
    } else {
        MiuixStyle
    }
    val colorsStyle = sliderColors?.toMiuixStyle() ?: MiuixStyle
    return heightStyle then colorsStyle
}

// region ArrowPreference

@Deprecated(message = ARROW_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptyArrowEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    ArrowPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}

@Deprecated(message = ARROW_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptyArrowEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    ArrowPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}

@Deprecated(message = ARROW_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptyArrowEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    ArrowPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}
// endregion

// region SwitchPreference

@Deprecated(message = SWITCH_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptySwitchEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    switchColors: SwitchColors? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySwitchStyle = remember(switchColors) {
        switchColors?.toMiuixStyle() ?: MiuixStyle
    }
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        switchStyle = legacySwitchStyle,
    )
}

@Deprecated(message = SWITCH_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptySwitchEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    switchColors: SwitchColors? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySwitchStyle = remember(switchColors) {
        switchColors?.toMiuixStyle() ?: MiuixStyle
    }
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        switchStyle = legacySwitchStyle,
    )
}

@Deprecated(message = SWITCH_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptySwitchEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    switchColors: SwitchColors,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacySwitchStyle = remember(switchColors) {
        switchColors.toMiuixStyle()
    }
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        switchStyle = legacySwitchStyle,
    )
}

@Deprecated(message = SWITCH_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptySwitchEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}
// endregion

// region CheckboxPreference

@Deprecated(message = CHECKBOX_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    checkboxColors: CheckboxColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    checkboxLocation: CheckboxLocation = CheckboxLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyCheckboxStyle = remember(checkboxColors) {
        checkboxColors?.toMiuixStyle() ?: MiuixStyle
    }
    CheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        checkboxLocation = checkboxLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        checkboxStyle = legacyCheckboxStyle,
    )
}

@Deprecated(message = CHECKBOX_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    checkboxColors: CheckboxColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    checkboxLocation: CheckboxLocation = CheckboxLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyCheckboxStyle = remember(checkboxColors) {
        checkboxColors?.toMiuixStyle() ?: MiuixStyle
    }
    CheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        checkboxLocation = checkboxLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        checkboxStyle = legacyCheckboxStyle,
    )
}

@Deprecated(message = CHECKBOX_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    checkboxColors: CheckboxColors,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    checkboxLocation: CheckboxLocation = CheckboxLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyCheckboxStyle = remember(checkboxColors) {
        checkboxColors.toMiuixStyle()
    }
    CheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        checkboxLocation = checkboxLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        checkboxStyle = legacyCheckboxStyle,
    )
}

@Deprecated(message = CHECKBOX_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    checkboxLocation: CheckboxLocation = CheckboxLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    CheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        checkboxLocation = checkboxLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}
// endregion

// region RadioButtonPreference

@Deprecated(message = RADIO_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RadioButtonPreference(
    title: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    colors: RadioButtonPreferenceColors,
    radioButtonColors: RadioButtonColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    radioButtonLocation: RadioButtonLocation = RadioButtonLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(selected, colors, insideMargin) {
        legacyPreferenceRowStyle(titleColor = colors.titleColor(selected), summaryColor = colors.summaryColor(selected), insideMargin = insideMargin)
    }
    val legacyRadioStyle = remember(radioButtonColors) {
        radioButtonColors?.toMiuixStyle() ?: MiuixStyle
    }
    RadioButtonPreference(
        title = title,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        radioButtonLocation = radioButtonLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        radioButtonStyle = legacyRadioStyle,
    )
}

@Deprecated(message = RADIO_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RadioButtonPreference(
    title: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    radioButtonColors: RadioButtonColors,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    radioButtonLocation: RadioButtonLocation = RadioButtonLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyRadioStyle = remember(radioButtonColors) {
        radioButtonColors.toMiuixStyle()
    }
    RadioButtonPreference(
        title = title,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        radioButtonLocation = radioButtonLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
        radioButtonStyle = legacyRadioStyle,
    )
}

@Deprecated(message = RADIO_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RadioButtonPreference(
    title: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    radioButtonLocation: RadioButtonLocation = RadioButtonLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    RadioButtonPreference(
        title = title,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        endActions = endActions,
        radioButtonLocation = radioButtonLocation,
        bottomAction = bottomAction,
        holdDownState = holdDownState,
        enabled = enabled,
        style = legacyStyle,
    )
}
// endregion

// region SliderPreference & RangeSliderPreference

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderHeight: Dp? = null,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderHeight: Dp? = null,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderHeight: Dp,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderColors: SliderColors,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderColors) {
        legacySliderControlStyle(sliderColors = sliderColors)
    }
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        reverseDirection = reverseDirection,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    sliderHeight: Dp? = null,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    RangeSliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    sliderHeight: Dp? = null,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    RangeSliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    sliderHeight: Dp,
    sliderColors: SliderColors? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderHeight, sliderColors) {
        legacySliderControlStyle(sliderHeight = sliderHeight, sliderColors = sliderColors)
    }
    RangeSliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    sliderColors: SliderColors,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacySliderStyle = remember(sliderColors) {
        legacySliderControlStyle(sliderColors = sliderColors)
    }
    RangeSliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
        sliderStyle = legacySliderStyle,
    )
}

@Deprecated(message = SLIDER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    RangeSliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        valueText = valueText,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = hapticEffect,
        showKeyPoints = showKeyPoints,
        keyPoints = keyPoints,
        magnetThreshold = magnetThreshold,
        style = legacyStyle,
    )
}
// endregion

// region OverlayDropdownPreference

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlayDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlayDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlayDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion

// region WindowDropdownPreference

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowDropdownPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowDropdownPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion

// region OverlaySpinnerPreference

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlaySpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlaySpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion

// region WindowSpinnerPreference

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    items: List<DropdownItem>,
    selectedIndex: Int,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    spinnerColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    spinnerColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(spinnerColors) {
        spinnerColors.toMiuixStyle()
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = SPINNER_PREF_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowSpinnerPreference(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    modifier: Modifier = Modifier,
    popupModifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    enabled: Boolean = true,
    showValue: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowSpinnerPreference(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        modifier = modifier,
        popupModifier = popupModifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        enabled = enabled,
        showValue = showValue,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion
