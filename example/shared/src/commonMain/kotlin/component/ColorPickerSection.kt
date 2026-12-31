// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.ColorSpace
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.color.api.toHsv
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.roundToInt

fun LazyListScope.colorPickerSection(glassBackdrop: Backdrop?) {
    item(key = "colorPicker") {
        ColorPickerDemo(glassBackdrop)
    }
}

fun LazyListScope.colorPaletteSection() {
    item(key = "colorPalette") {
        val miuixColor = MiuixTheme.colorScheme.primary
        var selectedColor by remember { mutableStateOf(miuixColor) }
        var rows by remember { mutableIntStateOf(7) }
        var hueColumns by remember { mutableIntStateOf(12) }
        var includeGrayColumn by remember { mutableStateOf(true) }
        var showPreview by remember { mutableStateOf(false) }
        var showAlpha by remember { mutableStateOf(true) }
        var cornerRadius by remember { mutableIntStateOf(16) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            insideMargin = PaddingValues(16.dp),
        ) {
            ColorPalette(
                color = selectedColor,
                onColorChanged = { selectedColor = it },
                rows = rows,
                hueColumns = hueColumns,
                includeGrayColumn = includeGrayColumn,
                showPreview = showPreview,
                showAlpha = showAlpha,
                cornerRadius = cornerRadius.dp,
            )
        }
        ColorCodeSection(selectedColor)
        SmallTitle(text = "Settings")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            SwitchPreference(
                title = "Grayscale Column",
                checked = includeGrayColumn,
                onCheckedChange = { includeGrayColumn = it },
            )
            SwitchPreference(
                title = "Color Preview",
                checked = showPreview,
                onCheckedChange = { showPreview = it },
            )
            SwitchPreference(
                title = "Alpha Slider",
                checked = showAlpha,
                onCheckedChange = { showAlpha = it },
            )

            HorizontalDivider(Modifier.fillMaxWidth().padding(horizontal = 16.dp))

            PaletteSettingSlider("Rows", rows, 3..12, onValueChange = { rows = it })
            PaletteSettingSlider("Hue Columns", hueColumns, 6..18, onValueChange = { hueColumns = it })
            PaletteSettingSlider(
                title = "Corner Radius",
                value = cornerRadius,
                range = 0..32,
                unit = " dp",
                bottomPadding = 16.dp,
                onValueChange = { cornerRadius = it },
            )
        }
    }
}

@Composable
private fun PaletteSettingSlider(
    title: String,
    value: Int,
    range: IntRange,
    unit: String = "",
    bottomPadding: Dp = 0.dp,
    onValueChange: (Int) -> Unit,
) {
    SliderPreference(
        title = title,
        value = value.toFloat(),
        valueText = "$value$unit",
        valueRange = range.first.toFloat()..range.last.toFloat(),
        steps = range.last - range.first - 1,
        onValueChange = { onValueChange(it.roundToInt()) },
        insideMargin = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomPadding),
    )
}

@Composable
private fun ColorPickerDemo(glassBackdrop: Backdrop?) = Column {
    val miuixColor = MiuixTheme.colorScheme.primary
    var selectedColor by remember { mutableStateOf(miuixColor) }
    var colorSpaceIndex by remember { mutableIntStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }
    var showAlpha by remember { mutableStateOf(true) }
    val colorSpaceNames = remember { ColorSpace.entries.map { it.name } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        insideMargin = PaddingValues(16.dp),
    ) {
        ColorPicker(
            color = selectedColor,
            onColorChanged = { selectedColor = it },
            colorSpace = ColorSpace.entries[colorSpaceIndex],
            showPreview = showPreview,
            showAlpha = showAlpha,
        )
    }
    ColorCodeSection(selectedColor)
    SmallTitle(text = "Settings")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    ) {
        GlassDropdownPreference(
            title = "Color Space",
            items = colorSpaceNames,
            selectedIndex = colorSpaceIndex,
            onSelectedIndexChange = { colorSpaceIndex = it },
            backdrop = glassBackdrop,
        )
        SwitchPreference(
            title = "Color Preview",
            checked = showPreview,
            onCheckedChange = { showPreview = it },
        )
        SwitchPreference(
            title = "Alpha Slider",
            checked = showAlpha,
            onCheckedChange = { showAlpha = it },
        )
    }
}

@Composable
private fun ColorCodeSection(selectedColor: Color) = Column {
    val argb = selectedColor.toArgb()
    val alpha = argb ushr 24
    val rgb = argb and 0xFFFFFF
    val hex = if (alpha == 255) rgb.toHexString(HexFormat.UpperCase).takeLast(6) else argb.toHexString(HexFormat.UpperCase)
    val red = (rgb ushr 16) and 0xFF
    val green = (rgb ushr 8) and 0xFF
    val blue = rgb and 0xFF
    val hsv = Color(argb).toHsv()
    val value = hsv.v / 100f
    val chroma = value * hsv.s / 100f
    val lightness = value - chroma / 2f
    val saturation = if (chroma == 0f) 0f else chroma / (1f - abs(2f * lightness - 1f))
    val opacity = (alpha * 1000f / 255).roundToInt() / 1000.0
    val hueDegrees = hsv.h.roundToInt() % 360
    val saturationPercent = (saturation * 100).roundToInt()
    val lightnessPercent = (lightness * 100).roundToInt()

    SmallTitle(text = "Color Code")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    ) {
        ColorCodeRow(label = "HEX", value = "#$hex")
        ColorCodeRow(label = "RGBA", value = "$red, $green, $blue, $opacity")
        ColorCodeRow(label = "HSL", value = "$hueDegrees°, $saturationPercent%, $lightnessPercent%")
    }
}

@Composable
private fun ColorCodeRow(label: String, value: String) {
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val copyValue by rememberUpdatedState {
        clipboardManager.setText(AnnotatedString(value))
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    BasicComponent(
        title = label,
        endActions = {
            Text(
                text = value,
                textAlign = TextAlign.End,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                modifier = Modifier
                    .pointerInput(Unit) { detectTapGestures(onLongPress = { copyValue() }) }
                    .semantics {
                        onLongClick(label = "Copy $label") {
                            copyValue()
                            true
                        }
                    },
            )
        },
    )
}
