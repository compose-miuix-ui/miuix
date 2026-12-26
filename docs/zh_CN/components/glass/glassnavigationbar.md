# GlassNavigationBar

`GlassNavigationBar` 是用于切换主要页面的悬浮导航栏。调用方管理选中状态和页面导航。

<div style="position: relative; height: 320px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassNavigationBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning 背景采样
采样区域应包含不透明背景，并排除玻璃表面自身。见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
```

## 基本用法

传入 `backdrop = null` 时使用主题的 `surfaceContainer` 填充色。

```kotlin
var selectedIndex by remember { mutableIntStateOf(0) }
val items = listOf(
    GlassNavigationItem(homeIcon, label = "首页"),
    GlassNavigationItem(libraryIcon, label = "资料库"),
)

GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.padding(horizontal = 24.dp),
)
```

导航项等宽排列，标签最多两行。拖动时预览，松手时提交选中项。取消手势会恢复调用方的选择。键盘和无障碍操作即时选中。为纯图标项提供 `contentDescription`。

`visible` 变为 true 时，完全隐藏的导航栏会等待 100 ms 再显示，仍在退场的导航栏会从当前缩放位置直接折返。

## 上下文操作栏

`GlassActionBar` 在页面底部槽位居中显示，可独立用于侧边导航或顶部导航布局。

```kotlin
import top.yukonga.miuix.kmp.glass.GlassActionBar

GlassActionBar(
    items = actions,
    onAction = { index -> performAction(index) },
    backdrop = backdrop,
    visible = showActions,
)
```

替换正在退场的底栏时，设置 `enterDelayMillis = 100L`。独立使用时默认立即入场。高度、图标、文字及按压胶囊沿用底栏规格。每项最多 82 dp，栏的左右各留 8 dp，整栏最多 344 dp。

`onAction` 接收被激活的项目索引。`defaultWindowInsetsPadding` 默认开启，`style`、`alpha`、`stroke` 和 `material` 可设置玻璃外观。

## 属性

### GlassNavigationBar 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| items | List\<GlassNavigationItem> | 按顺序排列的目的地 | - | 是 |
| selectedIndex | Int | 当前目的地索引 | - | 是 |
| onSelect | (Int) -> Unit | 指针、键盘和无障碍选择的回调 | - | 是 |
| backdrop | Backdrop? | 背景采样源；null 时使用主题纯色填充 | - | 是 |
| modifier | Modifier | 应用于胶囊和尾部操作组合的修饰符 | Modifier | 否 |
| defaultWindowInsetsPadding | Boolean | 是否应用窗口嵌入边距及基于屏幕圆角的底部间距，见[窗口边距](#窗口边距) | true | 否 |
| style | GlassStyle | 渲染样式 | GlassDefaults.Style | 否 |
| shape | GlassShape | 导航栏轮廓，圆角遵循当前平滑圆角设置 | GlassNavigationBarDefaults.shape() | 否 |
| alpha | Float | 胶囊材质透明度乘数 | 1f | 否 |
| visible | Boolean | 整个组合的目标可见状态 | true | 否 |
| stroke | EdgeStroke? | 胶囊描边，null 表示不绘制 | GlassNavigationBarDefaults.stroke() | 否 |
| shadow | GlassShadow? | 胶囊阴影，null 表示不绘制 | GlassShadows.Float | 否 |
| height | Dp | 胶囊最小高度 | GlassNavigationBarDefaults.Height | 否 |
| material | GlassMaterial? | 胶囊主体。null 时使用模糊后的背景作为主体 | GlassNavigationBarDefaults.material() | 否 |
| indicatorColor | Color | 静止时的指示器填充色 | GlassNavigationBarDefaults.indicatorColor() | 否 |
| indicatorPressedColor | Color | 按下时的指示器填充色 | GlassNavigationBarDefaults.indicatorPressedColor() | 否 |
| selectedColor | Color | 选中图标和标签颜色 | 动态主题用 `primary`，其他主题用 `onBackground` | 否 |
| unselectedColor | Color | 未选中图标和标签颜色 | MiuixTheme.colorScheme.onBackground | 否 |
| capsuleMaxWidth | Dp | 导航胶囊的最大宽度，不含尾部按钮与间距 | Dp.Unspecified | 否 |
| trailingAction | (@Composable () -> Unit)? | 胶囊外的独立操作。显隐时以按钮中心为锚点，在 0% 和 100% 之间缩放，同时变化透明度和自身模糊。 | null | 否 |

### GlassActionBar 属性 {#glassactionbar}

| 参数 | 类型 | 说明 | 默认值 | 必填 |
| --- | --- | --- | --- | --- |
| items | `List<GlassNavigationItem>` | 操作列表 | - | 是 |
| onAction | (Int) -> Unit | 点击的操作索引 | - | 是 |
| backdrop | Backdrop? | 背景采样源 | - | 是 |
| modifier | Modifier | 外层容器 | Modifier | 否 |
| visible | Boolean | 目标可见性 | true | 否 |
| defaultWindowInsetsPadding | Boolean | 平台安全边距 | true | 否 |
| enterDelayMillis | Long | 完全隐藏后的入场延迟（毫秒） | 0L | 否 |
| style | GlassStyle | 玻璃样式 | GlassDefaults.Style | 否 |
| alpha | Float | 表面透明度 | 1f | 否 |
| stroke | EdgeStroke? | 胶囊描边 | GlassNavigationBarDefaults.stroke() | 否 |
| material | GlassMaterial? | 可选主体材质 | GlassNavigationBarDefaults.material() | 否 |
| shadow | GlassShadow? | 外阴影 | GlassShadows.Float | 否 |
| height | Dp | 最小高度 | GlassNavigationBarDefaults.Height | 否 |
| contentColor | Color | 图标及文字颜色 | MiuixTheme.colorScheme.onBackground | 否 |
| indicatorColor | Color | 按压背景色 | GlassNavigationBarDefaults.indicatorPressedColor() | 否 |

### GlassNavigationItem 属性 {#glassnavigationitem}

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| icon | ImageVector | 目的地图标 | - | 是 |
| label | String? | 图标下方的标签 | null | 否 |
| contentDescription | String? | 无障碍描述，未指定时使用 label | null | 否 |
| badge | (@Composable () -> Unit)? | 显示在该项图标上的可选徽章，通常是一个 `Badge` | null | 否 |

### GlassNavigationBarDefaults 对象 {#glassnavigationbardefaults}

#### 常量

| 常量名 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| MaxItemWidth | Dp | 单项宽度上限 | 82.dp |
| MaxWidth | Dp | 胶囊宽度上限 | 344.dp |
| Height | Dp | 胶囊最小高度 | 54.dp |
| ActionSpacing | Dp | 胶囊与尾部操作之间的间距 | 12.dp |
| IconSize | Dp | 目的地图标尺寸 | 25.dp |
| LabelSize | Dp | 按当前密度转换为 sp 的标签字号 | 11.dp |
| LargeLabelSize | Dp | 字体缩放至少为 1.6 时的标签字号 | 16.dp |
| ContentPaddingVertical | Dp | 图标与标签组合的垂直内边距 | 6.dp |
| LabelSpacing | Dp | 图标与标签间距 | 0.dp |
| IndicatorPaddingVertical | Dp | 指示器上下内缩 | 3.dp |
| ContentPaddingHorizontal | Dp | 目的地的水平内缩 | 8.dp |
| IndicatorOverhang | Dp | 指示器在目的地两侧各延伸的距离 | 5.dp |
| PressedAlpha | Float | 按下时的目的地内容透明度 | 0.6f |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| maxWidth(itemCount) | Dp | 按项目数及左右边距计算限宽，负数按零项处理 |
| shape() | GlassShape | 遵循 `isSquircleEnabled()` 的胶囊轮廓 |
| material() | GlassMaterial | 随主题选择的 `puredThinGlass`，动态主题叠加表面色 |
| stroke() | EdgeStroke | 随主题选择的 `MiddleLight` 或 `MiddleDark` 描边 |
| indicatorColor() | Color | 指示器颜色，浅色模式透明度为 0.06，深色为 0.12 |
| indicatorPressedColor() | Color | 同一颜色，浅色模式透明度为 0.16，深色为 0.26 |

指示器在动态主题中取 `primary`，其他情况下浅色模式取黑色，深色模式取白色。

## 进阶用法

### 窗口边距

`defaultWindowInsetsPadding = true`（默认）时，整组底栏的底部间距取系统底部嵌入边距与最小间距 `(R × 0.38).coerceIn(12.dp, 28.dp)` 中的较大值，其中 `R` 为屏幕圆角半径，规则与 `FloatingNavigationBar` 相同。`R` 未知或为 0 时（除 Android 外的所有平台）最小间距为 21.dp。iOS 上底栏会向主屏幕指示条区域下沉 13.dp，并与底边保持至少 21.dp，以对齐原生标签栏。

设置 `defaultWindowInsetsPadding = false` 可自行处理窗口边距。

### 独立尾部操作

在 `trailingAction` 中传入 `GlassIconButton`，并指定背景采样源和尺寸：

```kotlin
import top.yukonga.miuix.kmp.glass.GlassIconButton

GlassNavigationBar(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    trailingAction = {
        GlassIconButton(
            onClick = openSearch,
            backdrop = backdrop,
            size = GlassNavigationBarDefaults.Height,
        ) {
            Icon(searchIcon, contentDescription = "搜索")
        }
    },
)
```
