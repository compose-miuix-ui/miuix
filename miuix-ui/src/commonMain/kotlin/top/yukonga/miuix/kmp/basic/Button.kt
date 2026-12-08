// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check")

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based Button(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private const val TEXT_BUTTON_DEPRECATION_MESSAGE =
    "Use the style-based TextButton(text, onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

/**
 * A [Button] component with Miuix style.
 *
 * Styles are merged from [ButtonDefaults.DefaultStyle] -> `MiuixTheme.styles.button` -> [style].
 * Visual changes triggered by interactive states (`pressed`, `hovered`, `focused`, `disabled`) or
 * theme switches update layout and drawing without recomposing the button or its content.
 *
 * @param onClick The callback when the [Button] is clicked.
 * @param modifier The modifier to be applied to the [Button].
 * @param enabled Whether the [Button] is enabled.
 * @param style The [MiuixStyle] overrides applied on top of default and theme button styles.
 * @param interactionSource The [MutableInteractionSource] to be used for the [Button].
 * @param indication The [Indication] to be used for the [Button].
 * @param content The [Composable] content of the [Button].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val themeStyle = MiuixTheme.styles.button
    val mergedStyle = remember(themeStyle, style) {
        ButtonDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .semantics { role = Role.Button }
                .then(styleModifiers.outer)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = onClick,
                )
                .then(styleModifiers.overlay),
            propagateMinConstraints = true,
        ) {
            Row(
                modifier = styleModifiers.contentPadding,
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

@Suppress("DEPRECATION")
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

/**
 * A [TextButton] component with Miuix style.
 *
 * @param text The text of the [TextButton].
 * @param onClick The callback when the [TextButton] is clicked.
 * @param modifier The modifier to be applied to the [TextButton].
 * @param enabled Whether the [TextButton] is enabled.
 * @param style The [MiuixStyle] overrides applied on top of default and theme button styles.
 * @param textStyle Optional override [TextStyle]; defaults to `MiuixTheme.textStyles.button`.
 * @param interactionSource The [MutableInteractionSource] to be used for the [TextButton].
 * @param indication The [Indication] to be used for the [TextButton].
 */
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = style,
        interactionSource = interactionSource,
        indication = indication,
    ) {
        Text(
            text = text,
            style = textStyle ?: MiuixTheme.textStyles.button,
        )
    }
}

@Suppress("DEPRECATION")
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

object ButtonDefaults {

    /**
     * The default min width applied for all buttons. Note that you can override it by applying
     * Modifier.widthIn directly on the button composable.
     */
    val MinWidth = 58.dp

    /**
     * The default min height applied for all buttons. Note that you can override it by applying
     * Modifier.heightIn directly on the button composable.
     */
    val MinHeight = 40.dp

    /**
     * The default corner radius applied for all buttons.
     */
    val CornerRadius = 16.dp

    /**
     * The default inside margin applied for all buttons.
     */
    val InsideMargin = PaddingValues(horizontal = 16.dp, vertical = 13.dp)

    /**
     * The default [MiuixStyle] matching standard Miuix buttons.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.secondaryVariant)
        contentColor(colors.onSecondaryVariant)
        cornerRadius(CornerRadius)
        minSize(width = MinWidth, height = MinHeight)
        contentPadding(InsideMargin)
        disabled {
            background(colors.disabledSecondaryVariant)
            contentColor(colors.disabledOnSecondaryVariant)
        }
    }

    /**
     * Primary-accent [MiuixStyle] matching Miuix primary buttons.
     */
    val PrimaryStyle: MiuixStyle = MiuixStyle {
        background(colors.primary)
        contentColor(colors.onPrimary)
        disabled {
            background(colors.disabledPrimaryButton)
            contentColor(colors.disabledOnPrimaryButton)
        }
    }

    /**
     * The default [ButtonColors] for all buttons.
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use ButtonDefaults.DefaultStyle with Button(style = ...) instead.",
        replaceWith = ReplaceWith("ButtonDefaults.DefaultStyle"),
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun buttonColors(
        color: Color = MiuixTheme.colorScheme.secondaryVariant,
        disabledColor: Color = MiuixTheme.colorScheme.disabledSecondaryVariant,
        contentColor: Color = MiuixTheme.colorScheme.onSecondaryVariant,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
    ): ButtonColors = remember(color, disabledColor, contentColor, disabledContentColor) {
        ButtonColors(
            color = color,
            disabledColor = disabledColor,
            contentColor = contentColor,
            disabledContentColor = disabledContentColor,
        )
    }

    /**
     * The [ButtonColors] for primary buttons.
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use ButtonDefaults.PrimaryStyle with Button(style = ...) instead.",
        replaceWith = ReplaceWith("ButtonDefaults.PrimaryStyle"),
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun buttonColorsPrimary(
        color: Color = MiuixTheme.colorScheme.primary,
        disabledColor: Color = MiuixTheme.colorScheme.disabledPrimaryButton,
        contentColor: Color = MiuixTheme.colorScheme.onPrimary,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnPrimaryButton,
    ): ButtonColors = remember(color, disabledColor, contentColor, disabledContentColor) {
        ButtonColors(
            color = color,
            disabledColor = disabledColor,
            contentColor = contentColor,
            disabledContentColor = disabledContentColor,
        )
    }

    /**
     * The default [TextButtonColors] for all text buttons.
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use ButtonDefaults.DefaultStyle with TextButton(style = ...) instead.",
        replaceWith = ReplaceWith("ButtonDefaults.DefaultStyle"),
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun textButtonColors(
        color: Color = MiuixTheme.colorScheme.secondaryVariant,
        disabledColor: Color = MiuixTheme.colorScheme.disabledSecondaryVariant,
        textColor: Color = MiuixTheme.colorScheme.onSecondaryVariant,
        disabledTextColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
    ): TextButtonColors = remember(color, disabledColor, textColor, disabledTextColor) {
        TextButtonColors(
            color = color,
            disabledColor = disabledColor,
            textColor = textColor,
            disabledTextColor = disabledTextColor,
        )
    }

    /**
     * The [TextButtonColors] for primary text buttons.
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use ButtonDefaults.PrimaryStyle with TextButton(style = ...) instead.",
        replaceWith = ReplaceWith("ButtonDefaults.PrimaryStyle"),
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun textButtonColorsPrimary(
        color: Color = MiuixTheme.colorScheme.primary,
        disabledColor: Color = MiuixTheme.colorScheme.disabledPrimaryButton,
        textColor: Color = MiuixTheme.colorScheme.onPrimary,
        disabledTextColor: Color = MiuixTheme.colorScheme.disabledOnPrimaryButton,
    ): TextButtonColors = remember(color, disabledColor, textColor, disabledTextColor) {
        TextButtonColors(
            color = color,
            disabledColor = disabledColor,
            textColor = textColor,
            disabledTextColor = disabledTextColor,
        )
    }
}

@Deprecated(
    message = "Use MiuixStyle with Button(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class ButtonColors(
    val color: Color,
    val disabledColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
)

@Deprecated(
    message = "Use MiuixStyle with TextButton(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class TextButtonColors(
    val color: Color,
    val disabledColor: Color,
    val textColor: Color,
    val disabledTextColor: Color,
)
