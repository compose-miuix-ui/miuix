---
title: GlassDialog
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 中使用以提供 `MiuixPopupHost`
  - 未在 `Scaffold` 中使用将导致弹出内容无法渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# GlassDialog

`GlassDialog` 是用于确认操作和输入内容的玻璃对话框。它提供布局、动画、关闭行为和 `GlassDialogButton` 操作按钮。

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassDialog" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 使用前提
此组件依赖 `Scaffold` 提供的 `MiuixPopupHost` 以显示弹出内容。必须在 `Scaffold` 中使用，否则弹出内容无法正常渲染。
:::

::: warning 背景采样
使用背景采样时，`backdrop` 应记录组件后方的不透明内容，不能包含使用该采样的玻璃表面。配置方式见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
```

## 基本用法

页面 `Box` 由 `backdrop` 记录，`Scaffold` 在该采样范围之外承载浮层。

```kotlin
val backdrop = rememberLayerBackdrop()
var showDialog by remember { mutableStateOf(false) }

Scaffold { padding ->
    Box(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        TextButton(text = "显示对话框", onClick = { showDialog = true })
    }

    GlassDialog(
        show = showDialog,
        onDismissRequest = { showDialog = false },
        backdrop = backdrop,
        title = "放弃修改？",
        summary = "尚未保存的修改将丢失。",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
            ) { Text("取消", style = MiuixTheme.textStyles.button) }
            GlassDialogButton(
                onClick = { showDialog = false },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Destructive,
            ) { Text("放弃", style = MiuixTheme.textStyles.button) }
        }
    }
}
```

关闭时仍须保留组件调用，直到离场动画完成。不要使用 `if (show)` 包裹调用。

浮层可能覆盖页面栏时，应将这些栏包含在 `backdrop` 中，但排除弹窗宿主及遮罩。backdrop 为 null 时使用 `containerColor`，应提供不透明填充色。

## 属性

### GlassDialog 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| onDismissRequest | () -> Unit | 点击外部或完成返回手势时调用；更新 `show` 以关闭 | - | 是 |
| show | Boolean | 对话框的目标显示状态 | - | 是 |
| backdrop | Backdrop? | 不含弹窗的页面背景采样；null 使用不透明回退 | - | 是 |
| modifier | Modifier | 应用于对话框面板的修饰符 | Modifier | 否 |
| enableWindowDim | Boolean | 绘制并采样动画遮罩 | true | 否 |
| defaultWindowInsetsPadding | Boolean | 应用输入法、导航栏和标题栏内边距；顶部安全内边距始终保留 | true | 否 |
| renderInRootScaffold | Boolean | 使用最外层 Scaffold；false 使用当前 Scaffold | true | 否 |
| largeScreen | Boolean? | 覆盖大屏呈现样式。大屏时居中缩放淡入淡出。为 null 时根据窗口尺寸自动检测 | null | 否 |
| title | String? | 对话框标题 | null | 否 |
| summary | String? | 辅助说明 | null | 否 |
| maxWidth | Dp | 对话框最大宽度 | DialogDefaults.MaxWidth | 否 |
| outsideMargin | DpSize | 外部边距 | DialogDefaults.outsideMargin | 否 |
| material | GlassMaterial | 模糊及有序颜色层 | GlassDialogDefaults.material() | 否 |
| stroke | EdgeStroke? | 辉光描边；null 移除描边 | GlassDialogDefaults.stroke() | 否 |
| containerColor | Color | 不透明回退填充色 | GlassDialogDefaults.containerColor() | 否 |
| dimColor | Color | 应用动画进度之前的遮罩颜色 | GlassDialogDefaults.ScrimColor | 否 |
| style | MiuixStyle | 面板样式，叠加在 `OverlayDialog` 默认值、`MiuixTheme.styles.dialog` 与 `MiuixTheme.styles.glassDialog` 之上：`cornerRadius`、`contentPadding` 以及 `DialogDefaults.TitlePart` / `SummaryPart` 颜色。填充由 `material` 与 `containerColor` 决定，`background` 不生效 | MiuixStyle | 否 |
| onDismissFinished | (() -> Unit)? | 隐藏动画完成后调用；隐藏被取消时不调用 | null | 否 |
| content | @Composable () -> Unit | 在材质上方清晰绘制的对话框内容 | - | 是 |

### GlassDialogButton 属性 {#glassdialogbutton}

`GlassDialogButton` 在对话框材质上绘制操作按钮，不单独进行背景采样或模糊。它是一个 [Button](../basic/button)，样式按 `ButtonDefaults.DefaultStyle` → `MiuixTheme.styles.button` → `GlassDialogButtonDefaults.DefaultStyle` → 角色样式 → `MiuixTheme.styles.glassDialogButton` → `style` 的顺序合并。其中的 `Text` 与 `Icon` 会使用样式的内容颜色，文字可使用 `MiuixTheme.textStyles.button`；按钮行宽度由调用方控制，单独使用此按钮不需要 `Scaffold`。

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| onClick | () -> Unit | 启用时点击按钮的回调 | - | 是 |
| modifier | Modifier | 应用于按钮的修饰符 | Modifier | 否 |
| enabled | Boolean | 是否接受输入 | true | 否 |
| role | GlassDialogButtonRole | 操作按钮的配色样式 | GlassDialogButtonRole.Normal | 否 |
| style | MiuixStyle | 填充色与内容色（含 `disabled`）、`cornerRadius`、最小尺寸与 `contentPadding` | MiuixStyle | 否 |
| interactionSource | MutableInteractionSource? | 用于观察或驱动交互的来源 | null | 否 |
| indication | Indication? | 覆盖在填充与内容之上的按压反馈 | GlassDialogButtonDefaults.indication() | 否 |
| content | @Composable RowScope.() -> Unit | 居中的按钮内容 | - | 是 |

`GlassDialogButtonRole` 提供三个值：

| 值 | 说明 |
| --- | --- |
| Normal | 色调填充搭配普通内容颜色 |
| Primary | 主题主色填充及配套内容颜色 |
| Destructive | 色调填充搭配错误色内容 |


### glassDialogSurface 属性 {#glassdialogsurface}

`glassDialogSurface` 返回 `@Composable DialogSurfaceScope.() -> Modifier`，用于 `OverlayDialog` 的 `surface` 插槽。它使用宿主的遮罩、缩放与圆角——`DialogSurfaceScope.cornerTopStart` … `cornerBottomStart` 会跟随对话框 `style` 中设置的 `cornerRadius`；不创建宿主或处理关闭。

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| backdrop | Backdrop? | 排除对话框宿主和遮罩的页面背景采样；null 使用回退 | - | 是 |
| material | GlassMaterial | 模糊及有序颜色层 | GlassDialogDefaults.material() | 否 |
| stroke | EdgeStroke? | 辉光描边；null 移除描边 | GlassDialogDefaults.stroke() | 否 |
| containerColor | Color | 不透明回退填充色 | GlassDialogDefaults.containerColor() | 否 |

### GlassDialogDefaults 对象

#### 常量

| 常量名 | 类型 | 说明 | 值 |
| --- | --- | --- | --- |
| ScrimColor | Color | 宿主应用动画之前的遮罩颜色 | Color(0x33000000) |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| material() | GlassMaterial | 随主题变化的 `GlassMaterials.dialogGlass` 材质 |
| stroke() | EdgeStroke | 随主题选择 `GlassEdgeStrokes.SmallLight` 或 `SmallDark` 辉光描边 |
| containerColor() | Color | 用于不透明回退的主题背景色 |

### GlassDialogButtonDefaults 对象

#### 常量

| 常量名 | 类型 | 说明 | 值 |
| --- | --- | --- | --- |
| CornerRadius | Dp | 默认按钮圆角 | 16.dp |
| MinWidth | Dp | 默认最小宽度 | 0.dp |
| MinHeight | Dp | 默认最小高度 | 50.dp |
| InsideMargin | PaddingValues | 默认内容内边距 | PaddingValues(horizontal = 24.dp) |
| DefaultStyle | MiuixStyle | `Normal` 角色的内置样式：色调填充与内容色、圆角、最小尺寸和内边距 | `GlassDialogButtonDefaults.DefaultStyle` |
| PrimaryStyle | MiuixStyle | `Primary` 角色的覆盖样式 | `GlassDialogButtonDefaults.PrimaryStyle` |
| DestructiveStyle | MiuixStyle | `Destructive` 角色的覆盖样式 | `GlassDialogButtonDefaults.DestructiveStyle` |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| roleStyle(role) | MiuixStyle | 叠加在 `DefaultStyle` 之上的角色覆盖样式 |
| pressedColor() | Color | 主题 `onBackground`，浅色模式透明度为 `31/255`，深色为 `36/255` |
| indication(pressedColor = pressedColor()) | Indication | 以 `pressedColor` 着色的按压叠加效果 |
| buttonColors(role) | ButtonColors | *(已弃用)* 请改用 `DefaultStyle` / `roleStyle(role)` 配合 `GlassDialogButton(style = ...)` |

## 进阶用法

### 为现有对话框应用玻璃材质

已有 `OverlayDialog` 管理布局与显示状态时，可以使用表面工厂。沿用基本示例的 `showDialog` 和不含弹窗的 `backdrop`：

```kotlin
OverlayDialog(
    show = showDialog,
    onDismissRequest = { showDialog = false },
    dimColor = GlassDialogDefaults.ScrimColor,
    motion = DialogMotion.Glass,
    surface = glassDialogSurface(backdrop = backdrop),
) {
    GlassDialogButton(
        onClick = { showDialog = false },
        role = GlassDialogButtonRole.Primary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("确认", style = MiuixTheme.textStyles.button)
    }
}
```

不要将遮罩记录到 `backdrop` 中。设置 `enableWindowDim = false` 可禁用变暗效果。

### 关闭与系统内边距

需要等待离场动画完成的操作可放入 `onDismissFinished`。若隐藏完成前 `show` 重新变为 `true`，则不会调用；应保留对话框组合直到动画完成。

`defaultWindowInsetsPadding = true` 时，宿主应用输入法、导航栏和标题栏内边距。自行提供时可设为 `false`，但顶部安全内边距仍会保留。在嵌套 Scaffold 中，`renderInRootScaffold = false` 选择当前宿主，该宿主必须位于 `backdrop` 记录范围之外。
