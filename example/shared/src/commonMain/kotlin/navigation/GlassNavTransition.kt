// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.runtime.NavChange
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme

/**
 * Coordinates source button anchors, per-origin [LayerBackdrop] recording, and atomic draw-phase
 * handoff between `NavDisplay` entries using two domain registries: [origins] and [destinations].
 */
@Stable
class GlassNavTransitionState(
    private val backStack: NavBackStack,
) {
    /** Shared across recursive demo pages so toggling glass/plain mode once applies everywhere. */
    var useGlassTransition by mutableStateOf(true)

    private val origins = mutableStateMapOf<NavKey, OriginEntry>()
    private val destinations = mutableStateMapOf<NavKey, DestinationEntry>()

    internal fun registerSource(
        originKey: NavKey,
        boundsInWindow: Rect,
        cornerRadiusPx: Float,
        floating: Boolean,
    ) {
        val current = origins[originKey]
        val nextSource = SourceRecord(boundsInWindow, cornerRadiusPx, floating)
        if (current?.source != nextSource) {
            origins[originKey] = (current ?: OriginEntry()).copy(source = nextSource)
        }
    }

    internal fun updateSourceFloating(originKey: NavKey, floating: Boolean) {
        val current = origins[originKey] ?: return
        val source = current.source ?: return
        if (source.floating != floating) {
            origins[originKey] = current.copy(source = source.copy(floating = floating))
        }
    }

    internal fun unregisterSource(originKey: NavKey) {
        val current = origins[originKey] ?: return
        if (current.backdrop == null) {
            origins.remove(originKey)
        } else {
            origins[originKey] = current.copy(source = null)
        }
    }

    internal fun registerBackdrop(originKey: NavKey, backdrop: LayerBackdrop) {
        val current = origins[originKey]
        if (current?.backdrop !== backdrop) {
            origins[originKey] = (current ?: OriginEntry()).copy(backdrop = backdrop)
        }
    }

    internal fun unregisterBackdrop(originKey: NavKey, backdrop: LayerBackdrop) {
        val current = origins[originKey] ?: return
        if (current.backdrop !== backdrop) return
        if (current.source == null) {
            origins.remove(originKey)
        } else {
            origins[originKey] = current.copy(backdrop = null)
        }
    }

    /** Captures the pressed glass button's geometry and pre-warms backdrop recording before push. */
    fun preparePush(originKey: NavKey, destinationKey: NavKey) {
        val snapshot = origins[originKey]?.source?.toAnchor(originKey)
        destinations[destinationKey] = DestinationEntry(
            originKey = originKey,
            snapshot = snapshot,
            phase = DestinationPhase.Pending(originKey),
        )
    }

    internal fun attachActiveTransition(
        destinationKey: NavKey,
        overrideOrigin: NavKey?,
        progressProvider: () -> Float,
    ) {
        val existing = destinations[destinationKey]
        val originKey = overrideOrigin ?: existing?.originKey ?: return
        val activePhase = DestinationPhase.Active(originKey, progressProvider)
        if (existing != null &&
            existing.phase is DestinationPhase.Active &&
            existing.phase.originKey == originKey &&
            existing.phase.progressProvider === progressProvider
        ) {
            return
        }
        destinations[destinationKey] = (existing ?: DestinationEntry(originKey = originKey)).copy(
            phase = activePhase,
        )
    }

    internal fun detachActiveTransition(destinationKey: NavKey) {
        val existing = destinations[destinationKey] ?: return
        if (existing.phase !is DestinationPhase.Idle) {
            destinations[destinationKey] = existing.copy(phase = DestinationPhase.Idle)
        }
    }

    /** Keeps anchor records intact when an entry is only depth-culled while still on the back stack. */
    internal fun onDestinationDisposed(destinationKey: NavKey) {
        if (destinationKey !in backStack) {
            destinations.remove(destinationKey)
        } else {
            detachActiveTransition(destinationKey)
        }
    }

    /**
     * Returns [overrideOrigin] only while that origin is currently registered in composition so
     * multi-pop transitions cleanly fall back to each intermediate entry's origin while the root
     * origin is depth-culled.
     */
    internal fun resolveRegisteredOrigin(overrideOrigin: NavKey?): NavKey? {
        val candidate = overrideOrigin ?: return null
        val entry = origins[candidate] ?: return null
        return if (entry.source != null || entry.backdrop != null) candidate else null
    }

    internal fun backdropForDestination(destinationKey: NavKey, overrideOrigin: NavKey? = null): LayerBackdrop? {
        if (overrideOrigin != null) {
            origins[overrideOrigin]?.backdrop?.let { return it }
        }
        val origin = destinations[destinationKey]?.originKey ?: return null
        return origins[origin]?.backdrop
    }

    internal fun anchorForDestination(destinationKey: NavKey, overrideOrigin: NavKey? = null): GlassTransitionAnchor? {
        if (overrideOrigin != null) {
            origins[overrideOrigin]?.source?.let { return it.toAnchor(overrideOrigin) }
        }
        val entry = destinations[destinationKey] ?: return null
        return origins[entry.originKey]?.source?.toAnchor(entry.originKey) ?: entry.snapshot
    }

    internal fun hasChildOver(originKey: NavKey): Boolean = destinations.values.any { it.originKey == originKey }

    internal fun hasAnyActiveTransition(): Boolean = destinations.values.any { it.phase !is DestinationPhase.Idle }

    /**
     * Draw-phase visibility check reading the same `relativeDepth`-backed progress as
     * [GlassMorphOverlay], guaranteeing atomic hide/restore on the exact landing frame.
     */
    internal fun isSourceHiddenAtDraw(originKey: NavKey): Boolean {
        for (entry in destinations.values) {
            val active = entry.phase as? DestinationPhase.Active ?: continue
            if (active.originKey == originKey) {
                val p = active.progressProvider()
                if (p > 0f && p < 1f) return true
            }
        }
        return false
    }

    internal fun isBackdropActiveFor(originKey: NavKey): Boolean = destinations.values.any { entry ->
        when (val phase = entry.phase) {
            is DestinationPhase.Pending -> phase.originKey == originKey
            is DestinationPhase.Active -> phase.originKey == originKey
            DestinationPhase.Idle -> false
        }
    }

    private data class SourceRecord(
        val boundsInWindow: Rect,
        val cornerRadiusPx: Float,
        val floating: Boolean,
    ) {
        fun toAnchor(originKey: NavKey) = GlassTransitionAnchor(originKey, boundsInWindow, cornerRadiusPx, floating)
    }

    private data class OriginEntry(
        val source: SourceRecord? = null,
        val backdrop: LayerBackdrop? = null,
    )

    private sealed interface DestinationPhase {
        data object Idle : DestinationPhase
        data class Pending(val originKey: NavKey) : DestinationPhase
        class Active(val originKey: NavKey, val progressProvider: () -> Float) : DestinationPhase
    }

    private data class DestinationEntry(
        val originKey: NavKey,
        val snapshot: GlassTransitionAnchor? = null,
        val phase: DestinationPhase = DestinationPhase.Idle,
    )
}

@Immutable
internal data class GlassTransitionAnchor(
    val originKey: NavKey,
    val boundsInWindow: Rect,
    val cornerRadiusPx: Float,
    val floating: Boolean,
)

val LocalGlassNavTransitionState = compositionLocalOf<GlassNavTransitionState?> { null }

/**
 * Host-level [NavTransition] for button-expansion glass pages. Keeps the outer entry unclipped so
 * drop shadows render outside the morphing silhouette while [GlassNavTransitionContainer] drives
 * the visual morph.
 */
val GlassPageNavTransition: NavTransition = object : NavTransition {
    override fun handlesCornerClip(scope: NavTransitionScope): Boolean = true

    override val motion: NavMotion = NavMotion.Default

    override fun scrimFraction(scope: NavTransitionScope): Float = scope.relativeDepth.coerceIn(0f, 1f) * 0.35f

    override fun Modifier.transformEntry(scope: NavTransitionScope): Modifier = graphicsLayer {
        if (scope.relativeDepth <= -1f) alpha = 0f
    }
}

/**
 * Records this entry into a [LayerBackdrop] only while a child glass expansion above it is active,
 * keeping settled frames free of offscreen recording cost.
 */
@Composable
fun Modifier.glassNavBackdropHost(entryKey: NavKey): Modifier {
    val state = LocalGlassNavTransitionState.current ?: return this
    val navScope = LocalNavTransitionScope.current
    val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    DisposableEffect(state, entryKey, backdrop) {
        state.registerBackdrop(entryKey, backdrop)
        onDispose { state.unregisterBackdrop(entryKey, backdrop) }
    }
    val shouldRecord by remember(state, entryKey, navScope) {
        derivedStateOf {
            if (state.isBackdropActiveFor(entryKey)) return@derivedStateOf true
            val d = navScope.relativeDepth
            val coveredMoving = d > 0f && d < 1f
            (state.hasChildOver(entryKey) && (navScope.isRunning || coveredMoving)) ||
                (coveredMoving && state.hasAnyActiveTransition())
        }
    }
    return if (shouldRecord) this.layerBackdrop(backdrop) else this
}

/**
 * Registers a button as the morph anchor for [originKey] and hides it in the draw phase on the
 * exact frames where the upper [GlassMorphOverlay] owns the button visual.
 */
@Composable
fun Modifier.glassNavTransitionSource(
    originKey: NavKey,
    cornerRadius: Dp,
    floating: Boolean = false,
): Modifier {
    val state = LocalGlassNavTransitionState.current ?: return this
    val cornerRadiusPx = with(LocalDensity.current) { cornerRadius.toPx() }
    SideEffect {
        state.updateSourceFloating(originKey, floating)
    }
    DisposableEffect(state, originKey) {
        onDispose { state.unregisterSource(originKey) }
    }
    return this
        .onGloballyPositioned { coords: LayoutCoordinates ->
            if (!coords.isAttached) return@onGloballyPositioned
            val bounds = coords.boundsInWindow()
            if (bounds.isFinite && !bounds.isEmpty) {
                state.registerSource(originKey, bounds, cornerRadiusPx, floating)
            }
        }
        .graphicsLayer {
            alpha = if (state.isSourceHiddenAtDraw(originKey)) 0f else 1f
        }
}

/**
 * `NavDisplay` adapter over [GlassMorphOverlay] driven 1:1 by [LocalNavTransitionScope]'s
 * `relativeDepth`, preserving destination page composition via `movableContentOf` across settled
 * and transitioning phases.
 */
@Composable
fun GlassNavTransitionContainer(
    entryKey: NavKey,
    sourceIconContent: @Composable () -> Unit,
    glass: Boolean = true,
    fallbackOriginKey: NavKey? = null,
    targetCornerRadius: Dp = 0.dp,
    surfaceColor: Color = MiuixTheme.colorScheme.surface,
    style: GlassStyle = GlassDefaults.style(isInDarkTheme()),
    material: GlassMaterial = GlassPopupDefaults.material(),
    stroke: EdgeStroke? = GlassPopupDefaults.stroke(),
    content: @Composable () -> Unit,
) {
    val state = LocalGlassNavTransitionState.current
    val navScope = LocalNavTransitionScope.current
    val movablePage = remember { movableContentOf<@Composable () -> Unit> { inner -> inner() } }

    DisposableEffect(state, entryKey) {
        onDispose { state?.onDestinationDisposed(entryKey) }
    }

    val isTransitioning by remember(navScope) {
        derivedStateOf {
            val d = navScope.relativeDepth
            if (d > 0f) return@derivedStateOf false
            d < -REST_EPSILON || (navScope.isRunning && d < 0f)
        }
    }
    // Only override with fallbackOriginKey when that origin is actively registered; otherwise
    // keep backdrop, anchor, and source-hiding aligned on the intermediate entry's own origin.
    val overrideOrigin = if (navScope.change is NavChange.MultiPop) {
        state?.resolveRegisteredOrigin(fallbackOriginKey)
    } else {
        null
    }
    val progressProvider = remember(navScope) {
        { smoothEndpointProgress((1f + navScope.relativeDepth).coerceIn(0f, 1f)) }
    }

    SideEffect {
        if (state != null) {
            if (isTransitioning) {
                state.attachActiveTransition(entryKey, overrideOrigin, progressProvider)
            } else {
                state.detachActiveTransition(entryKey)
            }
        }
    }

    if (!isTransitioning || state == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            movablePage(content)
        }
        return
    }

    val backdrop = state.backdropForDestination(entryKey, overrideOrigin = overrideOrigin)
    val anchor = state.anchorForDestination(entryKey, overrideOrigin = overrideOrigin)
    val morphAnchor = remember(anchor, navScope) {
        GlassMorphAnchor(
            boundsProvider = {
                anchor?.boundsInWindow?.let { winRect ->
                    val origin = navScope.layoutPositionInWindow
                    Rect(
                        left = winRect.left - origin.x,
                        top = winRect.top - origin.y,
                        right = winRect.right - origin.x,
                        bottom = winRect.bottom - origin.y,
                    ).takeIf { it.isFinite && !it.isEmpty }
                }
            },
            cornerRadiusPx = anchor?.cornerRadiusPx ?: 0f,
            floating = anchor?.floating == true,
        )
    }

    GlassMorphOverlay(
        progressProvider = progressProvider,
        anchor = morphAnchor,
        backdrop = backdrop,
        sourceIconContent = sourceIconContent,
        appearance = GlassMorphDefaults.appearance(
            glass = glass,
            targetCornerRadius = targetCornerRadius,
            surfaceColor = surfaceColor,
            style = style,
            material = material,
            stroke = stroke,
        ),
        content = { movablePage(content) },
    )
}

private const val REST_EPSILON = 0.0005f
