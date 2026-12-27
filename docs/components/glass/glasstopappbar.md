# GlassTopAppBar

`GlassTopAppBar` is a glass top bar with collapsing titles and action slots. Use [GlassIconButton](./glassiconbutton) for matching navigation and action buttons.

When `expandable` is enabled and `scrollBehavior` is provided, the background band follows the collapse progress. Otherwise, it fades in when content is scrolled and fades out at the top. `backgroundAlpha` scales the band opacity in both cases.

The default band follows the measured title, subtitle and `bottomContent` height. A smooth fade starts 12.dp inside the bottom edge and ends at `bandOverhang` below it. This keeps the lower subtitle area covered while providing a long fading tail without an opaque extension below the bar. The full fade fits inside the background layer even at partial opacity, so it does not suddenly appear when scrolling reaches full opacity. This does not increase foreground layout height. Custom brushes retain their existing stretched-band behavior.

With the default button size, the controls sit at least 12.dp from the window top and align with [GlassNavigationRail](./glassnavigationrail). A custom `buttonSize` changes the space above the button within the bar.

<div style="position: relative; height: 440px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassTopAppBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning Background Sampling
Record an opaque background without the glass surface itself. See [Glass Surfaces](/guide/glass#background-sampling).
:::

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
```

## Basic Usage

```kotlin
val backdrop = rememberLayerBackdrop()
val listState = rememberLazyListState()
val scrollBehavior = MiuixScrollBehavior()

Scaffold(
    topBar = {
        GlassTopAppBar(
            title = "Library",
            isContentScrolled = listState.canScrollBackward,
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                GlassIconButton(onClick = onBack) {
                    Icon(backIcon, contentDescription = "Back")
                }
            },
        )
    },
) { padding ->
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.surface),
        contentPadding = padding,
    ) {
        items(50) { index ->
            Text("Item $index", modifier = Modifier.padding(16.dp))
        }
    }
}
```

Only the list is recorded into `backdrop`. The glass controls use the bar's backdrop and material automatically.

## Component States

### Content at the Top or Scrolled

- Use `listState.canScrollBackward` for `isContentScrolled`. The scrolled state controls the button material and the background band when the band is independent of collapse progress. The overload without `isContentScrolled` infers the state from `scrollBehavior` or treats content as scrolled when no behavior is provided.
- Elastic overscroll can also trigger the button material and the scroll-driven band. Bind `overScrollVertical(onOffsetChanged = ...)` before `.nestedScroll(...)`. See [Overscroll](/guide/utils#vertical-overscroll).

### Switching Top Bar Buttons

Supply or remove either alternate slot independently, or use `showAlternateButtons` to switch both together. Custom controls fade with the slot. Each `GlassIconButton` scales between 60% and 100% about its center, with a fade and self-blur. Outgoing buttons stop responding as soon as they begin to exit.

```kotlin
GlassTopAppBar(
    title = "Library",
    navigationIcon = { GlassIconButton(onClick = onBack) { Icon(backIcon, contentDescription = "Back") } },
    showAlternateButtons = selecting,
    alternateNavigationIcon = { GlassIconButton(onClick = onClose) { Icon(closeIcon, contentDescription = "Close") } },
    alternateActions = {},
)
```

## Properties

### GlassTopAppBar Properties

These parameters are shared by both overloads:

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| title | String | Compact title | - | Yes |
| modifier | Modifier | Modifier applied to the whole bar and background band | Modifier | No |
| contentModifier | Modifier | Modifier applied only to the foreground bar | Modifier | No |
| expandable | Boolean | Allow the large title to expand; false keeps the bar compact | true | No |
| backdrop | Backdrop? | Background sampling source; null uses button fallback fills | null | No |
| largeTitle | String | Expanded title | title | No |
| subtitle | String | Subtitle | "" | No |
| scrollBehavior | ScrollBehavior? | Title collapse and shadow behavior | null | No |
| bandBrush | Brush | Background band gradient | GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.surface) | No |
| bandOverhang | Dp | Band extension below the bar | GlassTopAppBarDefaults.BandOverhang | No |
| titleBlurRadius | Dp | Maximum blur radius during title collapse/expand transitions | GlassTopAppBarDefaults.TitleBlurRadius | No |
| style | GlassStyle | Rendering style; does not replace the default button material | GlassDefaults.Style | No |
| alpha | Float | Additional button surface opacity multiplier | 1f | No |
| buttonSize | Dp | Default diameter for nested glass buttons | GlassTopAppBarDefaults.ButtonSize | No |
| buttonShape | GlassShape | Default shape for nested glass buttons | GlassShape(buttonSize / 2) | No |
| fill | Color | Button fallback fill | GlassTopAppBarDefaults.buttonFill() | No |
| stroke | EdgeStroke? | Button stroke; null removes it | GlassTopAppBarDefaults.buttonStroke() | No |
| buttonShadow | GlassShadow? | Button shadow; null removes it | GlassShadows.Regular | No |
| defaultWindowInsetsPadding | Boolean | Apply horizontal cutout and navigation bar insets and use the rail’s top insets. Top system-bar insets always apply | true | No |
| titleAlpha | () -> Float | Draw-phase opacity multiplier for compact and large titles and subtitles | { 1f } | No |
| navigationIcon | @Composable () -> Unit | Leading control slot | {} | No |
| actions | @Composable RowScope.() -> Unit | Trailing action slot | {} | No |
| showAlternateButtons | Boolean? | Null switches each side by slot presence. False forces regular buttons | null | No |
| alternateNavigationIcon | (@Composable () -> Unit)? | Alternate leading slot. Null keeps the regular slot | null | No |
| alternateActions | (@Composable RowScope.() -> Unit)? | Alternate trailing slot. Null keeps the regular slot. An empty slot hides trailing actions | null | No |
| bottomContent | @Composable () -> Unit | Content below the titles | {} | No |

The explicit-overlap overload adds one required parameter:

| Property Name | Type | Description | Default Value | Required |
| --- | --- | --- | --- | --- |
| isContentScrolled | Boolean | Explicit button material floating state and background band visibility | - | Yes |

### GlassTopAppBarDefaults Object {#glasstopappbardefaults}

#### Constants

| Constant Name | Type | Description | Default Value |
| --- | --- | --- | --- |
| HorizontalPadding | Dp | Leading and trailing control inset | 12.dp |
| RampStart | Dp | Shadow ramp start offset | 0.dp |
| RampDistance | Dp | Scroll distance for the shadow ramp | 32.dp |
| TitleBlurRadius | Dp | Title transition blur radius | 8.dp |
| ButtonSize | Dp | Button diameter | 44.dp |
| ProgressiveBlurRadius | Dp | Maximum blur radius of the progressive background band | 20.dp |
| ProgressiveBlurOverhang | Dp | Minimum extension of the progressive background band below the bar | 18.dp |
| ProgressiveBlurRampDistance | Dp | Scroll distance over which the progressive band fades in | 48.dp |
| PressedContentAlpha | Float | Content opacity while pressed | 0.6f |
| BandOverhang | Dp | Band extension below the bar (floored to `ProgressiveBlurOverhang` when `progressiveBlur = true`) | 10.dp |

#### Methods

| Method Name | Return Type | Description |
| --- | --- | --- |
| collapseRamp(scrollBehavior: ScrollBehavior?, visualContentOffset: (() -> Float)? = null) | State\<Float> | Shadow progress from the supplied position or behavior; returns 1f when neither is provided |
| buttonFill() | Color | `surfaceContainerHigh` |
| buttonMaterial() | GlassMaterial | Theme-selected `GlassMaterials.puredThinGlass` |
| buttonStroke() | EdgeStroke | `GlassEdgeStrokes.SmallLight` in light mode; `SmallDark` in dark mode |
| buttonPressedOverlay() | Color | Black at 0.10 alpha in light mode; white at 0.14 alpha in dark mode |
| bandBrush(color: Color) | Brush | Vertical page-color gradient, smoothly fading from translucent near the top to transparent at the bottom |

## Advanced Usage

### Adding Tabs

Place [GlassTabRow or GlassSegmentedTabRow](./glasstabrow#inside-glasstopappbar) in `bottomContent`. They inherit the backdrop and blur; set `surfaceAlpha` from page scroll state.

With `progressiveBlur = true`, non-empty `bottomContent` is included automatically in the progressive band's coverage. The band follows the measured slot height and title collapse without changing layout height. With no bottom content, it keeps the compact-toolbar coverage. Tabs in `bottomContent` use the bar's backdrop context while retaining their own glass material and styling.

### Transforming the Foreground

Use `contentModifier` to transform foreground content without moving the background band, and `titleAlpha` to fade titles independently of controls:

```kotlin
GlassTopAppBar(
    title = "Library",
    isContentScrolled = listState.canScrollBackward,
    backdrop = backdrop,
    scrollBehavior = scrollBehavior,
    contentModifier = Modifier.graphicsLayer { translationY = foregroundOffsetPx },
    titleAlpha = { titleOpacity },
)
```

The band's overhang, button shadows and title blur do not increase layout height. Avoid clipping them in parent containers.
