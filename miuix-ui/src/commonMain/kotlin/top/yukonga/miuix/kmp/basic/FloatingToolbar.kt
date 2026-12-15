// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [FloatingToolbar] that renders its content in a floating container, arranged either
 * horizontally or vertically. The actual placement on screen is handled by the parent, typically
 * [Scaffold].
 *
 * Styles are merged from [FloatingToolbarDefaults.DefaultStyle] (plus the optional divider border
 * when [showDivider] is `true`) -> `MiuixTheme.styles.floatingToolbar` -> [style].
 *
 * @param modifier The modifier to be applied to the [FloatingToolbar].
 * @param showDivider Whether to show the divider border around the [FloatingToolbar].
 * @param outSidePadding Padding outside the [FloatingToolbar].
 * @param style [MiuixStyle] overrides applied on top of default and theme toolbar styles.
 * @param content The [Composable] content of the [FloatingToolbar].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun FloatingToolbar(
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
    outSidePadding: PaddingValues = FloatingToolbarDefaults.OutSidePadding,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.floatingToolbar
    val mergedStyle = remember(showDivider, themeStyle, style) {
        val base = if (showDivider) {
            FloatingToolbarDefaults.DefaultStyle then FloatingToolbarDividerStyle
        } else {
            FloatingToolbarDefaults.DefaultStyle
        }
        base then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .padding(outSidePadding)
                .then(modifiers.outer)
                .pointerInput(Unit) {
                    detectTapGestures { /* Consume click */ }
                }
                .then(modifiers.overlay)
                .then(modifiers.contentPadding),
        ) {
            content()
        }
    }
}

object FloatingToolbarDefaults {

    /**
     * Default corner radius of the [FloatingToolbar].
     */
    val CornerRadius = 50.dp

    /**
     * Default color of the [FloatingToolbar].
     */
    @Deprecated(
        message = "Use FloatingToolbarDefaults.DefaultStyle or MiuixTheme.colorScheme.surfaceContainer instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun defaultColor() = MiuixTheme.colorScheme.surfaceContainer

    /**
     * Default padding outside the [FloatingToolbar].
     */
    val OutSidePadding = PaddingValues(12.dp, 8.dp)

    /**
     * Built-in default [MiuixStyle] for [FloatingToolbar].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surfaceContainer)
        cornerRadius(CornerRadius)
        clip(true)
        dropShadow(FloatingToolbarShadow)
    }
}

private val FloatingToolbarDividerStyle: MiuixStyle = MiuixStyle {
    border(0.75.dp, colors.dividerLine)
}

private val FloatingToolbarShadow = Shadow(
    radius = 10.dp,
    color = Color.Black,
    alpha = 0.1f,
)
