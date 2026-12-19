// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Returns true on Android SDK >= 37.2 where `RenderNode.setBackdropRenderEffect(RenderEffect)`
 * supports real-time hardware backdrop blurring (including flying shared elements rendered beneath
 * an elevated `renderInSharedOverlay` top bar).
 */
expect fun isNativeBackdropBlurSupported(): Boolean

/**
 * Applies a hardware backdrop blur backed by `RenderNode.setBackdropRenderEffect` on Android >= 37.2,
 * falling back to a plain [tintColor] background on older Android versions and non-Android targets.
 */
expect fun Modifier.nativeBackdropBlur(
    blurRadius: Dp = 25.dp,
    tintColor: Color,
): Modifier
