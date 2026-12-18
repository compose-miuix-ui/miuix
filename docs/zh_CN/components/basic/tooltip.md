#! /usr/bin/env markdown

# Tooltip

`Tooltip` 是 Miuix 中用于简短描述锚点元素的组件。参照 Material 3，统一由 `TooltipBox` 将 tooltip 锚定到内容上；你在它的 `tooltip` 槽里填入 `PlainTooltip`（反色表面短标签）或 `RichTooltip`（带可选标题与操作的 surfaceContainer 卡片）。tooltip 在悬停（光标）或长按（触摸）时显示，也可通过 `TooltipState` 以编程方式显示。

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=tooltip" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.PlainTooltip
import top.yukonga.miuix.kmp.basic.RichTooltip
import top.yukonga.miuix.kmp.basic.TooltipState
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.basic.TooltipDefaults
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

为纯图标控件加标签，最快的方式是 `TooltipBox` 的 `text` 便捷重载：

```kotlin
TooltipBox(text = "搜索") {
    IconButton(onClick = { /* ... */ }) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
            contentDescription = "搜索",
        )
    }
}
```

## TooltipBox

`TooltipBox` 将 tooltip 锚定到 `content`。它的 `tooltip` 槽是一个 `TooltipScope` lambda，用 `PlainTooltip` 或 `RichTooltip` 填充。

```kotlin
@Composable
fun TooltipBox(
    positionProvider: PopupPositionProvider,
    tooltip: @Composable TooltipScope.() -> Unit,
    state: TooltipState,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    enableUserInput: Boolean = true,
    content: @Composable () -> Unit,
)
```

| 参数名           | 类型                                | 说明                                                       | 默认值   | 是否必须 |
| ---------------- | ----------------------------------- | ---------------------------------------------------------- | -------- | -------- |
| positionProvider | PopupPositionProvider               | 定位 tooltip，见 `TooltipDefaults.rememberTooltipPositionProvider` | -  | 是       |
| tooltip          | @Composable TooltipScope.() -> Unit | tooltip 内容（`PlainTooltip` / `RichTooltip`）            | -        | 是       |
| state            | TooltipState                        | 控制显隐的状态                                            | -        | 是       |
| modifier         | Modifier                            | 应用于锚点包裹层的修饰符                                  | Modifier | 否       |
| focusable        | Boolean                             | tooltip 是否 focusable（可交互的 rich tooltip 需为 true） | false    | 否       |
| enableUserInput  | Boolean                             | 悬停 / 长按锚点是否显示 tooltip                          | true     | 否       |
| content          | @Composable () -> Unit              | 锚点内容                                                  | -        | 是       |

```kotlin
TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
    tooltip = { PlainTooltip { Text("添加到收藏") } },
    state = rememberTooltipState(),
) {
    IconButton(onClick = { /* ... */ }) {
        Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok), contentDescription = "添加到收藏")
    }
}
```

## PlainTooltip

`PlainTooltip` 是渲染在 Miuix 反色表面上的短标签、不可交互。它是 `TooltipScope` 扩展，用于 `TooltipBox` 的 `tooltip` 槽内。

::: tip 样式系统
`PlainTooltip` 与 `RichTooltip` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`TooltipDefaults.PlainDefaultStyle` → `MiuixTheme.styles.plainTooltip` → `style`，以及 `TooltipDefaults.RichDefaultStyle` → `MiuixTheme.styles.richTooltip` → `style`）。原有的 `cornerRadius`、`containerColor`、`contentColor`、`colors` 与 `insideMargin` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

```kotlin
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

| 参数名     | 类型                   | 说明                                                                                                 | 默认值                               | 是否必须 |
| ---------- | ---------------------- | ---------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| modifier   | Modifier               | 应用于 tooltip 的修饰符                                                                              | Modifier                             | 否       |
| caretShape | Shape?                 | 非空时绘制指向锚点的箭头（`TooltipDefaults.caretShape()`）                                            | null                                 | 否       |
| maxWidth   | Dp                     | tooltip 的最大宽度                                                                                   | TooltipDefaults.PlainTooltipMaxWidth | 否       |
| style      | MiuixStyle             | 覆盖在 `TooltipDefaults.PlainDefaultStyle` 与 `MiuixTheme.styles.plainTooltip` 之上的样式定义        | MiuixStyle                           | 否       |
| content    | @Composable () -> Unit | tooltip 内容，通常为简短的 `Text`                                                                    | -                                    | 是       |

默认情况下 plain tooltip 采用反色表面（浅色主题为深色气泡，深色主题为浅色气泡）。传入 `caretShape = TooltipDefaults.caretShape()` 可绘制指向锚点的箭头；默认无箭头。

## RichTooltip

`RichTooltip` 是带可选标题与操作的持久、可交互卡片，渲染在普通 `surfaceContainer` 上。它是 `TooltipScope` 扩展。

```kotlin
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    text: @Composable () -> Unit,
)
```

| 参数名     | 类型                      | 说明                                                                                               | 默认值                              | 是否必须 |
| ---------- | ------------------------- | -------------------------------------------------------------------------------------------------- | ----------------------------------- | -------- |
| modifier   | Modifier                  | 应用于 tooltip 的修饰符                                                                            | Modifier                            | 否       |
| title      | (@Composable () -> Unit)? | 正文上方的可选标题（通过 `TooltipDefaults.TitlePart` 定制样式）                                    | null                                | 否       |
| action     | (@Composable () -> Unit)? | 正文下方的可选操作（通过 `TooltipDefaults.ActionPart` 定制样式）                                   | null                                | 否       |
| caretShape | Shape?                    | 非空时绘制指向锚点的箭头（`TooltipDefaults.caretShape()`）                                          | null                                | 否       |
| maxWidth   | Dp                        | tooltip 的最大宽度                                                                                 | TooltipDefaults.RichTooltipMaxWidth | 否       |
| style      | MiuixStyle                | 覆盖在 `TooltipDefaults.RichDefaultStyle` 与 `MiuixTheme.styles.richTooltip` 之上的样式定义        | MiuixStyle                          | 否       |
| text       | @Composable () -> Unit    | tooltip 正文内容（继承根作用域的 `contentColor`）                                                  | -                                   | 是       |

rich tooltip 可交互，因此需在 `TooltipBox` 上设 `focusable = true`（便捷的 `RichTooltipBox` 已替你设好），以便点外部关闭、操作可达。

```kotlin
val tooltipState = rememberTooltipState(isPersistent = true)
val scope = rememberCoroutineScope()

TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
    tooltip = {
        RichTooltip(
            title = { Text("新功能") },
            action = {
                TextButton(text = "知道了", onClick = { tooltipState.dismiss() })
            },
        ) {
            Text("Rich tooltip 支持标题、说明文字与一个操作。")
        }
    },
    state = tooltipState,
    focusable = true,
) {
    IconButton(onClick = { scope.launch { tooltipState.show() } }) {
        Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok), contentDescription = "新功能")
    }
}
```

## TooltipState

`TooltipState` 控制 tooltip 的显隐。全局 `MutatorMutex` 保证同一时刻只有一个 tooltip 可见。

```kotlin
@Stable
interface TooltipState {
    val transition: MutableTransitionState<Boolean>
    val isVisible: Boolean
    val isPersistent: Boolean
    suspend fun show(mutatePriority: MutatePriority = MutatePriority.Default)
    fun dismiss()
    fun onDispose()
}

@Composable
fun rememberTooltipState(
    initialIsVisible: Boolean = false,
    isPersistent: Boolean = false,
    mutatorMutex: MutatorMutex = BasicTooltipDefaults.GlobalMutatorMutex,
): TooltipState
```

| 参数名           | 类型         | 说明                                  | 默认值                                  | 是否必须 |
| ---------------- | ------------ | ------------------------------------- | --------------------------------------- | -------- |
| initialIsVisible | Boolean      | tooltip 是否初始可见                  | false                                   | 否       |
| isPersistent     | Boolean      | tooltip 是否一直显示直到被关闭        | false                                   | 否       |
| mutatorMutex     | MutatorMutex | 保证同一时刻只显示一个 tooltip 的互斥锁 | BasicTooltipDefaults.GlobalMutatorMutex | 否     |

当 `isPersistent` 为 false（plain tooltip）时，tooltip 在短暂超时后自动消失；为 true（rich tooltip）时，会一直显示直到 `dismiss()`、点外部或按返回键。`show()` 是 suspend 函数，需在协程中调用（例如 `scope.launch { state.show() }`）。

## TooltipDefaults

`TooltipDefaults` 提供定位 provider、默认样式、子部位键、caret 与尺寸常量。

### 定位 provider

```kotlin
@Composable
fun TooltipDefaults.rememberTooltipPositionProvider(
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    spacingBetweenTooltipAndAnchor: Dp = TooltipDefaults.SpacingBetweenTooltipAndAnchor,
): PopupPositionProvider
```

`TooltipAnchorPosition` 选择优先方位：`Above`、`Below`、`Left`、`Right`、`Start`、`End`。tooltip 在交叉轴上居中，空间不足时翻转到对侧。

### 样式与子部位

通过传入 `MiuixStyle` 定制 tooltip 外观（会依次叠加在 `TooltipDefaults.PlainDefaultStyle` / `TooltipDefaults.RichDefaultStyle` 与 `MiuixTheme.styles.plainTooltip` / `MiuixTheme.styles.richTooltip` 之上）：

```kotlin
// Plain tooltip
PlainTooltip(
    style = MiuixStyle {
        background(colors.primary)
        contentColor(colors.onPrimary)
        cornerRadius(10.dp)
    },
) {
    Text("自定义纯文本提示")
}

// Rich tooltip
RichTooltip(
    title = { Text("提示") },
    style = MiuixStyle {
        background(colors.surfaceContainer)
        contentColor(colors.onSurfaceContainerVariant)
        part(TooltipDefaults.TitlePart) {
            contentColor(colors.onSurfaceContainer)
        }
        part(TooltipDefaults.ActionPart) {
            contentColor(colors.primary)
        }
    },
) {
    Text("自定义富文本提示正文")
}
```

#### 已弃用的颜色 API

- `TooltipDefaults.plainTooltipContainerColor`、`TooltipDefaults.plainTooltipContentColor` — **已弃用。** 请改用 `TooltipDefaults.PlainDefaultStyle` 或直接读取 `MiuixTheme.colorScheme`。
- `TooltipDefaults.richTooltipColors(...)` 与 `RichTooltipColors` — **已弃用。** 请改用 `MiuixStyle` 搭配 `RichTooltip` / `RichTooltipBox`。

### Caret

```kotlin
fun TooltipDefaults.caretShape(): Shape
val TooltipDefaults.caretSize: DpSize // 16 x 8 dp
```

向 `PlainTooltip` / `RichTooltip` 传入 `caretShape = TooltipDefaults.caretShape()` 即可绘制指向锚点的箭头（针对 `Above` / `Below` 方位）。默认无箭头，与 Miuix 其余浮层保持一致。

### 常量

| 常量名                         | 类型              | 说明                                                       | 默认值                                             |
| ------------------------------ | ----------------- | ---------------------------------------------------------- | -------------------------------------------------- |
| PlainDefaultStyle              | MiuixStyle        | `PlainTooltip` 内置默认样式                                | `MiuixStyle { ... }`                               |
| RichDefaultStyle               | MiuixStyle        | `RichTooltip` 内置默认样式（含 `TitlePart` 与 `ActionPart`） | `MiuixStyle { ... }`                               |
| TitlePart                      | MiuixStylePartKey | `RichTooltip` 标题子部位键                                 | `MiuixStylePartKey("Tooltip.Title")`               |
| ActionPart                     | MiuixStylePartKey | `RichTooltip` 操作区子部位键                               | `MiuixStylePartKey("Tooltip.Action")`              |
| SpacingBetweenTooltipAndAnchor | Dp                | tooltip 与锚点之间的间距                                   | 8.dp                                               |
| PlainTooltipMaxWidth           | Dp                | plain tooltip 的最大宽度                                   | 200.dp                                             |
| PlainTooltipCornerRadius       | Dp                | plain tooltip 的圆角半径                                   | 12.dp                                              |
| PlainTooltipInsideMargin       | PaddingValues     | plain tooltip 的内边距                                     | PaddingValues(horizontal = 12.dp, vertical = 8.dp) |
| RichTooltipMaxWidth            | Dp                | rich tooltip 的最大宽度                                    | 320.dp                                             |
| RichTooltipCornerRadius        | Dp                | rich tooltip 的圆角半径                                    | 16.dp                                              |
| RichTooltipInsideMargin        | PaddingValues     | rich tooltip 的内边距                                      | PaddingValues(all = 16.dp)                         |
| RichTooltipActionCornerRadius  | Dp                | rich tooltip 操作按钮的圆角半径                            | 8.dp                                               |
| RichTooltipActionInsideMargin  | PaddingValues     | rich tooltip 操作按钮的内边距                              | PaddingValues(horizontal = 12.dp, vertical = 6.dp) |
| caretSize                      | DpSize            | caret 的尺寸                                               | DpSize(16.dp, 8.dp)                                |

## 便捷重载

常见场景下可以省去定位 provider 与内容组合函数。

### Plain tooltip

```kotlin
@Composable
fun TooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = false),
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

### Rich tooltip

```kotlin
@Composable
fun RichTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = true),
    title: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

`RichTooltipBox` 是持久且 focusable 的。通过长按 / 悬停触发，或提升 `state` 并在锚点自身的点击里调用 `state.show()`。操作会先调用 `onActionClick` 再关闭 tooltip。

```kotlin
val richState = rememberTooltipState(isPersistent = true)
val scope = rememberCoroutineScope()

RichTooltipBox(
    title = "Rich tooltip",
    text = "Rich tooltip 支持标题、说明文字与一个操作。",
    actionText = "知道了",
    onActionClick = { /* ... */ },
    state = richState,
) {
    TextButton(
        text = "显示 rich tooltip",
        onClick = { scope.launch { richState.show() } },
    )
}
```
