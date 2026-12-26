// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density

@Stable
data class AppState(
    // Theme
    val colorMode: Int = 0,
    val seedIndex: Int = 0,
    val paletteStyle: Int = 0,
    val colorSpec: Int = 0,
    // UI
    val showFPSMonitor: Boolean = false,
    val showTopAppBar: Boolean = true,
    val topAppBarStyle: Int = 1,
    val showNavigationBar: Boolean = true,
    val navigationRailStyle: Int = 1,
    val showNavigationBarBadge: Boolean = false,
    val navigationBarMode: Int = 0,
    val useFloatingNavigationBar: Boolean = true,
    val floatingNavigationBarPosition: Int = 0,
    val floatingNavigationBarStyle: Int = 1,
    val showFloatingToolbar: Boolean = false,
    val floatingToolbarPosition: Int = 1,
    val floatingToolbarOrientation: Int = 1,
    val floatingToolbarStyle: Int = 1,
    val showFloatingActionButton: Boolean = false,
    val floatingActionButtonPosition: Int = 2,
    val floatingActionButtonStyle: Int = 1,
    val enablePageUserScroll: Boolean = true,
    val enableScrollEndHaptic: Boolean = true,
    val pagerInterceptionMode: Int = 1,
    val enableCornerClip: Boolean = true,
    val enableDim: Boolean = true,
    val blockInputDuringTransition: Boolean = false,
    val enableSwipeBack: Boolean = false,
    val navTransitionStyle: Int = 0,
    val enablePredictiveBack: Boolean = true,
    // Squircle
    val enableSquircle: Boolean = true,
    // Shared Transition
    val enableSharedTransitionDebug: Boolean = false,
    // Blur
    val enableBlur: Boolean = true,
    // Display
    val densityScale: Float = DEFAULT_DENSITY_SCALE,
)

const val MIN_DENSITY_SCALE = 0.8f
const val MAX_DENSITY_SCALE = 1.1f
const val DEFAULT_DENSITY_SCALE = 1f

fun normalizeDensityScale(value: Float): Float = if (value.isFinite()) value.coerceIn(MIN_DENSITY_SCALE, MAX_DENSITY_SCALE) else DEFAULT_DENSITY_SCALE

val LocalAppState = compositionLocalOf<AppState> {
    error("No AppState provided!")
}

val LocalUpdateAppState = staticCompositionLocalOf<((AppState) -> AppState) -> Unit> {
    error("No AppState updater provided!")
}

val LocalPlatformDensity = staticCompositionLocalOf<Density?> { null }

val LocalOnPredictiveBackChange = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }
