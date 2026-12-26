---
title: OverlayDialog
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 中使用以提供 `MiuixPopupHost`
  - 未在 `Scaffold` 中使用将导致弹出内容无法渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayDialog

`OverlayDialog` 是 Miuix 中的对话框组件，用于显示重要信息、收集用户输入或确认用户操作。对话框会在当前界面上层显示，并支持自定义样式和内容布局。

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=overlayDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 使用前提
此组件依赖 `Scaffold` 提供的 `MiuixPopupHost` 以显示弹出内容。必须在 `Scaffold` 中使用，否则弹出内容无法正常渲染。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

OverlayDialog 组件提供了基础的对话框功能：

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示对话框",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "对话框标题",
        summary = "这是一个基本的对话框示例，可以包含各种内容。",
        show = showDialog,
        onDismissRequest = { showDialog = false } // 关闭对话框
    ) {
        TextButton(
            text = "确定",
            onClick = { showDialog = false }, // 关闭对话框
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

## 属性

::: tip 样式系统
`OverlayDialog` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`DialogDefaults.DefaultStyle` → `MiuixTheme.styles.dialog` → `style`）。根作用域中的 `background`、`cornerRadius`、`border` 与 `contentPadding` 控制对话框面板，`DialogDefaults.TitlePart` 与 `DialogDefaults.SummaryPart` 分别控制标题与摘要文字。`DialogDefaults.DefaultStyle` 保留圆角未指定，以维持按形态自适应的默认圆角（大屏居中为 `DialogDefaults.CornerRadius`，底部贴边由屏幕圆角推导并限制在 `32.dp..48.dp`），如需固定圆角可在主题或 `style` 中覆盖。原有的 `titleColor`、`summaryColor`、`backgroundColor`、`insideMargin` 与 `cornerRadius` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### OverlayDialog 属性

| 属性名                     | 类型                                            | 说明                                                                                                     | 默认值                               | 是否必须 |
| -------------------------- | ----------------------------------------------- | -------------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| show                       | Boolean                                         | 是否显示对话框                                                                                           | -                                    | 是       |
| modifier                   | Modifier                                        | 应用于对话框的修饰符                                                                                     | Modifier                             | 否       |
| title                      | String?                                         | 对话框的标题                                                                                             | null                                 | 否       |
| summary                    | String?                                         | 对话框的摘要说明                                                                                         | null                                 | 否       |
| enableWindowDim            | Boolean                                         | 是否启用遮罩层                                                                                           | true                                 | 否       |
| onDismissRequest           | (() -> Unit)?                                   | 当用户请求关闭（点击遮罩层或返回手势）时触发                                                             | null                                 | 否       |
| onDismissFinished          | (() -> Unit)?                                   | 关闭动画完成后调用；若关闭过程被中途取消（例如 `show` 被设回 true），则不会触发                           | null                                 | 否       |
| outsideMargin              | DpSize                                          | 对话框外部边距                                                                                           | DialogDefaults.outsideMargin         | 否       |
| defaultWindowInsetsPadding | Boolean                                         | 是否应用默认窗口插入内边距                                                                               | true                                 | 否       |
| renderInRootScaffold       | Boolean                                         | 是否在根（最外层）Scaffold 中渲染对话框。为 true 时，对话框覆盖全屏。为 false 时，在当前 Scaffold 的范围内渲染 | true                                 | 否       |
| maxWidth                   | Dp                                              | 对话框最大宽度                                                                                           | DialogDefaults.MaxWidth              | 否       |
| largeScreen                | Boolean?                                        | 覆盖大屏呈现样式（居中缩放淡入而非底部滑入）。为 null 时根据窗口尺寸自动检测                             | null                                 | 否       |
| dimColor                   | Color                                           | 应用显隐动画和预测返回进度之前的遮罩颜色                                                                 | MiuixTheme.colorScheme.windowDimming | 否       |
| motion                     | DialogMotion                                    | 进入和退出动效，见 DialogMotion                                                                          | DialogMotion.Default                 | 否       |
| surface                    | (@Composable DialogSurfaceScope.() -> Modifier)? | 在内容内边距之前替换默认背景及裁剪                                                                       | null                                 | 否       |
| style                      | MiuixStyle                                      | 覆盖在 `DialogDefaults.DefaultStyle` 与 `MiuixTheme.styles.dialog` 之上的样式定义                        | MiuixStyle                           | 否       |
| content                    | @Composable () -> Unit                          | 对话框的内容                                                                                             | -                                    | 是       |

### DialogDefaults

#### 属性

| 属性名        | 类型              | 说明                                                                   |
| ------------- | ----------------- | ---------------------------------------------------------------------- |
| DefaultStyle  | MiuixStyle        | 对话框内置默认样式，包含 `TitlePart` 与 `SummaryPart`（保持圆角自适应） |
| TitlePart     | MiuixStylePartKey | 标题文字的子部位键（`MiuixStylePartKey("Dialog.Title")`）              |
| SummaryPart   | MiuixStylePartKey | 摘要文字的子部位键（`MiuixStylePartKey("Dialog.Summary")`）            |
| MaxWidth      | Dp                | 对话框默认最大宽度（`420.dp`）                                         |
| CornerRadius  | Dp                | 居中（大屏）样式的默认圆角（`32.dp`）                                  |
| outsideMargin | DpSize            | 对话框外部默认边距（`DpSize(12.dp, 12.dp)`）                           |
| insideMargin  | DpSize            | 对话框内部默认边距（`DpSize(24.dp, 24.dp)`）                           |

#### 函数（已弃用）

| 函数名            | 返回类型 | 说明                                                                             |
| ----------------- | -------- | -------------------------------------------------------------------------------- |
| titleColor()      | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 与 `DialogDefaults.TitlePart`  |
| summaryColor()    | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 与 `DialogDefaults.SummaryPart` |
| backgroundColor() | Color    | **已弃用。** 请改用 `DialogDefaults.DefaultStyle` 搭配 `style = ...`             |

### DialogMotion

对话框显隐动效预设，同时覆盖底部贴边和居中（大屏）两种样式。

| 预设    | 说明 |
| ------- | ---- |
| Default | 标准系统对话框动效 |
| Glass   | 玻璃对话框动效，`GlassDialog` 使用此预设 |

## 进阶用法

### 自定义表面

可选的 `surface` 插槽替换对话框背景和裁剪，布局、动画、系统插入内边距及关闭行为仍由宿主负责。只有 `surface` 为 null 时才应用默认 `style` 背景和裁剪。插槽接收 `DialogSurfaceScope`：

| 属性 | 类型 | 说明 |
| --- | --- | --- |
| cornerRadius | Dp | 已解析的圆角，包含显式覆盖及随屏幕变化的默认值 |
| scrimColor | State&lt;Color&gt; | 当前动画中的遮罩颜色；关闭窗口遮罩时为透明 |
| scale | State&lt;Float&gt; | 显隐和预测返回的组合缩放，用于保持背景采样与屏幕对齐 |

动画状态应在绘制阶段读取，使自定义绘制跟随宿主当前的动画状态。

### 自定义样式对话框

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示自定义样式对话框",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "自定义样式",
        summary = "这个对话框使用了自定义颜色和边距",
        show = showDialog,
        onDismissRequest = { showDialog = false }, // 关闭对话框
        outsideMargin = DpSize(20.dp, 20.dp),
        style = MiuixStyle {
            background(Color(0xFFF5F5F5))
            contentPadding(30.dp)
            part(DialogDefaults.TitlePart) {
                contentColor(Color.Blue)
            }
            part(DialogDefaults.SummaryPart) {
                contentColor(Color.Gray)
            }
        }
    ) {
        Text(
            text = "自定义内容区域",
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        TextButton(
            text = "关闭",
            onClick = { showDialog = false }, // 关闭对话框
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### 创建确认对话框

```kotlin
var showConfirmDialog by remember { mutableStateOf(false) }
var result by remember { mutableStateOf("") }

Scaffold {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(
            text = "显示确认对话框",
            onClick = { showConfirmDialog = true }
        )
        
        Text("结果: $result")
    }
    
    OverlayDialog(
        title = "确认操作",
        summary = "此操作不可撤销，是否继续？",
        show = showConfirmDialog,
        onDismissRequest = { showConfirmDialog = false } // 关闭对话框
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "取消",
                onClick = { 
                    result = "用户取消了操作"
                    showConfirmDialog = false // 关闭对话框
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "确认",
                onClick = { 
                    result = "用户确认了操作"
                    showConfirmDialog = false // 关闭对话框
                },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle // 使用主题颜色
            )
        }
    }
}
```

### 带有输入框的对话框

```kotlin
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState

var showDialog by remember { mutableStateOf(false) }
val textFieldState = rememberTextFieldState()

Scaffold {
    TextButton(
        text = "显示输入对话框",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "请输入内容",
        show = showDialog,
        onDismissRequest = { showDialog = false } // 关闭对话框
    ) {
        TextField(
            state = textFieldState,
            modifier = Modifier.padding(bottom = 16.dp),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "取消",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "确认",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle // 使用主题颜色
            )
        }
    }
}
```

### 带有表单的对话框

```kotlin
var showDialog by remember { mutableStateOf(false) }
var dropdownSelectedOption by remember { mutableStateOf(0) }
var switchState by remember { mutableStateOf(false) }
val dropdownOptions = listOf("选项 1", "选项 2")

Scaffold {
    TextButton(
        text = "显示表单对话框",
        onClick = { showDialog = true }
    )

    OverlayDialog(
        title = "表单对话框",
        show = showDialog,
        onDismissRequest = { showDialog = false } // 关闭对话框
    ) {
        Card(
            style = MiuixStyle {
                background(colors.secondaryContainer)
            },
        ) {
            OverlayDropdownPreference(
                title = "下拉选择",
                items = dropdownOptions,
                selectedIndex = dropdownSelectedOption,
                onSelectedIndexChange = { dropdownSelectedOption = it }
            )
            
            SwitchPreference(
                title = "开关选项",
                checked = switchState,
                onCheckedChange = { switchState = it }
            )
        }
        
        Spacer(Modifier.height(12.dp))
        
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "取消",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "确认",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle // 使用主题颜色
            )
        }
    }
}
```

### 带有颜色选择器的对话框

```kotlin
var showColorDialog by remember { mutableStateOf(false) }
var selectedColor by remember { mutableStateOf(Color.Red) }

Scaffold {
    TextButton(
        text = "选择颜色",
        onClick = { showColorDialog = true }
    )
    
    OverlayDialog(
        title = "选择颜色",
        show = showColorDialog,
        onDismissRequest = { showColorDialog = false } // 关闭对话框
    ) {
        Column {
            ColorPicker(
                initialColor = selectedColor,
                onColorChanged = { selectedColor = it }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "取消",
                    onClick = { showColorDialog = false } // 关闭对话框
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "确认",
                    style = ButtonDefaults.PrimaryStyle, // 使用主题颜色
                    onClick = {
                        showColorDialog = false // 关闭对话框
                        // 处理确认逻辑
                    }
                )
            }
        }
    }
}
```
