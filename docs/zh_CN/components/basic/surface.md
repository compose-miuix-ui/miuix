# Surface

`Surface` 是 Miuix 中的基础容器组件，用于为应用内容提供一致的背景和边框效果，为界面元素提供统一的视觉基础。支持一些简单的自定义样式。

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=surface" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import androidx.compose.ui.graphics.shadow.Shadow
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

Surface 组件可以包裹其他内容，为它们提供背景、边框和阴影效果：

```kotlin
Surface(
    modifier = Modifier
        .size(200.dp)
        .padding(16.dp),
    style = MiuixStyle {
        background(colors.background)
        cornerRadius(16.dp)
        dropShadow(Shadow(radius = 4.dp, color = Color.Black, alpha = 0.1f))
    }
) {
    Text(
        text = "Surface 示例",
        modifier = Modifier.padding(16.dp)
    )
}
```

## 属性

::: tip 样式系统
`Surface` 统一通过[样式系统](/zh_CN/guide/styles)解析视觉外观（`SurfaceDefaults.DefaultStyle` → `MiuixTheme.styles.surface` → `style`）。内部的 Miuix `Text` 与 `Icon` 会在绘制阶段直接继承 `contentColor`，无需触发重组。原有的 `shape`、`color`、`contentColor`、`border` 与 `shadowElevation` 重载已标为 `@Deprecated`，保留一个过渡版本。
:::

### 基础 Surface 属性

| 属性名   | 类型                   | 说明                                                                               | 默认值     | 是否必须 |
| -------- | ---------------------- | ---------------------------------------------------------------------------------- | ---------- | -------- |
| modifier | Modifier               | 应用于 Surface 的修饰符                                                            | Modifier   | 否       |
| style    | MiuixStyle             | 覆盖在 `SurfaceDefaults.DefaultStyle` 与 `MiuixTheme.styles.surface` 之上的样式定义 | MiuixStyle | 否       |
| content  | @Composable () -> Unit | Surface 内容区域的可组合函数                                                       | -          | 是       |

### 可点击 Surface 额外属性

| 属性名            | 类型                      | 说明                 | 默认值                  | 是否必须 |
| ----------------- | ------------------------- | -------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                | 点击组件时触发的回调 | -                       | 是       |
| enabled           | Boolean                   | 组件是否可点击       | true                    | 否       |
| interactionSource | MutableInteractionSource? | 组件的交互源         | null                    | 否       |
| indication        | Indication?               | 点击交互的反馈效果   | LocalIndication.current | 否       |

### SurfaceDefaults 对象

SurfaceDefaults 对象提供了 Surface 组件的默认样式与常量。

#### 常量

| 常量名          | 类型       | 说明                                                               | 默认值               |
| --------------- | ---------- | ------------------------------------------------------------------ | -------------------- |
| DefaultStyle    | MiuixStyle | 默认样式（`surface` 背景、`onSurface` 内容色，默认裁切）            | `MiuixStyle { ... }` |
| Shape           | Shape      | Surface 的默认形状（供旧版兼容重载使用）                           | RectangleShape       |
| ShadowElevation | Dp         | 默认阴影高度（供旧版兼容重载使用）                                 | 0.dp                 |

## 进阶用法

### 可点击 Surface

创建可交互的 Surface，用于响应用户点击：

```kotlin
Surface(
    onClick = { /* 处理点击事件 */ },
    modifier = Modifier.size(200.dp).padding(16.dp),
    style = MiuixStyle {
        background(colors.primaryContainer)
        cornerRadius(16.dp)
        dropShadow(Shadow(radius = 4.dp, color = Color.Black, alpha = 0.1f))
    }
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "可点击，类似按钮",
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            textAlign = TextAlign.Center,
        )
    }
}
```

### 自定义样式

使用不同圆角、颜色和边框创建自定义样式：

```kotlin
Surface(
    modifier = Modifier.size(200.dp).padding(16.dp),
    style = MiuixStyle {
        background(colors.secondaryContainer)
        cornerRadius(100.dp)
        border(2.dp, colors.secondary)
        dropShadow(Shadow(radius = 8.dp, color = Color.Black, alpha = 0.12f))
    }
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "圆形 Surface",
            modifier = Modifier.padding(16.dp),
            textAlign = TextAlign.Center,
        )
    }
}
```

### 组合使用

将 Surface 与其他组件结合使用，创建卡片式布局：

```kotlin
Surface(
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    style = MiuixStyle {
        background(colors.surface)
        cornerRadius(16.dp)
        border(1.dp, colors.outline.copy(alpha = 0.2f))
        dropShadow(Shadow(radius = 4.dp, color = Color.Black, alpha = 0.1f))
        contentPadding(16.dp)
    }
) {
    Column {
        Text(
            text = "卡片标题",
            style = MiuixTheme.textStyles.headline1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "这是卡片内容区域，可以放置各种组件和信息。Surface 组件提供了统一的视觉容器。",
            style = MiuixTheme.textStyles.body1
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { /* 处理点击事件 */ }
        ) {
            Text("操作按钮")
        }
    }
}
```

### 禁用状态

创建带禁用态样式的可点击 Surface：

```kotlin
var isEnabled by remember { mutableStateOf(false) }

Surface(
    onClick = { /* 处理点击事件 */ },
    enabled = isEnabled,
    modifier = Modifier.size(200.dp).padding(16.dp),
    style = MiuixStyle {
        cornerRadius(16.dp)
        dropShadow(Shadow(radius = 4.dp, color = Color.Black, alpha = 0.1f))
        disabled {
            background(colors.surface.copy(alpha = 0.6f))
            dropShadow(Shadow(radius = 1.dp, color = Color.Black, alpha = 0.08f))
        }
    }
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "禁用点击状态",
            modifier = Modifier.padding(16.dp),
            textAlign = TextAlign.Center,
        )
    }
}
```
