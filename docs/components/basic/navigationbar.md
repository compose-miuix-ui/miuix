# NavigationBar

`NavigationBar` is a bottom navigation bar component in Miuix, used to create navigation menus fixed at the bottom of applications. It supports 2 to 5 navigation items, offering different display modes (icon only, icon and text, icon with selected label).

`FloatingNavigationBar` is a floating-style bottom navigation bar component, also supporting 2 to 5 navigation items, showing icons only.

These components are typically used in conjunction with the `Scaffold` component to maintain consistent layout and behavior across different pages in the application.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=navigationBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDefaults
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

### NavigationBar

The NavigationBar component can be used to create bottom navigation menus fixed to the bottom:

```kotlin
var selectedIndex by remember { mutableStateOf(0) }
val items = listOf("Home", "Profile", "Settings")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)

Scaffold(
    bottomBar = {
        NavigationBar {
            items.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
)
```

### FloatingNavigationBar

The FloatingNavigationBar component can be used to create floating navigation menus at the bottom:

```kotlin
var selectedIndex by remember { mutableStateOf(0) }
val items = listOf("Home", "Profile", "Settings")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)

Scaffold(
    bottomBar = {
        FloatingNavigationBar {
            items.forEachIndexed { index, label ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
)
```

### Custom Colors

Both item components accept `style: MiuixStyle` with `selected`, `pressed`, and `disabled` state blocks. For example, use the theme's primary color for the selected item:

```kotlin
val itemStyle = MiuixStyle {
    contentColor(colors.onSurfaceContainer.copy(alpha = NavigationBarDefaults.UnselectedAlpha))
    pressed {
        contentColor(colors.onSurfaceContainer.copy(alpha = NavigationBarDefaults.UnselectedPressedAlpha))
    }
    selected {
        contentColor(colors.primary)
        pressed {
            contentColor(colors.primary.copy(alpha = NavigationBarDefaults.SelectedPressedAlpha))
        }
    }
}

NavigationBar {
    items.forEachIndexed { index, label ->
        NavigationBarItem(
            selected = selectedIndex == index,
            onClick = { selectedIndex = index },
            icon = icons[index],
            label = label,
            style = itemStyle,
        )
    }
}
```

Pass the same `style = itemStyle` to `FloatingNavigationBarItem` inside a `FloatingNavigationBar` to customize its icons. State-driven icon and label color updates resolve in the draw phase without recomposing.

## Component States

### Selected State

`NavigationBarItem` automatically handles the visual style of the selected item, displaying it with bold text and highlighting the icon/text. `FloatingNavigationBarItem` highlights the icon when selected.

## Properties

### NavigationBar Properties

| Property Name              | Type                            | Description                                                                                             | Default Value                        | Required |
| -------------------------- | ------------------------------- | ------------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| modifier                   | Modifier                        | Modifier applied to the nav bar                                                                         | Modifier                             | No       |
| showDivider                | Boolean                         | Show top divider line or not                                                                            | true                                 | No       |
| defaultWindowInsetsPadding | Boolean                         | Apply window insets and a corner-based bottom gap, see [Handling Window Insets](#handling-window-insets) | true                                 | No       |
| mode                       | NavigationBarDisplayMode        | Display mode for items                                                                                  | NavigationBarDisplayMode.IconAndText | No       |
| style                      | MiuixStyle                      | Style overrides merged on top of `NavigationBarDefaults.DefaultStyle` and `MiuixTheme.styles.navigationBar` | MiuixStyle                           | No       |
| content                    | @Composable RowScope.() -> Unit | The content of the nav bar                                                                              | -                                    | Yes      |

### NavigationBarItem Properties

| Property Name | Type                      | Description                                                                                                     | Default Value | Required |
| ------------- | ------------------------- | --------------------------------------------------------------------------------------------------------------- | ------------- | -------- |
| selected      | Boolean                   | Whether the item is selected                                                                                    | -             | Yes      |
| onClick       | () -> Unit                | Callback when the item is clicked                                                                               | -             | Yes      |
| icon          | ImageVector               | Icon of the item                                                                                                | -             | Yes      |
| label         | String                    | Label of the item                                                                                               | -             | Yes      |
| modifier      | Modifier                  | Modifier applied to the item                                                                                    | Modifier      | No       |
| enabled       | Boolean                   | Whether the item is enabled                                                                                     | true          | No       |
| style         | MiuixStyle                | Style overrides merged on top of `NavigationBarDefaults.ItemDefaultStyle` and `MiuixTheme.styles.navigationBarItem` | MiuixStyle    | No       |
| badge         | (@Composable () -> Unit)? | Optional badge shown on the item's icon, e.g. a `Badge`                                                         | null          | No       |

### FloatingNavigationBar Properties

| Property Name              | Type                   | Description                                                                                                                     | Default Value                                          | Required |
| -------------------------- | ---------------------- | ------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ | -------- |
| modifier                   | Modifier               | Modifier applied to the nav bar                                                                                                 | Modifier                                               | No       |
| horizontalAlignment        | Alignment.Horizontal   | Horizontal alignment within its parent                                                                                          | CenterHorizontally                                     | No       |
| horizontalOutSidePadding   | Dp                     | Horizontal padding outside the nav bar                                                                                          | FloatingNavigationBarDefaults.HorizontalOutSidePadding | No       |
| showDivider                | Boolean                | Show divider border around the nav bar                                                                                          | false                                                  | No       |
| defaultWindowInsetsPadding | Boolean                | Apply window insets and a corner-based bottom gap, see [Handling Window Insets](#handling-window-insets) | true                                                   | No       |
| style                      | MiuixStyle             | Style overrides merged on top of `FloatingNavigationBarDefaults.DefaultStyle` and `MiuixTheme.styles.floatingNavigationBar`     | MiuixStyle                                             | No       |
| content                    | @Composable () -> Unit | The content of the nav bar                                                                                                      | -                                                      | Yes      |

### FloatingNavigationBarItem Properties

| Property Name | Type                      | Description                                                                                                     | Default Value | Required |
| ------------- | ------------------------- | --------------------------------------------------------------------------------------------------------------- | ------------- | -------- |
| selected      | Boolean                   | Whether the item is selected                                                                                    | -             | Yes      |
| onClick       | () -> Unit                | Callback when the item is clicked                                                                               | -             | Yes      |
| icon          | ImageVector               | Icon of the item                                                                                                | -             | Yes      |
| label         | String                    | Label of the item                                                                                               | -             | Yes      |
| modifier      | Modifier                  | Modifier applied to the item                                                                                    | Modifier      | No       |
| enabled       | Boolean                   | Whether the item is enabled                                                                                     | true          | No       |
| style         | MiuixStyle                | Style overrides merged on top of `NavigationBarDefaults.ItemDefaultStyle` and `MiuixTheme.styles.navigationBarItem` | MiuixStyle    | No       |
| badge         | (@Composable () -> Unit)? | Optional badge shown on the item's icon, e.g. a `Badge`                                                         | null          | No       |

::: tip Styles System
`NavigationBar` (`MiuixTheme.styles.navigationBar`), `FloatingNavigationBar` (`MiuixTheme.styles.floatingNavigationBar`), and both item components (`MiuixTheme.styles.navigationBarItem`) use the unified [Styles System](/guide/styles). Legacy `color`, `cornerRadius`, `shadowElevation`, and `colors` overloads remain `@Deprecated` for one release.
:::

### NavigationBarDefaults Object

The `NavigationBarDefaults` object provides default dimensions and built-in styles for `NavigationBar`, `NavigationBarItem`, and `FloatingNavigationBarItem`.

#### Constants

| Constant Name          | Type       | Description                                                                           | Default Value                            |
| ---------------------- | ---------- | ------------------------------------------------------------------------------------- | ---------------------------------------- |
| ItemHeight             | Dp         | Baseline item height                                                                  | 56.dp                                    |
| IconSize               | Dp         | Icon size                                                                             | 26.dp                                    |
| LabelFontSize          | TextUnit   | Label font size                                                                       | 12.sp                                    |
| IconTopPadding         | Dp         | Top padding for the icon                                                              | 8.dp                                     |
| BottomPadding          | Dp         | Maximum reduction in item height                                                      | 8.dp                                     |
| SelectedPressedAlpha   | Float      | Alpha value for selected item when pressed                                            | 0.5f                                     |
| UnselectedPressedAlpha | Float      | Alpha value for unselected item when pressed                                          | 0.6f                                     |
| UnselectedAlpha        | Float      | Alpha value for unselected item                                                       | 0.4f                                     |
| DefaultStyle           | MiuixStyle | Built-in default style for `NavigationBar` (`background(colors.surface)`)             | `NavigationBarDefaults.DefaultStyle`     |
| ItemDefaultStyle       | MiuixStyle | Built-in default style for `NavigationBarItem` and `FloatingNavigationBarItem`        | `NavigationBarDefaults.ItemDefaultStyle` |

#### navigationBarItemColors() *(Deprecated)*

*(Deprecated)* Use `MiuixStyle` with `NavigationBarItem(style = ...)` / `FloatingNavigationBarItem(style = ...)` instead. `NavigationBarItemColors` is also `@Deprecated`.

| Parameter              | Type  | Description                       | Default Value                           |
| ---------------------- | ----- | --------------------------------- | --------------------------------------- |
| unselectedContentColor | Color | Base color for unselected content | MiuixTheme.colorScheme.onSurfaceContainer |
| selectedContentColor   | Color | Base color for selected content   | MiuixTheme.colorScheme.onSurfaceContainer |

### FloatingNavigationBarDefaults Object

The `FloatingNavigationBarDefaults` object provides default dimensions and built-in style for `FloatingNavigationBar` and `FloatingNavigationBarItem`.

#### Constants

| Constant Name            | Type       | Description                                                                                | Default Value                                |
| ------------------------ | ---------- | ------------------------------------------------------------------------------------------ | -------------------------------------------- |
| HorizontalOutSidePadding | Dp         | Horizontal outside padding                                                                 | 36.dp                                        |
| ShadowElevation          | Dp         | Shadow elevation                                                                           | 1.dp                                         |
| HorizontalPadding        | Dp         | Horizontal padding inside the bar                                                          | 12.dp                                        |
| ItemSpacing              | Dp         | Spacing between items                                                                      | 12.dp                                        |
| IconSize                 | Dp         | Icon size                                                                                  | 28.dp                                        |
| IconPadding              | Dp         | Padding around the icon                                                                    | 10.dp                                        |
| UnselectedAlpha          | Float      | Alpha for unselected item                                                                  | 0.4f                                         |
| MinHeight                | Dp         | Default minimum height of the floating bar                                                 | 52.dp                                        |
| DefaultStyle             | MiuixStyle | Built-in default style (`background`, `cornerRadius`, `clip`, `minHeight`, `contentPadding`, `dropShadow`) | `FloatingNavigationBarDefaults.DefaultStyle` |

### NavigationBarDisplayMode Enum

| Value                 | Description                                  |
| --------------------- | -------------------------------------------- |
| IconAndText           | Show both icon and text                      |
| IconOnly              | Show icon only                               |
| IconWithSelectedLabel | Show icon always, show text only when selected|

## Advanced Usage

### NavigationBar

#### Custom Colors

```kotlin
NavigationBar(
    style = MiuixStyle {
        background(Color.Red.copy(alpha = 0.3f))
    },
) {
    // ... items ...
}
```

#### Without Divider

```kotlin
NavigationBar(
    showDivider = false
) {
    // ... items ...
}
```

#### Handling Window Insets

With `defaultWindowInsetsPadding = true` (the default), the bar keeps a bottom gap equal to the larger of the system bottom inset (navigation bar, display cutout or caption bar) and a minimum gap derived from the screen corner radius `R`:

| Component             | Minimum bottom gap                   | `R` unknown or 0                  |
| --------------------- | ------------------------------------ | --------------------------------- |
| NavigationBar         | `min(R × 0.25, 21.dp)`               | None, flush with the bottom edge  |
| FloatingNavigationBar | `(R × 0.38).coerceIn(12.dp, 28.dp)`  | 21.dp                             |

Android reads the screen corner radius. If it is unknown or 0, `NavigationBar` adds no minimum gap and `FloatingNavigationBar` uses 21.dp. `NavigationBar` keeps at least `IconTopPadding` below labels and shrinks items by up to `BottomPadding` when the bottom inset exceeds 21.dp.

Set `defaultWindowInsetsPadding = false` to handle insets yourself; none of the above is applied then:

```kotlin
NavigationBar(
    defaultWindowInsetsPadding = false // Handle window insets padding manually
) {
    // ... items ...
}
```

### FloatingNavigationBar

#### Custom Color and Corner Radius

```kotlin
FloatingNavigationBar(
    style = MiuixStyle {
        background(colors.primaryContainer)
        cornerRadius(28.dp)
    },
) {
    // ... items ...
}
```

#### Custom Alignment and Padding

```kotlin
FloatingNavigationBar(
    horizontalAlignment = Alignment.Start, // Align to start
    horizontalOutSidePadding = 16.dp // Set outside padding
) {
    // ... items ...
}
```

### Using with Page Navigation (Using Scaffold)

#### Using NavigationBar

```kotlin
val pages = listOf("Home", "Profile", "Settings")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)
var selectedIndex by remember { mutableStateOf(0) }

Scaffold(
    bottomBar = {
        NavigationBar {
            pages.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
) { paddingValues ->
    // Content area needs to consider padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Current Page: ${pages[selectedIndex]}",
            style = MiuixTheme.textStyles.title1
        )
    }
}
```

#### Using FloatingNavigationBar

```kotlin
val pages = listOf("Home", "Profile", "Settings")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)
var selectedIndex by remember { mutableStateOf(0) }

Scaffold(
    bottomBar = {
        FloatingNavigationBar {
            pages.forEachIndexed { index, label ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
) { paddingValues ->
    // Content area needs to consider padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Current Page: ${pages[selectedIndex]}",
            style = MiuixTheme.textStyles.title1
        )
    }
}
```
