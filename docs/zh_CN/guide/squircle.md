# 平滑圆角

`miuix-squircle` 提供平滑圆角的填充、裁剪、描边和路径。与 `RoundedCornerShape` 相比，它让直边到圆角的过渡更平滑。

## 配置

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-squircle:<version>")
        }
    }
}
```

仅限 Android 项目：

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-squircle-android:<version>")
}
```

## 平台支持

平滑圆角修饰符支持 Android API 33 及以上版本、桌面端（JVM）、iOS、macOS 和 Web（WasmJs/Js）。在较低版本的 Android 上，修饰符会使用普通圆角。`Path.addSquircleRect` 在所有受支持的平台上都能绘制平滑圆角，包括较低版本的 Android。

## Modifier 用法

### `squircleBackground` — 仅填充

绘制背景，不裁剪子内容。

```kotlin
Modifier.squircleBackground(
    color = MiuixTheme.colorScheme.primaryVariant,
    cornerRadius = 16.dp,
)
```

### `squircleSurface` — 填充 + 裁剪

绘制背景，并沿同一轮廓裁剪子内容。

```kotlin
Modifier.squircleSurface(
    color = MiuixTheme.colorScheme.primaryVariant,
    cornerRadius = 16.dp,
)
```

### `squircleClip` — 仅裁剪

裁剪子内容，不绘制背景。

```kotlin
Modifier.squircleClip(cornerRadius = 16.dp)
```

`squircleSurface` 和 `squircleClip`（含 `absolute*` 变体）通常使用离屏层。普通圆弧胶囊（`extension = 1.0f`）会跳过离屏层；任一边超过 4096 px 或面积超过 4096 × 2160 px² 时，改用路径裁剪。

### `squircleBorder` — 仅描边

沿轮廓向内描边。宽度或颜色需要随动画变化时，可以用 lambda 重载在绘制阶段读取。

```kotlin
Modifier.squircleBorder(
    width = 1.dp,
    color = MiuixTheme.colorScheme.outline,
    cornerRadius = 16.dp,
)
```

## 每角独立半径与绝对圆角

`squircleBackground`、`squircleSurface` 和 `squircleClip` 支持为每个角分别设置半径。`Start` 和 `End` 随布局方向切换：

```kotlin
Modifier.squircleSurface(
    color = MiuixTheme.colorScheme.secondaryVariant,
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomEnd = 0.dp,
    bottomStart = 0.dp,
)
```

要固定左右位置，请使用对应的 `absolute*` 修饰符。

## 调整曲线参数

`extension` 控制曲线沿直边的最大延伸范围。`1.0f` 使用普通圆弧，默认值 `1.1f` 让直边平滑过渡到圆角或胶囊端部。半径相同时，两种曲线经过同一个 45° 位置。

## Path API

使用 `Path.addSquircleRect` 生成近似轮廓，用于自定义绘制或裁剪。尺寸和半径均以像素为单位。

```kotlin
val path = Path().apply {
    addSquircleRect(
        width = sizePx.width,
        height = sizePx.height,
        cornerRadius = 20.dp.toPx(),
    )
}
```

## 全局开关

`LocalSquircleEnabled` 默认为 `true`。设为 `false` 后，当前作用域内的 Miuix 组件、玻璃表面和平滑圆角修饰符改用普通圆弧。正圆保持原形。

```kotlin
CompositionLocalProvider(LocalSquircleEnabled provides userPrefersSquircle) {
    AppContent()
}
```

自定义路径独立于此设置。要与修饰符保持一致，请在 `@Composable` 中读取 `isSquircleEnabled()`，并将结果传给 `addSquircleRect` 的 `squircleEnabled` 参数。这样路径也会在较低版本的 Android 上使用普通圆角。

如果直接使用 Compose 的 `clip`、`background` 或投影，先用 `rememberSquircleShape(shape)` 解析 `RoundedCornerShape`、`AbsoluteRoundedCornerShape` 或 `GlassShape`。玻璃组件会自动解析形状。

启用平滑圆角时，解析后的形状会将每个圆角半径限制为短边的一半。普通的 `RoundedCornerShape` 允许单个圆角超过这一限制，因此在 100 dp 的正方形上，`RoundedCornerShape(topStart = 100.dp)` 这样的四分之一圆会变成 50 dp 圆角。需要这类圆角时，请直接使用原始形状。

胶囊可用 `rememberSquircleShape(GlassCapsule)` 配合这些 Compose 修饰符，也可直接把 `GlassCapsule` 传给玻璃修饰符。半径取实际短边的一半，同一形状适用于横向和纵向胶囊，正方形尺寸下保持正圆。

```kotlin
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape

val pillShape = rememberSquircleShape(GlassCapsule)
```

## API 参考

### `squircleBackground` / `squircleSurface` / `squircleClip`

| 参数 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| `color` | `Color` | 填充颜色（`squircleClip` 无此参数） | - |
| `cornerRadius` | `Dp` | 统一圆角半径 | - |
| `topStart` / `topEnd` / `bottomEnd` / `bottomStart` | `Dp` | 每角独立半径（`absolute*` 对应 `topLeft`、`topRight`、`bottomRight`、`bottomLeft`） | - |
| `extension` | `Float` | 圆角最大延伸范围，以半径为单位，取值限制在 `[1.0, 2.0]` | `SquircleDefaults.Extension`（`1.1f`） |

### `squircleBorder`

| 参数 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| `width` | `Dp` / `() -> Dp` | 描边宽度（直接值或延迟读取 lambda） | - |
| `color` | `Color` / `() -> Color` | 描边颜色（直接值或延迟读取 lambda） | - |
| `cornerRadius` | `Dp` | 统一圆角半径 | - |
| `extension` | `Float` | 同 `squircleBackground` | `SquircleDefaults.Extension`（`1.1f`） |

### `Path.addSquircleRect`

| 参数 | 类型 | 说明 | 默认值 |
| --- | --- | --- | --- |
| `width` | `Float` | 路径宽度（像素） | - |
| `height` | `Float` | 路径高度（像素） | - |
| `cornerRadius` | `Float` | 圆角半径（像素；按角重载为 `topLeft`、`topRight`、`bottomRight`、`bottomLeft`） | - |
| `extension` | `Float` | 同 `squircleBackground` | `SquircleDefaults.Extension`（`1.1f`） |
| `squircleEnabled` | `Boolean` | 设为 `false` 时使用普通圆弧 | `true` |

### `SquircleDefaults`

| 常量 | 类型 | 说明 | 值 |
| --- | --- | --- | ---: |
| `Extension` | `Float` | `extension` 的默认值 | `1.1` |
| `ExtensionMin` | `Float` | `Extension` 下限 | `1.0` |
| `ExtensionMax` | `Float` | `Extension` 上限 | `2.0` |

### 全局开关与形状辅助

| 符号 | 所在包 | 说明 |
| --- | --- | --- |
| `LocalSquircleEnabled` | `top.yukonga.miuix.kmp.squircle` | 控制当前作用域是否启用平滑圆角的 `CompositionLocal<Boolean>`（默认 `true`） |
| `isSquircleEnabled()` | `top.yukonga.miuix.kmp.squircle` | 结合 `LocalSquircleEnabled` 与 `isRuntimeShaderSupported()` 的生效状态 |
| `rememberSquircleShape(shape)` | `top.yukonga.miuix.kmp.squircle` | 按当前设置解析 `RoundedCornerShape`、`AbsoluteRoundedCornerShape` 或 `GlassShape` |
| `GlassCapsule` | `top.yukonga.miuix.kmp.material` | 半径为短边一半的胶囊 `GlassShape`（正方形尺寸下保持正圆） |
