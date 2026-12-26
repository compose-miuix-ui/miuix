# TabRow

`TabRow` is a navigation component in Miuix used to create horizontally scrollable tabs. It provides two variants: standard style and contour style, suitable for content categorization and navigation scenarios.

<div style="position: relative; height: 180px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=tabRow" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.TabRow // Standard style
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour // Contour style
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

### Standard Style

```kotlin
val tabs = listOf("Recommended", "Following", "Popular", "Featured")
var selectedTabIndex by remember { mutableStateOf(0) }

TabRow(
    tabs = tabs,
    selectedTabIndex = selectedTabIndex,
    onTabSelected = { selectedTabIndex = it }
)
```

### Contour Style

```kotlin
val tabs = listOf("All", "Photos", "Videos", "Documents")
var selectedTabIndex by remember { mutableStateOf(0) }

TabRowWithContour(
    tabs = tabs,
    selectedTabIndex = selectedTabIndex,
    onTabSelected = { selectedTabIndex = it }
)
```

### Preserve Scroll Position

```kotlin
val tabs = listOf("Tab 1", "Tab 2", "Tab 3", "Tab 4", "Tab 5")
var selectedTabIndex by remember { mutableStateOf(3) }
val tabListState = rememberLazyListState()

TabRowWithContour(
    tabs = tabs,
    selectedTabIndex = selectedTabIndex,
    onTabSelected = { selectedTabIndex = it },
    listState = tabListState,
)
```

## Properties

::: tip Styles System
`TabRow` and `TabRowWithContour` resolve visual styling through the unified [Styles System](/guide/styles) (`TabRowDefaults.DefaultStyle` → `MiuixTheme.styles.tabRow` → `style`, and `TabRowDefaults.ContourDefaultStyle` → `MiuixTheme.styles.tabRowWithContour` → `style`). The root scope styles the container (`height`, `background`, `cornerRadius`, `contentPadding`), `TabRowDefaults.IndicatorPart` styles the selected-tab indicator, and `TabRowDefaults.TabPart` styles each tab item (supporting `selected`, `hovered`, and `pressed` states). Legacy `colors`, `height`, and `cornerRadius` overloads remain `@Deprecated` for one release.
:::

### TabRow Properties

| Property Name     | Type                      | Description                                                                                 | Default Value                 | Required |
| ----------------- | ------------------------- | ------------------------------------------------------------------------------------------- | ----------------------------- | -------- |
| tabs              | List\<String>             | List of tab texts                                                                           | -                             | Yes      |
| selectedTabIndex  | Int                       | Current selected tab index                                                                  | -                             | Yes      |
| onTabSelected     | (Int) -> Unit             | Callback when tab is selected                                                               | -                             | Yes      |
| modifier          | Modifier                  | Modifier for the tab row                                                                    | Modifier                      | No       |
| style             | MiuixStyle                | Style overrides merged on top of `TabRowDefaults.DefaultStyle` and `MiuixTheme.styles.tabRow` | MiuixStyle                    | No       |
| minWidth          | Dp                        | Minimum width of each tab                                                                   | TabRowDefaults.TabRowMinWidth | No       |
| maxWidth          | Dp                        | Maximum width of each tab                                                                   | TabRowDefaults.TabRowMaxWidth | No       |
| itemSpacing       | Dp                        | Spacing between tabs                                                                        | 9.dp                          | No       |
| contentAlignment  | Alignment                 | Alignment of tab content                                                                    | Alignment.Center              | No       |
| listState         | LazyListState?            | External scroll state for tabs                                                              | null                          | No       |
| interactionSource | MutableInteractionSource? | Interaction source for tab items                                                            | null                          | No       |
| indication        | Indication?               | Indication for tab items                                                                    | null                          | No       |

### TabRowWithContour Properties

| Property Name     | Type                      | Description                                                                                                       | Default Value                            | Required |
| ----------------- | ------------------------- | ----------------------------------------------------------------------------------------------------------------- | ---------------------------------------- | -------- |
| tabs              | List\<String>             | List of tab texts                                                                                                 | -                                        | Yes      |
| selectedTabIndex  | Int                       | Current selected tab index                                                                                        | -                                        | Yes      |
| onTabSelected     | (Int) -> Unit             | Callback when tab is selected                                                                                     | -                                        | Yes      |
| modifier          | Modifier                  | Modifier for the tab row                                                                                          | Modifier                                 | No       |
| style             | MiuixStyle                | Style overrides merged on top of `TabRowDefaults.ContourDefaultStyle` and `MiuixTheme.styles.tabRowWithContour`   | MiuixStyle                               | No       |
| minWidth          | Dp                        | Minimum width of each tab                                                                                         | TabRowDefaults.TabRowWithContourMinWidth | No       |
| maxWidth          | Dp                        | Maximum width of each tab                                                                                         | TabRowDefaults.TabRowWithContourMaxWidth | No       |
| itemSpacing       | Dp                        | Spacing between tabs                                                                                              | 5.dp                                     | No       |
| contentAlignment  | Alignment                 | Alignment of tab content                                                                                          | Alignment.Center                         | No       |
| listState         | LazyListState?            | External scroll state for tabs                                                                                    | null                                     | No       |
| interactionSource | MutableInteractionSource? | Interaction source for tab items                                                                                  | null                                     | No       |
| indication        | Indication?               | Indication for tab items                                                                                          | null                                     | No       |

### TabRowDefaults Object

The TabRowDefaults object provides default styles, sub-part keys, and layout constants for TabRow components.

#### Constants

| Constant Name                 | Type              | Value                                  | Description                                                             |
| ----------------------------- | ----------------- | -------------------------------------- | ----------------------------------------------------------------------- |
| DefaultStyle                  | MiuixStyle        | `MiuixStyle { ... }`                   | Default style for `TabRow`                                              |
| ContourDefaultStyle           | MiuixStyle        | `MiuixStyle { ... }`                   | Default style for `TabRowWithContour`                                   |
| IndicatorPart                 | MiuixStylePartKey | `MiuixStylePartKey("TabRow.Indicator")` | Sub-part key targeting the sliding selected-tab indicator               |
| TabPart                       | MiuixStylePartKey | `MiuixStylePartKey("TabRow.Tab")`      | Sub-part key targeting each tab item (`selected`, `hovered`, `pressed`) |
| TabRowHeight                  | Dp                | 42.dp                                  | Default height of tab row for standard style                            |
| TabRowWithContourHeight       | Dp                | 45.dp                                  | Default height of tab row for contour style                             |
| TabRowCornerRadius            | Dp                | 12.dp                                  | Default corner radius for standard style                                |
| TabRowWithContourCornerRadius | Dp                | 8.dp                                   | Default corner radius for contour style                                 |
| TabRowMinWidth                | Dp                | 76.dp                                  | Min width of tabs for standard style                                    |
| TabRowWithContourMinWidth     | Dp                | 62.dp                                  | Min width of tabs for contour style                                     |
| TabRowMaxWidth                | Dp                | 98.dp                                  | Max width of tabs for standard style                                    |
| TabRowWithContourMaxWidth     | Dp                | 84.dp                                  | Max width of tabs for contour style                                     |

#### Methods

| Method Name    | Type         | Description                                                                                                       |
| -------------- | ------------ | ----------------------------------------------------------------------------------------------------------------- |
| tabRowColors() | TabRowColors | **Deprecated.** Use `TabRowDefaults.DefaultStyle` / `TabRowDefaults.ContourDefaultStyle` with `style = ...` instead |

### TabRowColors Class (Deprecated)

> Deprecated. Use `MiuixStyle` with `TabRow(style = ...)` or `TabRowWithContour(style = ...)` instead.

| Property Name           | Type  | Description                      |
| ----------------------- | ----- | -------------------------------- |
| backgroundColor         | Color | Default background color of tabs |
| contentColor            | Color | Default content color of tabs    |
| selectedBackgroundColor | Color | Background color of selected tab |
| selectedContentColor    | Color | Content color of selected tab    |

## Advanced Usage

### Custom Colors

```kotlin
val tabs = listOf("Latest", "Popular", "Following")
var selectedTabIndex by remember { mutableStateOf(0) }

TabRow(
    tabs = tabs,
    selectedTabIndex = selectedTabIndex,
    onTabSelected = { selectedTabIndex = it },
    style = MiuixStyle {
        background(Color.LightGray.copy(alpha = 0.5f))
        part(TabRowDefaults.IndicatorPart) {
            background(colors.primary)
        }
        part(TabRowDefaults.TabPart) {
            contentColor(Color.Gray)
            selected {
                contentColor(Color.White)
            }
        }
    }
)
```

### Custom Dimensions

```kotlin
val tabs = listOf("Short Videos", "Live", "Articles")
var selectedTabIndex by remember { mutableStateOf(0) }

TabRowWithContour(
    tabs = tabs,
    selectedTabIndex = selectedTabIndex,
    onTabSelected = { selectedTabIndex = it },
    minWidth = 100.dp,
    style = MiuixStyle {
        height(50.dp)
        cornerRadius(20.dp)
        part(TabRowDefaults.IndicatorPart) {
            cornerRadius(15.dp)
        }
        part(TabRowDefaults.TabPart) {
            cornerRadius(15.dp)
        }
    }
)
```

### Using with Pager

```kotlin
val tabs = listOf("Page 1", "Page 2", "Page 3")
val pagerState = rememberPagerState { tabs.size }
val scope = rememberCoroutineScope()

Surface {
    Column {
        TabRow(
            tabs = tabs,
            selectedTabIndex = pagerState.currentPage,
            onTabSelected = { index ->
                scope.launch { pagerState.animateScrollToPage(index) }
            }
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Page Content ${page + 1}")
            }
        }
    }
}
```
