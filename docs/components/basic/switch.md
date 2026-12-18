# Switch

`Switch` is a basic toggle component in Miuix used to switch between two states. It provides an interactive switch control with animation effects, suitable for enabling and disabling settings.

<div style="position: relative; height: 100px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=switch" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

The Switch component can be used to toggle between two states:

```kotlin
var checked by remember { mutableStateOf(false) }

Switch(
    checked = checked,
    onCheckedChange = { checked = it }
)
```

## Component States

### Disabled State

```kotlin
var checked by remember { mutableStateOf(false) }

Switch(
    checked = checked,
    onCheckedChange = { checked = it },
    enabled = false
)
```

## Properties

::: tip Styles System
`Switch` resolves visual styling through the unified [Styles System](/guide/styles) (`SwitchDefaults.DefaultStyle` → `MiuixTheme.styles.switch` → `style`). The root scope styles the track (with `checked` and `disabled` states), while `part(SwitchDefaults.ThumbPart)` styles the thumb (size, shape, color, and `pressed` / `hovered` / `dragging` scaling). The legacy `colors` overload remains `@Deprecated` for one release.
:::

### Switch Properties

| Property Name   | Type                 | Description                                                                                 | Default Value | Required |
| --------------- | -------------------- | ------------------------------------------------------------------------------------------- | ------------- | -------- |
| checked         | Boolean              | Whether the switch is checked                                                               | -             | Yes      |
| onCheckedChange | ((Boolean) -> Unit)? | Callback when switch state changes (pass `null` for non-interactive display)                | -             | Yes      |
| modifier        | Modifier             | Modifier applied to the switch                                                              | Modifier      | No       |
| enabled         | Boolean              | Whether the switch is interactive                                                           | true          | No       |
| style           | MiuixStyle           | Style overrides merged on top of `SwitchDefaults.DefaultStyle` and `MiuixTheme.styles.switch` | MiuixStyle    | No       |

### SwitchDefaults Object

The SwitchDefaults object provides default styles and sub-part keys for the Switch component.

#### Constants

| Constant Name | Type              | Description                                                                   | Default Value                       |
| ------------- | ----------------- | ----------------------------------------------------------------------------- | ----------------------------------- |
| DefaultStyle  | MiuixStyle        | Default style matching standard Miuix switches, including track and `ThumbPart` | `MiuixStyle { ... }`                |
| ThumbPart     | MiuixStylePartKey | Sub-part key targeting the thumb (`part(SwitchDefaults.ThumbPart) { ... }`)   | `MiuixStylePartKey("Switch.Thumb")` |

#### Methods

| Method Name    | Type         | Description                                                                        |
| -------------- | ------------ | ---------------------------------------------------------------------------------- |
| switchColors() | SwitchColors | **Deprecated.** Use `SwitchDefaults.DefaultStyle` with `Switch(style = ...)` instead |

### SwitchColors Class (Deprecated)

> Deprecated. Use `MiuixStyle` with `Switch(style = ...)` instead.

| Property Name               | Type  | Description                             | Default Value | Required |
| --------------------------- | ----- | --------------------------------------- | ------------- | -------- |
| checkedThumbColor           | Color | Thumb color when checked                | -             | Yes      |
| uncheckedThumbColor         | Color | Thumb color when unchecked              | -             | Yes      |
| disabledCheckedThumbColor   | Color | Thumb color when disabled and checked   | -             | Yes      |
| disabledUncheckedThumbColor | Color | Thumb color when disabled and unchecked | -             | Yes      |
| checkedTrackColor           | Color | Track color when checked                | -             | Yes      |
| uncheckedTrackColor         | Color | Track color when unchecked              | -             | Yes      |
| disabledCheckedTrackColor   | Color | Track color when disabled and checked   | -             | Yes      |
| disabledUncheckedTrackColor | Color | Track color when disabled and unchecked | -             | Yes      |

## Advanced Usage

### Custom Colors

```kotlin
var checked by remember { mutableStateOf(false) }

Switch(
    checked = checked,
    onCheckedChange = { checked = it },
    style = MiuixStyle {
        checked {
            background(Color.Red)
        }
        part(SwitchDefaults.ThumbPart) {
            checked {
                background(Color.White)
            }
        }
    }
)
```

### Using with Text

```kotlin
var checked by remember { mutableStateOf(false) }

Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.padding(16.dp)
) {
    Switch(
        checked = checked,
        onCheckedChange = { checked = it }
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(text = if (checked) "Enabled" else "Disabled")
}
```

### Using in Lists

```kotlin
val options = listOf("Airplane Mode", "Bluetooth", "Location Services")
val checkedStates = remember { mutableStateListOf(false, true, false) }

LazyColumn {
    items(options.size) { index ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = options[index])
            Switch(
                checked = checkedStates[index],
                onCheckedChange = { checkedStates[index] = it }
            )
        }
    }
}
```

### Clickable List Row

```kotlin
data class Option(val text: String, var isSelected: Boolean)
val options = remember {
    mutableStateListOf(
        Option("Airplane Mode", false),
        Option("Bluetooth", true),
        Option("Location Services", false)
    )
}

LazyColumn {
    items(options.size) { index ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    options[index] = options[index].copy(
                        isSelected = !options[index].isSelected
                    )
                }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = options[index].text)
            Switch(
                checked = options[index].isSelected,
                onCheckedChange = { 
                    options[index] = options[index].copy(
                        isSelected = !options[index].isSelected
                    )
                }
            )
        }
    }
}
```
