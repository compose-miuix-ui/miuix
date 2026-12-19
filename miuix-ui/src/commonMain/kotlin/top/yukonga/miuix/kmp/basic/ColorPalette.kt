// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.color.api.toHsv
import top.yukonga.miuix.kmp.color.space.Hsv
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import kotlin.math.roundToInt

/**
 * A palette of color swatches with an optional grayscale column and an alpha slider.
 * The grid grows up to 180.dp tall, and the selection ring scales down to fit smaller swatches.
 *
 * @param color The current color.
 * @param onColorChanged Callback invoked when the selected color changes.
 * @param modifier Modifier for styling the palette.
 * @param rows Number of rows in the color grid.
 * @param hueColumns Number of columns for hue variations.
 * @param includeGrayColumn Whether to include a grayscale column.
 * @param showPreview Whether to show the preview of the selected color.
 * @param cornerRadius Radius of the four outer corners of the grid.
 */
@Composable
fun ColorPalette(
    color: Color,
    onColorChanged: (Color) -> Unit,
    modifier: Modifier = Modifier,
    rows: Int = 7,
    hueColumns: Int = 12,
    includeGrayColumn: Boolean = true,
    showPreview: Boolean = true,
    cornerRadius: Dp = 16.dp,
) {
    require(rows > 0)
    require(hueColumns > 0)
    val columns = hueColumns + if (includeGrayColumn) 1 else 0
    val swatches = remember(rows, hueColumns, includeGrayColumn) {
        buildPalette(rows, hueColumns, includeGrayColumn)
    }
    val selection = remember(swatches) {
        mutableIntStateOf(nearestSwatch(color, swatches, columns, includeGrayColumn))
    }
    var alpha by remember { mutableFloatStateOf(color.alpha) }
    var lastSyncedColor by remember { mutableStateOf(color) }
    var lastEmittedColor by remember { mutableStateOf(color) }

    SideEffect {
        if (lastSyncedColor != color) {
            val argb = color.toArgb()
            if (argb != lastEmittedColor.toArgb() && argb != swatches[selection.intValue].copy(alpha = color.alpha).toArgb()) {
                selection.intValue = nearestSwatch(color, swatches, columns, includeGrayColumn)
            }
            alpha = color.alpha
            lastSyncedColor = color
            lastEmittedColor = color
        }
    }

    val onColorChangedState by rememberUpdatedState(onColorChanged)
    val selectedIndexProvider = remember(selection) { { selection.intValue } }
    val alphaProvider = remember { { alpha } }
    val onAlphaChanged = remember(selection) {
        { newAlpha: Float ->
            alpha = newAlpha
            val newColor = swatches[selection.intValue].copy(alpha = newAlpha)
            lastEmittedColor = newColor
            onColorChangedState(newColor)
        }
    }
    val onSelect = remember(selection) {
        { index: Int ->
            selection.intValue = index
            val newColor = swatches[index].copy(alpha = alpha)
            lastEmittedColor = newColor
            onColorChangedState(newColor)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPreview) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(CircleShape)
                    .drawBehind { drawRect(lastEmittedColor) },
            )
        }

        PaletteGrid(
            rows = rows,
            columns = columns,
            cornerRadius = cornerRadius,
            swatches = swatches,
            selectedIndexProvider = selectedIndexProvider,
            onSelect = onSelect,
        )

        PaletteAlphaSlider(
            swatches = swatches,
            selectedIndexProvider = selectedIndexProvider,
            alphaProvider = alphaProvider,
            onAlphaChanged = onAlphaChanged,
        )
    }
}

@Composable
private fun PaletteAlphaSlider(
    swatches: List<Color>,
    selectedIndexProvider: () -> Int,
    alphaProvider: () -> Float,
    onAlphaChanged: (Float) -> Unit,
) {
    ColorAlphaSlider(
        baseColor = swatches[selectedIndexProvider()],
        alphaProvider = alphaProvider,
        onAlphaChanged = onAlphaChanged,
        hapticEffect = SliderDefaults.DefaultHapticEffect,
    )
}

@Composable
private fun PaletteGrid(
    rows: Int,
    columns: Int,
    cornerRadius: Dp,
    swatches: List<Color>,
    selectedIndexProvider: () -> Int,
    onSelect: (Int) -> Unit,
) {
    val onSelectState by rememberUpdatedState(onSelect)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val squircleEnabled = isSquircleEnabled()
    Box(
        modifier = Modifier
            .layout { measurable, constraints ->
                val heightLimit = constraints.constrainHeight(180.dp.roundToPx())
                val aspectRatio = columns.toFloat() / rows
                val width = if (constraints.hasBoundedWidth) {
                    constraints.maxWidth
                } else {
                    constraints.constrainWidth((heightLimit * aspectRatio).roundToInt())
                }
                val height = constraints.constrainHeight((width / aspectRatio).roundToInt().coerceAtMost(heightLimit))
                val grid = measurable.measure(Constraints.fixed(width, height))
                layout(width, height) { grid.place(0, 0) }
            }
            .pointerInput(rows, columns, isRtl) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val initialSize = size
                    if (initialSize.width <= 0 || initialSize.height <= 0) return@awaitEachGesture
                    var lastIndex = paletteIndex(down.position, initialSize.width, initialSize.height, rows, columns, isRtl)
                    onSelectState(lastIndex)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val currentSize = size
                        if (currentSize.width <= 0 || currentSize.height <= 0) break
                        val index = paletteIndex(change.position, currentSize.width, currentSize.height, rows, columns, isRtl)
                        if (index != lastIndex) {
                            lastIndex = index
                            onSelectState(index)
                        }
                        change.consume()
                    }
                }
            }
            .drawWithCache {
                if (size.width <= 0f || size.height <= 0f) return@drawWithCache onDrawBehind {}
                val width = size.width.toInt()
                val height = size.height.toInt()
                val columnEdges = IntArray(columns + 1) { index -> index * width / columns }
                val rowEdges = IntArray(rows + 1) { index -> index * height / rows }
                val bounds = Rect(Offset.Zero, size)
                val outline = Path().apply {
                    addSquircleRect(size.width, size.height, cornerRadius.toPx(), squircleEnabled = squircleEnabled)
                }
                val layerPaint = Paint()
                val gridLayer = obtainGraphicsLayer()
                gridLayer.record {
                    clipPath(outline) {
                        // Composite the swatches before applying the antialiased edge.
                        drawContext.canvas.withSaveLayer(bounds, layerPaint) {
                            for (row in 0 until rows) {
                                val rowTop = rowEdges[row]
                                val rowHeight = (rowEdges[row + 1] - rowTop).toFloat()
                                for (visualColumn in 0 until columns) {
                                    val column = if (isRtl) columns - 1 - visualColumn else visualColumn
                                    val columnLeft = columnEdges[visualColumn]
                                    val columnWidth = (columnEdges[visualColumn + 1] - columnLeft).toFloat()
                                    drawRect(
                                        color = swatches[row * columns + column],
                                        topLeft = Offset(columnLeft.toFloat(), rowTop.toFloat()),
                                        size = Size(columnWidth, rowHeight),
                                    )
                                }
                            }
                        }
                    }
                }

                // Cache a normalized ring. A 25.dp reference swatch gives a 10.dp outer radius.
                val maxIndicatorScale = 25.dp.toPx()
                val radius = 0.4f
                val strokeWidth = 0.24f
                val glowSpread = 0.08f
                val gradientRadius = radius + glowSpread
                val innerRadius = radius - strokeWidth
                val glowColor = Color.Black.copy(alpha = 0.25f)
                val indicatorStroke = Stroke(strokeWidth)
                val glowBrush = Brush.radialGradient(
                    (innerRadius - glowSpread) / gradientRadius to Color.Transparent,
                    innerRadius / gradientRadius to glowColor,
                    radius / gradientRadius to glowColor,
                    1f to Color.Transparent,
                    center = Offset.Zero,
                    radius = gradientRadius,
                )
                onDrawBehind {
                    drawLayer(gridLayer)
                    val index = selectedIndexProvider()
                    val row = index / columns
                    val logicalColumn = index % columns
                    val column = if (isRtl) columns - 1 - logicalColumn else logicalColumn
                    val left = columnEdges[column]
                    val right = columnEdges[column + 1]
                    val top = rowEdges[row]
                    val bottom = rowEdges[row + 1]
                    val swatchSize = minOf(right - left, bottom - top).toFloat()
                    if (swatchSize <= 0f) return@onDrawBehind
                    val indicatorScale = swatchSize.coerceAtMost(maxIndicatorScale)

                    withTransform({
                        translate((left + right) / 2f, (top + bottom) / 2f)
                        scale(indicatorScale, indicatorScale, pivot = Offset.Zero)
                    }) {
                        drawCircle(glowBrush, radius = gradientRadius, center = Offset.Zero)
                        drawCircle(Color.White, radius = radius - strokeWidth / 2f, center = Offset.Zero, style = indicatorStroke)
                    }
                }
            },
    )
}

private fun paletteIndex(position: Offset, width: Int, height: Int, rows: Int, columns: Int, isRtl: Boolean): Int {
    val row = paletteCellAt(position.y, height, rows)
    val visualColumn = paletteCellAt(position.x, width, columns)
    val column = if (isRtl) columns - 1 - visualColumn else visualColumn
    return row * columns + column
}

private fun paletteCellAt(position: Float, size: Int, count: Int): Int {
    val pixel = position.toInt().coerceIn(0, size - 1)
    // Invert the integer division used to place the cell edges.
    return ((pixel + 1) * count - 1) / size
}

private fun nearestSwatch(color: Color, swatches: List<Color>, columns: Int, includeGrayColumn: Boolean): Int {
    val target = Color(color.toArgb())
    val isGray = includeGrayColumn && target.toHsv().s < 5f
    val targetRed = target.red
    val targetGreen = target.green
    val targetBlue = target.blue
    var nearest = 0
    var bestDistance = Float.POSITIVE_INFINITY
    for (index in swatches.indices) {
        if (includeGrayColumn && (index % columns == columns - 1) != isGray) continue
        val swatch = swatches[index]
        val red = swatch.red - targetRed
        val green = swatch.green - targetGreen
        val blue = swatch.blue - targetBlue
        val distance = red * red + green * green + blue * blue
        if (distance < bestDistance) {
            bestDistance = distance
            nearest = index
        }
    }
    return nearest
}

private fun buildPalette(rows: Int, hueColumns: Int, includeGrayColumn: Boolean): List<Color> {
    val columns = hueColumns + if (includeGrayColumn) 1 else 0
    val hueStep = 360f / hueColumns
    // Keep the HSV value of the previous nine-row palette's middle row.
    val baseValue = if (rows == 1) 100f else 220f / 3f
    val baseColors = List(hueColumns) { column ->
        Hsv(column * hueStep % 360f, 100f, baseValue).toColor()
    }
    val middleRow = rows / 2
    return buildList(rows * columns) {
        for (row in 0 until rows) {
            if (row == middleRow) {
                addAll(baseColors)
            } else {
                val towardWhite = row < middleRow
                val endpoint = if (towardWhite) 1f else 0f
                val fraction = if (towardWhite) {
                    0.75f * (middleRow - row) / middleRow
                } else {
                    0.60f * (row - middleRow) / (rows - 1 - middleRow)
                }
                for (base in baseColors) {
                    add(
                        Color(
                            red = lerp(base.red, endpoint, fraction),
                            green = lerp(base.green, endpoint, fraction),
                            blue = lerp(base.blue, endpoint, fraction),
                        ),
                    )
                }
            }
            if (includeGrayColumn) {
                val gray = if (rows == 1) 1f else 1f - row / (rows - 1f)
                add(Hsv(0f, 0f, gray * 100f).toColor())
            }
        }
    }
}
