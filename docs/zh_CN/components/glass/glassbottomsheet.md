---
title: GlassBottomSheet
requiresScaffoldHost: true
prerequisites:
  - 必须在 `Scaffold` 中使用以提供 `MiuixPopupHost`
  - 未在 `Scaffold` 中使用将导致弹出内容无法渲染
  - 支持多个嵌套或并列的 `Scaffold`，无需额外配置
hostComponent: Scaffold
popupHost: MiuixPopupHost
---

# GlassBottomSheet

`GlassBottomSheet` 是从屏幕边缘滑入的玻璃底部抽屉。它支持标题栏、关闭手势、预测性返回和嵌套滚动。

<div style="position: relative; height: 320px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassBottomSheet" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: danger 使用前提
此组件依赖 `Scaffold` 提供的 `MiuixPopupHost` 以显示弹出内容。必须在 `Scaffold` 中使用，否则弹出内容无法正常渲染。
:::

::: warning 背景采样
使用背景采样时，`backdrop` 应记录组件后方的不透明内容，不能包含使用该采样的玻璃表面。配置方式见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.glassBottomSheetSurface
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
```

## 基本用法

页面 `Box` 由 `backdrop` 记录，`Scaffold` 在该采样范围之外承载浮层。

```kotlin
val backdrop = rememberLayerBackdrop()
var showSheet by remember { mutableStateOf(false) }

Scaffold { padding ->
    Box(
        Modifier.fillMaxSize()
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.background)
            .padding(padding),
    ) {
        TextButton(text = "显示抽屉", onClick = { showSheet = true })
    }

    GlassBottomSheet(
        show = showSheet,
        onDismissRequest = { showSheet = false },
        backdrop = backdrop,
        title = "详细信息",
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            repeat(24) { index -> Text("项目 ${index + 1}") }
        }
    }
}
```

关闭时仍须保留组件调用，直到离场动画完成。不要使用 `if (show)` 包裹调用。

浮层可能覆盖页面栏时，应将这些栏包含在 `backdrop` 中，但排除弹窗宿主及遮罩。backdrop 为 null 时使用 `containerColor`，应提供不透明填充色。

内容滚动与额外间距由调用方提供。若底部留白应随内容滚动，应将导航栏内边距放在可滚动内容内部。

::: tip `innerPadding`
默认（`progressiveBlur = false`）时 `innerPadding` 为 `0.dp`；开启 `progressiveBlur = true` 后标题栏悬浮覆盖内容，需为 `content` 或滚动容器应用 `innerPadding`（如 `LazyColumn(contentPadding = innerPadding)`）。
:::

## 属性

### GlassBottomSheet 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| onDismissRequest | () -> Unit | 允许的外部点击、拖动关闭或完成返回手势时调用；更新 `show` 以关闭 | - | 是 |
| show | Boolean | 抽屉的目标显示状态 | - | 是 |
| backdrop | Backdrop? | 不含弹窗的页面背景采样；null 使用不透明回退 | - | 是 |
| modifier | Modifier | 应用于抽屉面板的修饰符 | Modifier | 否 |
| enableWindowDim | Boolean | 绘制并采样动画遮罩 | true | 否 |
| defaultWindowInsetsPadding | Boolean | 应用输入法内边距；顶部安全高度限制始终保留，主体导航栏内边距由调用方提供 | true | 否 |
| allowDismiss | Boolean | 允许外部点击、拖动或返回关闭 | true | 否 |
| enableNestedScroll | Boolean | 在子内容滚动与抽屉拖动之间传递位移 | true | 否 |
| renderInRootScaffold | Boolean | 使用最外层 Scaffold；false 使用当前 Scaffold | true | 否 |
| progressiveBlur | Boolean | 标题栏覆盖于内容之上并在滚动时绘制渐进模糊带；开启时需为 `content` 应用 `innerPadding` | false | 否 |
| title | String? | 可选标题；与 `startAction` / `endAction` 任一非 `null` 时显示标题栏 | null | 否 |
| startAction | (@Composable () -> Unit)? | 标题栏前侧操作 | null | 否 |
| endAction | (@Composable () -> Unit)? | 标题栏后侧操作 | null | 否 |
| headerBottomContent | @Composable () -> Unit | 固定在标题下方、标题栏内部的内容 | {} | 否 |
| sheetMaxWidth | Dp | 抽屉最大宽度 | BottomSheetDefaults.maxWidth | 否 |
| outsideMargin | DpSize | `width` 用作水平外边距；不应用 `height` | BottomSheetDefaults.outsideMargin | 否 |
| material | GlassMaterial | 模糊及有序颜色层 | GlassBottomSheetDefaults.material() | 否 |
| stroke | EdgeStroke? | 辉光描边；null 移除描边 | GlassBottomSheetDefaults.stroke() | 否 |
| containerColor | Color | 不透明回退填充色 | GlassBottomSheetDefaults.containerColor() | 否 |
| dimColor | Color | 应用动画进度之前的遮罩颜色 | GlassBottomSheetDefaults.ScrimColor | 否 |
| style | MiuixStyle | 面板样式，按 `BottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.bottomSheet` → `GlassBottomSheetDefaults.DefaultStyle` → `MiuixTheme.styles.glassBottomSheet` → `style` 的顺序合并：`cornerRadius`（顶角；底角保持直角）、`contentPadding` 以及 `BottomSheetDefaults.TitlePart` / `DragHandlePart` 颜色。填充由 `material` 与 `containerColor` 决定，`background` 不生效 | MiuixStyle | 否 |
| onDismissFinished | (() -> Unit)? | 隐藏动画完成后调用；隐藏被取消时不调用 | null | 否 |
| scrollOffset | (() -> Float)? | 外部滚动偏移（像素）；`null` 时自动跟踪嵌套滚动 | null | 否 |
| content | @Composable (PaddingValues) -> Unit | 接收顶部标题栏内边距的抽屉主体内容（`progressiveBlur` 为 `false` 时为 `0.dp`） | - | 是 |

### glassBottomSheetSurface 属性 {#glassbottomsheetsurface}

`glassBottomSheetSurface` 返回 `@Composable BottomSheetSurfaceScope.() -> Modifier`，用于 `OverlayBottomSheet` 的 `surface` 插槽。尺寸、内边距、拖动手柄和手势由宿主管理；表面使用宿主的遮罩及 `BottomSheetSurfaceScope.cornerTopStart` / `cornerTopEnd`，它们跟随抽屉 `style` 中设置的 `cornerRadius`。

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| backdrop | Backdrop? | 排除抽屉宿主和遮罩的页面背景采样；null 使用回退 | - | 是 |
| material | GlassMaterial | 模糊及有序颜色层 | GlassBottomSheetDefaults.material() | 否 |
| stroke | EdgeStroke? | 辉光描边；null 移除描边 | GlassBottomSheetDefaults.stroke() | 否 |
| containerColor | Color | 不透明回退填充色 | GlassBottomSheetDefaults.containerColor() | 否 |

### GlassBottomSheetDefaults 对象

#### 常量

| 常量名 | 类型 | 说明 | 值 |
| --- | --- | --- | --- |
| ScrimColor | Color | 宿主应用动画之前的遮罩颜色 | GlassDialogDefaults.ScrimColor（`Color(0x33000000)`） |
| InsideMargin | DpSize | 默认面板内容内边距 | `DpSize(12.dp, 0.dp)` |
| DefaultStyle | MiuixStyle | 内置样式：12.dp 水平 `contentPadding` | `GlassBottomSheetDefaults.DefaultStyle` |
| ProgressiveBlurRadius | Dp | 渐进模糊标题带的最大模糊半径 | `32.dp` |
| ProgressiveBlurOverhang | Dp | 渐进模糊标题带向标题栏下方延伸的距离 | `24.dp` |
| ButtonSize | Dp | 标题栏操作按钮直径 | `44.dp` |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| material() | GlassMaterial | 随主题变化的 `GlassMaterials.dialogGlass`，与 GlassDialog 共用 |
| stroke() | EdgeStroke | 随主题选择 `GlassEdgeStrokes.MiddleLight` 或 `MiddleDark` 辉光描边 |
| containerColor() | Color | 默认不透明回退填充色 |
| buttonFill() | Color | 标题栏按钮回退填充色 |
| buttonMaterial() | GlassMaterial | 随主题变化的标题栏按钮 `GlassMaterials.puredThinGlass` 材质 |
| buttonStroke() | EdgeStroke | 标题栏按钮的小尺寸辉光描边 |

## 进阶用法

### 为现有抽屉应用玻璃材质

已有 `OverlayBottomSheet` 管理布局与显示状态时，可以使用表面工厂。沿用基本示例的 `showSheet` 和不含弹窗的 `backdrop`：

```kotlin
OverlayBottomSheet(
    show = showSheet,
    onDismissRequest = { showSheet = false },
    title = "详细信息",
    dimColor = GlassBottomSheetDefaults.ScrimColor,
    motion = SheetMotion.Glass,
    surface = glassBottomSheetSurface(backdrop = backdrop),
) {
    Column(
        Modifier.verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
    ) {
        repeat(24) { index -> Text("项目 ${index + 1}") }
    }
}
```

不要将遮罩记录到 `backdrop` 中。设置 `enableWindowDim = false` 可禁用变暗效果。

### 关闭与系统内边距

`allowDismiss = false` 会阻止外部点击、拖动和返回关闭抽屉，调用方仍可直接更新 `show`。可滚动子内容需要向抽屉传递位移时，应保留 `enableNestedScroll = true`。

需要等待离场动画完成的操作可放入 `onDismissFinished`。若将 `show` 设回 `true` 取消隐藏，则不会调用。不要使用 `if (showSheet)` 包裹抽屉。

`defaultWindowInsetsPadding = true` 时添加输入法内边距，自行提供时可设为 `false`。抽屉仍受顶部安全内边距限制，主体内容的导航栏内边距由调用方负责。在嵌套 Scaffold 中，`renderInRootScaffold = false` 选择当前宿主，该宿主必须位于 `backdrop` 记录范围之外。
