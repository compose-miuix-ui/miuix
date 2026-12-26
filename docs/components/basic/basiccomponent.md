# BasicComponent

`BasicComponent` is a foundational standard component in Miuix. It provides customizable content areas on the start and end sides, along with a title and summary, making it suitable for building list items, settings items, and other UI elements.

This project builds upon it to provide some extended components, enabling developers to quickly create UI components that conform to design specifications. See the usage of [Extended Components](../#extended-components) for details.

<div style="position: relative; height: 350px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=basicComponent" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

The BasicComponent can be used to display title and summary information:

```kotlin
BasicComponent(
    title = "Setting Item Title",
    summary = "This is the description text for the setting item"
)
```

## Component Variants

### Clickable Component

```kotlin
BasicComponent(
    title = "Wi-Fi",
    summary = "Connected to MIUI-WiFi",
    onClick = { /* Handle click event */ }
)
```

### With Start Icon

```kotlin
BasicComponent(
    title = "Nickname",
    summary = "A brief introduction",
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Contacts,
            contentDescription = "Avatar Icon",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    onClick = { /* Handle click event */ }
)
```

### With End Actions

```kotlin
var isFlightMode by remember { mutableStateOf(false) }

BasicComponent(
    title = "Flight Mode",
    endActions = {
        Switch(
            checked = isFlightMode,
            onCheckedChange = { isFlightMode = it }
        )
    }
)
```

### Custom Content Variant

In addition to the title and summary variant, BasicComponent also provides an overload that accepts custom content. This is useful when you want full control over the layout inside the component while still reusing the container and interactions:

```kotlin
BasicComponent(
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Contacts,
            contentDescription = "Avatar Icon",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    endActions = {
        Text("Details")
    }
) {
    Text(
        text = "Custom Title",
        style = MiuixTheme.textStyles.headline1
    )
    Text(
        text = "Custom content description",
        style = MiuixTheme.textStyles.body2
    )
}
```

## Component States

### Disabled State

```kotlin
BasicComponent(
    title = "Mobile Network",
    summary = "SIM card not inserted",
    enabled = false
)
```

## Properties

### BasicComponent Properties (title and summary variant)

| Property Name     | Type                               | Description                                                                                             | Default Value | Required |
| ----------------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------- | ------------- | -------- |
| modifier          | Modifier                           | Modifier for the component                                                                              | Modifier      | No       |
| title             | String?                            | Title of the component                                                                                  | null          | No       |
| summary           | String?                            | Summary of the component                                                                                | null          | No       |
| startAction       | @Composable (() -> Unit)?          | Composable content on the start side of the component                                                   | null          | No       |
| endActions        | @Composable (RowScope.() -> Unit)? | Composable content on the end side of the component                                                     | null          | No       |
| bottomAction      | @Composable (() -> Unit)?          | Composable content at the bottom of the component                                                       | null          | No       |
| onClick           | (() -> Unit)?                      | Callback triggered when the component is clicked                                                        | null          | No       |
| onClickLabel      | String?                            | Accessibility label describing the click action                                                         | null          | No       |
| role              | Role?                              | Semantic role for accessibility services                                                                | null          | No       |
| holdDownState     | Boolean                            | Shows pressed feedback even without `onClick`                                                           | false         | No       |
| enabled           | Boolean                            | Whether the component is enabled                                                                        | true          | No       |
| style             | MiuixStyle                         | Style overrides merged on top of `BasicComponentDefaults.DefaultStyle` and `MiuixTheme.styles.basicComponent` | MiuixStyle    | No       |
| interactionSource | MutableInteractionSource?          | Interaction source of the component                                                                     | null          | No       |

### BasicComponent Properties (custom content variant)

| Property Name     | Type                               | Description                                                                                             | Default Value | Required |
| ----------------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------- | ------------- | -------- |
| modifier          | Modifier                           | Modifier for the component                                                                              | Modifier      | No       |
| startAction       | @Composable (() -> Unit)?          | Composable content on the start side of the component                                                   | null          | No       |
| endActions        | @Composable (RowScope.() -> Unit)? | Composable content on the end side of the component                                                     | null          | No       |
| bottomAction      | @Composable (() -> Unit)?          | Composable content at the bottom of the component                                                       | null          | No       |
| onClick           | (() -> Unit)?                      | Callback triggered when the component is clicked                                                        | null          | No       |
| onClickLabel      | String?                            | Accessibility label describing the click action                                                         | null          | No       |
| role              | Role?                              | Semantic role for accessibility services                                                                | null          | No       |
| holdDownState     | Boolean                            | Shows pressed feedback even without `onClick`                                                           | false         | No       |
| enabled           | Boolean                            | Whether the component is enabled                                                                        | true          | No       |
| style             | MiuixStyle                         | Style overrides merged on top of `BasicComponentDefaults.DefaultStyle` and `MiuixTheme.styles.basicComponent` | MiuixStyle    | No       |
| interactionSource | MutableInteractionSource?          | Interaction source of the component                                                                     | null          | No       |
| content           | @Composable ColumnScope.() -> Unit | Composable content of the component                                                                     | -             | Yes      |

::: tip Styles System
`BasicComponent` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.basicComponent`). The root scope configures container padding (`contentPadding`), sizing (`minHeight`), background/border, and interactive states (`pressed`, `hovered`, `focused`, `disabled`, `holdDown`), while `part(BasicComponentDefaults.TitlePart)` and `part(BasicComponentDefaults.SummaryPart)` style the title and summary text. Legacy `titleColor`, `summaryColor`, and `insideMargin` overloads remain `@Deprecated` for one release.
:::

### BasicComponentDefaults Object

The `BasicComponentDefaults` object provides default values, part keys, and built-in style for `BasicComponent`.

#### BasicComponentDefaults Constants

| Constant Name | Type              | Description                                                           | Default Value                          |
| ------------- | ----------------- | --------------------------------------------------------------------- | -------------------------------------- |
| TitlePart     | MiuixStylePartKey | Sub-part key targeting the title text inside `BasicComponent`         | `MiuixStylePartKey("BasicComponent.Title")`   |
| SummaryPart   | MiuixStylePartKey | Sub-part key targeting the summary text inside `BasicComponent`       | `MiuixStylePartKey("BasicComponent.Summary")` |
| InsideMargin  | PaddingValues     | Default internal padding of the component                             | `PaddingValues(16.dp)`                 |
| MinHeight     | Dp                | Default minimum height of the component                               | `56.dp`                                |
| DefaultStyle  | MiuixStyle        | Built-in default style (minimum height, padding, title/summary parts) | `BasicComponentDefaults.DefaultStyle`  |

#### BasicComponentDefaults Methods

| Method Name    | Type                 | Description                                                                                      |
| -------------- | -------------------- | ------------------------------------------------------------------------------------------------ |
| titleColor()   | BasicComponentColors | *(Deprecated)* Creates title color configuration; use `BasicComponentDefaults.TitlePart` instead |
| summaryColor() | BasicComponentColors | *(Deprecated)* Creates summary color configuration; use `BasicComponentDefaults.SummaryPart` instead |

### BasicComponentColors Class *(Deprecated)*

*(Deprecated)* Use `MiuixStyle` with `BasicComponentDefaults.TitlePart` and `BasicComponentDefaults.SummaryPart` instead.

| Property Name | Type  | Description             |
| ------------- | ----- | ----------------------- |
| color         | Color | Color in normal state   |
| disabledColor | Color | Color in disabled state |

## Advanced Usage

### Complex Layout Component

```kotlin
BasicComponent(
    title = "Volume",
    summary = "Media Volume: 70%",
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Play,
            contentDescription = "Volume Icon",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    endActions = {
        IconButton(onClick = { /* Decrease volume */ }) {
            Icon(
                imageVector = MiuixIcons.Remove,
                contentDescription = "Decrease Volume",
                tint = MiuixTheme.colorScheme.onBackground
            )
        }
        Text("70%")
        IconButton(onClick = { /* Increase volume */ }) {
            Icon(
                imageVector = MiuixIcons.Add,
                contentDescription = "Increase Volume",
                tint = MiuixTheme.colorScheme.onBackground
            )
        }
    }
)
```

### Custom Style Component

```kotlin
BasicComponent(
    title = "Custom Component",
    summary = "Using custom colors",
    style = MiuixStyle {
        contentPadding(horizontal = 24.dp, vertical = 12.dp)
        part(BasicComponentDefaults.TitlePart) {
            contentColor(Color.Blue)
            disabled {
                contentColor(Color.Gray)
            }
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(Color.DarkGray)
            disabled {
                contentColor(Color.LightGray)
            }
        }
    },
    onClick = { /* Handle option click */ },
)
```

### Usage in a List

```kotlin
val options = listOf("Option 1", "Option 2", "Option 3", "Option 4")

Column {
    options.forEach { option ->
        BasicComponent(
            title = option,
            onClick = { /* Handle option click */ }
        )
    }
}
```
