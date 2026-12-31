// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalAutofillHighlightApi::class)

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import top.yukonga.miuix.kmp.internal.InternalAutofillHighlightApi
import top.yukonga.miuix.kmp.internal.ProvideAutofillHighlight
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A single-line text field with Miuix style for passwords and other secrets.
 *
 * It looks like [TextField], obscures its text, does not allow the text to be cut or copied, and
 * is announced to autofill services as a password. Keep the [TextFieldState] in memory with
 * `remember { TextFieldState() }`: `rememberTextFieldState` writes the text to the saved state.
 *
 * To let the user reveal the text, switch [textObfuscationMode] from a button in [trailingIcon].
 *
 * @param state The [TextFieldState] to be shown in the text field.
 * @param modifier The modifier to be applied to the [SecureTextField].
 * @param insideMargin The margin inside the [SecureTextField].
 * @param colors The [TextFieldColors] applied to the [SecureTextField]. Use
 *   [TextFieldDefaults.textFieldColors] to customize.
 * @param cornerRadius The corner radius of the [SecureTextField].
 * @param label The label to be displayed when the [SecureTextField] is empty.
 * @param useLabelAsPlaceholder Whether to use the label as a placeholder.
 * @param enabled Whether the [SecureTextField] is enabled.
 * @param readOnly Whether the [SecureTextField] is read-only.
 * @param inputTransformation The input transformation to be applied to the [SecureTextField].
 * @param textStyle The text style to be applied to the [SecureTextField].
 * @param keyboardOptions The keyboard options to be applied to the [SecureTextField]. The keyboard
 *   type is [KeyboardType.Password] and auto-correction is off unless specified here.
 * @param onKeyboardAction The keyboard action handler for the [SecureTextField].
 * @param leadingIcon The leading icon to be displayed in the [SecureTextField].
 * @param trailingIcon The trailing icon to be displayed in the [SecureTextField].
 * @param onTextLayout The callback to be called when the text layout changes.
 * @param interactionSource The interaction source to be applied to the [SecureTextField].
 * @param cursorBrush The brush to be used for the cursor.
 * @param textObfuscationMode How the text is obscured. By default the platform decides whether the
 *   last typed character is shown for a moment.
 * @param textObfuscationCharacter The character that is drawn in place of the text.
 * @param scrollState The scroll state for the text field.
 */
@Composable
fun SecureTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = remember(colors.borderColor) { SolidColor(colors.borderColor) },
    textObfuscationMode: TextObfuscationMode = TextObfuscationMode.System,
    textObfuscationCharacter: Char = TextFieldDefaults.ObfuscationCharacter,
    scrollState: ScrollState = rememberScrollState(),
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val labelState by rememberLabelAnimState(state, label, useLabelAsPlaceholder)

    val contentColor = LocalContentColor.current
    val resolvedTextStyle = remember(textStyle, contentColor) {
        val textColor = textStyle.color.takeOrElse { contentColor }
        textStyle.copy(textColor)
    }

    ProvideAutofillHighlight(
        isBoxedField = true,
        hasFloatingLabel = labelState == LabelAnimState.Floating,
        isSingleLine = true,
        accentColor = colors.borderColor,
        scrollState = scrollState,
        onTextLayout = onTextLayout,
    ) { trackedOnTextLayout ->
        BasicSecureTextField(
            state = state,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            textStyle = resolvedTextStyle,
            keyboardOptions = remember(keyboardOptions) { SecureKeyboardOptions.merge(keyboardOptions) },
            onKeyboardAction = onKeyboardAction,
            onTextLayout = trackedOnTextLayout,
            interactionSource = interactionSource,
            cursorBrush = cursorBrush,
            decorator = TextFieldDecorator { innerTextField ->
                TextFieldChrome(
                    label = label,
                    labelState = labelState,
                    colors = colors,
                    cornerRadius = cornerRadius,
                    insideMargin = insideMargin,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    isFocused = isFocused,
                    innerTextField = innerTextField,
                )
            },
            textObfuscationMode = textObfuscationMode,
            textObfuscationCharacter = textObfuscationCharacter,
            scrollState = scrollState,
        )
    }
}

/** Without these, options that only set the IME action would bring up a keyboard that learns the password. */
private val SecureKeyboardOptions = KeyboardOptions(
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Password,
)
