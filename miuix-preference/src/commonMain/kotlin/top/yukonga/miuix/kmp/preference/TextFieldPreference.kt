// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalAutofillHighlightApi::class)

package top.yukonga.miuix.kmp.preference

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.internal.InternalAutofillHighlightApi
import top.yukonga.miuix.kmp.internal.ProvideAutofillHighlight
import top.yukonga.miuix.kmp.internal.autofillHighlightContent
import top.yukonga.miuix.kmp.internal.autofillHighlightRoot
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A single-line text field with a title. Use [SecureTextFieldPreference] for passwords.
 *
 * @param state The [TextFieldState] of the [TextFieldPreference].
 * @param title The title of the [TextFieldPreference].
 * @param modifier The modifier to be applied to the [TextFieldPreference].
 * @param titleColor The color of the title.
 * @param placeholder The placeholder to be displayed when the text is empty.
 * @param colors The [TextFieldPreferenceColors] of the [TextFieldPreference].
 * @param insideMargin The margin inside the [TextFieldPreference].
 * @param enabled Whether the [TextFieldPreference] is enabled.
 * @param readOnly Whether the [TextFieldPreference] is read-only.
 * @param inputTransformation The input transformation to be applied to the [TextFieldPreference].
 * @param keyboardOptions The keyboard options to be applied to the [TextFieldPreference].
 * @param onKeyboardAction The keyboard action handler for the [TextFieldPreference].
 * @param interactionSource The interaction source to be applied to the [TextFieldPreference].
 */
@Composable
fun TextFieldPreference(
    state: TextFieldState,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    placeholder: String = "",
    colors: TextFieldPreferenceColors = TextFieldPreferenceDefaults.textFieldPreferenceColors(),
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val textStyle = textFieldPreferenceTextStyle(colors, enabled)
    val scrollState = rememberScrollState()

    ProvideAutofillHighlight(
        isBoxedField = false,
        accentColor = colors.cursorColor,
        scrollState = scrollState,
    ) { onTextLayout ->
        BasicTextField(
            state = state,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = TextFieldLineLimits.SingleLine,
            onTextLayout = onTextLayout,
            interactionSource = interactionSource,
            cursorBrush = remember(colors.cursorColor) { SolidColor(colors.cursorColor) },
            scrollState = scrollState,
            decorator = { innerTextField ->
                TextFieldPreferenceRow(
                    isEmpty = state.text.isEmpty(),
                    title = title,
                    titleColor = titleColor,
                    placeholder = placeholder,
                    colors = colors,
                    textStyle = textStyle,
                    insideMargin = insideMargin,
                    enabled = enabled,
                    innerTextField = innerTextField,
                    modifier = Modifier.autofillHighlightRoot(),
                )
            },
        )
    }
}

@Composable
internal fun textFieldPreferenceTextStyle(colors: TextFieldPreferenceColors, enabled: Boolean): TextStyle {
    // TextAlign.End follows the text direction, which some keyboard types override.
    val textAlign = if (LocalLayoutDirection.current == LayoutDirection.Ltr) TextAlign.Right else TextAlign.Left
    return MiuixTheme.textStyles.headline1.copy(
        color = colors.textColor(enabled),
        fontWeight = FontWeight.Medium,
        textAlign = textAlign,
    )
}

/** The title and placeholder around the inner text field, shared with [SecureTextFieldPreference]. */
@Composable
internal fun TextFieldPreferenceRow(
    isEmpty: Boolean,
    title: String,
    titleColor: BasicComponentColors,
    placeholder: String,
    colors: TextFieldPreferenceColors,
    textStyle: TextStyle,
    insideMargin: PaddingValues,
    enabled: Boolean,
    innerTextField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextFieldPreferenceLayout(
        insideMargin = insideMargin,
        modifier = modifier,
        title = {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = if (enabled) titleColor.color else titleColor.disabledColor,
            )
        },
        textField = {
            if (placeholder.isNotEmpty() && isEmpty) {
                Text(
                    text = placeholder,
                    style = textStyle,
                    color = colors.placeholderColor(enabled),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(modifier = Modifier.autofillHighlightContent(), propagateMinConstraints = true) {
                innerTextField()
            }
        },
    )
}

/** Limits the title to half of the row width and gives the remaining width to the text field. */
@Composable
private fun TextFieldPreferenceLayout(
    insideMargin: PaddingValues,
    title: @Composable () -> Unit,
    textField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            Box { title() }
            Box(contentAlignment = Alignment.CenterEnd, propagateMinConstraints = true) { textField() }
        },
        modifier = modifier
            .heightIn(min = 56.dp)
            .padding(insideMargin),
    ) { (titleMeasurable, textFieldMeasurable), constraints ->
        val spacing = 13.dp.roundToPx()
        val horizontalMargin = insideMargin.calculateLeftPadding(layoutDirection).roundToPx() +
            insideMargin.calculateRightPadding(layoutDirection).roundToPx()
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val titlePlaceable: Placeable
        val textFieldPlaceable: Placeable
        if (constraints.hasBoundedWidth) {
            val titleMaxWidth = ((constraints.maxWidth + horizontalMargin) / 2).coerceAtMost(constraints.maxWidth)
            titlePlaceable = titleMeasurable.measure(looseConstraints.copy(maxWidth = titleMaxWidth))
            val textFieldWidth = (constraints.maxWidth - titlePlaceable.width - spacing).coerceAtLeast(0)
            textFieldPlaceable = textFieldMeasurable.measure(
                looseConstraints.copy(minWidth = textFieldWidth, maxWidth = textFieldWidth),
            )
        } else {
            titlePlaceable = titleMeasurable.measure(looseConstraints)
            textFieldPlaceable = textFieldMeasurable.measure(looseConstraints)
        }

        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            // Wide enough to keep the title within its half without wrapping.
            maxOf(
                titlePlaceable.width + spacing + textFieldPlaceable.width,
                titlePlaceable.width * 2 - horizontalMargin,
                constraints.minWidth,
            )
        }
        val height = constraints.constrainHeight(maxOf(titlePlaceable.height, textFieldPlaceable.height))
        layout(width, height) {
            titlePlaceable.placeRelative(0, (height - titlePlaceable.height) / 2)
            textFieldPlaceable.placeRelative(
                width - textFieldPlaceable.width,
                (height - textFieldPlaceable.height) / 2,
            )
        }
    }
}

/** Contains default values used by [TextFieldPreference]. */
object TextFieldPreferenceDefaults {
    /**
     * Default colors used by the [TextFieldPreference].
     *
     * @param textColor The color of the text.
     * @param disabledTextColor The color of the text when disabled.
     * @param placeholderColor The color of the placeholder.
     * @param disabledPlaceholderColor The color of the placeholder when disabled.
     * @param cursorColor The color of the cursor.
     */
    @Composable
    fun textFieldPreferenceColors(
        textColor: Color = MiuixTheme.colorScheme.onBackground,
        disabledTextColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        placeholderColor: Color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        disabledPlaceholderColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        cursorColor: Color = MiuixTheme.colorScheme.primary,
    ): TextFieldPreferenceColors = remember(
        textColor,
        disabledTextColor,
        placeholderColor,
        disabledPlaceholderColor,
        cursorColor,
    ) {
        TextFieldPreferenceColors(
            textColor = textColor,
            disabledTextColor = disabledTextColor,
            placeholderColor = placeholderColor,
            disabledPlaceholderColor = disabledPlaceholderColor,
            cursorColor = cursorColor,
        )
    }
}

/**
 * Colors used by a [TextFieldPreference] in different states.
 *
 * @param textColor The color of the text.
 * @param disabledTextColor The color of the text when disabled.
 * @param placeholderColor The color of the placeholder.
 * @param disabledPlaceholderColor The color of the placeholder when disabled.
 * @param cursorColor The color of the cursor.
 */
@Immutable
data class TextFieldPreferenceColors(
    val textColor: Color,
    val disabledTextColor: Color,
    val placeholderColor: Color,
    val disabledPlaceholderColor: Color,
    val cursorColor: Color,
) {
    @Stable
    internal fun textColor(enabled: Boolean): Color = if (enabled) textColor else disabledTextColor

    @Stable
    internal fun placeholderColor(enabled: Boolean): Color = if (enabled) placeholderColor else disabledPlaceholderColor
}
