# ColorPalette

`ColorPalette` 默认按 HSV 生成 7 行色块，包括 12 个色相列和可选的灰度列。色板填满可用宽度，高度最多为 180.dp。白色选中圆环的外半径最大为 10.dp，色块较小时会按比例缩小。组件内置透明度滑条和颜色预览。

<div style="position: relative; height: 400px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=colorPalette" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.ColorPalette
```

## 基本用法

```kotlin
var selectedColor by remember { mutableStateOf(Color.Red) }

ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    }
)
```

## 变体

### 隐藏颜色预览

通过 `showPreview = false` 隐藏顶部预览面板：

```kotlin
ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    showPreview = false
)
```

### 隐藏透明度滑条

通过 `showAlpha = false` 隐藏底部透明度滑条。隐藏后选择色块时，会保留传入 `color` 原有的透明度：

```kotlin
ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    showAlpha = false
)
```

### 自定义网格密度

可调整行数、色相列数，并控制是否显示右侧灰度列：

```kotlin
ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    rows = 9,
    hueColumns = 18,
    includeGrayColumn = false
)
```

### 自定义网格圆角

通过 `cornerRadius` 调整网格外角。

```kotlin
ColorPalette(
    color = selectedColor,
    onColorChanged = { newColor ->
        selectedColor = newColor
    },
    cornerRadius = 20.dp
)
```

## 属性

| 属性                | 类型              | 说明                  | 默认       | 必填 |
|-------------------|-----------------|---------------------|----------|----|
| color             | Color           | 当前颜色                | -        | 是  |
| onColorChanged    | (Color) -> Unit | 颜色变化回调              | -        | 是  |
| modifier          | Modifier        | 组件修饰符               | Modifier | 否  |
| rows              | Int             | 网格行数，色块从上到下由浅到深       | 7        | 否  |
| hueColumns        | Int             | 色相列数                | 12       | 否  |
| includeGrayColumn | Boolean         | 是否显示右侧灰度列           | true     | 否  |
| showPreview       | Boolean         | 是否显示顶部颜色预览面板        | true     | 否  |
| showAlpha         | Boolean         | 是否显示底部透明度滑条         | true     | 否  |
| cornerRadius      | Dp              | 容器圆角                | 16.dp    | 否  |

## 进阶用法

### 表单场景

与其他输入控件组合使用时，可以用只读的 HEX 输入框显示所选颜色的 RGB 值（不含透明度）：

```kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.toArgb

fun Color.toRgbHex() = "#" + toArgb().toHexString(HexFormat.UpperCase).takeLast(6)

var currentColor by remember { mutableStateOf(Color(0xFF2196F3)) }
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
        ColorPalette(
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

### 弹窗选择

在对话框中使用 `ColorPalette`：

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
            ColorPalette(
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
                    text = "确定",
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
