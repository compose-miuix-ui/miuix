// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.View
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import java.util.WeakHashMap

@Composable
internal actual fun PlatformBackProgressSource() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    val view = LocalView.current
    DisposableEffect(view) {
        // The flag is set when the window's view root is created, so restoring before the view is
        // attached would do nothing (a dialog creates its composition before it is shown).
        if (view.isAttachedToWindow) {
            view.findWindow()?.let(SystemBackProgress::restore)
            return@DisposableEffect onDispose {}
        }
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                v.removeOnAttachStateChangeListener(this)
                v.findWindow()?.let(SystemBackProgress::restore)
            }

            override fun onViewDetachedFromWindow(v: View) = Unit
        }
        view.addOnAttachStateChangeListener(listener)
        onDispose { view.removeOnAttachStateChangeListener(listener) }
    }
}

/**
 * `ViewRootImpl.setView` sets `PRIVATE_FLAG_APP_PROGRESS_GENERATION_ALLOWED` (0x80) on the view
 * root's own copy of a decor view window's attributes. While it is set, `BackNavigationController`
 * leaves the back progress to the window (`DecorView.interceptBackProgress`) and the shell stops
 * dispatching it.
 *
 * The window's attributes never carry that flag, and `setAttributes` makes the view root copy them
 * over its own (`WindowManager.LayoutParams.copyFrom` replaces the private flags), which clears
 * it. Done once per window, after the window has been added.
 */
private object SystemBackProgress {
    private val restored = WeakHashMap<Window, Unit>()

    fun restore(window: Window) {
        if (restored.put(window, Unit) != null) return
        window.attributes = window.attributes
    }
}

private fun View.findWindow(): Window? {
    var parent = parent
    while (parent != null) {
        if (parent is DialogWindowProvider) return parent.window
        parent = parent.parent
    }
    return context.findActivity()?.window
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
