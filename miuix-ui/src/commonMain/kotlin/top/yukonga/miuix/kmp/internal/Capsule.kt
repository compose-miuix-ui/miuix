// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled

@Composable
@ReadOnlyComposable
internal fun Modifier.clipCapsule(): Modifier = clip(if (isSquircleEnabled()) GlassCapsule else CircleShape)
