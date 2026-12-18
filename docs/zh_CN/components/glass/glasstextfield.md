# GlassTextField

`GlassTextField` 是适配 [GlassDialog](./glassdialog) 与 [GlassBottomSheet](./glassbottomsheet) 等半透明玻璃表面的文本输入框。它基于 [TextField](../basic/textfield) 并默认使用 `GlassTextFieldDefaults.DefaultStyle`，以在磨砂玻璃背景上保持清晰的容器边界与占位标签对比度。

<div style="position: relative; height: 240px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassTextField" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import top.yukonga.miuix.kmp.glass.GlassTextField
```

## 基本用法

```kotlin
val textState = rememberTextFieldState()

GlassTextField(
    state = textState,
    label = "请输入内容…",
    useLabelAsPlaceholder = true,
)
```

## 属性

`GlassTextField` 接收与 [TextField](../basic/textfield#属性) 相同的参数。其 `style` 按 `TextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.textField` → `GlassTextFieldDefaults.DefaultStyle` → `MiuixTheme.styles.glassTextField` → `style` 的顺序合并，因此可在其中覆盖玻璃填充、标签颜色（`TextFieldDefaults.LabelPart`）、`cornerRadius` 与 `contentPadding`。旧的 `colors`、`cornerRadius`、`insideMargin` 重载保留一个版本，并标记为 `@Deprecated`。

```kotlin
GlassTextField(
    state = textState,
    label = "名称",
    style = MiuixStyle {
        cornerRadius(12.dp)
        focused { animate { borderColor(colors.primary) } }
    },
)
```

## 默认值

### GlassTextFieldDefaults

| 名称 | 类型 | 说明 |
| --- | --- | --- |
| CornerRadius | Dp | 默认圆角（`TextFieldDefaults.CornerRadius`） |
| InsideMargin | DpSize | 默认内边距（`TextFieldDefaults.InsideMargin`） |
| DefaultStyle | MiuixStyle | 内置样式：适配玻璃表面的半透明填充色与高对比度标签色（`TextFieldDefaults.LabelPart`） |
| textFieldColors(...) | TextFieldColors | *(已弃用)* 请改用 `GlassTextFieldDefaults.DefaultStyle` 配合 `GlassTextField(style = ...)` |
