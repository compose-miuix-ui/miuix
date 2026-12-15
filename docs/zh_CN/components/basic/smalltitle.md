# SmallTitle

`SmallTitle` 是 Miuix 中的基础小标题组件，用于快速创建小型标题文本。采用 Miuix 的设计风格，具有预设的字体大小、字重和内边距。

<div style="position: relative; height: 160px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=smallTitle" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

SmallTitle 组件可以用于展示小型标题文本：

```kotlin
SmallTitle(
    text = "小标题"
)
```

## 自定义外观

### 自定义颜色

```kotlin
SmallTitle(
    text = "自定义颜色的小标题",
    style = MiuixStyle {
        contentColor(Color.Red)
    }
)
```

### 自定义内边距

```kotlin
SmallTitle(
    text = "自定义内边距的小标题",
    style = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 4.dp)
    }
)
```

## 属性

::: tip 样式系统
`SmallTitle` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`SmallTitleDefaults.DefaultStyle` → `MiuixTheme.styles.smallTitle` → `style`）。原有的 `textColor` 与 `insideMargin` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### SmallTitle 属性

| 属性名   | 类型       | 说明                                                                                   | 默认值     | 是否必须 |
| -------- | ---------- | -------------------------------------------------------------------------------------- | ---------- | -------- |
| text     | String     | 要显示的文本内容                                                                       | -          | 是       |
| modifier | Modifier   | 应用于组件的修饰符                                                                     | Modifier   | 否       |
| style    | MiuixStyle | 覆盖在 `SmallTitleDefaults.DefaultStyle` 与 `MiuixTheme.styles.smallTitle` 之上的样式定义 | MiuixStyle | 否       |

### SmallTitleDefaults 对象

SmallTitleDefaults 对象提供了 SmallTitle 组件的默认样式与内边距常量。

#### 常量

| 常量名       | 类型          | 说明                                         | 默认值                     |
| ------------ | ------------- | -------------------------------------------- | -------------------------- |
| DefaultStyle | MiuixStyle    | 默认样式，包含 `onBackgroundVariant` 文字色与内边距 | `MiuixStyle { ... }`       |
| InsideMargin | PaddingValues | 组件内部边距                                 | PaddingValues(28.dp, 8.dp) |

## 进阶用法

### 与其他组件组合使用

```kotlin
var checked by remember { mutableStateOf(false) }

Column {
    SmallTitle(text = "设置")
    Card(
        modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
    ) {
        SwitchPreference(
            title = "蓝牙",
            checked = checked,
               onCheckedChange = { checked = it }
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 12.dp)
    )
    SmallTitle(text = "高级设置")
    // 其他设置项
}
```

### 自定义样式

```kotlin
SmallTitle(
    text = "完全自定义样式",
    modifier = Modifier.fillMaxWidth(),
    style = MiuixStyle {
        background(Color.LightGray)
        contentColor(Color.Blue)
        contentPadding(horizontal = 32.dp, vertical = 12.dp)
    }
)
```