# FloatingActionButton

`FloatingActionButton` 是 Miuix 中的悬浮按钮组件，通常用于展示页面中最重要或最常用的操作。它通常悬浮在界面上方，具有突出的视觉效果，便于用户快速访问。

此组件通常与 `Scaffold` 组件结合使用，以便在应用程序的不同页面中保持一致的布局和行为。

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=floatingActionButton" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingActionButtonDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyle
```

## 基本用法

FloatingActionButton 组件可以用于触发重要的操作：

```kotlin
FloatingActionButton(
    onClick = { /* 处理点击事件 */ }
) {
    Icon(
        imageVector = MiuixIcons.Add,
        contentDescription = "添加"
    )
}
```

## 组件状态

### 禁用状态

```kotlin
FloatingActionButton(
    onClick = { /* 处理点击事件 */ },
    enabled = false,
) {
    Icon(
        imageVector = MiuixIcons.Add,
        contentDescription = "添加",
    )
}
```

## 属性

### FloatingActionButton 属性

| 属性名            | 类型                      | 说明                                                                                                      | 默认值                  | 是否必须 |
| ----------------- | ------------------------- | --------------------------------------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                | 点击按钮时触发的回调                                                                                      | -                       | 是       |
| modifier          | Modifier                  | 应用于按钮的修饰符                                                                                        | Modifier                | 否       |
| enabled           | Boolean                   | 按钮是否可点击                                                                                            | true                    | 否       |
| style             | MiuixStyle                | 样式覆盖，合并在 `FloatingActionButtonDefaults.DefaultStyle` 与 `MiuixTheme.styles.floatingActionButton` 之上 | MiuixStyle              | 否       |
| interactionSource | MutableInteractionSource? | 可选的外部提升交互源                                                                                      | null                    | 否       |
| indication        | Indication?               | 交互时显示的反馈效果                                                                                      | LocalIndication.current | 否       |
| content           | @Composable () -> Unit    | 按钮内容区域；内部的 Miuix `Icon` 和 `Text` 会在绘制阶段自动继承 `contentColor`                           | -                       | 是       |

::: tip 样式系统
`FloatingActionButton` 已接入统一的[样式系统](/zh_CN/guide/styles)（主题插槽：`MiuixTheme.styles.floatingActionButton`），可通过 `style = MiuixStyle { ... }` 定制背景、内容颜色、圆角、最小尺寸、阴影（`dropShadow`）、内边距以及交互态（`pressed`、`hovered`、`focused`、`disabled`）。旧版 `shape`、`containerColor`、`shadowElevation`、`minWidth` 与 `minHeight` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### FloatingActionButtonDefaults 对象

`FloatingActionButtonDefaults` 对象提供了 `FloatingActionButton` 组件的默认尺寸与内置样式。

#### 常量

| 常量名          | 类型       | 说明                                                               | 默认值                                      |
| --------------- | ---------- | ------------------------------------------------------------------ | ------------------------------------------- |
| MinWidth        | Dp         | 按钮默认最小宽度                                                   | 60.dp                                       |
| MinHeight       | Dp         | 按钮默认最小高度                                                   | 60.dp                                       |
| CornerRadius    | Dp         | 按钮默认圆角半径（默认尺寸下呈圆形）                               | 30.dp                                       |
| ShadowElevation | Dp         | 按钮默认阴影高度                                                   | 4.dp                                        |
| DefaultStyle    | MiuixStyle | 内置默认样式（尺寸、圆形圆角、强调色背景与内容色、阴影及禁用态）   | `FloatingActionButtonDefaults.DefaultStyle` |

## 进阶用法

### 自定义颜色

```kotlin
FloatingActionButton(
    onClick = { /* 处理点击事件 */ },
    style = MiuixStyle {
        background(Color.Red)
        contentColor(Color.White)
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### 扩展的悬浮按钮

```kotlin
FloatingActionButton(
    onClick = { /* 处理点击事件 */ },
    style = MiuixStyle {
        cornerRadius(16.dp)
        minWidth(120.dp)
        contentPadding(horizontal = 16.dp)
    },
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = MiuixIcons.Add,
            contentDescription = "添加",
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("添加")
    }
}
```

### 绑定到脚手架的悬浮按钮

```kotlin
Scaffold(
    floatingActionButton = {
        FloatingActionButton(
            onClick = { /* 处理点击事件 */ }
        ) {
            Icon(
                imageVector = MiuixIcons.Add,
                contentDescription = "添加"
            )
        }
    },
    floatingActionButtonPosition = FabPosition.End
) { paddingValues ->
    // 内容区域需要考虑 padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
        ) {
            // ...
    }
}
```

### 带动画效果的悬浮按钮

```kotlin
var expanded by remember { mutableStateOf(false) }
val animatedSize by animateDpAsState(
    targetValue = if (expanded) 65.dp else 60.dp,
    label = "FAB 尺寸动画",
)

FloatingActionButton(
    onClick = { expanded = !expanded },
    style = rememberMiuixStyle(animatedSize) {
        minSize(width = animatedSize, height = animatedSize)
    },
) {
    Icon(
        imageVector = if (expanded) MiuixIcons.Remove else MiuixIcons.Add,
        contentDescription = if (expanded) "移除" else "添加",
    )
}
```
