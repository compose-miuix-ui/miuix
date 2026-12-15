# SwitchPreference

`SwitchPreference` is a switch component in Miuix that provides a title, summary, and a switch control on the right. It supports click interaction and is commonly used in settings items and preference toggles.

<div style="position: relative; height: 231px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=switchPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.preference.SwitchPreference
```

## Basic Usage

The SwitchPreference component provides basic switch functionality:

```kotlin
var isChecked by remember { mutableStateOf(false) }

SwitchPreference(
    title = "Switch Option",
    checked = isChecked,
    onCheckedChange = { isChecked = it }
)
```

## Switch with Summary

```kotlin
var wifiEnabled by remember { mutableStateOf(false) }

SwitchPreference(
    title = "WiFi",
    summary = "Turn on to connect to wireless networks",
    checked = wifiEnabled,
    onCheckedChange = { wifiEnabled = it }
)
```

## Component States

### Disabled State

```kotlin
SwitchPreference(
    title = "Disabled Switch",
    summary = "This switch is currently unavailable",
    checked = true,
    onCheckedChange = {},
    enabled = false
)
```

## Properties

::: tip Styling & Theme Slots
Row styles merge `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` → `MiuixTheme.styles.switchPreference` → `style`, while the trailing `Switch` merges `SwitchDefaults.DefaultStyle` → `MiuixTheme.styles.switch` → `switchStyle`. See the [Styles System](/guide/styles) guide for DSL details; legacy color and margin overloads remain `@Deprecated` for one release.
:::

### SwitchPreference Properties

| Property Name   | Type                            | Description                                                    | Default Value | Required |
| --------------- | ------------------------------- | -------------------------------------------------------------- | ------------- | -------- |
| checked         | Boolean                         | Switch checked state                                           | -             | Yes      |
| onCheckedChange | (Boolean) -> Unit               | Switch state change callback                                   | -             | Yes      |
| title           | String                          | Switch item title                                              | -             | Yes      |
| modifier        | Modifier                        | Component modifier                                             | Modifier      | No       |
| summary         | String?                         | Switch item summary                                            | null          | No       |
| startAction     | @Composable (() -> Unit)?       | Custom start side content                                      | null          | No       |
| endActions      | @Composable RowScope.() -> Unit | Custom end side content (before switch)                        | {}            | No       |
| bottomAction    | @Composable (() -> Unit)?       | Custom bottom side content                                     | null          | No       |
| holdDownState   | Boolean                         | Whether the component is held down                             | false         | No       |
| enabled         | Boolean                         | Component interactive state                                    | true          | No       |
| style           | MiuixStyle                      | Style overrides applied to the underlying `BasicComponent` row | MiuixStyle    | No       |
| switchStyle     | MiuixStyle                      | Style overrides applied to the trailing `Switch`               | MiuixStyle    | No       |

## Advanced Usage

### With Start Icon

```kotlin
var enabled by remember { mutableStateOf(false) }

SwitchPreference(
    title = "Test",
    summary = "Enable to allow testing",
    checked = enabled,
    onCheckedChange = { enabled = it },
    startAction = {
        Icon(
            imageVector = MiuixIcons.Sort,
            contentDescription = "Command Icon",
            tint = MiuixTheme.colorScheme.onBackground,
            modifier = Modifier.padding(end = 12.dp)
        )
    }
)
```

### With End Actions

```kotlin
var locationEnabled by remember { mutableStateOf(false) }

SwitchPreference(
    title = "Location Services",
    summary = "Allow apps to access location information",
    checked = locationEnabled,
    onCheckedChange = { locationEnabled = it },
    endActions = {
        Text(
            text = if (locationEnabled) "Enabled" else "Disabled",
            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
            modifier = Modifier.padding(end = 6.dp)
        )
    }
)
```

### With Animated Content Visibility

```kotlin
var parentEnabled by remember { mutableStateOf(false) }
var childEnabled by remember { mutableStateOf(false) }

Column {
    SwitchPreference(
        title = "Main Setting",
        summary = "Turn on to show more options",
        checked = parentEnabled,
        onCheckedChange = { parentEnabled = it }
    )
    AnimatedVisibility(
        visible = parentEnabled
    ) {
        SwitchPreference(
            title = "Sub Setting",
            summary = "Only available when main setting is enabled",
            checked = childEnabled,
            onCheckedChange = { childEnabled = it }
        )
    }
}
```

### Custom Style

```kotlin
var customEnabled by remember { mutableStateOf(false) }

SwitchPreference(
    title = "Custom Style",
    summary = "Switch with custom row and control styles",
    checked = customEnabled,
    onCheckedChange = { customEnabled = it },
    style = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    },
    switchStyle = MiuixStyle {
        checked {
            background(colors.primary.copy(alpha = 0.2f))
        }
        part(SwitchDefaults.ThumbPart) {
            checked {
                background(colors.primary)
            }
        }
    }
)
```

### Use with Dialog

```kotlin
var showDialog by remember { mutableStateOf(false) }
var option by remember { mutableStateOf(false) }

Scaffold {
    ArrowPreference(
        title = "Advanced Settings",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )
    OverlayDialog(
        title = "Advanced Settings",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        Card {
            SwitchPreference(
                title = "Experimental Features",
                summary = "Enable features under development",
                checked = option,
                onCheckedChange = { option = it }
            )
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
