// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

/**
 * The device screen's corner radius, intended for [NavDisplayEffects.cornerClipRadius] so a
 * full-window navigation entry is clipped to match the rounded screen corner as it slides in.
 *
 * Aligns with Material 3 on Android: returns `0.dp` for non-fullscreen windows (multi-window or
 * bounds smaller than the display), otherwise reads [android.view.RoundedCorner] (API 31+,
 * bottom-left) with a `rounded_corner_radius_bottom` fallback before API 31 or insets attach.
 * Skiko targets return `0.dp`.
 */
@Composable
expect fun rememberNavSystemCornerRadius(): Dp
