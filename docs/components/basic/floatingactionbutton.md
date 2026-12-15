# FloatingActionButton

`FloatingActionButton` is a floating button component in Miuix, typically used to display the most important or frequently used actions on a page. It usually floats above the interface with a prominent visual effect for quick user access.

This component is typically used in conjunction with the `Scaffold` component to maintain consistent layout and behavior across different pages in the application.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=floatingActionButton" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingActionButtonDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyle
```

## Basic Usage

The FloatingActionButton component can be used to trigger important actions:

```kotlin
FloatingActionButton(
    onClick = { /* Handle click event */ }
) {
    Icon(
        imageVector = MiuixIcons.Add,
        contentDescription = "Add"
    )
}
```

## Component States

### Disabled State

```kotlin
FloatingActionButton(
    onClick = { /* Handle click event */ },
    enabled = false,
) {
    Icon(
        imageVector = MiuixIcons.Add,
        contentDescription = "Add",
    )
}
```

## Properties

### FloatingActionButton Properties

| Property Name     | Type                      | Description                                                                                                       | Default Value           | Required |
| ----------------- | ------------------------- | ----------------------------------------------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                | Callback triggered when clicked                                                                                   | -                       | Yes      |
| modifier          | Modifier                  | Modifier applied to the button                                                                                    | Modifier                | No       |
| enabled           | Boolean                   | Whether the button is clickable                                                                                   | true                    | No       |
| style             | MiuixStyle                | Style overrides merged on top of `FloatingActionButtonDefaults.DefaultStyle` and `MiuixTheme.styles.floatingActionButton` | MiuixStyle              | No       |
| interactionSource | MutableInteractionSource? | Optional hoisted interaction source for observing interactions                                                    | null                    | No       |
| indication        | Indication?               | Indication shown when interacted with                                                                             | LocalIndication.current | No       |
| content           | @Composable () -> Unit    | Composable content of the button; descendant Miuix `Icon` and `Text` inherit `contentColor`                       | -                       | Yes      |

::: tip Styles System
`FloatingActionButton` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.floatingActionButton`). Customize background, content color, corner radius, minimum size, shadow (`dropShadow`), padding, and interactive states (`pressed`, `hovered`, `focused`, `disabled`) via `style = MiuixStyle { ... }`. Legacy `shape`, `containerColor`, `shadowElevation`, `minWidth`, and `minHeight` overloads remain `@Deprecated` for one release.
:::

### FloatingActionButtonDefaults Object

The `FloatingActionButtonDefaults` object provides default dimensions and built-in style for `FloatingActionButton`.

#### Constants

| Constant Name   | Type       | Description                                                                        | Default Value                               |
| --------------- | ---------- | ---------------------------------------------------------------------------------- | ------------------------------------------- |
| MinWidth        | Dp         | Default minimum width of the button                                                | 60.dp                                       |
| MinHeight       | Dp         | Default minimum height of the button                                               | 60.dp                                       |
| CornerRadius    | Dp         | Default corner radius of the button (circular at default bounds)                   | 30.dp                                       |
| ShadowElevation | Dp         | Default shadow elevation of the button                                             | 4.dp                                        |
| DefaultStyle    | MiuixStyle | Built-in default style (size, circular corner radius, primary colors, shadow, disabled state) | `FloatingActionButtonDefaults.DefaultStyle` |

## Advanced Usage

### Custom Color

```kotlin
FloatingActionButton(
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        background(Color.Red)
        contentColor(Color.White)
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### Extended Floating Action Button

```kotlin
FloatingActionButton(
    onClick = { /* Handle click event */ },
    style = MiuixStyle {
        cornerRadius(16.dp)
        minWidth(120.dp)
        contentPadding(horizontal = 16.dp)
    },
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = MiuixIcons.Add,
            contentDescription = "Add",
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add")
    }
}
```

### Floating Action Button with Scaffold

```kotlin
Scaffold(
    floatingActionButton = {
        FloatingActionButton(
            onClick = { /* Handle click event */ }
        ) {
            Icon(
                imageVector = MiuixIcons.Add,
                contentDescription = "Add"
            )
        }
    },
    floatingActionButtonPosition = FabPosition.End
) { paddingValues ->
    // Content area needs to consider padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        // ...
    }
}
```

### Animated Floating Action Button

```kotlin
var expanded by remember { mutableStateOf(false) }
val animatedSize by animateDpAsState(
    targetValue = if (expanded) 65.dp else 60.dp,
    label = "FAB size animation",
)

FloatingActionButton(
    onClick = { expanded = !expanded },
    style = rememberMiuixStyle(animatedSize) {
        minSize(width = animatedSize, height = animatedSize)
    },
) {
    Icon(
        imageVector = if (expanded) MiuixIcons.Remove else MiuixIcons.Add,
        contentDescription = if (expanded) "Remove" else "Add",
    )
}
```
