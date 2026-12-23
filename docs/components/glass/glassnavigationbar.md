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

## Contextual actions

Use `GlassActionBar` for momentary actions. It centers itself in the bottom slot and can be used with side or top navigation.

```kotlin
import top.yukonga.miuix.kmp.glass.GlassActionBar

GlassActionBar(
    items = actions,
    onAction = { index -> performAction(index) },
    backdrop = backdrop,
    visible = showActions,
)
```

Use `enterDelayMillis = 100L` when the action bar replaces a navigation bar that is animating out. Standalone action bars show without an added delay. The height, icon, label and highlight use the navigation bar defaults. The capsule is limited to 82 dp per action plus its two 8 dp insets. The entire capsule is capped at 344 dp.

`onAction` receives the activated item's index. `defaultWindowInsetsPadding` is enabled by default. Use `style`, `alpha`, `stroke`, and `material` to customize the glass surface.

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

Use `visible` to show or hide the group. A fully hidden bar waits 100 ms before returning. If the bar is still leaving, it reverses from its current scale. `alpha` controls material opacity.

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
| style | GlassStyle | Rendering style | GlassDefaults.Style | No |
| shape | GlassShape | Capsule shape | GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50)) | No |
| alpha | Float | Capsule material opacity multiplier | 1f | No |
| visible | Boolean | Target visibility of the whole group | true | No |
| stroke | EdgeStroke? | Capsule stroke; null removes it | GlassNavigationBarDefaults.stroke() | No |
| shadow | GlassShadow? | Capsule shadow; null removes it | GlassShadows.Float | No |
| height | Dp | Minimum capsule height | GlassNavigationBarDefaults.Height | No |
| material | GlassMaterial? | Capsule body; null omits explicit material layers | GlassNavigationBarDefaults.material() | No |
| indicatorColor | Color | Resting indicator fill | GlassNavigationBarDefaults.indicatorColor() | No |
| indicatorPressedColor | Color | Pressed indicator fill | GlassNavigationBarDefaults.indicatorPressedColor() | No |
| selectedColor | Color | Selected icon and label tint | MiuixTheme.colorScheme.onBackground | No |
| unselectedColor | Color | Unselected icon and label tint | MiuixTheme.colorScheme.onBackground | No |
| capsuleMaxWidth | Dp | Maximum capsule width, excluding the trailing action and gap | Dp.Unspecified | No |
| trailingAction | (@Composable () -> Unit)? | Independent action outside the capsule. It scales between 0% and 100% around its center, fading and blurring as the capsule adjusts. | null | No |

### GlassActionBar Properties {#glassactionbar}

| Property | Type | Description | Default | Required |
| --- | --- | --- | --- | --- |
| items | `List<GlassNavigationItem>` | Actions | - | Yes |
| onAction | (Int) -> Unit | Activated action index | - | Yes |
| backdrop | Backdrop? | Sampling source | - | Yes |
| modifier | Modifier | Outer container | Modifier | No |
| visible | Boolean | Target visibility | true | No |
| defaultWindowInsetsPadding | Boolean | Platform insets | true | No |
| enterDelayMillis | Long | Delay from fully hidden | 0L | No |
| style | GlassStyle | Glass style | GlassDefaults.Style | No |
| alpha | Float | Surface opacity | 1f | No |
| stroke | EdgeStroke? | Capsule stroke | GlassNavigationBarDefaults.stroke() | No |
| material | GlassMaterial? | Optional body material | GlassNavigationBarDefaults.material() | No |
| shadow | GlassShadow? | Outer shadow | GlassShadows.Float | No |
| height | Dp | Minimum height | GlassNavigationBarDefaults.Height | No |
| contentColor | Color | Icon and label tint | MiuixTheme.colorScheme.onBackground | No |
| indicatorColor | Color | Pressed fill | GlassNavigationBarDefaults.indicatorPressedColor() | No |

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
| MaxItemWidth | Dp | Item width limit | 82.dp |
| MaxWidth | Dp | Capsule width limit | 344.dp |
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

#### Methods

| Method Name | Return Type | Description |
| --- | --- | --- |
| maxWidth(itemCount) | Dp | Capsule limit including side padding. Negative counts are treated as zero. |
| material() | GlassMaterial | Theme-selected `GlassMaterials.puredThinGlass` |
| stroke() | EdgeStroke | `GlassEdgeStrokes.MiddleLight` in light mode; `MiddleDark` in dark mode |
| indicatorColor() | Color | Black at 0.06 alpha in light mode; white at 0.12 alpha in dark mode |
| indicatorPressedColor() | Color | Black at 0.16 alpha in light mode; white at 0.26 alpha in dark mode |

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
