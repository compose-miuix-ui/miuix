---
title: GlassDropdownPreference
requiresScaffoldHost: true
prerequisites:
  - Must be used within `Scaffold` to provide `MiuixPopupHost`
  - Using outside `Scaffold` will cause popup content not to render
  - Multiple nested or side-by-side `Scaffold`s are supported without extra configuration
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# GlassDropdownPreference

`GlassDropdownPreference` is a preference row with a glass dropdown. It manages expansion and dismissal; selection state, disabled options and click callbacks live on `DropdownEntry` and `DropdownItem`.

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassDropdownPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger Prerequisite
This component depends on `Scaffold` providing `MiuixPopupHost` to render popup content. It must be used within `Scaffold`, otherwise popup content will not render correctly.
:::

::: warning Background Sampling
When using background sampling, `backdrop` must record opaque content behind the component and exclude the glass surface that samples it. See [Glass Surfaces](/guide/glass#background-sampling) for setup.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
```

## Basic Usage

The page content is recorded by `backdrop`, while `Scaffold` hosts the popup outside that recording. The `items` overload accepts a string list and a selected index.

```kotlin
val backdrop = rememberLayerBackdrop()
val items = listOf("Verbose", "Debug", "Info", "Warn", "Error")
var selectedIndex by remember { mutableIntStateOf(2) }

Scaffold { padding ->
    Column(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        GlassDropdownPreference(
            title = "Log level",
            summary = "Choose which messages to record",
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = { selectedIndex = it },
            backdrop = backdrop,
        )
    }
}
```

Include any page bars that the overlay can cover in `backdrop`, but exclude the popup host and scrim. A null backdrop uses `visuals.containerColor` as the opaque fallback, retaining stroke and shadow.

## Custom Entries

Pass a single `DropdownEntry` when items need their own selection state, click callbacks, summary, icon, or enabled flag. The row shows the first selected item as its value. Item clicks invoke `DropdownItem.onClick` and close the popup by default; set `collapseOnSelection = false` to keep it open.

```kotlin
val backdrop = rememberLayerBackdrop()
var selectedIndex by remember { mutableIntStateOf(0) }
val entry = DropdownEntry(
    items = listOf(
        DropdownItem(
            text = "Option 1",
            selected = selectedIndex == 0,
            onClick = { selectedIndex = 0 },
        ),
        DropdownItem(text = "Option 2", enabled = false),
        DropdownItem(
            text = "Option 3",
            summary = "Supporting text",
            selected = selectedIndex == 2,
            onClick = { selectedIndex = 2 },
        ),
    ),
)

Scaffold { padding ->
    Column(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        GlassDropdownPreference(
            title = "Custom Entry",
            entry = entry,
            backdrop = backdrop,
        )
    }
}
```

`DropdownEntry.enabled = false` disables all items in that group. `DropdownItem.enabled = false` disables one item. Disabled items ignore clicks and use the disabled color.

## Grouped Dropdown

Pass `entries` to show several entry groups separated by dividers. Each item keeps its own selected state and click callback. The grouped overload closes after a click when there is at most one group; pass `collapseOnSelection` explicitly for other behavior. The row value joins the selected item texts with newlines.

```kotlin
var firstSelectedIndex by remember { mutableIntStateOf(0) }
var secondSelectedIndex by remember { mutableIntStateOf(0) }
val entries = listOf(
    DropdownEntry(
        items = listOf("Small", "Medium").mapIndexed { index, text ->
            DropdownItem(
                text = text,
                selected = firstSelectedIndex == index,
                onClick = { firstSelectedIndex = index },
            )
        },
    ),
    DropdownEntry(
        items = listOf("Red", "Green", "Blue").mapIndexed { index, text ->
            DropdownItem(
                text = text,
                selected = secondSelectedIndex == index,
                onClick = { secondSelectedIndex = index },
            )
        },
    ),
)

GlassDropdownPreference(
    title = "Grouped Dropdown",
    entries = entries,
    backdrop = backdrop,
    collapseOnSelection = false,
)
```

## Multi Select

Selection lives on each `DropdownItem`, so several items can be marked selected at once. Keep a set of selected values and toggle it from each item's `onClick`.

```kotlin
var selectedItems by remember { mutableStateOf(setOf("A1", "B2")) }
val entries = listOf(
    DropdownEntry(
        items = listOf("A1", "A2").map { text ->
            DropdownItem(
                text = text,
                selected = text in selectedItems,
                onClick = {
                    selectedItems = if (text in selectedItems) selectedItems - text else selectedItems + text
                },
            )
        },
    ),
    DropdownEntry(
        items = listOf("B1", "B2", "B3").map { text ->
            DropdownItem(
                text = text,
                selected = text in selectedItems,
                onClick = {
                    selectedItems = if (text in selectedItems) selectedItems - text else selectedItems + text
                },
            )
        },
    ),
)

GlassDropdownPreference(
    title = "Multi Select",
    entries = entries,
    backdrop = backdrop,
    collapseOnSelection = false,
)
```

## Component States

- **Collapsed**: Shows the selected value and arrow; `showValue = false` hides only the value.
- **Expanded**: For the string-list overload, selecting an option calls `onSelectedIndexChange` and closes the menu; update `selectedIndex` in the callback. For `entry` and `entries`, selecting an option calls the item's `onClick` and closes the menu when `collapseOnSelection` is true.
- **Disabled**: `enabled = false` or no non-empty entries prevents opening and closes an open popup. Disabled entries or items ignore clicks and use the disabled color.
- **No selection**: An out-of-range `selectedIndex` or entries without a selected item show no selected value or tick.
- **Grouped**: Groups are separated by dividers; empty groups are skipped.

Keep the component composed during exit; no external `if (expanded)` wrapper or anchor measurement is needed.

## Properties

### GlassDropdownPreference Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| onSelectedIndexChange | (Int) -> Unit | Called with the selected option index; the caller updates selection | - | Yes |
| items | List&lt;String&gt; | Available options; an empty list disables the preference | - | Yes |
| selectedIndex | Int | Selected option index; out-of-range values show no selection | - | Yes |
| title | String | Preference title | - | Yes |
| backdrop | Backdrop? | Clean page backdrop excluding the popup host; null uses the fallback | - | Yes |
| modifier | Modifier | Modifier applied to the preference row | Modifier | No |
| enabled | Boolean | Whether the row can open the popup; also requires non-empty options | true | No |
| showValue | Boolean | Display the selected value beside the arrow | true | No |
| renderInRootScaffold | Boolean | Use the outermost Scaffold; false uses the current Scaffold | true | No |
| titleColor | BasicComponentColors | Enabled and disabled title colors | BasicComponentDefaults.titleColor() | No |
| summary | String? | Supporting text beneath the title | null | No |
| summaryColor | BasicComponentColors | Enabled and disabled summary colors | BasicComponentDefaults.summaryColor() | No |
| startAction | (@Composable () -> Unit)? | Leading content | null | No |
| bottomAction | (@Composable () -> Unit)? | Content below the row | null | No |
| insideMargin | PaddingValues | Row content padding | BasicComponentDefaults.InsideMargin | No |
| sizing | GlassPopupSizing | Popup size limits and window safe margin | GlassPopupSizing() | No |
| visuals | GlassPopupVisuals | Popup material, stroke, shadow and fallback color | GlassPopupDefaults.visuals() | No |
| onExpandedChange | ((Boolean) -> Unit)? | Reports target expansion changes, not animation completion | null | No |

### Entry Overload Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| entry | DropdownEntry | Single entry group supplying items, selected state and callbacks | - | Yes |
| collapseOnSelection | Boolean | Whether a click dismisses the popup | true | No |

The `entry` overload accepts the same `title`, `backdrop`, `modifier`, appearance, sizing and callback parameters as the string-list overload; `enabled`, `showValue` and `renderInRootScaffold` keep their defaults.

### Grouped Entries Overload Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| entries | List&lt;DropdownEntry&gt; | Entry groups separated by dividers; empty groups are skipped | - | Yes |
| collapseOnSelection | Boolean | Whether a click dismisses the popup | entries.size &lt;= 1 | No |

The `entries` overload accepts the same `title`, `backdrop`, `modifier`, appearance, sizing and callback parameters as the string-list overload. Its selected value joins selected item texts with newlines.

### DropdownEntry Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| items | List&lt;DropdownItem&gt; | Items shown in this dropdown group | - | Yes |
| enabled | Boolean | Whether this group is enabled. False disables all items; true still respects each item's enabled state | true | No |

### DropdownItem Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| text | String | Text shown for the item | - | Yes |
| enabled | Boolean | Whether the item can be clicked. Disabled items are gray | true | No |
| selected | Boolean | Whether the item is selected | false | No |
| onClick | (() -> Unit)? | Callback invoked when the item is clicked | null | No |
| icon | @Composable ((Modifier) -> Unit)? | Icon shown before the item text | null | No |
| summary | String? | Supporting text shown below the item text | null | No |
| children | List&lt;DropdownItem&gt;? | Optional submenu items; cascading variants only | null | No |

See [shared popup defaults](./glasspopup#shared-defaults) for sizing and appearance options.

## Advanced Usage

### Custom Popup Appearance

Replace the preference call inside the recorded page in the basic example to adjust popup limits and remove the shadow:

```kotlin
GlassDropdownPreference(
    title = "Log level",
    items = items,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { selectedIndex = it },
    backdrop = backdrop,
    showValue = false,
    sizing = GlassPopupSizing(maxWidth = 320.dp, maxHeight = 480.dp),
    visuals = GlassPopupDefaults.visuals(shadow = null),
)
```

### Observing Expansion

Use `onExpandedChange` to update supporting text or coordinate nearby UI. Place the state and preference inside the recorded page:

```kotlin
var expanded by remember { mutableStateOf(false) }

GlassDropdownPreference(
    title = "Log level",
    summary = if (expanded) "Choose a level" else "Choose which messages to record",
    items = items,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { selectedIndex = it },
    backdrop = backdrop,
    onExpandedChange = { expanded = it },
)
```
