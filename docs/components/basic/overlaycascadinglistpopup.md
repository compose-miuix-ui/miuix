---
title: OverlayCascadingListPopup
requiresScaffoldHost: true
prerequisites:
  - Must be used within `Scaffold` to provide `MiuixPopupHost`
  - Using outside `Scaffold` will cause popup content not to render
  - Multiple nested or side-by-side `Scaffold`s are supported without extra configuration
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayCascadingListPopup

`OverlayCascadingListPopup` is a popup list that supports a two-level cascading menu. Items whose `DropdownItem.children` is non-empty become submenu triggers; tapping such an item morphs the popup into a secondary list anchored at the trigger row, while the primary list scales down behind a translucent mask. Cascading depth is limited to **2**.

<div style="position: relative; height: 410px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=overlayCascadingListPopup" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger Prerequisite
This component depends on `Scaffold` providing `MiuixPopupHost` to render popup content. It must be used within `Scaffold`, otherwise popup content will not render correctly.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

Build `entries` so that some `DropdownItem`s carry a non-empty `children` list. The component renders a chevron next to such trigger rows; tapping the trigger expands the second level inline.

```kotlin
var showPopup by remember { mutableStateOf(false) }
var sortIndex by remember { mutableStateOf(0) }
var viewIndex by remember { mutableStateOf(0) }

val sortLabels = listOf("Sort by capture date", "Sort by date added")
val viewLabels = listOf("Group by date", "Compact")
val entries = listOf(
    DropdownEntry(
        items = sortLabels.mapIndexed { idx, label ->
            DropdownItem(
                text = label,
                selected = sortIndex == idx,
                onClick = { sortIndex = idx },
            )
        },
    ),
    DropdownEntry(
        items = listOf(
            DropdownItem(
                text = "View mode",
                children = viewLabels.mapIndexed { idx, label ->
                    DropdownItem(
                        text = label,
                        selected = viewIndex == idx,
                        onClick = { viewIndex = idx },
                    )
                },
            ),
        ),
    ),
)

Scaffold {
    Box {
        TextButton(
            text = "Click to show menu",
            onClick = { showPopup = true },
        )
        OverlayCascadingListPopup(
            show = showPopup,
            entries = entries,
            onDismissRequest = { showPopup = false },
        )
    }
}
```

::: tip Cascading Depth
Cascading depth is capped at 2. Items at the secondary level cannot have their own `children`; deeper trees are silently ignored.
:::

## Component States

### Different Alignments

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    alignment = PopupPositionProvider.Align.Start,
)
```

### Disable Window Dimming

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    enableWindowDim = false,
)
```

### Keep Popup Open After Selection

By default the popup closes when the user picks any leaf item. Set `collapseOnSelection = false` to keep it open (e.g., for multi-select within a submenu).

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    collapseOnSelection = false,
)
```

## Properties

::: tip Styles System
`OverlayCascadingListPopup` resolves visual styling through the unified [Styles System](/guide/styles): `style` customizes the popup container (`ListPopupDefaults.DefaultStyle` → `MiuixTheme.styles.listPopup` → `style`), and `dropdownStyle` customizes every dropdown row (`DropdownDefaults.DefaultStyle` → `MiuixTheme.styles.dropdownItem` → `dropdownStyle`, including `DropdownDefaults.SummaryPart` and `DropdownDefaults.IndicatorPart`). Legacy `dropdownColors` overloads remain `@Deprecated` for one release.
:::

### OverlayCascadingListPopup

| Property Name         | Type                        | Description                                                                                                                                                                     | Default Value                              |
| --------------------- | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| show                  | Boolean                     | Whether to show the popup.                                                                                                                                                      | -                                          |
| entries               | List\<DropdownEntry>        | Grouped dropdown entries; top-level items with non-empty `children` become submenu triggers.                                                                                    | -                                          |
| onDismissRequest      | () -> Unit                  | Called when the user requests dismissal (e.g., clicking outside, tapping the back button).                                                                                      | -                                          |
| popupModifier         | Modifier                    | Modifier applied to the popup body.                                                                                                                                             | Modifier                                   |
| onDismissFinished     | (() -> Unit)?               | Called after the exit animation finishes.                                                                                                                                       | null                                       |
| popupPositionProvider | PopupPositionProvider       | Position strategy for the primary popup relative to its anchor.                                                                                                                 | ListPopupDefaults.DropdownPositionProvider |
| alignment             | PopupPositionProvider.Align | Alignment of the primary popup.                                                                                                                                                 | PopupPositionProvider.Align.End            |
| enableWindowDim       | Boolean                     | Whether to dim the rest of the window while the popup is shown.                                                                                                                 | true                                       |
| maxHeight             | Dp?                         | Maximum height of either menu, capped by the available safe area.                                                                                                               | null                                       |
| minWidth              | Dp                          | Minimum width of the popup.                                                                                                                                                     | 200.dp                                     |
| renderInRootScaffold  | Boolean                     | Whether to render the popup in the root (outermost) Scaffold. When true, the popup covers the full screen. When false, it renders within the current Scaffold's bounds with position compensation. | true                                       |
| collapseOnSelection   | Boolean                     | When true, selecting any leaf dismisses the popup.                                                                                                                              | true                                       |
| style                 | MiuixStyle                  | Style overrides applied to the popup container (`ListPopupDefaults.DefaultStyle` → `MiuixTheme.styles.listPopup`).                                                              | MiuixStyle                                 |
| dropdownStyle         | MiuixStyle                  | Style overrides applied to every dropdown row (`DropdownDefaults.DefaultStyle` → `MiuixTheme.styles.dropdownItem`).                                                             | MiuixStyle                                 |

An additional overload accepts `surface: (@Composable (Shape) -> Modifier)?` after `onDismissRequest` to replace the solid panel background and shadow with a custom surface (such as `glassSurface(...)` from `miuix-glass`).

### DropdownEntry

| Property Name | Type                | Description                                                                                            | Default Value | Required |
| ------------- | ------------------- | ------------------------------------------------------------------------------------------------------ | ------------- | -------- |
| items         | List\<DropdownItem> | Items shown in this dropdown group                                                                     | -             | Yes      |
| enabled       | Boolean             | Whether this group is enabled. False disables all items; true still respects each item's enabled state | true          | No       |

### DropdownItem

| Property Name | Type                              | Description                                                                                                                       | Default Value | Required |
| ------------- | --------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | ------------- | -------- |
| text          | String                            | Text shown for the item                                                                                                           | -             | Yes      |
| enabled       | Boolean                           | Whether the item can be clicked. Disabled items are gray                                                                          | true          | No       |
| selected      | Boolean                           | Whether the item is selected                                                                                                      | false         | No       |
| onClick       | (() -> Unit)?                     | Callback invoked when the item is clicked. Ignored when `children` is non-empty (the click expands the submenu instead)            | null          | No       |
| icon          | @Composable ((Modifier) -> Unit)? | Icon shown before the item text                                                                                                   | null          | No       |
| summary       | String?                           | Summary text shown below the item text                                                                                            | null          | No       |
| children      | List\<DropdownItem>?              | Optional submenu items; only the cascading variants render these as a submenu (depth limited to 2)                                | null          | No       |

### ListPopupDefaults & DropdownDefaults

| Constant Name                       | Type              | Description                                                                                               |
| ----------------------------------- | ----------------- | --------------------------------------------------------------------------------------------------------- |
| `ListPopupDefaults.DefaultStyle`    | MiuixStyle        | Built-in default style for popup containers (`surfaceContainer` background, `16.dp` corner radius)        |
| `DropdownDefaults.DefaultStyle`     | MiuixStyle        | Built-in default style for popup-mode dropdown rows                                                       |
| `DropdownDefaults.DialogDefaultStyle` | MiuixStyle      | Built-in default style for dialog-mode dropdown rows                                                      |
| `DropdownDefaults.SummaryPart`      | MiuixStylePartKey | Sub-part key targeting the summary text and submenu chevron (`MiuixStylePartKey("DropdownItem.Summary")`) |
| `DropdownDefaults.IndicatorPart`    | MiuixStylePartKey | Sub-part key targeting the trailing selection checkmark (`MiuixStylePartKey("DropdownItem.Indicator")`)   |

### DropdownColors (Deprecated)

> Deprecated. Use `dropdownStyle: MiuixStyle` with `OverlayCascadingListPopup` instead. `DropdownDefaults.dropdownColors()` and `DropdownDefaults.dialogDropdownColors()` are also deprecated.

| Property Name          | Type  | Description                             |
| ---------------------- | ----- | --------------------------------------- |
| contentColor           | Color | Color of the option title               |
| summaryColor           | Color | Color of the option summary             |
| containerColor         | Color | Background color of the option          |
| selectedContentColor   | Color | Title color of the selected option      |
| selectedSummaryColor   | Color | Summary color of the selected option    |
| selectedContainerColor | Color | Background color of the selected option |
| selectedIndicatorColor | Color | Color of the selected indicator icon    |

### PopupPositionProvider.Align

| Value       | Description                                         |
| ----------- | --------------------------------------------------- |
| Start       | Aligns the popup to the start of the anchor.        |
| End         | Aligns the popup to the end of the anchor.          |
| TopStart    | Aligns the popup to the top-start of the anchor.    |
| TopEnd      | Aligns the popup to the top-end of the anchor.      |
| BottomStart | Aligns the popup to the bottom-start of the anchor. |
| BottomEnd   | Aligns the popup to the bottom-end of the anchor.   |
