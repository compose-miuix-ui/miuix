# IconButton

`IconButton` is a button component in Miuix used for providing auxiliary interaction points. They are typically used in scenarios that require compact buttons, such as toolbars or image lists.

<div style="position: relative; height: 160px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=iconButton" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

The IconButton component can be used to trigger actions or events:

```kotlin
IconButton(
    onClick = { /* Handle click event */ }
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites"
    )
}
```

## Component States

### Disabled State

```kotlin
IconButton(
    onClick = { /* Handle click event */ },
    enabled = false
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites"
    )
}
```

### Hold Down State

IconButton supports controlling the hold down state through the `holdDownState` parameter, typically used for visual feedback when displaying pop-up dialogs:

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    IconButton(
        onClick = { showDialog = true },
        holdDownState = showDialog
    ) {
        Icon(
            imageVector = MiuixIcons.Favorites,
            contentDescription = "Favorites"
        )
    }
    // Define dialog elsewhere
    OverlayDialog(
        title = "Dialog",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        // Dialog content
    }
}
```

## Properties

### IconButton Properties

| Property Name     | Type                      | Description                                                                                     | Default Value           | Required |
| ----------------- | ------------------------- | ----------------------------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                | Callback triggered on button click                                                              | -                       | Yes      |
| modifier          | Modifier                  | Modifier applied to the button                                                                  | Modifier                | No       |
| enabled           | Boolean                   | Whether button is clickable                                                                     | true                    | No       |
| holdDownState     | Boolean                   | Whether button is held down                                                                     | false                   | No       |
| style             | MiuixStyle                | Style overrides merged on top of `IconButtonDefaults.DefaultStyle` and `MiuixTheme.styles.iconButton` | MiuixStyle              | No       |
| interactionSource | MutableInteractionSource? | Optional hoisted interaction source for observing interactions                                  | null                    | No       |
| indication        | Indication?               | Indication shown when interacted with                                                           | LocalIndication.current | No       |
| content           | @Composable () -> Unit    | Button content, typically an `Icon`                                                             | -                       | Yes      |

::: tip Styles System
`IconButton` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.iconButton`). Customize background, content color, minimum size, corner radius, padding, and interactive states (`pressed`, `hovered`, `focused`, `disabled`, `holdDown`) via `style = MiuixStyle { ... }`. Legacy `backgroundColor`, `cornerRadius`, `minHeight`, and `minWidth` overloads remain `@Deprecated` for one release.
:::

### IconButtonDefaults Object

The `IconButtonDefaults` object provides default dimensions and built-in style for `IconButton`.

#### Constants

| Constant Name | Type       | Description                                                                   | Default Value                     |
| ------------- | ---------- | ----------------------------------------------------------------------------- | --------------------------------- |
| MinWidth      | Dp         | Default minimum button width                                                  | 40.dp                             |
| MinHeight     | Dp         | Default minimum button height                                                 | 40.dp                             |
| CornerRadius  | Dp         | Default button corner radius                                                  | 40.dp                             |
| DefaultStyle  | MiuixStyle | Built-in default style (40.dp circular transparent container with clip)       | `IconButtonDefaults.DefaultStyle` |

## Advanced Usage

### Custom Background Color

```kotlin
IconButton(
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        background(Color.LightGray.copy(alpha = 0.3f))
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### Custom Size and Corner Radius

```kotlin
IconButton(
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        minSize(width = 48.dp, height = 48.dp)
        cornerRadius(12.dp)
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### Using with Other Components

```kotlin
Surface {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { /* Handle click event */ }
        ) {
            Icon(
                imageVector = MiuixIcons.Add,
                tint = MiuixTheme.colorScheme.onBackground,
                contentDescription = "Add"
            )
        }
        Text("Add New Item")
    }
}
```

### Dynamic Icon Button

```kotlin
var isLiked by remember { mutableStateOf(false) }

IconButton(
    onClick = { isLiked = !isLiked }
) {
    Icon(
        imageVector = if (isLiked) MiuixIcons.FavoritesFill else MiuixIcons.Favorites,
        contentDescription = if (isLiked) "Like" else "Unlike",
        tint = if (isLiked) Color.Red else MiuixTheme.colorScheme.onBackground
    )
}
```
