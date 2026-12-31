# ColorPicker

`ColorPicker` 是 Miuix 中的颜色选择组件，允许用户通过调整色相、饱和度、明度和透明度来选择颜色。组件提供了直观的滑块界面，支持触觉反馈和实时颜色预览。

<div style="position: relative; height: 260px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=colorPicker" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.ColorPicker
```

## 基本用法

ColorPicker 组件可以让用户选择自定义颜色：

```kotlin
var selectedColor by remember { mutableStateOf(Color.Red) }

ColorPicker(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    }
)
```

## 组件变体

### 不带颜色预览

默认情况下，ColorPicker 会显示当前选择的颜色预览，如果不想显示默认的颜色预览，可以将 `showPreview` 设置为
`false`：

```kotlin
ColorPicker(
    color = Color.Blue,
    onColorChanged = { /* 处理颜色变化 */ },
    showPreview = false
)
```

### 不带透明度滑块

通过 `showAlpha = false` 隐藏透明度滑块。隐藏后调整其他通道时，会保留传入 `color` 原有的透明度：

```kotlin
ColorPicker(
    color = Color.Blue,
    onColorChanged = { /* 处理颜色变化 */ },
    showAlpha = false
)
```

## 触觉反馈

ColorPicker 支持触觉反馈，可以通过 `hapticEffect`
参数自定义反馈效果，详见 [SliderHapticEffect](./slider#sliderhapticeffect)。

```kotlin
ColorPicker(
    color = Color.Green,
    onColorChanged = { /* 处理颜色变化 */ },
    hapticEffect = SliderHapticEffect.Step
)
```

## 属性

### ColorPicker 属性

| 属性名            | 类型                                | 说明         | 默认值                                | 是否必须 |
|----------------|-----------------------------------|------------|------------------------------------|------|
| color          | Color                             | 当前颜色       | -                                  | 是    |
| onColorChanged | (Color) -> Unit                   | 颜色变化时的回调函数 | -                                  | 是    |
| modifier       | Modifier                          | 应用于组件的修饰符  | Modifier                           | 否    |
| showPreview    | Boolean                           | 是否显示颜色预览   | true                               | 否    |
| showAlpha      | Boolean                           | 是否显示透明度滑块  | true                               | 否    |
| hapticEffect   | SliderDefaults.SliderHapticEffect | 滑块的触觉反馈效果  | SliderDefaults.DefaultHapticEffect | 否    |
| colorSpace     | ColorSpace                        | 选择使用的颜色空间  | ColorSpace.HSV                     | 否    |

## 单独使用滑块组件

HSV 颜色空间下提供了四种可独立使用的滑块组件。其他颜色空间也有各自的滑块系列，
参见 [其他颜色空间的滑块](#其他颜色空间的滑块)。

### HsvHueSlider - 色相滑块

```kotlin
var hue by remember { mutableStateOf(0f) }

HsvHueSlider(
    currentHue = hue,
    onHueChanged = { newHue ->
        hue = newHue * 360f
    }
)
```

### HsvSaturationSlider - 饱和度滑块

```kotlin
var saturation by remember { mutableStateOf(0.5f) }

HsvSaturationSlider(
    currentHue = 180f, // 当前色相
    currentSaturation = saturation,
    onSaturationChanged = { newSaturation ->
        saturation = newSaturation
    }
)
```

### HsvValueSlider - 明度滑块

```kotlin
var value by remember { mutableStateOf(0.5f) }

HsvValueSlider(
    currentHue = 180f, // 当前色相
    currentSaturation = 0.5f, // 当前饱和度
    currentValue = value,
    onValueChanged = { newValue ->
        value = newValue
    }
)
```

### HsvAlphaSlider - 透明度滑块

```kotlin
var alpha by remember { mutableStateOf(1f) }

HsvAlphaSlider(
    currentHue = 180f, // 当前色相
    currentSaturation = 0.5f, // 当前饱和度
    currentValue = 0.5f, // 当前明度
    currentAlpha = alpha,
    onAlphaChanged = { newAlpha ->
        alpha = newAlpha
    }
)
```

### 其他颜色空间的滑块

除了上述 HSV 系列滑块外，ColorPicker 支持的每个颜色空间都有对应的独立滑块：

| 颜色空间 | 滑块 |
|---------|------|
| OkHSV   | `OkHsvHueSlider`、`OkHsvSaturationSlider`、`OkHsvValueSlider`、`OkHsvAlphaSlider` |
| OkLCH   | `OkLchLightnessSlider`、`OkLchChromaSlider`、`OkLchHueSlider`、`OkLchAlphaSlider` |
| OkLab   | `OkLabLightnessSlider`、`OkLabAChannelSlider`、`OkLabBChannelSlider`、`OkLabAlphaSlider` |

这些滑块的参数结构与对应的 HSV 滑块一致（当前值 + `on*Changed` 回调，外加可选的
`hapticEffect`），具体每个滑块的参数请参考源码 KDoc。

## 进阶用法

### 颜色空间

ColorPicker 通过 `colorSpace` 支持多种颜色空间：

- `ColorSpace.HSV` — 经典 HSV 滑条（色相、饱和度、明度、透明度）。
- `ColorSpace.OKHSV` — 基于 OkLCH 的感知 HSV 变体，色相步进更均匀。
- `ColorSpace.OKLAB` — OkLab 滑条（亮度 L、a、b、透明度），更符合人眼的感知。
- `ColorSpace.OKLCH` — OkLCH 滑条（亮度 L、色度 C、色相 H、透明度）。为保证 sRGB 色域，色度会在常见范围内进行约束。

示例：使用 OKLCH 颜色空间

```kotlin
ColorPicker(
    color = Color(0xFF4CAF50),
    onColorChanged = { /* 处理颜色变化 */ },
    colorSpace = ColorSpace.OKLCH
)
```

### 在表单中使用

结合其他输入控件创建颜色选择表单。只读的 HEX 输入框显示所选颜色的 RGB 值（不含透明度）：

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.toArgb

fun Color.toRgbHex() = "#" + toArgb().toHexString(HexFormat.UpperCase).takeLast(6)

var currentColor by remember { mutableStateOf(Color.Red) }
val hexState = remember { TextFieldState(initialText = currentColor.toRgbHex()) }

Surface {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "选择颜色",
            style = MiuixTheme.textStyles.title2
        )
        Spacer(modifier = Modifier.height(16.dp))
        ColorPicker(
            color = currentColor,
            onColorChanged = {
                currentColor = it
                hexState.setTextAndPlaceCursorAtEnd(it.toRgbHex())
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            state = hexState,
            readOnly = true,
            label = "十六进制值",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### 与对话框结合使用

在对话框中使用 ColorPicker 创建颜色选择器：

```kotlin
var showColorDialog by remember { mutableStateOf(false) }
var selectedColor by remember { mutableStateOf(Color.Red) }

Scaffold {
    TextButton(
        text = "选择颜色",
        onClick = { showColorDialog = true }
    )
    OverlayDialog(
        title = "选择颜色",
        show = showColorDialog,
        onDismissRequest = { showColorDialog = false } // 关闭对话框
    ) {
        Column {
            ColorPicker(
                color = selectedColor,
                onColorChanged = { selectedColor = it }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "取消",
                    onClick = { showColorDialog = false } // 关闭对话框
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = "确认",
                    colors = ButtonDefaults.textButtonColorsPrimary(), // 使用主题颜色
                    onClick = {
                        showColorDialog = false // 关闭对话框
                        // 处理确认逻辑
                        // 例如：保存选中的颜色
                    })
            }
        }
    }
}
```
