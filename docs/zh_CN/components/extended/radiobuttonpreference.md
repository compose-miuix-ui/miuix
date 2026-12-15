# RadioButtonPreference

`RadioButtonPreference` 是 Miuix 中的单选按钮组件，提供标题、摘要和单选按钮控件。它支持点击交互，常用于单选设置和选择列表。选项被选中时，其标题和摘要会以主题色着色。

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=radioButtonPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
```

## 基本用法

RadioButtonPreference 通常在互斥选择组中使用，每个选项放在独立的卡片中：

```kotlin
val options = listOf("选项 A", "选项 B", "选项 C")
var selectedIndex by remember { mutableIntStateOf(0) }

options.forEachIndexed { index, option ->
    Card(
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        RadioButtonPreference(
            title = option,
            selected = selectedIndex == index,
            onClick = { selectedIndex = index }
        )
    }
}
```

## 带摘要的单选按钮

```kotlin
var selectedIndex by remember { mutableIntStateOf(0) }

RadioButtonPreference(
    title = "选项 A",
    summary = "选项 A 的描述",
    selected = selectedIndex == 0,
    onClick = { selectedIndex = 0 }
)
```

## 组件状态

### 禁用状态

```kotlin
RadioButtonPreference(
    title = "已禁用的单选按钮",
    summary = "此单选按钮当前不可用",
    selected = true,
    onClick = {},
    enabled = false
)
```

## 属性

::: tip 样式与主题插槽
行样式按 `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` →（选中时叠加 `RadioButtonPreferenceDefaults.SelectedStyle`）→ `MiuixTheme.styles.radioButtonPreference` → `style` 顺序合并，内嵌 `RadioButton` 按 `RadioButtonDefaults.DefaultStyle` → `MiuixTheme.styles.radioButton` → `radioButtonStyle` 顺序合并。详见[样式系统](/zh_CN/guide/styles)；旧版颜色与边距参数重载在当前过渡版本中保留为 `@Deprecated`。
:::

### RadioButtonPreference 属性

| 属性名              | 类型                               | 说明                                 | 默认值                    | 是否必须 |
| ------------------- | ---------------------------------- | ------------------------------------ | ------------------------- | -------- |
| title               | String                             | 单选按钮项的标题                     | -                         | 是       |
| selected            | Boolean                            | 单选按钮的选中状态                   | -                         | 是       |
| onClick             | (() -> Unit)?                      | 点击单选按钮时的回调                 | -                         | 是       |
| modifier            | Modifier                           | 应用于组件的修饰符                   | Modifier                  | 否       |
| summary             | String?                            | 摘要描述                             | null                      | 否       |
| startAction         | @Composable (() -> Unit)?          | 自定义起始内容                       | null                      | 否       |
| endActions          | @Composable (RowScope.() -> Unit)? | 自定义末尾内容                       | null                      | 否       |
| radioButtonLocation | RadioButtonLocation                | 单选按钮位置（`Start` 或 `End`）     | RadioButtonLocation.Start | 否       |
| bottomAction        | @Composable (() -> Unit)?          | 自定义底部内容                       | null                      | 否       |
| holdDownState       | Boolean                            | 组件是否处于按下状态                 | false                     | 否       |
| enabled             | Boolean                            | 组件是否可交互                       | true                      | 否       |
| style               | MiuixStyle                         | 应用于底层 `BasicComponent` 行的样式 | MiuixStyle                | 否       |
| radioButtonStyle    | MiuixStyle                         | 应用于内嵌 `RadioButton` 控件的样式  | MiuixStyle                | 否       |

### RadioButtonPreferenceDefaults 对象

`RadioButtonPreferenceDefaults` 对象提供 `RadioButtonPreference` 选中状态下的内置强调样式。

#### 常量

| 常量名        | 类型       | 说明                                                                                           |
| ------------- | ---------- | ---------------------------------------------------------------------------------------------- |
| SelectedStyle | MiuixStyle | 当 `selected = true` 时应用于 `BasicComponentDefaults.TitlePart` 与 `SummaryPart` 的选中强调样式 |

## 进阶用法

### 自定义样式

```kotlin
var selected by remember { mutableStateOf(false) }

RadioButtonPreference(
    title = "自定义样式",
    summary = "使用自定义行样式与单选按钮样式",
    selected = selected,
    onClick = { selected = !selected },
    style = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    },
    radioButtonStyle = MiuixStyle {
        contentColor(Color.Red)
    }
)
```

### 结合对话框使用

```kotlin
var showDialog by remember { mutableStateOf(false) }
var selectedTheme by remember { mutableIntStateOf(0) }
val themes = listOf("浅色", "深色", "跟随系统")

Scaffold {
    ArrowPreference(
        title = "主题设置",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )

    OverlayDialog(
        title = "主题设置",
        show = showDialog,
        onDismissRequest = { showDialog = false }
    ) {
        Card {
            themes.forEachIndexed { index, theme ->
                RadioButtonPreference(
                    title = theme,
                    selected = selectedTheme == index,
                    onClick = { selectedTheme = index }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            TextButton(
                text = "取消",
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            TextButton(
                text = "确认",
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```
