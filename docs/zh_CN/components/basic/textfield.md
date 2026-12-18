# TextField

`TextField` 是 Miuix 中的基础输入组件，用于接收用户的文本输入。组件提供了丰富的自定义选项，支持标签动画、前置和后置图标等功能。

<div style="position: relative; height: 340px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=textField" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyle
```

## 基本用法

TextField 组件可以用于获取用户输入：

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "用户名"
)
```

`TextFieldState` 保存文本和选区。通过 `textState.text` 读取当前文本，通过 `textState.edit { … }` 在代码中修改文本或选区。用 `InputTransformation` 过滤用户输入，用 `OutputTransformation` 格式化显示而不修改原始文本。更多示例请参阅 [Compose 迁移指南](https://developer.android.com/develop/ui/compose/text/migrate-state-based?hl=zh-cn)。

## 输入框类型

### 带标签输入框

默认情况下，输入框有内容时，标签才会上浮到文本上方。空输入框获得焦点时只改变边框，标签不会移动：

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "邮箱地址"
)
```

### 使用标签作为占位符

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "请输入内容",
    useLabelAsPlaceholder = true
)
```

## 组件状态

### 禁用状态

```kotlin
val textState = rememberTextFieldState()
TextField(
    state = textState,
    label = "禁用输入框",
    enabled = false
)
```

### 只读状态

```kotlin
val textState = rememberTextFieldState(initialText = "这是只读内容")

TextField(
    state = textState,
    label = "只读输入框",
    readOnly = true
)
```

## 属性

::: tip 样式系统
`TextField` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`TextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.textField` → `style`）。聚焦边框通过 `focused { animate { border(...) } }` 在绘制阶段动画过渡，`contentColor` 应用于前置/后置 Miuix 图标，`part(TextFieldDefaults.LabelPart)` 控制浮动或占位标签。输入文字颜色仍遵循 `textStyle` / `LocalContentColor`，光标使用 `cursorBrush`。原有的 `insideMargin`、`colors` 与 `cornerRadius` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

| 属性名                | 类型                                                   | 说明                                                                                     | 默认值                      | 是否必须 |
| --------------------- | ------------------------------------------------------ | ---------------------------------------------------------------------------------------- | --------------------------- | -------- |
| state                 | TextFieldState                                         | 保存文本与选择的状态对象                                                                 | -                           | 是       |
| modifier              | Modifier                                               | 应用于输入框的修饰符                                                                     | Modifier                    | 否       |
| style                 | MiuixStyle                                             | 覆盖在 `TextFieldDefaults.DefaultStyle` 与 `MiuixTheme.styles.textField` 之上的样式定义   | MiuixStyle                  | 否       |
| label                 | String                                                 | 输入框标签文本                                                                           | ""                          | 否       |
| useLabelAsPlaceholder | Boolean                                                | 是否使用标签作为占位符                                                                   | false                       | 否       |
| enabled               | Boolean                                                | 输入框是否可用                                                                           | true                        | 否       |
| readOnly              | Boolean                                                | 输入框是否只读                                                                           | false                       | 否       |
| inputTransformation   | InputTransformation?                                   | 输入变换器                                                                               | null                        | 否       |
| textStyle             | TextStyle                                              | 输入文本样式                                                                             | MiuixTheme.textStyles.main  | 否       |
| keyboardOptions       | KeyboardOptions                                        | 键盘选项配置                                                                             | KeyboardOptions.Default     | 否       |
| onKeyboardAction      | KeyboardActionHandler?                                 | 键盘动作处理器                                                                           | null                        | 否       |
| lineLimits            | TextFieldLineLimits                                    | 行数限制                                                                                 | TextFieldLineLimits.Default | 否       |
| leadingIcon           | @Composable (() -> Unit)?                              | 前置图标                                                                                 | null                        | 否       |
| trailingIcon          | @Composable (() -> Unit)?                              | 后置图标                                                                                 | null                        | 否       |
| onTextLayout          | (Density.(getResult: () -> TextLayoutResult?) -> Unit)? | 文本布局回调（带 Density 接收）                                                          | null                        | 否       |
| interactionSource     | MutableInteractionSource?                              | 交互源                                                                                   | null                        | 否       |
| cursorBrush           | Brush?                                                 | 光标画刷；为 `null` 时默认使用 `SolidColor(MiuixTheme.colorScheme.primary)`               | null                        | 否       |
| outputTransformation  | OutputTransformation?                                  | 输出变换器                                                                               | null                        | 否       |
| scrollState           | ScrollState                                            | 滚动状态                                                                                 | rememberScrollState()       | 否       |

### TextFieldDefaults 对象

TextFieldDefaults 对象提供了 TextField 组件的默认样式、子部位键与尺寸常量。

#### 常量

| 常量名       | 类型              | 说明                                                            | 默认值                                 |
| ------------ | ----------------- | --------------------------------------------------------------- | -------------------------------------- |
| DefaultStyle | MiuixStyle        | 默认样式，包含背景、圆角、内边距、获焦边框与 `LabelPart` 定义   | `MiuixStyle { ... }`                   |
| LabelPart    | MiuixStylePartKey | 浮动/占位标签的子部位键（支持 `contentColor` 与图形层变换）     | `MiuixStylePartKey("TextField.Label")` |
| CornerRadius | Dp                | 输入框圆角半径                                                  | 16.dp                                  |
| InsideMargin | DpSize            | 输入框内部边距                                                  | DpSize(16.dp, 16.dp)                   |

#### `textFieldColors()` 工厂（已弃用）

> 已弃用。请改用 `TextFieldDefaults.DefaultStyle` 搭配 `TextField(style = ...)`，`TextFieldColors` 亦已弃用。

| 参数            | 类型  | 默认值                                      |
| --------------- | ----- | ------------------------------------------- |
| backgroundColor | Color | MiuixTheme.colorScheme.secondaryContainer   |
| labelColor      | Color | MiuixTheme.colorScheme.onSecondaryContainer |
| borderColor     | Color | MiuixTheme.colorScheme.primary              |

## 进阶用法

### 带图标输入框

```kotlin
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "搜索",
    leadingIcon = {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
            contentDescription = "搜索图标",
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
)
```

### 密码输入框

密码输入请使用 Compose Foundation 的 `BasicSecureTextField`，不要用普通 `TextField` 加显示遮罩代替。密码只保存在内存中，不参与状态恢复。

```kotlin
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

val passwordState = remember { TextFieldState() }
var passwordVisible by remember { mutableStateOf(false) }
val passwordLabel = "密码"

Text(passwordLabel, modifier = Modifier.semantics { hideFromAccessibility() })
Row(verticalAlignment = Alignment.CenterVertically) {
    BasicSecureTextField(
        state = passwordState,
        modifier = Modifier.weight(1f).semantics { hintText = passwordLabel },
        textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
    )
    IconButton(onClick = { passwordVisible = !passwordVisible }) {
        Icon(
            painter = rememberSymbolPainter(if (passwordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show),
            contentDescription = if (passwordVisible) "隐藏密码" else "显示密码"
        )
    }
}
```

### 带验证的输入框

```kotlin
val emailState = rememberTextFieldState()
val email = emailState.text
val errorColor = MiuixTheme.colorScheme.error
val emailPattern = remember { Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+") }
val isError = email.isNotEmpty() && !emailPattern.matches(email)
val fieldStyle = rememberMiuixStyle(isError) {
    part(TextFieldDefaults.LabelPart) {
        contentColor(if (isError) colors.error else colors.onSecondaryContainer)
    }
}

Column {
    TextField(
        state = emailState,
        label = "电子邮箱",
        style = fieldStyle,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )
    if (isError) {
        Text(
            text = "请输入有效的邮箱地址",
            color = errorColor,
            style = MiuixTheme.textStyles.body2,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
    }
}
```

### 自定义样式

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "自定义输入框",
    style = MiuixStyle {
        cornerRadius(8.dp)
        background(colors.primary.copy(alpha = 0.1f))
    },
    textStyle = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = MiuixTheme.colorScheme.primary
    )
)
```

### 编辑文本与选区

用 `TextFieldState.edit` 响应用户操作，修改文本或选区：

```kotlin
import androidx.compose.ui.text.TextRange

val textState = rememberTextFieldState(initialText = "可编辑的文本")

TextField(
    state = textState,
    label = "高级输入控制",
)
TextButton(
    text = "全选",
    onClick = { textState.edit { selection = TextRange(0, length) } },
)
```
