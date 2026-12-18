---
title: WindowDialog
requiresScaffoldHost: false
prerequisites:
  - Can be used anywhere, does not require `Scaffold` or `MiuixPopupHost`
  - Renders at window level
hostComponent: None
popupHost: None
---

# WindowDialog

`WindowDialog` is a window-level dialog component. It renders using platform `Dialog` and does not require `Scaffold` or `MiuixPopupHost`. It supports large-screen optimized animations, system back gesture dismissal, and a composition local to request dismiss from inside content.

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=windowDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip
This component is independent of `Scaffold` and can be used in any composable scope.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.window.WindowDialog
```

## Basic Usage

```kotlin
var showDialog by remember { mutableStateOf(false) }

TextButton(
    text = "Open",
    onClick = { showDialog = true }
)

WindowDialog(
    title = "WindowDialog",
    summary = "A basic window-level dialog",
    show = showDialog,
    onDismissRequest = { showDialog = false }
) {
    val dismiss = LocalDismissState.current
    TextButton(
        text = "Confirm",
        onClick = { dismiss?.invoke() },
        modifier = Modifier.fillMaxWidth()
    )
}
```

## Properties

::: tip Styles System
`WindowDialog` resolves visual styling through the unified [Styles System](/guide/styles) (`DialogDefaults.DefaultStyle` → `MiuixTheme.styles.dialog` → `style`). Root `background`, `cornerRadius`, `border`, and `contentPadding` style the dialog surface, while `DialogDefaults.TitlePart` and `DialogDefaults.SummaryPart` style the header texts. Corner radius is left unset in `DialogDefaults.DefaultStyle` so the dialog preserves its presentation-dependent default radius (`DialogDefaults.CornerRadius` when centered on large screens, or derived from the screen corner radius clamped to `32.dp..48.dp` when bottom-attached) unless overridden in theme or caller `style`. Legacy `titleColor`, `summaryColor`, `backgroundColor`, `insideMargin`, and `cornerRadius` overloads remain `@Deprecated` for one release.
:::

### WindowDialog Properties

| Property Name              | Type                   | Description                                                                                                                     | Default Value                | Required |
| -------------------------- | ---------------------- | ------------------------------------------------------------------------------------------------------------------------------- | ---------------------------- | -------- |
| show                       | Boolean                | Whether to show the dialog                                                                                                      | -                            | Yes      |
| modifier                   | Modifier               | Root content modifier                                                                                                           | Modifier                     | No       |
| title                      | String?                | Dialog title                                                                                                                    | null                         | No       |
| summary                    | String?                | Dialog summary                                                                                                                  | null                         | No       |
| enableWindowDim            | Boolean                | Whether to enable dimming layer                                                                                                 | true                         | No       |
| onDismissRequest           | (() -> Unit)?          | Called when the user requests dismissal (outside tap or back)                                                                   | null                         | No       |
| onDismissFinished          | (() -> Unit)?          | Invoked after the hide animation completes; not invoked if the hide is cancelled mid-flight (e.g., `show` toggled back to true) | null                         | No       |
| outsideMargin              | DpSize                 | Outer margin (window edges)                                                                                                     | DialogDefaults.outsideMargin | No       |
| defaultWindowInsetsPadding | Boolean                | Apply default insets padding (IME, nav, caption)                                                                                | true                         | No       |
| maxWidth                   | Dp                     | Maximum width of the dialog                                                                                                     | DialogDefaults.MaxWidth      | No       |
| largeScreen                | Boolean?               | Overrides the large-screen presentation (centered scale/fade instead of bottom slide-in). When null, detected from the window size | null                         | No       |
| motion                     | DialogMotion           | Enter and exit motion; see DialogMotion                                                                                         | DialogMotion.Default         | No       |
| style                      | MiuixStyle             | Style overrides merged on top of `DialogDefaults.DefaultStyle` and `MiuixTheme.styles.dialog`                                   | MiuixStyle                   | No       |
| content                    | @Composable () -> Unit | Dialog content                                                                                                                  | -                            | Yes      |

### DialogDefaults

#### Properties

| Name          | Type              | Description                                                                                                 |
| ------------- | ----------------- | ----------------------------------------------------------------------------------------------------------- |
| DefaultStyle  | MiuixStyle        | Built-in default style for dialogs, including `TitlePart` and `SummaryPart` (leaves corner radius adaptive) |
| TitlePart     | MiuixStylePartKey | Sub-part key targeting the title text (`MiuixStylePartKey("Dialog.Title")`)                                 |
| SummaryPart   | MiuixStylePartKey | Sub-part key targeting the summary text (`MiuixStylePartKey("Dialog.Summary")`)                             |
| MaxWidth      | Dp                | Default maximum dialog width (`420.dp`)                                                                     |
| CornerRadius  | Dp                | Default corner radius of the centered (large-screen) presentation (`32.dp`)                                 |
| outsideMargin | DpSize            | Default outer margin for dialog (`DpSize(12.dp, 12.dp)`)                                                    |
| insideMargin  | DpSize            | Default inner padding for dialog (`DpSize(24.dp, 24.dp)`)                                                   |

#### Functions (Deprecated)

| Name              | Return Type | Description                                                                          |
| ----------------- | ----------- | ------------------------------------------------------------------------------------ |
| titleColor()      | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` and `DialogDefaults.TitlePart` instead |
| summaryColor()    | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` and `DialogDefaults.SummaryPart` instead |
| backgroundColor() | Color       | **Deprecated.** Use `DialogDefaults.DefaultStyle` with `style = ...` instead         |

### DialogMotion

Presets for how the dialog opens and closes. Both cover the bottom-attached and the centered (large-screen) presentation.

| Preset  | Description |
| ------- | ----------- |
| Default | Standard system dialog motion |
| Glass   | Glass dialog motion, used by `GlassDialog` |

### LocalDismissState

Provides a `(() -> Unit)?` function to close the current popup from within the content. This is a unified dismiss state provided by all overlay components.

```kotlin
val dismiss = LocalDismissState.current
TextButton(
    text = "Close",
    onClick = { dismiss?.invoke() }
)
```
