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
    data object SharedTransition : Route

    @Serializable
    data object SharedGeometryMorph : Route

    @Serializable
    data class SharedGeometryDetail(val scenarioId: Int) : Route

    @Serializable
    data class SharedStaggerDetail(val index: Int) : Route

    @Serializable
    data object SharedResizeScale : Route

    @Serializable
    data object SharedLiveReflowDetail : Route

    @Serializable
    data object SharedContentHandoff : Route

    @Serializable
    data class SharedContentHandoffDetail(
        val demoId: Int,
        val combineWithBlur: Boolean = false,
        val combineWithRotate: Boolean = false,
        val useSharedBounds: Boolean = false,
        val useSharedElement: Boolean = true,
        val combineWithExpansion: Boolean = false,
        val expansionUsesContentTransition: Boolean = false,
        val clipToParentBounds: Boolean = false,
    ) : Route

    @Serializable
    data class SharedContentHandoffExpansionDetail(
        val demoId: Int,
        val combineWithBlur: Boolean = false,
        val combineWithRotate: Boolean = false,
        val useSharedBounds: Boolean = false,
        val useSharedElement: Boolean = true,
        val expansionUsesContentTransition: Boolean = false,
        val clipToParentBounds: Boolean = false,
    ) : Route

    @Serializable
    data object SharedOverlays : Route

    @Serializable
    data object SharedNavigationOcclusion : Route

    @Serializable
    data class SharedNestedDetail(val index: Int) : Route

    @Serializable
    data class SharedMultiStep(val step: Int, val itemId: Int) : Route

    @Serializable
    data object SharedOcclusionDetail : Route

    @Serializable
    data object SharedGlassExpansion : Route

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
