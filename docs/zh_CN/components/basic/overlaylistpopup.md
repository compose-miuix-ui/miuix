---
title: OverlayListPopup
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 内使用以提供 `MiuixPopupHost`
  - 在 `Scaffold` 外使用会导致弹窗内容不渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayListPopup

`OverlayListPopup` 是 Miuix 中的弹出列表组件，用于显示包含多个选项的弹出菜单。它提供了一个轻量级的、浮动的临时列表，适用于各种下拉菜单、上下文菜单等场景。

<div style="position: relative; height: 250px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=overlayListPopup" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 前置条件
此组件依赖于 `Scaffold` 提供的 `MiuixPopupHost` 来渲染弹窗内容。必须在 `Scaffold` 内部使用，否则弹窗内容将无法正常渲染。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

OverlayListPopup 组件可用于创建简单的下拉菜单：

```kotlin
var showPopup by remember { mutableStateOf(false) }
var selectedIndex by remember { mutableStateOf(0) }
val items = listOf("选项 1", "选项 2", "选项 3")

Scaffold {
    Box {
        TextButton(
            text = "点击显示菜单",
            onClick = { showPopup = true }
        )
        OverlayListPopup(
            show = showPopup,
            alignment = PopupPositionProvider.Align.Start,
            onDismissRequest = { showPopup = false } // 关闭弹窗菜单
        ) {
            ListPopupColumn {
                items.forEachIndexed { index, string ->
                    DropdownImpl(
                        text = string,
                        optionSize = items.size,
                        isSelected = selectedIndex == index,
                        index = index,
                        onSelectedIndexChange = {
                            selectedIndex = index
                            showPopup = false // 关闭弹窗菜单
                        }
                    )
                }
            }
        }
    }
}
```

## 组件状态

### 不同的对齐方式

OverlayListPopup 可以设置不同的对齐选项：

```kotlin
var showPopup by remember { mutableStateOf(false) }

OverlayListPopup(
    show = showPopup,
    onDismissRequest = { showPopup = false }, // 关闭弹窗菜单
    alignment = PopupPositionProvider.Align.Start
) {
    ListPopupColumn {
        // 自定义内容
    }
}
```

### 禁用窗口变暗

```kotlin
var showPopup by remember { mutableStateOf(false) }

OverlayListPopup(
    show = showPopup,
    onDismissRequest = { showPopup = false }, // 关闭弹窗菜单
    enableWindowDim = false // 禁用变暗层
) {
    ListPopupColumn {
        // 自定义内容
    }
}
```

## 属性

::: tip 样式系统
`OverlayListPopup` 的弹窗容器通过[样式系统](/zh_CN/guide/styles)解析外观（`ListPopupDefaults.DefaultStyle` → `MiuixTheme.styles.listPopup` → `style`，支持 `background`、`cornerRadius` 与 `border`）；列表内的 `DropdownImpl` 行则通过 `DropdownDefaults.DefaultStyle`（对话框模式下为 `DropdownDefaults.DialogDefaultStyle`）→ `MiuixTheme.styles.dropdownItem` → `style` 解析。`DropdownImpl` 原有的 `dropdownColors` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### OverlayListPopup

| 属性名                | 类型                        | 说明                                                                                                                  | 默认值                                     |
| --------------------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| show                  | Boolean                     | 是否显示弹窗                                                                                                          | -                                          |
| popupModifier         | Modifier                    | 应用于弹窗容器的修饰符                                                                                                | Modifier                                   |
| popupPositionProvider | PopupPositionProvider       | 提供弹窗的位置计算逻辑                                                                                                | ListPopupDefaults.DropdownPositionProvider |
| alignment             | PopupPositionProvider.Align | 指定弹窗相对于锚点的对齐方式                                                                                          | PopupPositionProvider.Align.Start          |
| enableWindowDim       | Boolean                     | 是否在弹窗显示时使背景变暗                                                                                            | true                                       |
| onDismissRequest      | (() -> Unit)?               | 当用户请求关闭（例如点击外部）时触发                                                                                  | null                                       |
| onDismissFinished     | (() -> Unit)?               | 关闭动画完成后调用；若关闭过程被中途取消（例如 `show` 被设回 true），则不会触发                                       | null                                       |
| maxHeight             | Dp?                         | 弹窗的最大高度，不超过可用安全区高度。                                                                                | null                                       |
| minWidth              | Dp                          | 弹窗内容的最小宽度                                                                                                    | ListPopupDefaults.MinWidth                 |
| renderInRootScaffold  | Boolean                     | 是否在根（最外层）Scaffold 中渲染弹窗。为 true 时，弹窗覆盖全屏。为 false 时，在当前 Scaffold 的范围内渲染并进行位置补偿 | true                                       |
| style                 | MiuixStyle                  | 覆盖在 `ListPopupDefaults.DefaultStyle` 与 `MiuixTheme.styles.listPopup` 之上的容器样式                               | MiuixStyle                                 |
| content               | @Composable () -> Unit      | 要在弹窗内显示的内容                                                                                                  | -                                          |

### ListPopupDefaults

| 常量名                      | 类型                  | 默认值                       | 说明                                 |
| --------------------------- | --------------------- | ---------------------------- | ------------------------------------ |
| DefaultStyle                | MiuixStyle            | `MiuixStyle { ... }`         | 列表弹窗容器的内置默认样式           |
| MinWidth                    | Dp                    | 200.dp                       | 弹窗的默认最小宽度                   |
| CornerRadius                | Dp                    | 16.dp                        | 弹窗容器的默认圆角半径               |
| MinPopupHeight              | Dp                    | 50.dp                        | 弹窗测量时的默认最小高度下限         |
| DropdownPositionProvider    | PopupPositionProvider | `dropdownPositionProvider()` | 锚定在触发元素下方/上方的默认定位器  |
| ContextMenuPositionProvider | PopupPositionProvider | -                            | 适用于上下文菜单的边角定位器         |

### ListPopupColumn

| 属性名  | 类型                   | 说明                   | 默认值 |
| ------- | ---------------------- | ---------------------- | ------ |
| content | @Composable () -> Unit | 要在列内显示的列表内容 | -      |

### DropdownImpl

`DropdownImpl` 可作为 `ListPopupColumn` 内的标准选项行使用。设置 `enabled = false` 可以禁用某一行；禁用行不可点击，并使用禁用文本颜色。

```kotlin
DropdownImpl(
    text = "禁用选项",
    optionSize = items.size,
    isSelected = false,
    index = 1,
    enabled = false,
    onSelectedIndexChange = {}
)
```

| 属性名                | 类型          | 说明                                                                                                          | 默认值     |
| --------------------- | ------------- | ------------------------------------------------------------------------------------------------------------- | ---------- |
| text                  | String        | 选项显示文本                                                                                                  | -          |
| optionSize            | Int           | 选项总数                                                                                                      | -          |
| isSelected            | Boolean       | 此选项是否被选中                                                                                              | -          |
| index                 | Int           | 此选项的索引                                                                                                  | -          |
| enabled               | Boolean       | 此选项是否可点击                                                                                              | true       |
| dialogMode            | Boolean       | 是否以对话框模式渲染                                                                                          | false      |
| style                 | MiuixStyle    | 覆盖在 `DropdownDefaults.DefaultStyle`（或 `DialogDefaultStyle`）与 `MiuixTheme.styles.dropdownItem` 之上的样式 | MiuixStyle |
| onSelectedIndexChange | (Int) -> Unit | 点击此选项时的回调                                                                                            | -          |

### DropdownDefaults

| 常量名             | 类型              | 说明                                                                               |
| ------------------ | ----------------- | ---------------------------------------------------------------------------------- |
| DefaultStyle       | MiuixStyle        | 弹窗模式下 `DropdownImpl` 的内置默认样式                                           |
| DialogDefaultStyle | MiuixStyle        | 对话框模式下 `DropdownImpl` 的内置默认样式                                         |
| SummaryPart        | MiuixStylePartKey | 摘要文本与子菜单箭头的子部位键（`MiuixStylePartKey("DropdownItem.Summary")`）      |
| IndicatorPart      | MiuixStylePartKey | 右侧选中勾选图标的子部位键（`MiuixStylePartKey("DropdownItem.Indicator")`）        |

> `DropdownDefaults.dropdownColors()`、`DropdownDefaults.dialogDropdownColors()` 与 `DropdownColors` 均已标为 `@Deprecated`，请改用 `MiuixStyle`。

### PopupPositionProvider.Align

| 值          | 说明                         |
| ----------- | ---------------------------- |
| Start       | 将弹窗对齐到锚点的起始端     |
| End         | 将弹窗对齐到锚点的结束端     |
| TopStart    | 将弹窗对齐到锚点的顶部起始端 |
| TopEnd      | 将弹窗对齐到锚点的顶部结束端 |
| BottomStart | 将弹窗对齐到锚点的底部起始端 |
| BottomEnd   | 将弹窗对齐到锚点的底部结束端 |
