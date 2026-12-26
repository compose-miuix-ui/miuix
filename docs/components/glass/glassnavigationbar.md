# GlassNavigationBar

`GlassNavigationBar` is a floating glass navigation bar for top-level destinations. The caller owns selection state and page navigation; an optional trailing action sits outside the capsule.

<div style="position: relative; height: 320px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassNavigationBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning Background Sampling
Record an opaque background without the glass surface itself. See [Glass Surfaces](/guide/glass#background-sampling).
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
```

## Basic Usage

Keep the navigation bar and trailing action outside the backdrop recording. Pass `backdrop = null` to use the theme's `surfaceContainer` fill instead of background sampling.

`homeIcon` and `libraryIcon` are page-provided `ImageVector` icons:

```kotlin
var selectedIndex by remember { mutableIntStateOf(0) }
val items = listOf(
    GlassNavigationItem(homeIcon, label = "Home"),
    GlassNavigationItem(libraryIcon, label = "Library"),
)

GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.padding(horizontal = 24.dp),
)
```

Destinations share the available width. Labels allow two lines. Pressing and dragging only preview the indicator; `onSelect` fires once with the final destination on release. The indicator settles to the `selectedIndex` committed by the caller, including after an external selection change. Cancellation restores the current selection without a callback. Keyboard and accessibility activation still select immediately. Provide `contentDescription` for icon-only items.

## Component States

### Visibility

```kotlin
GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    visible = showNavigation,
)
```

Use `visible` to show or hide the group. `alpha` controls material opacity.

## Properties

### GlassNavigationBar Properties

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| items | List\<GlassNavigationItem> | Ordered destinations | - | Yes |
| selectedIndex | Int | Current destination index | - | Yes |
| onSelect | (Int) -> Unit | Callback for pointer, keyboard and accessibility selection | - | Yes |
| backdrop | Backdrop? | Background sampling source; null uses a solid theme fill | - | Yes |
| modifier | Modifier | Modifier applied to the capsule and action group | Modifier | No |
| defaultWindowInsetsPadding | Boolean | Apply window insets and a corner-based bottom gap, see [Window Insets](#window-insets) | true | No |
| glassStyle | GlassStyle | Rendering style | GlassDefaults.Style | No |
| shape | GlassShape | Capsule shape | GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50)) | No |
| alpha | Float | Capsule material opacity multiplier | 1f | No |
| visible | Boolean | Target visibility of the whole group | true | No |
| stroke | EdgeStroke? | Capsule stroke; null removes it | GlassNavigationBarDefaults.stroke() | No |
| shadow | GlassShadow? | Capsule shadow; null removes it | GlassShadows.Float | No |
| height | Dp | Minimum capsule height | GlassNavigationBarDefaults.Height | No |
| material | GlassMaterial? | Capsule body; null omits explicit material layers | GlassNavigationBarDefaults.material() | No |
| style | MiuixStyle | Color style merged over `GlassNavigationBarDefaults.DefaultStyle` and `MiuixTheme.styles.glassNavigationBar`: `GlassNavigationBarDefaults.ItemPart` sets the icon and label tint (`selected` for the selected tint), `IndicatorPart` the indicator fill (`pressed` for the pressed fill) | MiuixStyle | No |
| trailingAction | (@Composable () -> Unit)? | Independent action outside the capsule; adding or removing it animates scale, opacity, capsule width and spacing | null | No |

### GlassNavigationItem Properties {#glassnavigationitem}

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| icon | ImageVector | Destination icon | - | Yes |
| label | String? | Caption below the icon | null | No |
| contentDescription | String? | Accessibility description; falls back to label | null | No |
| badge | (@Composable () -> Unit)? | Optional badge shown on the item's icon, e.g. a `Badge` | null | No |

### GlassNavigationBarDefaults Object {#glassnavigationbardefaults}

#### Constants

| Constant Name | Type | Description | Default Value |
| --- | --- | --- | --- |
| Height | Dp | Minimum capsule height | 54.dp |
| ActionSpacing | Dp | Capsule-to-action gap | 12.dp |
| IconSize | Dp | Destination icon size | 25.dp |
| LabelSize | Dp | Caption size converted to sp using current density | 11.dp |
| LargeLabelSize | Dp | Caption size when font scale is at least 1.6 | 16.dp |
| ContentPaddingVertical | Dp | Vertical padding around icon and caption | 6.dp |
| LabelSpacing | Dp | Icon-to-caption gap | 0.dp |
| IndicatorPaddingVertical | Dp | Indicator vertical inset | 3.dp |
| ContentPaddingHorizontal | Dp | Horizontal destination inset | 8.dp |
| IndicatorOverhang | Dp | Indicator extension on each side of a destination | 5.dp |
| PressedAlpha | Float | Pressed destination content opacity | 0.6f |
| DefaultStyle | MiuixStyle | Built-in colors: `onBackground` content, the dynamic accent when selected under dynamic colors, and the theme indicator fills | `GlassNavigationBarDefaults.DefaultStyle` |
| ItemPart | MiuixStylePartKey | Part for destination icons and labels (`selected` state) | — |
| IndicatorPart | MiuixStylePartKey | Part for the selection indicator (`pressed` state) | — |

#### Methods

| Method Name | Return Type | Description |
| --- | --- | --- |
| material() | GlassMaterial | Theme-selected `GlassMaterials.puredThinGlass` |
| stroke() | EdgeStroke | `GlassEdgeStrokes.MiddleLight` in light mode; `MiddleDark` in dark mode |
| indicatorColor() | Color | *(Deprecated)* Black at 0.06 alpha in light mode; white at 0.12 alpha in dark mode. Use `IndicatorPart` in `style` instead |
| indicatorPressedColor() | Color | *(Deprecated)* Black at 0.16 alpha in light mode; white at 0.26 alpha in dark mode. Use `IndicatorPart` with `pressed` in `style` instead |

Legacy overloads taking `style: GlassStyle`, `indicatorColor`, `indicatorPressedColor`, `selectedColor` or `unselectedColor` remain `@Deprecated` for one release.

```kotlin
GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    style = MiuixStyle {
        part(GlassNavigationBarDefaults.ItemPart) {
            selected { contentColor(colors.primary) }
        }
    },
)
```

## Advanced Usage

### Window Insets

With `defaultWindowInsetsPadding = true` (the default), the bar group keeps a bottom gap equal to the larger of the system bottom inset and a minimum gap of `(R × 0.38).coerceIn(12.dp, 28.dp)`, where `R` is the screen corner radius, the same rule as `FloatingNavigationBar`. When `R` is unknown or 0 (all platforms except Android), the minimum gap is 21.dp. On iOS the bar instead extends 13.dp into the home-indicator inset, keeping at least 21.dp from the bottom edge to match native tab bars.

Set `defaultWindowInsetsPadding = false` to handle insets yourself.

### Independent Trailing Action

Pass a `GlassIconButton` to `trailingAction`, specifying its backdrop and size:

```kotlin
import top.yukonga.miuix.kmp.glass.GlassIconButton

GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    trailingAction = {
        GlassIconButton(
            onClick = openSearch,
            backdrop = backdrop,
            size = GlassNavigationBarDefaults.Height,
        ) {
            Icon(searchIcon, contentDescription = "Search")
        }
    },
)
```
