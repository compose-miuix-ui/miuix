# ArrowPreference

`ArrowPreference` is a directional indicator component in Miuix, typically used for navigation or displaying additional content. It provides a title, summary, and right arrow icon with click interaction support, commonly used in settings, menu items, or list items.

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=arrowPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.preference.ArrowPreference
```

## Basic Usage

The ArrowPreference component provides basic click navigation functionality:

```kotlin
ArrowPreference(
    title = "Setting Item",
    onClick = { /* Handle click event */ }
)
```

## Arrow with Summary

```kotlin
ArrowPreference(
    title = "Wireless Network",
    summary = "Connected to WIFI-HOME",
    onClick = { /* Handle click event */ }
)
```

## Component States

### Disabled State

```kotlin
ArrowPreference(
    title = "Disabled Item",
    summary = "This item is currently unavailable",
    enabled = false,
    onClick = { /* Won't be triggered */ }
)
```

### Hold Down State

ArrowPreference supports controlling the hold-down state through the `holdDownState` parameter, typically used for visual feedback when displaying popup dialogs:

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    ArrowPreference(
        title = "Open Dialog",
        summary = "Click to show dialog",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )
    // Define dialog elsewhere
    OverlayDialog(
        title = "Dialog",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        // Dialog content
    }
}
```

## Properties

::: tip Styling & Theme Slots
Row styles merge `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` → `MiuixTheme.styles.arrowPreference` → `style`. See the [Styles System](/guide/styles) guide for DSL details; legacy color and margin overloads remain `@Deprecated` for one release.
:::

### ArrowPreference Properties

| Property Name | Type                            | Description                                                    | Default Value | Required |
| ------------- | ------------------------------- | -------------------------------------------------------------- | ------------- | -------- |
| title         | String                          | Arrow item title                                               | -             | Yes      |
| modifier      | Modifier                        | Modifier applied to component                                  | Modifier      | No       |
| summary       | String?                         | Arrow item summary description                                 | null          | No       |
| startAction   | @Composable (() -> Unit)?       | Custom start side content                                      | null          | No       |
| endActions    | @Composable RowScope.() -> Unit | Custom end side content (slot)                                 | {}            | No       |
| bottomAction  | @Composable (() -> Unit)?       | Custom bottom content                                          | null          | No       |
| onClick       | (() -> Unit)?                   | Callback triggered on click                                    | null          | No       |
| holdDownState | Boolean                         | Whether component is held down                                 | false         | No       |
| enabled       | Boolean                         | Whether component is interactive                               | true          | No       |
| style         | MiuixStyle                      | Style overrides applied to the underlying `BasicComponent` row | MiuixStyle    | No       |

### ArrowPreferenceDefaults Object

The ArrowPreferenceDefaults object provides default color configuration for the trailing arrow icon.

#### ArrowPreferenceDefaults Methods

| Method Name       | Type              | Description                                         |
| ----------------- | ----------------- | --------------------------------------------------- |
| endActionColors   | EndActionColors   | Returns tint colors used by the trailing arrow icon |

### Arrow Tint

- The trailing arrow icon is always shown and tinted automatically.
- Tint uses `MiuixTheme.colorScheme.onSurfaceVariantActions` when `enabled = true`.
- Tint uses `MiuixTheme.colorScheme.disabledOnSecondaryVariant` when `enabled = false`.

## Advanced Usage

### With Start Icon

```kotlin
ArrowPreference(
    title = "Personal Information",
    summary = "View and edit your profile",
    startAction = {
        Icon(
            imageVector = MiuixIcons.Contacts,
            contentDescription = "Personal Icon",
            tint = MiuixTheme.colorScheme.onBackground,
            modifier = Modifier.padding(end = 16.dp)
        )
    },
    onClick = { /* Handle click event */ }
)
```

### With End Actions

```kotlin
ArrowPreference(
    title = "Storage Space",
    summary = "Manage app storage space",
    endActions = {
        Text("12.5 GB")
    },
    onClick = { /* Handle click event */ }
)
```

### Custom Style

```kotlin
ArrowPreference(
    title = "Custom Style",
    summary = "Custom title, summary, and padding via MiuixStyle",
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        contentPadding(horizontal = 20.dp, vertical = 14.dp)
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    }
)
```

### Using with Dialog

```kotlin
var showDialog by remember { mutableStateOf(false) }
var language by remember { mutableStateOf("Simplified Chinese") }

Scaffold {
    ArrowPreference(
        title = "Language Settings",
        summary = "Select app display language",
        endActions = {
            Text(language)
        },
        onClick = { showDialog = true },
        holdDownState = showDialog
    )
    OverlayDialog(
        title = "Select Language",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        // Dialog content
        Card {
            ArrowPreference(
                title = "Simplified Chinese",
                onClick = {
                    language = "Simplified Chinese"
                    showDialog = false
                }
            )
            ArrowPreference(
                title = "English",
                onClick = {
                    language = "English"
                    showDialog = false
                }
            )
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "Cancel",
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f).padding(top = 8.dp)
            )
        }
    }
}
```
