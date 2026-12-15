# Button

`Button` 是 Miuix 中的基础交互组件，用于触发操作或事件。提供了多种风格选择，包括主要按钮、次要按钮和文本按钮。

<div style="position: relative; height: 200px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=button" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

Button 组件可以用于触发操作或事件：

```kotlin
Button(
    onClick = { /* 处理点击事件 */ }
) {
    Text("按钮")
}
```

## 按钮类型

Miuix 提供了多种类型的按钮，适用于不同的场景和重要程度：

### 主要按钮（Primary Button）

```kotlin
Button(
    onClick = { /* 处理点击事件 */ },
    style = ButtonDefaults.PrimaryStyle,
) {
    Text("主要按钮")
}
```

### 次要按钮（Secondary Button）

```kotlin
Button(
    onClick = { /* 处理点击事件 */ },
    style = ButtonDefaults.DefaultStyle,
) {
    Text("次要按钮")
}
```

### 文本按钮（Text Button）

```kotlin
TextButton(
    text = "文本按钮",
    onClick = { /* 处理点击事件 */ }
)
```

## 组件状态

### 禁用状态

```kotlin
Button(
    onClick = { /* 处理点击事件 */ },
    enabled = false
) {
    Text("禁用按钮")
}
```

## 属性

### Button 属性

| 属性名            | 类型                            | 说明                                                                         | 默认值                  | 是否必须 |
| ----------------- | ------------------------------- | ---------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                      | 点击按钮时触发的回调                                                         | -                       | 是       |
| modifier          | Modifier                        | 应用于按钮的修饰符                                                           | Modifier                | 否       |
| enabled           | Boolean                         | 按钮是否可点击                                                               | true                    | 否       |
| style             | MiuixStyle                      | 样式覆盖，合并在 `ButtonDefaults.DefaultStyle` 与 `MiuixTheme.styles.button` 之上 | MiuixStyle              | 否       |
| interactionSource | MutableInteractionSource?       | 按钮的交互源                                                                 | null                    | 否       |
| indication        | Indication?                     | 点击交互的反馈效果                                                           | LocalIndication.current | 否       |
| content           | @Composable RowScope.() -> Unit | 按钮内容区域的可组合函数                                                     | -                       | 是       |

### TextButton 属性

| 属性名            | 类型                      | 说明                                                                         | 默认值                               | 是否必须 |
| ----------------- | ------------------------- | ---------------------------------------------------------------------------- | ------------------------------------ | -------- |
| text              | String                    | 按钮显示的文本                                                               | -                                    | 是       |
| onClick           | () -> Unit                | 点击按钮时触发的回调                                                         | -                                    | 是       |
| modifier          | Modifier                  | 应用于按钮的修饰符                                                           | Modifier                             | 否       |
| enabled           | Boolean                   | 按钮是否可点击                                                               | true                                 | 否       |
| style             | MiuixStyle                | 样式覆盖，合并在 `ButtonDefaults.DefaultStyle` 与 `MiuixTheme.styles.button` 之上 | MiuixStyle                           | 否       |
| textStyle         | TextStyle?                | 按钮文本的可选覆盖样式                                                       | null（MiuixTheme.textStyles.button） | 否       |
| interactionSource | MutableInteractionSource? | 按钮的交互源                                                                 | null                                 | 否       |
| indication        | Indication?               | 点击交互的反馈效果                                                           | LocalIndication.current              | 否       |

::: tip 样式系统
`Button` 与 `TextButton` 已接入统一的[样式系统](/zh_CN/guide/styles)（主题插槽：`MiuixTheme.styles.button`）。主要按钮可直接传入 `ButtonDefaults.PrimaryStyle`，也可以通过 `style = MiuixStyle { ... }` 定制背景、内容颜色、圆角、最小尺寸、内边距及交互态（`pressed`、`hovered`、`focused`、`disabled`）。旧版 `colors`、`cornerRadius`、`minWidth`、`minHeight` 与 `insideMargin` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### ButtonDefaults 对象

`ButtonDefaults` 对象提供了按钮组件的默认尺寸与内置样式。

#### 常量

| 常量名       | 类型          | 说明                             | 默认值                                              |
| ------------ | ------------- | -------------------------------- | --------------------------------------------------- |
| MinWidth     | Dp            | 按钮默认最小宽度                 | 58.dp                                               |
| MinHeight    | Dp            | 按钮默认最小高度                 | 40.dp                                               |
| CornerRadius | Dp            | 按钮默认圆角半径                 | 16.dp                                               |
| InsideMargin | PaddingValues | 按钮默认内部边距                 | PaddingValues(horizontal = 16.dp, vertical = 13.dp) |
| DefaultStyle | MiuixStyle    | 标准次要按钮内置默认样式         | `ButtonDefaults.DefaultStyle`                       |
| PrimaryStyle | MiuixStyle    | 强调色主要按钮预设样式           | `ButtonDefaults.PrimaryStyle`                       |

#### 方法（已废弃）

| 方法名                    | 类型             | 说明                                                                   |
| ------------------------- | ---------------- | ---------------------------------------------------------------------- |
| buttonColors()            | ButtonColors     | *（已废弃）* 请改用 `ButtonDefaults.DefaultStyle` 搭配 `Button(style = ...)` |
| buttonColorsPrimary()     | ButtonColors     | *（已废弃）* 请改用 `ButtonDefaults.PrimaryStyle` 搭配 `Button(style = ...)` |
| textButtonColors()        | TextButtonColors | *（已废弃）* 请改用 `ButtonDefaults.DefaultStyle` 搭配 `TextButton(style = ...)` |
| textButtonColorsPrimary() | TextButtonColors | *（已废弃）* 请改用 `ButtonDefaults.PrimaryStyle` 搭配 `TextButton(style = ...)` |

`ButtonColors` 与 `TextButtonColors` 同样已标记为 `@Deprecated`，请改用 `MiuixStyle`。

## 进阶用法

### 带图标按钮

```kotlin
Button(
    onClick = { /* 处理点击事件 */ },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text("带图标按钮")
}
```

### 自定义样式按钮

```kotlin
Button(
    onClick = { /* 处理点击事件 */ },
    style = MiuixStyle {
        background(Color.Red.copy(alpha = 0.7f))
        cornerRadius(8.dp)
    },
) {
    Text("自定义按钮")
}
```

### 加载状态按钮

```kotlin
var isLoading by remember { mutableStateOf(false) }
val scope = rememberCoroutineScope()

Button(
    onClick = {
        isLoading = true
        // 模拟操作
        scope.launch {
            delay(2000)
            isLoading = false
        }
    },
    enabled = !isLoading,
) {
    AnimatedVisibility(
        visible = isLoading,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.padding(end = 8.dp),
            style = MiuixStyle {
                size(20.dp)
                borderWidth(4.dp)
            },
        )
    }
    Text("提交")
}
```
