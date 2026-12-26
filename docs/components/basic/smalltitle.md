# SmallTitle

`SmallTitle` is a basic title component in Miuix used to create small-sized title text. It follows Miuix's design style with preset font size, weight, and padding.

<div style="position: relative; height: 160px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=smallTitle" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

SmallTitle component can be used to display small title text:

```kotlin
SmallTitle(
    text = "Small Title"
)
```

## Customization

### Custom Color

```kotlin
SmallTitle(
    text = "Small Title with Custom Color",
    style = MiuixStyle {
        contentColor(Color.Red)
    }
)
```

### Custom Padding

```kotlin
SmallTitle(
    text = "Small Title with Custom Padding",
    style = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 4.dp)
    }
)
```

## Properties

::: tip Styles System
`SmallTitle` resolves visual styling through the unified [Styles System](/guide/styles) (`SmallTitleDefaults.DefaultStyle` → `MiuixTheme.styles.smallTitle` → `style`). Legacy `textColor` and `insideMargin` overloads remain `@Deprecated` for one release.
:::

### SmallTitle Properties

| Property Name | Type       | Description                                                                                          | Default Value | Required |
| ------------- | ---------- | ---------------------------------------------------------------------------------------------------- | ------------- | -------- |
| text          | String     | Text content to display                                                                              | -             | Yes      |
| modifier      | Modifier   | Modifier applied to component                                                                        | Modifier      | No       |
| style         | MiuixStyle | Style overrides merged on top of `SmallTitleDefaults.DefaultStyle` and `MiuixTheme.styles.smallTitle` | MiuixStyle    | No       |

### SmallTitleDefaults Object

The SmallTitleDefaults object provides default values and styles for SmallTitle components.

#### Constants

| Constant Name | Type          | Description                                              | Default Value              |
| ------------- | ------------- | -------------------------------------------------------- | -------------------------- |
| DefaultStyle  | MiuixStyle    | Default style with `onBackgroundVariant` text and padding | `MiuixStyle { ... }`       |
| InsideMargin  | PaddingValues | Component internal padding                               | PaddingValues(28.dp, 8.dp) |

## Advanced Usage

### Using with Other Components

```kotlin
var checked by remember { mutableStateOf(false) }

Column {
    SmallTitle(text = "Settings")
    Card(
        modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
    ) {
        SwitchPreference(
            title = "Bluetooth",
            checked = checked,
            onCheckedChange = { checked = it }
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 12.dp)
    )
    SmallTitle(text = "Advanced Settings")
    // Other settings items
}
```

### Custom Styling

```kotlin
SmallTitle(
    text = "Fully Customized Style",
    modifier = Modifier.fillMaxWidth(),
    style = MiuixStyle {
        background(Color.LightGray)
        contentColor(Color.Blue)
        contentPadding(horizontal = 32.dp, vertical = 12.dp)
    }
)
```
