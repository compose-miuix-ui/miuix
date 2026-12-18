# RadioButtonPreference

`RadioButtonPreference` is a radio button component in Miuix that provides a title, summary, and radio button control. It supports click interactions and is commonly used in single-select settings and selection lists. When an item is selected, its title and summary are tinted with the theme color.

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=radioButtonPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
```

## Basic Usage

RadioButtonPreference is typically used within a mutually exclusive group, with each option placed in its own card:

```kotlin
val options = listOf("Option A", "Option B", "Option C")
var selectedIndex by remember { mutableIntStateOf(0) }

options.forEachIndexed { index, option ->
    Card(
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        RadioButtonPreference(
            title = option,
            selected = selectedIndex == index,
            onClick = { selectedIndex = index }
        )
    }
}
```

## RadioButton with Summary

```kotlin
var selectedIndex by remember { mutableIntStateOf(0) }

RadioButtonPreference(
    title = "Option A",
    summary = "Description for option A",
    selected = selectedIndex == 0,
    onClick = { selectedIndex = 0 }
)
```

## Component States

### Disabled State

```kotlin
RadioButtonPreference(
    title = "Disabled RadioButton",
    summary = "This radio button is currently unavailable",
    selected = true,
    onClick = {},
    enabled = false
)
```

## Properties

::: tip Styling & Theme Slots
Row styles merge `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` → (`RadioButtonPreferenceDefaults.SelectedStyle` when `selected`) → `MiuixTheme.styles.radioButtonPreference` → `style`, while the embedded `RadioButton` merges `RadioButtonDefaults.DefaultStyle` → `MiuixTheme.styles.radioButton` → `radioButtonStyle`. See the [Styles System](/guide/styles) guide for DSL details; legacy color and margin overloads remain `@Deprecated` for one release.
:::

### RadioButtonPreference Properties

| Property Name       | Type                               | Description                                                    | Default Value             | Required |
| ------------------- | ---------------------------------- | -------------------------------------------------------------- | ------------------------- | -------- |
| title               | String                             | Title of the radio button item                                 | -                         | Yes      |
| selected            | Boolean                            | Radio button selected state                                    | -                         | Yes      |
| onClick             | (() -> Unit)?                      | Callback when radio button is clicked                          | -                         | Yes      |
| modifier            | Modifier                           | Modifier applied to component                                  | Modifier                  | No       |
| summary             | String?                            | Summary description                                            | null                      | No       |
| startAction         | @Composable (() -> Unit)?          | Custom start content                                           | null                      | No       |
| endActions          | @Composable (RowScope.() -> Unit)? | Custom end content                                             | null                      | No       |
| radioButtonLocation | RadioButtonLocation                | Radio button position (`Start` or `End`)                       | RadioButtonLocation.Start | No       |
| bottomAction        | @Composable (() -> Unit)?          | Custom bottom content                                          | null                      | No       |
| holdDownState       | Boolean                            | Whether the component is held down                             | false                     | No       |
| enabled             | Boolean                            | Whether component is interactive                               | true                      | No       |
| style               | MiuixStyle                         | Style overrides applied to the underlying `BasicComponent` row | MiuixStyle                | No       |
| radioButtonStyle    | MiuixStyle                         | Style overrides applied to the embedded `RadioButton`          | MiuixStyle                | No       |

### RadioButtonPreferenceDefaults Object

The `RadioButtonPreferenceDefaults` object provides the built-in selected-row accent style for `RadioButtonPreference`.

#### Constants

| Constant Name | Type       | Description                                                                                                       |
| ------------- | ---------- | ----------------------------------------------------------------------------------------------------------------- |
| SelectedStyle | MiuixStyle | Selected-row accent style applied to `BasicComponentDefaults.TitlePart` and `SummaryPart` when `selected` is true |

## Advanced Usage

### Custom Style

```kotlin
var selected by remember { mutableStateOf(false) }

RadioButtonPreference(
    title = "Custom Style",
    summary = "RadioButton with custom row and control styles",
    selected = selected,
    onClick = { selected = !selected },
    style = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    },
    radioButtonStyle = MiuixStyle {
        contentColor(Color.Red)
    }
)
```

### Using with Dialog

```kotlin
var showDialog by remember { mutableStateOf(false) }
var selectedTheme by remember { mutableIntStateOf(0) }
val themes = listOf("Light", "Dark", "System")

Scaffold {
    ArrowPreference(
        title = "Theme Settings",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )

    OverlayDialog(
        title = "Theme Settings",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        Card {
            themes.forEachIndexed { index, theme ->
                RadioButtonPreference(
                    title = theme,
                    selected = selectedTheme == index,
                    onClick = { selectedTheme = index }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            TextButton(
                text = "Cancel",
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            TextButton(
                text = "Confirm",
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```
