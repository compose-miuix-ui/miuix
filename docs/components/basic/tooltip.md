#! /usr/bin/env markdown

# Tooltip

`Tooltip` is a component in Miuix that briefly describes an anchor element. Following Material 3, a single `TooltipBox` anchors a tooltip to its content; you fill its `tooltip` slot with a `PlainTooltip` (a short inverse-surface label) or a `RichTooltip` (a surface-container card with an optional title and action). Tooltips are shown on hover (mouse) or long press (touch), or programmatically via `TooltipState`.

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=tooltip" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.PlainTooltip
import top.yukonga.miuix.kmp.basic.RichTooltip
import top.yukonga.miuix.kmp.basic.TooltipState
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.basic.TooltipDefaults
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## Basic Usage

The quickest way to label an icon-only control is the `text` convenience overload of `TooltipBox`:

```kotlin
TooltipBox(text = "Search") {
    IconButton(onClick = { /* ... */ }) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
            contentDescription = "Search",
        )
    }
}
```

## TooltipBox

`TooltipBox` anchors a tooltip to its `content`. Its `tooltip` slot is a `TooltipScope` lambda, filled with `PlainTooltip` or `RichTooltip`.

```kotlin
@Composable
fun TooltipBox(
    positionProvider: PopupPositionProvider,
    tooltip: @Composable TooltipScope.() -> Unit,
    state: TooltipState,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    enableUserInput: Boolean = true,
    content: @Composable () -> Unit,
)
```

| Parameter Name  | Type                                | Description                                                        | Default Value | Required |
| --------------- | ----------------------------------- | ----------------------------------------------------------------- | ------------- | -------- |
| positionProvider | PopupPositionProvider               | Positions the tooltip; see `TooltipDefaults.rememberTooltipPositionProvider` | -    | Yes      |
| tooltip         | @Composable TooltipScope.() -> Unit | The tooltip content (`PlainTooltip` / `RichTooltip`)              | -             | Yes      |
| state           | TooltipState                        | State controlling visibility                                      | -             | Yes      |
| modifier        | Modifier                            | Modifier applied to the anchor wrapper                            | Modifier      | No       |
| focusable       | Boolean                             | Whether the tooltip is focusable (true for interactive rich tooltips) | false    | No       |
| enableUserInput | Boolean                             | Whether hover / long press on the anchor shows the tooltip        | true          | No       |
| content         | @Composable () -> Unit              | The anchor content                                                | -             | Yes      |

```kotlin
TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
    tooltip = { PlainTooltip { Text("Add to favorites") } },
    state = rememberTooltipState(),
) {
    IconButton(onClick = { /* ... */ }) {
        Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok), contentDescription = "Add to favorites")
    }
}
```

## PlainTooltip

`PlainTooltip` is a short, non-interactive label rendered on the Miuix inverse surface. It is a `TooltipScope` extension, so it is used inside the `TooltipBox` `tooltip` slot.

::: tip Styles System
`PlainTooltip` and `RichTooltip` resolve visual styling through the unified [Styles System](/guide/styles) (`TooltipDefaults.PlainDefaultStyle` → `MiuixTheme.styles.plainTooltip` → `style`, and `TooltipDefaults.RichDefaultStyle` → `MiuixTheme.styles.richTooltip` → `style`). Legacy `cornerRadius`, `containerColor`, `contentColor`, `colors`, and `insideMargin` overloads remain `@Deprecated` for one release.
:::

```kotlin
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

| Parameter Name | Type                   | Description                                                                                             | Default Value                         | Required |
| -------------- | ---------------------- | ------------------------------------------------------------------------------------------------------- | ------------------------------------- | -------- |
| modifier       | Modifier               | Modifier applied to the tooltip                                                                         | Modifier                              | No       |
| caretShape     | Shape?                 | When non-null, draws a caret pointing at the anchor (`TooltipDefaults.caretShape()`)                    | null                                  | No       |
| maxWidth       | Dp                     | Maximum width of the tooltip                                                                            | TooltipDefaults.PlainTooltipMaxWidth  | No       |
| style          | MiuixStyle             | Style overrides merged on top of `TooltipDefaults.PlainDefaultStyle` and `MiuixTheme.styles.plainTooltip` | MiuixStyle                            | No       |
| content        | @Composable () -> Unit | Tooltip content, usually a short `Text`                                                                 | -                                     | Yes      |

By default the plain tooltip uses an inverse surface tone (a dark bubble in light theme, a light bubble in dark theme). Pass `caretShape = TooltipDefaults.caretShape()` to draw a caret pointing at the anchor; the default is caret-less.

## RichTooltip

`RichTooltip` is a persistent, interactive card with an optional title and action, rendered on a normal `surfaceContainer`. It is a `TooltipScope` extension.

```kotlin
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    text: @Composable () -> Unit,
)
```

| Parameter Name | Type                     | Description                                                                                                           | Default Value                        | Required |
| -------------- | ------------------------ | --------------------------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| modifier       | Modifier                 | Modifier applied to the tooltip                                                                                       | Modifier                             | No       |
| title          | (@Composable () -> Unit)? | Optional title shown above the body (styled via `TooltipDefaults.TitlePart`)                                          | null                                 | No       |
| action         | (@Composable () -> Unit)? | Optional action shown below the body (styled via `TooltipDefaults.ActionPart`)                                        | null                                 | No       |
| caretShape     | Shape?                   | When non-null, draws a caret pointing at the anchor (`TooltipDefaults.caretShape()`)                                  | null                                 | No       |
| maxWidth       | Dp                       | Maximum width of the tooltip                                                                                          | TooltipDefaults.RichTooltipMaxWidth  | No       |
| style          | MiuixStyle               | Style overrides merged on top of `TooltipDefaults.RichDefaultStyle` and `MiuixTheme.styles.richTooltip`               | MiuixStyle                           | No       |
| text           | @Composable () -> Unit   | Body content of the tooltip (inherits root `contentColor`)                                                            | -                                    | Yes      |

A rich tooltip is interactive, so set `focusable = true` on the `TooltipBox` (the convenience `RichTooltipBox` does this for you) so an outside tap dismisses it and its action is reachable.

```kotlin
val tooltipState = rememberTooltipState(isPersistent = true)
val scope = rememberCoroutineScope()

TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
    tooltip = {
        RichTooltip(
            title = { Text("What's new") },
            action = {
                TextButton(text = "Got it", onClick = { tooltipState.dismiss() })
            },
        ) {
            Text("Rich tooltips support a title, supporting text, and an action.")
        }
    },
    state = tooltipState,
    focusable = true,
) {
    IconButton(onClick = { scope.launch { tooltipState.show() } }) {
        Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok), contentDescription = "What's new")
    }
}
```

## TooltipState

`TooltipState` controls the tooltip's visibility. A global `MutatorMutex` keeps only one tooltip visible at a time.

```kotlin
@Stable
interface TooltipState {
    val transition: MutableTransitionState<Boolean>
    val isVisible: Boolean
    val isPersistent: Boolean
    suspend fun show(mutatePriority: MutatePriority = MutatePriority.Default)
    fun dismiss()
    fun onDispose()
}

@Composable
fun rememberTooltipState(
    initialIsVisible: Boolean = false,
    isPersistent: Boolean = false,
    mutatorMutex: MutatorMutex = BasicTooltipDefaults.GlobalMutatorMutex,
): TooltipState
```

| Parameter Name  | Type         | Description                                              | Default Value                      | Required |
| --------------- | ------------ | ------------------------------------------------------- | ---------------------------------- | -------- |
| initialIsVisible | Boolean     | Whether the tooltip is initially visible                | false                              | No       |
| isPersistent    | Boolean      | Whether the tooltip stays visible until dismissed       | false                              | No       |
| mutatorMutex    | MutatorMutex | Mutex ensuring only one tooltip shows at a time         | BasicTooltipDefaults.GlobalMutatorMutex | No  |

When `isPersistent` is false (plain tooltips), the tooltip is dismissed automatically after a short timeout. When true (rich tooltips), it stays until `dismiss()`, an outside tap, or a back press. `show()` is a suspend function, so call it from a coroutine (e.g. `scope.launch { state.show() }`).

## TooltipDefaults

`TooltipDefaults` provides position providers, default styles, sub-part keys, the caret, and dimension constants.

### Position provider

```kotlin
@Composable
fun TooltipDefaults.rememberTooltipPositionProvider(
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    spacingBetweenTooltipAndAnchor: Dp = TooltipDefaults.SpacingBetweenTooltipAndAnchor,
): PopupPositionProvider
```

`TooltipAnchorPosition` selects the preferred side: `Above`, `Below`, `Left`, `Right`, `Start`, `End`. The tooltip is centered on the cross axis and flips to the opposite side when there is not enough room.

### Styles and Sub-Parts

Customize tooltips by passing a `MiuixStyle` (merged on top of `TooltipDefaults.PlainDefaultStyle` / `TooltipDefaults.RichDefaultStyle` and `MiuixTheme.styles.plainTooltip` / `MiuixTheme.styles.richTooltip`):

```kotlin
// Plain tooltip
PlainTooltip(
    style = MiuixStyle {
        background(colors.primary)
        contentColor(colors.onPrimary)
        cornerRadius(10.dp)
    },
) {
    Text("Custom plain tooltip")
}

// Rich tooltip
RichTooltip(
    title = { Text("Tip") },
    style = MiuixStyle {
        background(colors.surfaceContainer)
        contentColor(colors.onSurfaceContainerVariant)
        part(TooltipDefaults.TitlePart) {
            contentColor(colors.onSurfaceContainer)
        }
        part(TooltipDefaults.ActionPart) {
            contentColor(colors.primary)
        }
    },
) {
    Text("Custom rich tooltip body")
}
```

#### Deprecated Color APIs

- `TooltipDefaults.plainTooltipContainerColor`, `TooltipDefaults.plainTooltipContentColor` — **Deprecated.** Use `TooltipDefaults.PlainDefaultStyle` or `MiuixTheme.colorScheme` tokens instead.
- `TooltipDefaults.richTooltipColors(...)` and `RichTooltipColors` — **Deprecated.** Use `MiuixStyle` with `RichTooltip` / `RichTooltipBox` instead.

### Caret

```kotlin
fun TooltipDefaults.caretShape(): Shape
val TooltipDefaults.caretSize: DpSize // 16 x 8 dp
```

Pass `caretShape = TooltipDefaults.caretShape()` to `PlainTooltip` / `RichTooltip` to draw a caret pointing at the anchor (for `Above` / `Below` positioning). The default is caret-less, matching the rest of Miuix's floating surfaces.

### Constants

| Constant Name                  | Type              | Description                                                                   | Default Value                                      |
| ------------------------------ | ----------------- | ----------------------------------------------------------------------------- | -------------------------------------------------- |
| PlainDefaultStyle              | MiuixStyle        | Built-in default style for `PlainTooltip`                                     | `MiuixStyle { ... }`                               |
| RichDefaultStyle               | MiuixStyle        | Built-in default style for `RichTooltip`, including `TitlePart` & `ActionPart` | `MiuixStyle { ... }`                               |
| TitlePart                      | MiuixStylePartKey | Sub-part key targeting the optional title inside `RichTooltip`                | `MiuixStylePartKey("Tooltip.Title")`               |
| ActionPart                     | MiuixStylePartKey | Sub-part key targeting the optional action inside `RichTooltip`               | `MiuixStylePartKey("Tooltip.Action")`              |
| SpacingBetweenTooltipAndAnchor | Dp                | Spacing between a tooltip and its anchor                                      | 8.dp                                               |
| PlainTooltipMaxWidth           | Dp                | Maximum width of a plain tooltip                                              | 200.dp                                             |
| PlainTooltipCornerRadius       | Dp                | Corner radius of a plain tooltip                                              | 12.dp                                              |
| PlainTooltipInsideMargin       | PaddingValues     | Inner padding of a plain tooltip                                              | PaddingValues(horizontal = 12.dp, vertical = 8.dp) |
| RichTooltipMaxWidth            | Dp                | Maximum width of a rich tooltip                                               | 320.dp                                             |
| RichTooltipCornerRadius        | Dp                | Corner radius of a rich tooltip                                               | 16.dp                                              |
| RichTooltipInsideMargin        | PaddingValues     | Inner padding of a rich tooltip                                               | PaddingValues(all = 16.dp)                         |
| RichTooltipActionCornerRadius  | Dp                | Corner radius of a rich tooltip action button                                 | 8.dp                                               |
| RichTooltipActionInsideMargin  | PaddingValues     | Inner padding of a rich tooltip action button                                 | PaddingValues(horizontal = 12.dp, vertical = 6.dp) |
| caretSize                      | DpSize            | Size of the caret                                                             | DpSize(16.dp, 8.dp)                                |

## Convenience overloads

For the common cases you can skip the position provider and content composables.

### Plain tooltip

```kotlin
@Composable
fun TooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = false),
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

### Rich tooltip

```kotlin
@Composable
fun RichTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = true),
    title: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
)
```

`RichTooltipBox` is persistent and focusable. Trigger it via long press / hover, or hoist `state` and call `state.show()` from the anchor's own click. The action invokes `onActionClick` then dismisses the tooltip.

```kotlin
val richState = rememberTooltipState(isPersistent = true)
val scope = rememberCoroutineScope()

RichTooltipBox(
    title = "Rich tooltip",
    text = "Rich tooltips support a title, supporting text, and an action.",
    actionText = "Got it",
    onActionClick = { /* ... */ },
    state = richState,
) {
    TextButton(
        text = "Show rich tooltip",
        onClick = { scope.launch { richState.show() } },
    )
}
```
