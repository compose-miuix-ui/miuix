---
title: OverlayCascadingListPopup
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 内使用以提供 `MiuixPopupHost`
  - 在 `Scaffold` 外使用会导致弹窗内容不渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayCascadingListPopup

`OverlayCascadingListPopup` 是支持二级菜单的弹出列表组件。`DropdownItem.children` 非空的项会成为子菜单触发器：点击后弹窗会以触发行为锚点变形为二级列表，主列表则缩小并被半透明遮罩覆盖。级联深度限制为 **2 级**。

<div style="position: relative; height: 410px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=overlayCascadingListPopup" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 前置条件
此组件依赖于 `Scaffold` 提供的 `MiuixPopupHost` 来渲染弹窗内容。必须在 `Scaffold` 内部使用，否则弹窗内容将无法正常渲染。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

构造 `entries`，让某些 `DropdownItem` 携带非空的 `children` 列表。组件会在这些触发行的尾部渲染向右的 chevron；点击触发行后会就地展开二级菜单。

```kotlin
var showPopup by remember { mutableStateOf(false) }
var sortIndex by remember { mutableStateOf(0) }
var viewIndex by remember { mutableStateOf(0) }

val sortLabels = listOf("按拍摄日期排序", "按添加日期排序")
val viewLabels = listOf("按日期分组", "紧凑视图")
val entries = listOf(
    DropdownEntry(
        items = sortLabels.mapIndexed { idx, label ->
            DropdownItem(
                text = label,
                selected = sortIndex == idx,
                onClick = { sortIndex = idx },
            )
        },
    ),
    DropdownEntry(
        items = listOf(
            DropdownItem(
                text = "查看模式",
                children = viewLabels.mapIndexed { idx, label ->
                    DropdownItem(
                        text = label,
                        selected = viewIndex == idx,
                        onClick = { viewIndex = idx },
                    )
                },
            ),
        ),
    ),
)

Scaffold {
    Box {
        TextButton(
            text = "点击显示菜单",
            onClick = { showPopup = true },
        )
        OverlayCascadingListPopup(
            show = showPopup,
            entries = entries,
            onDismissRequest = { showPopup = false },
        )
    }
}
```

::: tip 级联深度
级联深度上限为 2。二级菜单中的项不会再处理自己的 `children`；更深层的子树会被静默忽略。
:::

## 组件状态

### 不同的对齐方式

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    alignment = PopupPositionProvider.Align.Start,
)
```

### 禁用窗口变暗

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    enableWindowDim = false,
)
```

### 选中后保持弹窗打开

默认情况下，用户点击任何一个叶子项后弹窗会自动关闭。设为 `collapseOnSelection = false` 即可保持弹窗打开（例如二级菜单内的多选）。

```kotlin
OverlayCascadingListPopup(
    show = showPopup,
    entries = entries,
    onDismissRequest = { showPopup = false },
    collapseOnSelection = false,
)
```

## 属性

::: tip 样式系统
`OverlayCascadingListPopup` 通过[样式系统](/zh_CN/guide/styles)分别控制弹窗容器与下拉条目：`style` 应用于弹窗容器（`ListPopupDefaults.DefaultStyle` → `MiuixTheme.styles.listPopup` → `style`），`dropdownStyle` 应用于每一行选项（`DropdownDefaults.DefaultStyle` → `MiuixTheme.styles.dropdownItem` → `dropdownStyle`，包含 `DropdownDefaults.SummaryPart` 与 `DropdownDefaults.IndicatorPart`）。原有的 `dropdownColors` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### OverlayCascadingListPopup

| 属性名                | 类型                        | 说明                                                                                                                  | 默认值                                     |
| --------------------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| show                  | Boolean                     | 是否显示弹窗                                                                                                          | -                                          |
| entries               | List\<DropdownEntry>        | 由分割线分组的下拉条目；顶层中 `children` 非空的项会成为子菜单触发行                                                  | -                                          |
| onDismissRequest      | () -> Unit                  | 用户请求关闭（点击外部、触发返回等）时调用                                                                            | -                                          |
| popupModifier         | Modifier                    | 应用于弹窗主体的修饰符                                                                                                | Modifier                                   |
| onDismissFinished     | (() -> Unit)?               | 退出动画结束后调用                                                                                                    | null                                       |
| popupPositionProvider | PopupPositionProvider       | 主弹窗相对锚点的定位策略                                                                                              | ListPopupDefaults.DropdownPositionProvider |
| alignment             | PopupPositionProvider.Align | 主弹窗的对齐方式                                                                                                      | PopupPositionProvider.Align.End            |
| enableWindowDim       | Boolean                     | 弹窗显示时是否变暗背景                                                                                                | true                                       |
| maxHeight             | Dp?                         | 主菜单和子菜单的最大高度，均不超过可用安全区高度。                                                                    | null                                       |
| minWidth              | Dp                          | 弹窗的最小宽度                                                                                                        | 200.dp                                     |
| renderInRootScaffold  | Boolean                     | 是否在根（最外层）Scaffold 中渲染弹窗。为 true 时，弹窗覆盖全屏。为 false 时，在当前 Scaffold 的范围内渲染并进行位置补偿 | true                                       |
| collapseOnSelection   | Boolean                     | 为 true 时，选中任何叶子项后即关闭弹窗                                                                                | true                                       |
| style                 | MiuixStyle                  | 应用于弹窗容器的样式覆盖（`ListPopupDefaults.DefaultStyle` → `MiuixTheme.styles.listPopup`）                          | MiuixStyle                                 |
| dropdownStyle         | MiuixStyle                  | 应用于每一行下拉选项的样式覆盖（`DropdownDefaults.DefaultStyle` → `MiuixTheme.styles.dropdownItem`）                  | MiuixStyle                                 |

另提供一个在 `onDismissRequest` 后接收 `surface: (@Composable (Shape) -> Modifier)?` 的重载，用于替换默认的实心面板背景与阴影（例如传入 `miuix-glass` 的 `glassSurface(...)`）。

### DropdownEntry

| 属性名  | 类型                | 说明                                                                              | 默认值 | 是否必须 |
| ------- | ------------------- | --------------------------------------------------------------------------------- | ------ | -------- |
| items   | List\<DropdownItem> | 此分组中显示的条目                                                                | -      | 是       |
| enabled | Boolean             | 此分组是否启用。为 false 时禁用整组条目；为 true 时仍会遵循每个条目的 enabled 状态 | true   | 否       |

### DropdownItem

| 属性名   | 类型                              | 说明                                                                          | 默认值 | 是否必须 |
| -------- | --------------------------------- | ----------------------------------------------------------------------------- | ------ | -------- |
| text     | String                            | 选项显示的文本                                                                | -      | 是       |
| enabled  | Boolean                           | 选项是否可点击，禁用时置灰                                                    | true   | 否       |
| selected | Boolean                           | 选项是否处于选中状态                                                          | false  | 否       |
| onClick  | (() -> Unit)?                     | 点击选项时触发的回调。当 `children` 非空时被忽略（点击会改为展开二级菜单）    | null   | 否       |
| icon     | @Composable ((Modifier) -> Unit)? | 显示在选项文本前的图标                                                        | null   | 否       |
| summary  | String?                           | 显示在选项文本下方的摘要文本                                                  | null   | 否       |
| children | List\<DropdownItem>?              | 可选的子菜单项；仅级联变体会将其渲染为二级菜单（最多两级）                    | null   | 否       |

### ListPopupDefaults 与 DropdownDefaults

| 常量名                                | 类型              | 说明                                                                          |
| ------------------------------------- | ----------------- | ----------------------------------------------------------------------------- |
| `ListPopupDefaults.DefaultStyle`      | MiuixStyle        | 弹窗容器的内置默认样式（`surfaceContainer` 背景、`16.dp` 圆角）               |
| `DropdownDefaults.DefaultStyle`       | MiuixStyle        | 弹窗模式下下拉条目的内置默认样式                                              |
| `DropdownDefaults.DialogDefaultStyle` | MiuixStyle        | 对话框模式下下拉条目的内置默认样式                                            |
| `DropdownDefaults.SummaryPart`        | MiuixStylePartKey | 摘要文本与子菜单箭头的子部位键（`MiuixStylePartKey("DropdownItem.Summary")`） |
| `DropdownDefaults.IndicatorPart`      | MiuixStylePartKey | 右侧选中勾选图标的子部位键（`MiuixStylePartKey("DropdownItem.Indicator")`）   |

### DropdownColors（已弃用）

> 已弃用。请改用 `OverlayCascadingListPopup` 的 `dropdownStyle: MiuixStyle` 参数。`DropdownDefaults.dropdownColors()` 与 `DropdownDefaults.dialogDropdownColors()` 亦已弃用。

| 属性名                 | 类型  | 说明             |
| ---------------------- | ----- | ---------------- |
| contentColor           | Color | 选项标题颜色     |
| summaryColor           | Color | 选项摘要颜色     |
| containerColor         | Color | 选项背景颜色     |
| selectedContentColor   | Color | 选中项标题颜色   |
| selectedSummaryColor   | Color | 选中项摘要颜色   |
| selectedContainerColor | Color | 选中项背景颜色   |
| selectedIndicatorColor | Color | 选中指示图标颜色 |

### PopupPositionProvider.Align

| 值          | 说明                         |
| ----------- | ---------------------------- |
| Start       | 将弹窗对齐到锚点的起始端     |
| End         | 将弹窗对齐到锚点的结束端     |
| TopStart    | 将弹窗对齐到锚点的顶部起始端 |
| TopEnd      | 将弹窗对齐到锚点的顶部结束端 |
| BottomStart | 将弹窗对齐到锚点的底部起始端 |
| BottomEnd   | 将弹窗对齐到锚点的底部结束端 |
