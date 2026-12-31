# TextFieldPreference

`TextFieldPreference` 是 Miuix 中的文本输入组件，提供了标题和单行输入框，标题位于起始端，输入内容靠结束端对齐，常用于设置界面中的设备名称、IP 地址、端口等输入项。

<div style="position: relative; height: 314px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=textFieldPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.preference.TextFieldPreference
```

## 基本用法

TextFieldPreference 组件提供了基本的文本输入功能：

```kotlin
val nameState = rememberTextFieldState()

TextFieldPreference(
    state = nameState,
    title = "设备名称"
)
```

通过 `nameState.text` 读取当前文本。`TextFieldState` 的更多用法请参阅 [TextField](../basic/textfield)。

## 带占位文本的输入框

```kotlin
val addressState = rememberTextFieldState()

TextFieldPreference(
    state = addressState,
    title = "IP 地址",
    placeholder = "192.168.1.128"
)
```

## 组件状态

### 禁用状态

```kotlin
val textState = rememberTextFieldState(initialText = "不可用")

TextFieldPreference(
    state = textState,
    title = "禁用输入框",
    enabled = false
)
```

### 只读状态

```kotlin
val textState = rememberTextFieldState(initialText = "这是只读内容")

TextFieldPreference(
    state = textState,
    title = "只读输入框",
    readOnly = true
)
```

## 属性

### TextFieldPreference 属性

| 属性名              | 类型                      | 说明                     | 默认值                                                  | 是否必须 |
| ------------------- | ------------------------- | ------------------------ | ------------------------------------------------------- | -------- |
| state               | TextFieldState            | 保存文本与选区的状态对象 | -                                                       | 是       |
| title               | String                    | 输入项的标题             | -                                                       | 是       |
| modifier            | Modifier                  | 应用于组件的修饰符       | Modifier                                                | 否       |
| titleColor          | BasicComponentColors      | 标题文本的颜色配置       | BasicComponentDefaults.titleColor()                     | 否       |
| placeholder         | String                    | 内容为空时显示的占位文本 | ""                                                      | 否       |
| colors              | TextFieldPreferenceColors | 输入文本的颜色配置       | TextFieldPreferenceDefaults.textFieldPreferenceColors() | 否       |
| insideMargin        | PaddingValues             | 组件内部内容的边距       | BasicComponentDefaults.InsideMargin                     | 否       |
| enabled             | Boolean                   | 组件是否可交互           | true                                                    | 否       |
| readOnly            | Boolean                   | 输入框是否只读           | false                                                   | 否       |
| inputTransformation | InputTransformation?      | 输入变换器               | null                                                    | 否       |
| keyboardOptions     | KeyboardOptions           | 键盘选项配置             | KeyboardOptions.Default                                 | 否       |
| onKeyboardAction    | KeyboardActionHandler?    | 键盘动作处理器           | null                                                    | 否       |
| interactionSource   | MutableInteractionSource? | 交互源                   | null                                                    | 否       |

### TextFieldPreferenceDefaults 对象

TextFieldPreferenceDefaults 对象提供了 TextFieldPreference 组件的默认值。

#### `textFieldPreferenceColors()` 工厂

| 参数                     | 类型  | 说明                 | 默认值                                                 |
| ------------------------ | ----- | -------------------- | ------------------------------------------------------ |
| textColor                | Color | 文本颜色             | MiuixTheme.colorScheme.onBackground                    |
| disabledTextColor        | Color | 禁用时的文本颜色     | MiuixTheme.colorScheme.disabledOnSecondaryVariant      |
| placeholderColor         | Color | 占位文本颜色         | MiuixTheme.colorScheme.onBackground.copy(alpha = 0.5f) |
| disabledPlaceholderColor | Color | 禁用时的占位文本颜色 | MiuixTheme.colorScheme.disabledOnSecondaryVariant      |
| cursorColor              | Color | 光标颜色             | MiuixTheme.colorScheme.primary                         |

## 进阶用法

### 密码输入

密码输入请使用 `SecureTextFieldPreference`。它的外观与 `TextFieldPreference` 一致，会隐藏内容、禁止剪切和复制，并向自动填充服务标明这是密码。请用 `remember { TextFieldState() }` 将密码只保存在内存中，因为 `rememberTextFieldState` 会把文本写入状态恢复数据。

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.preference.SecureTextFieldPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

val passwordState = remember { TextFieldState() }
var passwordVisible by remember { mutableStateOf(false) }

SecureTextFieldPreference(
    state = passwordState,
    title = "密码",
    placeholder = "必填",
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

参数与 `TextFieldPreference` 相同，以下为有差异或新增的参数：

| 属性名                   | 类型                      | 说明                                                                       | 默认值                                 | 是否必须 |
| ------------------------ | ------------------------- | -------------------------------------------------------------------------- | -------------------------------------- | -------- |
| keyboardOptions          | KeyboardOptions           | 键盘选项配置。未指定时，键盘类型为 `KeyboardType.Password`，并关闭自动更正 | KeyboardOptions.Default                | 否       |
| trailingIcon             | @Composable (() -> Unit)? | 后置图标，会取代结束端的边距                                               | null                                   | 否       |
| textObfuscationMode      | TextObfuscationMode       | 内容的隐藏方式。`System` 由平台决定是否短暂显示最后输入的字符              | TextObfuscationMode.System             | 否       |
| textObfuscationCharacter | Char                      | 代替内容显示的字符                                                         | TextFieldDefaults.ObfuscationCharacter | 否       |

### 数字输入

```kotlin
val portState = rememberTextFieldState()

TextFieldPreference(
    state = portState,
    title = "端口",
    placeholder = "8080",
    inputTransformation = InputTransformation.maxLengthReject(5),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
)
```

### 多个输入框

```kotlin
val focusManager = LocalFocusManager.current
val addressState = rememberTextFieldState()
val routerState = rememberTextFieldState()

Card {
    TextFieldPreference(
        state = addressState,
        title = "IP 地址",
        placeholder = "192.168.1.128",
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
    TextFieldPreference(
        state = routerState,
        title = "路由器",
        placeholder = "192.168.1.1",
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { focusManager.clearFocus() }
    )
}
```

### 自定义颜色

```kotlin
val textState = rememberTextFieldState()

TextFieldPreference(
    state = textState,
    title = "自定义颜色",
    titleColor = BasicComponentDefaults.titleColor(
        color = MiuixTheme.colorScheme.primary
    ),
    placeholder = "请输入内容",
    colors = TextFieldPreferenceDefaults.textFieldPreferenceColors(
        textColor = MiuixTheme.colorScheme.primary
    )
)
```
