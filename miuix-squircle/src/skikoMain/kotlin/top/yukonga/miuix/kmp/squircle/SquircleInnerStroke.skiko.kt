// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.graphics.Path

// Skiko uses analytic clipPath + double-width stroke instead of PathOp.INTERSECT.
internal actual fun createSquircleInnerStroke(): (Path, Float) -> Path? = { _, _ -> null }
