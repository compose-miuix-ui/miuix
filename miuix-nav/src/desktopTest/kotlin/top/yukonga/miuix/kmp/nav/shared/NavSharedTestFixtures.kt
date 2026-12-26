// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.animation.core.LinearEasing
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.navGraphicsTransition

internal sealed interface SharedTestRoute : NavKey {
    data object Home : SharedTestRoute
    data object Detail : SharedTestRoute
    data object SubDetail : SharedTestRoute
    data object InnerA : SharedTestRoute
    data object InnerB : SharedTestRoute
}

internal class TestBackOwner : NavigationEventDispatcherOwner {
    override val navigationEventDispatcher = NavigationEventDispatcher()
    val input = DirectNavigationEventInput().also { navigationEventDispatcher.addInput(it) }
}

internal fun linearFadeTransition(durationMillis: Int = 400): NavTransition = navGraphicsTransition(
    motion = NavMotion(
        programmatic = NavSettleSpec.Tween(
            durationMillis = durationMillis,
            easing = LinearEasing,
        ),
    ),
) { scope ->
    val d = scope.relativeDepth
    if (d <= 0f) alpha = (1f + d).coerceIn(0f, 1f)
}

internal fun linearSlideTransition(
    durationMillis: Int = 400,
    parallax: Float = 0f,
): NavTransition = navGraphicsTransition(
    motion = NavMotion(
        programmatic = NavSettleSpec.Tween(
            durationMillis = durationMillis,
            easing = LinearEasing,
        ),
    ),
) { scope ->
    val d = scope.relativeDepth
    val w = scope.layoutSize.width.toFloat()
    translationX = if (d <= 0f) (-d).coerceIn(0f, 1f) * w else -parallax * d.coerceIn(0f, 1f) * w
}
