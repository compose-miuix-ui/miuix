---
title: OverlayBottomSheet
requiresScaffoldHost: true
prerequisites:
  - Must be used within `Scaffold` to provide `MiuixPopupHost`
  - Using outside `Scaffold` will cause popup content not to render
  - Multiple nested or side-by-side `Scaffold`s are supported without extra configuration
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayBottomSheet

`OverlayBottomSheet` is a bottom sheet component in Miuix that slides up from the bottom of the screen. Supports swipe-to-dismiss gestures and custom styling.

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=overlayBottomSheet" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger Prerequisite
This component depends on `Scaffold` providing `MiuixPopupHost` to render popup content. It must be used within `Scaffold`, otherwise popup content will not render correctly.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.LocalDismissState
```

## Basic Usage

OverlayBottomSheet component provides basic bottom sheet functionality:

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Bottom Sheet",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Bottom Sheet Title",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text(text = "This is the content of the bottom sheet")
    }
}
```

## Properties

::: tip Styles System
`OverlayBottomSheet` resolves visual styling through the unified [Styles System](/guide/styles) (`BottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.bottomSheet` → `style`). Root `background`, `cornerRadius`, `border`, and `contentPadding` style the sheet panel, while `BottomSheetDefaults.TitlePart` and `BottomSheetDefaults.DragHandlePart` style the header title and top drag handle. Legacy `backgroundColor`, `cornerRadius`, `insideMargin`, and `dragHandleColor` overloads remain `@Deprecated` for one release.
:::

### OverlayBottomSheet Properties

| Property Name              | Type                                                  | Description                                                                                                                                                           | Default Value                         | Required |
| -------------------------- | ----------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------- | -------- |
| show                       | Boolean                                               | Whether to show the bottom sheet                                                                                                                                      | -                                     | Yes      |
| modifier                   | Modifier                                              | Modifier applied to the bottom sheet                                                                                                                                  | Modifier                              | No       |
| title                      | String?                                               | Optional title. The header takes up space if any of `title`, `startAction`, or `endAction` is non-null (including `title = ""`). The drag handle is unaffected.       | null                                  | No       |
| startAction                | @Composable (() -> Unit)?                             | Optional composable for start action (e.g., close button)                                                                                                             | null                                  | No       |
| endAction                  | @Composable (() -> Unit)?                             | Optional composable for end action (e.g., submit button)                                                                                                              | null                                  | No       |
| enableWindowDim            | Boolean                                               | Whether to enable dimming layer                                                                                                                                       | true                                  | No       |
| sheetMaxWidth              | Dp                                                    | Maximum width of the bottom sheet                                                                                                                                     | BottomSheetDefaults.maxWidth          | No       |
| onDismissRequest           | (() -> Unit)?                                         | Called when the user requests dismissal (outside tap or back)                                                                                                         | null                                  | No       |
| onDismissFinished          | (() -> Unit)?                                         | Invoked after the hide animation completes; not invoked if the hide is cancelled mid-flight (e.g., `show` toggled back to true)                                       | null                                  | No       |
| outsideMargin              | DpSize                                                | Bottom sheet external margin                                                                                                                                          | BottomSheetDefaults.outsideMargin     | No       |
| defaultWindowInsetsPadding | Boolean                                               | Whether to apply default window insets padding                                                                                                                        | true                                  | No       |
| allowDismiss               | Boolean                                               | Whether to allow dismissing the sheet via drag or back gesture                                                                                                        | true                                  | No       |
| enableNestedScroll         | Boolean                                               | Whether to enable nested scrolling for the content                                                                                                                    | true                                  | No       |
| renderInRootScaffold       | Boolean                                               | Whether to render the bottom sheet in the root (outermost) Scaffold. When true, it covers the full screen. When false, it renders within the current Scaffold's bounds | true                                  | No       |
| dimColor                   | Color                                                 | Dimming color before opening, closing and drag progress are applied                                                                                                   | MiuixTheme.colorScheme.windowDimming  | No       |
| motion                     | SheetMotion                                           | Enter, exit and drag-settle motion; see SheetMotion                                                                                                                   | SheetMotion.Default                   | No       |
| surface                    | (@Composable BottomSheetSurfaceScope.() -> Modifier)? | Replaces the background and clipping, including the elastic bottom extension                                                                                          | null                                  | No       |
| style                      | MiuixStyle                                            | Style overrides merged on top of `BottomSheetDefaults.DefaultStyle` and `MiuixTheme.styles.bottomSheet`                                                               | MiuixStyle                            | No       |
| content                    | @Composable () -> Unit                                | Bottom sheet content                                                                                                                                                  | -                                     | Yes      |

### BottomSheetDefaults Object

The BottomSheetDefaults object provides default styles, sub-part keys, and layout constants for bottom sheet components.

#### BottomSheetDefaults Properties

| Property Name  | Type              | Description                                                                                                       |
| -------------- | ----------------- | ----------------------------------------------------------------------------------------------------------------- |
| DefaultStyle   | MiuixStyle        | Built-in default style for bottom sheets, including `TitlePart` and `DragHandlePart`                              |
| TitlePart      | MiuixStylePartKey | Sub-part key targeting the header title text (`MiuixStylePartKey("BottomSheet.Title")`)                           |
| DragHandlePart | MiuixStylePartKey | Sub-part key targeting the top drag handle bar (`MiuixStylePartKey("BottomSheet.DragHandle")`; uses `contentColor`) |
| cornerRadius   | Dp                | Default corner radius (28.dp)                                                                                     |
| maxWidth       | Dp                | Default maximum width (640.dp)                                                                                    |
| outsideMargin  | DpSize            | Default bottom sheet external margin                                                                              |
| insideMargin   | DpSize            | Default bottom sheet internal margin                                                                              |

#### BottomSheetDefaults Functions (Deprecated)

| Function Name     | Return Type | Description                                                                                                     |
| ----------------- | ----------- | --------------------------------------------------------------------------------------------------------------- |
| backgroundColor() | Color       | **Deprecated.** Use `BottomSheetDefaults.DefaultStyle` with `style = ...` instead                               |
| dragHandleColor() | Color       | **Deprecated.** Use `BottomSheetDefaults.DefaultStyle` and `BottomSheetDefaults.DragHandlePart` instead         |

### SheetMotion

Presets for how the sheet opens, closes and settles after a drag.

| Preset  | Description |
| ------- | ----------- |
| Default | Standard system sheet motion |
| Glass   | Glass sheet motion, used by `GlassBottomSheet` |

## Advanced Usage

### Custom Surface

The optional `surface` slot replaces the default `style` background and clipping while preserving the handle, content layout, insets, slide animation, nested scrolling and dismissal. Its receiver is `BottomSheetSurfaceScope`:

| Property | Type | Description |
| --- | --- | --- |
| `cornerRadius` | Dp | Resolved top radius; bottom corners remain square |
| `scrimColor` | State&lt;Color&gt; | Animated dim color; transparent when window dimming is disabled |
| `isOverscroll` | Boolean | True for the exposed bottom extension during upward overscroll; its radius is zero |

Read animated state during drawing. A custom surface can be called for both the sheet and its elastic extension; omit edge strokes on the latter.

### Custom Styled Bottom Sheet

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Custom Styled Bottom Sheet",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Custom Style",
        outsideMargin = DpSize(16.dp, 0.dp),
        style = MiuixStyle {
            background(colors.surfaceVariant)
            contentPadding(start = 32.dp, top = 0.dp, end = 32.dp, bottom = 16.dp)
            part(BottomSheetDefaults.DragHandlePart) {
                contentColor(colors.primary)
            }
        },
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column {
            Text("Custom styled bottom sheet")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "Close",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

### Bottom Sheet with List Content

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }
var selectedItem by remember { mutableStateOf("") }

Scaffold {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(
            text = "Show Selection List",
            onClick = { showBottomSheet = true }
        )
        
        Text("Selected: $selectedItem")
    }

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Select Item",
        onDismissRequest = { showBottomSheet = false }
    ) {
        LazyColumn {
            items(20) { index ->
                Text(
                    text = "Item ${index + 1}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedItem = "Item ${index + 1}"
                            showBottomSheet = false
                        }
                        .padding(vertical = 12.dp)
                )
            }
        }
    }
}
```

### Without Dimming Layer

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Bottom Sheet Without Dim",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "No Dimming",
        enableWindowDim = false,
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text("This bottom sheet has no background dimming layer")
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            text = "Close",
            onClick = { showBottomSheet = false },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### Bottom Sheet with Action Buttons

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Bottom Sheet with Actions",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Action Sheet",
        startAction = {
            val dismiss = LocalDismissState.current
            TextButton(
                text = "Cancel",
                onClick = { dismiss?.invoke() }
            )
        },
        endAction = {
            val dismiss = LocalDismissState.current
            TextButton(
                text = "Confirm",
                onClick = { dismiss?.invoke() },
                style = ButtonDefaults.PrimaryStyle
            )
        },
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text("Content with custom header actions")
        Spacer(modifier = Modifier.height(16.dp))
        Text("Start and end action buttons are displayed in the header")
    }
}
```

### Bottom Sheet with Form

```kotlin
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState

var showBottomSheet by remember { mutableStateOf(false) }
val textFieldState = rememberTextFieldState()
var switchState by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Form Bottom Sheet",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Settings Form",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Card(
            style = MiuixStyle {
                background(colors.secondaryContainer)
            },
        ) {
            TextField(
                state = textFieldState,
                modifier = Modifier.padding(vertical = 12.dp),
                label = "Enter content",
                lineLimits = TextFieldLineLimits.SingleLine,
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
                onClick = { showBottomSheet = false },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "Confirm",
                onClick = { showBottomSheet = false },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```

### Adaptive Content Height

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Adaptive Height Bottom Sheet",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Adaptive Height",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text("The height adapts to content")
            Spacer(modifier = Modifier.height(16.dp))
            Text("Add as much content as needed")
            Spacer(modifier = Modifier.height(16.dp))
            Text("But will not cover the status bar area")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "Close",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

### Non-Dismissible Bottom Sheet

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "Show Non-Dismissible Bottom Sheet",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "Non-Dismissible",
        allowDismiss = false,
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text("This bottom sheet cannot be dismissed by dragging or back gesture")
            Spacer(modifier = Modifier.height(16.dp))
            Text("You must explicitly close it using the button below")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "Close",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```
