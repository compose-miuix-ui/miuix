# CheckboxPreference

`CheckboxPreference` is a checkbox component in Miuix that provides a title, summary, and checkbox
control. It supports click interactions and is commonly used in multi-select settings and selection
lists.

<div style="position: relative; height: 293px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=checkboxPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.CheckboxLocation
```

## Basic Usage

CheckboxPreference component provides basic checkbox functionality:

```kotlin
var isChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "Checkbox Option",
    checked = isChecked,
    onCheckedChange = { isChecked = it }
)
```

## Checkbox with Summary

```kotlin
var notificationsEnabled by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "Notifications",
    summary = "Receive push notifications from the app",
    checked = notificationsEnabled,
    onCheckedChange = { notificationsEnabled = it }
)
```

## Component States

### Disabled State

```kotlin
CheckboxPreference(
    title = "Disabled Checkbox",
    summary = "This checkbox is currently unavailable",
    checked = true,
    onCheckedChange = {},
    enabled = false
)
```

## Checkbox Position

CheckboxPreference supports placing the checkbox on the start or end side:

### Start Checkbox (Default)

```kotlin
var startChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "Start Checkbox",
    summary = "Checkbox is on the start side (default)",
    checked = startChecked,
    onCheckedChange = { startChecked = it },
    checkboxLocation = CheckboxLocation.Start // Default value
)
```

### End Checkbox

```kotlin
var endChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "End Checkbox",
    summary = "Checkbox is on the end side",
    checked = endChecked,
    onCheckedChange = { endChecked = it },
    checkboxLocation = CheckboxLocation.End
)
```

## Properties

::: tip Styling & Theme Slots
Row styles merge `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` → `MiuixTheme.styles.checkboxPreference` → `style`, while the embedded `Checkbox` merges `CheckboxDefaults.DefaultStyle` → `MiuixTheme.styles.checkbox` → `checkboxStyle`. See the [Styles System](/guide/styles) guide for DSL details; legacy color and margin overloads remain `@Deprecated` for one release.
:::

### CheckboxPreference Properties

| Property Name    | Type                               | Description                                                    | Default Value          | Required |
| ---------------- | ---------------------------------- | -------------------------------------------------------------- | ---------------------- | -------- |
| title            | String                             | Title of the checkbox item                                     | -                      | Yes      |
| checked          | Boolean                            | Checkbox checked state                                         | -                      | Yes      |
| onCheckedChange  | ((Boolean) -> Unit)?               | Callback when checkbox state changes                           | -                      | Yes      |
| modifier         | Modifier                           | Modifier applied to component                                  | Modifier               | No       |
| summary          | String?                            | Summary description                                            | null                   | No       |
| startAction      | @Composable (() -> Unit)?          | Custom content on the start side                               | null                   | No       |
| endActions       | @Composable (RowScope.() -> Unit)? | Custom content on the end side                                 | null                   | No       |
| checkboxLocation | CheckboxLocation                   | Checkbox position                                              | CheckboxLocation.Start | No       |
| bottomAction     | @Composable (() -> Unit)?          | Custom bottom content                                          | null                   | No       |
| holdDownState    | Boolean                            | Whether the component is held down                             | false                  | No       |
| enabled          | Boolean                            | Whether component is interactive                               | true                   | No       |
| style            | MiuixStyle                         | Style overrides applied to the underlying `BasicComponent` row | MiuixStyle             | No       |
| checkboxStyle    | MiuixStyle                         | Style overrides applied to the embedded `Checkbox`             | MiuixStyle             | No       |

## Advanced Usage

### With Right Actions

```kotlin
var backupEnabled by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "Auto Backup",
    summary = "Periodically backup your data",
    checked = backupEnabled,
    onCheckedChange = { backupEnabled = it },
    endActions = {
        Text(
            text = if (backupEnabled) "Enabled" else "Disabled",
            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
            modifier = Modifier.padding(end = 6.dp)
        )
    }
)
```

### Nested Checkboxes

```kotlin
var allSelected by remember { mutableStateOf(false) }
var option1 by remember { mutableStateOf(false) }
var option2 by remember { mutableStateOf(false) }
var option3 by remember { mutableStateOf(false) }

Column {
    CheckboxPreference(
        title = "Select All",
        checked = allSelected,
        onCheckedChange = { newState ->
            allSelected = newState
            option1 = newState
            option2 = newState
            option3 = newState
        }
    )
    CheckboxPreference(
        title = "Option 1",
        checked = option1,
        onCheckedChange = {
            option1 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
    CheckboxPreference(
        title = "Option 2",
        checked = option2,
        onCheckedChange = {
            option2 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
    CheckboxPreference(
        title = "Option 3",
        checked = option3,
        onCheckedChange = {
            option3 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
}
```

### Custom Style

```kotlin
var customChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "Custom Style",
    summary = "Checkbox with custom row and control styles",
    checked = customChecked,
    onCheckedChange = { customChecked = it },
    style = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    },
    checkboxStyle = MiuixStyle {
        triStateToggleOn {
            background(colors.secondary)
            contentColor(Color.Red)
        }
    }
)
```

### Using with Dialog

```kotlin
var showDialog by remember { mutableStateOf(false) }
var privacyOption by remember { mutableStateOf(false) }
var analyticsOption by remember { mutableStateOf(false) }

Scaffold {
    ArrowPreference(
        title = "Privacy Settings",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )

    OverlayDialog(
        title = "Privacy Settings",
        show = showDialog,
        onDismissRequest = { showDialog = false } // Close dialog
    ) {
        Card {
            CheckboxPreference(
                title = "Privacy Policy",
                summary = "Agree to the privacy policy terms",
                checked = privacyOption,
                onCheckedChange = { privacyOption = it }
            )

            CheckboxPreference(
                title = "Analytics Data",
                summary = "Allow collection of anonymous usage data to improve services",
                checked = analyticsOption,
                onCheckedChange = { analyticsOption = it }
            )
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            TextButton(
                text = "Cancel",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            TextButton(
                text = "Confirm",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```
