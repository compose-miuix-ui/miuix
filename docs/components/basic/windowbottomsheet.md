---
title: WindowBottomSheet
requiresScaffoldHost: false
prerequisites:
  - Can be used anywhere, does not require `Scaffold` or `MiuixPopupHost`
  - Renders at window level
hostComponent: None
popupHost: None
---

# WindowBottomSheet

`WindowBottomSheet` is a window-level bottom sheet component. It renders using platform `Dialog` and does not require `Scaffold` or `MiuixPopupHost`. It supports large-screen optimized animations, system back gesture dismissal, and a composition local to request dismiss from inside content.

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=windowBottomSheet" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip
This component is independent of `Scaffold` and can be used in any composable scope.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.window.WindowBottomSheet
```

## Basic Usage

`WindowBottomSheet` component provides basic bottom sheet functionality:

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

// Can be used anywhere
TextButton(
    text = "Show Window Bottom Sheet",
    onClick = { showBottomSheet = true }
)

WindowBottomSheet(
    show = showBottomSheet,
    title = "Window Bottom Sheet Title",
    onDismissRequest = { showBottomSheet = false }
) {
    val dismiss = LocalDismissState.current
    Text(text = "This is the content of the window bottom sheet")
    TextButton(
        text = "Close",
        onClick = { dismiss?.invoke() }
    )
}
```

## Properties

::: tip Styles System
`WindowBottomSheet` resolves visual styling through the unified [Styles System](/guide/styles) (`BottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.bottomSheet` → `style`). Root `background`, `cornerRadius`, `border`, and `contentPadding` style the sheet panel, while `BottomSheetDefaults.TitlePart` and `BottomSheetDefaults.DragHandlePart` style the header title and top drag handle. Legacy `backgroundColor`, `cornerRadius`, `insideMargin`, and `dragHandleColor` overloads remain `@Deprecated` for one release.
:::

### WindowBottomSheet Properties

| Property Name              | Type                      | Description                                                                                                                                                     | Default Value                     | Required |
| -------------------------- | ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- | -------- |
| show                       | Boolean                   | Whether to show the bottom sheet                                                                                                                                | -                                 | Yes      |
| modifier                   | Modifier                  | Modifier applied to the bottom sheet                                                                                                                            | Modifier                          | No       |
| title                      | String?                   | Optional title. The header takes up space if any of `title`, `startAction`, or `endAction` is non-null (including `title = ""`). The drag handle is unaffected. | null                              | No       |
| startAction                | @Composable (() -> Unit)? | Optional composable for start action (e.g., close button)                                                                                                       | null                              | No       |
| endAction                  | @Composable (() -> Unit)? | Optional composable for end action (e.g., submit button)                                                                                                        | null                              | No       |
| enableWindowDim            | Boolean                   | Whether to enable dimming layer                                                                                                                                 | true                              | No       |
| sheetMaxWidth              | Dp                        | Maximum width of the bottom sheet                                                                                                                               | BottomSheetDefaults.maxWidth      | No       |
| onDismissRequest           | (() -> Unit)?             | Called when the user requests dismissal (outside tap or back)                                                                                                   | null                              | No       |
| onDismissFinished          | (() -> Unit)?             | Invoked after the hide animation completes; not invoked if the hide is cancelled mid-flight (e.g., `show` toggled back to true)                                 | null                              | No       |
| outsideMargin              | DpSize                    | Bottom sheet external margin                                                                                                                                    | BottomSheetDefaults.outsideMargin | No       |
| defaultWindowInsetsPadding | Boolean                   | Whether to apply default window insets padding                                                                                                                  | true                              | No       |
| allowDismiss               | Boolean                   | Whether to allow dismissing the sheet via drag or back gesture                                                                                                  | true                              | No       |
| enableNestedScroll         | Boolean                   | Whether to enable nested scrolling for the content                                                                                                              | true                              | No       |
| motion                     | SheetMotion               | Enter, exit and drag-settle motion; see SheetMotion                                                                                                             | SheetMotion.Default               | No       |
| style                      | MiuixStyle                | Style overrides merged on top of `BottomSheetDefaults.DefaultStyle` and `MiuixTheme.styles.bottomSheet`                                                         | MiuixStyle                        | No       |
| content                    | @Composable () -> Unit    | Bottom sheet content                                                                                                                                            | -                                 | Yes      |

### BottomSheetDefaults Object

The BottomSheetDefaults object provides default styles, sub-part keys, and layout constants for bottom sheet components.

#### BottomSheetDefaults Properties

| Property Name  | Type              | Description                                                                                                         |
| -------------- | ----------------- | ------------------------------------------------------------------------------------------------------------------- |
| DefaultStyle   | MiuixStyle        | Built-in default style for bottom sheets, including `TitlePart` and `DragHandlePart`                                |
| TitlePart      | MiuixStylePartKey | Sub-part key targeting the header title text (`MiuixStylePartKey("BottomSheet.Title")`)                             |
| DragHandlePart | MiuixStylePartKey | Sub-part key targeting the top drag handle bar (`MiuixStylePartKey("BottomSheet.DragHandle")`; uses `contentColor`) |
| cornerRadius   | Dp                | Default corner radius (28.dp)                                                                                       |
| maxWidth       | Dp                | Default maximum width (640.dp)                                                                                      |
| outsideMargin  | DpSize            | Default bottom sheet external margin                                                                                |
| insideMargin   | DpSize            | Default bottom sheet internal margin                                                                                |

#### BottomSheetDefaults Functions (Deprecated)

| Function Name     | Return Type | Description                                                                                             |
| ----------------- | ----------- | ------------------------------------------------------------------------------------------------------- |
| backgroundColor() | Color       | **Deprecated.** Use `BottomSheetDefaults.DefaultStyle` with `style = ...` instead                       |
| dragHandleColor() | Color       | **Deprecated.** Use `BottomSheetDefaults.DefaultStyle` and `BottomSheetDefaults.DragHandlePart` instead |

### SheetMotion

Presets for how the sheet opens, closes and settles after a drag.

| Preset  | Description |
| ------- | ----------- |
| Default | Standard system sheet motion |
| Glass   | Glass sheet motion, used by `GlassBottomSheet` |

## Advanced Usage

### Action Buttons in Header

Use `startAction` and `endAction` to place buttons in the header area. `LocalDismissState` is provided in both action slots and the content slot:

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

WindowBottomSheet(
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
            onClick = { dismiss?.invoke() }
        )
    },
    onDismissRequest = { showBottomSheet = false }
) {
    Text("Content with header action buttons")
}
```

### Dismissing from Content

You can use `LocalDismissState` to dismiss the bottom sheet from within its content:

```kotlin
WindowBottomSheet(
    show = showBottomSheet,
    title = "Dismiss Example",
    onDismissRequest = { showBottomSheet = false }
) {
    val dismiss = LocalDismissState.current

    TextButton(
        text = "Close Bottom Sheet",
        onClick = { dismiss?.invoke() }
    )
}
```
