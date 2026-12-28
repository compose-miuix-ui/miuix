// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi

actual fun isRenderEffectSupported(): Boolean = true

@InternalGraphicsResourceApi
actual fun isOffscreenLayerCached(): Boolean = false

@InternalGraphicsResourceApi
actual fun prefersAnalyticPathRendering(): Boolean = true
