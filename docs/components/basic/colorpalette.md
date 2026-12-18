# ColorPalette

`ColorPalette` generates seven rows of HSV swatches by default, with 12 hue columns and an optional grayscale column. A white ring marks the selected swatch. The component includes an alpha slider and a color preview.

<div style="position: relative; height: 400px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=colorPalette" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.ColorPalette
```

## Basic Usage

```kotlin
var selectedColor by remember { mutableStateOf(Color.Red) }

ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    }
)
```

## Component Variants

### Without Color Preview

Hide the preview panel at the top by setting `showPreview` to `false`:

```kotlin
ColorPalette(
    color = selected,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    showPreview = false
)
```

### Customize Grid Density

You can change the number of rows and hue columns, and toggle the gray column at the right:

```kotlin
ColorPalette(
    color = selected,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    rows = 9,
    hueColumns = 18,
    includeGrayColumn = false
)
```

### Customize the Grid and Selection Ring

Set `cornerRadius` to change the outer corners of the grid and `indicatorRadius` to resize the selection ring.

```kotlin
ColorPalette(
    color = selected,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    cornerRadius = 20.dp,
    indicatorRadius = 12.dp
)
```

> Note: The alpha slider is built in and currently cannot be hidden.

## Properties

| Property          | Type            | Description                                                        | Default  | Required |
|-------------------|-----------------|--------------------------------------------------------------------|----------|----------|
| color             | Color           | Current color                                                      | -        | Yes      |
| onColorChanged    | (Color) -> Unit | Callback when selection changes                                    | -        | Yes      |
| modifier          | Modifier        | Modifier for the component                                         | Modifier | No       |
| rows              | Int             | Grid rows, from lighter swatches to darker swatches                 | 7        | No       |
| hueColumns        | Int             | Number of hue columns                                              | 12       | No       |
| includeGrayColumn | Boolean         | Whether to show the gray column at the right                       | true     | No       |
| showPreview       | Boolean         | Whether to show the color preview panel                            | true     | No       |
| cornerRadius      | Dp              | Palette corner radius                                              | 16.dp    | No       |
| indicatorRadius   | Dp              | Outer radius of the selection ring. Use `0.dp` to hide it.          | 10.dp    | No       |

## Advanced Usage

### Using in Forms

Combine with other inputs to build a simple color form. The read-only HEX field displays the selected RGB color without its alpha channel.

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.toArgb

fun Color.toRgbHex() = "#" + toArgb().toHexString(HexFormat.UpperCase).takeLast(6)

var currentColor by remember { mutableStateOf(Color(0xFF2196F3)) }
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
        ColorPalette(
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

Use `ColorPalette` in a dialog to select a color:

```kotlin
var showColorDialog by remember { mutableStateOf(false) }
var selectedColor by remember { mutableStateOf(Color(0xFF2196F3)) }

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
            ColorPalette(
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
