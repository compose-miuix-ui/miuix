# 样式系统

Miuix 基于 Compose Foundation 的 Styles API（`CustomStyle` / `StyleResolver`）构建组件样式层。`miuix-ui` 与 `miuix-preference` 中已完成迁移的组件不再分散接收 `colors`、`cornerRadius`、`insideMargin` 等视觉参数，而是统一通过 `style: MiuixStyle = MiuixStyle` 声明样式。所有视觉属性都在布局和绘制阶段按需解析，按压、悬停或禁用状态切换时不会触发重组。

## 样式层级与覆盖顺序

每个支持样式的组件都会按以下顺序合并三层定义，后声明的同名属性覆盖前者：

```
ComponentDefaults.DefaultStyle  →  MiuixTheme.styles.<插槽>  →  组件参数传入的 style
```

`miuix-preference` 中的偏好项和菜单组件会在 `MiuixTheme.styles.basicComponent`（或 `iconButton`）之后追加自身模块的插槽：

```
BasicComponentDefaults.DefaultStyle
  → MiuixTheme.styles.basicComponent
  → MiuixTheme.styles.<preference 插槽>
  → 组件参数传入的 style
```

内嵌子控件（`Switch`、`Checkbox`、`RadioButton`、`Slider`、`DropdownImpl`）保留独立的样式参数（`switchStyle`、`checkboxStyle`、`radioButtonStyle`、`sliderStyle`、`dropdownStyle`），各自从对应的组件默认样式与主题插槽合并。

## 编写 `MiuixStyle`

将静态样式定义为顶层 `val`；若样式块内捕获了运行期 Compose 状态，则用 `remember(...)` 缓存，避免每次重组重新创建样式对象：

```kotlin
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleMotion
import top.yukonga.miuix.kmp.style.then

private val AccentButtonStyle = ButtonDefaults.PrimaryStyle then MiuixStyle {
    cornerRadius(12.dp)
    pressed {
        animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
            scale(0.96f)
            background(colors.primaryVariant)
        }
    }
    hovered {
        animate(MiuixStyleMotion.HoverEnter, MiuixStyleMotion.HoverExit) {
            border(1.5.dp, colors.onPrimary.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun SubmitButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        style = AccentButtonStyle,
    ) {
        Text("提交")
    }
}
```

在 `MiuixStyle { ... }` 作用域内可直接读取 `colors`（`MiuixTheme.colorScheme`）、`textStyles`（`MiuixTheme.textStyles`）、`colorSchemeMode` 与 `isDynamicColor`，无需将样式函数标为 `@Composable`。这些令牌在解析阶段通过 `StyleLocal` 延迟读取，顶层定义的单个 `MiuixStyle` 会在浅色/深色模式与动态取色切换时自动生效。

### 常用样式属性

| 分类 | DSL 函数 |
| --- | --- |
| 表面与圆角 | `background(color / brush)`、`cornerRadius(radius)` / `cornerRadius(topStart, topEnd, bottomEnd, bottomStart)`、`squircleExtension(extension)`、`clip(clip)` |
| 内容颜色 | `contentColor(color)` |
| 边框与阴影 | `border(width, color / brush)`、`borderWidth(width)`、`borderColor(color)`、`dropShadow(...)` |
| 间距与尺寸 | `contentPadding(...)`、`width(...)`、`height(...)`、`size(...)`、`minWidth(...)`、`minHeight(...)`、`minSize(...)`、`maxWidth(...)`、`maxHeight(...)` |
| 图形变换 | `alpha(alpha)`、`scale(...)`、`translation(x, y)`、`rotationZ(degrees)`、`transformOrigin(x, y)` |

### 状态块与过渡动画

| 状态块 | 适用场景 |
| --- | --- |
| `pressed { ... }` | 按压态 |
| `hovered { ... }` | 指针悬停态 |
| `focused { ... }` | 获焦态 |
| `disabled { ... }` | `enabled = false` 禁用态 |
| `selected { ... }` | 选中态（`RadioButton`、`TabRow`、导航项、下拉项、`NumberPicker`） |
| `checked { ... }` | 勾选态（`Switch`） |
| `triStateToggleOn` / `Off` / `Indeterminate` | 三态勾选（`Checkbox`） |
| `holdDown { ... }` | Miuix 长按/弹层展开高亮态（`Card`、`IconButton`、`BasicComponent`） |
| `dragging { ... }` | 拖拽态（`Slider`、`ScrollBar`） |

在状态块内使用 `animate(spec)` 或 `animate(toSpec, fromSpec)` 包裹属性，可在绘制和图层阶段平滑过渡。`MiuixStyleMotion` 内置了 `Default`、`PressEnter`、`PressExit`、`HoverEnter` 与 `HoverExit` 五组弹簧预设。

### 子部位样式（`part(...)`）

复合组件在对应的 `*Defaults` 对象中公开了 `MiuixStylePartKey` 常量，可在同一个 `style` 块内定制内部子元素：

```kotlin
val customSwitchStyle = MiuixStyle {
    cornerRadius(6.dp)
    part(SwitchDefaults.ThumbPart) {
        size(18.dp)
        cornerRadius(4.dp)
    }
}
```

| 组件 | 子部位键 |
| --- | --- |
| `BasicComponent` | `BasicComponentDefaults.TitlePart`、`SummaryPart` |
| `BreadcrumbBar` | `BreadcrumbBarDefaults.ItemPart`、`SeparatorPart` |
| `DropdownImpl` | `DropdownDefaults.SummaryPart`、`IndicatorPart` |
| `NavigationRailItem` | `NavigationRailDefaults.IndicatorPart` |
| `OverlayBottomSheet` / `WindowBottomSheet` | `BottomSheetDefaults.TitlePart`、`DragHandlePart` |
| `OverlayDialog` / `WindowDialog` | `DialogDefaults.TitlePart`、`SummaryPart` |
| `SearchBar` / `InputField` | `SearchBarDefaults.LabelPart`、`LeadingIconPart` |
| `Slider` / `VerticalSlider` / `RangeSlider` | `SliderDefaults.ThumbPart`、`KeyPointPart` |
| `Snackbar` | `SnackbarDefaults.ActionPart`、`DismissActionPart` |
| `Switch` | `SwitchDefaults.ThumbPart` |
| `TabRow` / `TabRowWithContour` | `TabRowDefaults.IndicatorPart`、`TabPart` |
| `TextField` | `TextFieldDefaults.LabelPart` |
| `RichTooltip` | `TooltipDefaults.TitlePart`、`ActionPart` |
| `TopAppBar` / `SmallTopAppBar` | `TopAppBarDefaults.LargeTitlePart`、`SubtitlePart` |

## 主题级样式（`MiuixStyles`）

通过 `MiuixTheme(styles = ...)` 为整个应用配置组件默认样式，或使用 `ProvideMiuixStyles(...)` 覆盖局部子树（默认与外层 `MiuixTheme.styles` 合并）：

```kotlin
val AppStyles = MiuixStyles {
    button = MiuixStyle {
        cornerRadius(10.dp)
    }
    card = MiuixStyle {
        cornerRadius(12.dp)
        border(1.dp, colors.outline)
    }
    switchPreference = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 14.dp)
    }
}

MiuixTheme(
    controller = controller,
    styles = AppStyles,
) {
    // 子树内的按钮、卡片与 SwitchPreference 自动应用 AppStyles
}
```

### 跨模块扩展插槽

`MiuixStyles` 底层以 `MiuixStyleSlotKey` 存储插槽，扩展模块或业务代码无需修改 `miuix-ui` 就能注册专属插槽。`miuix-preference` 通过 `PreferenceStyleSlots` 在 `MiuixStyles` 与 `MiuixStyles.Builder` 上扩展了 `arrowPreference`、`switchPreference`、`checkboxPreference`、`radioButtonPreference`、`sliderPreference`、`dropdownPreference`、`spinnerPreference`、`dropdownMenu` 与 `iconDropdownMenu` 九个插槽。自定义扩展方式如下：

```kotlin
object MyStyleSlots {
    val Banner = MiuixStyleSlotKey("MyApp.Banner")
}

val MiuixStyles.banner: MiuixStyle
    get() = this[MyStyleSlots.Banner]

var MiuixStyles.Builder.banner: MiuixStyle
    get() = this[MyStyleSlots.Banner]
    set(value) {
        this[MyStyleSlots.Banner] = value
    }
```

## 从旧版参数迁移

原有的 `colors`、`cornerRadius`、`insideMargin` 等独立视觉参数已标记为 `@Deprecated(DeprecationLevel.WARNING)`，会在当前过渡版本保留兼容，并在后续版本移除。

| 旧版写法 | `MiuixStyle` 迁移写法 |
| --- | --- |
| `TextButton(..., colors = ButtonDefaults.textButtonColorsPrimary())` | `TextButton(..., style = ButtonDefaults.PrimaryStyle)` |
| `Card(cornerRadius = 12.dp, insideMargin = PaddingValues(16.dp), colors = CardDefaults.defaultColors(color = bg))` | `Card(style = MiuixStyle { cornerRadius(12.dp); contentPadding(16.dp); background(bg) })` |
| `Switch(..., colors = SwitchDefaults.switchColors(checkedTrackColor = c))` | `Switch(..., style = MiuixStyle { checked { background(c) } })` |
| `BasicComponent(titleColor = ..., summaryColor = ..., insideMargin = ...)` | `BasicComponent(style = MiuixStyle { contentPadding(...); part(BasicComponentDefaults.TitlePart) { contentColor(...) }; part(BasicComponentDefaults.SummaryPart) { contentColor(...) } })` |
| `SliderPreference(..., insideMargin = ..., sliderHeight = 28.dp)` | `SliderPreference(..., style = MiuixStyle { contentPadding(...) }, sliderStyle = MiuixStyle { height(28.dp) })` |
| `OverlayDialog(..., backgroundColor = bg, cornerRadius = 24.dp)` | `OverlayDialog(..., style = MiuixStyle { background(bg); cornerRadius(24.dp) })` |
| `GlassCard(insideMargin = ..., colors = GlassCardDefaults.colors(color = bg))` | `GlassCard(style = MiuixStyle { contentPadding(...); background(bg) })` |
| `GlassNavigationBar(..., style = GlassStyles.X, selectedColor = c)` | `GlassNavigationBar(..., glassStyle = GlassStyles.X, style = MiuixStyle { part(GlassNavigationBarDefaults.ItemPart) { selected { contentColor(c) } } })` |
| `GlassTabRow(..., colors = GlassTabRowDefaults.neutralColors())` | `GlassTabRow(..., style = GlassTabRowDefaults.NeutralStyle)` |

::: tip 玻璃组件
`miuix-glass` 玻璃组件中凡是 `MiuixStyle` 能表达的部分——颜色、圆角、内边距与状态变化——都通过 `style` 设置，并提供 `MiuixTheme.styles.glassCard`、`glassDialog`、`glassPopup`、`glassNavigationBar`、`glassTabRow` 等主题插槽（从 `top.yukonga.miuix.kmp.style` 导入）。由着色器驱动的光学属性仍为独立参数：背景采样源、`GlassMaterial`、`EdgeStroke`、`GlassShadow`、`GlassShape`、不透明回退色 `containerColor`，以及参与玻璃形状或动效计算的几何尺寸。原本带有 `style: GlassStyle` 参数的组件（导航栏、侧边导航栏、标签栏）现将其改名为 `glassStyle`，`style` 则为 `MiuixStyle`。`GlassTopAppBar`、`GlassSearchOverlay`、`GlassIconButton`、`GlassFloatingActionButton` 与 `GlassFloatingToolbar` 没有可由样式表达的参数，继续使用 `style: GlassStyle`。`ColorPicker` 与 `ColorPalette` 保持原有 API 不变。
:::
