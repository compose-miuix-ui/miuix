// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp

@Composable
internal actual fun rememberNativeSymbolPainter(
    name: String,
    weight: SymbolWeight,
    scale: SymbolScale,
    size: Dp,
): Painter? = null
