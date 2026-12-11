// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import android.graphics.Paint
import android.graphics.Path.Op
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath

internal actual fun createSquircleInnerStroke(): (Path, Float) -> Path? {
    val paint = Paint().apply { style = Paint.Style.STROKE }
    val fill = Path()
    val nativeFill = fill.asAndroidPath()
    return { outline, strokeWidth ->
        val nativeOutline = outline.asAndroidPath()
        paint.strokeWidth = strokeWidth
        // Intersect the actual stroke region rather than offsetting the curve: wide strokes
        // can meet themselves on the inside and need not have a separate inner contour.
        if (paint.getFillPath(nativeOutline, nativeFill) && nativeFill.op(nativeOutline, Op.INTERSECT)) {
            fill
        } else {
            null
        }
    }
}
