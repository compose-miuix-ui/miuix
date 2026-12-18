// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val HorizontalDividerBaseStyle: MiuixStyle = MiuixStyle {
    height(DividerDefaults.Thickness)
}

private val VerticalDividerBaseStyle: MiuixStyle = MiuixStyle {
    width(DividerDefaults.Thickness)
}

/**
 * A divider is a thin line that groups content in lists and layouts.
 *
 * Styles are merged from [DividerDefaults.DefaultStyle] -> `MiuixTheme.styles.divider` -> [style].
 * Use `background(...)` to customize color or brush and `height(...)` to customize thickness.
 *
 * @param modifier the [Modifier] to be applied to this divider line.
 * @param style the [MiuixStyle] overrides applied on top of default and theme divider styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val themeStyle = MiuixTheme.styles.divider
    val mergedStyle = remember(themeStyle, style) {
        HorizontalDividerBaseStyle then DividerDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(styleModifiers.outer)
            .then(styleModifiers.overlay),
    )
}

/**
 * A divider is a thin line that groups content in lists and layouts.
 *
 * Styles are merged from [DividerDefaults.DefaultStyle] -> `MiuixTheme.styles.divider` -> [style].
 * Use `background(...)` to customize color or brush and `width(...)` to customize thickness.
 *
 * @param modifier the [Modifier] to be applied to this divider line.
 * @param style the [MiuixStyle] overrides applied on top of default and theme divider styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun VerticalDivider(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val themeStyle = MiuixTheme.styles.divider
    val mergedStyle = remember(themeStyle, style) {
        VerticalDividerBaseStyle then DividerDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .then(styleModifiers.outer)
            .then(styleModifiers.overlay),
    )
}

object DividerDefaults {

    /**
     * Default thickness of the divider line.
     */
    val Thickness = 0.75.dp

    /**
     * Default [MiuixStyle] for [HorizontalDivider] and [VerticalDivider].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.dividerLine)
    }

    /**
     * Default color of the divider line.
     */
    @Deprecated(
        message = "Use DividerDefaults.DefaultStyle with HorizontalDivider(style = ...) or VerticalDivider(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    val DividerColor
        @Composable
        @ReadOnlyComposable
        get() = MiuixTheme.colorScheme.dividerLine
}
