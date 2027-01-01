// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalAutofillHighlightApi::class)

package top.yukonga.miuix.kmp.internal

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.toSize
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@RequiresOptIn
@Retention(AnnotationRetention.BINARY)
annotation class InternalAutofillHighlightApi

private const val MAX_BITMAP_DIM = 2048

private val LocalAutofillHighlightState = staticCompositionLocalOf<AutofillHighlightState?> { null }

/**
 * Miuix autofill highlight brush: a subtle squircle pill with a rounded bottom accent bar.
 *
 * Provided by [MiuixTheme] as a rounded fallback and upgraded by [ProvideAutofillHighlight] to
 * hug the filled text; any caller-supplied [LocalAutofillHighlightBrush] is left untouched.
 */
internal class MiuixAutofillHighlightBrush(
    private val accentColor: Color,
    private val isDark: Boolean,
    private val density: Float,
    private val squircleEnabled: Boolean,
    private val pillRadiusPx: Float = 9f * density,
    private val resolvePill: ((Size) -> Rect)? = null,
) : ShaderBrush() {

    override fun createShader(size: Size): Shader {
        val pill = resolvePill?.invoke(size) ?: insetRect(size, min(2f * density, min(size.width, size.height) * 0.1f))
        if (!(pill.width > 0f && pill.height > 0f)) {
            transform = null
            return ImageShader(ImageBitmap(1, 1), TileMode.Clamp, TileMode.Clamp)
        }

        val leftPx = floor(pill.left).toInt()
        val topPx = floor(pill.top).toInt()
        val contentW = (ceil(pill.right).toInt() - leftPx).coerceAtLeast(1)
        val contentH = (ceil(pill.bottom).toInt() - topPx).coerceAtLeast(1)
        val scale = min(1f, (MAX_BITMAP_DIM - 2).toFloat() / max(contentW, contentH).toFloat())

        // 1 px transparent border keeps TileMode.Clamp transparent outside the pill.
        val bitmap = ImageBitmap(ceil(contentW * scale).toInt().coerceAtLeast(1) + 2, ceil(contentH * scale).toInt().coerceAtLeast(1) + 2)
        val canvas = Canvas(bitmap)
        val localLeft = 1f + (pill.left - leftPx) * scale
        val localTop = 1f + (pill.top - topPx) * scale
        val localW = pill.width * scale
        val localH = pill.height * scale
        val radius = min(pillRadiusPx, min(pill.width, pill.height) * 0.5f) * scale

        val pillPath = Path().apply { addSquircleRect(localW, localH, radius, squircleEnabled = squircleEnabled) }
        val fillPaint = Paint().apply {
            isAntiAlias = true
            color = accentColor.copy(alpha = accentColor.alpha * if (isDark) 0.14f else 0.08f)
            style = PaintingStyle.Fill
        }
        canvas.save()
        canvas.translate(localLeft, localTop)
        canvas.drawPath(pillPath, fillPaint)
        canvas.restore()

        val lineH = (2f * density * scale).coerceAtMost(localH * 0.35f)
        val lineInset = (radius * 0.72f).coerceAtMost(localW * 0.25f)
        val lineBottom = localTop + localH - 0.5f * density * scale
        val linePaint = Paint().apply {
            isAntiAlias = true
            color = accentColor.copy(alpha = accentColor.alpha * if (isDark) 0.72f else 0.58f)
            style = PaintingStyle.Fill
        }
        canvas.drawRoundRect(
            left = localLeft + lineInset,
            top = lineBottom - lineH,
            right = (localLeft + localW - lineInset).coerceAtLeast(localLeft + lineInset + lineH),
            bottom = lineBottom,
            radiusX = lineH * 0.5f,
            radiusY = lineH * 0.5f,
            paint = linePaint,
        )

        val invScale = 1f / scale
        transform = Matrix().apply {
            translate(leftPx - invScale, topPx - invScale)
            if (scale < 1f) scale(invScale, invScale)
        }
        return ImageShader(bitmap, TileMode.Clamp, TileMode.Clamp)
    }
}

@Composable
internal fun rememberMiuixThemeAutofillHighlight(primary: Color, background: Color): Brush {
    val isDark = background.luminance() < 0.5f
    val density = LocalDensity.current.density
    val squircleEnabled = isSquircleEnabled()
    return remember(primary, isDark, density, squircleEnabled) {
        MiuixAutofillHighlightBrush(primary, isDark, density, squircleEnabled)
    }
}

private class AutofillHighlightState {
    private var rootCoords: LayoutCoordinates? = null
    private var contentCoords: LayoutCoordinates? = null
    private var layoutResult: TextLayoutResult? = null
    var renderedPill: Rect? = null
    var pillResolver: ((Size) -> Rect)? = null
    var brushGeneration by mutableIntStateOf(0)
        private set

    val onRootPlaced: (LayoutCoordinates) -> Unit = {
        rootCoords = it
        invalidateIfStale()
    }

    val onContentPlaced: (LayoutCoordinates) -> Unit = {
        contentCoords = it
        invalidateIfStale()
    }

    fun onTextLayout(result: TextLayoutResult?) {
        layoutResult = result
        invalidateIfStale()
    }

    private fun invalidateIfStale() {
        val rendered = renderedPill ?: return
        val size = rootCoords?.takeIf { it.isAttached }?.size?.toSize() ?: return
        if (pillResolver?.invoke(size) != rendered) {
            renderedPill = null
            brushGeneration++
        }
    }

    fun computePillRect(
        size: Size,
        isBoxedField: Boolean,
        hasFloatingLabel: Boolean,
        isSingleLine: Boolean,
        density: Float,
        scrollOffsetPx: Float,
    ): Rect {
        val root = rootCoords?.takeIf { it.isAttached }
        val inner = contentCoords?.takeIf { it.isAttached }
        val innerRect = if (root != null && inner != null) root.localBoundingBoxOf(inner, clipBounds = false) else null
        val textBounds = computeTextBounds(size, innerRect, layoutResult, scrollOffsetPx, isSingleLine)
        if (textBounds == null) {
            return innerRect?.let { clampRect(it, size) } ?: insetRect(size, min(6f * density, min(size.width, size.height) * 0.15f))
        }

        val hPad = (if (isBoxedField) 6f else 7.5f) * density
        val vPadTop = (if (isBoxedField && hasFloatingLabel) 2f else 4.5f) * density
        val vPadBottom = (if (isBoxedField && hasFloatingLabel) 3.5f else 4.5f) * density
        val pad6 = 6f * density
        val minLeft = if (isBoxedField) {
            pad6.coerceAtMost(size.width)
        } else {
            ((innerRect?.left ?: 0f) - 4f * density).coerceIn(pad6.coerceAtMost(size.width), size.width)
        }
        val maxRight = if (isBoxedField) {
            (size.width - pad6).coerceAtLeast(minLeft)
        } else {
            min(size.width - 8f * density, (innerRect?.right ?: size.width) + pad6).coerceAtLeast(minLeft)
        }
        val minTop = if (isBoxedField && hasFloatingLabel) {
            (textBounds.top - 2.5f * density).coerceIn((4f * density).coerceAtMost(size.height), size.height)
        } else {
            (4f * density).coerceAtMost(size.height)
        }
        val maxBottom = (size.height - 3.5f * density).coerceAtLeast(minTop)
        val l = (textBounds.left - hPad).coerceIn(minLeft, maxRight)
        val t = (textBounds.top - vPadTop).coerceIn(minTop, maxBottom)
        return Rect(
            left = l,
            top = t,
            right = (textBounds.right + hPad).coerceIn(l, maxRight),
            bottom = (textBounds.bottom + vPadBottom).coerceIn(t, maxBottom),
        )
    }
}

/** Marks the outer decorator container whose bounds match `BasicTextField`. */
@Composable
@InternalAutofillHighlightApi
fun Modifier.autofillHighlightRoot(): Modifier {
    val state = LocalAutofillHighlightState.current ?: return this
    return this.onPlaced(state.onRootPlaced)
}

/** Marks the `innerTextField` container so the highlight hugs only the filled text. */
@Composable
@InternalAutofillHighlightApi
fun Modifier.autofillHighlightContent(): Modifier {
    val state = LocalAutofillHighlightState.current ?: return this
    return this.onPlaced(state.onContentPlaced)
}

/**
 * Provides a text-fitted autofill highlight for Miuix text fields when [LocalAutofillHighlightBrush]
 * is the default Miuix theme brush; any caller-supplied custom brush is preserved unchanged.
 */
@Composable
@InternalAutofillHighlightApi
fun ProvideAutofillHighlight(
    isBoxedField: Boolean,
    hasFloatingLabel: Boolean = false,
    isSingleLine: Boolean = true,
    scrollState: ScrollState? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    content: @Composable (onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)?) -> Unit,
) {
    val currentBrush = LocalAutofillHighlightBrush.current
    val useMiuixHighlight = currentBrush is MiuixAutofillHighlightBrush
    val state = if (useMiuixHighlight) remember { AutofillHighlightState() } else null
    val currentOnTextLayout by rememberUpdatedState(onTextLayout)
    val providedOnTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = if (state != null) {
        remember(state) {
            { getResult ->
                state.onTextLayout(getResult())
                currentOnTextLayout?.invoke(this, getResult)
            }
        }
    } else {
        onTextLayout
    }

    val providedBrush = if (state != null) {
        val density = LocalDensity.current.density
        val resolver: (Size) -> Rect = remember(state, isBoxedField, hasFloatingLabel, isSingleLine, density, scrollState) {
            { size ->
                state.computePillRect(size, isBoxedField, hasFloatingLabel, isSingleLine, density, scrollState?.value?.toFloat() ?: 0f)
            }
        }
        state.pillResolver = resolver

        val colorScheme = MiuixTheme.colorScheme
        val accentColor = colorScheme.primary
        val isDark = colorScheme.background.luminance() < 0.5f
        val squircleEnabled = isSquircleEnabled()
        val generation = state.brushGeneration
        remember(state, resolver, isBoxedField, hasFloatingLabel, accentColor, isDark, density, squircleEnabled, generation) {
            MiuixAutofillHighlightBrush(
                accentColor = accentColor,
                isDark = isDark,
                density = density,
                squircleEnabled = squircleEnabled,
                pillRadiusPx = (if (isBoxedField && hasFloatingLabel) 7.5f else 9f) * density,
                resolvePill = { size -> resolver(size).also { state.renderedPill = it } },
            )
        }
    } else {
        currentBrush
    }

    CompositionLocalProvider(
        LocalAutofillHighlightState provides state,
        LocalAutofillHighlightBrush provides providedBrush,
    ) {
        content(providedOnTextLayout)
    }
}

private fun computeTextBounds(
    rootSize: Size,
    innerRect: Rect?,
    layoutResult: TextLayoutResult?,
    scrollOffsetPx: Float,
    isSingleLine: Boolean,
): Rect? {
    if (innerRect == null || innerRect.width <= 0f || innerRect.height <= 0f) return null
    val lr = layoutResult ?: return null
    if (lr.lineCount <= 0 || lr.layoutInput.text.isEmpty()) return null

    var minLeft = Float.POSITIVE_INFINITY
    var maxRight = Float.NEGATIVE_INFINITY
    for (i in 0 until lr.lineCount) {
        val l = lr.getLineLeft(i)
        val r = lr.getLineRight(i)
        if (r > l) {
            minLeft = min(minLeft, l)
            maxRight = max(maxRight, r)
        }
    }
    if (!minLeft.isFinite() || maxRight <= minLeft) return null

    val dx = if (isSingleLine) -scrollOffsetPx else 0f
    val dy = if (isSingleLine) 0f else -scrollOffsetPx
    val l = (minLeft + dx).coerceIn(0f, innerRect.width)
    val r = (maxRight + dx).coerceIn(l, innerRect.width)
    val t = (lr.getLineTop(0) + dy).coerceIn(0f, innerRect.height)
    val b = (lr.getLineBottom(lr.lineCount - 1) + dy).coerceIn(t, innerRect.height)
    if (r <= l || b <= t) return null

    return clampRect(Rect(innerRect.left + l, innerRect.top + t, innerRect.left + r, innerRect.top + b), rootSize)
}

private fun clampRect(rect: Rect, bounds: Size): Rect = Rect(
    left = rect.left.coerceIn(0f, bounds.width),
    top = rect.top.coerceIn(0f, bounds.height),
    right = rect.right.coerceIn(0f, bounds.width),
    bottom = rect.bottom.coerceIn(0f, bounds.height),
)

private fun insetRect(size: Size, inset: Float): Rect = Rect(
    left = inset,
    top = inset,
    right = (size.width - inset).coerceAtLeast(inset),
    bottom = (size.height - inset).coerceAtLeast(inset),
)
