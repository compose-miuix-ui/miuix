// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun platformDynamicColors(dark: Boolean): Colors = remember(dark) { monetSystemColors(dark) }
