// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package navigation

import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavKey

/**
 * Type-safe navigation keys for the app, backed by miuix-nav.
 * Each destination is a NavKey (data object/data class) and can be saved/restored in the back stack.
 */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Main : Route

    @Serializable
    data class Component(val demo: ComponentDemo) : Route

    @Serializable
    data object PullToRefresh : Route

    @Serializable
    data object About : Route

    @Serializable
    data object ThemeSettings : Route

    @Serializable
    data object License : Route

    @Serializable
    data class Navigation(val id: String) : Route

    @Serializable
    data object MultiScaffold : Route

    @Serializable
    data object NestedNav : Route

    @Serializable
    data object SharedElement : Route

    @Serializable
    data class SharedElementDetail(val index: Int) : Route

    @Serializable
    data class SharedElementExpansionDetail(val index: Int) : Route

    @Serializable
    data object SharedTransition : Route

    @Serializable
    data class SharedTransitionDetail(val index: Int, val fromNested: Boolean = false) : Route

    @Serializable
    data class SharedTransitionMultiStep(val step: Int, val itemId: Int) : Route

    @Serializable
    data class ExpansionDetail(val origin: String, val id: Int) : Route

    @Serializable
    data class GlassLoop(val depth: Int) : Route

    @Serializable
    data class GlassMorphNav(val depth: Int) : Route

    @Serializable
    data class PlainLoop(val depth: Int) : Route

    @Serializable
    data object OverscrollLoadMore : Route

    @Serializable
    data object Glass : Route
}
