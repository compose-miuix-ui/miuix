---
title: OverlayDialog
requiresScaffoldHost: true
prerequisites:
  - Must be used within `Scaffold` to provide `MiuixPopupHost`
  - Using outside `Scaffold` will cause popup content not to render
  - Multiple nested or side-by-side `Scaffold`s are supported without extra configuration
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayDialog

`OverlayDialog` is a dialog component in Miuix used to display important information, collect user input, or confirm user actions. The dialog appears above the current interface and supports custom styles and content layouts.

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=overlayDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger Prerequisite
This component depends on `Scaffold` providing `MiuixPopupHost` to render popup content. It must be used within `Scaffold`, otherwise popup content will not render correctly.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

OverlayDialog component provides basic dialog functionality:

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Dialog",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "Dialog Title",
        summary = "This is a basic dialog example that can contain various content.",
        show = showDialog,
        onDismissRequest = { showDialog = false } // Close dialog
    ) {
        TextButton(
            text = "Confirm",
            onClick = { showDialog = false }, // Close dialog
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

## Properties

::: tip Styles System
`OverlayDialog` resolves visual styling through the unified [Styles System](/guide/styles) (`DialogDefaults.DefaultStyle` → `MiuixTheme.styles.dialog` → `style`). Root `background`, `cornerRadius`, `border`, and `contentPadding` style the dialog surface, while `DialogDefaults.TitlePart` and `DialogDefaults.SummaryPart` style the header texts. Corner radius is left unset in `DialogDefaults.DefaultStyle` so the dialog preserves its presentation-dependent default radius (`DialogDefaults.CornerRadius` when centered on large screens, or derived from the screen corner radius clamped to `32.dp..48.dp` when bottom-attached) unless overridden in theme or caller `style`. Legacy `titleColor`, `summaryColor`, `backgroundColor`, `insideMargin`, and `cornerRadius` overloads remain `@Deprecated` for one release.
:::

### OverlayDialog Properties

| Property Name              | Type                                            | Description                                                                                                                                                     | Default Value                        | Required |
| -------------------------- | ----------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| show                       | Boolean                                         | Whether to show the dialog                                                                                                                                      | -                                    | Yes      |
| modifier                   | Modifier                                        | Modifier applied to the dialog                                                                                                                                  | Modifier                             | No       |
| title                      | String?                                         | Dialog title                                                                                                                                                    | null                                 | No       |
| summary                    | String?                                         | Dialog summary text                                                                                                                                             | null                                 | No       |
| enableWindowDim            | Boolean                                         | Whether to enable dimming layer                                                                                                                                 | true                                 | No       |
| onDismissRequest           | (() -> Unit)?                                   | Called when the user requests dismissal (outside tap or back)                                                                                                   | null                                 | No       |
| onDismissFinished          | (() -> Unit)?                                   | Invoked after the hide animation completes; not invoked if the hide is cancelled mid-flight (e.g., `show` toggled back to true)                                 | null                                 | No       |
| outsideMargin              | DpSize                                          | Dialog external margin                                                                                                                                          | DialogDefaults.outsideMargin         | No       |
| defaultWindowInsetsPadding | Boolean                                         | Whether to apply default window insets padding                                                                                                                  | true                                 | No       |
| renderInRootScaffold       | Boolean                                         | Whether to render the dialog in the root (outermost) Scaffold. When true, the dialog covers the full screen. When false, it renders within the current Scaffold's bounds | true                                 | No       |
| maxWidth                   | Dp                                              | Maximum width of the dialog                                                                                                                                     | DialogDefaults.MaxWidth              | No       |
| largeScreen                | Boolean?                                        | Overrides the large-screen presentation (centered scale/fade instead of bottom slide-in). When null, detected from the window size                              | null                                 | No       |
| dimColor                   | Color                                           | Dimming color before opening/closing and predictive-back progress are applied                                                                                   | MiuixTheme.colorScheme.windowDimming | No       |
| motion                     | DialogMotion                                    | Enter and exit motion; see DialogMotion                                                                                                                         | DialogMotion.Default                 | No       |
| surface                    | (@Composable DialogSurfaceScope.() -> Modifier)? | Replaces the default background and clip, before content padding                                                                                                | null                                 | No       |
| style                      | MiuixStyle                                      | Style overrides merged on top of `DialogDefaults.DefaultStyle` and `MiuixTheme.styles.dialog`                                                                   | MiuixStyle                           | No       |
| content                    | @Composable () -> Unit                          | Dialog content                                                                                                                                                  | -                                    | Yes      |

### DialogDefaults Object

The DialogDefaults object provides default styles, sub-part keys, and layout constants for dialog components.

#### Properties

| Property Name | Type              | Description                                                                                             |
| ------------- | ----------------- | ------------------------------------------------------------------------------------------------------- |
| DefaultStyle  | MiuixStyle        | Built-in default style for dialogs, including `TitlePart` and `SummaryPart` (leaves corner radius adaptive) |
| TitlePart     | MiuixStylePartKey | Sub-part key targeting the title text (`MiuixStylePartKey("Dialog.Title")`)                             |
| SummaryPart   | MiuixStylePartKey | Sub-part key targeting the summary text (`MiuixStylePartKey("Dialog.Summary")`)                         |
| MaxWidth      | Dp                | Default maximum dialog width (`420.dp`)                                                                 |
| CornerRadius  | Dp                | Default corner radius of the centered (large-screen) presentation (`32.dp`)                             |
| outsideMargin | DpSize            | Default dialog external margin (`DpSize(12.dp, 12.dp)`)                                                 |
| insideMargin  | DpSize            | Default dialog internal margin (`DpSize(24.dp, 24.dp)`)                                                 |

#### Functions (Deprecated)

| Function Name     | Return Type | Description                                                                                             |
| ----------------- | ----------- | ------------------------------------------------------------------------------------------------------- |
| titleColor()      | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` and `DialogDefaults.TitlePart` instead                |
| summaryColor()    | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` and `DialogDefaults.SummaryPart` instead              |
| backgroundColor() | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` with `style = ...` instead                            |

### DialogMotion

Presets for how the dialog opens and closes. Both cover the bottom-attached and the centered (large-screen) presentation.

| Preset  | Description |
| ------- | ----------- |
| Default | Standard system dialog motion |
| Glass   | Glass dialog motion, used by `GlassDialog` |

## Advanced Usage

### Custom Surface

The optional `surface` slot replaces the dialog background and clipping while retaining the host's layout, animation, insets and dismissal behavior. The default `style` background and clipping apply only when `surface` is null. The slot receives a `DialogSurfaceScope`:

| Property | Type | Description |
| --- | --- | --- |
| cornerRadius | Dp | Resolved radius, including explicit overrides and screen-dependent defaults |
| scrimColor | State&lt;Color&gt; | Current animated dimming color; transparent when window dimming is disabled |
| scale | State&lt;Float&gt; | Combined opening/closing and predictive-back scale, for screen-aligned backdrop sampling |

Read animated state in the drawing phase so custom drawing follows the host's current animation.

### Custom Styled Dialog

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Custom Styled Dialog",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "Custom Style",
        summary = "This dialog uses custom colors and margins",
        show = showDialog,
        onDismissRequest = { showDialog = false }, // Close dialog
        outsideMargin = DpSize(20.dp, 20.dp),
        style = MiuixStyle {
            background(Color(0xFFF5F5F5))
            contentPadding(30.dp)
            part(DialogDefaults.TitlePart) {
                contentColor(Color.Blue)
            }
            part(DialogDefaults.SummaryPart) {
                contentColor(Color.Gray)
            }
        }
    ) {
        Text(
            text = "Custom Content Area",
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        TextButton(
            text = "Close",
            onClick = { showDialog = false }, // Close dialog
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### Creating a Confirmation Dialog

```kotlin
var showConfirmDialog by remember { mutableStateOf(false) }
var result by remember { mutableStateOf("") }

Scaffold {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(
            text = "Show Confirmation Dialog",
            onClick = { showConfirmDialog = true }
        )
        
        Text("Result: $result")
    }
    
    OverlayDialog(
        title = "Confirm Action",
        summary = "This action is irreversible, do you want to proceed?",
        show = showConfirmDialog,
        onDismissRequest = { showConfirmDialog = false } // Close dialog
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "Cancel",
                onClick = { 
                    result = "User cancelled the action"
                    showConfirmDialog = false // Close dialog
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "Confirm",
                onClick = { 
                    result = "User confirmed the action"
                    showConfirmDialog = false // Close dialog 
                },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```

### Dialog with Input Field

```kotlin
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState

var showDialog by remember { mutableStateOf(false) }
val textFieldState = rememberTextFieldState()

Scaffold {
    TextButton(
        text = "Show Input Dialog",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "Please Enter Content",
        show = showDialog,
        onDismissRequest = { showDialog = false } // Close dialog
    ) {
        TextField(
            state = textFieldState,
            modifier = Modifier.padding(bottom = 16.dp),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "Cancel",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "Confirm",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle // Use theme color
            )
        }
    }
}
```

### Dialog with Form

```kotlin
var showDialog by remember { mutableStateOf(false) }
var dropdownSelectedOption by remember { mutableStateOf(0) }
var switchState by remember { mutableStateOf(false) }
val dropdownOptions = listOf("Option 1", "Option 2")

Scaffold {
    TextButton(
        text = "Show Form Dialog",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "Form Dialog",
        show = showDialog,
        onDismissRequest = { showDialog = false } // Close dialog
    ) {
        Card(
            style = MiuixStyle {
                background(colors.secondaryContainer)
            },
        ) {
            OverlayDropdownPreference(
                title = "Dropdown Selection",
                items = dropdownOptions,
                selectedIndex = dropdownSelectedOption,
                onSelectedIndexChange = { dropdownSelectedOption = it }
            )
            
            SwitchPreference(
                title = "Switch Option",
                checked = switchState,
                onCheckedChange = { switchState = it }
            )
        }
        
        Spacer(Modifier.height(12.dp))
        
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "Cancel",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "Confirm",
                onClick = { showDialog = false }, // Close dialog
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle // Use theme color
            )
        }
    }
}
```

### Dialog with Color Picker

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
                initialColor = selectedColor,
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
                    style = ButtonDefaults.PrimaryStyle, // Use theme color
                    onClick = {
                        showColorDialog = false // Close dialog
                        // Handle confirm logic
                    }
                )
            }
        }
    }
}
```
