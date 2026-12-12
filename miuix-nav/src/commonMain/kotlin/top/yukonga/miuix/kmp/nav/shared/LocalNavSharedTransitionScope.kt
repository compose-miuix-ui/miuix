// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * The [NavSharedTransitionScope] provided automatically by the enclosing
 * [top.yukonga.miuix.kmp.nav.core.NavDisplay].
 *
 * Nested [top.yukonga.miuix.kmp.nav.core.NavDisplay] instances override this local with their own
 * isolated scope so inner shared elements match and render inside the inner display's overlay.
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
