# TextField

`TextField` 是 Miuix 中的基础输入组件，用于接收用户的文本输入。组件提供了丰富的自定义选项，支持标签动画、前置和后置图标等功能。

<div style="position: relative; height: 412px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=textField" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.basic.TextField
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

| 属性名                | 类型                                                | 说明                           | 默认值                                        | 是否必须 |
| --------------------- | --------------------------------------------------- | ------------------------------ | --------------------------------------------- | -------- |
| state                 | TextFieldState                                      | 保存文本与选择的状态对象       | -                                             | 是       |
| modifier              | Modifier                                            | 应用于输入框的修饰符           | Modifier                                      | 否       |
| insideMargin          | DpSize                                              | 输入框内部边距                 | TextFieldDefaults.InsideMargin                | 否       |
| colors                | TextFieldColors                                     | 输入框使用的颜色               | TextFieldDefaults.textFieldColors()           | 否       |
| cornerRadius          | Dp                                                  | 输入框圆角半径                 | TextFieldDefaults.CornerRadius                | 否       |
| label                 | String                                              | 输入框标签文本                 | ""                                            | 否       |
| useLabelAsPlaceholder | Boolean                                             | 是否使用标签作为占位符         | false                                         | 否       |
| enabled               | Boolean                                             | 输入框是否可用                 | true                                          | 否       |
| readOnly              | Boolean                                             | 输入框是否只读                 | false                                         | 否       |
| inputTransformation   | InputTransformation?                                | 输入变换器                     | null                                          | 否       |
| textStyle             | TextStyle                                           | 输入文本样式                   | MiuixTheme.textStyles.main                    | 否       |
| keyboardOptions       | KeyboardOptions                                     | 键盘选项配置                   | KeyboardOptions.Default                       | 否       |
| onKeyboardAction      | KeyboardActionHandler?                              | 键盘动作处理器                 | null                                          | 否       |
| lineLimits            | TextFieldLineLimits                                 | 行数限制                       | TextFieldLineLimits.Default                   | 否       |
| leadingIcon           | @Composable (() -> Unit)?                           | 前置图标                       | null                                          | 否       |
| trailingIcon          | @Composable (() -> Unit)?                           | 后置图标                       | null                                          | 否       |
| onTextLayout          | Density.(getResult: () -> TextLayoutResult?) -> Unit | 文本布局回调（带 Density 接收） | null                                          | 否       |
| interactionSource     | MutableInteractionSource?                           | 交互源                         | null                                          | 否       |
| cursorBrush           | Brush                                               | 光标画刷                       | SolidColor(colors.borderColor)                | 否       |
| outputTransformation  | OutputTransformation?                               | 输出变换器                     | null                                          | 否       |
| scrollState           | ScrollState                                         | 滚动状态                       | rememberScrollState()                         | 否       |

### TextFieldDefaults 对象

TextFieldDefaults 对象提供了 TextField 组件的默认值。

#### 常量

| 常量名               | 类型   | 说明                                 | 默认值               |
| -------------------- | ------ | ------------------------------------ | -------------------- |
| CornerRadius         | Dp     | 输入框圆角半径                       | 16.dp                |
| InsideMargin         | DpSize | 输入框内部边距                       | DpSize(16.dp, 16.dp) |
| ObfuscationCharacter | Char   | `SecureTextField` 代替内容显示的字符 | '\u2022'（•）        |

#### `textFieldColors()` 工厂

构造 [TextFieldColors] 实例。按需覆盖任意子集，未指定的参数回退到 Miuix 主题默认值。

| 参数             | 类型  | 默认值                                            |
| ---------------- | ----- | ------------------------------------------------- |
| backgroundColor  | Color | MiuixTheme.colorScheme.secondaryContainer         |
| labelColor       | Color | MiuixTheme.colorScheme.onSecondaryContainer       |
| borderColor      | Color | MiuixTheme.colorScheme.primary                    |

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

密码输入请使用 `SecureTextField`，不要用普通 `TextField` 加显示遮罩代替。它的外观与 `TextField` 一致，会隐藏内容、禁止剪切和复制，并向自动填充服务标明这是密码。请用 `remember { TextFieldState() }` 将密码只保存在内存中，因为 `rememberTextFieldState` 会把文本写入状态恢复数据。

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import top.yukonga.miuix.kmp.basic.SecureTextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

val passwordState = remember { TextFieldState() }
var passwordVisible by remember { mutableStateOf(false) }

SecureTextField(
    state = passwordState,
    label = "密码",
    textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.System,
    trailingIcon = {
        IconButton(
            onClick = { passwordVisible = !passwordVisible },
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Icon(
                painter = rememberSymbolPainter(if (passwordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show),
                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码"
            )
        }
    }
)
```

`SecureTextField` 始终为单行。除 `lineLimits` 和 `outputTransformation` 外，参数与 `TextField` 相同，以下为有差异或新增的参数：

| 属性名                   | 类型                | 说明                                                                   | 默认值                                 | 是否必须 |
| ------------------------ | ------------------- | ---------------------------------------------------------------------- | -------------------------------------- | -------- |
| keyboardOptions          | KeyboardOptions     | 键盘选项。未指定时，键盘类型为 `KeyboardType.Password`，并关闭自动更正 | KeyboardOptions.Default                | 否       |
| textObfuscationMode      | TextObfuscationMode | 内容的隐藏方式。`System` 由平台决定是否短暂显示最后输入的字符          | TextObfuscationMode.System             | 否       |
| textObfuscationCharacter | Char                | 代替内容显示的字符                                                     | TextFieldDefaults.ObfuscationCharacter | 否       |

### 带验证的输入框

```kotlin
val emailState = rememberTextFieldState()
val email = emailState.text
val errorColor = MiuixTheme.colorScheme.error
val emailPattern = remember { Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+") }
val isError = email.isNotEmpty() && !emailPattern.matches(email)

Column {
    TextField(
        state = emailState,
        label = "电子邮箱",
        colors = TextFieldDefaults.textFieldColors(
            labelColor = if (isError) errorColor else MiuixTheme.colorScheme.onSecondaryContainer,
        ),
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
    cornerRadius = 8.dp,
    colors = TextFieldDefaults.textFieldColors(
        backgroundColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.1f),
    ),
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
