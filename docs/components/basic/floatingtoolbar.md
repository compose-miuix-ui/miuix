# FloatingToolbar

`FloatingToolbar` is a floating toolbar component in Miuix that renders its content within a container with a rounded background, arranged either horizontally or vertically. The actual placement on the screen is handled by the parent component, typically `Scaffold`.

This component is usually used in conjunction with `Scaffold`, placed in a specific position on the page to provide quick actions or display information.

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=floatingToolbar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.ToolbarPosition // Used for Scaffold
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

```kotlin
Scaffold(
    floatingToolbar = {
        FloatingToolbar {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) { // or Column
                IconButton(onClick = { /* Action 1 */ }) {
                    Icon(MiuixIcons.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = { /* Action 2 */ }) {
                    Icon(MiuixIcons.Delete, contentDescription = "Delete")
                }
            }
        }
    },
    floatingToolbarPosition = ToolbarPosition.BottomCenter // Set the position
)
```

## Properties

### FloatingToolbar Properties

| Property Name  | Type                   | Description                                                                                                 | Default Value                          | Required |
| -------------- | ---------------------- | ----------------------------------------------------------------------------------------------------------- | -------------------------------------- | -------- |
| modifier       | Modifier               | Modifier applied to the toolbar                                                                             | Modifier                               | No       |
| showDivider    | Boolean                | Show divider border around the toolbar                                                                      | false                                  | No       |
| outSidePadding | PaddingValues          | Padding outside the toolbar                                                                                 | FloatingToolbarDefaults.OutSidePadding | No       |
| style          | MiuixStyle             | Style overrides merged on top of `FloatingToolbarDefaults.DefaultStyle` and `MiuixTheme.styles.floatingToolbar` | MiuixStyle                             | No       |
| content        | @Composable () -> Unit | Composable content area of the toolbar                                                                      | -                                      | Yes      |

::: tip Styles System
`FloatingToolbar` uses the unified [Styles System](/guide/styles) (`MiuixTheme.styles.floatingToolbar`). Customize background, corner radius, shadow (`dropShadow`), border, content padding, and content color via `style = MiuixStyle { ... }`. Legacy `color`, `cornerRadius`, and `shadowElevation` overloads remain `@Deprecated` for one release.
:::

### FloatingToolbarDefaults Object

| Property Name  | Type                    | Description                                                                             | Value                                    |
| -------------- | ----------------------- | --------------------------------------------------------------------------------------- | ---------------------------------------- |
| CornerRadius   | Dp                      | Default corner radius                                                                   | 50.dp                                    |
| OutSidePadding | PaddingValues           | Default outside padding                                                                 | PaddingValues(12.dp, 8.dp)               |
| DefaultStyle   | MiuixStyle              | Built-in default style (`background`, `cornerRadius`, `clip`, `dropShadow`)             | `FloatingToolbarDefaults.DefaultStyle`   |
| defaultColor() | @Composable () -> Color | *(Deprecated)* Default background color; use `FloatingToolbarDefaults.DefaultStyle` instead | MiuixTheme.colorScheme.surfaceContainer  |

### ToolbarPosition (for Scaffold)

Please refer to the `ToolbarPosition` options in the [Scaffold](./scaffold#toolbarposition-options) documentation.

## Advanced Usage

### Custom Styles

```kotlin
FloatingToolbar(
    outSidePadding = PaddingValues(24.dp),
    showDivider = false,
    style = MiuixStyle {
        background(colors.primaryContainer)
        contentColor(colors.onPrimaryContainer)
        cornerRadius(16.dp)
    },
) {
    Row(
        modifier = Modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { // or Column
        IconButton(onClick = { /* Action 1 */ }) {
            Icon(MiuixIcons.Edit, contentDescription = "Edit")
        }
        IconButton(onClick = { /* Action 2 */ }) {
            Icon(MiuixIcons.Delete, contentDescription = "Delete")
        }
    }
}
```

### Vertically Arranged Content

```kotlin
FloatingToolbar {
    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = { /* Action 1 */ }) {
            Icon(MiuixIcons.Edit, contentDescription = "Edit")
        }
        IconButton(onClick = { /* Action 2 */ }) {
            Icon(MiuixIcons.Delete, contentDescription = "Delete")
        }
    }
}
```

### Changing Position with Scaffold

```kotlin
Scaffold(
    floatingToolbar = {
        FloatingToolbar {
            // toolbar content
        }
    },
    floatingToolbarPosition = ToolbarPosition.CenterEnd // Place centered on the right edge
)
```
