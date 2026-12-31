# ColorPicker

`ColorPicker` is a color selection component in Miuix that allows users to pick colors by adjusting
hue, saturation, brightness, and transparency. The component provides an intuitive slider interface
with haptic feedback and real-time color preview.

<div style="position: relative; height: 260px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=colorPicker" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.ColorPicker
```

## Basic Usage

The ColorPicker component enables users to select custom colors:

```kotlin
var selectedColor by remember { mutableStateOf(Color.Red) }

ColorPicker(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    }
)
```

## Component Variants

### Without Color Preview

By default, ColorPicker displays a preview of the currently selected color. If you don't want to
show the default color preview, set `showPreview` to `false`:

```kotlin
ColorPicker(
    color = Color.Blue,
    onColorChanged = { /* Handle color change */ },
    showPreview = false
)
```

### Without Alpha Slider

Hide the alpha slider by setting `showAlpha` to `false`. The alpha value of the incoming `color` is
preserved when other channels are adjusted:

```kotlin
ColorPicker(
    color = Color.Blue,
    onColorChanged = { /* Handle color change */ },
    showAlpha = false
)
```

## Haptic Feedback

ColorPicker supports haptic feedback, which can be customized using the `hapticEffect` parameter.
See [SliderHapticEffect](./slider#sliderhapticeffect) for details.

```kotlin
ColorPicker(
    color = Color.Green,
    onColorChanged = { /* Handle color change */ },
    hapticEffect = SliderHapticEffect.Step
)
```

## Properties

### ColorPicker Properties

| Property Name  | Type                              | Description                   | Default Value                      | Required |
|----------------|-----------------------------------|-------------------------------|------------------------------------|----------|
| color          | Color                             | Current color                 | -                                  | Yes      |
| onColorChanged | (Color) -> Unit                   | Callback for color changes    | -                                  | Yes      |
| modifier       | Modifier                          | Modifier for the component    | Modifier                           | No       |
| showPreview    | Boolean                           | Show color preview            | true                               | No       |
| showAlpha      | Boolean                           | Show alpha slider             | true                               | No       |
| hapticEffect   | SliderDefaults.SliderHapticEffect | Slider haptic feedback effect | SliderDefaults.DefaultHapticEffect | No       |
| colorSpace     | ColorSpace                        | Color space to use            | ColorSpace.HSV                     | No       |

## Individual Slider Components

The HSV color space exposes four sliders that can be used independently. Other
color spaces have their own slider families — see [Other Color Space Sliders](#other-color-space-sliders).

### HsvHueSlider

```kotlin
var hue by remember { mutableStateOf(0f) }

HsvHueSlider(
    currentHue = hue,
    onHueChanged = { newHue ->
        hue = newHue * 360f
    }
)
```

### HsvSaturationSlider

```kotlin
var saturation by remember { mutableStateOf(0.5f) }

HsvSaturationSlider(
    currentHue = 180f, // Current hue
    currentSaturation = saturation,
    onSaturationChanged = { newSaturation ->
        saturation = newSaturation
    }
)
```

### HsvValueSlider

```kotlin
var value by remember { mutableStateOf(0.5f) }

HsvValueSlider(
    currentHue = 180f, // Current hue
    currentSaturation = 0.5f, // Current saturation
    currentValue = value,
    onValueChanged = { newValue ->
        value = newValue
    }
)
```

### HsvAlphaSlider

```kotlin
var alpha by remember { mutableStateOf(1f) }

HsvAlphaSlider(
    currentHue = 180f, // Current hue
    currentSaturation = 0.5f, // Current saturation
    currentValue = 0.5f, // Current value
    currentAlpha = alpha,
    onAlphaChanged = { newAlpha ->
        alpha = newAlpha
    }
)
```

### Other Color Space Sliders

In addition to the HSV-family sliders above, each color space `ColorPicker`
supports has its own set of standalone sliders:

| Color space | Sliders |
|-------------|---------|
| OkHSV       | `OkHsvHueSlider`, `OkHsvSaturationSlider`, `OkHsvValueSlider`, `OkHsvAlphaSlider` |
| OkLCH       | `OkLchLightnessSlider`, `OkLchChromaSlider`, `OkLchHueSlider`, `OkLchAlphaSlider` |
| OkLab       | `OkLabLightnessSlider`, `OkLabAChannelSlider`, `OkLabBChannelSlider`, `OkLabAlphaSlider` |

The parameter shapes mirror their HSV counterparts (current value(s) and an
`on*Changed` callback, plus an optional `hapticEffect`); refer to the source
KDoc for the exact parameter list of each.

## Advanced Usage

### Color Spaces

ColorPicker supports multiple color spaces via `colorSpace`:

- `ColorSpace.HSV` — classic HSV sliders (Hue, Saturation, Value, Alpha).
- `ColorSpace.OKHSV` — perceptual HSV variant based on OkLCH, more uniform hue steps.
- `ColorSpace.OKLAB` — OkLab sliders (Lightness, a, b, Alpha) for perceptual editing.
- `ColorSpace.OKLCH` — OkLCH sliders (Lightness, Chroma, Hue, Alpha). Chroma is clamped to typical
  sRGB gamut.

Example: use the OKLCH color space

```kotlin
ColorPicker(
    color = Color(0xFF4CAF50),
    onColorChanged = { /* Handle color change */ },
    colorSpace = ColorSpace.OKLCH
)
```

### Using in Forms

Combine with other input controls to create a color selection form. The read-only HEX field displays the selected RGB color without its alpha channel.

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.toArgb

fun Color.toRgbHex() = "#" + toArgb().toHexString(HexFormat.UpperCase).takeLast(6)

var currentColor by remember { mutableStateOf(Color.Red) }
val hexState = remember { TextFieldState(initialText = currentColor.toRgbHex()) }

Surface {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Select Color",
            style = MiuixTheme.textStyles.title2
        )
        Spacer(modifier = Modifier.height(16.dp))
        ColorPicker(
            color = currentColor,
            onColorChanged = {
                currentColor = it
                hexState.setTextAndPlaceCursorAtEnd(it.toRgbHex())
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            state = hexState,
            readOnly = true,
            label = "Hex Value",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### Using with Dialog

Use ColorPicker in a dialog to create a color selector:

```kotlin
var showColorDialog by remember { mutableStateOf(false) }
var selectedColor by remember { mutableStateOf(Color.Red) }

Scaffold {
    TextButton(
        text = "Select Color",
        onClick = { showColorDialog = true }
    )
    OverlayDialog(
        title = "Select Color",
        show = showColorDialog,
        onDismissRequest = { showColorDialog = false } // Close dialog
    ) {
        Column {
            ColorPicker(
                color = selectedColor,
                onColorChanged = { selectedColor = it }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "Cancel",
                    onClick = { showColorDialog = false } // Close dialog
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "Confirm",
                    colors = ButtonDefaults.textButtonColorsPrimary(), // Use theme color
                    onClick = {
                        showColorDialog = false
                        // Handle confirmation logic
                        // For example: save the selected color
                    })
            }
        }
    }
}
```
