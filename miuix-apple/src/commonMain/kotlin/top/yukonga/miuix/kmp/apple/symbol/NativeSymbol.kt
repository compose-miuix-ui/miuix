// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp

/**
 * Renders the real SF Symbol [name] through the operating system on iOS, iPadOS and macOS.
 *
 * Returns null on other platforms, or when the system does not know the symbol. The returned
 * painter is a monochrome mask meant to be tinted.
 */
@Composable
internal expect fun rememberNativeSymbolPainter(
    name: String,
    weight: SymbolWeight,
    scale: SymbolScale,
    size: Dp,
): Painter?
