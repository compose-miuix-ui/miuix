// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition

/**
 * Legacy overload accepting a nullable [Shape] (`null` falls back to [NavTransitionDefaults.SourceShape]).
 *
 * Kept in a separate file to avoid a JVM platform declaration clash with the non-null [Shape] overload.
 */
@Deprecated(
    message = "Pass a non-null Shape (use NavTransitionDefaults.SourceShape instead of null).",
    replaceWith = ReplaceWith(
        "navTransitionSource(route = route, shape = shape ?: NavTransitionDefaults.SourceShape, containerColor = containerColor, sourceKey = sourceKey, contentTransition = contentTransition)",
        "top.yukonga.miuix.kmp.nav.transition.NavTransitionDefaults",
    ),
)
fun Modifier.navTransitionSource(
    route: NavKey,
    shape: Shape?,
    containerColor: Color = Color.Unspecified,
    sourceKey: String? = null,
    contentTransition: SharedContentTransition? = null,
): Modifier = navTransitionSource(
    route = route,
    shape = shape ?: NavTransitionDefaults.SourceShape,
    containerColor = containerColor,
    sourceKey = sourceKey,
    contentTransition = contentTransition,
)
