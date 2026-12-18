---
title: OverlayBottomSheet
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 中使用以提供 `MiuixPopupHost`
  - 未在 `Scaffold` 中使用将导致弹出内容无法渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# OverlayBottomSheet

`OverlayBottomSheet` 是 Miuix 中的底部抽屉组件，从屏幕底部滑入显示。持拖拽手势关闭和自定义样式。

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=overlayBottomSheet" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 使用前提
此组件依赖 `Scaffold` 提供的 `MiuixPopupHost` 以显示弹出内容。必须在 `Scaffold` 中使用，否则弹出内容无法正常渲染。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

OverlayBottomSheet 组件提供了基础的底部抽屉功能:

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "底部抽屉标题",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text(text = "这是底部抽屉的内容")
    }
}
```

## 属性

::: tip 样式系统
`OverlayBottomSheet` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`BottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.bottomSheet` → `style`）。根作用域中的 `background`、`cornerRadius`、`border` 与 `contentPadding` 控制抽屉面板，`BottomSheetDefaults.TitlePart` 与 `BottomSheetDefaults.DragHandlePart` 分别控制标题文字与顶部拖拽指示器。原有的 `backgroundColor`、`cornerRadius`、`insideMargin` 与 `dragHandleColor` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### OverlayBottomSheet 属性

| 属性名                     | 类型                                                  | 说明                                                                                                     | 默认值                               | 是否必须 |
| -------------------------- | ----------------------------------------------------- | -------------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| show                       | Boolean                                               | 是否显示底部抽屉                                                                                         | -                                    | 是       |
| modifier                   | Modifier                                              | 应用于底部抽屉的修饰符                                                                                   | Modifier                             | 否       |
| title                      | String?                                               | 可选标题。`title`、`startAction`、`endAction` 任一非 `null`（包括 `title = ""`），标题栏就占位。拖拽手柄不受影响。 | null                                 | 否       |
| startAction                | @Composable (() -> Unit)?                             | 可选的左侧操作按钮（例如关闭按钮）                                                                       | null                                 | 否       |
| endAction                  | @Composable (() -> Unit)?                             | 可选的右侧操作按钮（例如提交按钮）                                                                       | null                                 | 否       |
| enableWindowDim            | Boolean                                               | 是否启用遮罩层                                                                                           | true                                 | 否       |
| sheetMaxWidth              | Dp                                                    | 底部抽屉的最大宽度                                                                                       | BottomSheetDefaults.maxWidth         | 否       |
| onDismissRequest           | (() -> Unit)?                                         | 当用户请求关闭（点击遮罩层或返回手势）时触发                                                             | null                                 | 否       |
| onDismissFinished          | (() -> Unit)?                                         | 关闭动画完成后调用；若关闭过程被中途取消（例如 `show` 被设回 true），则不会触发                           | null                                 | 否       |
| outsideMargin              | DpSize                                                | 底部抽屉外部边距                                                                                         | BottomSheetDefaults.outsideMargin    | 否       |
| defaultWindowInsetsPadding | Boolean                                               | 是否应用默认窗口插入内边距                                                                               | true                                 | 否       |
| allowDismiss               | Boolean                                               | 是否允许通过拖拽或返回手势关闭抽屉                                                                       | true                                 | 否       |
| enableNestedScroll         | Boolean                                               | 是否允许内容嵌套滚动                                                                                     | true                                 | 否       |
| renderInRootScaffold       | Boolean                                               | 是否在根（最外层）Scaffold 中渲染底部抽屉。为 true 时，覆盖全屏。为 false 时，在当前 Scaffold 的范围内渲染 | true                                 | 否       |
| dimColor                   | Color                                                 | 应用显隐与拖动进度前的遮罩颜色                                                                           | MiuixTheme.colorScheme.windowDimming | 否       |
| motion                     | SheetMotion                                           | 进入、退出及拖动回弹动效，见 SheetMotion                                                                 | SheetMotion.Default                  | 否       |
| surface                    | (@Composable BottomSheetSurfaceScope.() -> Modifier)? | 替换背景与裁剪，同时用于上拉回弹时的底部延伸区域                                                         | null                                 | 否       |
| style                      | MiuixStyle                                            | 覆盖在 `BottomSheetDefaults.DefaultStyle` 与 `MiuixTheme.styles.bottomSheet` 之上的样式定义              | MiuixStyle                           | 否       |
| content                    | @Composable () -> Unit                                | 底部抽屉的内容                                                                                           | -                                    | 是       |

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

| 函数名            | 返回类型 | 说明                                                                                      |
| ----------------- | -------- | ----------------------------------------------------------------------------------------- |
| backgroundColor() | Color    | **已弃用。** 请改用 `BottomSheetDefaults.DefaultStyle` 搭配 `style = ...`                 |
| dragHandleColor() | Color    | **已弃用。** 请改用 `BottomSheetDefaults.DefaultStyle` 与 `BottomSheetDefaults.DragHandlePart` |

### SheetMotion

底部抽屉显隐及拖动回弹的动效预设。

| 预设    | 说明 |
| ------- | ---- |
| Default | 标准系统底部抽屉动效 |
| Glass   | 玻璃底部抽屉动效，`GlassBottomSheet` 使用此预设 |

## 进阶用法

### 自定义表面

可选的 `surface` 插槽替换默认 `style` 背景和裁剪，同时保留拖动条、内容布局、系统插入内边距、滑入动画、嵌套滚动和关闭行为。接收者为 `BottomSheetSurfaceScope`：

| 属性 | 类型 | 说明 |
| --- | --- | --- |
| `cornerRadius` | Dp | 已解析的顶部圆角，底部保持直角 |
| `scrimColor` | State&lt;Color&gt; | 动画中的遮罩颜色；关闭窗口遮罩时为透明 |
| `isOverscroll` | Boolean | 上拉回弹时补出的底部区域为 true，此时圆角为零 |

动画状态应在绘制阶段读取。自定义表面可能分别用于 sheet 主体和回弹延伸区域，后者应关闭边缘描边。

### 自定义样式底部抽屉

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示自定义样式底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "自定义样式",
        outsideMargin = DpSize(16.dp, 0.dp),
        style = MiuixStyle {
            background(colors.surfaceVariant)
            contentPadding(start = 32.dp, top = 0.dp, end = 32.dp, bottom = 16.dp)
            part(BottomSheetDefaults.DragHandlePart) {
                contentColor(colors.primary)
            }
        },
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column {
            Text("自定义样式的底部抽屉")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "关闭",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

### 带列表内容的底部抽屉

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }
var selectedItem by remember { mutableStateOf("") }

Scaffold {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(
            text = "显示选择列表",
            onClick = { showBottomSheet = true }
        )
        
        Text("已选择: $selectedItem")
    }

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "选择项目",
        onDismissRequest = { showBottomSheet = false }
    ) {
        LazyColumn {
            items(20) { index ->
                Text(
                    text = "项目 ${index + 1}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedItem = "项目 ${index + 1}"
                            showBottomSheet = false
                        }
                        .padding(vertical = 12.dp)
                )
            }
        }
    }
}
```

### 不使用遮罩层

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示无遮罩底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "无遮罩层",
        enableWindowDim = false,
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text("这个底部抽屉没有背景遮罩层")
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            text = "关闭",
            onClick = { showBottomSheet = false },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### 带操作按钮的底部抽屉

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示带操作按钮的底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "操作面板",
        startAction = {
            TextButton(
                text = "取消",
                onClick = { showBottomSheet = false }
            )
        },
        endAction = {
            TextButton(
                text = "确认",
                onClick = { 
                    // 处理确认操作
                    showBottomSheet = false 
                },
                style = ButtonDefaults.PrimaryStyle
            )
        },
        onDismissRequest = { showBottomSheet = false }
    ) {
        Text("带有自定义标题栏操作按钮的内容")
        Spacer(modifier = Modifier.height(16.dp))
        Text("左右两侧的操作按钮显示在标题栏中")
    }
}
```

### 带表单的底部抽屉

```kotlin
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState

var showBottomSheet by remember { mutableStateOf(false) }
val textFieldState = rememberTextFieldState()
var switchState by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示表单底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "设置表单",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Card(
            style = MiuixStyle {
                background(colors.secondaryContainer)
            },
        ) {
            TextField(
                state = textFieldState,
                modifier = Modifier.padding(vertical = 12.dp),
                label = "输入内容",
                lineLimits = TextFieldLineLimits.SingleLine,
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
                onClick = { showBottomSheet = false },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = "确认",
                onClick = { showBottomSheet = false },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```

### 自适应内容高度

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示自适应高度底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "自适应高度",
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text("高度会自动适应内容")
            Spacer(modifier = Modifier.height(16.dp))
            Text("可以添加任意多的内容")
            Spacer(modifier = Modifier.height(16.dp))
            Text("但不会覆盖到状态栏区域")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "关闭",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

### 禁止关闭的底部抽屉

```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

Scaffold {
    TextButton(
        text = "显示禁止关闭的底部抽屉",
        onClick = { showBottomSheet = true }
    )

    OverlayBottomSheet(
        show = showBottomSheet,
        title = "禁止关闭",
        allowDismiss = false,
        onDismissRequest = { showBottomSheet = false }
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text("这个底部抽屉无法通过拖拽或返回手势关闭")
            Spacer(modifier = Modifier.height(16.dp))
            Text("您必须通过下面的按钮显式关闭它")
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                text = "关闭",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```
