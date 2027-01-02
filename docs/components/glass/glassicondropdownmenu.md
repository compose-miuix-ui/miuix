---
title: GlassIconDropdownMenu
---

# GlassIconDropdownMenu

`GlassIconDropdownMenu` transforms from an existing `GlassIconButton` anchor and manages up to two menu levels. It preserves the glass material, primary-menu stacking and mask, submenu expansion, and transformation back to the button.

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassIconDropdownMenu" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
```

## Basic Usage

Place the menu after the other content in the same full-page root `Box` as its button. The `backdrop` records the page behind the menu and excludes both popup layers. Keep the component composed during its exit animation. System Back requires `LocalNavigationEventDispatcherOwner`.

```kotlin
val anchor = rememberGlassPopupAnchor()
var show by remember { mutableStateOf(false) }
val entry = DropdownEntry(
    items = listOf(
        DropdownItem(text = "Favorites"),
        DropdownItem(
            text = "Sort by",
            children = listOf(DropdownItem(text = "Name"), DropdownItem(text = "Newest")),
        ),
    ),
)

Box(Modifier.fillMaxSize()) {
    // Record the page in backdrop here; exclude the popup layers.
    GlassIconButton(
        onClick = { show = true },
        modifier = Modifier.glassPopupAnchor(anchor, cornerRadius = 24.dp, floating = true),
        backdrop = backdrop,
    ) {
        Text("⋯", Modifier.glassPopupAnchorContent(anchor))
    }
    GlassIconDropdownMenu(
        show = show,
        onDismissRequest = { show = false },
        anchor = anchor,
        anchorContent = { Text("⋯") },
        entry = entry,
        backdrop = backdrop,
        dismissAllOnBackOrOutside = true,
    )
}
```

## Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| show | Boolean | Whether the menu is open | - | Yes |
| onDismissRequest | () -> Unit | Requests dismissal of the entire menu; the caller updates show | - | Yes |
| anchor | GlassPopupAnchor | Shared button/menu anchor | - | Yes |
| anchorContent | @Composable () -> Unit | Copy of the button content during transformation | - | Yes |
| entry / entries | DropdownEntry / List&lt;DropdownEntry&gt; | Single or grouped entries; non-empty children open a submenu | - | Yes |
| backdrop | Backdrop? | Page backdrop; null falls back to the button backdrop and then opaque visuals | - | Yes |
| modifier | Modifier | Modifier applied to the primary panel | Modifier | No |
| secondaryBackdrop | Backdrop? | Scene combined with a primary-menu recording, excluding the submenu itself | backdrop | No |
| sizing | GlassPopupSizing | Panel sizing and safe margins | GlassPopupSizing() | No |
| horizontalAlignment | Alignment.Horizontal | Horizontal alignment relative to the button | Alignment.End | No |
| visuals | GlassPopupVisuals | Expanded glass appearance | GlassPopupDefaults.visuals() | No |
| collapseOnSelection | Boolean | Dismisses the entire menu after leaf selection | true (entry); entries.size &lt;= 1 (entries) | No |
| dismissAllOnBackOrOutside | Boolean | Dismisses both levels on Back or a tap outside both panels; false collapses the submenu first | false | No |

## Dismissal Policy

The default `dismissAllOnBackOrOutside = false` preserves depth-based dismissal: with a submenu open, Back or a tap outside both panels collapses the submenu, and a second action dismisses the primary menu. With `true`, either action dismisses both levels at once.

Under either policy, tapping the submenu header or the masked primary menu only collapses the submenu and does not activate a primary item. `collapseOnSelection` independently controls leaf-selection dismissal.

Predictive Back previews the selected policy, and cancellation restores both expanded panels. Policy changes apply while the menu is open.

Whole-menu dismissal removes the secondary immediately while preserving the primary button transformation and glass material animation. Secondary-only dismissal retains the existing collapse animation.

For manually managed panels, see [GlassTransformPopup](./glasstransformpopup) and [GlassSecondaryPopup](./glasssecondarypopup).
