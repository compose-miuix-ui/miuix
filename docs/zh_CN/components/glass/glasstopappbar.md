# GlassTopAppBar

`GlassTopAppBar` 是支持折叠标题和操作插槽的玻璃顶栏。使用 [GlassIconButton](./glassiconbutton) 为导航和操作按钮提供一致的样式。

启用 `expandable` 并传入 `scrollBehavior` 时，背景带透明度随折叠进度变化。其他情况下，内容滚动后背景带淡入，回到顶部时淡出。`backgroundAlpha` 可在两种情况下调节背景带的整体透明度。

默认背景带跟随实测的标题、副标题与 `bottomContent` 高度。渐隐从底边内侧 12.dp 开始，平滑过渡到顶栏下方的 `bandOverhang` 处，保留副标题下方的遮挡，同时提供更长的渐隐尾部，不向外延伸实色段。半透明时完整渐变也位于背景层范围内，不会在滚动至完全不透明时突然多出一块。不增加前景布局高度；自定义画刷保留原有拉伸背景带行为。

采用默认尺寸时，顶栏按钮距窗口顶部至少 12.dp，与 [GlassNavigationRail](./glassnavigationrail) 对齐。自定义 `buttonSize` 会改变按钮在顶栏内的垂直留白。

<div style="position: relative; height: 440px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassTopAppBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning 背景采样
采样区域应包含不透明背景，并排除玻璃表面自身。见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
```

## 基本用法

```kotlin
val backdrop = rememberLayerBackdrop()
val listState = rememberLazyListState()
val scrollBehavior = MiuixScrollBehavior()

Scaffold(
    topBar = {
        GlassTopAppBar(
            title = "资料库",
            isContentScrolled = listState.canScrollBackward,
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                GlassIconButton(onClick = onBack) {
                    Icon(backIcon, contentDescription = "返回")
                }
            },
        )
    },
) { padding ->
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .layerBackdrop(backdrop)
            .background(MiuixTheme.colorScheme.surface),
        contentPadding = padding,
    ) {
        items(50) { index ->
            Text("项目 $index", modifier = Modifier.padding(16.dp))
        }
    }
}
```

只有列表被记录到 `backdrop` 中。玻璃控件自动使用顶栏的背景采样源和材质。

## 组件状态

### 内容位于顶部或已滚动

- 建议将 `listState.canScrollBackward` 传给 `isContentScrolled`。滚动状态控制按钮材质，也控制按滚动状态淡入淡出的背景带。省略 `isContentScrolled` 时，从 `scrollBehavior` 推导滚动状态，未传入滚动行为时视为已滚动。
- 弹性越界也可触发按钮材质切换，以及按滚动状态淡入淡出的背景带。在 `.nestedScroll(...)` 前绑定 `overScrollVertical(onOffsetChanged = ...)`，见[越界回弹示例](/zh_CN/guide/utils#垂直越界回弹)。

### 切换顶栏按钮

可独立传入或移除左右备用插槽，也可用 `showAlternateButtons` 统一切换。普通控件随插槽淡入淡出。每个 `GlassIconButton` 默认以自身中心在 60% 和 100% 之间缩放，同时淡入淡出并过渡自身模糊。退场按钮在动画期间停止响应操作。

```kotlin
GlassTopAppBar(
    title = "Library",
    navigationIcon = { GlassIconButton(onClick = onBack) { Icon(backIcon, contentDescription = "Back") } },
    showAlternateButtons = selecting,
    alternateNavigationIcon = { GlassIconButton(onClick = onClose) { Icon(closeIcon, contentDescription = "Close") } },
    alternateActions = {},
)
```

## 属性

### GlassTopAppBar 属性

以下参数由两个重载共用：

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| title | String | 紧凑标题 | - | 是 |
| modifier | Modifier | 应用于整个顶栏和背景带的修饰符 | Modifier | 否 |
| contentModifier | Modifier | 仅应用于前景顶栏的修饰符 | Modifier | 否 |
| expandable | Boolean | 是否允许大标题展开，false 时固定折叠 | true | 否 |
| backdrop | Backdrop? | 背景采样源，null 时按钮使用回退填充色 | null | 否 |
| largeTitle | String | 展开时的大标题 | title | 否 |
| subtitle | String | 副标题 | "" | 否 |
| scrollBehavior | ScrollBehavior? | 标题折叠与阴影行为 | null | 否 |
| bandBrush | Brush | 背景带渐变 | GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.surface) | 否 |
| bandOverhang | Dp | 背景带向顶栏下方延伸的距离 | GlassTopAppBarDefaults.BandOverhang | 否 |
| titleBlurRadius | Dp | 标题收起/展开过渡时的最大模糊半径 | GlassTopAppBarDefaults.TitleBlurRadius | 否 |
| style | GlassStyle | 渲染样式，不会替换默认按钮材质 | GlassDefaults.Style | 否 |
| alpha | Float | 额外的按钮表面透明度乘数 | 1f | 否 |
| buttonSize | Dp | 内嵌玻璃按钮的默认直径 | GlassTopAppBarDefaults.ButtonSize | 否 |
| buttonShape | GlassShape | 内嵌玻璃按钮的默认形状 | GlassShape(buttonSize / 2) | 否 |
| fill | Color | 按钮回退填充色 | GlassTopAppBarDefaults.buttonFill() | 否 |
| stroke | EdgeStroke? | 按钮描边，null 表示不绘制 | GlassTopAppBarDefaults.buttonStroke() | 否 |
| buttonShadow | GlassShadow? | 按钮阴影，null 表示不绘制 | GlassShadows.Regular | 否 |
| defaultWindowInsetsPadding | Boolean | 应用横向屏幕缺口和导航栏间距，并沿用侧栏的顶部安全区和最小间距。顶栏始终避让顶部系统栏 | true | 否 |
| titleAlpha | () -> Float | 大小标题及副标题在绘制阶段使用的透明度乘数 | { 1f } | 否 |
| navigationIcon | @Composable () -> Unit | 前导控件插槽 | {} | 否 |
| actions | @Composable RowScope.() -> Unit | 尾部操作插槽 | {} | 否 |
| showAlternateButtons | Boolean? | 默认按左右插槽是否非空独立切换，false 强制显示普通按钮 | null | 否 |
| alternateNavigationIcon | (@Composable () -> Unit)? | 备用起始按钮插槽。为 null 时沿用普通插槽 | null | 否 |
| alternateActions | (@Composable RowScope.() -> Unit)? | 备用尾部按钮插槽。为 null 时沿用普通插槽，传空插槽可隐藏尾部按钮 | null | 否 |
| bottomContent | @Composable () -> Unit | 标题下方的内容 | {} | 否 |

显式重叠状态重载额外包含一个必填参数：

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| isContentScrolled | Boolean | 显式按钮材质悬浮状态与背景带显示状态 | - | 是 |

### GlassTopAppBarDefaults 对象 {#glasstopappbardefaults}

#### 常量

| 常量名 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| HorizontalPadding | Dp | 前导与尾部控件边距 | 12.dp |
| RampStart | Dp | 阴影渐变起始偏移 | 0.dp |
| RampDistance | Dp | 阴影渐变对应的滚动距离 | 32.dp |
| TitleBlurRadius | Dp | 标题过渡模糊半径 | 8.dp |
| ButtonSize | Dp | 按钮直径 | 44.dp |
| ProgressiveBlurRadius | Dp | 渐进模糊背景带的最大模糊半径 | 20.dp |
| ProgressiveBlurOverhang | Dp | 渐进模糊背景带向顶栏下方延伸的最小距离 | 18.dp |
| ProgressiveBlurRampDistance | Dp | 渐进模糊背景带淡入所需的滚动距离 | 48.dp |
| PressedContentAlpha | Float | 按下时的内容透明度 | 0.6f |
| BandOverhang | Dp | 背景带向顶栏下方延伸的距离（`progressiveBlur = true` 时不小于 `ProgressiveBlurOverhang`） | 10.dp |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| collapseRamp(scrollBehavior: ScrollBehavior?, visualContentOffset: (() -> Float)? = null) | State\<Float> | 根据传入的位置或滚动行为计算阴影进度；两者均未提供时返回 1f |
| buttonFill() | Color | `surfaceContainerHigh` |
| buttonMaterial() | GlassMaterial | 随主题选择的 `GlassMaterials.puredThinGlass` |
| buttonStroke() | EdgeStroke | 浅色模式为 `GlassEdgeStrokes.SmallLight`，深色模式为 `SmallDark` |
| buttonPressedOverlay() | Color | 浅色模式为透明度 0.10 的黑色，深色模式为透明度 0.14 的白色 |
| bandBrush(color: Color) | Brush | 使用页面颜色创建纵向渐变，顶部半透明并平滑过渡至底部透明 |

## 进阶用法

### 添加标签栏

将 [GlassTabRow 或 GlassSegmentedTabRow](./glasstabrow#inside-glasstopappbar) 放入 `bottomContent`。它们继承背景采样源和模糊，请根据页面滚动状态设置 `surfaceAlpha`。

启用 `progressiveBlur = true` 时，非空的 `bottomContent` 会自动纳入渐进模糊带的覆盖范围。渐变会跟随插槽的实际高度和标题折叠变化，但不会改变布局高度。没有底部内容时，保持紧凑顶栏的覆盖范围。`bottomContent` 中的标签栏使用顶栏的背景上下文，同时保留自身的 Glass 材质和样式。

### 变换前景内容

使用 `contentModifier` 变换前景内容而保持背景带不动，通过 `titleAlpha` 独立控制标题透明度：

```kotlin
GlassTopAppBar(
    title = "资料库",
    isContentScrolled = listState.canScrollBackward,
    backdrop = backdrop,
    scrollBehavior = scrollBehavior,
    contentModifier = Modifier.graphicsLayer { translationY = foregroundOffsetPx },
    titleAlpha = { titleOpacity },
)
```

背景带延伸、按钮阴影和标题模糊不会增加布局高度，请避免父布局裁剪这些内容。
