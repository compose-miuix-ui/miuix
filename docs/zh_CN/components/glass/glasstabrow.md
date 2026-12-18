# GlassTabRow

`GlassTabRow` 提供 primary 和 neutral 配色的等宽玻璃标签；`GlassScrollableTabRow` 按标签内容自适应宽度并支持横向滚动；`GlassSegmentedTabRow` 使用相连轨道和滑动指示器。三者的选中状态均由调用方管理。

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassTabRow" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning 背景采样
采样区域应包含不透明背景，并排除玻璃表面自身。见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
```

## 基本用法

`GlassTabRow` 允许背景采样源为空，`GlassSegmentedTabRow` 则要求非空。

### Primary 独立胶囊

```kotlin
val tabs = listOf("首页", "小组件", "主题")
var selectedIndex by remember { mutableIntStateOf(0) }

GlassTabRow(
    tabs = tabs,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.fillMaxWidth(),
)
```

Primary 配色使用主题主色填充选中标签。

### Neutral 独立胶囊

页面内容已经使用强调色时，可以选择 neutral 配色，并单独设置对应的较矮高度：

```kotlin
GlassTabRow(
    tabs = tabs,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.fillMaxWidth(),
    height = GlassTabRowDefaults.NeutralHeight,
    style = GlassTabRowDefaults.NeutralStyle,
)
```

### 可滚动胶囊

```kotlin
val scrollableTabs = listOf("全部", "应用", "游戏", "媒体", "工具", "更新")
var selectedIndex by remember { mutableIntStateOf(0) }

GlassScrollableTabRow(
    tabs = scrollableTabs,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.fillMaxWidth(),
)
```

每个胶囊按标签文本自适应宽度（不小于 `minTabWidth`），超出容器宽度时支持横向滚动。

### 相连分段轨道

```kotlin
GlassSegmentedTabRow(
    tabs = tabs,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.fillMaxWidth(),
)
```

请提供有界宽度和互不相同的标签。标签支持点击或横向拖动选择，等宽排列，长文本显示省略号。

## 组件状态

### 静止表面与玻璃表面

有背景采样源时，`surfaceAlpha` 控制材质进度；没有背景采样源时，它作用于整个标签。零透明度不会禁用点击。

## 属性

### GlassTabRow 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| tabs | List\<String> | 按顺序排列且互不相同的标签文本 | - | 是 |
| selectedIndex | Int | 当前标签索引 | - | 是 |
| onSelect | (Int) -> Unit | 返回所点击标签索引的回调 | - | 是 |
| backdrop | Backdrop? | 背景采样源，允许为 null | - | 是 |
| modifier | Modifier | 应用于标签栏的修饰符 | Modifier | 否 |
| glassStyle | GlassStyle | material 为 null 时使用的模糊样式 | GlassDefaults.Style | 否 |
| alpha | Float | 材质色层、描边和阴影的透明度乘数；无背景采样源时作用于整个胶囊绘制 | 1f | 否 |
| surfaceAlpha | Float | 材质进度，限制到 0–1；无背景采样源时还会乘到整个胶囊的绘制透明度上 | 1f | 否 |
| stroke | EdgeStroke? | 每个胶囊的描边，null 表示不绘制 | GlassTabRowDefaults.stroke() | 否 |
| shadow | GlassShadow? | 每个胶囊的阴影，null 表示不绘制 | GlassShadows.Float | 否 |
| material | GlassMaterial? | 胶囊材质，null 时使用样式提供的模糊 | GlassTabRowDefaults.material() | 否 |
| height | Dp | 胶囊固定高度 | GlassTabRowDefaults.Height | 否 |
| tabGap | Dp | 胶囊之间的间距 | GlassTabRowDefaults.TabGap | 否 |
| style | MiuixStyle | 标签颜色与内边距，叠加在 `GlassTabRowDefaults.DefaultStyle` 与 `MiuixTheme.styles.glassTabRow` 之上：`TabPart` 设置材质出现后的填充、标签颜色与内边距，`RestingPart` 设置材质出现前的填充（`background`）与静止描边强度（`alpha`），两者均支持 `selected` 状态 | MiuixStyle | 否 |
| indication | Indication? | 按下标签时的覆盖反馈 | GlassTabRowDefaults.indication() | 否 |


### GlassScrollableTabRow 属性 {#glassscrollabletabrow}

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| tabs | List\<String> | 按顺序排列且互不相同的标签文本 | - | 是 |
| selectedIndex | Int | 当前标签索引 | - | 是 |
| onSelect | (Int) -> Unit | 返回所点击标签索引的回调 | - | 是 |
| backdrop | Backdrop? | 背景采样源，允许为 null | - | 是 |
| modifier | Modifier | 应用于标签栏的修饰符 | Modifier | 否 |
| contentPadding | PaddingValues | 滚动容器内边距 | PaddingValues(0.dp) | 否 |
| glassStyle | GlassStyle | material 为 null 时使用的模糊样式 | GlassDefaults.Style | 否 |
| alpha | Float | 材质色层、描边和阴影的透明度乘数；无背景采样源时作用于整个胶囊绘制 | 1f | 否 |
| surfaceAlpha | Float | 材质进度，限制到 0–1；无背景采样源时还会乘到整个胶囊的绘制透明度上 | 1f | 否 |
| stroke | EdgeStroke? | 每个胶囊的描边，null 表示不绘制 | GlassTabRowDefaults.stroke() | 否 |
| shadow | GlassShadow? | 每个胶囊的阴影，null 表示不绘制 | GlassShadows.Float | 否 |
| material | GlassMaterial? | 胶囊材质，null 时使用样式提供的模糊 | GlassTabRowDefaults.material() | 否 |
| height | Dp | 胶囊固定高度 | GlassTabRowDefaults.Height | 否 |
| tabGap | Dp | 胶囊之间的间距 | GlassTabRowDefaults.TabGap | 否 |
| minTabWidth | Dp | 每个胶囊的最小宽度 | GlassTabRowDefaults.MinTabWidth | 否 |
| style | MiuixStyle | 与 GlassTabRow 相同的标签样式 | MiuixStyle | 否 |

### GlassSegmentedTabRow 属性 {#glasssegmentedtabrow}

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| tabs | List\<String> | 按顺序排列且互不相同的标签文本 | - | 是 |
| selectedIndex | Int | 当前标签索引 | - | 是 |
| onSelect | (Int) -> Unit | 返回所点击标签索引的回调 | - | 是 |
| backdrop | Backdrop | 背景采样源 | - | 是 |
| modifier | Modifier | 应用于轨道的修饰符 | Modifier | 否 |
| glassStyle | GlassStyle | material 为 null 时使用的模糊样式 | GlassDefaults.Style | 否 |
| alpha | Float | 材质色层、描边和阴影的透明度乘数 | 1f | 否 |
| surfaceAlpha | Float | 材质进度，限制到 0–1 | 1f | 否 |
| stroke | EdgeStroke? | 轨道描边，null 表示不绘制 | GlassSegmentedTabRowDefaults.stroke() | 否 |
| shadow | GlassShadow? | 轨道阴影，null 表示不绘制 | GlassShadows.Float | 否 |
| material | GlassMaterial? | 轨道材质，null 时使用样式提供的模糊 | GlassSegmentedTabRowDefaults.material() | 否 |
| height | Dp | 轨道固定高度 | GlassSegmentedTabRowDefaults.Height | 否 |
| style | MiuixStyle | 叠加在 `GlassSegmentedTabRowDefaults.DefaultStyle` 与 `MiuixTheme.styles.glassSegmentedTabRow` 之上：根 `background` 为材质进度为零时的轨道填充，`IndicatorPart` 为指示器填充（支持 `pressed`），`TabPart` 为标签颜色与内边距（支持 `selected`） | MiuixStyle | 否 |

### GlassTabColors 属性 *(已弃用)* {#glasstabcolors}

*(已弃用)* 请改用 `GlassTabRow(style = ...)` 中的 `TabPart` / `RestingPart`，按下覆盖色改用 `indication` 参数。

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| selectedContainerColor | Color | 选中胶囊填充色 | - | 是 |
| selectedContentColor | Color | 选中标签颜色 | - | 是 |
| restingContainerColor | Color | 材质进度为零时的未选中填充色 | - | 是 |
| containerColor | Color | 材质进度为一时的未选中填充色 | - | 是 |
| contentColor | Color | 未选中标签颜色 | - | 是 |
| pressedOverlayColor | Color | 任意胶囊按下时的覆盖色，不区分选中状态 | - | 是 |
| restingStrokeAlpha | Float | 未选中胶囊的额外静止描边强度 | - | 是 |

### GlassTabRowDefaults 对象 {#glasstabrowdefaults}

#### 常量

| 常量名 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| Height | Dp | Primary 胶囊高度 | 40.dp |
| NeutralHeight | Dp | 搭配 neutral 配色的高度 | 35.dp |
| TabGap | Dp | 胶囊之间的间距 | 12.dp |
| TabPaddingHorizontal | Dp | 内容水平内边距 | 16.dp |
| TabPaddingVertical | Dp | 内容垂直内边距 | 6.dp |
| MinTabWidth | Dp | GlassScrollableTabRow 中每个胶囊的最小宽度 | 76.dp |
| TabPart | MiuixStylePartKey | 每个标签在材质出现后的样式部件 | — |
| RestingPart | MiuixStylePartKey | 每个标签在材质出现前的样式部件 | — |
| DefaultStyle | MiuixStyle | 强调色样式：选中填充为 `primary` | `GlassTabRowDefaults.DefaultStyle` |
| NeutralStyle | MiuixStyle | 叠加在 `DefaultStyle` 之上的中性样式：选中填充在浅色模式为 `#FF383838`，深色模式为 `#FFE6E6E6`；搭配 `NeutralHeight` 使用 | `GlassTabRowDefaults.NeutralStyle` |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| shape(height: Dp = Height) | GlassShape | 半径为 height / 2、smoothing 为 0f 的胶囊 |
| material() | GlassMaterial | 随主题选择的 `GlassMaterials.puredThinGlass` |
| stroke() | EdgeStroke | 浅色模式为 `GlassEdgeStrokes.MiddleLight`，深色模式为 `MiddleDark` |
| pressedOverlayColor() | Color | 按下覆盖色：浅色模式为透明度 0.05 的黑色，深色模式为透明度 0.16 的白色 |
| indication(pressedColor = pressedOverlayColor()) | Indication | 以 `pressedColor` 着色的按下反馈 |
| primaryColors(selectedContainerColor: Color = MiuixTheme.colorScheme.primary, containerColor: Color = Color.Transparent) | GlassTabColors | *(已弃用)* 强调色配色，参数设置选中填充和材质激活后的未选中填充 |
| neutralColors() | GlassTabColors | *(已弃用)* 中性配色，选中填充在浅色模式为 `#FF383838`，深色模式为 `#FFE6E6E6`；材质激活后的未选中填充为透明色 |

### GlassSegmentedTabRowDefaults 对象 {#glasssegmentedtabrowdefaults}

#### 常量

| 常量名 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| Height | Dp | 轨道高度 | 40.dp |
| TrackPadding | Dp | 标签和指示器周围的内缩 | 3.dp |
| TabGap | Dp | 标签区域之间的间距 | 8.dp |
| TabPaddingHorizontal | Dp | 标签内容水平内边距 | 16.dp |
| IndicatorPart | MiuixStylePartKey | 滑动指示器的样式部件 | — |
| TabPart | MiuixStylePartKey | 标签文字的样式部件 | — |
| DefaultStyle | MiuixStyle | 内置样式：静止轨道填充、指示器常态与按下填充及标签颜色 | `GlassSegmentedTabRowDefaults.DefaultStyle` |

#### 方法

| 方法名 | 返回类型 | 说明 |
| --- | --- | --- |
| shape(height: Dp = Height) | GlassShape | 半径为 height / 2、smoothing 为 0f 的胶囊 |
| material() | GlassMaterial | 随主题选择的 `GlassMaterials.puredThinGlass` |
| stroke() | EdgeStroke | 浅色模式为 `GlassEdgeStrokes.MiddleLight`，深色模式为 `MiddleDark` |
| restingTrackColor() | Color | *(已弃用)* 浅色模式为白色；深色模式为透明度 0.133 的白色叠加到 surface |
| indicatorColor() | Color | *(已弃用)* 浅色模式为透明度 0.06 的黑色，深色模式为透明度 0.133 的白色 |
| indicatorPressedColor() | Color | *(已弃用)* 浅色模式为透明度 0.14 的黑色，深色模式为透明度 0.26 的白色 |

## 进阶用法

### 自定义颜色

```kotlin
GlassTabRow(
    tabs = tabs,
    selectedIndex = selectedIndex,
    onSelect = { selectedIndex = it },
    backdrop = backdrop,
    modifier = Modifier.fillMaxWidth(),
    style = MiuixStyle {
        part(GlassTabRowDefaults.TabPart) {
            selected {
                background(colors.primaryContainer)
                contentColor(colors.onPrimaryContainer)
            }
        }
    },
)
```

旧的 `style: GlassStyle`、`colors` 以及 `GlassSegmentedTabRow` 的 `trackColor`、`indicatorColor`、`selectedContentColor`、`contentColor` 重载保留一个版本，并标记为 `@Deprecated`。

### 在 GlassTopAppBar 中使用 {#inside-glasstopappbar}

内嵌标签栏继承顶栏的背景采样源和模糊，但保留自身的材质颜色和 `surfaceAlpha`：

```kotlin
val isContentScrolled = listState.canScrollBackward

GlassTopAppBar(
    title = "资料库",
    isContentScrolled = isContentScrolled,
    backdrop = backdrop,
    scrollBehavior = scrollBehavior,
    bottomContent = {
        GlassTabRow(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onSelect = { selectedIndex = it },
            backdrop = backdrop,
            surfaceAlpha = if (isContentScrolled) 1f else 0f,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )
    },
)
```

根据页面滚动状态设置 `surfaceAlpha`；标签栏不会自动共享顶栏的材质过渡。
