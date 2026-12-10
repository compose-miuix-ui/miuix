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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

@RequiresOptIn
@Retention(AnnotationRetention.BINARY)
annotation class InternalNavigationBarApi

@Composable
@InternalNavigationBarApi
fun navigationBarBottomPadding(enabled: Boolean = true): Modifier {
    if (!enabled) return Modifier

    val navigationBars = WindowInsets.navigationBars
    val displayCutout = WindowInsets.displayCutout
    val captionBar = WindowInsets.captionBar
    val captionBottom by animateDpAsState(
        targetValue = with(LocalDensity.current) { captionBar.getBottom(this).coerceAtLeast(0).toDp() },
        animationSpec = tween(durationMillis = 300),
        label = "navigationBarCaptionInset",
    )
    return Modifier.layout { measurable, constraints ->
        val safeBottom = maxOf(navigationBars.getBottom(this), displayCutout.getBottom(this), captionBottom.roundToPx())
        val padding = maxOf(24.dp.roundToPx(), safeBottom)
        val placeable = measurable.measure(constraints.offset(vertical = -padding))
        layout(placeable.width, constraints.constrainHeight(placeable.height + padding)) {
            placeable.placeRelative(0, 0)
        }
    }
}
