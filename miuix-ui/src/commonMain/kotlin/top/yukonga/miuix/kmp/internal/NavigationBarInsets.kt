// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import top.yukonga.miuix.kmp.utils.getRoundedCorner

@RequiresOptIn
@Retention(AnnotationRetention.BINARY)
annotation class InternalNavigationBarApi

/** Bottom inset above which a docked [top.yukonga.miuix.kmp.basic.NavigationBar] starts compacting its items. */
internal val NavigationBarCompactionStartInset = 21.dp

/** Floating bar gap used when the screen corner radius is unknown (desktop, web, square screens). */
internal val FloatingNavigationBarFallbackBottomPadding = 21.dp

/** Lower bound of the corner-derived floating bar gap, so small-radius screens keep breathing room. */
internal val FloatingNavigationBarMinBottomPadding = 12.dp

/** Upper bound of the corner-derived floating bar gap, guarding against bogus radius values. */
internal val FloatingNavigationBarMaxBottomPadding = 28.dp

/**
 * Gap-to-radius ratio, calibrated on a native iPhone tab bar (21 pt gap under a ~55 pt screen corner).
 * Scaling with the radius keeps the bar's bottom corners clear of large screen corners without
 * lifting it needlessly on small-radius screens.
 */
private const val FLOATING_NAVIGATION_BAR_CORNER_GAP_RATIO = 0.38f

/**
 * The minimum gap between a floating navigation bar and the bottom edge of the screen,
 * derived from the screen's corner radius.
 */
internal fun floatingNavigationBarMinimumBottomPadding(screenCornerRadius: Dp): Dp = if (screenCornerRadius <= 0.dp) {
    FloatingNavigationBarFallbackBottomPadding
} else {
    (screenCornerRadius * FLOATING_NAVIGATION_BAR_CORNER_GAP_RATIO)
        .coerceIn(FloatingNavigationBarMinBottomPadding, FloatingNavigationBarMaxBottomPadding)
}

/** Upper bound of the corner-derived docked bar gap: the former fixed minimum. */
internal val NavigationBarMaxBottomPadding = 21.dp

/**
 * Gap-to-radius ratio for docked bars. Their items already reserve some space below the label,
 * so they need less lift than floating bars to keep the outer labels clear of the screen corners.
 */
private const val NAVIGATION_BAR_CORNER_GAP_RATIO = 0.25f

/**
 * The minimum gap below a docked navigation bar, derived from the screen's corner radius.
 * Screens without rounded corners (or an unknown radius) get no extra gap.
 */
internal fun navigationBarMinimumBottomPadding(screenCornerRadius: Dp): Dp = if (screenCornerRadius <= 0.dp) {
    0.dp
} else {
    (screenCornerRadius * NAVIGATION_BAR_CORNER_GAP_RATIO).coerceAtMost(NavigationBarMaxBottomPadding)
}

/**
 * Bottom padding for floating navigation bars: the larger of the system bottom inset and a
 * minimum gap derived from the screen corner radius.
 */
@Composable
@InternalNavigationBarApi
fun navigationBarBottomPadding(enabled: Boolean = true): Modifier {
    if (!enabled) return Modifier
    val minimum = floatingNavigationBarMinimumBottomPadding(getRoundedCorner())
    return navigationBarBottomPadding(rememberNavigationBarBottomInset(), minimum)
}

@Composable
internal fun rememberNavigationBarBottomInset(): Density.() -> Int {
    val navigationBars = WindowInsets.navigationBars
    val displayCutout = WindowInsets.displayCutout
    val captionBar = WindowInsets.captionBar
    val captionBottom = animateDpAsState(
        targetValue = with(LocalDensity.current) { captionBar.getBottom(this).coerceAtLeast(0).toDp() },
        animationSpec = tween(durationMillis = 300),
        label = "navigationBarCaptionInset",
    )
    return remember(navigationBars, displayCutout, captionBottom) {
        {
            maxOf(navigationBars.getBottom(this), displayCutout.getBottom(this), captionBottom.value.roundToPx())
        }
    }
}

internal fun navigationBarBottomPadding(
    bottomInset: Density.() -> Int,
    minimum: Dp = 0.dp,
): Modifier = Modifier.layout { measurable, constraints ->
    val padding = maxOf(minimum.roundToPx(), bottomInset(this))
    val placeable = measurable.measure(constraints.offset(vertical = -padding))
    layout(placeable.width, constraints.constrainHeight(placeable.height + padding)) {
        placeable.placeRelative(0, 0)
    }
}
