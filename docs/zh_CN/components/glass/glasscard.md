---
title: GlassCard
---

# GlassCard

`GlassCard` 是用于玻璃表面（如 [GlassBottomSheet](./glassbottomsheet) 或 [GlassDialog](./glassdialog)）内容的 [Card](../basic/card)。它在玻璃材质之上绘制半透明浅色填充，而不是不透明的表面色，使模糊后的页面在每个分组中仍然可见。

<div style="position: relative; height: 360px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassCard" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: tip 材质
`GlassCard` 本身不采样也不模糊背景，其填充依赖下方的玻璃表面；放在不透明页面上时只会呈现为一张淡色卡片。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

将卡片放在玻璃表面的内容中：

```kotlin
GlassBottomSheet(
    show = showSheet,
    onDismissRequest = { showSheet = false },
    backdrop = backdrop,
    title = "壁纸",
) { innerPadding ->
    Column(
        modifier = Modifier.padding(innerPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            style = MiuixStyle { contentPadding(horizontal = 16.dp, vertical = 18.dp) },
            onClick = { /* 处理点击 */ },
        ) {
            Text("从相册选择")
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            ArrowPreference(title = "历史壁纸", onClick = {})
        }
    }
}
```

## 属性

### GlassCard 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| modifier | Modifier | 应用于卡片的修饰符 | Modifier | 否 |
| style | MiuixStyle | 叠加在 `GlassCardDefaults.DefaultStyle` 与 `MiuixTheme.styles.glassCard` 之上的样式覆盖 | MiuixStyle | 否 |
| pressFeedbackType | PressFeedbackType | 按压反馈类型 | PressFeedbackType.None | 否 |
| showIndication | Boolean | 交互时是否显示指示效果 | false | 否 |
| holdDownState | Boolean | 卡片是否处于按下状态 | false | 否 |
| onClick | (() -> Unit)? | 点击回调；为 `null` 时卡片不可交互 | null | 否 |
| onLongPress | (() -> Unit)? | 长按回调 | null | 否 |
| content | @Composable ColumnScope.() -> Unit | 卡片内容 | - | 是 |

::: tip 样式系统
`GlassCard` 使用统一的[样式系统](/zh_CN/guide/styles)。样式按 `CardDefaults.DefaultStyle` → `MiuixTheme.styles.card` → `GlassCardDefaults.DefaultStyle` → `MiuixTheme.styles.glassCard` → `style` 的顺序合并，因此 `background`、`contentColor`、`cornerRadius`、`contentPadding`、`border` 及各交互状态均可使用。旧的 `cornerRadius`、`insideMargin`、`colors` 重载保留一个版本，并标记为 `@Deprecated`。
:::

### GlassCardDefaults 对象

#### 常量

| 常量名 | 类型 | 说明 | 值 |
| --- | --- | --- | --- |
| CornerRadius | Dp | 默认圆角半径 | 20.dp |
| InsideMargin | PaddingValues | 默认内边距 | CardDefaults.InsideMargin |
| DefaultStyle | MiuixStyle | 内置样式：半透明玻璃填充、`onSurfaceContainer` 内容色、`CornerRadius` 与 `InsideMargin` | `GlassCardDefaults.DefaultStyle` |

#### 方法 *(已弃用)*

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| color() | Color | *(已弃用)* 请改用 `GlassCardDefaults.DefaultStyle` 配合 `GlassCard(style = ...)` |
| colors(color, contentColor) | CardColors | *(已弃用)* 请改用 `GlassCard(style = MiuixStyle { background(...); contentColor(...) })` |

## 进阶用法

### 自定义填充

```kotlin
GlassCard(
    style = MiuixStyle { background(Color(0x33FFFFFF)) },
) {
    Text("更强的填充")
}
```
