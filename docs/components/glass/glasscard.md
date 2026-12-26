---
title: GlassCard
---

# GlassCard

`GlassCard` is a [Card](../basic/card) for content placed on a glass surface such as [GlassBottomSheet](./glassbottomsheet) or [GlassDialog](./glassdialog). It draws a translucent light fill over the glass material instead of an opaque surface color, so the blurred page stays visible through each group.

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassCard" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip Material
`GlassCard` does not sample or blur a backdrop itself. Its fill relies on the glass surface underneath; on an opaque page it looks like a faint tinted card.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

Place cards inside a glass surface body:

```kotlin
GlassBottomSheet(
    show = showSheet,
    onDismissRequest = { showSheet = false },
    backdrop = backdrop,
    title = "Wallpaper",
) { innerPadding ->
    Column(
        modifier = Modifier.padding(innerPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            style = MiuixStyle { contentPadding(horizontal = 16.dp, vertical = 18.dp) },
            onClick = { /* Handle click */ },
        ) {
            Text("Choose from gallery")
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            ArrowPreference(title = "Recent wallpapers", onClick = {})
        }
    }
}
```

## Properties

### GlassCard Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| modifier | Modifier | Modifier applied to the card | Modifier | No |
| style | MiuixStyle | Style overrides merged on top of `GlassCardDefaults.DefaultStyle` and `MiuixTheme.styles.glassCard` | MiuixStyle | No |
| pressFeedbackType | PressFeedbackType | Press feedback type | PressFeedbackType.None | No |
| showIndication | Boolean | Show indication on interaction | false | No |
| holdDownState | Boolean | Whether the card is held down | false | No |
| onClick | (() -> Unit)? | Click callback; `null` makes the card non-interactive | null | No |
| onLongPress | (() -> Unit)? | Long press callback | null | No |
| content | @Composable ColumnScope.() -> Unit | Card content | - | Yes |

::: tip Styles System
`GlassCard` uses the unified [Styles System](/guide/styles). Styles merge as `CardDefaults.DefaultStyle` → `MiuixTheme.styles.card` → `GlassCardDefaults.DefaultStyle` → `MiuixTheme.styles.glassCard` → `style`, so `background`, `contentColor`, `cornerRadius`, `contentPadding`, `border` and the interactive states all apply. Legacy `cornerRadius`, `insideMargin` and `colors` overloads remain `@Deprecated` for one release.
:::

### GlassCardDefaults Object

#### Constants

| Constant Name | Type | Description | Value |
| --- | --- | --- | --- |
| CornerRadius | Dp | Default corner radius | 20.dp |
| InsideMargin | PaddingValues | Default inner padding | CardDefaults.InsideMargin |
| DefaultStyle | MiuixStyle | Built-in style: the translucent glass fill, `onSurfaceContainer` content, `CornerRadius` and `InsideMargin` | `GlassCardDefaults.DefaultStyle` |

#### Methods *(Deprecated)*

| Method Name | Return Type | Description |
| --- | --- | --- |
| color() | Color | *(Deprecated)* Use `GlassCardDefaults.DefaultStyle` with `GlassCard(style = ...)` instead |
| colors(color, contentColor) | CardColors | *(Deprecated)* Use `GlassCard(style = MiuixStyle { background(...); contentColor(...) })` instead |

## Advanced Usage

### Custom Fill

```kotlin
GlassCard(
    style = MiuixStyle { background(Color(0x33FFFFFF)) },
) {
    Text("Stronger fill")
}
```
