---
title: GlassDropdownPopup
---

# GlassDropdownPopup

`GlassDropdownPopup` is a glass dropdown menu for presenting choices from a settings row.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassDropdownPopup" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning Background Sampling
When using background sampling, `backdrop` must record opaque content behind the component and exclude the glass surface that samples it. See [Glass Surfaces](/guide/glass#background-sampling) for setup.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorRow
import top.yukonga.miuix.kmp.glass.glassPopupAnchorValue
```

## Basic Usage

- Place the popup last in a full-page `Box`, outside clipping containers. Row and value bounds use window coordinates (`boundsInWindow()`); the popup subtracts its host's window offset.
- Provide system/IME padding as needed and a `LocalNavigationEventDispatcherOwner` for Back handling.
- Control visibility with `show`; do not wrap the call in `if (show)`.

Report the row and only its value/chevron to coordinate the dropdown transition:

```kotlin
val anchor = rememberGlassPopupAnchor()
val items = listOf("Name", "Date", "Size")
var selected by remember { mutableIntStateOf(0) }
var show by remember { mutableStateOf(false) }
var rowBounds by remember { mutableStateOf(Rect.Zero) }

Box(Modifier.fillMaxSize()) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassPopupAnchorRow(anchor)
            .onGloballyPositioned { rowBounds = it.boundsInWindow() }
            .clickable { show = true }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Sort by")
        Text(items[selected], modifier = Modifier.glassPopupAnchorValue(anchor))
    }
    GlassDropdownPopup(
        show = show,
        onDismissRequest = { show = false },
        anchorBounds = rowBounds,
        backdrop = backdrop,
        anchor = anchor,
    ) {
        items.forEachIndexed { index, text ->
            GlassPopupItem(
                text = text,
                selected = selected == index,
                onClick = { selected = index; show = false },
            )
        }
    }
}
```

## Entries

Pass a `DropdownEntry` or a list of `DropdownEntry` groups instead of a content lambda. Item clicks invoke `DropdownItem.onClick`, confirm with haptics, and dismiss the menu when `collapseOnSelection` is true. The `entry` overload defaults to closing; the grouped overload defaults to closing when there is at most one group. Empty groups are skipped and groups are separated by dividers.

```kotlin
val entry = DropdownEntry(
    items = listOf("Name", "Date", "Size").mapIndexed { index, text ->
        DropdownItem(
            text = text,
            selected = selected == index,
            onClick = { selected = index },
        )
    },
)

GlassDropdownPopup(
    entry = entry,
    show = show,
    onDismissRequest = { show = false },
    anchorBounds = rowBounds,
    backdrop = backdrop,
    anchor = anchor,
)
```

## Properties

### GlassDropdownPopup Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| show | Boolean | Whether the panel is open; row input and accessibility actions stop immediately when false | - | Yes |
| onDismissRequest | () -> Unit | Called for an outside tap or Back request | - | Yes |
| anchorBounds | Rect | Settings-row bounds in window coordinates (`boundsInWindow()`) | - | Yes |
| backdrop | Backdrop? | Scene behind the panel; null uses opaque fill with stroke and shadow | - | Yes |
| modifier | Modifier | Modifier applied to the panel | Modifier | No |
| anchor | GlassPopupAnchor? | Optional value alignment and fade coordination anchor; does not supply anchorBounds, backdrop, or visuals | null | No |
| sizing | GlassPopupSizing | Width, height, and safe-margin limits | GlassPopupSizing() | No |
| visuals | GlassPopupVisuals | Panel appearance | GlassPopupDefaults.visuals() | No |
| cornerRadius | Dp | Settled dropdown corner radius | GlassDropdownDefaults.CornerRadius (24.dp) | No |
| contentPadding | PaddingValues | Padding around the rows | PaddingValues(vertical = GlassPopupDefaults.ContentPaddingVertical) | No |
| onDismissFinished | (() -> Unit)? | Called after the collapse animation finishes following an opening | null | No |
| content | @Composable ColumnScope.() -> Unit | Choice rows, usually GlassPopupItems with selected | - | Yes |

### Entry Overload Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| entry | DropdownEntry | Single entry group supplying items and selection state | - | Yes |
| collapseOnSelection | Boolean | Whether a click dismisses the menu | true | No |
| onDismissFinished | (() -> Unit)? | Called after the collapse animation finishes following an opening | null | No |

The `entry` overload accepts the same `show`, `onDismissRequest`, `anchorBounds`, `backdrop`, `modifier`, `anchor`, `sizing`, `visuals`, `cornerRadius` and `contentPadding` parameters as the content overload.

### Grouped Entries Overload Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| entries | List&lt;DropdownEntry&gt; | Entry groups separated by dividers; empty groups are skipped | - | Yes |
| collapseOnSelection | Boolean | Whether a click dismisses the menu | entries.size &lt;= 1 | No |
| onDismissFinished | (() -> Unit)? | Called after the collapse animation finishes following an opening | null | No |

### Defaults

Sizing and appearance options are documented in [GlassPopup shared defaults](./glasspopup#shared-defaults).

## Advanced Usage

### Value alignment and custom appearance

Use `glassPopupAnchorValue` to place the popup against the displayed value on both axes, as MIUI's dropdown preference does. Without this modifier, both axes use `anchorBounds`. A null `backdrop` uses `visuals.containerColor`.

```kotlin
val sizing = GlassPopupSizing(maxWidth = 320.dp, maxHeight = 480.dp)
val visuals = GlassPopupDefaults.visuals(shadow = null)

GlassDropdownPopup(
    show = show,
    onDismissRequest = { show = false },
    anchorBounds = rowBounds,
    backdrop = backdrop,
    anchor = anchor,
    sizing = sizing,
    visuals = visuals,
) {
    GlassPopupItem(text = items[selected], selected = true, onClick = { show = false })
}
```

See the [`GlassTransformPopup` anchor API](./glasstransformpopup#anchor-api) for row/value modifiers.
