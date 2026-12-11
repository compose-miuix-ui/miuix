// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asSkiaPath
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.PathBuilder
import org.jetbrains.skia.PathOp
import org.jetbrains.skia.PathUtils
import org.jetbrains.skia.Path as SkiaPath

internal actual fun createSquircleInnerStroke(): (Path, Float) -> Path? {
    val paint = Paint().apply { mode = PaintMode.STROKE }
    val builder = PathBuilder()
    return innerStroke@{ outline, strokeWidth ->
        val nativeOutline = outline.asSkiaPath()
        paint.strokeWidth = strokeWidth
        builder.reset()
        if (!PathUtils.fillPathWithPaint(nativeOutline, paint, builder)) return@innerStroke null
        val stroke = builder.detach()
        try {
            SkiaPath.makeCombining(stroke, nativeOutline, PathOp.INTERSECT)?.asComposePath()
        } finally {
            stroke.close()
        }
    }
}
