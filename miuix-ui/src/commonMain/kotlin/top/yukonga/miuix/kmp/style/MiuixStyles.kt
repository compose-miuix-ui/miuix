// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Theme-level component style overrides applied on top of each component's built-in default style
 * and beneath call-site `style` parameters.
 *
 * All slots default to [MiuixStyle] (no-op), so existing themes retain standard Miuix styling
 * until explicitly customized via `MiuixTheme(styles = ...)` or [ProvideMiuixStyles].
 */
@Immutable
data class MiuixStyles(
    val button: MiuixStyle = MiuixStyle,
    val card: MiuixStyle = MiuixStyle,
    val switch: MiuixStyle = MiuixStyle,
    val checkbox: MiuixStyle = MiuixStyle,
    val radioButton: MiuixStyle = MiuixStyle,
    val iconButton: MiuixStyle = MiuixStyle,
    val floatingActionButton: MiuixStyle = MiuixStyle,
    val surface: MiuixStyle = MiuixStyle,
    val tabRow: MiuixStyle = MiuixStyle,
    val textField: MiuixStyle = MiuixStyle,
)

/**
 * CompositionLocal supplying theme-level [MiuixStyles] overrides to styleable Miuix components.
 */
val LocalMiuixStyles = staticCompositionLocalOf { MiuixStyles() }

/**
 * Provides theme-level [MiuixStyles] to [content] for subtree-scoped design system overrides.
 */
@Composable
fun ProvideMiuixStyles(
    styles: MiuixStyles,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMiuixStyles provides styles,
        content = content,
    )
}
