# SearchBar

`SearchBar` 是 Miuix 中用于用户输入搜索内容的组件。它提供了一个直观且易用的搜索界面，支持展开/收起状态切换以及搜索建议展示。

<div style="position: relative; height: 250px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=searchBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* 处理搜索操作 */ },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    // 搜索结果内容
    Column {
        // 在这里添加搜索建议或结果
    }
}
```

## 属性

### SearchBar 属性

| 属性名           | 类型                               | 说明                                                                                 | 默认值     | 是否必须 |
| ---------------- | ---------------------------------- | ------------------------------------------------------------------------------------ | ---------- | -------- |
| inputField       | @Composable () -> Unit             | 搜索输入框组件                                                                       | -          | 是       |
| onExpandedChange | (Boolean) -> Unit                  | 展开状态变化的回调                                                                   | -          | 是       |
| modifier         | Modifier                           | 应用于搜索栏的修饰符                                                                 | Modifier   | 否       |
| expanded         | Boolean                            | 是否展开显示搜索结果                                                                 | false      | 否       |
| style            | MiuixStyle                         | 样式覆盖，合并在 `SearchBarDefaults.DefaultStyle` 之上（外层容器边距与背景装饰）     | MiuixStyle | 否       |
| outsideEndAction | @Composable (() -> Unit)?          | 展开时显示在右侧的操作组件                                                           | null       | 否       |
| content          | @Composable ColumnScope.() -> Unit | 展开时显示的内容                                                                     | -          | 是       |

### InputField 属性

| 属性名            | 类型                      | 说明                                                                                                     | 默认值       | 是否必须 |
| ----------------- | ------------------------- | -------------------------------------------------------------------------------------------------------- | ------------ | -------- |
| query             | String                    | 搜索框中的文本内容                                                                                       | -            | 是       |
| onQueryChange     | (String) -> Unit          | 文本内容变化时的回调                                                                                     | -            | 是       |
| onSearch          | (String) -> Unit          | 执行搜索操作时的回调                                                                                     | -            | 是       |
| expanded          | Boolean                   | 是否处于展开状态                                                                                         | -            | 是       |
| onExpandedChange  | (Boolean) -> Unit         | 展开状态变化的回调                                                                                       | -            | 是       |
| modifier          | Modifier                  | 应用于输入框的修饰符                                                                                     | Modifier     | 否       |
| label             | String                    | 搜索框为空时显示的提示文本                                                                               | ""           | 否       |
| enabled           | Boolean                   | 是否启用搜索框                                                                                           | true         | 否       |
| textStyle         | TextStyle?                | 搜索框中文本的样式                                                                                       | null         | 否       |
| style             | MiuixStyle                | 样式覆盖，合并在 `SearchBarDefaults.InputFieldDefaultStyle` 与 `MiuixTheme.styles.searchBar` 之上        | MiuixStyle   | 否       |
| leadingIcon       | @Composable (() -> Unit)? | 前置图标                                                                                                 | 默认放大镜   | 否       |
| trailingIcon      | @Composable (() -> Unit)? | 后置图标                                                                                                 | 默认清除按钮 | 否       |
| interactionSource | MutableInteractionSource? | 交互源                                                                                                   | null         | 否       |

::: tip 样式系统
`SearchBar` 与 `InputField` 已接入统一的[样式系统](/zh_CN/guide/styles)：
- `SearchBar` 合并 `SearchBarDefaults.DefaultStyle -> style`，控制输入框外层间距（`contentPadding`）与容器装饰。
- `InputField` 合并 `SearchBarDefaults.InputFieldDefaultStyle -> MiuixTheme.styles.searchBar -> style`，控制输入胶囊的外观（`background`、`cornerRadius`、`border`、`minHeight`、`focused`、`disabled`），并通过 `part(SearchBarDefaults.LabelPart)` 与 `part(SearchBarDefaults.LeadingIconPart)` 定制占位标签和默认搜索图标。若需要自绘背景（如背景模糊），可设置 `background(Color.Transparent)`。

旧版 `insideMargin`（`SearchBar`）与 `color`（`InputField`）重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### SearchBarDefaults 对象

`SearchBarDefaults` 对象提供了 `SearchBar` 和 `InputField` 的默认尺寸、子部位键和内置样式。

#### 常量

| 常量名                   | 类型              | 说明                                                                    | 默认值                                      |
| ------------------------ | ----------------- | ----------------------------------------------------------------------- | ------------------------------------------- |
| LabelPart                | MiuixStylePartKey | `InputField` 内占位标签的子部位键                                       | `MiuixStylePartKey("SearchBar.Label")`      |
| LeadingIconPart          | MiuixStylePartKey | `InputField` 内默认前置搜索图标的子部位键                               | `MiuixStylePartKey("SearchBar.LeadingIcon")` |
| InsideMargin             | DpSize            | `SearchBar` 的内部边距                                                  | DpSize(12.dp, 0.dp)                         |
| InputFieldMinHeight      | Dp                | `InputField` 的最小高度                                                 | 45.dp                                       |
| InputFieldFontSize       | TextUnit          | `InputField` 标签字号                                                   | 17.sp                                       |
| LeadingIconStartPadding  | Dp                | 默认前置图标的起始内边距                                                | 16.dp                                       |
| LeadingIconEndPadding    | Dp                | 默认前置图标的结束内边距                                                | 8.dp                                        |
| TrailingIconStartPadding | Dp                | 默认后置图标的起始内边距                                                | 8.dp                                        |
| TrailingIconEndPadding   | Dp                | 默认后置图标的结束内边距                                                | 16.dp                                       |
| DefaultStyle             | MiuixStyle        | `SearchBar` 外层包装的内置默认样式（`contentPadding`）                  | `SearchBarDefaults.DefaultStyle`            |
| InputFieldDefaultStyle   | MiuixStyle        | `InputField` 内置默认样式（胶囊背景、圆角、`LabelPart`、`LeadingIconPart`） | `SearchBarDefaults.InputFieldDefaultStyle`  |

## 进阶用法

### 带图标的搜索栏

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* 处理搜索操作 */ },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            leadingIcon = {
                Icon(
                    modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                    imageVector = MiuixIcons.Search,
                    contentDescription = "搜索"
                )
            }
        )
    },
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    // 搜索结果内容
}
```

### 带搜索建议的搜索栏

```kotlin
var searchText by remember { mutableStateOf("") }
var expanded by remember { mutableStateOf(false) }
val suggestions = listOf("建议 1", "建议 2", "建议 3")

SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* 处理搜索操作 */ },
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

### 带取消按钮的搜索栏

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
            label = "搜索"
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
            text = "取消",
            color = MiuixTheme.colorScheme.primary,
        )
    },
) {
    // 搜索结果内容
}
```

### 自定义样式

```kotlin
SearchBar(
    inputField = {
        InputField(
            query = searchText,
            onQueryChange = { searchText = it },
            onSearch = { /* 处理搜索操作 */ },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            label = "搜索",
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
    // 搜索结果内容
}
```
