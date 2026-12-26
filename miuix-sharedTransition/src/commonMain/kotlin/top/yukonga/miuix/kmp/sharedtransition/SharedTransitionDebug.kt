// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * Enables optional visual diagnostics for shared transitions across `SharedTransitionOverlay` and
 * shared modifiers.
 *
 * When `true`:
 * - `SharedTransitionOverlay` draws paired/unpaired element bounds, resting start/end landing
 *   frames, active viewport clip regions (`Modifier.sharedClipBounds`), and key labels.
 * - Shared modifiers placed outside any shared-transition host or scope (such as inside a
 *   `WindowDialog` or a root without `SharedTransitionHost`/`Scaffold`/`NavDisplay`) draw an
 *   in-place warning border so silent no-op misconfigurations are immediately visible.
 *
 * Defaults to `false` with zero idle allocation, recomposition, or draw overhead.
 */
val LocalSharedTransitionDebug: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
