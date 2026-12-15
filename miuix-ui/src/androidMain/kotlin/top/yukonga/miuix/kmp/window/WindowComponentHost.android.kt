// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.window

import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Composable
internal actual fun PlatformDialogSystemBarsAppearance(isLight: Boolean) {
    val parent = LocalView.current.parent
    DisposableEffect(parent, isLight) {
        val window = (parent as? DialogWindowProvider)?.window
        if (window != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                window.insetsController?.setSystemBarsAppearance(if (isLight) mask else 0, mask)
            } else {
                applyLegacySystemBarsAppearance(window, isLight)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    window.insetsController?.setSystemBarsAppearance(if (isLight) mask else 0, mask)
                }
            }
        }
        onDispose {}
    }
}

@Suppress("DEPRECATION")
private fun applyLegacySystemBarsAppearance(window: Window, isLight: Boolean) {
    if (isLight && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        val translucentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS or
                WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION
        } else {
            WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
        }
        window.clearFlags(translucentFlags)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
    }
    val decorView = window.decorView
    val lightFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    } else {
        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }
    val currentFlags = decorView.systemUiVisibility
    decorView.systemUiVisibility = if (isLight) {
        currentFlags or lightFlags
    } else {
        currentFlags and lightFlags.inv()
    }
}
