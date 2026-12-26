// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

/**
 * Marks [MiuixStyle] resolution internals shared with Miuix companion modules (such as
 * `miuix-glass`) that render custom-drawn components.
 *
 * These APIs are not part of the public contract and may change without notice.
 */
@RequiresOptIn(
    message = "This is an internal Miuix style API shared with Miuix companion modules. It may change without notice.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
)
annotation class InternalMiuixStyleApi
