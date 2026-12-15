// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.preference

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.preference.internal.StartActionSlot
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.radioButtonPreference
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A radio button with a title and a summary.
 *
 * Row styles are merged from `BasicComponentDefaults.DefaultStyle` ->
 * `MiuixTheme.styles.basicComponent` -> ([RadioButtonPreferenceDefaults.SelectedStyle] when
 * [selected]) -> `MiuixTheme.styles.radioButtonPreference` -> [style]. The embedded [RadioButton]
 * merges `RadioButtonDefaults.DefaultStyle` -> `MiuixTheme.styles.radioButton` ->
 * [radioButtonStyle].
 *
 * @param title The title of the [RadioButtonPreference].
 * @param selected The selected state of the [RadioButtonPreference].
 * @param onClick The callback when the [RadioButtonPreference] is clicked.
 * @param modifier The modifier to be applied to the [RadioButtonPreference].
 * @param summary The summary of the [RadioButtonPreference].
 * @param startAction The [Composable] content on the start side of the [RadioButtonPreference].
 * @param endActions The [Composable] content on the end side of the [RadioButtonPreference].
 * @param radioButtonLocation The location of radio button, [RadioButtonLocation.Start] or [RadioButtonLocation.End].
 * @param bottomAction The [Composable] content at the bottom of the [RadioButtonPreference].
 * @param holdDownState Used to determine whether it is in the pressed state.
 * @param enabled Whether the [RadioButtonPreference] is clickable.
 * @param style [MiuixStyle] overrides applied to the underlying [BasicComponent] row.
 * @param radioButtonStyle [MiuixStyle] overrides applied to the embedded [RadioButton].
 */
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
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    radioButtonStyle: MiuixStyle = MiuixStyle,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val hapticFeedback = LocalHapticFeedback.current
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    val currentSelected by rememberUpdatedState(selected)
    val currentEnabled by rememberUpdatedState(enabled)
    val onRowClick = remember(onClick != null) {
        if (onClick != null) {
            {
                currentOnClick.takeIf { currentEnabled }?.let { click ->
                    click()
                    currentHapticFeedback.performHapticFeedback(
                        if (currentSelected) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
                    )
                }
                Unit
            }
        } else {
            null
        }
    }
    val themeStyle = MiuixTheme.styles.radioButtonPreference
    val mergedStyle = remember(selected, themeStyle, style) {
        val base = if (selected) RadioButtonPreferenceDefaults.SelectedStyle else MiuixStyle
        base then themeStyle then style
    }

    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = if (radioButtonLocation == RadioButtonLocation.Start || startAction != null) {
            {
                Row {
                    if (radioButtonLocation == RadioButtonLocation.Start) {
                        RadioButton(
                            modifier = Modifier.padding(end = 5.dp),
                            selected = selected,
                            onClick = null,
                            enabled = enabled,
                            style = radioButtonStyle,
                        )
                    }

                    startAction?.let {
                        StartActionSlot(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .weight(1f, fill = false),
                            endSpacing = 5.dp,
                            content = it,
                        )
                    }
                }
            }
        } else {
            null
        },
        endActions = {
            endActions?.let {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                ) {
                    it()
                }
            }

            if (radioButtonLocation == RadioButtonLocation.End) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = enabled,
                    style = radioButtonStyle,
                )
            }
        },
        bottomAction = bottomAction,
        onClick = onRowClick,
        role = Role.RadioButton,
        holdDownState = holdDownState,
        enabled = enabled,
        style = mergedStyle,
    )
}

object RadioButtonPreferenceDefaults {
    /** Built-in selected-row accent style applied to title and summary when [RadioButtonPreference] is selected. */
    val SelectedStyle: MiuixStyle = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
            disabled {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.primary)
            disabled {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
    }

    /**
     * The default colors of the title and summary.
     */
    @Deprecated(
        message = "Use RadioButtonPreferenceDefaults.SelectedStyle and BasicComponentDefaults.TitlePart/SummaryPart with RadioButtonPreference(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun radioButtonPreferenceColors(
        titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
        selectedTitleColor: BasicComponentColors = BasicComponentDefaults.titleColor(color = MiuixTheme.colorScheme.primary),
        summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
        selectedSummaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(color = MiuixTheme.colorScheme.primary),
    ): RadioButtonPreferenceColors = remember(titleColor, selectedTitleColor, summaryColor, selectedSummaryColor) {
        RadioButtonPreferenceColors(
            titleColor = titleColor,
            selectedTitleColor = selectedTitleColor,
            summaryColor = summaryColor,
            selectedSummaryColor = selectedSummaryColor,
        )
    }
}

@Deprecated(
    message = "Use MiuixStyle with RadioButtonPreference(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
@Suppress("DEPRECATION")
@Immutable
data class RadioButtonPreferenceColors(
    private val titleColor: BasicComponentColors,
    private val selectedTitleColor: BasicComponentColors,
    private val summaryColor: BasicComponentColors,
    private val selectedSummaryColor: BasicComponentColors,
) {
    @Stable
    internal fun titleColor(selected: Boolean): BasicComponentColors = if (selected) selectedTitleColor else titleColor

    @Stable
    internal fun summaryColor(selected: Boolean): BasicComponentColors = if (selected) selectedSummaryColor else summaryColor
}

enum class RadioButtonLocation {
    Start,
    End,
}
