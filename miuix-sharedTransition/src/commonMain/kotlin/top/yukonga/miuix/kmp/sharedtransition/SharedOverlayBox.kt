// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import top.yukonga.miuix.kmp.sharedtransition.internal.BindActiveChildScope
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_CONTAINER_PROGRESS_EPSILON
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_CONTAINER_RECORDING_MIN_ALPHA
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedContainerHost
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.blockSharedExitInput

/** Default configuration values for [SharedOverlayBox]. */
object SharedOverlayBoxDefaults {
    /** Default progress animation spec used when expanding or collapsing the overlay. */
    val AnimationSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = 420,
        easing = FastOutSlowInEasing,
    )

    /** Default scrim color faded in behind the expanded overlay. */
    val ScrimColor: Color = Color.Black.copy(alpha = 0.45f)
}

/**
 * State controller for [SharedOverlayBox] managing an always-mounted base scope and an on-demand
 * overlay scope with 1:1 reversible animation and continuous [seekTo] scrubbing.
 */
@OptIn(InternalSharedTransitionApi::class)
@Stable
class SharedOverlayBoxState internal constructor(
    initialExpanded: Boolean,
    private val onPrepareTransition: (fromScopeKey: Any, toScopeKey: Any) -> Unit,
    private val onScopeRemoved: (scopeKey: Any) -> Unit,
) {
    internal var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
    internal val baseScopeKey: Any = Any()
    internal val overlayScopeKey: Any = Any()
    internal val sessionId: Any = Any()

    private val progressAnimatable = Animatable(if (initialExpanded) 1f else 0f)
    private var transitionGeneration: Long = 0L

    /** Whether the overlay's logical target state is expanded. */
    var isExpanded by mutableStateOf(initialExpanded)
        private set

    internal var isOverlayMounted by mutableStateOf(initialExpanded)
        private set

    internal var isAnimating by mutableStateOf(false)
        private set

    internal var declarativePlan by mutableStateOf<OverlayTransitionPlan?>(null)
        private set

    private val isRunningState = derivedStateOf {
        isOverlayMounted && (
            isAnimating ||
                progressAnimatable.value in SHARED_CONTAINER_PROGRESS_EPSILON..(1f - SHARED_CONTAINER_PROGRESS_EPSILON)
            )
    }

    private val isOverlayDominantState = derivedStateOf {
        isOverlayMounted && (isExpanded || progressAnimatable.value >= 0.5f)
    }

    /** Continuous expansion progress in `[0f, 1f]` (`0f` collapsed, `1f` expanded). */
    val progress: Float
        get() = progressAnimatable.value

    /** True while the overlay is animating or scrubbed between `0f` and `1f`. */
    val isRunning: Boolean
        get() = isRunningState.value

    internal val isOverlayDominant: Boolean
        get() = isOverlayDominantState.value

    internal val progressProvider: () -> Float = { progressAnimatable.value }

    internal val activeChildScopeKey: Any
        get() = if (isOverlayDominant) overlayScopeKey else baseScopeKey

    /** Expands the overlay smoothly to `1f`. */
    suspend fun expand(
        animationSpec: AnimationSpec<Float> = SharedOverlayBoxDefaults.AnimationSpec,
    ) = animateTo(expanded = true, animationSpec = animationSpec)

    /** Collapses the overlay smoothly back to `0f` and releases frozen snapshots. */
    suspend fun collapse(
        animationSpec: AnimationSpec<Float> = SharedOverlayBoxDefaults.AnimationSpec,
    ) = animateTo(expanded = false, animationSpec = animationSpec)

    /** Animates the overlay toward [expanded], reversing 1:1 if interrupted mid-flight. */
    suspend fun animateTo(
        expanded: Boolean,
        animationSpec: AnimationSpec<Float> = SharedOverlayBoxDefaults.AnimationSpec,
    ) {
        val plan = prepareTransitionPlan(expanded) ?: return
        runTransitionPlan(plan, animationSpec)
    }

    /**
     * Continuously scrubs the overlay expansion at [fraction] in `[0f, 1f]`.
     *
     * Scrubbing above `0f` mounts the overlay and freezes base snapshots automatically; scrubbing
     * back to `0f` unmounts the overlay and releases its frozen snapshots.
     */
    suspend fun seekTo(fraction: Float) {
        val clamped = if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)
        transitionGeneration++
        isAnimating = false
        if (clamped > 0f) {
            if (!isOverlayMounted) {
                dispatchPrepareTransition(baseScopeKey, overlayScopeKey)
                isOverlayMounted = true
            }
            isExpanded = clamped >= 0.5f
            progressAnimatable.snapTo(clamped)
        } else {
            isExpanded = false
            progressAnimatable.snapTo(0f)
            if (isOverlayMounted) {
                isOverlayMounted = false
                dispatchScopeRemoved(overlayScopeKey)
            }
        }
    }

    /** Immediately snaps the overlay to [expanded] without animation. */
    suspend fun snapTo(expanded: Boolean) {
        transitionGeneration++
        isAnimating = false
        isExpanded = expanded
        if (expanded) {
            if (!isOverlayMounted) {
                isOverlayMounted = true
            }
            progressAnimatable.snapTo(1f)
        } else {
            progressAnimatable.snapTo(0f)
            if (isOverlayMounted) {
                isOverlayMounted = false
                dispatchScopeRemoved(overlayScopeKey)
            }
        }
    }

    internal fun prepareDeclarativeTarget(expanded: Boolean) {
        val plan = prepareTransitionPlan(expanded)
        if (plan != null) {
            declarativePlan = plan
        }
    }

    internal fun prepareTransitionPlan(expanded: Boolean): OverlayTransitionPlan? {
        val targetProgress = if (expanded) 1f else 0f
        if (expanded) {
            val alreadySettled = isExpanded && isOverlayMounted && !isAnimating &&
                progressAnimatable.value >= 1f - SHARED_CONTAINER_PROGRESS_EPSILON
            if (alreadySettled) return null
            if (!isOverlayMounted) {
                dispatchPrepareTransition(baseScopeKey, overlayScopeKey)
                isOverlayMounted = true
            }
            isExpanded = true
            isAnimating = true
            return OverlayTransitionPlan(
                generation = ++transitionGeneration,
                targetExpanded = true,
                targetProgress = targetProgress,
            )
        } else {
            val alreadyCollapsed = !isExpanded && !isOverlayMounted && !isAnimating &&
                progressAnimatable.value <= SHARED_CONTAINER_PROGRESS_EPSILON
            if (alreadyCollapsed) return null
            isExpanded = false
            if (!isOverlayMounted) {
                isAnimating = false
                return null
            }
            isAnimating = true
            return OverlayTransitionPlan(
                generation = ++transitionGeneration,
                targetExpanded = false,
                targetProgress = targetProgress,
            )
        }
    }

    /**
     * Runs one transition plan. External cancellation without a superseding plan leaves progress
     * frozen mid-flight; callers should not cancel mid-animation.
     */
    internal suspend fun runTransitionPlan(
        plan: OverlayTransitionPlan,
        animationSpec: AnimationSpec<Float>,
    ) {
        val result = progressAnimatable.animateTo(
            targetValue = plan.targetProgress,
            animationSpec = animationSpec,
        )
        if (result.endReason == AnimationEndReason.Finished && transitionGeneration == plan.generation) {
            settleTransition(plan.targetExpanded)
        }
    }

    internal suspend fun settleTransition(targetExpanded: Boolean) {
        isAnimating = false
        if (!targetExpanded) {
            progressAnimatable.snapTo(0f)
            if (isOverlayMounted) {
                isOverlayMounted = false
                dispatchScopeRemoved(overlayScopeKey)
            }
        }
    }

    internal fun cleanupOnDispose(targetCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = coordinator) {
        targetCoordinator?.onScopeRemoved(overlayScopeKey)
        onScopeRemoved(overlayScopeKey)
    }

    private fun dispatchPrepareTransition(fromScopeKey: Any, toScopeKey: Any) {
        coordinator?.prepareTransition(fromScopeKey, toScopeKey)
        onPrepareTransition(fromScopeKey, toScopeKey)
    }

    private fun dispatchScopeRemoved(scopeKey: Any) {
        coordinator?.onScopeRemoved(scopeKey)
        onScopeRemoved(scopeKey)
    }

    internal data class OverlayTransitionPlan(
        val generation: Long,
        val targetExpanded: Boolean,
        val targetProgress: Float,
    )
}

/**
 * Remembers a [SharedOverlayBoxState] for imperative expand/collapse or continuous scrubbing with
 * [SharedOverlayBox].
 */
@Composable
fun rememberSharedOverlayBoxState(
    initialExpanded: Boolean = false,
): SharedOverlayBoxState = remember {
    SharedOverlayBoxState(
        initialExpanded = initialExpanded,
        onPrepareTransition = { _, _ -> },
        onScopeRemoved = {},
    )
}

/**
 * High-level container for in-page overlay expansion where the base [content] stays mounted and
 * visible underneath an optional scrim while [overlay] expands and collapses with automatic
 * shared-element / shared-bounds flights.
 *
 * Automatically manages base and overlay [SharedTransitionScopeBox]es, synchronous snapshot
 * freezing, `hideLowerWhenSettled`, scrim fade/dismiss, 1:1 reversible interruption, and scope
 * cleanup. Reuses an enclosing `NavDisplay` / `Scaffold` / `SharedTransitionHost` coordinator by
 * default unless [isolateHost] is `true`.
 *
 * @param expanded whether the [overlay] is expanded.
 * @param modifier modifier applied to the outer container.
 * @param onDismissRequest optional callback invoked when the user taps outside [overlay] (even when
 *   [scrimColor] is transparent or unspecified).
 * @param scrimColor backdrop scrim tinted over [content] proportionally to expansion progress; pass
 *   [Color.Transparent] or [Color.Unspecified] to hide the tinted backdrop while still honoring
 *   [onDismissRequest] when provided.
 * @param animationSpec animation spec driving the `[0f, 1f]` expansion progress.
 * @param overlayAlignment default alignment for children inside [overlay].
 * @param overlayFade when `true`, fades non-shared content inside [overlay] proportionally to
 *   expansion progress.
 * @param hideLowerWhenSettled when `true` (default), keeps matched base endpoints hidden in place
 *   while [overlay] stays settled open so translucent scrims never reveal duplicate source items.
 * @param isolateHost when `true`, always creates a private [SharedTransitionHost] instead of
 *   reusing an ancestor coordinator.
 * @param overlay composable content displayed above [content] when expanded or transitioning.
 * @param content persistent base layer content.
 */
@Composable
fun SharedOverlayBox(
    expanded: Boolean,
    overlay: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    onDismissRequest: (() -> Unit)? = null,
    scrimColor: Color = SharedOverlayBoxDefaults.ScrimColor,
    animationSpec: AnimationSpec<Float> = SharedOverlayBoxDefaults.AnimationSpec,
    overlayAlignment: Alignment = Alignment.Center,
    overlayFade: Boolean = false,
    hideLowerWhenSettled: Boolean = true,
    isolateHost: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberSharedOverlayBoxState(initialExpanded = expanded)
    SharedOverlayBoxInternal(
        state = state,
        declarativeExpanded = expanded,
        animationSpec = animationSpec,
        overlay = overlay,
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        scrimColor = scrimColor,
        overlayAlignment = overlayAlignment,
        overlayFade = overlayFade,
        hideLowerWhenSettled = hideLowerWhenSettled,
        isolateHost = isolateHost,
        content = content,
    )
}

/**
 * State-driven overload of [SharedOverlayBox] controlled via [SharedOverlayBoxState] for imperative
 * `expand`/`collapse`/`animateTo` or continuous scrubbing via `seekTo`.
 */
@Composable
fun SharedOverlayBox(
    state: SharedOverlayBoxState,
    overlay: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    onDismissRequest: (() -> Unit)? = null,
    scrimColor: Color = SharedOverlayBoxDefaults.ScrimColor,
    overlayAlignment: Alignment = Alignment.Center,
    overlayFade: Boolean = false,
    hideLowerWhenSettled: Boolean = true,
    isolateHost: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    SharedOverlayBoxInternal(
        state = state,
        declarativeExpanded = null,
        animationSpec = SharedOverlayBoxDefaults.AnimationSpec,
        overlay = overlay,
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        scrimColor = scrimColor,
        overlayAlignment = overlayAlignment,
        overlayFade = overlayFade,
        hideLowerWhenSettled = hideLowerWhenSettled,
        isolateHost = isolateHost,
        content = content,
    )
}

@OptIn(InternalSharedTransitionApi::class)
@Composable
private fun SharedOverlayBoxInternal(
    state: SharedOverlayBoxState,
    declarativeExpanded: Boolean?,
    animationSpec: AnimationSpec<Float>,
    overlay: @Composable BoxScope.() -> Unit,
    onDismissRequest: (() -> Unit)?,
    scrimColor: Color,
    overlayAlignment: Alignment,
    overlayFade: Boolean,
    hideLowerWhenSettled: Boolean,
    isolateHost: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    SharedContainerHost(
        modifier = modifier,
        isolateHost = isolateHost,
    ) {
        val coordinator = LocalSharedTransitionCoordinator.current
        // Bind coordinator synchronously before prepareDeclarativeTarget so Frame 0 freeze sees it.
        state.coordinator = coordinator
        SideEffect {
            state.coordinator = coordinator
        }
        DisposableEffect(state, coordinator) {
            val boundCoordinator = coordinator
            onDispose {
                state.cleanupOnDispose(boundCoordinator)
                if (state.coordinator === boundCoordinator) {
                    state.coordinator = null
                }
            }
        }

        if (declarativeExpanded != null) {
            remember(state, declarativeExpanded) {
                Snapshot.withoutReadObservation {
                    state.prepareDeclarativeTarget(declarativeExpanded)
                }
            }
            val activePlan = state.declarativePlan
            LaunchedEffect(state, activePlan) {
                if (activePlan != null) {
                    state.runTransitionPlan(activePlan, animationSpec)
                }
            }
        }

        val overlayMounted = state.isOverlayMounted
        val isTransitionActive = state.isRunning
        val overlayDominant = state.isOverlayDominant

        BindActiveChildScope(activeScopeKey = state.activeChildScopeKey)

        SharedTransitionScopeBox(
            scopeKey = state.baseScopeKey,
            content = content,
        )

        if (overlayMounted) {
            val hasVisibleScrim = scrimColor.isSpecified && scrimColor.alpha > 0f
            // Mount the backdrop container whenever a tinted scrim or dismiss handler is requested;
            // keep non-modal pass-through when both are absent.
            if (hasVisibleScrim || onDismissRequest != null) {
                val scrimInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (hasVisibleScrim) {
                                Modifier
                                    .graphicsLayer { alpha = state.progressProvider().coerceIn(0f, 1f) }
                                    .background(scrimColor)
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (onDismissRequest != null) {
                                Modifier.clickable(
                                    interactionSource = scrimInteraction,
                                    indication = null,
                                    onClick = onDismissRequest,
                                )
                            } else {
                                Modifier
                            },
                        ),
                )
            }

            SharedTransitionScopeBox(
                scopeKey = state.overlayScopeKey,
                modifier = Modifier.matchParentSize(),
                contentModifier = Modifier
                    .blockSharedExitInput(!overlayDominant)
                    .then(
                        if (overlayFade) {
                            Modifier.graphicsLayer {
                                val raw = state.progressProvider().coerceIn(0f, 1f)
                                alpha = if (isTransitionActive && raw <= 0f) {
                                    SHARED_CONTAINER_RECORDING_MIN_ALPHA
                                } else {
                                    raw
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
                entryAlpha = { if (overlayFade) state.progressProvider().coerceIn(0f, 1f) else 1f },
                contentAlignment = overlayAlignment,
                content = overlay,
            )

            BindSharedTransition(
                active = isTransitionActive,
                sessionId = state.sessionId,
                lowerScopeKey = state.baseScopeKey,
                upperScopeKey = state.overlayScopeKey,
                progressProvider = state.progressProvider,
                hideLowerWhenSettled = hideLowerWhenSettled,
            )
        }
    }
}
