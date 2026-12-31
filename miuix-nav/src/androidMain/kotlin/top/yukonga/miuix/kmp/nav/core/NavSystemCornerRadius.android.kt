// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.RoundedCorner
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reads the physical screen corner radius for fullscreen windows, returning `0.dp` for
 * non-fullscreen windows to align with Material 3 (`MaterialMainContainerBackHelper`).
 */
@Composable
actual fun rememberNavSystemCornerRadius(): Dp {
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isInMultiWindowMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity?.isInMultiWindowMode == true
    if (isInMultiWindowMode) return 0.dp

    // Re-read window bounds and insets after layout; also catches floating windows (e.g. Flyme)
    // that report isInMultiWindowMode = false.
    val containerSize = LocalWindowInfo.current.containerSize
    val view = LocalView.current
    val windowManager = remember(view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.context.getSystemService(WindowManager::class.java)
        } else {
            null
        }
    }
    val matchesMaxWindowBounds = remember(windowManager, configuration, containerSize) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && windowManager != null) {
            windowManager.currentWindowMetrics.bounds == windowManager.maximumWindowMetrics.bounds
        } else {
            true
        }
    }
    if (!matchesMaxWindowBounds) return 0.dp

    val density = LocalDensity.current.density
    val insets = view.rootWindowInsets
    val radiusPx = remember(context, configuration, insets) {
        val insetsCornerRadiusPx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius
        } else {
            null
        }
        resolveNavSystemCornerRadiusPx(
            isInMultiWindowMode = false,
            matchesMaxWindowBounds = true,
            hasWindowInsetsCornerApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            hasWindowInsets = insets != null,
            insetsCornerRadiusPx = insetsCornerRadiusPx,
            resourceCornerRadiusPx = { bottomCornerRadiusFromResources(context) },
        )
    }
    return if (radiusPx <= 0) 0.dp else (radiusPx / density).dp
}

internal fun resolveNavSystemCornerRadiusPx(
    isInMultiWindowMode: Boolean,
    matchesMaxWindowBounds: Boolean,
    hasWindowInsetsCornerApi: Boolean,
    hasWindowInsets: Boolean,
    insetsCornerRadiusPx: Int?,
    resourceCornerRadiusPx: () -> Int,
): Int {
    if (isInMultiWindowMode || !matchesMaxWindowBounds) return 0
    if (hasWindowInsetsCornerApi && hasWindowInsets) {
        return insetsCornerRadiusPx?.takeIf { it > 0 } ?: 0
    }
    return resourceCornerRadiusPx().coerceAtLeast(0)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Framework `android`-package dimen fallback for the bottom screen corner radius; 0 when absent. */
@SuppressLint("DiscouragedApi")
private fun bottomCornerRadiusFromResources(context: Context): Int {
    val id = context.resources.getIdentifier("rounded_corner_radius_bottom", "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else 0
}
