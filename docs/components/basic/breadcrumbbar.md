# BreadcrumbBar

`BreadcrumbBar` is a horizontal navigation component in Miuix that displays a trail of path segments as capsule-shaped items separated by arrow icons. When the content overflows the available width, it scrolls horizontally instead of collapsing (given that miuix is typically used on mobile devices).

The `highlightIndex` is decoupled from the `items` list: the caller may show the full path while highlighting any segment (e.g. the current directory or a parent the user navigated back to). The bar automatically scrolls to keep the highlighted item visible.

<div style="position: relative; height: 200px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=breadcrumbBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbBarDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.joinToPath
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

```kotlin
val items = listOf(
    BreadcrumbItem(path = "/storage/emulated/0", text = "Internal storage"),
    BreadcrumbItem(path = "DataBackup"),
    BreadcrumbItem(path = "apps"),
    BreadcrumbItem(path = "com.tencent.mobileqq"),
    BreadcrumbItem(path = "user_0"),
)

BreadcrumbBar(
    items = items,
    onItemClick = { index -> /* Navigate to segment at index */ },
)
```

## Highlight Control

The `highlightIndex` parameter is decoupled from the items list. You can show the full path while highlighting any segment:

```kotlin
var highlightIndex by remember { mutableIntStateOf(items.lastIndex) }

BreadcrumbBar(
    items = items,
    onItemClick = { index -> highlightIndex = index },
    highlightIndex = highlightIndex,
)
```

## Joining Path Segments

Use the `joinToPath` extension function to reconstruct the full path from a list of `BreadcrumbItem`s:

```kotlin
val fullPath = items.joinToPath("/")
// Result: "/storage/emulated/0/DataBackup/apps/com.tencent.mobileqq/user_0"

val windowsPath = items.joinToPath("\\")
// Result: "/storage/emulated/0\\DataBackup\\apps\\com.tencent.mobileqq\\user_0"
```

## Component States

### Disabled State

```kotlin
BreadcrumbBar(
    items = items,
    onItemClick = {},
    enabled = false,
)
```

## Properties

### BreadcrumbBar Properties

| Property Name     | Type                      | Description                                                                                                                | Default Value                      | Required |
| ----------------- | ------------------------- | -------------------------------------------------------------------------------------------------------------------------- | ---------------------------------- | -------- |
| items             | List\<BreadcrumbItem>     | The list of breadcrumb items to display                                                                                    | -                                  | Yes      |
| onItemClick       | (Int) -> Unit             | Callback invoked with the index of the clicked item                                                                        | -                                  | Yes      |
| modifier          | Modifier                  | Modifier applied to the breadcrumb bar                                                                                     | Modifier                           | No       |
| highlightIndex    | Int                       | Index of the highlighted segment; negative to disable highlight and auto-scroll                                            | items.lastIndex                    | No       |
| enabled           | Boolean                   | Whether items are clickable; horizontal scrolling remains active when disabled                                             | true                               | No       |
| style             | MiuixStyle                | Style overrides merged on top of `BreadcrumbBarDefaults.DefaultStyle` and `MiuixTheme.styles.breadcrumbBar`                | MiuixStyle                         | No       |
| itemMaxWidth      | Dp                        | Maximum width of each capsule-shaped item; text beyond this is truncated                                                   | BreadcrumbBarDefaults.ItemMaxWidth | No       |
| listState         | LazyListState?            | Lazy list state for horizontal scrolling; pass an externally hoisted state to preserve scroll position across recompositions | null                               | No       |
| interactionSource | MutableInteractionSource? | Interaction source for the items                                                                                           | null                               | No       |
| indication        | Indication?               | Indication for click interactions                                                                                          | LocalIndication.current            | No       |

::: tip Styles System
`BreadcrumbBar` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.breadcrumbBar`). The root scope styles container padding and surface, `part(BreadcrumbBarDefaults.ItemPart)` styles each segment pill (supporting `selected` for the highlighted item and `disabled`), and `part(BreadcrumbBarDefaults.SeparatorPart)` styles the chevron separator. Legacy `colors` and `insideMargin` overloads remain `@Deprecated` for one release.
:::

### BreadcrumbItem Properties

| Property Name | Type    | Description                                                         | Default Value | Required |
| ------------- | ------- | ------------------------------------------------------------------- | ------------- | -------- |
| path          | String  | The path segment, used by `joinToPath` to reconstruct the full path | -             | Yes      |
| text          | String? | The display text. If null, `path` is used for display               | null          | No       |

### BreadcrumbBarDefaults Object

The `BreadcrumbBarDefaults` object provides default values, part keys, and built-in style for `BreadcrumbBar`.

#### Constants

| Constant Name         | Type              | Description                                                                             | Default Value                                    |
| --------------------- | ----------------- | --------------------------------------------------------------------------------------- | ------------------------------------------------ |
| ItemPart              | MiuixStylePartKey | Sub-part key targeting each segment pill inside `BreadcrumbBar`                         | `MiuixStylePartKey("BreadcrumbBar.Item")`        |
| SeparatorPart         | MiuixStylePartKey | Sub-part key targeting the chevron separator between segments                           | `MiuixStylePartKey("BreadcrumbBar.Separator")`   |
| InsideMargin          | PaddingValues     | Internal padding of the breadcrumb bar                                                  | PaddingValues(horizontal = 12.dp, vertical = 8.dp) |
| ItemHeight            | Dp                | Height of each capsule-shaped item                                                      | 32.dp                                            |
| ItemHorizontalPadding | Dp                | Horizontal padding of each item (equals the corner radius for full semicircle ends)     | 10.dp                                            |
| ItemMaxWidth          | Dp                | Maximum width of each capsule-shaped item; text beyond this is truncated                | 160.dp                                           |
| DefaultStyle          | MiuixStyle        | Built-in default style (container padding, `ItemPart`, and `SeparatorPart`)             | `BreadcrumbBarDefaults.DefaultStyle`             |

#### Methods

| Method Name           | Type                | Description                                                                                                       |
| --------------------- | ------------------- | ----------------------------------------------------------------------------------------------------------------- |
| breadcrumbBarColors() | BreadcrumbBarColors | *(Deprecated)* Creates color configuration; use `BreadcrumbBarDefaults.ItemPart` / `SeparatorPart` in `MiuixStyle` |

### BreadcrumbBarColors *(Deprecated)*

*(Deprecated)* Use `MiuixStyle` with `BreadcrumbBarDefaults.ItemPart` and `BreadcrumbBarDefaults.SeparatorPart` instead.

| Property Name            | Type  | Description                                 |
| ------------------------ | ----- | ------------------------------------------- |
| color                    | Color | Text color of normal segments               |
| highlightColor           | Color | Text color of the highlighted segment       |
| disabledColor            | Color | Text color when disabled                    |
| separatorColor           | Color | Color of the arrow separators               |
| backgroundColor          | Color | Background color of normal segments         |
| highlightBackgroundColor | Color | Background color of the highlighted segment |
| disabledBackgroundColor  | Color | Background color when disabled              |

## Advanced Usage

### Custom Colors

```kotlin
BreadcrumbBar(
    items = items,
    onItemClick = { index -> /* Handle click */ },
    style = MiuixStyle {
        part(BreadcrumbBarDefaults.ItemPart) {
            contentColor(colors.onBackground.copy(alpha = 0.55f))
            background(colors.onBackground.copy(alpha = 0.1f))
            selected {
                contentColor(colors.primary)
                background(colors.primary.copy(alpha = 0.2f))
            }
        }
        part(BreadcrumbBarDefaults.SeparatorPart) {
            contentColor(colors.onSurfaceVariantActions)
        }
    },
)
```

### Decoupled Highlight and Navigation

The `highlightIndex` is independent from the items list, enabling scenarios where you show the full path but highlight a parent segment:

```kotlin
// Full path: /storage/emulated/0/DataBackup/apps/com.tencent.mobileqq/user_0
// Highlight on "apps" (index 2) to indicate the user navigated back
BreadcrumbBar(
    items = items,
    onItemClick = { index ->
        // Update items and highlightIndex as needed
        highlightIndex = index
    },
    highlightIndex = 2,
)
```
