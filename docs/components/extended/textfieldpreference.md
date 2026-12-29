# TextFieldPreference

`TextFieldPreference` is a text input component in Miuix that provides a title and a single-line input. The title is on the start side and the text is aligned to the end side. It is commonly used in settings screens for items such as device names, IP addresses, and ports.

<div style="position: relative; height: 258px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=textFieldPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.preference.TextFieldPreference
```

## Basic Usage

TextFieldPreference component provides basic text input functionality:

```kotlin
val nameState = rememberTextFieldState()

TextFieldPreference(
    state = nameState,
    title = "Device Name"
)
```

Read the current text from `nameState.text`. See [TextField](../basic/textfield) for more about `TextFieldState`.

## Input with Placeholder

```kotlin
val addressState = rememberTextFieldState()

TextFieldPreference(
    state = addressState,
    title = "IP Address",
    placeholder = "192.168.1.128"
)
```

## Component States

### Disabled State

```kotlin
val textState = rememberTextFieldState(initialText = "Unavailable")

TextFieldPreference(
    state = textState,
    title = "Disabled Input",
    enabled = false
)
```

### Read-Only State

```kotlin
val textState = rememberTextFieldState(initialText = "This is read-only content")

TextFieldPreference(
    state = textState,
    title = "Read-Only Input",
    readOnly = true
)
```

## Properties

### TextFieldPreference Properties

| Property Name       | Type                      | Description                             | Default Value                                           | Required |
| ------------------- | ------------------------- | --------------------------------------- | ------------------------------------------------------- | -------- |
| state               | TextFieldState            | State object holding text and selection | -                                                       | Yes      |
| title               | String                    | Title of the input item                 | -                                                       | Yes      |
| modifier            | Modifier                  | Modifier applied to component           | Modifier                                                | No       |
| titleColor          | BasicComponentColors      | Title text color configuration          | BasicComponentDefaults.titleColor()                     | No       |
| placeholder         | String                    | Text shown when the input is empty      | ""                                                      | No       |
| colors              | TextFieldPreferenceColors | Input text color configuration          | TextFieldPreferenceDefaults.textFieldPreferenceColors() | No       |
| insideMargin        | PaddingValues             | Internal content padding                | BasicComponentDefaults.InsideMargin                     | No       |
| enabled             | Boolean                   | Whether component is interactive        | true                                                    | No       |
| readOnly            | Boolean                   | Whether the input is read-only          | false                                                   | No       |
| inputTransformation | InputTransformation?      | Input transformation                    | null                                                    | No       |
| keyboardOptions     | KeyboardOptions           | Keyboard options                        | KeyboardOptions.Default                                 | No       |
| onKeyboardAction    | KeyboardActionHandler?    | Keyboard action handler                 | null                                                    | No       |
| interactionSource   | MutableInteractionSource? | Interaction source                      | null                                                    | No       |

### TextFieldPreferenceDefaults Object

The TextFieldPreferenceDefaults object provides default values for the TextFieldPreference component.

#### `textFieldPreferenceColors()` factory

| Parameter                | Type  | Description                     | Default                                                |
| ------------------------ | ----- | ------------------------------- | ------------------------------------------------------ |
| textColor                | Color | Text color                      | MiuixTheme.colorScheme.onBackground                    |
| disabledTextColor        | Color | Text color when disabled        | MiuixTheme.colorScheme.disabledOnSecondaryVariant      |
| placeholderColor         | Color | Placeholder color               | MiuixTheme.colorScheme.onBackground.copy(alpha = 0.5f) |
| disabledPlaceholderColor | Color | Placeholder color when disabled | MiuixTheme.colorScheme.disabledOnSecondaryVariant      |
| cursorColor              | Color | Cursor color                    | MiuixTheme.colorScheme.primary                         |

## Advanced Usage

### Number Input

```kotlin
val portState = rememberTextFieldState()

TextFieldPreference(
    state = portState,
    title = "Port",
    placeholder = "8080",
    inputTransformation = InputTransformation.maxLengthReject(5),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
)
```

### Multiple Inputs

```kotlin
val focusManager = LocalFocusManager.current
val addressState = rememberTextFieldState()
val routerState = rememberTextFieldState()

Card {
    TextFieldPreference(
        state = addressState,
        title = "IP Address",
        placeholder = "192.168.1.128",
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
    TextFieldPreference(
        state = routerState,
        title = "Router",
        placeholder = "192.168.1.1",
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { focusManager.clearFocus() }
    )
}
```

### Custom Colors

```kotlin
val textState = rememberTextFieldState()

TextFieldPreference(
    state = textState,
    title = "Custom Colors",
    titleColor = BasicComponentDefaults.titleColor(
        color = MiuixTheme.colorScheme.primary
    ),
    placeholder = "Please enter content",
    colors = TextFieldPreferenceDefaults.textFieldPreferenceColors(
        textColor = MiuixTheme.colorScheme.primary
    )
)
```
