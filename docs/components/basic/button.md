# Button

`Button` is a basic interactive component in Miuix, used to trigger actions or events. It provides multiple style options, including primary buttons, secondary buttons, and text buttons.

<div style="position: relative; height: 200px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=button" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

The Button component can be used to trigger actions or events:

```kotlin
Button(
    onClick = { /* Handle click event */ }
) {
    Text("Button")
}
```

## Button Types

Miuix provides various types of buttons suitable for different scenarios and levels of importance:

### Primary Button

```kotlin
Button(
    onClick = { /* Handle click event */ },
    style = ButtonDefaults.PrimaryStyle,
) {
    Text("Primary Button")
}
```

### Secondary Button

```kotlin
Button(
    onClick = { /* Handle click event */ },
    style = ButtonDefaults.DefaultStyle,
) {
    Text("Secondary Button")
}
```

### Text Button

```kotlin
TextButton(
    text = "Text Button",
    onClick = { /* Handle click event */ }
)
```

## Component States

### Disabled State

```kotlin
Button(
    onClick = { /* Handle click event */ },
    enabled = false
) {
    Text("Disabled Button")
}
```

## Properties

### Button Properties

| Property Name     | Type                            | Description                                                                             | Default Value           | Required |
| ----------------- | ------------------------------- | --------------------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                      | Callback triggered on click                                                             | -                       | Yes      |
| modifier          | Modifier                        | Modifier applied to the button                                                          | Modifier                | No       |
| enabled           | Boolean                         | Whether the button is clickable                                                         | true                    | No       |
| style             | MiuixStyle                      | Style overrides merged on top of `ButtonDefaults.DefaultStyle` and `MiuixTheme.styles.button` | MiuixStyle              | No       |
| interactionSource | MutableInteractionSource?       | Interaction source for the button                                                       | null                    | No       |
| indication        | Indication?                     | Indication for click interactions                                                       | LocalIndication.current | No       |
| content           | @Composable RowScope.() -> Unit | Composable function for button content                                                  | -                       | Yes      |

### TextButton Properties

| Property Name     | Type                      | Description                                                                             | Default Value                       | Required |
| ----------------- | ------------------------- | --------------------------------------------------------------------------------------- | ----------------------------------- | -------- |
| text              | String                    | Text displayed on the button                                                            | -                                   | Yes      |
| onClick           | () -> Unit                | Callback triggered on click                                                             | -                                   | Yes      |
| modifier          | Modifier                  | Modifier applied to the button                                                          | Modifier                            | No       |
| enabled           | Boolean                   | Whether the button is clickable                                                         | true                                | No       |
| style             | MiuixStyle                | Style overrides merged on top of `ButtonDefaults.DefaultStyle` and `MiuixTheme.styles.button` | MiuixStyle                          | No       |
| textStyle         | TextStyle?                | Optional override text style for the button label                                       | null (MiuixTheme.textStyles.button) | No       |
| interactionSource | MutableInteractionSource? | Interaction source for the button                                                       | null                                | No       |
| indication        | Indication?               | Indication for click interactions                                                       | LocalIndication.current             | No       |

::: tip Styles System
`Button` and `TextButton` use the unified [Styles System](/guide/styles) (`MiuixTheme.styles.button`). Pass `ButtonDefaults.PrimaryStyle` for primary buttons or customize colors, corner radius, size, padding, and interactive states (`pressed`, `hovered`, `focused`, `disabled`) via `style = MiuixStyle { ... }`. Legacy `colors`, `cornerRadius`, `minWidth`, `minHeight`, and `insideMargin` overloads remain `@Deprecated` for one release.
:::

### ButtonDefaults Object

The `ButtonDefaults` object provides default dimensions and preset styles for button components.

#### Constants

| Constant Name | Type          | Description                                                 | Default Value                                       |
| ------------- | ------------- | ----------------------------------------------------------- | --------------------------------------------------- |
| MinWidth      | Dp            | Default minimum width of the button                         | 58.dp                                               |
| MinHeight     | Dp            | Default minimum height of the button                        | 40.dp                                               |
| CornerRadius  | Dp            | Default corner radius of the button                         | 16.dp                                               |
| InsideMargin  | PaddingValues | Default internal padding of the button                      | PaddingValues(horizontal = 16.dp, vertical = 13.dp) |
| DefaultStyle  | MiuixStyle    | Built-in default style matching standard secondary buttons  | `ButtonDefaults.DefaultStyle`                       |
| PrimaryStyle  | MiuixStyle    | Primary-accent preset style matching Miuix primary buttons  | `ButtonDefaults.PrimaryStyle`                       |

#### Methods *(Deprecated)*

| Method Name               | Type             | Description                                                                        |
| ------------------------- | ---------------- | ---------------------------------------------------------------------------------- |
| buttonColors()            | ButtonColors     | *(Deprecated)* Use `ButtonDefaults.DefaultStyle` with `Button(style = ...)`        |
| buttonColorsPrimary()     | ButtonColors     | *(Deprecated)* Use `ButtonDefaults.PrimaryStyle` with `Button(style = ...)`        |
| textButtonColors()        | TextButtonColors | *(Deprecated)* Use `ButtonDefaults.DefaultStyle` with `TextButton(style = ...)`    |
| textButtonColorsPrimary() | TextButtonColors | *(Deprecated)* Use `ButtonDefaults.PrimaryStyle` with `TextButton(style = ...)`    |

`ButtonColors` and `TextButtonColors` are also `@Deprecated`; use `MiuixStyle` instead.

## Advanced Usage

### Button with Icon

```kotlin
Button(
    onClick = { /* Handle click event */ }
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites"
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text("Button with Icon")
}
```

### Custom Style Button

```kotlin
Button(
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        background(Color.Red.copy(alpha = 0.7f))
        cornerRadius(8.dp)
    },
) {
    Text("Custom Button")
}
```

### Loading State Button

```kotlin
var isLoading by remember { mutableStateOf(false) }
val scope = rememberCoroutineScope()

Button(
    onClick = {
        isLoading = true
        // Simulate operation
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
    Text("Submit")
}
```
