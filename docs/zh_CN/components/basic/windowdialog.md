---
title: WindowDialog
requiresScaffoldHost: false
prerequisites:
  - 可以在任何地方使用，不需要 `Scaffold` 或 `MiuixPopupHost`
  - 在窗口层级渲染
hostComponent: None
popupHost: None
---

# WindowDialog

`WindowDialog` 是一个窗口级对话框组件。它基于平台 `Dialog` 渲染，无需依赖 `Scaffold` 或 `MiuixPopupHost`。支持大屏优化动效、系统返回手势关闭，以及在内容内部通过组合局部触发关闭。

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=windowDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip 提示
该组件不依赖 `Scaffold`，可在任意 Composable 作用域中使用。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.window.WindowDialog
```

## 基本用法

```kotlin
var showDialog by remember { mutableStateOf(false) }

TextButton(
    text = "打开",
    onClick = { showDialog = true }
)

WindowDialog(
    title = "WindowDialog",
    summary = "一个基础的窗口级对话框示例",
    show = showDialog,
    onDismissRequest = { showDialog = false }
) {
    val dismiss = LocalDismissState.current
    TextButton(
        text = "确认",
        onClick = { dismiss?.invoke() },
        modifier = Modifier.fillMaxWidth()
    )
}
```

## 属性

::: tip 样式系统
`WindowDialog` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`DialogDefaults.DefaultStyle` → `MiuixTheme.styles.dialog` → `style`）。根作用域中的 `background`、`cornerRadius`、`border` 与 `contentPadding` 控制对话框面板，`DialogDefaults.TitlePart` 与 `DialogDefaults.SummaryPart` 分别控制标题与摘要文字。`DialogDefaults.DefaultStyle` 保留圆角未指定，以维持按形态自适应的默认圆角（大屏居中为 `DialogDefaults.CornerRadius`，底部贴边由屏幕圆角推导并限制在 `32.dp..48.dp`），如需固定圆角可在主题或 `style` 中覆盖。原有的 `titleColor`、`summaryColor`、`backgroundColor`、`insideMargin` 与 `cornerRadius` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### WindowDialog 属性

| 属性名                     | 类型                   | 说明                                                                                              | 默认值                       | 是否必须 |
| -------------------------- | ---------------------- | ------------------------------------------------------------------------------------------------- | ---------------------------- | -------- |
| show                       | Boolean                | 是否显示对话框                                                                                    | -                            | 是       |
| modifier                   | Modifier               | 根内容修饰符                                                                                      | Modifier                     | 否       |
| title                      | String?                | 对话框标题                                                                                        | null                         | 否       |
| summary                    | String?                | 对话框摘要                                                                                        | null                         | 否       |
| enableWindowDim            | Boolean                | 是否启用遮罩层                                                                                    | true                         | 否       |
| onDismissRequest           | (() -> Unit)?          | 当用户请求关闭（点击遮罩层或返回手势）时触发                                                      | null                         | 否       |
| onDismissFinished          | (() -> Unit)?          | 关闭动画完成后调用；若关闭过程被中途取消（例如 `show` 被设回 true），则不会触发                   | null                         | 否       |
| outsideMargin              | DpSize                 | 相对窗口边缘的外部边距                                                                            | DialogDefaults.outsideMargin | 否       |
| defaultWindowInsetsPadding | Boolean                | 是否应用默认窗口插入内边距（输入法/导航/标题）                                                    | true                         | 否       |
| maxWidth                   | Dp                     | 对话框最大宽度                                                                                    | DialogDefaults.MaxWidth      | 否       |
| largeScreen                | Boolean?               | 覆盖大屏呈现样式（居中缩放淡入而非底部滑入）。为 null 时根据窗口尺寸自动检测                      | null                         | 否       |
| motion                     | DialogMotion           | 进入和退出动效，见 DialogMotion                                                                   | DialogMotion.Default         | 否       |
| style                      | MiuixStyle             | 覆盖在 `DialogDefaults.DefaultStyle` 与 `MiuixTheme.styles.dialog` 之上的样式定义                 | MiuixStyle                   | 否       |
| content                    | @Composable () -> Unit | 对话框内容                                                                                        | -                            | 是       |

### DialogDefaults

#### 属性

| 属性名        | 类型              | 说明                                                                    |
| ------------- | ----------------- | ----------------------------------------------------------------------- |
| DefaultStyle  | MiuixStyle        | 对话框内置默认样式，包含 `TitlePart` 与 `SummaryPart`（保持圆角自适应） |
| TitlePart     | MiuixStylePartKey | 标题文字的子部位键（`MiuixStylePartKey("Dialog.Title")`）               |
| SummaryPart   | MiuixStylePartKey | 摘要文字的子部位键（`MiuixStylePartKey("Dialog.Summary")`）             |
| MaxWidth      | Dp                | 对话框默认最大宽度（`420.dp`）                                          |
| CornerRadius  | Dp                | 居中（大屏）样式的默认圆角（`32.dp`）                                   |
| outsideMargin | DpSize            | 对话框外部默认边距（`DpSize(12.dp, 12.dp)`）                            |
| insideMargin  | DpSize            | 对话框内部默认边距（`DpSize(24.dp, 24.dp)`）                            |

#### 函数（已弃用）

| 函数名            | 返回类型 | 说明                                                                              |
| ----------------- | -------- | --------------------------------------------------------------------------------- |
| titleColor()      | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 与 `DialogDefaults.TitlePart`   |
| summaryColor()    | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 与 `DialogDefaults.SummaryPart` |
| backgroundColor() | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 搭配 `style = ...`              |

### DialogMotion

对话框显隐动效预设，同时覆盖底部贴边和居中（大屏）两种样式。

| 预设    | 说明 |
| ------- | ---- |
| Default | 标准系统对话框动效 |
| Glass   | 玻璃对话框动效，`GlassDialog` 使用此预设 |

### LocalDismissState

提供一个 `(() -> Unit)?` 函数，用于从内容内部关闭当前弹窗。这是所有弹出组件提供的统一关闭状态。

```kotlin
val dismiss = LocalDismissState.current
TextButton(
    text = "关闭",
    onClick = { dismiss?.invoke() }
)
```
