# TextField

`TextField` is a basic input component in Miuix for receiving text input from users. The component provides rich customization options, supporting label animations, leading and trailing icons, and other features.

<div style="position: relative; height: 340px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=textField" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyle
```

## Basic Usage

The TextField component can be used to get user input:

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "Username"
)
```

`TextFieldState` owns the text and selection. Read the current text from `textState.text` and use `textState.edit { … }` for programmatic edits. Use `InputTransformation` to filter user edits and `OutputTransformation` to format the display without changing the stored text. See the [Compose migration guide](https://developer.android.com/develop/ui/compose/text/migrate-state-based) for more examples.

## Input Types

### TextField with Label

With the default settings, the label floats above the text when the field is not empty. Focusing an empty field changes the border but does not move the label:

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "Email Address"
)
```

### Using Label as Placeholder

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "Please enter content",
    useLabelAsPlaceholder = true
)
```

## Component States

### Disabled State

```kotlin
val textState = rememberTextFieldState()
TextField(
    state = textState,
    label = "Disabled Input Field",
    enabled = false
)
```

### Read-Only State

```kotlin
val textState = rememberTextFieldState(initialText = "This is read-only content")

TextField(
    state = textState,
    label = "Read-Only Input Field",
    readOnly = true
)
```

## Properties

::: tip Styles System
`TextField` resolves visual styling through the unified [Styles System](/guide/styles) (`TextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.textField` → `style`). Focus border animations run in the draw phase via `focused { animate { border(...) } }`, `contentColor` styles leading/trailing Miuix icons, and `part(TextFieldDefaults.LabelPart)` styles the floating or placeholder label. Typed text color continues to follow `textStyle` / `LocalContentColor`, and the caret uses `cursorBrush`. Legacy `insideMargin`, `colors`, and `cornerRadius` overloads remain `@Deprecated` for one release.
:::

| Property Name         | Type                                                  | Description                                                                                      | Default Value               | Required |
| --------------------- | ----------------------------------------------------- | ------------------------------------------------------------------------------------------------ | --------------------------- | -------- |
| state                 | TextFieldState                                        | State object holding text and selection                                                          | -                           | Yes      |
| modifier              | Modifier                                              | Modifier applied to the input field                                                              | Modifier                    | No       |
| style                 | MiuixStyle                                            | Style overrides merged on top of `TextFieldDefaults.DefaultStyle` and `MiuixTheme.styles.textField` | MiuixStyle                  | No       |
| label                 | String                                                | Label text                                                                                       | ""                          | No       |
| useLabelAsPlaceholder | Boolean                                               | Use label as placeholder                                                                         | false                       | No       |
| enabled               | Boolean                                               | Whether input field is enabled                                                                   | true                        | No       |
| readOnly              | Boolean                                               | Whether input field is read-only                                                                 | false                       | No       |
| inputTransformation   | InputTransformation?                                  | Input transformation                                                                             | null                        | No       |
| textStyle             | TextStyle                                             | Text style                                                                                       | MiuixTheme.textStyles.main  | No       |
| keyboardOptions       | KeyboardOptions                                       | Keyboard options                                                                                 | KeyboardOptions.Default     | No       |
| onKeyboardAction      | KeyboardActionHandler?                                | Keyboard action handler                                                                          | null                        | No       |
| lineLimits            | TextFieldLineLimits                                   | Line limits                                                                                      | TextFieldLineLimits.Default | No       |
| leadingIcon           | @Composable (() -> Unit)?                             | Leading icon                                                                                     | null                        | No       |
| trailingIcon          | @Composable (() -> Unit)?                             | Trailing icon                                                                                    | null                        | No       |
| onTextLayout          | (Density.(getResult: () -> TextLayoutResult?) -> Unit)? | Text layout callback with density receiver                                                       | null                        | No       |
| interactionSource     | MutableInteractionSource?                             | Interaction source                                                                               | null                        | No       |
| cursorBrush           | Brush?                                                | Cursor brush; `null` defaults to `SolidColor(MiuixTheme.colorScheme.primary)`                    | null                        | No       |
| outputTransformation  | OutputTransformation?                                 | Output transformation                                                                            | null                        | No       |
| scrollState           | ScrollState                                           | Scroll state                                                                                     | rememberScrollState()       | No       |

### TextFieldDefaults Object

The TextFieldDefaults object provides default styles, sub-part keys, and layout constants for TextField components.

#### Constants

| Constant Name | Type              | Description                                                                                  | Default Value                           |
| ------------- | ----------------- | -------------------------------------------------------------------------------------------- | --------------------------------------- |
| DefaultStyle  | MiuixStyle        | Default style including background, corner radius, content padding, focus border, and `LabelPart` | `MiuixStyle { ... }`                    |
| LabelPart     | MiuixStylePartKey | Sub-part key targeting the floating / placeholder label (`contentColor` and layer transforms) | `MiuixStylePartKey("TextField.Label")`  |
| CornerRadius  | Dp                | Corner radius of the field                                                                   | 16.dp                                   |
| InsideMargin  | DpSize            | Internal padding of the field                                                                | DpSize(16.dp, 16.dp)                    |

#### `textFieldColors()` factory (Deprecated)

> Deprecated. Use `TextFieldDefaults.DefaultStyle` with `TextField(style = ...)` instead. `TextFieldColors` is also deprecated.

| Parameter       | Type  | Default                                     |
| --------------- | ----- | ------------------------------------------- |
| backgroundColor | Color | MiuixTheme.colorScheme.secondaryContainer   |
| labelColor      | Color | MiuixTheme.colorScheme.onSecondaryContainer |
| borderColor     | Color | MiuixTheme.colorScheme.primary              |

## Advanced Usage

### TextField with Icons

```kotlin
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "Search",
    leadingIcon = {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
            contentDescription = "Search Icon",
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
)
```

### Password Input Field

For passwords, use Compose Foundation's `BasicSecureTextField`, not a regular `TextField` with visual masking. Keep the password in memory rather than saving it for state restoration.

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
val passwordLabel = "Password"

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
            contentDescription = if (passwordVisible) "Hide Password" else "Show Password"
        )
    }
}
```

### Input Field with Validation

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
        label = "Email",
        style = fieldStyle,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )
    if (isError) {
        Text(
            text = "Please enter a valid email address",
            color = errorColor,
            style = MiuixTheme.textStyles.body2,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
    }
}
```

### Custom Styles

```kotlin
val textState = rememberTextFieldState()

TextField(
    state = textState,
    label = "Custom Input Field",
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

### Editing Text and Selection

Use `TextFieldState.edit` to change text or selection in response to an action:

```kotlin
import androidx.compose.ui.text.TextRange

val textState = rememberTextFieldState(initialText = "Editable text")

TextField(
    state = textState,
    label = "Advanced Input Control",
)
TextButton(
    text = "Select All",
    onClick = { textState.edit { selection = TextRange(0, length) } },
)
```
