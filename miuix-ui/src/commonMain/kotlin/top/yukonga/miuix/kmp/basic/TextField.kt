// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check")

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.StyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.takeOrElse
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

private const val TEXT_FIELD_STYLE_DEPRECATION_MESSAGE =
    "Use the style-based TextField(state, modifier, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

/**
 * A [TextField] component with Miuix style.
 *
 * Styles are merged from [TextFieldDefaults.DefaultStyle] -> `MiuixTheme.styles.textField` ->
 * [style]. Focus border transitions animate in the draw phase via `focused { animate { ... } }`
 * without recomposing the text field, and [TextFieldDefaults.LabelPart] targets the floating or
 * placeholder label.
 *
 * @param state The [TextFieldState] to be shown in the text field.
 * @param modifier The modifier to be applied to the [TextField].
 * @param style The [MiuixStyle] overrides applied on top of default and theme text field styles.
 * @param label The label to be displayed when the [TextField] is empty.
 * @param useLabelAsPlaceholder Whether to use the label as a placeholder.
 * @param enabled Whether the [TextField] is enabled.
 * @param readOnly Whether the [TextField] is read-only.
 * @param inputTransformation The input transformation to be applied to the [TextField].
 * @param textStyle The text style to be applied to the [TextField].
 * @param keyboardOptions The keyboard options to be applied to the [TextField].
 * @param onKeyboardAction The keyboard action handler for the [TextField].
 * @param lineLimits The line limits for the [TextField].
 * @param leadingIcon The leading icon to be displayed in the [TextField].
 * @param trailingIcon The trailing icon to be displayed in the [TextField].
 * @param onTextLayout The callback to be called when the text layout changes.
 * @param interactionSource The interaction source to be applied to the [TextField].
 * @param cursorBrush The brush to be used for the cursor; defaults to the primary theme color.
 * @param outputTransformation The output transformation for the text field.
 * @param scrollState The scroll state for the text field.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun TextField(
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
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val labelState by remember(state, label, useLabelAsPlaceholder) {
        computedStateOf {
            when {
                label.isEmpty() -> LabelAnimState.Hidden
                useLabelAsPlaceholder && state.text.isNotEmpty() -> LabelAnimState.Placeholder
                state.text.isNotEmpty() -> LabelAnimState.Floating
                else -> LabelAnimState.Normal
            }
        }
    }

    val currentOnTextLayout by rememberUpdatedState(onTextLayout)

    val contentColor = LocalContentColor.current
    val resolvedTextStyle = remember(textStyle, contentColor) {
        val textColor = textStyle.color.takeOrElse { contentColor }
        textStyle.copy(textColor)
    }
    val primaryColor = MiuixTheme.colorScheme.primary
    val resolvedCursorBrush = cursorBrush ?: remember(primaryColor) { SolidColor(primaryColor) }

    val themeStyle = MiuixTheme.styles.textField
    val mergedStyle = remember(themeStyle, style) {
        TextFieldDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)

    BasicTextField(
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = resolvedTextStyle,
        cursorBrush = resolvedCursorBrush,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = currentOnTextLayout,
        interactionSource = interactionSource,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
        decorator = TextFieldDecorator { innerTextField ->
            TextFieldChrome(
                label = label,
                labelState = labelState,
                mergedStyle = mergedStyle,
                styleState = styleState,
                resolver = resolver,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

@Suppress("DEPRECATION")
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

/**
 * A [TextField] component with Miuix style.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Deprecated(
    "Use the TextField(state: TextFieldState, ...) overload instead. To migrate: " +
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
fun TextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = remember(colors.borderColor) { SolidColor(colors.borderColor) },
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val labelState = remember(value.text, label, useLabelAsPlaceholder) {
        when {
            label.isEmpty() -> LabelAnimState.Hidden
            useLabelAsPlaceholder && value.text.isNotEmpty() -> LabelAnimState.Placeholder
            value.text.isNotEmpty() -> LabelAnimState.Floating
            else -> LabelAnimState.Normal
        }
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnTextLayout by rememberUpdatedState(onTextLayout)

    val contentColor = LocalContentColor.current
    val resolvedTextStyle = remember(textStyle, contentColor) {
        val textColor = textStyle.color.takeOrElse { contentColor }
        textStyle.copy(textColor)
    }

    val themeStyle = MiuixTheme.styles.textField
    val mergedStyle = remember(themeStyle, colors, cornerRadius, insideMargin) {
        TextFieldDefaults.DefaultStyle then themeStyle then legacyTextFieldStyle(colors, cornerRadius, insideMargin)
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)

    BasicTextField(
        value = value,
        onValueChange = currentOnValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = resolvedTextStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = currentOnTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        decorationBox = @Composable { innerTextField ->
            TextFieldChrome(
                label = label,
                labelState = labelState,
                mergedStyle = mergedStyle,
                styleState = styleState,
                resolver = resolver,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

/**
 * A text field component with Miuix style.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Deprecated(
    "Use the TextField(state: TextFieldState, ...) overload instead. To migrate: " +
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
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(colors.borderColor),
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val labelState = remember(value, label, useLabelAsPlaceholder) {
        when {
            label.isEmpty() -> LabelAnimState.Hidden
            useLabelAsPlaceholder && value.isNotEmpty() -> LabelAnimState.Placeholder
            value.isNotEmpty() -> LabelAnimState.Floating
            else -> LabelAnimState.Normal
        }
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnTextLayout by rememberUpdatedState(onTextLayout)

    val contentColor = LocalContentColor.current
    val resolvedTextStyle = remember(textStyle, contentColor) {
        val textColor = textStyle.color.takeOrElse { contentColor }
        textStyle.copy(textColor)
    }

    val themeStyle = MiuixTheme.styles.textField
    val mergedStyle = remember(themeStyle, colors, cornerRadius, insideMargin) {
        TextFieldDefaults.DefaultStyle then themeStyle then legacyTextFieldStyle(colors, cornerRadius, insideMargin)
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)

    BasicTextField(
        value = value,
        onValueChange = currentOnValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = resolvedTextStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = currentOnTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        decorationBox = @Composable { innerTextField ->
            TextFieldChrome(
                label = label,
                labelState = labelState,
                mergedStyle = mergedStyle,
                styleState = styleState,
                resolver = resolver,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

@Suppress("DEPRECATION")
private fun legacyTextFieldStyle(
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
            border(TextFieldDefaults.BorderWidth, colors.borderColor)
        }
    }
    part(TextFieldDefaults.LabelPart) {
        contentColor(colors.labelColor)
    }
}

private enum class LabelAnimState { Hidden, Placeholder, Normal, Floating }

/** Contains default values used by [TextField]. */
object TextFieldDefaults {
    /**
     * Sub-part key targeting the floating / placeholder label in [TextField].
     */
    val LabelPart = MiuixStylePartKey("TextField.Label")

    /** The default corner radius of the [TextField]. */
    val CornerRadius = 16.dp

    /** The default inside margin of the [TextField]. */
    val InsideMargin = DpSize(16.dp, 16.dp)

    /** The default border width when the [TextField] is focused. */
    internal val BorderWidth = 2.dp

    /** The label font size when the label is floating above the text. */
    internal val LabelFontSizeFloating = 10.dp

    /** The label font size when the label is in its normal position. */
    internal val LabelFontSizeNormal = 17.dp

    /**
     * Default [MiuixStyle] for [TextField].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.secondaryContainer)
        cornerRadius(CornerRadius)
        contentPadding(horizontal = InsideMargin.width, vertical = InsideMargin.height)
        contentColor(colors.onBackground)
        animate {
            border(0.dp, colors.secondaryContainer)
        }
        focused {
            animate {
                border(BorderWidth, colors.primary)
            }
        }
        part(LabelPart) {
            contentColor(colors.onSecondaryContainer)
        }
    }

    /**
     * Default colors used by the [TextField].
     *
     * @param backgroundColor The background color of the [TextField].
     * @param labelColor The color of the floating / inline label.
     * @param borderColor The color of the border when the [TextField] is focused.
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use TextFieldDefaults.DefaultStyle with TextField(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun textFieldColors(
        backgroundColor: Color = MiuixTheme.colorScheme.secondaryContainer,
        labelColor: Color = MiuixTheme.colorScheme.onSecondaryContainer,
        borderColor: Color = MiuixTheme.colorScheme.primary,
    ): TextFieldColors = remember(backgroundColor, labelColor, borderColor) {
        TextFieldColors(
            backgroundColor = backgroundColor,
            labelColor = labelColor,
            borderColor = borderColor,
        )
    }
}

/**
 * Colors used by a [TextField] in different parts of the component.
 *
 * @param backgroundColor The background color of the [TextField].
 * @param labelColor The color of the floating / inline label.
 * @param borderColor The color of the border when the [TextField] is focused.
 */
@Deprecated(
    message = "Use MiuixStyle with TextField(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class TextFieldColors(
    val backgroundColor: Color,
    val labelColor: Color,
    val borderColor: Color,
)

/**
 * Builds the shared chrome (background, animated focus border, floating label, leading/trailing
 * icons, padding) around the inner text field using [StyleResolver].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun TextFieldChrome(
    label: String,
    labelState: LabelAnimState,
    mergedStyle: MiuixStyle,
    styleState: StyleState,
    resolver: StyleResolver,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
    innerTextField: @Composable () -> Unit,
) {
    val styleModifiers = rememberMiuixStyleModifiers(resolver)
    val floatingProgressState = animateFloatAsState(
        targetValue = if (labelState == LabelAnimState.Floating) 1f else 0f,
    )
    val labelScaleState = animateFloatAsState(
        targetValue = when (labelState) {
            LabelAnimState.Floating -> TextFieldDefaults.LabelFontSizeFloating.value / TextFieldDefaults.LabelFontSizeNormal.value
            else -> 1f
        },
    )
    val hasLeadingIcon = leadingIcon != null
    val hasTrailingIcon = trailingIcon != null
    val innerPadding = remember(resolver, hasLeadingIcon, hasTrailingIcon) {
        TextFieldContentPaddingValues(
            resolver = resolver,
            hasLeadingIcon = hasLeadingIcon,
            hasTrailingIcon = hasTrailingIcon,
        )
    }

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = Modifier
                .then(styleModifiers.outer)
                .then(styleModifiers.overlay),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leadingIcon?.invoke()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopStart,
                ) {
                    if (labelState != LabelAnimState.Hidden && labelState != LabelAnimState.Placeholder) {
                        val labelResolver = rememberMiuixStylePartResolver(
                            style = mergedStyle,
                            partKey = TextFieldDefaults.LabelPart,
                            styleState = styleState,
                        )
                        val labelModifiers = rememberMiuixStyleModifiers(labelResolver)
                        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
                        ProvideMiuixStyleContent(labelResolver) {
                            Text(
                                text = label,
                                fontSize = TextFieldDefaults.LabelFontSizeNormal.value.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .then(labelModifiers.outer)
                                    .offset {
                                        val verticalPad = resolver.resolve {
                                            MiuixStyleProperties.ContentPaddingTop.value.takeOrElse {
                                                TextFieldDefaults.InsideMargin.height
                                            }
                                        }
                                        IntOffset(0, (-verticalPad.toPx() * 0.5f * floatingProgressState.value).roundToInt())
                                    }
                                    .graphicsLayer {
                                        val scale = labelScaleState.value
                                        scaleX = scale
                                        scaleY = scale
                                        transformOrigin = TransformOrigin(if (isLtr) 0f else 1f, 0f)
                                    }
                                    .then(labelModifiers.overlay),
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.offset {
                            val verticalPad = resolver.resolve {
                                MiuixStyleProperties.ContentPaddingTop.value.takeOrElse {
                                    TextFieldDefaults.InsideMargin.height
                                }
                            }
                            IntOffset(0, (verticalPad.toPx() * 0.5f * floatingProgressState.value).roundToInt())
                        },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        innerTextField()
                    }
                }
                trailingIcon?.invoke()
            }
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
private data class TextFieldContentPaddingValues(
    private val resolver: StyleResolver,
    private val hasLeadingIcon: Boolean,
    private val hasTrailingIcon: Boolean,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        val omit = if (layoutDirection == LayoutDirection.Rtl) hasTrailingIcon else hasLeadingIcon
        if (omit) return 0.dp
        return resolver.resolve {
            val property = if (layoutDirection == LayoutDirection.Rtl) {
                MiuixStyleProperties.ContentPaddingEnd
            } else {
                MiuixStyleProperties.ContentPaddingStart
            }
            property.value.takeOrElse { TextFieldDefaults.InsideMargin.width }
        }
    }

    override fun calculateTopPadding(): Dp = resolver.resolve {
        MiuixStyleProperties.ContentPaddingTop.value.takeOrElse { TextFieldDefaults.InsideMargin.height }
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        val omit = if (layoutDirection == LayoutDirection.Rtl) hasLeadingIcon else hasTrailingIcon
        if (omit) return 0.dp
        return resolver.resolve {
            val property = if (layoutDirection == LayoutDirection.Rtl) {
                MiuixStyleProperties.ContentPaddingStart
            } else {
                MiuixStyleProperties.ContentPaddingEnd
            }
            property.value.takeOrElse { TextFieldDefaults.InsideMargin.width }
        }
    }

    override fun calculateBottomPadding(): Dp = resolver.resolve {
        MiuixStyleProperties.ContentPaddingBottom.value.takeOrElse { TextFieldDefaults.InsideMargin.height }
    }
}
