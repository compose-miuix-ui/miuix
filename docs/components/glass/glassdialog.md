---
title: GlassDialog
requiresScaffoldHost: true
prerequisites:
  - Must be used within `Scaffold` to provide `MiuixPopupHost`
  - Using outside `Scaffold` will cause popup content not to render
  - Multiple nested or side-by-side `Scaffold`s are supported without extra configuration
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# GlassDialog

`GlassDialog` is a glass dialog for confirmations and input. It provides layout, animation, dismissal, and `GlassDialogButton` actions.

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger Prerequisite
This component depends on `Scaffold` providing `MiuixPopupHost` to render popup content. It must be used within `Scaffold`, otherwise popup content will not render correctly.
:::

::: warning Background Sampling
When using background sampling, `backdrop` must record opaque content behind the component and exclude the glass surface that samples it. See [Glass Surfaces](/guide/glass#background-sampling) for setup.
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
```

## Basic Usage

The page `Box` is recorded by `backdrop`; `Scaffold` hosts the overlay outside that recording.

```kotlin
val backdrop = rememberLayerBackdrop()
var showDialog by remember { mutableStateOf(false) }

Scaffold { padding ->
    Box(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        TextButton(text = "Show dialog", onClick = { showDialog = true })
    }

    GlassDialog(
        show = showDialog,
        onDismissRequest = { showDialog = false },
        backdrop = backdrop,
        title = "Discard changes?",
        summary = "Your unsaved changes will be lost.",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
            ) { Text("Cancel", style = MiuixTheme.textStyles.button) }
            GlassDialogButton(
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Destructive,
            ) { Text("Discard", style = MiuixTheme.textStyles.button) }
        }
    }
}
```

When closing, keep the component call in composition until the exit animation finishes. Do not wrap the call in `if (show)`.

Include any page bars that the overlay can cover in `backdrop`, but exclude the popup host and scrim. A null backdrop uses `containerColor`; provide an opaque fill color.

## Properties

### GlassDialog Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| onDismissRequest | () -> Unit | Called on an outside tap or completed Back gesture; update `show` to dismiss | - | Yes |
| show | Boolean | Target visibility of the dialog | - | Yes |
| backdrop | Backdrop? | Clean page backdrop; null selects the opaque fallback | - | Yes |
| modifier | Modifier | Modifier applied to the dialog panel | Modifier | No |
| enableWindowDim | Boolean | Draw and sample the animated scrim | true | No |
| defaultWindowInsetsPadding | Boolean | Apply IME, navigation-bar and caption-bar padding; top safe inset is always applied | true | No |
| renderInRootScaffold | Boolean | Use the outermost Scaffold; false uses the current Scaffold | true | No |
| largeScreen | Boolean? | Overrides the large-screen presentation with a centered scale and fade. When null, detected from the window size | null | No |
| title | String? | Dialog title | null | No |
| summary | String? | Supporting text | null | No |
| maxWidth | Dp | Maximum dialog width | DialogDefaults.MaxWidth | No |
| outsideMargin | DpSize | External margins | DialogDefaults.outsideMargin | No |
| material | GlassMaterial | Blur and ordered color layers | GlassDialogDefaults.material() | No |
| stroke | EdgeStroke? | Edge stroke; null removes it | GlassDialogDefaults.stroke() | No |
| containerColor | Color | Opaque fallback fill | GlassDialogDefaults.containerColor() | No |
| dimColor | Color | Scrim color before animation progress is applied | GlassDialogDefaults.ScrimColor | No |
| style | MiuixStyle | Panel style merged over the `OverlayDialog` defaults, `MiuixTheme.styles.dialog` and `MiuixTheme.styles.glassDialog`: `cornerRadius`, `contentPadding` and `DialogDefaults.TitlePart` / `SummaryPart` colors. The fill comes from `material` and `containerColor`, so `background` has no effect | MiuixStyle | No |
| onDismissFinished | (() -> Unit)? | Called after the hide animation completes, unless hiding is cancelled | null | No |
| content | @Composable () -> Unit | Dialog content, drawn sharply above the material | - | Yes |

### GlassDialogButton Properties {#glassdialogbutton}

`GlassDialogButton` draws an action over the dialog material without separate sampling or blur. It is a [Button](../basic/button) whose style merges `ButtonDefaults.DefaultStyle` → `MiuixTheme.styles.button` → `GlassDialogButtonDefaults.DefaultStyle` → the role style → `MiuixTheme.styles.glassDialogButton` → `style`. `Text` and `Icon` inside it take the style's content color; use `MiuixTheme.textStyles.button` for labels. The caller controls action-row widths, and the button alone does not require `Scaffold`.

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| onClick | () -> Unit | Called when the enabled button is clicked | - | Yes |
| modifier | Modifier | Modifier applied to the button | Modifier | No |
| enabled | Boolean | Whether the button accepts input | true | No |
| role | GlassDialogButtonRole | Action color treatment | GlassDialogButtonRole.Normal | No |
| style | MiuixStyle | Fill and content colors (including `disabled`), `cornerRadius`, minimum size and `contentPadding` | MiuixStyle | No |
| interactionSource | MutableInteractionSource? | Source for observing or driving interactions | null | No |
| indication | Indication? | Press feedback drawn over the fill and content | GlassDialogButtonDefaults.indication() | No |
| content | @Composable RowScope.() -> Unit | Centered button content | - | Yes |

`GlassDialogButtonRole` has three values:

| Value | Description |
| --- | --- |
| Normal | Tonal fill with normal content color |
| Primary | Theme primary fill and matching content color |
| Destructive | Tonal fill with error-colored content |


### glassDialogSurface Properties {#glassdialogsurface}

`glassDialogSurface` returns `@Composable DialogSurfaceScope.() -> Modifier` for the `surface` slot of `OverlayDialog`. It uses the host's scrim, scale and corners — `DialogSurfaceScope.cornerTopStart` … `cornerBottomStart`, which follow a `cornerRadius` set in the dialog's `style`; it does not create a host or handle dismissal.

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| backdrop | Backdrop? | Page backdrop excluding the dialog host and scrim; null uses the fallback | - | Yes |
| material | GlassMaterial | Blur and ordered color layers | GlassDialogDefaults.material() | No |
| stroke | EdgeStroke? | Edge stroke; null removes it | GlassDialogDefaults.stroke() | No |
| containerColor | Color | Opaque fallback fill | GlassDialogDefaults.containerColor() | No |

### GlassDialogDefaults Object

#### Constants

| Constant Name | Type | Description | Value |
| --- | --- | --- | --- |
| ScrimColor | Color | Scrim color before host animation | Color(0x33000000) |

#### Methods

| Method Name | Return Type | Description |
| --- | --- | --- |
| material() | GlassMaterial | Theme-aware `GlassMaterials.dialogGlass` material |
| stroke() | EdgeStroke | Theme-aware `GlassEdgeStrokes.SmallLight` or `SmallDark` edge stroke |
| containerColor() | Color | Theme background color for the opaque fallback |

### GlassDialogButtonDefaults Object

#### Constants

| Constant Name | Type | Description | Value |
| --- | --- | --- | --- |
| CornerRadius | Dp | Default button corner radius | 16.dp |
| MinWidth | Dp | Default minimum width | 0.dp |
| MinHeight | Dp | Default minimum height | 50.dp |
| InsideMargin | PaddingValues | Default content padding | PaddingValues(horizontal = 24.dp) |
| DefaultStyle | MiuixStyle | Built-in style for the `Normal` role: tonal fill and content, corner, minimum size and padding | `GlassDialogButtonDefaults.DefaultStyle` |
| PrimaryStyle | MiuixStyle | Overrides for the `Primary` role | `GlassDialogButtonDefaults.PrimaryStyle` |
| DestructiveStyle | MiuixStyle | Overrides for the `Destructive` role | `GlassDialogButtonDefaults.DestructiveStyle` |

#### Methods

| Method Name | Return Type | Description |
| --- | --- | --- |
| roleStyle(role) | MiuixStyle | The role overrides layered on `DefaultStyle` |
| pressedColor() | Color | Theme `onBackground` with light-mode alpha `31/255` or dark-mode alpha `36/255` |
| indication(pressedColor = pressedColor()) | Indication | Press overlay tinted with `pressedColor` |
| buttonColors(role) | ButtonColors | *(Deprecated)* Use `DefaultStyle` / `roleStyle(role)` with `GlassDialogButton(style = ...)` instead |

## Advanced Usage

### Applying Glass to an Existing Dialog

Use the surface factory when an existing `OverlayDialog` already owns the layout and visibility. With `showDialog` and the clean `backdrop` from the basic example:

```kotlin
OverlayDialog(
    show = showDialog,
    onDismissRequest = { showDialog = false },
    dimColor = GlassDialogDefaults.ScrimColor,
    motion = DialogMotion.Glass,
    surface = glassDialogSurface(backdrop = backdrop),
) {
    GlassDialogButton(
        onClick = { showDialog = false },
        role = GlassDialogButtonRole.Primary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Confirm", style = MiuixTheme.textStyles.button)
    }
}
```

Do not record the scrim into `backdrop`. Set `enableWindowDim = false` to disable dimming.

### Dismissal and Insets

Use `onDismissFinished` for work that waits until exit animation completes. It is not called if `show` returns to `true` before hiding finishes. Keep the dialog composed until then.

With `defaultWindowInsetsPadding = true`, the host applies IME, navigation-bar, and caption-bar padding. Set it to `false` when providing those insets yourself; the top safe inset still applies. In nested Scaffolds, `renderInRootScaffold = false` selects the current host, which must remain outside `backdrop`.
