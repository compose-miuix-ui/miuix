#! /usr/bin/env markdown

# Snackbar

`Snackbar` 是 Miuix 中用于在屏幕底部展示简短提示信息的轻量反馈组件。它可以附带操作按钮（例如“撤销”），并支持多种显示时长。

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=snackbar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.Snackbar
import top.yukonga.miuix.kmp.basic.SnackbarDefaults
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarResult
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

Snackbar 通常与 `Scaffold` 一起使用。你需要创建一个 `SnackbarHostState`，将其传给 `SnackbarHost`，再通过 `showSnackbar` 来显示消息：

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()

Scaffold(
    snackbarHost = {
        SnackbarHost(state = snackbarHostState)
    },
) { paddingValues ->
    Box(
        modifier = Modifier
            .padding(paddingValues),
    ) {
        TextButton(
            text = "显示消息",
            onClick = {
                scope.launch {
                    snackbarHostState.showSnackbar("这是一条短提示")
                }
            },
        )
    }
}
```

## SnackbarHostState 与 showSnackbar

`SnackbarHostState` 负责管理 Snackbar 消息队列。

### showSnackbar

```kotlin
suspend fun SnackbarHostState.showSnackbar(
    message: String,
    actionLabel: String? = null,
    withDismissAction: Boolean = false,
    duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult
```

| 参数名             | 类型             | 说明                             | 默认值                    | 是否必须 |
| ------------------ | ---------------- | -------------------------------- | ------------------------- | -------- |
| message            | String           | 要显示在 Snackbar 中的文本       | -                         | 是       |
| actionLabel        | String?          | 操作按钮的文本（可选）          | null                      | 否       |
| withDismissAction  | Boolean          | 是否显示关闭图标                 | false                     | 否       |
| duration           | SnackbarDuration | Snackbar 显示的时长              | SnackbarDuration.Short    | 否       |

返回值 `SnackbarResult` 用于区分 Snackbar 是被操作按钮触发，还是自然消失或关闭。

### 获取最新或最旧的 Snackbar

```kotlin
suspend fun SnackbarHostState.newestSnackbarData(): SnackbarData?
suspend fun SnackbarHostState.oldestSnackbarData(): SnackbarData?
```

你可以通过返回的 `SnackbarData` 调用 `dismiss()` 或 `performAction()`，以手动关闭最新或最旧的 Snackbar。

## SnackbarHost

`SnackbarHost` 负责根据给定的 `SnackbarHostState` 渲染屏幕上的 Snackbar。

```kotlin
@Composable
fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    canSwipeToDismiss: Boolean = true,
    content: @Composable (SnackbarData) -> Unit = { Snackbar(it) },
)
```

| 参数名            | 类型                               | 说明                              | 默认值             | 是否必须 |
| ----------------- | ---------------------------------- | --------------------------------- | ------------------ | -------- |
| state             | SnackbarHostState                  | 管理 Snackbar 队列的状态          | -                  | 是       |
| modifier          | Modifier                           | 应用于宿主容器的修饰符            | Modifier           | 否       |
| canSwipeToDismiss | Boolean                            | 是否允许通过滑动手势关闭 Snackbar | true               | 否       |
| content           | @Composable (SnackbarData) -> Unit | 自定义每一条 Snackbar 的内容      | `{ Snackbar(it) }` | 否       |

大多数情况下，可以直接使用默认的 `content`，即内置的 `Snackbar` 视觉样式。

## Snackbar

`Snackbar` 定义了默认的消息样式。

::: tip 样式系统
`Snackbar` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`SnackbarDefaults.DefaultStyle` → `MiuixTheme.styles.snackbar` → `style`）。根作用域控制容器和消息文字（`contentColor`），`SnackbarDefaults.ActionPart` 与 `SnackbarDefaults.DismissActionPart` 分别控制操作胶囊按钮与关闭图标。原有的 `cornerRadius`、`colors` 与 `insideMargin` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

```kotlin
@Composable
fun Snackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
)
```

| 参数名   | 类型         | 说明                                                                                 | 默认值     | 是否必须 |
| -------- | ------------ | ------------------------------------------------------------------------------------ | ---------- | -------- |
| data     | SnackbarData | 包含消息与操作信息的数据                                                             | -          | 是       |
| modifier | Modifier     | 应用于 Snackbar 容器的修饰符                                                         | Modifier   | 否       |
| style    | MiuixStyle   | 覆盖在 `SnackbarDefaults.DefaultStyle` 与 `MiuixTheme.styles.snackbar` 之上的样式定义 | MiuixStyle | 否       |

### SnackbarDefaults

默认情况下 Snackbar 采用反色表面（浅色主题下为深色条，深色主题下为浅色条），以便在内容之上更醒目。操作标签会渲染为填充胶囊按钮，通过 `SnackbarDefaults.ActionPart` 定制；自定义时建议同步调整 `background` 与 `contentColor` 以保证对比度。

```kotlin
Snackbar(
    data = snackbarData,
    style = MiuixStyle {
        background(colors.onSecondaryVariant)
        contentColor(colors.secondaryVariant)
        cornerRadius(16.dp)
        part(SnackbarDefaults.ActionPart) {
            background(colors.primary)
            contentColor(colors.onPrimary)
        }
        part(SnackbarDefaults.DismissActionPart) {
            contentColor(colors.onSurfaceContainerVariant)
        }
    },
)
```

#### 常量

| 常量名             | 类型              | 说明                                                                | 默认值                                                |
| ------------------ | ----------------- | ------------------------------------------------------------------- | ----------------------------------------------------- |
| DefaultStyle       | MiuixStyle        | `Snackbar` 默认样式，包含 `ActionPart` 与 `DismissActionPart`       | `MiuixStyle { ... }`                                  |
| ActionPart         | MiuixStylePartKey | 操作胶囊按钮的子部位键                                              | `MiuixStylePartKey("Snackbar.Action")`                |
| DismissActionPart  | MiuixStylePartKey | 关闭图标的子部位键（支持 `contentColor` 与图形层变换）              | `MiuixStylePartKey("Snackbar.DismissAction")`         |
| CornerRadius       | Dp                | Snackbar 的默认圆角半径                                             | 16.dp                                                 |
| InsideMargin       | PaddingValues     | Snackbar 内容的默认内边距                                           | PaddingValues(all = 12.dp)                            |
| OuterPadding       | PaddingValues     | Snackbar 的默认外边距                                               | PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp) |
| ActionCornerRadius | Dp                | 操作胶囊按钮的默认圆角半径                                          | 50.dp                                                 |
| ActionInsideMargin | PaddingValues     | 操作胶囊按钮的默认内边距                                            | PaddingValues(horizontal = 12.dp, vertical = 0.dp)    |

#### 已弃用的方法与类型

- `SnackbarDefaults.snackbarColors(...)` — **已弃用。** 请改用 `SnackbarDefaults.DefaultStyle` 搭配 `Snackbar(style = ...)`。
- `SnackbarColors` — **已弃用。** 请改用 `MiuixStyle` 搭配 `Snackbar(style = ...)`。

## SnackbarDuration 与 SnackbarResult

### SnackbarDuration

`SnackbarDuration` 用于控制 Snackbar 显示的时长：

```kotlin
sealed interface SnackbarDuration {
    data object Short : SnackbarDuration
    data object Long : SnackbarDuration
    data object Indefinite : SnackbarDuration
    data class Custom(val durationMillis: Long) : SnackbarDuration
}
```

| 选项        | 说明                         | 显示时长        |
| ----------- | ---------------------------- | --------------- |
| Short       | 短提示                       | 约 4 秒         |
| Long        | 较长提示                     | 约 10 秒        |
| Indefinite  | 一直显示，需手动关闭         | 直到手动关闭    |
| Custom      | 自定义毫秒级时长             | 用户自定义      |

### SnackbarResult

`SnackbarResult` 用于描述 Snackbar 的完成方式：

```kotlin
enum class SnackbarResult {
    Dismissed,
    ActionPerformed,
}
```

## 进阶用法

### 带操作按钮的 Snackbar

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()

TextButton(
    text = "显示带操作的提示",
    onClick = {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "这条消息包含操作按钮",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short,
            )
            when (result) {
                SnackbarResult.ActionPerformed -> { /* 处理撤销 */ }
                SnackbarResult.Dismissed -> { /* 超时或被关闭 */ }
            }
        }
    },
)
```

### 可关闭且无限时长的 Snackbar

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()

TextButton(
    text = "显示无限时长提示",
    onClick = {
        scope.launch {
            snackbarHostState.showSnackbar(
                message = "无限时长提示，需要手动关闭",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite,
            )
        }
    },
)

TextButton(
    text = "关闭最早的一条",
    onClick = {
        scope.launch {
            snackbarHostState.oldestSnackbarData()?.dismiss()
        }
    },
)
```

