# GlassTextField

`GlassTextField` is a text input field styled for translucent glass surfaces such as [GlassDialog](./glassdialog) and [GlassBottomSheet](./glassbottomsheet). It delegates to [TextField](../basic/textfield) with `GlassTextFieldDefaults.DefaultStyle` so the input container and label remain legible over frosted glass.

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassTextField" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## Import

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.glass.GlassTextField
```

## Basic Usage

```kotlin
val textState = rememberTextFieldState()

GlassTextField(
    state = textState,
    label = "Input something...",
    useLabelAsPlaceholder = true,
)
```

## Properties

`GlassTextField` accepts the same parameters as [TextField](../basic/textfield#properties). Its `style` is merged as `TextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.textField` → `GlassTextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.glassTextField` → `style`, so the glass fill, label colour (`TextFieldDefaults.LabelPart`), `cornerRadius` and `contentPadding` can all be overridden there. Legacy `colors`, `cornerRadius` and `insideMargin` overloads remain `@Deprecated` for one release.

```kotlin
GlassTextField(
    state = textState,
    label = "Name",
    style = MiuixStyle {
        cornerRadius(12.dp)
        focused { animate { borderColor(colors.primary) } }
    },
)
```

## Defaults

### GlassTextFieldDefaults

| Name | Type | Description |
| --- | --- | --- |
| CornerRadius | Dp | Default corner radius (`TextFieldDefaults.CornerRadius`) |
| InsideMargin | DpSize | Default inner padding (`TextFieldDefaults.InsideMargin`) |
| DefaultStyle | MiuixStyle | Built-in style: translucent tonal fill and a higher-contrast label (`TextFieldDefaults.LabelPart`) for glass surfaces |
| textFieldColors(...) | TextFieldColors | *(Deprecated)* Use `GlassTextFieldDefaults.DefaultStyle` with `GlassTextField(style = ...)` instead |
