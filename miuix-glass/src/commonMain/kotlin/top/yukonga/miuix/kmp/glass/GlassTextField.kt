// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassTextField
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [TextField] styled for translucent glass surfaces such as [GlassDialog] and
 * [GlassBottomSheet].
 *
 * Uses a translucent tonal fill and a higher-contrast label from
 * [GlassTextFieldDefaults.DefaultStyle] so the input field stays legible over frosted glass.
 * Styles are merged from [GlassTextFieldDefaults.DefaultStyle] -> `MiuixTheme.styles.glassTextField`
 * -> [style], on top of the [TextField] defaults and `MiuixTheme.styles.textField`.
 *
 * @param state The [TextFieldState] holding the text.
 * @param modifier The modifier to be applied to the [GlassTextField].
 * @param style The [MiuixStyle] overrides applied on top of the default and theme glass text field
 *   styles. Use `part(TextFieldDefaults.LabelPart)` for the label.
 * @param label The label shown inside the field.
 * @param useLabelAsPlaceholder Whether the label acts as a placeholder instead of floating.
 * @param enabled Whether the field is enabled.
 * @param readOnly Whether the field is read-only.
 * @param inputTransformation Optional [InputTransformation] applied to user input.
 * @param textStyle The style of the input text.
 * @param keyboardOptions Software keyboard options.
 * @param onKeyboardAction Called when the keyboard action is performed.
 * @param lineLimits The single-line or multi-line limits.
 * @param leadingIcon Optional leading icon.
 * @param trailingIcon Optional trailing icon.
 * @param onTextLayout Called with the latest text layout.
 * @param interactionSource Optional [MutableInteractionSource] for the field.
 * @param cursorBrush The cursor brush; defaults to the primary theme color.
 * @param outputTransformation Optional [OutputTransformation] applied to the displayed text.
 * @param scrollState The scroll state of the input text.
 */
@Composable
fun GlassTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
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
    val themeStyle = MiuixTheme.styles.glassTextField
    val mergedStyle = remember(themeStyle, style) {
        GlassTextFieldDefaults.DefaultStyle then themeStyle then style
    }
    TextField(
        state = state,
        modifier = modifier,
        style = mergedStyle,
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

/**
 * A [TextField] styled for translucent glass surfaces such as [GlassDialog] and
 * [GlassBottomSheet].
 */
@Deprecated(
    "Use the GlassTextField(state: TextFieldState, ...) overload instead. To migrate: " +
        "create a TextFieldState via rememberTextFieldState(initialText) in composition or " +
        "TextFieldState(initialText) in a state holder; read text from state.text and update " +
        "it programmatically via state.edit { ... } or state.setTextAndPlaceCursorAtEnd(text); " +
        "observe text changes for side effects via snapshotFlow { state.text }.collect { ... }; " +
        "and replace onValueChange input filtering with InputTransformation, visualTransformation " +
        "with OutputTransformation, singleLine/maxLines/minLines with TextFieldLineLimits, and " +
        "keyboardActions with onKeyboardAction. See " +
        "https://developer.android.com/develop/ui/compose/text/migrate-state-based for full " +
        "migration guidance.",
)
@Suppress("DEPRECATION")
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = GlassTextFieldDefaults.InsideMargin,
    colors: TextFieldColors = GlassTextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = GlassTextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(colors.borderColor),
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        insideMargin = insideMargin,
        colors = colors,
        cornerRadius = cornerRadius,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
    )
}

/**
 * A [TextField] styled for translucent glass surfaces such as [GlassDialog] and
 * [GlassBottomSheet].
 */
@Deprecated(
    "Use the GlassTextField(state: TextFieldState, ...) overload instead. To migrate: " +
        "create a TextFieldState via rememberTextFieldState(initialText) in composition or " +
        "TextFieldState(initialText) in a state holder; read text from state.text and update " +
        "it programmatically via state.edit { ... } or state.setTextAndPlaceCursorAtEnd(text); " +
        "observe text changes for side effects via snapshotFlow { state.text }.collect { ... }; " +
        "and replace onValueChange input filtering with InputTransformation, visualTransformation " +
        "with OutputTransformation, singleLine/maxLines/minLines with TextFieldLineLimits, and " +
        "keyboardActions with onKeyboardAction. See " +
        "https://developer.android.com/develop/ui/compose/text/migrate-state-based for full " +
        "migration guidance.",
)
@Suppress("DEPRECATION")
@Composable
fun GlassTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = GlassTextFieldDefaults.InsideMargin,
    colors: TextFieldColors = GlassTextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = GlassTextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(colors.borderColor),
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        insideMargin = insideMargin,
        colors = colors,
        cornerRadius = cornerRadius,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
    )
}

/** Contains default values used by [GlassTextField]. */
object GlassTextFieldDefaults {
    /** The default corner radius of the [GlassTextField]. */
    val CornerRadius = TextFieldDefaults.CornerRadius

    /** The default inside margin of the [GlassTextField]. */
    val InsideMargin = TextFieldDefaults.InsideMargin

    /**
     * Built-in default [MiuixStyle] for [GlassTextField]: a translucent tonal fill and a
     * higher-contrast label for frosted glass. Corner radius, padding and the focused border come
     * from the [TextField] defaults.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        val background = glassTextFieldBackground(colors)
        background(background)
        animate {
            border(0.dp, background)
        }
        part(TextFieldDefaults.LabelPart) {
            contentColor(glassTextFieldLabel(colors))
        }
    }

    /**
     * Default colors used by [GlassTextField] over translucent glass surfaces.
     *
     * @param backgroundColor The background color of the [GlassTextField].
     * @param labelColor The color of the floating / inline label.
     * @param borderColor The color of the border when the [GlassTextField] is focused.
     */
    @Deprecated(
        message = "Use GlassTextFieldDefaults.DefaultStyle with GlassTextField(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun textFieldColors(
        backgroundColor: Color = glassTextFieldBackground(MiuixTheme.colorScheme),
        labelColor: Color = glassTextFieldLabel(MiuixTheme.colorScheme),
        borderColor: Color = MiuixTheme.colorScheme.primary,
    ): TextFieldColors = remember(backgroundColor, labelColor, borderColor) {
        TextFieldColors(
            backgroundColor = backgroundColor,
            labelColor = labelColor,
            borderColor = borderColor,
        )
    }

    private fun glassTextFieldBackground(scheme: Colors): Color {
        val isDark = scheme.background.luminance() < 0.5f
        val alpha = if (isDark) 26f / 255f else 24f / 255f
        return scheme.onBackground.copy(alpha = alpha)
    }

    private fun glassTextFieldLabel(scheme: Colors): Color {
        val isDark = scheme.background.luminance() < 0.5f
        return scheme.onBackground.copy(alpha = if (isDark) 0.5f else 0.45f)
    }
}
