// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal actual fun glassNavigationBarBottomPadding(enabled: Boolean): Modifier {
    if (!enabled) return Modifier

    val navigationBars = WindowInsets.navigationBars
    val displayCutout = WindowInsets.displayCutout
    val bottomInsets = remember(navigationBars, displayCutout) {
        // Let the capsule use the upper part of the home-indicator safe area.
        navigationBars
            .exclude(WindowInsets(bottom = 13.dp))
            .union(WindowInsets(bottom = 21.dp))
            .union(displayCutout)
            .only(WindowInsetsSides.Bottom)
    }
    return Modifier.windowInsetsPadding(bottomInsets)
}
