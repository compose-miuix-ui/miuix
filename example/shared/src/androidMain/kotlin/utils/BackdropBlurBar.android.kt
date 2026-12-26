// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package utils

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

private const val NATIVE_BACKDROP_MAJOR_SDK = 37
private const val NATIVE_BACKDROP_MINOR_SDK = 2

@SuppressLint("NewApi")
actual fun isNativeBackdropBlurSupported(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return false
    val fullSdk = Build.VERSION.SDK_INT_FULL
    val major = Build.getMajorSdkVersion(fullSdk)
    val minor = Build.getMinorSdkVersion(fullSdk)
    return major > NATIVE_BACKDROP_MAJOR_SDK ||
        (major == NATIVE_BACKDROP_MAJOR_SDK && minor >= NATIVE_BACKDROP_MINOR_SDK)
}

actual fun Modifier.nativeBackdropBlur(
    blurRadius: Dp,
    tintColor: Color,
): Modifier = if (isNativeBackdropBlurSupported()) {
    this then NativeBackdropBlurElement(
        blurRadius = blurRadius,
        tintColor = tintColor,
    )
} else {
    this.background(tintColor)
}

private data class NativeBackdropBlurElement(
    val blurRadius: Dp,
    val tintColor: Color,
) : ModifierNodeElement<NativeBackdropBlurNode>() {
    override fun create(): NativeBackdropBlurNode = NativeBackdropBlurNode(blurRadius, tintColor)

    override fun update(node: NativeBackdropBlurNode) {
        node.update(blurRadius, tintColor)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "nativeBackdropBlur"
        properties["blurRadius"] = blurRadius
        properties["tintColor"] = tintColor
    }
}

@SuppressLint("NewApi")
private class NativeBackdropBlurNode(
    private var blurRadius: Dp,
    private var tintColor: Color,
) : Modifier.Node(),
    DrawModifierNode {
    private val renderNode = RenderNode("SharedDemoBackdropBlur")
    private var lastRadiusPx: Float = Float.NaN
    private var lastWidth: Int = -1
    private var lastHeight: Int = -1
    private var lastTintArgb: Int = 0

    fun update(blurRadius: Dp, tintColor: Color) {
        if (this.blurRadius != blurRadius || this.tintColor != tintColor) {
            this.blurRadius = blurRadius
            this.tintColor = tintColor
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val width = size.width.roundToInt()
        val height = size.height.roundToInt()
        if (width <= 0 || height <= 0) {
            drawContent()
            return
        }
        val nativeCanvas = drawContext.canvas.nativeCanvas
        if (!nativeCanvas.isHardwareAccelerated) {
            drawRect(tintColor)
            drawContent()
            return
        }

        val radiusPx = blurRadius.toPx().coerceAtLeast(0f)
        if (lastRadiusPx != radiusPx) {
            lastRadiusPx = radiusPx
            val effect = if (radiusPx > 0.5f) {
                RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
            } else {
                null
            }
            renderNode.setBackdropRenderEffect(effect)
        }

        val tintArgb = tintColor.toArgb()
        if (lastWidth != width || lastHeight != height || lastTintArgb != tintArgb || !renderNode.hasDisplayList()) {
            lastWidth = width
            lastHeight = height
            lastTintArgb = tintArgb
            renderNode.setPosition(0, 0, width, height)
            renderNode.clipToBounds = true
            val recordingCanvas = renderNode.beginRecording(width, height)
            try {
                recordingCanvas.drawColor(tintArgb)
            } finally {
                renderNode.endRecording()
            }
        }

        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRenderNode(renderNode)
        }
        drawContent()
    }

    override fun onReset() {
        releaseRenderNode()
    }

    override fun onDetach() {
        releaseRenderNode()
    }

    private fun releaseRenderNode() {
        renderNode.setBackdropRenderEffect(null)
        renderNode.discardDisplayList()
        lastRadiusPx = Float.NaN
        lastWidth = -1
        lastHeight = -1
        lastTintArgb = 0
    }
}
