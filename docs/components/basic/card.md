# Card

`Card` is a basic container component in Miuix, used to hold related content and actions. It provides a card container with Miuix style, suitable for scenarios such as information display and content grouping. Supports both static display and interactive modes.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=card" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.utils.PressFeedbackType // If using interactive card
```

## Basic Usage

The Card component can be used to wrap and organize content (static card):

```kotlin
Card {
    Text("This is card content")
}
```

## Properties

### Card Properties

| Property Name     | Type                               | Description                                                                        | Default Value          | Required | Applies To  |
| ----------------- | ---------------------------------- | ---------------------------------------------------------------------------------- | ---------------------- | -------- | ----------- |
| modifier          | Modifier                           | Modifier applied to the card                                                       | Modifier               | No       | All         |
| style             | MiuixStyle                         | Style overrides merged on top of `CardDefaults.DefaultStyle` and `MiuixTheme.styles.card` | MiuixStyle             | No       | All         |
| pressFeedbackType | PressFeedbackType                  | Feedback type when pressed                                                         | PressFeedbackType.None | No       | Interactive |
| showIndication    | Boolean                            | Show indication on interaction                                                     | false                  | No       | Interactive |
| holdDownState     | Boolean                            | Whether the card is in the hold-down state                                         | false                  | No       | Interactive |
| onClick           | (() -> Unit)?                      | Callback when clicked                                                              | null                   | No       | Interactive |
| onLongPress       | (() -> Unit)?                      | Callback when long pressed                                                         | null                   | No       | Interactive |
| content           | @Composable ColumnScope.() -> Unit | Composable function for card content area                                          | -                      | Yes      | All         |

::: tip Styles System
`Card` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.card`), supporting `background`, `contentColor`, `cornerRadius`, `contentPadding`, `border`, and interactive states (`pressed`, `hovered`, `focused`, `holdDown`). Legacy `cornerRadius`, `insideMargin`, and `colors` overloads remain `@Deprecated` for one release.
:::

### CardDefaults Object

The `CardDefaults` object provides default dimensions and built-in style for the card component.

#### Constants

| Constant Name | Type          | Description                                                        | Default Value               |
| ------------- | ------------- | ------------------------------------------------------------------ | --------------------------- |
| CornerRadius  | Dp            | Default corner radius of the card                                  | 16.dp                       |
| InsideMargin  | PaddingValues | Default inner padding of the card                                  | PaddingValues(0.dp)         |
| DefaultStyle  | MiuixStyle    | Built-in default style (`background`, `contentColor`, `cornerRadius`, `clip`, `contentPadding`) | `CardDefaults.DefaultStyle` |

#### Methods *(Deprecated)*

| Method Name     | Type       | Description                                                                    |
| --------------- | ---------- | ------------------------------------------------------------------------------ |
| defaultColors() | CardColors | *(Deprecated)* Use `CardDefaults.DefaultStyle` with `Card(style = ...)` instead |

### CardColors Class *(Deprecated)*

*(Deprecated)* Use `MiuixStyle` with `Card(style = ...)` instead.

| Property Name | Type  | Description                      |
| ------------- | ----- | -------------------------------- |
| color         | Color | Default background color of card |
| contentColor  | Color | Default content color of card    |

## Advanced Usage

### Custom Style Card

```kotlin
Card(
    style = MiuixStyle {
        cornerRadius(8.dp)
        contentPadding(16.dp)
        background(colors.primaryVariant)
    },
) {
    Text("Custom Style Card")
}
```

### Content-Rich Card

```kotlin
Card(
    modifier = Modifier.padding(16.dp),
    style = MiuixStyle {
        contentPadding(16.dp)
    },
) {
    Text(
        text = "Card Title",
        style = MiuixTheme.textStyles.title2,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "This is a detailed description of the card, which can contain multiple lines of text.",
    )
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        TextButton(
            text = "Cancel",
            onClick = { /* Handle cancel event */ },
        )
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(
            text = "Confirm",
            style = ButtonDefaults.PrimaryStyle,
            onClick = { /* Handle confirm event */ },
        )
    }
}
```

### Cards in a List

```kotlin
val listCardStyle = MiuixStyle {
    contentPadding(16.dp)
}

LazyColumn {
    items(5) { index ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            style = listCardStyle,
        ) {
            Text("List Item ${index + 1}")
        }
    }
}
```

### Interactive Card

```kotlin
Card(
    modifier = Modifier.padding(16.dp),
    pressFeedbackType = PressFeedbackType.Sink, // Set press feedback to sink effect
    showIndication = true, // Show indication on click
    onClick = {/* Handle click event */ },
    onLongPress = {/* Handle long press event */ }
) {
    Text("Interactive Card")
}
```
