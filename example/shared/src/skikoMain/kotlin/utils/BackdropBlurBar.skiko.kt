// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package utils

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

actual fun isNativeBackdropBlurSupported(): Boolean = false

actual fun Modifier.nativeBackdropBlur(
    blurRadius: Dp,
    tintColor: Color,
): Modifier = this.background(tintColor)
