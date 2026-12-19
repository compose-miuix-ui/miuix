// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.asAndroidRuntimeShader

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal actual fun createRuntimeShaderRenderEffect(
    shader: RuntimeShader,
    uniformShaderName: String,
): RenderEffect = android.graphics.RenderEffect.createRuntimeShaderEffect(
    shader.asAndroidRuntimeShader(),
    uniformShaderName,
).asComposeRenderEffect()
