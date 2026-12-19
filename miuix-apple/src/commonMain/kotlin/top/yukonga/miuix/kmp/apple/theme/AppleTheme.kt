// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.apple.symbol.LocalSymbolProvider
import top.yukonga.miuix.kmp.apple.symbol.SymbolProvider
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val LocalAppleSystemColors = staticCompositionLocalOf { AppleSystemColors.Light }

/** Access to the Apple system palette for the current appearance. */
object AppleTheme {
    val colors: AppleSystemColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppleSystemColors.current
}

/**
 * Applies the Apple system palette on top of [MiuixTheme].
 *
 * Read palette colors with `AppleTheme.colors` and Miuix roles with `MiuixTheme.colorScheme`.
 *
 * @param darkTheme Whether to use the dark appearance. Follows the system by default.
 * @param symbolProvider Artwork for symbols on platforms without native SF Symbols.
 */
@Composable
fun AppleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    symbolProvider: SymbolProvider = LocalSymbolProvider.current,
    content: @Composable () -> Unit,
) {
    val system = if (darkTheme) AppleSystemColors.Dark else AppleSystemColors.Light
    val colors = if (darkTheme) appleDarkColorScheme(system) else appleLightColorScheme(system)
    CompositionLocalProvider(
        LocalAppleSystemColors provides system,
        LocalSymbolProvider provides symbolProvider,
    ) {
        MiuixTheme(colors = colors, content = content)
    }
}
