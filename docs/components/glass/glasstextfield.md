# GlassTextField

`GlassTextField` is a text input field styled for translucent glass surfaces such as [GlassDialog](./glassdialog) and [GlassBottomSheet](./glassbottomsheet). It delegates to [TextField](../basic/textfield) with `GlassTextFieldDefaults.textFieldColors()` so the input container and label remain legible over frosted glass.

<div style="position: relative; height: 312px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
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

## Password Input

Use `GlassSecureTextField` for passwords. It delegates to [SecureTextField](../basic/textfield#password-input-field), accepts the same parameters, and uses `GlassTextFieldDefaults` for its colors, corner radius, and padding. See that section for a visibility toggle.

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import top.yukonga.miuix.kmp.glass.GlassSecureTextField

val passwordState = remember { TextFieldState() }

GlassSecureTextField(
    state = passwordState,
    label = "Password",
)
```

## Properties

`GlassTextField` accepts the same parameters as [TextField](../basic/textfield#properties), with `colors` defaulting to `GlassTextFieldDefaults.textFieldColors()`, `cornerRadius` defaulting to `GlassTextFieldDefaults.CornerRadius`, and `insideMargin` defaulting to `GlassTextFieldDefaults.InsideMargin`.

## Defaults

### GlassTextFieldDefaults

| Name | Type | Description |
| --- | --- | --- |
| CornerRadius | Dp | Default corner radius (`TextFieldDefaults.CornerRadius`) |
| InsideMargin | DpSize | Default inner padding (`TextFieldDefaults.InsideMargin`) |
| textFieldColors(...) | TextFieldColors | Translucent tonal fill and higher-contrast label color for glass surfaces |
