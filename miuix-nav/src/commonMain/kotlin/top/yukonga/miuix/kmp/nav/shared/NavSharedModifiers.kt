// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import top.yukonga.miuix.kmp.nav.shared.internal.NavOverlayRenderElement
import top.yukonga.miuix.kmp.nav.shared.internal.NavSharedElementModifierElement
import top.yukonga.miuix.kmp.nav.shared.internal.NavSkipToLookaheadElement

/**
 * Marks this composable as a shared element matched by [key] across entries of the enclosing
 * [top.yukonga.miuix.kmp.nav.core.NavDisplay], matching the declarative ergonomics of
 * `Modifier.navTransitionSource` without requiring a surrounding `with(LocalNavSharedTransitionScope.current)` block.
 *
 * Driven by `miuix-nav`'s continuous stack depth (`animatedTop`), this modifier works seamlessly
 * alongside [top.yukonga.miuix.kmp.nav.transition.NavTransitions.Expansion] (automatically cutting
 * itself out of the enclosing expansion source recording during handoff so the element never
 * doubles) as well as [top.yukonga.miuix.kmp.nav.transition.NavTransitions.MiuixDefault].
 */
fun Modifier.navSharedElement(
    key: Any,
    boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    placeholderSize: NavSharedTransitionScope.PlaceholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
    renderOnlyWhenVisible: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip = NavSharedDefaults.ParentClip,
    renderInOverlayDuringTransition: Boolean = true,
): Modifier = this then NavSharedElementModifierElement(
    explicitScopeImpl = null,
    sharedKey = key,
    explicitUserState = null,
    explicitNavScope = null,
    isBounds = false,
    enter = NavSharedEnterTransition.None,
    exit = NavSharedExitTransition.None,
    boundsTransform = boundsTransform,
    resizeMode = NavSharedTransitionScope.ResizeMode.scaleToBounds(contentScale, alignment),
    placeholderSize = placeholderSize,
    renderOnlyWhenVisible = renderOnlyWhenVisible,
    zIndexInOverlay = zIndexInOverlay,
    clipInOverlayDuringTransition = clipInOverlayDuringTransition,
    renderInOverlayDuringTransition = renderInOverlayDuringTransition,
    containerColor = Color.Unspecified,
)

/**
 * Marks this composable as a shared element bound to an explicit [sharedContentState] handle
 * created via [NavSharedTransitionScope.rememberSharedContentState].
 */
fun Modifier.navSharedElement(
    sharedContentState: NavSharedTransitionScope.SharedContentState,
    boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    placeholderSize: NavSharedTransitionScope.PlaceholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
    renderOnlyWhenVisible: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip = NavSharedDefaults.ParentClip,
    renderInOverlayDuringTransition: Boolean = true,
): Modifier = this then NavSharedElementModifierElement(
    explicitScopeImpl = null,
    sharedKey = sharedContentState.key,
    explicitUserState = sharedContentState,
    explicitNavScope = null,
    isBounds = false,
    enter = NavSharedEnterTransition.None,
    exit = NavSharedExitTransition.None,
    boundsTransform = boundsTransform,
    resizeMode = NavSharedTransitionScope.ResizeMode.scaleToBounds(contentScale, alignment),
    placeholderSize = placeholderSize,
    renderOnlyWhenVisible = renderOnlyWhenVisible,
    zIndexInOverlay = zIndexInOverlay,
    clipInOverlayDuringTransition = clipInOverlayDuringTransition,
    renderInOverlayDuringTransition = renderInOverlayDuringTransition,
    containerColor = Color.Unspecified,
)

/**
 * Marks this composable's bounds as a shared container boundary matched by [key] across entries
 * of the enclosing [top.yukonga.miuix.kmp.nav.core.NavDisplay], blending the lower and upper
 * contents via [enter] / [exit] and adapting their sizes according to [resizeMode].
 */
fun Modifier.navSharedBounds(
    key: Any,
    enter: NavSharedEnterTransition = NavSharedDefaults.EnterTransition,
    exit: NavSharedExitTransition = NavSharedDefaults.ExitTransition,
    boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
    resizeMode: NavSharedTransitionScope.ResizeMode = NavSharedDefaults.ScaleToBounds,
    placeholderSize: NavSharedTransitionScope.PlaceholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
    renderOnlyWhenVisible: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip = NavSharedDefaults.ParentClip,
    renderInOverlayDuringTransition: Boolean = true,
    containerColor: Color = Color.Unspecified,
): Modifier = this then NavSharedElementModifierElement(
    explicitScopeImpl = null,
    sharedKey = key,
    explicitUserState = null,
    explicitNavScope = null,
    isBounds = true,
    enter = enter,
    exit = exit,
    boundsTransform = boundsTransform,
    resizeMode = resizeMode,
    placeholderSize = placeholderSize,
    renderOnlyWhenVisible = renderOnlyWhenVisible,
    zIndexInOverlay = zIndexInOverlay,
    clipInOverlayDuringTransition = clipInOverlayDuringTransition,
    renderInOverlayDuringTransition = renderInOverlayDuringTransition,
    containerColor = containerColor,
)

/**
 * Marks this composable's bounds as a shared container boundary bound to an explicit
 * [sharedContentState] handle.
 */
fun Modifier.navSharedBounds(
    sharedContentState: NavSharedTransitionScope.SharedContentState,
    enter: NavSharedEnterTransition = NavSharedDefaults.EnterTransition,
    exit: NavSharedExitTransition = NavSharedDefaults.ExitTransition,
    boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
    resizeMode: NavSharedTransitionScope.ResizeMode = NavSharedDefaults.ScaleToBounds,
    placeholderSize: NavSharedTransitionScope.PlaceholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
    renderOnlyWhenVisible: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip = NavSharedDefaults.ParentClip,
    renderInOverlayDuringTransition: Boolean = true,
    containerColor: Color = Color.Unspecified,
): Modifier = this then NavSharedElementModifierElement(
    explicitScopeImpl = null,
    sharedKey = sharedContentState.key,
    explicitUserState = sharedContentState,
    explicitNavScope = null,
    isBounds = true,
    enter = enter,
    exit = exit,
    boundsTransform = boundsTransform,
    resizeMode = resizeMode,
    placeholderSize = placeholderSize,
    renderOnlyWhenVisible = renderOnlyWhenVisible,
    zIndexInOverlay = zIndexInOverlay,
    clipInOverlayDuringTransition = clipInOverlayDuringTransition,
    renderInOverlayDuringTransition = renderInOverlayDuringTransition,
    containerColor = containerColor,
)

/**
 * Elevates this non-shared composable into the enclosing [top.yukonga.miuix.kmp.nav.core.NavDisplay]'s
 * shared transition overlay while [renderInOverlay] returns `true` (defaulting to
 * [NavSharedTransitionScope.isTransitionActive]).
 */
fun Modifier.navSharedOverlay(
    zIndexInOverlay: Float = 0f,
    renderInOverlay: (() -> Boolean)? = null,
): Modifier = this then NavOverlayRenderElement(
    explicitScopeImpl = null,
    zIndexInOverlay = zIndexInOverlay,
    renderInOverlay = renderInOverlay,
)

/**
 * Lays out this composable directly at its settled lookahead size during an ancestor
 * [NavSharedTransitionScope.ResizeMode.RemeasureToBounds] transition when [enabled] returns `true`.
 */
fun Modifier.navSkipToLookaheadSize(
    enabled: () -> Boolean = { true },
): Modifier = this then NavSkipToLookaheadElement(
    explicitScopeImpl = null,
    enabled = enabled,
)
