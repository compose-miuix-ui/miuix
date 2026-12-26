# 主题系统

Miuix 提供了一套完整的主题系统，使您能够轻松地在整个应用中保持一致的设计风格。整个主题系统由颜色方案、文本样式与组件样式（`MiuixStyles`）组成。

## 使用 MiuixTheme

使用 `ThemeController` 控制配色模式，然后用 `MiuixTheme` 包裹内容：

```kotlin
@Composable
fun App() {
    // 可用模式：System、Light、Dark、MonetSystem、MonetLight、MonetDark
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) { /* 内容 */ }
}
```

使用 `ColorSchemeMode.System` / `ColorSchemeMode.MonetSystem` 时会自动跟随系统深色模式。

### 具体方式

- **动态取色 (Monet)**

  使用 `ThemeController` 的 `Monet` 模式启用动态取色。
  - 如果提供了 `keyColor`，将从该种子颜色生成配色方案。
  - 如果 `keyColor` 为 `null`（默认），则尝试使用系统的壁纸颜色（Android "Material You"）。
  - 两种取色来源共用同一套 Miuix 表面、控件和文字色彩角色。

  ```kotlin
  @Composable
  fun AppWithMonet() {
      val controller = remember {
          ThemeController(
              ColorSchemeMode.MonetSystem, // 或 MonetLight、MonetDark
              // keyColor = Color(0xFF3482FF) // 可选：自定义种子颜色
          )
      }
      MiuixTheme(controller = controller) { /* 内容 */ }
  }
  ```

- **调色板风格与颜色规范**

  通过 `paletteStyle` 和 `colorSpec` 自定义 Monet 动态取色使用的调色板风格和颜色规范：

  ```kotlin
  val controller = remember {
      ThemeController(
          ColorSchemeMode.MonetSystem,
          keyColor = Color(0xFF3482FF),
          paletteStyle = ThemePaletteStyle.Vibrant,
          colorSpec = ThemeColorSpec.Spec2025
      )
  }
  MiuixTheme(controller = controller) { /* 内容 */ }
  ```

  ::: tip 提示
  `ThemeColorSpec.Spec2025` 仅由 `TonalSpot`、`Neutral`、`Vibrant` 与 `Expressive` 调色板风格支持，其他风格会自动降级为 `Spec2021`（`Cmf` 风格会自动使用 2026 规范）。
  :::

- **手动控制深色模式**

  使用 `isDark` 参数显式控制深色状态，覆盖系统设置。

  ```kotlin
  val controller = remember {
      ThemeController(
          ColorSchemeMode.System,
          isDark = true // 强制深色模式
      )
  }
  ```

- **Controller 中的自定义配色**

  您也可以直接将自定义的 `lightColors` 和 `darkColors` 传递给 `ThemeController`。

  ```kotlin
  val controller = remember {
      ThemeController(
          ColorSchemeMode.System,
          lightColors = myLightColors,
          darkColors = myDarkColors
      )
  }
  ```

- **直接使用**

  直接传入颜色方案到 `MiuixTheme(colors = ...)`，用于在不使用 Controller 的情况下完全自定义：

  ```kotlin
  @Composable
  fun AppWithColors() {
      val colors = lightColorScheme() // 或 darkColorScheme()
      MiuixTheme(colors = colors) { /* 内容 */ }
  }
  ```

## ThemeController

`ThemeController` 管理当前 Miuix 主题的配色方案。

### ThemeController 属性

| 属性名          | 类型              | 说明                                          | 默认值                      |
| --------------- | ----------------- | --------------------------------------------- | --------------------------- |
| colorSchemeMode | ColorSchemeMode   | 配色模式                                      | ColorSchemeMode.System      |
| lightColors     | Colors            | 浅色配色方案                                  | lightColorScheme()          |
| darkColors      | Colors            | 深色配色方案                                  | darkColorScheme()           |
| keyColor        | Color?            | 动态取色的种子颜色。`null` 时使用系统壁纸颜色 | null                        |
| colorSpec       | ThemeColorSpec    | Material 颜色规范版本                         | ThemeColorSpec.Spec2021     |
| paletteStyle    | ThemePaletteStyle | 动态取色的调色板风格                          | ThemePaletteStyle.TonalSpot |
| isDark          | Boolean?          | 覆盖系统深色模式。`null` 时跟随系统           | null                        |

### ColorSchemeMode

| 值          | 说明                        |
| ----------- | --------------------------- |
| System      | 跟随系统浅色/深色设置       |
| Light       | 强制浅色模式                |
| Dark        | 强制深色模式                |
| MonetSystem | 动态取色，跟随系统浅色/深色 |
| MonetLight  | 动态取色，强制浅色模式      |
| MonetDark   | 动态取色，强制深色模式      |

### ThemePaletteStyle

| 值         | 色彩规范           | 说明                                   |
| ---------- | ------------------ | -------------------------------------- |
| TonalSpot  | Spec2021, Spec2025 | 默认 Material You 风格，平衡的色调变化 |
| Neutral    | Spec2021, Spec2025 | 柔和、低彩度调色板                     |
| Vibrant    | Spec2021, Spec2025 | 高彩度、鲜艳调色板                     |
| Expressive | Spec2021, Spec2025 | 大胆且富有艺术感的创意配色             |
| Rainbow    | Spec2021           | 广谱多色相调色板                       |
| FruitSalad | Spec2021           | 活泼的多色相调色板                     |
| Monochrome | Spec2021           | 单色灰度调色板                         |
| Fidelity   | Spec2021           | 紧密匹配种子颜色                       |
| Content    | Spec2021           | 从内容颜色派生，最大程度保持准确性     |
| Cmf        | Spec2026 (自动)    | Color, Material, Finish (CMF) 调色板   |

### ThemeColorSpec

| 值       | 说明                                                          |
| -------- | ------------------------------------------------------------- |
| Spec2021 | 原始 Material Design 3 颜色规范                               |
| Spec2025 | 2025 颜色规范（TonalSpot、Neutral、Vibrant、Expressive 支持） |

## MiuixTheme 对象

通过 `MiuixTheme` 对象访问当前主题值：

```kotlin
val colors = MiuixTheme.colorScheme
val textStyles = MiuixTheme.textStyles
val styles = MiuixTheme.styles
val mode = MiuixTheme.colorSchemeMode
val isDynamic = MiuixTheme.isDynamicColor
```

| 属性            | 类型             | 说明                                                               |
| --------------- | ---------------- | ------------------------------------------------------------------ |
| colorScheme     | Colors           | 当前颜色方案                                                       |
| textStyles      | TextStyles       | 当前文本样式                                                       |
| styles          | MiuixStyles      | 当前组件样式配置（详见[样式系统](/zh_CN/guide/styles)）            |
| colorSchemeMode | ColorSchemeMode? | 当前配色模式（使用直接 `colors` 重载时为 null）                    |
| isDynamicColor  | Boolean          | 当前模式是否为 Monet 动态取色模式                                  |

## 自定义主题

可以通过以下方式进行主题自定义：

- 通过 `ThemeController(ColorSchemeMode.*)` 选择配色模式。
- 选择动态配色：`MonetSystem` / `MonetLight` / `MonetDark`。
- 通过 `paletteStyle` 选择调色板风格，通过 `colorSpec` 选择颜色规范。
- 传入 `textStyles` 覆盖文本样式：

```kotlin
val customTextStyles = defaultTextStyles(
    title1 = TextStyle(
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold
    ),
    // 其他文本样式...
)

val controller = remember { ThemeController(ColorSchemeMode.Light) }
MiuixTheme(
    controller = controller,
    textStyles = customTextStyles
) {
    // 您的应用内容
}
```

## 跟随系统深色模式

跟随系统深色模式已内置，使用 `ColorSchemeMode.System` 即可：

```kotlin
@Composable
fun MyApp() {
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        // 应用内容
    }
}
```

### OriginOS 深色模式适配

OriginOS 可能会在深色模式下对系统应用进行额外的颜色转换，导致配色与所选 Miuix 主题不一致。

如果系统应用已提供浅色和深色主题，可在 `AndroidManifest.xml` 的 `<application>` 中添加以下配置，禁用该颜色转换：

```xml
<meta-data
    android:name="android.vivo_nightmode_support"
    android:value="false" />
```

`ColorSchemeMode.System` 仍会跟随系统深色模式。

## 屏幕缺口适配 (`ProvideDisplayCutoutFix`)

Miuix 在 `MiuixTheme` 根组合项中默认集成了 `ProvideDisplayCutoutFix`。

在部分 Android OEM 设备上（尤其是横屏平板设备和折叠屏设备），系统在向 View 树派发窗口边距时，可能会缺失屏幕缺口信息（导致 `WindowInsets.displayCutout` 为 0），从而引起侧边导航栏或顶部应用栏被摄像头挖孔遮挡。

`ProvideDisplayCutoutFix` 会在 Android 11+（API 30+）读取底层的 `WindowManager.currentWindowMetrics` 并动态补齐缺失的缺口数据，让所有依赖标准 Insets 的组件（如 `NavigationRail`、`TopAppBar`、`Scaffold`、`ListPopup` 等）均能正常识别并安全避让缺口。

例如，在魅族 Flyme 上横屏使用小窗时，即使系统派发给小窗的左侧缺口边距为 0，`WindowManager.currentWindowMetrics` 仍可能返回窗口外的摄像头挖孔信息。为避免小窗左侧出现多余的留白，`ProvideDisplayCutoutFix` 仅在当前窗口边界与 `WindowManager.maximumWindowMetrics.bounds` 一致时使用窗口指标中的缺口信息。其他情况下，使用系统派发给当前窗口的 `DisplayCutout`，以便在分屏时仍能补齐缺失的缺口边距。

### 手动调用

通常情况下由 `MiuixTheme` 自动挂载，无需手动调用。如果存在未被 `MiuixTheme` 包裹的自定义窗口或独立层级，也可按需手动引入：

```kotlin
ProvideDisplayCutoutFix()
```

### 禁用缺口修复

如果应用需要自行完全接管窗口边距或保持系统原始行为，可通过 `LocalDisplayCutoutFixEnabled` 显式关闭：

```kotlin
CompositionLocalProvider(LocalDisplayCutoutFixEnabled provides false) {
    MiuixTheme {
        // 禁用自动缺口修复的内容
    }
}
```
