// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope

/**
 * Scope coordinating shared-element and shared-bounds transitions across entries of a
 * [top.yukonga.miuix.kmp.nav.core.NavDisplay].
 *
 * Every [top.yukonga.miuix.kmp.nav.core.NavDisplay] creates and provides its own
 * [NavSharedTransitionScope] through [LocalNavSharedTransitionScope]. Unlike `AnimatedContent`-based
 * navigation wrappers, all matched elements and bounds here are driven directly by `miuix-nav`'s
 * continuous stack depth (`animatedTop`), so programmatic transitions, 1:1 predictive-back
 * gestures, velocity-seeded release springs, and mid-flight interruptions remain strictly
 * synchronized with zero per-frame recompositions.
 *
 * API concepts and modifier ordering follow the official Jetpack Compose shared-element design:
 * - Use [sharedElement] for visually identical content (hero images, avatars, icons).
 * - Use [sharedBounds] for visually distinct content sharing a container boundary (container
 *   transforms such as expanding a card into a detail screen, or text changing style/size).
 * - Use [renderInSharedTransitionScopeOverlay] to keep non-shared chrome (top bars, bottom bars,
 *   floating action buttons) above elevated shared elements while a transition runs.
 * - Keep size-affecting modifiers in a consistent order across matched items (typically placing
 *   size and `.clip(...)` modifiers *after* [sharedElement] / [sharedBounds]).
 */
@Stable
interface NavSharedTransitionScope : LookaheadScope {

    /**
     * Whether any matched shared element or shared bounds transition is currently active in this
     * [NavSharedTransitionScope].
     *
     * Like [NavTransitionScope.isRunning], this is a coarse boundary signal safe to read in
     * composition: it flips only when a transition starts or settles, never per animation frame.
     */
    val isTransitionActive: Boolean

    /**
     * Creates and remembers a [SharedContentState] identified by [key].
     *
     * Matched elements in different navigation entries must supply equal keys (value-based
     * `data class` keys or unique identifiers are recommended, especially for list items).
     */
    @Composable
    fun rememberSharedContentState(key: Any): SharedContentState

    /**
     * Creates an [OverlayClip] from [clipShape].
     *
     * When both the lower and upper matched elements supply shape-backed [OverlayClip]s with
     * different shapes (for example, a `CircleShape` avatar transitioning to a rounded card or a
     * Miuix squircle), the overlay automatically morphs smoothly between the two outlines across
     * the transition.
     */
    fun OverlayClip(clipShape: Shape): OverlayClip

    /**
     * Flags this composable to be matched with another composable sharing [sharedContentState]'s
     * key in another navigation entry, animating position, size, and overlay clip as a single
     * visual element (hero transition).
     *
     * @param sharedContentState state created via [rememberSharedContentState] with a unique key.
     * @param navTransitionScope the entry transition scope (e.g. `LocalNavTransitionScope.current`)
     *   identifying which navigation entry owns this composable. Useful when passing scopes
     *   explicitly or disambiguating nested displays.
     * @param boundsTransform geometric trajectory between initial and target bounds.
     * @param placeholderSize layout size reported to the parent container during the transition.
     * @param renderOnlyWhenVisible when `true`, skips matching if the element is fully clipped out
     *   of its scrolling container or viewport.
     * @param zIndexInOverlay draw order in the shared overlay; higher values draw on top.
     * @param clipInOverlayDuringTransition clip applied in the overlay; defaults to
     *   [NavSharedDefaults.ParentClip] so children inside a [sharedBounds] stay clipped to their
     *   expanding parent container.
     * @param renderInOverlayDuringTransition whether to elevate rendering into the top-level
     *   overlay while transitioning so the element escapes parent clipping and page translations.
     */
    fun Modifier.sharedElement(
        sharedContentState: SharedContentState,
        navTransitionScope: NavTransitionScope,
        boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
        placeholderSize: PlaceholderSize = PlaceholderSize.ContentSize,
        renderOnlyWhenVisible: Boolean = true,
        zIndexInOverlay: Float = 0f,
        clipInOverlayDuringTransition: OverlayClip = NavSharedDefaults.ParentClip,
        renderInOverlayDuringTransition: Boolean = true,
    ): Modifier

    /**
     * Convenience overload of [sharedElement] that automatically resolves the enclosing entry's
     * [top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope].
     */
    fun Modifier.sharedElement(
        sharedContentState: SharedContentState,
        boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
        placeholderSize: PlaceholderSize = PlaceholderSize.ContentSize,
        renderOnlyWhenVisible: Boolean = true,
        zIndexInOverlay: Float = 0f,
        clipInOverlayDuringTransition: OverlayClip = NavSharedDefaults.ParentClip,
        renderInOverlayDuringTransition: Boolean = true,
    ): Modifier

    /**
     * Flags this composable's bounds as a shared container boundary matched with another
     * composable sharing [sharedContentState]'s key in another navigation entry.
     *
     * Unlike [sharedElement], [sharedBounds] is designed for visually distinct content (the
     * Material 3 container-transform pattern — such as a list card expanding into a detail page —
     * or text transitioning between sizes and styles), blending the lower and upper contents via
     * [exit] and [enter] while adapting their sizes according to [resizeMode].
     *
     * @param sharedContentState state created via [rememberSharedContentState] with a unique key.
     * @param navTransitionScope the entry transition scope identifying which navigation entry owns
     *   this composable.
     * @param enter alpha curve for the upper (entering) content.
     * @param exit alpha curve for the lower (exiting/covered) content.
     * @param boundsTransform geometric trajectory between initial and target bounds.
     * @param resizeMode how content adapts to the intermediate animated bounds
     *   ([ResizeMode.scaleToBounds] or [ResizeMode.RemeasureToBounds]).
     * @param placeholderSize layout size reported to the parent container during the transition.
     * @param renderOnlyWhenVisible when `true`, skips matching if the element is fully clipped out
     *   of its scrolling container or viewport.
     * @param zIndexInOverlay draw order in the shared overlay; higher values draw on top.
     * @param clipInOverlayDuringTransition clip applied to the shared container in the overlay.
     * @param renderInOverlayDuringTransition whether to elevate rendering into the top-level
     *   overlay while transitioning.
     * @param containerColor optional opaque/translucent surface color drawn behind the blending
     *   contents inside the shared clip (interpolated when both matched bounds specify a color).
     */
    fun Modifier.sharedBounds(
        sharedContentState: SharedContentState,
        navTransitionScope: NavTransitionScope,
        enter: NavSharedEnterTransition = NavSharedDefaults.EnterTransition,
        exit: NavSharedExitTransition = NavSharedDefaults.ExitTransition,
        boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
        resizeMode: ResizeMode = NavSharedDefaults.ScaleToBounds,
        placeholderSize: PlaceholderSize = PlaceholderSize.ContentSize,
        renderOnlyWhenVisible: Boolean = true,
        zIndexInOverlay: Float = 0f,
        clipInOverlayDuringTransition: OverlayClip = NavSharedDefaults.ParentClip,
        renderInOverlayDuringTransition: Boolean = true,
        containerColor: Color = Color.Unspecified,
    ): Modifier

    /**
     * Convenience overload of [sharedBounds] that automatically resolves the enclosing entry's
     * [top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope].
     */
    fun Modifier.sharedBounds(
        sharedContentState: SharedContentState,
        enter: NavSharedEnterTransition = NavSharedDefaults.EnterTransition,
        exit: NavSharedExitTransition = NavSharedDefaults.ExitTransition,
        boundsTransform: NavBoundsTransform = NavSharedDefaults.BoundsTransform,
        resizeMode: ResizeMode = NavSharedDefaults.ScaleToBounds,
        placeholderSize: PlaceholderSize = PlaceholderSize.ContentSize,
        renderOnlyWhenVisible: Boolean = true,
        zIndexInOverlay: Float = 0f,
        clipInOverlayDuringTransition: OverlayClip = NavSharedDefaults.ParentClip,
        renderInOverlayDuringTransition: Boolean = true,
        containerColor: Color = Color.Unspecified,
    ): Modifier

    /**
     * Renders this non-shared composable in the [NavSharedTransitionScope] overlay while
     * [renderInOverlay] returns `true` (defaults to [isTransitionActive]), keeping chrome such as
     * app bars or floating action buttons visually above transitioning shared elements according
     * to [zIndexInOverlay].
     */
    fun Modifier.renderInSharedTransitionScopeOverlay(
        zIndexInOverlay: Float = 0f,
        renderInOverlay: () -> Boolean = { isTransitionActive },
    ): Modifier

    /**
     * Lays out this composable directly at its settled lookahead size during an ancestor
     * [ResizeMode.RemeasureToBounds] transition when [enabled] returns `true`, preventing text
     * reflow or child wrapping mid-transition.
     */
    fun Modifier.skipToLookaheadSize(
        enabled: () -> Boolean = { true },
    ): Modifier

    /**
     * Per-key state handle linking matched [sharedElement] or [sharedBounds] modifiers across
     * navigation entries.
     */
    @Stable
    class SharedContentState internal constructor(val key: Any) {
        internal var matchFoundState by mutableStateOf(false)
        internal var attachedNode: top.yukonga.miuix.kmp.nav.shared.internal.NavSharedElementNode? = null
        internal var activeOverlayClipPath: Path? = null

        /**
         * Whether another visible or transitioning navigation entry currently hosts a matching
         * shared element or shared bounds with the same [key].
         */
        val isMatchFound: Boolean
            get() = matchFoundState

        /**
         * The nearest enclosing [SharedContentState] in the layout hierarchy, or `null` if this
         * shared element is not nested inside another shared element or shared bounds.
         */
        val parentSharedContentState: SharedContentState?
            get() = attachedNode?.resolveParentSharedNode()?.userState

        /**
         * The active overlay clip path resolved for this element during the current draw frame, or
         * `null` when not actively clipping in the overlay. Read during drawing (for example from
         * a child's [OverlayClip]).
         */
        val clipPathInOverlay: Path?
            get() = activeOverlayClipPath
    }

    /**
     * Controls the layout size reported by a transitioning shared element or shared bounds to its
     * parent layout.
     */
    @Stable
    fun interface PlaceholderSize {
        /** Computes the layout size from the settled [contentSize] and current [animatedSize]. */
        fun calculateSize(contentSize: IntSize, animatedSize: IntSize): IntSize

        companion object {
            /**
             * Reports the composable's settled lookahead size throughout the transition so
             * surrounding sibling layouts do not shift (default).
             */
            val ContentSize: PlaceholderSize = PlaceholderSize { contentSize, _ -> contentSize }

            /**
             * Propagates the live animated bounds size to the parent container on each transition
             * frame so sibling layouts grow or shrink in response.
             */
            val AnimatedSize: PlaceholderSize = PlaceholderSize { _, animatedSize -> animatedSize }
        }
    }

    /**
     * Strategy for adapting child content to the intermediate animated bounds of [sharedBounds].
     */
    @Stable
    sealed interface ResizeMode {
        /**
         * Remeasures and relayouts the child composable on each transition frame with fixed
         * constraints matching the animated bounds size (enabling live multi-line text reflow or
         * responsive layout adaptation). Pair children that should *not* reflow with
         * [skipToLookaheadSize].
         */
        data object RemeasureToBounds : ResizeMode

        companion object {
            /**
             * Lays out child composables once at their settled lookahead size and scales the
             * rendered layer to fit the animated bounds according to [contentScale] and
             * [alignment] (zero relayout during animation).
             */
            fun scaleToBounds(
                contentScale: ContentScale = ContentScale.FillWidth,
                alignment: Alignment = Alignment.Center,
            ): ResizeMode = ScaleToBoundsMode(contentScale, alignment)
        }
    }

    /**
     * Supplies the clip path applied in the overlay while a shared element or shared bounds
     * transitions.
     */
    @Stable
    fun interface OverlayClip {
        /**
         * Returns the clip [Path] in overlay coordinates for [bounds], or `null` for no clip.
         */
        fun getClipPath(
            userState: SharedContentState,
            bounds: Rect,
            layoutDirection: LayoutDirection,
            density: Density,
        ): Path?
    }
}

@Immutable
internal data class ScaleToBoundsMode(
    val contentScale: ContentScale,
    val alignment: Alignment,
) : NavSharedTransitionScope.ResizeMode
