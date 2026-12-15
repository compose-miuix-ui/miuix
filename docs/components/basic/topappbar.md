# TopAppBar

`TopAppBar` is a top application bar component in Miuix, used to provide navigation, title, and action buttons at the top of the interface. It supports both large title and regular modes, as well as dynamic effects during scrolling.

This component is typically used in conjunction with the `Scaffold` component to maintain consistent layout and behavior across different pages in the application.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=topAppBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

### Small TopAppBar

```kotlin
Scaffold(
    topBar = {
        SmallTopAppBar(
            title = "Title",
            navigationIcon = {
                IconButton(onClick = { /* Handle click event */ }) {
                    Icon(MiuixIcons.Back, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { /* Handle click event */ }) {
                    Icon(MiuixIcons.More, contentDescription = "More")
                }
            }
        )
    }
)
```

### Large TopAppBar

```kotlin
Scaffold(
    topBar = {
        TopAppBar(
            title = "Title",
            largeTitle = "Large Title", // If not specified, title value will be used
            navigationIcon = {
                IconButton(onClick = { /* Handle click event */ }) {
                    Icon(MiuixIcons.Back, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { /* Handle click event */ }) {
                    Icon(MiuixIcons.More, contentDescription = "More")
                }
            }
        )
    }
)
```

## Large TopAppBar Scroll Behavior (Using Scaffold)

TopAppBar supports changing its display state when content scrolls:

```kotlin
val scrollBehavior = MiuixScrollBehavior()

Scaffold(
    topBar = {
        TopAppBar(
            title = "Title",
            largeTitle = "Large Title", // If not specified, title value will be used
            scrollBehavior = scrollBehavior
        )
    }
) { paddingValues ->
    // Content area needs to consider padding
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            // Bind TopAppBar scroll behavior
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentPadding = PaddingValues(top = paddingValues.calculateTopPadding())
    ) {
        // List content
    }
}
```

## Custom Styles

### Custom Colors

```kotlin
TopAppBar(
    title = "Title",
    style = MiuixStyle {
        background(colors.primary)
        contentColor(colors.onPrimary)
        part(TopAppBarDefaults.LargeTitlePart) {
            contentColor(colors.onPrimary)
        }
        part(TopAppBarDefaults.SubtitlePart) {
            contentColor(colors.onPrimary.copy(alpha = 0.8f))
        }
    }
)
```

### Custom Content Padding

```kotlin
TopAppBar(
    title = "Title",
    titlePadding = 32.dp
)
```

### Custom Icon Padding

```kotlin
TopAppBar(
    title = "Title",
    navigationIconPadding = 12.dp,
    actionIconPadding = 12.dp
)
```

## Properties

::: tip Styles System
`TopAppBar` and `SmallTopAppBar` resolve visual styling through the unified [Styles System](/guide/styles) (`TopAppBarDefaults.DefaultStyle` → `MiuixTheme.styles.topAppBar` → `style`). The root scope styles the bar background, border, and collapsed title (`contentColor`); `TopAppBarDefaults.LargeTitlePart` overrides the expanded large title (inheriting root `contentColor` when unset); and `TopAppBarDefaults.SubtitlePart` styles the subtitle. Legacy `color`, `titleColor`, `largeTitleColor`, and `subtitleColor` overloads remain `@Deprecated` for one release.
:::

### TopAppBar Properties

| Property Name              | Type                            | Description                                                                                       | Default Value                           | Required |
| -------------------------- | ------------------------------- | ------------------------------------------------------------------------------------------------- | --------------------------------------- | -------- |
| title                      | String                          | Top bar title                                                                                     | -                                       | Yes      |
| modifier                   | Modifier                        | Modifier applied to the top bar                                                                   | Modifier                                | No       |
| expandable                 | Boolean                         | Allow the large title to expand; false keeps the bar compact                                      | true                                    | No       |
| largeTitle                 | String                          | Large title text                                                                                  | title                                   | No       |
| subtitle                   | String                          | Subtitle text displayed below the title bar                                                       | ""                                      | No       |
| navigationIcon             | @Composable () -> Unit          | Composable function for navigation icon area                                                      | {}                                      | No       |
| actions                    | @Composable RowScope.() -> Unit | Composable function for action buttons area                                                       | {}                                      | No       |
| scrollBehavior             | ScrollBehavior?                 | Controls top bar scroll behavior                                                                  | null                                    | No       |
| defaultWindowInsetsPadding | Boolean                         | Whether to apply default window insets padding                                                    | true                                    | No       |
| style                      | MiuixStyle                      | Style overrides merged on top of `TopAppBarDefaults.DefaultStyle` and `MiuixTheme.styles.topAppBar` | MiuixStyle                              | No       |
| titlePadding               | Dp                              | Horizontal padding of the title and large title                                                   | TopAppBarDefaults.TitlePadding          | No       |
| navigationIconPadding      | Dp                              | Start padding of the navigation icon                                                              | TopAppBarDefaults.NavigationIconPadding | No       |
| actionIconPadding          | Dp                              | End padding of the action icons                                                                   | TopAppBarDefaults.ActionIconPadding     | No       |
| centerObstructionStart     | Dp                              | Optional x-position where a center obstruction begins                                             | Dp.Unspecified                          | No       |
| bottomContent              | @Composable () -> Unit          | Composable content displayed below the title bar area                                             | {}                                      | No       |

### SmallTopAppBar Properties

| Property Name              | Type                            | Description                                                                                       | Default Value                           | Required |
| -------------------------- | ------------------------------- | ------------------------------------------------------------------------------------------------- | --------------------------------------- | -------- |
| title                      | String                          | Top bar title                                                                                     | -                                       | Yes      |
| modifier                   | Modifier                        | Modifier applied to the top bar                                                                   | Modifier                                | No       |
| subtitle                   | String                          | Subtitle text displayed below the title bar                                                       | ""                                      | No       |
| navigationIcon             | @Composable () -> Unit          | Composable function for navigation icon area                                                      | {}                                      | No       |
| actions                    | @Composable RowScope.() -> Unit | Composable function for action buttons area                                                       | {}                                      | No       |
| scrollBehavior             | ScrollBehavior?                 | Controls top bar scroll behavior                                                                  | null                                    | No       |
| defaultWindowInsetsPadding | Boolean                         | Whether to apply default window insets padding                                                    | true                                    | No       |
| style                      | MiuixStyle                      | Style overrides merged on top of `TopAppBarDefaults.DefaultStyle` and `MiuixTheme.styles.topAppBar` | MiuixStyle                              | No       |
| titlePadding               | Dp                              | Horizontal padding of the title                                                                   | TopAppBarDefaults.TitlePadding          | No       |
| navigationIconPadding      | Dp                              | Start padding of the navigation icon                                                              | TopAppBarDefaults.NavigationIconPadding | No       |
| actionIconPadding          | Dp                              | End padding of the action icons                                                                   | TopAppBarDefaults.ActionIconPadding     | No       |
| centerObstructionStart     | Dp                              | Optional x-position where a center obstruction begins                                             | Dp.Unspecified                          | No       |
| bottomContent              | @Composable () -> Unit          | Composable content displayed below the title bar area                                             | {}                                      | No       |

### TopAppBarDefaults Object

The TopAppBarDefaults object provides default styles, sub-part keys, and layout constants for TopAppBar and SmallTopAppBar components.

#### Constants

| Constant Name              | Type              | Description                                                             | Default Value                              |
| -------------------------- | ----------------- | ----------------------------------------------------------------------- | ------------------------------------------ |
| DefaultStyle               | MiuixStyle        | Built-in default style for `TopAppBar` and `SmallTopAppBar`             | `MiuixStyle { ... }`                       |
| LargeTitlePart             | MiuixStylePartKey | Sub-part key targeting the expanded large title inside `TopAppBar`      | `MiuixStylePartKey("TopAppBar.LargeTitle")` |
| SubtitlePart               | MiuixStylePartKey | Sub-part key targeting the subtitle inside `TopAppBar` & `SmallTopAppBar` | `MiuixStylePartKey("TopAppBar.Subtitle")`   |
| TitlePadding               | Dp                | Horizontal padding of the title and large title                         | 26.dp                                      |
| TitleControlSpacing        | Dp                | Spacing between title and side controls                                 | 12.dp                                      |
| NavigationIconPadding      | Dp                | Start padding of the navigation icon                                    | 16.dp                                      |
| ActionIconPadding          | Dp                | End padding of the action icons                                         | 16.dp                                      |
| CollapsedHeight            | Dp                | Collapsed height of the TopAppBar                                       | 52.dp                                      |
| SmallTopAppBarCenterHeight | Dp                | Vertical center height for SmallTopAppBar layout                        | 50.dp                                      |
| LargeTitleBottomPadding    | Dp                | Bottom padding below the large title when no subtitle is present        | 4.dp                                       |
| SubtitleBottomPadding      | Dp                | Bottom padding below the subtitle (both large and small)                | 8.dp                                       |

### ScrollBehavior

MiuixScrollBehavior is a configuration object used to control the scroll behavior of the top bar.

#### rememberTopAppBarState

Used to create and remember TopAppBarState:

`contentOffset` stores actual content scrolling. For elastic visual effects, update the transient `overscrollOffset` from the overscroll modifier's `onOffsetChanged` callback; `visualContentOffset` is their sum. The transient displacement is not saved/restored and does not change title collapse. Glass top bars use it to follow both dragging and spring rebound.

```kotlin
val scrollBehavior = MiuixScrollBehavior(
    state = rememberTopAppBarState(),
    snapAnimationSpec = spring(stiffness = 2500f),
    canScroll = { true }
)
```

| Parameter Name     | Type                        | Default Value              | Description                                      |
| ------------------ | --------------------------- | -------------------------- | ------------------------------------------------ |
| state              | TopAppBarState              | rememberTopAppBarState()   | State object controlling scroll state            |
| canScroll          | () -> Boolean               | { true }                   | Callback to control whether scrolling is allowed |
| snapAnimationSpec  | AnimationSpec\<Float>?      | spring(stiffness = 2500f)  | Defines snap animation after scrolling           |
| flingAnimationSpec | DecayAnimationSpec\<Float>? | rememberSplineBasedDecay() | Defines decay animation for fling                |

## Advanced Usage

### Handling Window Insets

```kotlin
TopAppBar(
    title = "Title",
    largeTitle = "Large Title",
    defaultWindowInsetsPadding = false // Handle window insets manually
)
```

### Custom Scroll Behavior Animation

```kotlin
var isScrollingEnabled by remember { mutableStateOf(true) }
val scrollBehavior = MiuixScrollBehavior(
    snapAnimationSpec = tween(durationMillis = 100),
    flingAnimationSpec = rememberSplineBasedDecay(),
    canScroll = { isScrollingEnabled } // Can dynamically control whether scrolling is allowed
)

TopAppBar(
    title = "Title",
    largeTitle = "Large Title",
    scrollBehavior = scrollBehavior
)
```

### Combining Large and Small Titles

```kotlin
var useSmallTopBar by remember { mutableStateOf(false) }

Box(modifier = Modifier.fillMaxSize()) {
    if (useSmallTopBar) {
        SmallTopAppBar(
            title = "Compact Mode",
            navigationIcon = {
                IconButton(onClick = { useSmallTopBar = false }) {
                    Icon(
                        imageVector = MiuixIcons.Back,
                        contentDescription = "Switch to Large Title",
                        tint = MiuixTheme.colorScheme.onBackground
                    )
                }
            }
        )
    } else {
        TopAppBar(
            title = "Title",
            largeTitle = "Expanded Mode",
            navigationIcon = {
                IconButton(onClick = { useSmallTopBar = true }) {
                    Icon(
                        imageVector = MiuixIcons.Back,
                        contentDescription = "Switch to Small Title",
                        tint = MiuixTheme.colorScheme.onBackground
                    )
                }
            }
        )
    }
}
```
