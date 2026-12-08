// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.interfaces

/**
 * Marks Miuix Styles APIs as experimental.
 *
 * These APIs build on Compose Foundation's experimental Styles engine (`StyleResolver`,
 * `CustomStyle`, `stylePropertyOf`, `styleLocalOf`) and remain subject to change as upstream
 * Styles APIs evolve.
 */
@Suppress("ExperimentalAnnotationRetention")
@RequiresOptIn(
    message = "This Style API is experimental and builds on Compose Foundation's experimental Styles engine. It may change without notice.",
    level = RequiresOptIn.Level.WARNING,
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
)
annotation class ExperimentalStyleApi
