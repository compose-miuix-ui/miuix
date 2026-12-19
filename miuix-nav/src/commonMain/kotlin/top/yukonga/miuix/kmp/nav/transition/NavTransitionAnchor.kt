// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.LiveNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.runtime.NavChange
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpandSourceBounds
import top.yukonga.miuix.kmp.nav.transition.internal.NavSquircleShape
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.hasSquircleExtension
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import kotlin.math.max

/**
 * Physical source corners, clockwise from top-left. Use zero for square joining corners.
 */
@Deprecated(
    message = "Use Shape directly on Modifier.navTransitionSource(shape = ...); use AbsoluteRoundedCornerShape to keep physical corners in RTL.",
    replaceWith = ReplaceWith(
        "AbsoluteRoundedCornerShape(topLeft = topLeft, topRight = topRight, bottomRight = bottomRight, bottomLeft = bottomLeft)",
        "androidx.compose.foundation.shape.AbsoluteRoundedCornerShape",
    ),
)
@Immutable
data class NavTransitionCorners(
    val topLeft: Dp = 16.dp,
    val topRight: Dp = topLeft,
    val bottomRight: Dp = topLeft,
    val bottomLeft: Dp = topLeft,
) {
    init {
        require(
            topLeft.value.isFinite() && topLeft >= 0.dp &&
                topRight.value.isFinite() && topRight >= 0.dp &&
                bottomRight.value.isFinite() && bottomRight >= 0.dp &&
                bottomLeft.value.isFinite() && bottomLeft >= 0.dp,
        ) {
            "Source corner radii must be finite and non-negative"
        }
    }
}

/** Default configuration values for [Modifier.navTransitionSource]. */
object NavTransitionDefaults {
    /** Default source corner shape (`16.dp`) for [Modifier.navTransitionSource]. */
    val SourceShape: Shape = RoundedCornerShape(16.dp)
}

internal val DefaultNavTransitionSourceShape: Shape = NavTransitionDefaults.SourceShape

/**
 * Retained source geometry anchor for [NavTransitions.expandFrom]; releases its layer on exit.
 */
@OptIn(InternalSharedTransitionApi::class)
@Stable
internal class NavTransitionAnchor(
    val bounds: Rect,
    private val initialShape: Shape = DefaultNavTransitionSourceShape,
    private val initialContainerColor: Color = Color.Unspecified,
    private val initialContentTransition: SharedContentTransition? = null,
) {
    internal var source: NavTransitionSource? by mutableStateOf(null)
    internal var sourceOrigin: NavKey? = null
    internal var sourceKey: String? = null
    internal var sourceDestination: NavKey? = null
    internal var openingBounds: Rect by mutableStateOf(bounds)
    internal var openingShape: Shape? by mutableStateOf(null)
    private var retained = false
    private val cornerRadiiScratch = FloatArray(4)

    val shape: Shape
        get() = source?.shape ?: initialShape

    val containerColor: Color
        get() = source?.containerColor ?: initialContainerColor

    val contentTransition: SharedContentTransition?
        get() = source?.contentTransition ?: initialContentTransition

    /** Returns the largest source corner radius in pixels, or `0f` for non-rounded custom shapes. */
    internal fun maxCornerRadiusPx(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Float {
        if (!extractInterpolatableCornerRadiiPx(shape, size, layoutDirection, density, cornerRadiiScratch)) return 0f
        return max(max(cornerRadiiScratch[0], cornerRadiiScratch[1]), max(cornerRadiiScratch[2], cornerRadiiScratch[3]))
    }

    internal fun retain() {
        if (!retained && source != null) {
            source?.retain()
            retained = true
        }
    }

    /** Release a low-level retained anchor after exit. Route-bound sources are managed by NavDisplay. */
    fun release() {
        if (retained) {
            source?.release()
            retained = false
        }
    }

    internal fun reconnectSource(source: NavTransitionSource) {
        release()
        this.source = source
        retain()
    }

    /** Redirects this anchor to another source node on the origin route, or unbinds if detached. */
    internal fun redirectSource(
        source: NavTransitionSource?,
        sourceKey: String?,
        sourceDestination: NavKey?,
    ) {
        this.sourceKey = sourceKey
        this.sourceDestination = sourceDestination
        if (this.source !== source) {
            release()
            this.source = source
            retain()
        }
        if (source != null) updateOrigin()
    }

    internal fun updateOrigin() {
        openingBounds = source?.currentBounds ?: openingBounds
        openingShape = source?.resolvedShape() ?: openingShape
    }

    internal fun boundsInHost(scope: NavTransitionScope): Rect {
        source?.observePlacement()
        // Read the actual source in the host's coordinate space on both push and pop. A source
        // inside a still-settling parent must not keep the window bounds captured by its click.
        val live = source?.coordinates?.let { (scope as? LiveNavTransitionScope)?.boundsInHost(it) }
        if (live != null) return live
        val bounds = source?.currentBounds ?: openingBounds
        return Rect(scope.windowToLocal(bounds.topLeft), scope.windowToLocal(bounds.bottomRight))
    }

    internal fun visibleSourceBounds(scope: LiveNavTransitionScope): NavExpandSourceBounds? {
        source?.observePlacement()
        val coordinates = source?.coordinates ?: return null
        val bounds = scope.boundsInHost(coordinates) ?: return null
        val visible = scope.visibleBoundsInHost(coordinates) ?: return null
        return NavExpandSourceBounds(bounds, visible)
    }

    internal fun shapeFor(scope: NavTransitionScope, squircleEnabled: Boolean): Shape {
        val cached = if (scope.isReturning()) source?.resolvedShape() else openingShape
        if (cached != null) return cached
        val currentShape = shape
        return if (hasSquircleExtension(resolveCornerExtension(currentShape, squircleEnabled))) {
            NavSquircleShape(currentShape, true)
        } else {
            currentShape
        }
    }
}

private fun NavTransitionScope.isReturning(): Boolean = gesture != null || change == NavChange.Pop || change is NavChange.MultiPop
