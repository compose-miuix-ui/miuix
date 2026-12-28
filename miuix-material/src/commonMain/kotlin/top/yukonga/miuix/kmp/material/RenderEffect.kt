// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi

/** True if the current platform supports [androidx.compose.ui.graphics.RenderEffect]-based effects. */
expect fun isRenderEffectSupported(): Boolean

/**
 * True when [androidx.compose.ui.graphics.CompositingStrategy.Offscreen] caches a persistent
 * GPU texture across frames (Android HWUI). False on Skiko, where Offscreen layers replay via
 * `SkCanvas::saveLayer` on every frame.
 */
@InternalGraphicsResourceApi
expect fun isOffscreenLayerCached(): Boolean

/**
 * True when direct analytic path fills and clips outperform per-pixel runtime shaders or
 * `PathOp.INTERSECT` (Skiko). False on Android HWUI, where runtime shaders and pre-intersected
 * paths avoid per-frame tessellation and software clipping overhead.
 */
@InternalGraphicsResourceApi
expect fun prefersAnalyticPathRendering(): Boolean
