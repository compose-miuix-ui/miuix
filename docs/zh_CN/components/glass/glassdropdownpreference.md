---
title: GlassDropdownPreference
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 中使用以提供 `MiuixPopupHost`
  - 未在 `Scaffold` 中使用将导致弹出内容无法渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# GlassDropdownPreference

`GlassDropdownPreference` 是带玻璃下拉菜单的设置行。它管理展开和关闭；选中状态、禁用选项和点击回调由 `DropdownEntry` 与 `DropdownItem` 提供。

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassDropdownPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 使用前提
此组件依赖 `Scaffold` 提供的 `MiuixPopupHost` 以显示弹出内容。必须在 `Scaffold` 中使用，否则弹出内容无法正常渲染。
:::

::: warning 背景采样
使用背景采样时，`backdrop` 应记录组件后方的不透明内容，不能包含使用该采样的玻璃表面。配置方式见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
```

## 基本用法

页面内容由 `backdrop` 记录，`Scaffold` 在该采样范围之外承载弹窗。`items` 重载接受字符串列表和选中索引。

```kotlin
val backdrop = rememberLayerBackdrop()
val items = listOf("Verbose", "Debug", "Info", "Warn", "Error")
var selectedIndex by remember { mutableIntStateOf(2) }

Scaffold { padding ->
    Column(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        GlassDropdownPreference(
            title = "日志级别",
            summary = "选择需要记录的信息",
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = { selectedIndex = it },
            backdrop = backdrop,
        )
    }
}
```

浮层可能覆盖页面栏时，应将这些栏包含在 `backdrop` 中，但排除弹窗宿主及遮罩。backdrop 为 null 时使用 `visuals.containerColor` 作为不透明回退，同时保留描边和投影。

## 自定义选项

单个 `DropdownEntry` 适用于选项需要独立选中状态、点击回调、说明、图标或禁用标记的场景。设置行显示第一个选中的选项；点击选项会调用 `DropdownItem.onClick`，默认关闭弹窗，设置 `collapseOnSelection = false` 可保持展开。

```kotlin
val backdrop = rememberLayerBackdrop()
var selectedIndex by remember { mutableIntStateOf(0) }
val entry = DropdownEntry(
    items = listOf(
        DropdownItem(
            text = "Option 1",
            selected = selectedIndex == 0,
            onClick = { selectedIndex = 0 },
        ),
        DropdownItem(text = "Option 2", enabled = false),
        DropdownItem(
            text = "Option 3",
            summary = "辅助说明",
            selected = selectedIndex == 2,
            onClick = { selectedIndex = 2 },
        ),
    ),
)

Scaffold { padding ->
    Column(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        GlassDropdownPreference(
            title = "自定义选项",
            entry = entry,
            backdrop = backdrop,
        )
    }
}
```

`DropdownEntry.enabled = false` 会禁用该组的全部选项；`DropdownItem.enabled = false` 只禁用单个选项。禁用选项忽略点击，并使用禁用颜色。

## 分组下拉

传入 `entries` 可显示由分隔线隔开的多个选项组。每个选项保留自己的选中状态和点击回调。分组重载在不超过一组时点击后关闭；其他行为请显式传入 `collapseOnSelection`。设置行的选中值会用换行连接所有选中选项的文本。

```kotlin
var firstSelectedIndex by remember { mutableIntStateOf(0) }
var secondSelectedIndex by remember { mutableIntStateOf(0) }
val entries = listOf(
    DropdownEntry(
        items = listOf("Small", "Medium").mapIndexed { index, text ->
            DropdownItem(
                text = text,
                selected = firstSelectedIndex == index,
                onClick = { firstSelectedIndex = index },
            )
        },
    ),
    DropdownEntry(
        items = listOf("Red", "Green", "Blue").mapIndexed { index, text ->
            DropdownItem(
                text = text,
                selected = secondSelectedIndex == index,
                onClick = { secondSelectedIndex = index },
            )
        },
    ),
)

GlassDropdownPreference(
    title = "分组下拉",
    entries = entries,
    backdrop = backdrop,
    collapseOnSelection = false,
)
```

## 多选

选中状态保存在每个 `DropdownItem` 上，因此可以同时标记多个选项。用集合保存选中值，并在每个选项的 `onClick` 中切换。

```kotlin
var selectedItems by remember { mutableStateOf(setOf("A1", "B2")) }
val entries = listOf(
    DropdownEntry(
        items = listOf("A1", "A2").map { text ->
            DropdownItem(
                text = text,
                selected = text in selectedItems,
                onClick = {
                    selectedItems = if (text in selectedItems) selectedItems - text else selectedItems + text
                },
            )
        },
    ),
    DropdownEntry(
        items = listOf("B1", "B2", "B3").map { text ->
            DropdownItem(
                text = text,
                selected = text in selectedItems,
                onClick = {
                    selectedItems = if (text in selectedItems) selectedItems - text else selectedItems + text
                },
            )
        },
    ),
)

GlassDropdownPreference(
    title = "多选",
    entries = entries,
    backdrop = backdrop,
    collapseOnSelection = false,
)
```

## 组件状态

- **收起**：显示选中值和下拉箭头；`showValue = false` 仅隐藏选中值。
- **展开**：字符串列表重载在选择选项后调用 `onSelectedIndexChange` 并关闭菜单，调用方应更新 `selectedIndex`。`entry` 与 `entries` 重载在点击选项时调用选项的 `onClick`，并在 `collapseOnSelection` 为 true 时关闭菜单。
- **禁用**：`enabled = false` 或没有非空选项组时无法展开，已经展开的菜单也会关闭。禁用选项组或选项忽略点击，并使用禁用颜色。
- **未选中**：`selectedIndex` 越界或没有选中选项时不显示选中值或勾选图标。
- **分组**：各组之间由分隔线隔开；空组会被跳过。

关闭时保留组件组合，无需外部 `if (expanded)` 包裹或手动测量锚点。

## 属性

### GlassDropdownPreference 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| onSelectedIndexChange | (Int) -> Unit | 回调选中项索引，由调用方更新选择 | - | 是 |
| items | List&lt;String&gt; | 可选项列表；空列表禁用设置行 | - | 是 |
| selectedIndex | Int | 选中项索引；越界时不显示选择 | - | 是 |
| title | String | 设置行标题 | - | 是 |
| backdrop | Backdrop? | 排除弹窗宿主的页面背景采样；null 使用回退 | - | 是 |
| modifier | Modifier | 应用于设置行的修饰符 | Modifier | 否 |
| enabled | Boolean | 是否允许展开；还要求存在非空选项 | true | 否 |
| showValue | Boolean | 是否在箭头旁显示选中值 | true | 否 |
| renderInRootScaffold | Boolean | 使用最外层 Scaffold；false 使用当前 Scaffold | true | 否 |
| titleColor | BasicComponentColors | 启用和禁用时的标题颜色 | BasicComponentDefaults.titleColor() | 否 |
| summary | String? | 标题下方的辅助说明 | null | 否 |
| summaryColor | BasicComponentColors | 启用和禁用时的说明颜色 | BasicComponentDefaults.summaryColor() | 否 |
| startAction | (@Composable () -> Unit)? | 前置内容 | null | 否 |
| bottomAction | (@Composable () -> Unit)? | 设置行下方内容 | null | 否 |
| insideMargin | PaddingValues | 设置行内容内边距 | BasicComponentDefaults.InsideMargin | 否 |
| sizing | GlassPopupSizing | 菜单尺寸限制和窗口安全边距 | GlassPopupSizing() | 否 |
| visuals | GlassPopupVisuals | 菜单材质、描边、投影和回退色 | GlassPopupDefaults.visuals() | 否 |
| onExpandedChange | ((Boolean) -> Unit)? | 通知目标展开状态变化，不表示动画完成 | null | 否 |

### Entry 重载属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| entry | DropdownEntry | 单个选项组，提供选项、选中状态和回调 | - | 是 |
| collapseOnSelection | Boolean | 点击选项后是否关闭弹窗 | true | 否 |

`entry` 重载接受与字符串列表重载相同的 `title`、`backdrop`、`modifier`、外观、尺寸和回调参数；`enabled`、`showValue`、`renderInRootScaffold` 保持默认值。

### 分组 Entries 重载属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| entries | List&lt;DropdownEntry&gt; | 由分隔线隔开的选项组；空组会被跳过 | - | 是 |
| collapseOnSelection | Boolean | 点击选项后是否关闭弹窗 | entries.size &lt;= 1 | 否 |

`entries` 重载接受与字符串列表重载相同的 `title`、`backdrop`、`modifier`、外观、尺寸和回调参数。其选中值会用换行连接所有选中选项的文本。

### DropdownEntry 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| items | List&lt;DropdownItem&gt; | 该下拉组中显示的选项 | - | 是 |
| enabled | Boolean | 是否启用该组。为 false 时禁用全部选项；为 true 时仍遵循各选项的启用状态 | true | 否 |

### DropdownItem 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| text | String | 选项显示的文本 | - | 是 |
| enabled | Boolean | 选项是否可点击，禁用选项显示为灰色 | true | 否 |
| selected | Boolean | 选项是否选中 | false | 否 |
| onClick | (() -> Unit)? | 点击选项时调用的回调 | null | 否 |
| icon | @Composable ((Modifier) -> Unit)? | 显示在选项文本前的图标 | null | 否 |
| summary | String? | 显示在选项文本下方的辅助说明 | null | 否 |
| children | List&lt;DropdownItem&gt;? | 可选的子菜单项；仅级联菜单使用 | null | 否 |

尺寸和外观选项见[共享弹窗默认值](./glasspopup#shared-defaults)。

## 进阶用法

### 自定义菜单外观

替换基本示例中背景采样页面内的设置行调用，即可调整菜单尺寸并移除投影：

```kotlin
GlassDropdownPreference(
    title = "日志级别",
    items = items,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { selectedIndex = it },
    backdrop = backdrop,
    showValue = false,
    sizing = GlassPopupSizing(maxWidth = 320.dp, maxHeight = 480.dp),
    visuals = GlassPopupDefaults.visuals(shadow = null),
)
```

### 观察展开状态

通过 `onExpandedChange` 更新辅助说明或协调附近界面，将状态及设置行放在背景采样页面内：

```kotlin
var expanded by remember { mutableStateOf(false) }

GlassDropdownPreference(
    title = "日志级别",
    summary = if (expanded) "选择一个级别" else "选择需要记录的信息",
    items = items,
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { selectedIndex = it },
    backdrop = backdrop,
    onExpandedChange = { expanded = it },
)
```
