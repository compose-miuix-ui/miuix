// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.sharedtransition.internal.BindActiveChildScope
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_CONTAINER_PROGRESS_EPSILON
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_CONTAINER_RECORDING_MIN_ALPHA
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedContainerHost
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.blockSharedExitInput
import top.yukonga.miuix.kmp.sharedtransition.internal.requireFractionRange
import kotlin.math.max
import kotlin.math.roundToInt

/** Default configuration values for [SharedAnimatedContent]. */
object SharedAnimatedContentDefaults {
    /** Default progress animation spec used when switching between states. */
    val AnimationSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = 420,
        easing = FastOutSlowInEasing,
    )
}

/**
 * Controls how non-shared content fades between the exiting (`lower`) and entering (`upper`)
 * scopes during a [SharedAnimatedContent] transition.
 *
 * Both alpha curves are pure functions of transition progress in `[0f, 1f]` so reversals and
 * scrubbing remain 1:1 reversible.
 */
@Immutable
class SharedAnimatedContentFade(
    val exitFadeStart: Float = 0f,
    val exitFadeEnd: Float = 0.5f,
    val enterFadeStart: Float = 0.25f,
    val enterFadeEnd: Float = 1f,
) {
    init {
        requireFractionRange(exitFadeStart, exitFadeEnd, "exitFade")
        requireFractionRange(enterFadeStart, enterFadeEnd, "enterFade")
    }

    internal fun evaluateLowerAlpha(progress: Float): Float {
        if (this == None) return 1f
        val p = progress.coerceIn(0f, 1f)
        if (p <= exitFadeStart) return 1f
        if (p >= exitFadeEnd) return 0f
        val span = exitFadeEnd - exitFadeStart
        if (span <= 0f) return if (p < exitFadeEnd) 1f else 0f
        return (1f - (p - exitFadeStart) / span).coerceIn(0f, 1f)
    }

    internal fun evaluateUpperAlpha(progress: Float): Float {
        if (this == None) return 1f
        val p = progress.coerceIn(0f, 1f)
        if (p <= enterFadeStart) return 0f
        if (p >= enterFadeEnd) return 1f
        val span = enterFadeEnd - enterFadeStart
        if (span <= 0f) return if (p >= enterFadeStart) 1f else 0f
        return ((p - enterFadeStart) / span).coerceIn(0f, 1f)
    }

    // Fields are validated finite in init, so raw bit equality matches data-class semantics.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SharedAnimatedContentFade) return false
        return exitFadeStart.toBits() == other.exitFadeStart.toBits() &&
            exitFadeEnd.toBits() == other.exitFadeEnd.toBits() &&
            enterFadeStart.toBits() == other.enterFadeStart.toBits() &&
            enterFadeEnd.toBits() == other.enterFadeEnd.toBits()
    }

    override fun hashCode(): Int {
        var result = exitFadeStart.toBits()
        result = 31 * result + exitFadeEnd.toBits()
        result = 31 * result + enterFadeStart.toBits()
        result = 31 * result + enterFadeEnd.toBits()
        return result
    }

    override fun toString(): String = "SharedAnimatedContentFade(" +
        "exitFadeStart=$exitFadeStart, exitFadeEnd=$exitFadeEnd, " +
        "enterFadeStart=$enterFadeStart, enterFadeEnd=$enterFadeEnd)"

    companion object {
        /** Overlapping fade matching [SharedBoundsSpec.Default]. */
        val Crossfade = SharedAnimatedContentFade(
            exitFadeStart = 0f,
            exitFadeEnd = 0.5f,
            enterFadeStart = 0.25f,
            enterFadeEnd = 1f,
        )

        /** Staggered fade matching [SharedBoundsSpec.ContainerTransform]. */
        val Sequential = SharedAnimatedContentFade(
            exitFadeStart = CONTAINER_TRANSFORM_EXIT_START,
            exitFadeEnd = CONTAINER_TRANSFORM_EXIT_END,
            enterFadeStart = CONTAINER_TRANSFORM_ENTER_START,
            enterFadeEnd = CONTAINER_TRANSFORM_ENTER_END,
        )

        /** Linear full-range crossfade across `0f..1f`. */
        val Overlap = SharedAnimatedContentFade(
            exitFadeStart = 0f,
            exitFadeEnd = 1f,
            enterFadeStart = 0f,
            enterFadeEnd = 1f,
        )

        /** Keeps both scopes fully opaque (useful when opaque shared bounds cover the area). */
        val None = SharedAnimatedContentFade(
            exitFadeStart = 1f,
            exitFadeEnd = 1f,
            enterFadeStart = 0f,
            enterFadeEnd = 0f,
        )
    }
}

internal enum class SharedContentDirection {
    Idle,
    Forward,
    Reverse,
}

internal data class SharedAnimatedContentSlot<S>(
    val state: S,
    val contentKey: Any,
    val scopeKey: Any,
)

/**
 * State controller for [SharedAnimatedContent] supporting declarative transitions, 1:1 mid-flight
 * reversals, three-way interruption, and continuous manual scrubbing via [seekTo].
 */
@OptIn(InternalSharedTransitionApi::class)
@Stable
class SharedAnimatedContentState<S> internal constructor(
    initialState: S,
    private val contentKeySelector: (S) -> Any?,
    private val onPrepareTransition: (fromScopeKey: Any, toScopeKey: Any) -> Unit,
    private val onScopeRemoved: (scopeKey: Any) -> Unit,
) {
    internal var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
    internal val sessionId: Any = Any()

    private val progressAnimatable = Animatable(0f)
    private var transitionGeneration: Long = 0L

    internal var lowerSlot by mutableStateOf(createSlot(initialState))
        private set

    internal var upperSlot by mutableStateOf<SharedAnimatedContentSlot<S>?>(null)
        private set

    internal var direction by mutableStateOf(SharedContentDirection.Idle)
        private set

    internal var isAnimating by mutableStateOf(false)
        private set

    /** Latest declarative transition plan; unchanged on same-key data updates so active animations survive. */
    internal var declarativePlan by mutableStateOf<TransitionPlan?>(null)
        private set

    /** Derived boolean so composition only reacts on active/idle flips, never per-frame. */
    private val isRunningState = derivedStateOf {
        upperSlot != null && (
            isAnimating ||
                progressAnimatable.value in SHARED_CONTAINER_PROGRESS_EPSILON..(1f - SHARED_CONTAINER_PROGRESS_EPSILON)
            )
    }

    /** Derived dominance flag used to block exiting-layer clicks and pick the active child scope. */
    private val isUpperDominantState = derivedStateOf {
        val upper = upperSlot != null
        if (!upper) {
            false
        } else {
            when (direction) {
                SharedContentDirection.Forward -> true
                SharedContentDirection.Reverse -> false
                SharedContentDirection.Idle -> progressAnimatable.value >= 0.5f
            }
        }
    }

    /** Currently active origin state (`lower` when settled or moving forward, `upper` when reversing). */
    val currentState: S
        get() = if (direction == SharedContentDirection.Reverse) {
            upperSlot?.state ?: lowerSlot.state
        } else {
            lowerSlot.state
        }

    /** Target state the container is currently settled on or transitioning toward. */
    val targetState: S
        get() {
            val upper = upperSlot ?: return lowerSlot.state
            return if (direction == SharedContentDirection.Reverse) lowerSlot.state else upper.state
        }

    /**
     * Continuous transition progress in `[0f, 1f]` between the lower (`0f`) and upper (`1f`)
     * mounted scopes. Equals `0f` when settled on a single state.
     */
    val progress: Float
        get() = progressAnimatable.value

    /** True while a shared transition is animating or scrubbed mid-flight. */
    val isRunning: Boolean
        get() = isRunningState.value

    /**
     * Returns the continuous presence weight of [state] in `[0f, 1f]` (`1f` when fully active,
     * `0f` when absent, smoothly interpolated across forward transitions, mid-flight reversals,
     * and manual scrubbing). Useful for driving linked indicators or sliders without jumps.
     */
    fun progressFor(state: S): Float {
        val key = normalizeContentKey(contentKeySelector(state))
        val upper = upperSlot ?: return if (lowerSlot.contentKey == key) 1f else 0f
        val p = progressAnimatable.value.coerceIn(0f, 1f)
        return when (key) {
            upper.contentKey -> p
            lowerSlot.contentKey -> 1f - p
            else -> 0f
        }
    }

    internal val isUpperDominant: Boolean
        get() = isUpperDominantState.value

    internal val progressProvider: () -> Float = { progressAnimatable.value }

    internal val activeChildScopeKey: Any
        get() {
            val upper = upperSlot ?: return lowerSlot.scopeKey
            return if (isUpperDominant) upper.scopeKey else lowerSlot.scopeKey
        }

    /** Animates smoothly to [targetState], reversing 1:1 if returning to the active origin state. */
    suspend fun animateTo(
        targetState: S,
        animationSpec: AnimationSpec<Float> = SharedAnimatedContentDefaults.AnimationSpec,
    ) {
        val plan = prepareTransitionPlan(targetState) ?: return
        runTransitionPlan(plan, animationSpec)
    }

    /**
     * Continuously scrubs between the current state and [targetState] at [fraction] in `[0f, 1f]`.
     *
     * Scrubbing back to `0f` unmounts the entering scope and releases its frozen snapshots;
     * scrubbing to `1f` pauses the active session with zero offscreen layers while keeping both
     * endpoints ready for immediate reverse scrubbing until [animateTo] or [snapTo] settles.
     */
    suspend fun seekTo(
        fraction: Float,
        targetState: S,
    ) {
        val clamped = if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)
        val targetKey = normalizeContentKey(contentKeySelector(targetState))
        val currentLower = lowerSlot
        val currentUpper = upperSlot

        if (targetKey == currentLower.contentKey) {
            lowerSlot = currentLower.copy(state = targetState)
            if (currentUpper != null) {
                transitionGeneration++
                isAnimating = false
                direction = SharedContentDirection.Idle
                progressAnimatable.snapTo(0f)
                upperSlot = null
                dispatchScopeRemoved(currentUpper.scopeKey)
            }
            return
        }

        if (clamped <= 0f) {
            transitionGeneration++
            isAnimating = false
            direction = SharedContentDirection.Idle
            progressAnimatable.snapTo(0f)
            if (currentUpper != null) {
                upperSlot = null
                dispatchScopeRemoved(currentUpper.scopeKey)
            }
            return
        }

        transitionGeneration++
        isAnimating = false
        direction = SharedContentDirection.Idle
        when {
            currentUpper == null -> {
                val nextUpper = createSlot(targetState, targetKey)
                dispatchPrepareTransition(currentLower.scopeKey, nextUpper.scopeKey)
                upperSlot = nextUpper
            }

            currentUpper.contentKey == targetKey -> {
                upperSlot = currentUpper.copy(state = targetState)
            }

            else -> {
                val discarded = currentUpper
                val nextUpper = createSlot(targetState, targetKey)
                dispatchPrepareTransition(currentLower.scopeKey, nextUpper.scopeKey)
                upperSlot = nextUpper
                dispatchScopeRemoved(discarded.scopeKey)
            }
        }
        progressAnimatable.snapTo(clamped)
    }

    /**
     * Continuously scrubs between [startState] (`0f`) and [endState] (`1f`) regardless of which
     * endpoint is currently settled, guaranteeing jump-free slider or gesture scrubbing in both
     * directions.
     */
    suspend fun seekBetween(
        startState: S,
        endState: S,
        fraction: Float,
    ) {
        val clamped = if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)
        val startKey = normalizeContentKey(contentKeySelector(startState))
        val endKey = normalizeContentKey(contentKeySelector(endState))
        if (lowerSlot.contentKey == endKey) {
            seekTo(fraction = 1f - clamped, targetState = startState)
        } else {
            if (lowerSlot.contentKey != startKey) {
                snapTo(startState)
            }
            seekTo(fraction = clamped, targetState = endState)
        }
    }

    /** Immediately settles onto [targetState] without running an animation. */
    suspend fun snapTo(targetState: S) {
        val targetKey = normalizeContentKey(contentKeySelector(targetState))
        val currentLower = lowerSlot
        val currentUpper = upperSlot
        transitionGeneration++
        isAnimating = false
        direction = SharedContentDirection.Idle
        progressAnimatable.snapTo(0f)

        when {
            targetKey == currentLower.contentKey -> {
                lowerSlot = currentLower.copy(state = targetState)
                if (currentUpper != null) {
                    upperSlot = null
                    dispatchScopeRemoved(currentUpper.scopeKey)
                }
            }

            currentUpper != null && targetKey == currentUpper.contentKey -> {
                lowerSlot = currentUpper.copy(state = targetState)
                upperSlot = null
                dispatchScopeRemoved(currentLower.scopeKey)
                // Release frozen source snapshots keyed by the promoted upper scope; it is now the
                // settled lower slot and will never be queried as an upper destination again.
                dispatchScopeRemoved(currentUpper.scopeKey)
            }

            else -> {
                val nextLower = createSlot(targetState, targetKey)
                lowerSlot = nextLower
                upperSlot = null
                dispatchScopeRemoved(currentLower.scopeKey)
                if (currentUpper != null) {
                    dispatchScopeRemoved(currentUpper.scopeKey)
                }
            }
        }
    }

    /**
     * Synchronously reconciles a declarative `targetState` change during composition so source
     * snapshots freeze before Frame 0 and no blank-frame flash occurs.
     */
    internal fun prepareDeclarativeTarget(targetState: S) {
        val plan = prepareTransitionPlan(targetState)
        if (plan != null) {
            declarativePlan = plan
        }
    }

    /**
     * Runs one transition plan. External cancellation without a superseding plan leaves progress
     * frozen mid-flight; callers should not cancel mid-animation.
     */
    internal suspend fun runTransitionPlan(
        plan: TransitionPlan,
        animationSpec: AnimationSpec<Float>,
    ) {
        if (plan.resetToZeroBeforeAnimate) {
            progressAnimatable.snapTo(0f)
        }
        val result = progressAnimatable.animateTo(
            targetValue = plan.targetProgress,
            animationSpec = animationSpec,
        )
        if (result.endReason == AnimationEndReason.Finished && transitionGeneration == plan.generation) {
            settleActiveTransition(plan.direction)
        }
    }

    /** Pure state-machine transition planner; also invoked directly by unit tests. */
    internal fun prepareTransitionPlan(targetState: S): TransitionPlan? {
        val targetKey = normalizeContentKey(contentKeySelector(targetState))
        val currentLower = lowerSlot
        val currentUpper = upperSlot

        if (currentUpper == null) {
            if (targetKey == currentLower.contentKey) {
                if (currentLower.state != targetState) {
                    lowerSlot = currentLower.copy(state = targetState)
                }
                return null
            }
            val nextUpper = createSlot(targetState, targetKey)
            dispatchPrepareTransition(currentLower.scopeKey, nextUpper.scopeKey)
            upperSlot = nextUpper
            direction = SharedContentDirection.Forward
            isAnimating = true
            val gen = ++transitionGeneration
            return TransitionPlan(
                generation = gen,
                direction = SharedContentDirection.Forward,
                targetProgress = 1f,
                resetToZeroBeforeAnimate = progressAnimatable.value != 0f,
            )
        }

        // Case 1: Reversing or retargeting back to the currently mounted lower scope (1:1 reversible).
        if (targetKey == currentLower.contentKey) {
            if (currentLower.state != targetState) {
                lowerSlot = currentLower.copy(state = targetState)
            }
            if (direction == SharedContentDirection.Reverse && isAnimating) {
                return null
            }
            direction = SharedContentDirection.Reverse
            isAnimating = true
            val gen = ++transitionGeneration
            return TransitionPlan(
                generation = gen,
                direction = SharedContentDirection.Reverse,
                targetProgress = 0f,
                resetToZeroBeforeAnimate = false,
            )
        }

        // Case 2: Updating or re-forwarding toward the currently mounted upper scope.
        if (targetKey == currentUpper.contentKey) {
            if (currentUpper.state != targetState) {
                upperSlot = currentUpper.copy(state = targetState)
            }
            if (direction == SharedContentDirection.Forward && isAnimating) {
                return null
            }
            direction = SharedContentDirection.Forward
            isAnimating = true
            val gen = ++transitionGeneration
            return TransitionPlan(
                generation = gen,
                direction = SharedContentDirection.Forward,
                targetProgress = 1f,
                resetToZeroBeforeAnimate = false,
            )
        }

        // Case 3: Three-way interruption (A -> B interrupted by C). Keep the closer mounted endpoint
        // as the new origin, discard the stale endpoint, and start a fresh flight to C.
        val keepUpperAsOrigin = direction == SharedContentDirection.Forward ||
            (direction == SharedContentDirection.Idle && progressAnimatable.value >= 0.5f)
        val newLower = if (keepUpperAsOrigin) currentUpper else currentLower
        val discarded = if (keepUpperAsOrigin) currentLower else currentUpper
        val nextUpper = createSlot(targetState, targetKey)

        dispatchPrepareTransition(newLower.scopeKey, nextUpper.scopeKey)
        lowerSlot = newLower
        upperSlot = nextUpper
        direction = SharedContentDirection.Forward
        isAnimating = true
        dispatchScopeRemoved(discarded.scopeKey)
        if (keepUpperAsOrigin) {
            // The promoted upper slot is now the origin of the new flight; clear its stale
            // destination-keyed frozen snapshots so its source layers are not retained while idle.
            coordinator?.onScopeRemoved(newLower.scopeKey)
        }
        val gen = ++transitionGeneration
        return TransitionPlan(
            generation = gen,
            direction = SharedContentDirection.Forward,
            targetProgress = 1f,
            resetToZeroBeforeAnimate = true,
        )
    }

    internal suspend fun settleActiveTransition(completedDirection: SharedContentDirection) {
        val currentLower = lowerSlot
        val currentUpper = upperSlot ?: run {
            isAnimating = false
            direction = SharedContentDirection.Idle
            return
        }
        when (completedDirection) {
            SharedContentDirection.Forward -> {
                lowerSlot = currentUpper
                upperSlot = null
                direction = SharedContentDirection.Idle
                isAnimating = false
                progressAnimatable.snapTo(0f)
                dispatchScopeRemoved(currentLower.scopeKey)
                // Release frozen snapshots keyed by the promoted upper scope so its source layers
                // and participant presence do not linger after settling.
                dispatchScopeRemoved(currentUpper.scopeKey)
            }

            SharedContentDirection.Reverse -> {
                upperSlot = null
                direction = SharedContentDirection.Idle
                isAnimating = false
                progressAnimatable.snapTo(0f)
                dispatchScopeRemoved(currentUpper.scopeKey)
            }

            SharedContentDirection.Idle -> {
                isAnimating = false
            }
        }
    }

    internal fun cleanupOnDispose(targetCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = coordinator) {
        val lowerKey = lowerSlot.scopeKey
        targetCoordinator?.onScopeRemoved(lowerKey)
        onScopeRemoved(lowerKey)
        upperSlot?.let { upper ->
            targetCoordinator?.onScopeRemoved(upper.scopeKey)
            onScopeRemoved(upper.scopeKey)
        }
    }

    private fun dispatchPrepareTransition(fromScopeKey: Any, toScopeKey: Any) {
        coordinator?.prepareTransition(fromScopeKey, toScopeKey)
        onPrepareTransition(fromScopeKey, toScopeKey)
    }

    private fun dispatchScopeRemoved(scopeKey: Any) {
        coordinator?.onScopeRemoved(scopeKey)
        onScopeRemoved(scopeKey)
    }

    private fun createSlot(
        state: S,
        normalizedKey: Any = normalizeContentKey(contentKeySelector(state)),
    ): SharedAnimatedContentSlot<S> = SharedAnimatedContentSlot(
        state = state,
        contentKey = normalizedKey,
        scopeKey = Any(),
    )

    internal data class TransitionPlan(
        val generation: Long,
        val direction: SharedContentDirection,
        val targetProgress: Float,
        val resetToZeroBeforeAnimate: Boolean,
    )
}

/**
 * Remembers a [SharedAnimatedContentState] for imperative animation or continuous scrubbing with
 * [SharedAnimatedContent].
 */
@Composable
fun <S> rememberSharedAnimatedContentState(
    initialState: S,
    contentKey: (targetState: S) -> Any? = { it },
): SharedAnimatedContentState<S> {
    val latestKeySelector by rememberUpdatedState(contentKey)
    return remember {
        SharedAnimatedContentState(
            initialState = initialState,
            contentKeySelector = { latestKeySelector(it) },
            onPrepareTransition = { _, _ -> },
            onScopeRemoved = {},
        )
    }
}

/**
 * High-level declarative container for mutually exclusive in-page state switches with automatic
 * shared-element and shared-bounds flights, analogous to Compose `AnimatedContent` without
 * `LookaheadScope`.
 *
 * Automatically manages [SharedTransitionScopeBox], synchronous snapshot freezing, active session
 * binding, 1:1 mid-flight reversal, three-way interruption, exit input blocking, and scope cleanup.
 * When placed inside an enclosing `NavDisplay`, `Scaffold`, or `SharedTransitionHost`, it reuses
 * the ancestor coordinator by default so child shared elements can also fly across outer screens.
 *
 * @param targetState state value to display; changes with a distinct [contentKey] trigger a flight.
 * @param modifier modifier applied to the outer container.
 * @param animationSpec animation spec driving the `[0f, 1f]` transition progress.
 * @param contentAlignment alignment of the active content within the container.
 * @param animateSize when `true` (default), smoothly interpolates container size between states
 *   while measuring both endpoints at their resting constraints so shared bounds stay drift-free.
 * @param contentFade crossfade curve applied to non-shared content during transitions.
 * @param isolateHost when `true`, always creates a private [SharedTransitionHost] instead of
 *   reusing an enclosing `NavDisplay` / `Scaffold` coordinator.
 * @param contentKey maps [targetState] to an identity key; updates sharing the same key recompose
 *   in place without launching a transition.
 * @param content composable content rendered for each state.
 */
@Composable
fun <S> SharedAnimatedContent(
    targetState: S,
    modifier: Modifier = Modifier,
    animationSpec: AnimationSpec<Float> = SharedAnimatedContentDefaults.AnimationSpec,
    contentAlignment: Alignment = Alignment.TopStart,
    animateSize: Boolean = true,
    contentFade: SharedAnimatedContentFade = SharedAnimatedContentFade.Crossfade,
    isolateHost: Boolean = false,
    contentKey: (targetState: S) -> Any? = { it },
    content: @Composable BoxScope.(targetState: S) -> Unit,
) {
    val state = rememberSharedAnimatedContentState(
        initialState = targetState,
        contentKey = contentKey,
    )
    SharedAnimatedContentInternal(
        state = state,
        declarativeTarget = DeclarativeTarget.Present(targetState),
        animationSpec = animationSpec,
        modifier = modifier,
        contentAlignment = contentAlignment,
        animateSize = animateSize,
        contentFade = contentFade,
        isolateHost = isolateHost,
        content = content,
    )
}

/**
 * State-driven overload of [SharedAnimatedContent] controlled via [SharedAnimatedContentState] for
 * imperative `animateTo`, `snapTo`, or continuous gesture / slider scrubbing via `seekTo`.
 */
@Composable
fun <S> SharedAnimatedContent(
    state: SharedAnimatedContentState<S>,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    animateSize: Boolean = true,
    contentFade: SharedAnimatedContentFade = SharedAnimatedContentFade.Crossfade,
    isolateHost: Boolean = false,
    content: @Composable BoxScope.(targetState: S) -> Unit,
) {
    SharedAnimatedContentInternal(
        state = state,
        declarativeTarget = DeclarativeTarget.None,
        animationSpec = SharedAnimatedContentDefaults.AnimationSpec,
        modifier = modifier,
        contentAlignment = contentAlignment,
        animateSize = animateSize,
        contentFade = contentFade,
        isolateHost = isolateHost,
        content = content,
    )
}

private sealed interface DeclarativeTarget<out S> {
    data object None : DeclarativeTarget<Nothing>
    data class Present<S>(val value: S) : DeclarativeTarget<S>
}

@OptIn(InternalSharedTransitionApi::class)
@Composable
private fun <S> SharedAnimatedContentInternal(
    state: SharedAnimatedContentState<S>,
    declarativeTarget: DeclarativeTarget<S>,
    animationSpec: AnimationSpec<Float>,
    contentAlignment: Alignment,
    animateSize: Boolean,
    contentFade: SharedAnimatedContentFade,
    isolateHost: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(targetState: S) -> Unit,
) {
    SharedContainerHost(
        modifier = modifier,
        contentAlignment = contentAlignment,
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

        if (declarativeTarget is DeclarativeTarget.Present) {
            val targetValue = declarativeTarget.value
            remember(state, targetValue) {
                Snapshot.withoutReadObservation {
                    state.prepareDeclarativeTarget(targetValue)
                }
            }
            val activePlan = state.declarativePlan
            LaunchedEffect(state, activePlan) {
                if (activePlan != null) {
                    state.runTransitionPlan(activePlan, animationSpec)
                }
            }
        }

        val lower = state.lowerSlot
        val upper = state.upperSlot
        val isTransitionActive = state.isRunning
        val upperDominant = state.isUpperDominant

        BindActiveChildScope(activeScopeKey = state.activeChildScopeKey)

        if (upper != null) {
            BindSharedTransition(
                active = isTransitionActive,
                sessionId = state.sessionId,
                lowerScopeKey = lower.scopeKey,
                upperScopeKey = upper.scopeKey,
                progressProvider = state.progressProvider,
            )
        }

        // Keep both settled (1 child) and transitioning (2 children) states inside the same Layout
        // node so Compose preserves child composition and remembered state when a transition settles.
        SharedAnimatedContentLayout(
            animateSize = animateSize && upper != null,
            progressProvider = state.progressProvider,
            contentAlignment = contentAlignment,
        ) {
            val slotCount = if (upper == null) 1 else 2
            for (index in 0 until slotCount) {
                val isUpper = index == 1
                val slot = if (isUpper) upper!! else lower
                key(slot.scopeKey) {
                    val blockInput = if (upper == null) {
                        false
                    } else if (isUpper) {
                        !upperDominant
                    } else {
                        upperDominant
                    }
                    SharedTransitionScopeBox(
                        scopeKey = slot.scopeKey,
                        contentModifier = Modifier
                            .blockSharedExitInput(blockInput)
                            .graphicsLayer {
                                if (upper == null) {
                                    alpha = 1f
                                } else {
                                    val p = state.progressProvider()
                                    val raw = if (isUpper) {
                                        contentFade.evaluateUpperAlpha(p)
                                    } else {
                                        contentFade.evaluateLowerAlpha(p)
                                    }
                                    alpha = if (isTransitionActive && raw <= 0f) {
                                        SHARED_CONTAINER_RECORDING_MIN_ALPHA
                                    } else {
                                        raw
                                    }
                                }
                            },
                        entryAlpha = {
                            if (upper == null) {
                                1f
                            } else {
                                val p = state.progressProvider()
                                if (isUpper) {
                                    contentFade.evaluateUpperAlpha(p)
                                } else {
                                    contentFade.evaluateLowerAlpha(p)
                                }
                            }
                        },
                        contentAlignment = contentAlignment,
                    ) {
                        content(slot.state)
                    }
                }
            }
        }
    }
}

/**
 * Unified single/dual-slot layout that preserves child subtree identity across settled and
 * transitioning phases. When two slots have different dimensions and [animateSize] is `true`,
 * measures both at resting constraints (preventing shared-bounds drift) and interpolates the
 * reported outer size across `[0f, 1f]`; when dimensions match, skips reading [progressProvider]
 * altogether so fixed-size transitions incur zero per-frame remeasurement.
 */
@Composable
private fun SharedAnimatedContentLayout(
    animateSize: Boolean,
    progressProvider: () -> Float,
    contentAlignment: Alignment,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = if (animateSize) Modifier.clipToBounds() else Modifier,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        }
        val lowerPlaceable = measurables[0].measure(constraints)
        if (measurables.size == 1) {
            val width = lowerPlaceable.width.coerceIn(constraints.minWidth, constraints.maxWidth)
            val height = lowerPlaceable.height.coerceIn(constraints.minHeight, constraints.maxHeight)
            val layoutSize = IntSize(width, height)
            return@Layout layout(width, height) {
                val pos = contentAlignment.align(
                    size = IntSize(lowerPlaceable.width, lowerPlaceable.height),
                    space = layoutSize,
                    layoutDirection = layoutDirection,
                )
                // `align(..., layoutDirection)` already mirrors for RTL; use `place` to avoid double-mirroring.
                lowerPlaceable.place(pos)
            }
        }

        val upperPlaceable = measurables[1].measure(constraints)
        val sameSize = lowerPlaceable.width == upperPlaceable.width && lowerPlaceable.height == upperPlaceable.height
        val width: Int
        val height: Int
        if (animateSize && !sameSize) {
            val p = progressProvider().coerceIn(0f, 1f)
            width = lerp(lowerPlaceable.width.toFloat(), upperPlaceable.width.toFloat(), p)
                .roundToInt()
                .coerceIn(constraints.minWidth, constraints.maxWidth)
            height = lerp(lowerPlaceable.height.toFloat(), upperPlaceable.height.toFloat(), p)
                .roundToInt()
                .coerceIn(constraints.minHeight, constraints.maxHeight)
        } else {
            width = max(lowerPlaceable.width, upperPlaceable.width).coerceIn(constraints.minWidth, constraints.maxWidth)
            height = max(lowerPlaceable.height, upperPlaceable.height).coerceIn(constraints.minHeight, constraints.maxHeight)
        }
        val layoutSize = IntSize(width, height)
        layout(width, height) {
            val lowerPos = contentAlignment.align(
                size = IntSize(lowerPlaceable.width, lowerPlaceable.height),
                space = layoutSize,
                layoutDirection = layoutDirection,
            )
            val upperPos = contentAlignment.align(
                size = IntSize(upperPlaceable.width, upperPlaceable.height),
                space = layoutSize,
                layoutDirection = layoutDirection,
            )
            // `align(..., layoutDirection)` already mirrors for RTL; use `place` to avoid double-mirroring.
            lowerPlaceable.place(lowerPos)
            upperPlaceable.place(upperPos)
        }
    }
}

private val NullContentKeySentinel: Any = Any()

private fun normalizeContentKey(rawKey: Any?): Any = rawKey ?: NullContentKeySentinel
