---
title: WindowBottomSheet
requiresScaffoldHost: false
prerequisites:
  - 可以在任何地方使用，不需要 `Scaffold` 或 `MiuixPopupHost`
  - 在窗口层级渲染
hostComponent: None
popupHost: None
---

# WindowBottomSheet

`WindowBottomSheet` 是窗口级的底部抽屉组件。它使用平台 `Dialog` 渲染，不依赖 `Scaffold` 或 `MiuixPopupHost`。支持大屏优化的动效、系统返回手势关闭，以及在内容内部通过组合局部请求关闭。

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=windowBottomSheet" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip 提示
该组件不依赖 `Scaffold`，可在任意 Composable 作用域中使用。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.window.WindowBottomSheet
```

## 基本用法

`WindowBottomSheet` 组件提供了基础的底部抽屉功能：

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

// 可以在任何地方使用
TextButton(
    text = "显示 Window 底部抽屉",
    onClick = { showBottomSheet = true }
)

WindowBottomSheet(
    show = showBottomSheet,
    title = "Window 底部抽屉标题",
    onDismissRequest = { showBottomSheet = false }
) {
    val dismiss = LocalDismissState.current
    Text(text = "这是 Window 底部抽屉的内容")
    TextButton(
        text = "关闭",
        onClick = { dismiss?.invoke() }
    )
}
```

## 属性

::: tip 样式系统
`WindowBottomSheet` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`BottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.bottomSheet` → `style`）。根作用域中的 `background`、`cornerRadius`、`border` 与 `contentPadding` 控制抽屉面板，`BottomSheetDefaults.TitlePart` 与 `BottomSheetDefaults.DragHandlePart` 分别控制标题文字与顶部拖拽指示器。原有的 `backgroundColor`、`cornerRadius`、`insideMargin` 与 `dragHandleColor` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### WindowBottomSheet 属性

| 属性名                     | 类型                      | 说明                                                                                                              | 默认值                            | 是否必须 |
| -------------------------- | ------------------------- | ----------------------------------------------------------------------------------------------------------------- | --------------------------------- | -------- |
| show                       | Boolean                   | 是否显示底部抽屉                                                                                                  | -                                 | 是       |
| modifier                   | Modifier                  | 应用于底部抽屉的修饰符                                                                                            | Modifier                          | 否       |
| title                      | String?                   | 可选标题。`title`、`startAction`、`endAction` 任一非 `null`（包括 `title = ""`），标题栏就占位。拖拽手柄不受影响。 | null                              | 否       |
| startAction                | @Composable (() -> Unit)? | 可选的左侧操作按钮（例如关闭按钮）                                                                                | null                              | 否       |
| endAction                  | @Composable (() -> Unit)? | 可选的右侧操作按钮（例如提交按钮）                                                                                | null                              | 否       |
| enableWindowDim            | Boolean                   | 是否启用遮罩层                                                                                                    | true                              | 否       |
| sheetMaxWidth              | Dp                        | 底部抽屉的最大宽度                                                                                                | BottomSheetDefaults.maxWidth      | 否       |
| onDismissRequest           | (() -> Unit)?             | 当用户请求关闭（点击遮罩层或返回手势）时触发                                                                      | null                              | 否       |
| onDismissFinished          | (() -> Unit)?             | 关闭动画完成后调用；若关闭过程被中途取消（例如 `show` 被设回 true），则不会触发                                   | null                              | 否       |
| outsideMargin              | DpSize                    | 底部抽屉外部边距                                                                                                  | BottomSheetDefaults.outsideMargin | 否       |
| defaultWindowInsetsPadding | Boolean                   | 是否应用默认窗口插入内边距                                                                                        | true                              | 否       |
| allowDismiss               | Boolean                   | 是否允许通过拖拽或返回手势关闭抽屉                                                                                | true                              | 否       |
| enableNestedScroll         | Boolean                   | 是否允许内容嵌套滚动                                                                                              | true                              | 否       |
| motion                     | SheetMotion               | 进入、退出及拖动回弹动效，见 SheetMotion                                                                          | SheetMotion.Default               | 否       |
| style                      | MiuixStyle                | 覆盖在 `BottomSheetDefaults.DefaultStyle` 与 `MiuixTheme.styles.bottomSheet` 之上的样式定义                       | MiuixStyle                        | 否       |
| content                    | @Composable () -> Unit    | 底部抽屉的内容                                                                                                    | -                                 | 是       |

### BottomSheetDefaults

#### BottomSheetDefaults 属性

| 属性名         | 类型              | 说明                                                                                         |
| -------------- | ----------------- | -------------------------------------------------------------------------------------------- |
| DefaultStyle   | MiuixStyle        | 底部抽屉的内置默认样式，包含 `TitlePart` 与 `DragHandlePart`                                 |
| TitlePart      | MiuixStylePartKey | 标题文字的子部位键（`MiuixStylePartKey("BottomSheet.Title")`）                               |
| DragHandlePart | MiuixStylePartKey | 顶部拖拽指示器的子部位键（`MiuixStylePartKey("BottomSheet.DragHandle")`，使用 `contentColor`） |
| cornerRadius   | Dp                | 默认圆角半径 (28.dp)                                                                         |
| maxWidth       | Dp                | 默认最大宽度 (640.dp)                                                                        |
| outsideMargin  | DpSize            | 底部抽屉外部默认边距                                                                         |
| insideMargin   | DpSize            | 底部抽屉内部默认边距                                                                         |

#### BottomSheetDefaults 函数（已弃用）

| 函数名            | 返回类型 | 说明                                                                                           |
| ----------------- | -------- | ---------------------------------------------------------------------------------------------- |
| backgroundColor() | Color    | **已弃用。** 请改用 `BottomSheetDefaults.DefaultStyle` 搭配 `style = ...`                      |
| dragHandleColor() | Color    | **已弃用。** 请改用 `BottomSheetDefaults.DefaultStyle` 与 `BottomSheetDefaults.DragHandlePart` |

### SheetMotion

底部抽屉显隐及拖动回弹的动效预设。

| 预设    | 说明 |
| ------- | ---- |
| Default | 标准系统底部抽屉动效 |
| Glass   | 玻璃底部抽屉动效，`GlassBottomSheet` 使用此预设 |

## 进阶用法

### 从内容中关闭

您可以使用 `LocalDismissState` 从其内容中关闭底部抽屉：

```kotlin
WindowBottomSheet(
    show = showBottomSheet,
    title = "关闭示例",
    onDismissRequest = { showBottomSheet = false }
) {
    val dismiss = LocalDismissState.current
    
    Button(
        onClick = { dismiss?.invoke() }
    ) {
        Text("关闭底部抽屉")
    }
}
```
