// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import top.yukonga.miuix.kmp.nav.shared.internal.NavSharedTransitionScopeImpl

/**
 * The [NavSharedTransitionScope] provided automatically by the enclosing
 * [top.yukonga.miuix.kmp.nav.core.NavDisplay].
 *
 * Nested [top.yukonga.miuix.kmp.nav.core.NavDisplay] instances override this local with their own
 * isolated scope so inner shared elements match and render inside the inner display's overlay.
 *
 * For declaring shared elements without manually reading this scope, prefer the top-level
 * [navSharedElement] and [navSharedBounds] modifiers directly.
 *
 * Accessing this local outside a [top.yukonga.miuix.kmp.nav.core.NavDisplay] is an error.
 */
val LocalNavSharedTransitionScope: ProvidableCompositionLocal<NavSharedTransitionScope> =
    compositionLocalOf {
        error(
            "Unexpected access to LocalNavSharedTransitionScope. Access it only inside a " +
                "NavDisplay.",
        )
    }

internal val LocalNavSharedTransitionScopeOrNull: ProvidableCompositionLocal<NavSharedTransitionScopeImpl?> =
    compositionLocalOf { null }
