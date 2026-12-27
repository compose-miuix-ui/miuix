// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import top.yukonga.miuix.kmp.nav.core.NavPresentationState

/**
 * Maps an entry's presentation snapshot (its `isRemoving` flag) and continuous relative depth to
 * the maximum [Lifecycle.State] that entry's [androidx.lifecycle.LifecycleOwner] may reach, per
 * design doc §5.3:
 *
 * - top steady state -> [Lifecycle.State.RESUMED]
 * - covered layer    -> [Lifecycle.State.STARTED]
 * - being removed     -> [Lifecycle.State.CREATED]
 * - awaiting endpoint handoff -> [Lifecycle.State.CREATED]
 *
 * The `0.5` threshold splits "top" from "covered": a settled top sits at `d = 0` (RESUMED) while
 * the first covered layer sits at `d = 1` (STARTED). An incoming entry above the top
 * (`-1 < d < -0.5`, not removing) is STARTED while it slides in. At `d <= -1`, a host retained for
 * endpoint handoff stays CREATED so an interrupted exit can still reverse. DESTROYED is terminal:
 * [rememberLifecycleOwner] dispatches it when the host actually leaves composition, not when the
 * animation reaches an endpoint.
 *
 * While an uncommitted gesture owns the float ([gestureActive] — finger driving or a cancelled
 * gesture springing back to rest) the RESUMED window is additionally capped at STARTED: a finger
 * can hover and oscillate around the `+-0.5` thresholds without bound, or cross the midpoint and
 * then cancel, and a pure d-mapping would flap the two adjacent entries RESUMED<->STARTED or
 * briefly resume the covered entry during spring-back. Capping until commit or rest removes the
 * flap statelessly (no hysteresis memory) and makes RESUMED mean "committed top and interactive" —
 * an uncommitted gesture layer has its input blocked anyway. Programmatic transitions and
 * post-commit settles keep the midpoint promotion: their settle curves are monotonic,
 * single-crossing.
 *
 * @param presentation the entry's render-state snapshot; only [NavPresentationState.isRemoving] is
 *   read by this mapping (role does not affect the lifecycle ceiling).
 * @param d the entry's relative depth (`animatedTop - entryIndex`).
 * @param gestureActive whether an uncommitted gesture (finger follow or cancel settle) currently
 *   suppresses RESUMED promotion.
 * @return the lifecycle ceiling for this entry.
 */
internal fun navMaxLifecycleFor(presentation: NavPresentationState, d: Float, gestureActive: Boolean): Lifecycle.State = when {
    d <= -1f -> Lifecycle.State.CREATED
    presentation.isRemoving -> Lifecycle.State.CREATED
    d < -0.5f -> Lifecycle.State.STARTED
    d < 0.5f -> if (gestureActive) Lifecycle.State.STARTED else Lifecycle.State.RESUMED
    else -> Lifecycle.State.STARTED
}

/**
 * Remembers a per-entry [LifecycleOwner] whose maximum state is capped at [maxLifecycle].
 *
 * The returned owner is driven by [rememberLifecycleOwner], which keeps the lifecycle in sync with
 * the host composition (the platform/window lifecycle) but never exceeds [maxLifecycle]. Pass the
 * value computed by [navMaxLifecycleFor] so a covered or removing entry is held below RESUMED.
 *
 * @param maxLifecycle the lifecycle ceiling for this entry (see [navMaxLifecycleFor]).
 * @return a [LifecycleOwner] scoped to this entry.
 */
@Composable
internal fun rememberNavEntryLifecycleOwner(maxLifecycle: Lifecycle.State): LifecycleOwner = rememberLifecycleOwner(maxLifecycle = maxLifecycle)

/**
 * Provides [owner] as the [LocalLifecycleOwner] for [content], scoping lifecycle-aware APIs inside
 * an entry (e.g. `collectAsStateWithLifecycle`) to that entry's capped lifecycle.
 *
 * @param owner the per-entry lifecycle owner from [rememberNavEntryLifecycleOwner].
 * @param content the entry body that observes the scoped lifecycle.
 */
@Composable
internal fun ProvideNavEntryLifecycle(
    owner: LifecycleOwner,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLifecycleOwner provides owner, content = content)
}
