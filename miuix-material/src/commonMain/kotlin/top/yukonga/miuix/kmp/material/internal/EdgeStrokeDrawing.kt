// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material.internal

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceAtMost
import top.yukonga.miuix.kmp.material.DefaultRuntimeShaderCache
import top.yukonga.miuix.kmp.material.EdgeLightSource
import top.yukonga.miuix.kmp.material.EdgePeak
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.ShaderBrushCache
import top.yukonga.miuix.kmp.material.asBrush
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.material.setGlassSilhouetteRadiiUniforms
import top.yukonga.miuix.kmp.material.setSilhouetteRadiiUniforms
import top.yukonga.miuix.kmp.material.withNormalizedGlassRadii
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * One cache for the material's own shaders: they are few, hold only a compiled program, and do not
 * depend on any composition.
 */
internal val sharedShaderCache: DefaultRuntimeShaderCache = DefaultRuntimeShaderCache()

/** Reference origin (in normalized UV) used to convert an [EdgeLightSource] into a 3D direction. */
internal const val LIGHT_REF_X = 0.5f
internal const val LIGHT_REF_Y = 0.7f

/**
 * Paints [stroke] along [shape]'s silhouette using the corresponding distance field.
 */
internal fun DrawScope.drawEdgeStrokeShape(
    shape: CornerBasedShape,
    stroke: EdgeStroke,
    alpha: Float,
    brushCache: ShaderBrushCache? = null,
) {
    if (stroke.width.value <= 0f || alpha <= 0f) return
    if (!isRuntimeShaderSupported()) return
    val widthPx = size.width
    val heightPx = size.height
    if (widthPx <= 0f || heightPx <= 0f) return

    val ts = shape.topStart.toPx(size, this)
    val te = shape.topEnd.toPx(size, this)
    val be = shape.bottomEnd.toPx(size, this)
    val bs = shape.bottomStart.toPx(size, this)
    val brush = if (brushCache != null) {
        brushCache.obtainResolved(this, shape, ts, te, be, bs, alpha, stroke = stroke) {
            buildEdgeStrokeBrush(shape, ts, te, be, bs, widthPx, heightPx, stroke, alpha)
        }
    } else {
        buildEdgeStrokeBrush(shape, ts, te, be, bs, widthPx, heightPx, stroke, alpha)
    }

    val strokeBand = maxOf(
        (stroke.width.toPx() + 0.5f).fastCoerceAtMost(minOf(widthPx, heightPx) * 0.5f),
        stroke.bevel.toPx() + 0.5f,
    )
    drawPerimeterShaderRects(
        brush = brush,
        blendMode = stroke.blendMode,
        shape = shape,
        topStart = ts,
        topEnd = te,
        bottomEnd = be,
        bottomStart = bs,
        straightBandPx = strokeBand,
    )
}

/**
 * Draws [brush] over the non-overlapping perimeter strips and corner tiles where an edge/rim
 * shader can emit non-zero alpha, skipping the unlit flat interior. Falls back to a single
 * full-size rect when [blendMode] modifies dst for transparent src (e.g. [BlendMode.Clear]) or
 * when the corners cover the full surface.
 */
internal fun DrawScope.drawPerimeterShaderRects(
    brush: ShaderBrush,
    blendMode: BlendMode,
    shape: CornerBasedShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    straightBandPx: Float,
    alpha: Float = 1f,
) {
    val w = size.width
    val h = size.height
    // Only additive Plus is guaranteed seam-free along AA-shared strip boundaries under fractional
    // sizes, scroll translations, or scales (0.37*src + 0.63*src == 1.0*src).
    if (blendMode != BlendMode.Plus) {
        drawRect(brush = brush, alpha = alpha, blendMode = blendMode)
        return
    }
    val band = (ceil(straightBandPx) + 2f).fastCoerceAtMost(minOf(w, h) * 0.5f)
    if (band * 2f >= w || band * 2f >= h) {
        drawRect(brush = brush, alpha = alpha, blendMode = blendMode)
        return
    }
    val extension = (shape as? GlassShape)?.extension ?: 1f
    val direction = when (shape) {
        is GlassShape -> shape.cornerDirection(layoutDirection)
        is AbsoluteRoundedCornerShape -> LayoutDirection.Ltr
        else -> layoutDirection
    }
    val isLtr = direction == LayoutDirection.Ltr
    val halfW = w * 0.5f
    val halfH = h * 0.5f
    var tl = 0f
    var tr = 0f
    var br = 0f
    var bl = 0f
    if (shape is GlassShape) {
        withNormalizedGlassRadii(size, topStart, topEnd, bottomEnd, bottomStart) { r0, r1, r2, r3 ->
            tl = if (isLtr) r0 else r1
            tr = if (isLtr) r1 else r0
            br = if (isLtr) r2 else r3
            bl = if (isLtr) r3 else r2
        }
    } else {
        // Non-GlassShape strokes use setSilhouetteRadiiUniforms, which clamps each corner to halfMin independently.
        val halfMin = minOf(halfW, halfH)
        tl = (if (isLtr) topStart else topEnd).coerceIn(0f, halfMin)
        tr = (if (isLtr) topEnd else topStart).coerceIn(0f, halfMin)
        br = (if (isLtr) bottomEnd else bottomStart).coerceIn(0f, halfMin)
        bl = (if (isLtr) bottomStart else bottomEnd).coerceIn(0f, halfMin)
    }
    fun cornerExtent(radius: Float, halfAxis: Float): Float {
        if (radius <= 0f) return band
        val span = if (extension > 1f) {
            minOf(radius * extension, radius + (halfAxis - radius) * 0.5f)
        } else {
            radius
        }
        return maxOf(band, ceil(span) + 2f).fastCoerceAtMost(halfAxis)
    }

    val tlX = cornerExtent(tl, halfW)
    val tlY = cornerExtent(tl, halfH)
    val trX = cornerExtent(tr, halfW)
    val trY = cornerExtent(tr, halfH)
    val brX = cornerExtent(br, halfW)
    val brY = cornerExtent(br, halfH)
    val blX = cornerExtent(bl, halfW)
    val blY = cornerExtent(bl, halfH)

    val topH = maxOf(tlY, trY).fastCoerceAtMost(h)
    val botH = maxOf(blY, brY).fastCoerceAtMost(h)

    fun emit(left: Float, top: Float, right: Float, bottom: Float) {
        if (left < right && top < bottom) {
            drawRect(
                brush = brush,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
                alpha = alpha,
                blendMode = blendMode,
            )
        }
    }

    if (topH + botH >= h) {
        val leftW = maxOf(tlX, blX).fastCoerceAtMost(w)
        val rightW = maxOf(trX, brX).fastCoerceAtMost(w)
        if (leftW + rightW >= w) {
            drawRect(brush = brush, alpha = alpha, blendMode = blendMode)
            return
        }
        emit(0f, 0f, leftW, h)
        emit(w - rightW, 0f, w, h)
        emit(leftW, 0f, w - rightW, band)
        emit(leftW, h - band, w - rightW, h)
        return
    }

    // Top band
    if (tlX + trX >= w || topH <= band) {
        emit(0f, 0f, w, topH)
    } else {
        emit(0f, 0f, tlX, topH)
        emit(w - trX, 0f, w, topH)
        emit(tlX, 0f, w - trX, band)
    }

    // Middle band (straight left and right edges only)
    val midBottom = h - botH
    emit(0f, topH, band, midBottom)
    emit(w - band, topH, w, midBottom)

    // Bottom band
    if (blX + brX >= w || botH <= band) {
        emit(0f, midBottom, w, h)
    } else {
        emit(0f, midBottom, blX, h)
        emit(w - brX, midBottom, w, h)
        emit(blX, h - band, w - brX, h)
    }
}

private fun DrawScope.buildEdgeStrokeBrush(
    shape: CornerBasedShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    widthPx: Float,
    heightPx: Float,
    stroke: EdgeStroke,
    alpha: Float,
): ShaderBrush {
    val source = edgeStrokeShader(stroke.peak)
    val shader = sharedShaderCache.obtainRuntimeShader(source.key, source.source)
    if (shape is GlassShape) {
        shader.setGlassSilhouetteRadiiUniforms(shape.cornerDirection(layoutDirection), size, topStart, topEnd, bottomEnd, bottomStart, shape.extension)
    } else {
        val direction = if (shape is AbsoluteRoundedCornerShape) LayoutDirection.Ltr else layoutDirection
        shader.setSilhouetteRadiiUniforms(direction, size, topStart, topEnd, bottomEnd, bottomStart, smoothing = 0f)
    }
    shader.setEdgeStrokeUniforms(
        widthPx = widthPx,
        heightPx = heightPx,
        stroke = stroke,
        alpha = alpha,
        density = this,
    )
    return shader.asBrush()
}

/**
 * Sets the stroke's band, colour and lights. Set the silhouette uniforms first.
 */
internal fun RuntimeShader.setEdgeStrokeUniforms(
    widthPx: Float,
    heightPx: Float,
    stroke: EdgeStroke,
    alpha: Float,
    density: Density,
) {
    val maxRadius = (widthPx * 0.5f).fastCoerceAtMost(heightPx * 0.5f)
    setFloatUniform("in_halfViewFloor", floor(widthPx * 0.5f), floor(heightPx * 0.5f))
    val band = with(density) { stroke.width.toPx() }
    val bevel = with(density) { stroke.bevel.toPx() }
    // Preserve the half-pixel stroke-width bias without rounding to an integer.
    setFloatUniform(
        "in_strokeBand",
        (band + 0.5f).fastCoerceAtMost(maxRadius),
        bevel + 0.5f,
    )
    val color = stroke.color
    setFloatUniform("in_strokeColor", color.red, color.green, color.blue, color.alpha)
    setFloatUniform("in_strokeAlpha", alpha)
    setEdgeLightUniform("in_light1", "in_light1Color", stroke.primary)
    setEdgeLightUniform("in_light2", "in_light2Color", stroke.secondary)
    when (stroke.peak) {
        EdgePeak.Vertical, EdgePeak.Dual -> Unit

        EdgePeak.Axial -> {
            setEdgeAxisUniform("axis1", stroke.primary, -1f)
            setEdgeAxisUniform("axis2", stroke.secondary, 1f)
        }
    }
}

/** Converts a light's UV position into a unit direction and folds its intensity into `w`. */
internal fun RuntimeShader.setEdgeLightUniform(
    directionName: String,
    colorName: String,
    light: EdgeLightSource,
) {
    val dx = light.x - LIGHT_REF_X
    val dy = light.y - LIGHT_REF_Y
    val dz = light.z
    val length = sqrt(dx * dx + dy * dy + dz * dz).fastCoerceAtLeast(1e-6f)
    setFloatUniform(
        directionName,
        dx / length,
        dy / length,
        dz / length,
        light.color.alpha * light.intensity,
    )
    setFloatUniform(colorName, light.color.red, light.color.green, light.color.blue, 0f)
}

/** Sets the projected XY gate of an axial light, falling back to a vertical axis. */
internal fun RuntimeShader.setEdgeAxisUniform(name: String, light: EdgeLightSource, fallbackY: Float) {
    val dx = light.x - LIGHT_REF_X
    val dy = light.y - LIGHT_REF_Y
    val length = sqrt(dx * dx + dy * dy)
    if (length > 1e-3f) {
        setFloatUniform(name, dx / length, dy / length)
    } else {
        // The light points purely along Z: fall back to the canonical upper / lower split.
        setFloatUniform(name, 0f, fallbackY)
    }
}
