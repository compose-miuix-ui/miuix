# Divider

`Divider` 是 Miuix 中的基础布局组件，用于在列表和布局中分隔内容。提供了水平分割线和垂直分割线两种形式。

<div style="position: relative; height: 160px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=divider" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.HorizontalDivider // 水平分割线
import top.yukonga.miuix.kmp.basic.VerticalDivider   // 垂直分割线
import top.yukonga.miuix.kmp.basic.DividerDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

### 水平分割线

水平分割线用于分隔垂直排列的内容：

```kotlin
Column {
    Text("上方内容")
    HorizontalDivider()
    Text("下方内容")
}
```

### 垂直分割线

垂直分割线用于分隔水平排列的内容：

```kotlin
Row {
    Text("左侧内容")
    VerticalDivider()
    Text("右侧内容")
}
```

## 属性

### HorizontalDivider 属性

| 属性名   | 类型       | 说明                                                                               | 默认值     | 是否必须 |
| -------- | ---------- | ---------------------------------------------------------------------------------- | ---------- | -------- |
| modifier | Modifier   | 应用于分割线的修饰符                                                               | Modifier   | 否       |
| style    | MiuixStyle | 样式覆盖，合并在 `DividerDefaults.DefaultStyle` 与 `MiuixTheme.styles.divider` 之上 | MiuixStyle | 否       |

### VerticalDivider 属性

| 属性名   | 类型       | 说明                                                                               | 默认值     | 是否必须 |
| -------- | ---------- | ---------------------------------------------------------------------------------- | ---------- | -------- |
| modifier | Modifier   | 应用于分割线的修饰符                                                               | Modifier   | 否       |
| style    | MiuixStyle | 样式覆盖，合并在 `DividerDefaults.DefaultStyle` 与 `MiuixTheme.styles.divider` 之上 | MiuixStyle | 否       |

::: tip 样式系统
`HorizontalDivider` 与 `VerticalDivider` 已接入统一的[样式系统](/zh_CN/guide/styles)（主题插槽：`MiuixTheme.styles.divider`）。通过 `background(...)` 设置颜色或画刷，水平分割线用 `height(...)`、垂直分割线用 `width(...)` 调整粗细。旧版 `thickness` / `color` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### DividerDefaults 对象

`DividerDefaults` 对象提供了分割线组件的默认厚度与内置样式。

#### 常量

| 常量名       | 类型       | 说明                                                                            | 默认值                             |
| ------------ | ---------- | ------------------------------------------------------------------------------- | ---------------------------------- |
| Thickness    | Dp         | 分割线的默认厚度                                                                | 0.75.dp                            |
| DefaultStyle | MiuixStyle | 内置默认样式（`background(colors.dividerLine)`）                                | `DividerDefaults.DefaultStyle`     |
| DividerColor | Color      | *（已废弃）* 分割线默认颜色，请改用 `DividerDefaults.DefaultStyle` / `MiuixStyle` | MiuixTheme.colorScheme.dividerLine |

## 进阶用法

### 自定义厚度的分割线

```kotlin
Column {
    Text("上方内容")
    HorizontalDivider(
        style = MiuixStyle {
            height(2.dp)
        },
    )
    Text("下方内容")
}
```

### 自定义颜色的分割线

```kotlin
Column {
    Text("上方内容")
    HorizontalDivider(
        style = MiuixStyle {
            background(Color.Red)
        },
    )
    Text("下方内容")
}
```

### 带内边距的分割线

```kotlin
Column {
    Text("上方内容")
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp)
    )
    Text("下方内容")
}
```

### 使用垂直分割线分隔按钮

```kotlin
Row(
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
) {
    Button(onClick = { /* 处理点击事件 */ }) {
        Text("取消")
    }
    VerticalDivider(
        modifier = Modifier.height(24.dp)
    )
    Button(onClick = { /* 处理点击事件 */ }) {
        Text("确认")
    }
}
```
