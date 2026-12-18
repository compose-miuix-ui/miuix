# Styles System

Miuix builds its component styling layer on Compose Foundation's Styles API (`CustomStyle` / `StyleResolver`). Instead of accepting separate `colors`, `cornerRadius`, `insideMargin`, and size parameters on every component, migrated components in `miuix-ui` and `miuix-preference` take a unified `style: MiuixStyle = MiuixStyle` parameter and resolve visual properties lazily during layout and draw phases without triggering recomposition on state changes.

## Layering & Precedence

Every styled component merges up to three layers in order, where later declarations win per property:

```
ComponentDefaults.DefaultStyle  →  MiuixTheme.styles.<slot>  →  explicit `style` parameter
```

Preference and menu wrappers in `miuix-preference` add their own module slot after `MiuixTheme.styles.basicComponent` (or `iconButton`):

```
BasicComponentDefaults.DefaultStyle
  → MiuixTheme.styles.basicComponent
  → MiuixTheme.styles.<preferenceSlot>
  → explicit `style` parameter
```

Trailing or embedded controls (`Switch`, `Checkbox`, `RadioButton`, `Slider`, `DropdownImpl`) keep their own dedicated style parameter (`switchStyle`, `checkboxStyle`, `radioButtonStyle`, `sliderStyle`, `dropdownStyle`) and merge from their own component defaults and theme slot.

## Authoring a `MiuixStyle`

Define reusable styles as top-level `val`s (or inside `remember(...)` when capturing dynamic Compose state) to preserve stability:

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
        Text("Submit")
    }
}
```

Inside a `MiuixStyle { ... }` block, `colors` (`MiuixTheme.colorScheme`), `textStyles` (`MiuixTheme.textStyles`), `colorSchemeMode`, and `isDynamicColor` are available directly without making the style `@Composable`. Because colors are read lazily from `StyleLocal`s during resolution, a single top-level `MiuixStyle` automatically adapts to light/dark mode and dynamic color changes.

### Common Style Properties

| Category | DSL Functions |
| --- | --- |
| Surface & Shape | `background(color / brush)`, `cornerRadius(radius)` / `cornerRadius(topStart, topEnd, bottomEnd, bottomStart)`, `squircleExtension(extension)`, `clip(clip)` |
| Content | `contentColor(color)` |
| Border & Shadow | `border(width, color / brush)`, `borderWidth(width)`, `borderColor(color)`, `dropShadow(...)` |
| Spacing & Size | `contentPadding(...)`, `width(...)`, `height(...)`, `size(...)`, `minWidth(...)`, `minHeight(...)`, `minSize(...)`, `maxWidth(...)`, `maxHeight(...)` |
| Graphics Layer | `alpha(alpha)`, `scale(...)`, `translation(x, y)`, `rotationZ(degrees)`, `transformOrigin(x, y)` |

### State Blocks & Animations

| State Block | Meaning |
| --- | --- |
| `pressed { ... }` | Pointer press interaction |
| `hovered { ... }` | Pointer hover interaction |
| `focused { ... }` | Focus state |
| `disabled { ... }` | `enabled = false` |
| `selected { ... }` | Selection state (`RadioButton`, `TabRow`, navigation items, dropdown items, `NumberPicker`) |
| `checked { ... }` | Toggle state (`Switch`) |
| `triStateToggleOn` / `Off` / `Indeterminate` | Tri-state toggle (`Checkbox`) |
| `holdDown { ... }` | Miuix hold-down highlight state (`Card`, `IconButton`, `BasicComponent`) |
| `dragging { ... }` | Drag state (`Slider`, `ScrollBar`) |

Wrap state-driven property changes in `animate(spec)` or `animate(toSpec, fromSpec)` to transition smoothly in the draw/layer phase. Built-in spring presets live on `MiuixStyleMotion` (`Default`, `PressEnter`, `PressExit`, `HoverEnter`, `HoverExit`).

### Sub-Parts (`part(...)`)

Composite components expose typed `MiuixStylePartKey` constants on their `*Defaults` object so you can style child elements from a single `style` argument:

```kotlin
val customSwitchStyle = MiuixStyle {
    cornerRadius(6.dp)
    part(SwitchDefaults.ThumbPart) {
        size(18.dp)
        cornerRadius(4.dp)
    }
}
```

| Component | Part Keys |
| --- | --- |
| `BasicComponent` | `BasicComponentDefaults.TitlePart`, `SummaryPart` |
| `BreadcrumbBar` | `BreadcrumbBarDefaults.ItemPart`, `SeparatorPart` |
| `DropdownImpl` | `DropdownDefaults.SummaryPart`, `IndicatorPart` |
| `NavigationRailItem` | `NavigationRailDefaults.IndicatorPart` |
| `OverlayBottomSheet` / `WindowBottomSheet` | `BottomSheetDefaults.TitlePart`, `DragHandlePart` |
| `OverlayDialog` / `WindowDialog` | `DialogDefaults.TitlePart`, `SummaryPart` |
| `SearchBar` / `InputField` | `SearchBarDefaults.LabelPart`, `LeadingIconPart` |
| `Slider` / `VerticalSlider` / `RangeSlider` | `SliderDefaults.ThumbPart`, `KeyPointPart` |
| `Snackbar` | `SnackbarDefaults.ActionPart`, `DismissActionPart` |
| `Switch` | `SwitchDefaults.ThumbPart` |
| `TabRow` / `TabRowWithContour` | `TabRowDefaults.IndicatorPart`, `TabPart` |
| `TextField` | `TextFieldDefaults.LabelPart` |
| `RichTooltip` | `TooltipDefaults.TitlePart`, `ActionPart` |
| `TopAppBar` / `SmallTopAppBar` | `TopAppBarDefaults.LargeTitlePart`, `SubtitlePart` |

## Theme-Level Styles (`MiuixStyles`)

Pass a `MiuixStyles` instance to `MiuixTheme(styles = ...)` for app-wide defaults, or override a subtree with `ProvideMiuixStyles(...)` (which merges into the ambient `MiuixTheme.styles` by default):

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
    // All buttons, cards, and SwitchPreferences inherit AppStyles
}
```

### Extending Slots Across Modules

`MiuixStyles` is backed by `MiuixStyleSlotKey`, allowing companion modules and apps to register their own theme slots without modifying `miuix-ui`. `miuix-preference` uses this mechanism in `PreferenceStyleSlots` to expose `arrowPreference`, `switchPreference`, `checkboxPreference`, `radioButtonPreference`, `sliderPreference`, `dropdownPreference`, `spinnerPreference`, `dropdownMenu`, and `iconDropdownMenu` on both `MiuixStyles` and `MiuixStyles.Builder`:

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

## Migration from Legacy Parameters

Legacy `colors`, `cornerRadius`, `insideMargin`, and similar visual parameters are retained as `@Deprecated(DeprecationLevel.WARNING)` compatibility overloads for one release cycle and will be removed in a subsequent release.

| Legacy Usage | `MiuixStyle` Replacement |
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

::: tip Glass Components
`miuix-glass` components take `MiuixStyle` for everything it can express — colors, corner radii, padding and state changes — through slots such as `MiuixTheme.styles.glassCard`, `glassDialog`, `glassPopup`, `glassNavigationBar` and `glassTabRow` (import them from `top.yukonga.miuix.kmp.style`). The shader-driven optics stay dedicated parameters: backdrop, `GlassMaterial`, `EdgeStroke`, `GlassShadow`, `GlassShape`, the opaque fallback `containerColor`, and geometry that feeds the glass shape or motion. Where a component already had a `style: GlassStyle` parameter (navigation bar and rail, tab rows), it is now named `glassStyle`, and `style` is the `MiuixStyle`. `GlassTopAppBar`, `GlassSearchOverlay`, `GlassIconButton`, `GlassFloatingActionButton` and `GlassFloatingToolbar` have no style-expressible parameters and keep `style: GlassStyle`. `ColorPicker` / `ColorPalette` retain their existing APIs.
:::
