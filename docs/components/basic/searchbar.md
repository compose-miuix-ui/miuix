# SearchBar

`SearchBar` is a component in Miuix used for user search input. It provides an intuitive and
easy-to-use search interface with support for expanded/collapsed state switching and search
suggestions display.

<div style="position: relative; height: 250px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=searchBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* Handle search action */ },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    // Search results content
    Column {
        // Add search suggestions or results here
    }
}
```

## Properties

### SearchBar Properties

| Property Name    | Type                               | Description                                                                                | Default Value | Required |
| ---------------- | ---------------------------------- | ------------------------------------------------------------------------------------------ | ------------- | -------- |
| inputField       | @Composable () -> Unit             | Search input field component                                                               | -             | Yes      |
| onExpandedChange | (Boolean) -> Unit                  | Callback when expanded state changes                                                       | -             | Yes      |
| modifier         | Modifier                           | Modifier applied to the search bar                                                         | Modifier      | No       |
| expanded         | Boolean                            | Whether to show search results                                                             | false         | No       |
| style            | MiuixStyle                         | Style overrides merged on top of `SearchBarDefaults.DefaultStyle` (wrapper padding/surface) | MiuixStyle    | No       |
| outsideEndAction | @Composable (() -> Unit)?          | Action component shown on the end when expanded                                            | null          | No       |
| content          | @Composable ColumnScope.() -> Unit | Content shown when expanded                                                                | -             | Yes      |

### InputField Properties

| Property Name     | Type                      | Description                                                                                               | Default Value        | Required |
| ----------------- | ------------------------- | --------------------------------------------------------------------------------------------------------- | -------------------- | -------- |
| query             | String                    | Text content in search field                                                                              | -                    | Yes      |
| onQueryChange     | (String) -> Unit          | Callback when text content changes                                                                        | -                    | Yes      |
| onSearch          | (String) -> Unit          | Callback when search is executed                                                                          | -                    | Yes      |
| expanded          | Boolean                   | Whether in expanded state                                                                                 | -                    | Yes      |
| onExpandedChange  | (Boolean) -> Unit         | Callback when expanded state changes                                                                      | -                    | Yes      |
| modifier          | Modifier                  | Modifier applied to the input field                                                                       | Modifier             | No       |
| label             | String                    | Placeholder text when empty                                                                               | ""                   | No       |
| enabled           | Boolean                   | Whether search field is enabled                                                                           | true                 | No       |
| textStyle         | TextStyle?                | Style of text in search box                                                                               | null                 | No       |
| style             | MiuixStyle                | Style overrides merged on top of `SearchBarDefaults.InputFieldDefaultStyle` and `MiuixTheme.styles.searchBar` | MiuixStyle           | No       |
| leadingIcon       | @Composable (() -> Unit)? | Leading icon                                                                                              | default search icon  | No       |
| trailingIcon      | @Composable (() -> Unit)? | Trailing icon                                                                                             | default clear button | No       |
| interactionSource | MutableInteractionSource? | Interaction source                                                                                        | null                 | No       |

::: tip Styles System
`SearchBar` and `InputField` use the unified [Styles System](/guide/styles):
- `SearchBar` merges `SearchBarDefaults.DefaultStyle -> style` for the input-field wrapper padding (`contentPadding`) and optional container decoration.
- `InputField` merges `SearchBarDefaults.InputFieldDefaultStyle -> MiuixTheme.styles.searchBar -> style` for the input capsule (`background`, `cornerRadius`, `border`, `minHeight`, `focused`, `disabled`), plus `part(SearchBarDefaults.LabelPart)` for the placeholder label and `part(SearchBarDefaults.LeadingIconPart)` for the default leading search icon. Pass `background(Color.Transparent)` when drawing a custom backdrop (such as blur).

Legacy `insideMargin` (on `SearchBar`) and `color` (on `InputField`) overloads remain `@Deprecated` for one release.
:::

### SearchBarDefaults Object

The `SearchBarDefaults` object provides default dimensions, part keys, and built-in styles for `SearchBar` and `InputField`.

#### Constants

| Constant Name            | Type              | Description                                                                        | Default Value                               |
| ------------------------ | ----------------- | ---------------------------------------------------------------------------------- | ------------------------------------------- |
| LabelPart                | MiuixStylePartKey | Sub-part key targeting the placeholder label inside `InputField`                   | `MiuixStylePartKey("SearchBar.Label")`      |
| LeadingIconPart          | MiuixStylePartKey | Sub-part key targeting the default leading search icon inside `InputField`         | `MiuixStylePartKey("SearchBar.LeadingIcon")` |
| InsideMargin             | DpSize            | Internal padding of the `SearchBar`                                                | DpSize(12.dp, 0.dp)                         |
| InputFieldMinHeight      | Dp                | Minimum height of the `InputField`                                                 | 45.dp                                       |
| InputFieldFontSize       | TextUnit          | Font size for the `InputField` label                                               | 17.sp                                       |
| LeadingIconStartPadding  | Dp                | Start padding for default leading icon                                             | 16.dp                                       |
| LeadingIconEndPadding    | Dp                | End padding for default leading icon                                               | 8.dp                                        |
| TrailingIconStartPadding | Dp                | Start padding for default trailing icon                                            | 8.dp                                        |
| TrailingIconEndPadding   | Dp                | End padding for default trailing icon                                              | 16.dp                                       |
| DefaultStyle             | MiuixStyle        | Built-in default style for the `SearchBar` wrapper (`contentPadding`)              | `SearchBarDefaults.DefaultStyle`            |
| InputFieldDefaultStyle   | MiuixStyle        | Built-in default style for `InputField` (capsule, `LabelPart`, `LeadingIconPart`)  | `SearchBarDefaults.InputFieldDefaultStyle`  |

## Advanced Usage

### SearchBar with Icons

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* Handle search action */ },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            leadingIcon = {
                Icon(
                    modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                    imageVector = MiuixIcons.Search,
                    contentDescription = "Search"
                )
            }
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    // Search results content
}
```

### SearchBar with Suggestions

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }
val suggestions = listOf("Suggestion 1", "Suggestion 2", "Suggestion 3")

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* Handle search action */ },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    Column {
        suggestions.forEach { suggestion ->
            BasicComponent(
                title = suggestion,
                onClick = {
                    searchText = suggestion
                    expanded = false
                }
            )
        }
    }
}
```

### SearchBar with Cancel Button

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }

SearchBar(
    modifier = Modifier.padding(horizontal = 12.dp),
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { expanded = false },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            label = "Search"
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it },
    outsideEndAction = {
        Text(
            modifier = Modifier
                .padding(start = 12.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                ) {
                    expanded = false
                    searchText = ""
                },
            text = "Cancel",
            color = MiuixTheme.colorScheme.primary,
        )
    },
) {
    // Search results content
}
```

### Custom Styling

```kotlin
SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* Handle search action */ },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            label = "Search",
            style = MiuixStyle {
                background(colors.surfaceContainer)
                cornerRadius(16.dp)
                border(1.dp, colors.outline)
                part(SearchBarDefaults.LabelPart) {
                    contentColor(colors.onSurfaceVariantSummary)
                }
                part(SearchBarDefaults.LeadingIconPart) {
                    contentColor(colors.primary)
                }
            },
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it },
    style = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 4.dp)
    },
) {
    // Search results content
}
```
