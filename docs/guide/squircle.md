# Squircle Shapes

`miuix-squircle` provides smooth-corner fills, clips, borders, and paths. Compared with `RoundedCornerShape`, it gives straight edges a gentler transition into the corners.

## Setup

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-squircle:<version>")
        }
    }
}
```

Android-only:

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-squircle-android:<version>")
}
```

## Platform Support

The modifiers render smooth corners on Android API 33+, Desktop (JVM), iOS, macOS, and Web (WasmJs/Js). On older Android versions, they use standard rounded corners. `Path.addSquircleRect` can draw smooth corners on all supported platforms, including older Android versions.

## Modifiers

### `squircleBackground` — fill only

Draws a background without clipping child content.

```kotlin
Modifier.squircleBackground(
    color = MiuixTheme.colorScheme.primaryVariant,
    cornerRadius = 16.dp,
)
```

### `squircleSurface` — fill + clip

Draws a background and clips child content to the same outline.

```kotlin
Modifier.squircleSurface(
    color = MiuixTheme.colorScheme.primaryVariant,
    cornerRadius = 16.dp,
)
```

### `squircleClip` — clip only

Clips child content without drawing a background.

```kotlin
Modifier.squircleClip(cornerRadius = 16.dp)
```

On Android API 33+, `squircleSurface` and `squircleClip` (including `absolute*`) use a cached offscreen layer, skipping it for circles, circular capsules (`extension = 1.0f`), or 64 px-aligned sizes above 4096 px or 4096 × 2160 px². On Skiko platforms, they clip directly with a cached convex `Path`.

### `squircleBorder` — stroke only

Draws an inner border. Use the lambda overload to read animated width and color during drawing.

```kotlin
Modifier.squircleBorder(
    width = 1.dp,
    color = MiuixTheme.colorScheme.outline,
    cornerRadius = 16.dp,
)
```

## Per-corner & Absolute Radii

`squircleBackground`, `squircleSurface`, and `squircleClip` accept separate radii for each corner. `Start` and `End` follow the layout direction:

```kotlin
Modifier.squircleSurface(
    color = MiuixTheme.colorScheme.secondaryVariant,
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomEnd = 0.dp,
    bottomStart = 0.dp,
)
```

Use the corresponding `absolute*` modifier for fixed left and right corners.

## Customizing the Curve

`extension` sets how far the curve can extend along straight edges. Use `1.0f` for circular arcs or the default `1.1f` for smooth transitions, including where a capsule meets its straight sides. At the same radius, both curves pass through the same 45° point.

## Path API

Use `Path.addSquircleRect` to approximate the same outline for custom drawing or clipping. Dimensions and radii are in pixels.

```kotlin
val path = Path().apply {
    addSquircleRect(
        width = sizePx.width,
        height = sizePx.height,
        cornerRadius = 20.dp.toPx(),
    )
}
```

## Global Toggle

`LocalSquircleEnabled` defaults to `true`. Set it to `false` to use circular arcs for rounded corners in Miuix components, glass surfaces, and squircle modifiers in the subtree. Circles retain their shape.

```kotlin
CompositionLocalProvider(LocalSquircleEnabled provides userPrefersSquircle) {
    AppContent()
}
```

Custom paths are independent of this setting. To match the modifiers, read `isSquircleEnabled()` in composition and pass its result as `squircleEnabled` to `addSquircleRect`. This also follows the fallback on older Android versions.

For your own Compose `clip`, `background`, or shadow, use `rememberSquircleShape(shape)` to resolve a `RoundedCornerShape`, `AbsoluteRoundedCornerShape`, or `GlassShape` using the same setting. Glass components resolve their shapes automatically.

When squircles are enabled, the resolved shape limits each corner to half the shorter side. A plain `RoundedCornerShape` allows a single corner to be larger, so a quarter circle such as `RoundedCornerShape(topStart = 100.dp)` on a 100 dp square resolves to a 50 dp corner. Use the original shape directly when you need such a corner.

For capsules, use `rememberSquircleShape(GlassCapsule)` with those Compose modifiers, or pass `GlassCapsule` directly to a glass modifier. The radius is half the shorter side, so the same shape works for wide and tall capsules and stays circular when its bounds are square.

```kotlin
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape

val pillShape = rememberSquircleShape(GlassCapsule)
```

## Choosing an Approach

| Scenario | API | Why |
| --- | --- | --- |
| Fill only, or animating corners without clipping | `squircleBackground` | No offscreen layer; updates shader uniforms on Android API 33+ |
| Static cards, list items, or edge-to-edge children | `squircleSurface` / `squircleClip` | Caches the offscreen layer across scroll frames on Android and avoids edge fringe on layered content; clips directly on Skiko |
| Clipped content redrawing every frame (video, live canvas) | `Modifier.clip(rememberSquircleShape(...))` | Avoids per-frame offscreen cache misses on Android while keeping convex path clipping |
| Custom drawing, or smooth corners on Android < API 33 | `Path.addSquircleRect` | Works on all platforms; pass `isSquircleEnabled()` to follow `LocalSquircleEnabled` |

## API Reference

### `squircleBackground` / `squircleSurface` / `squircleClip`

| Parameter | Type | Description | Default |
| --- | --- | --- | --- |
| `color` | `Color` | Fill color (omitted on `squircleClip`) | - |
| `cornerRadius` | `Dp` | Uniform corner radius | - |
| `topStart` / `topEnd` / `bottomEnd` / `bottomStart` | `Dp` | Per-corner radii (per-corner overload; `absolute*` uses `topLeft`, `topRight`, `bottomRight`, `bottomLeft`) | - |
| `extension` | `Float` | Maximum corner span as a multiple of the radius; limited to `[1.0, 2.0]` | `SquircleDefaults.Extension` (`1.1f`) |

### `squircleBorder`

| Parameter | Type | Description | Default |
| --- | --- | --- | --- |
| `width` | `Dp` / `() -> Dp` | Stroke width (direct or deferred-read lambda) | - |
| `color` | `Color` / `() -> Color` | Stroke color (direct or deferred-read lambda) | - |
| `cornerRadius` | `Dp` | Uniform corner radius | - |
| `extension` | `Float` | Same as for `squircleBackground` | `SquircleDefaults.Extension` (`1.1f`) |

### `Path.addSquircleRect`

| Parameter | Type | Description | Default |
| --- | --- | --- | --- |
| `width` | `Float` | Path width in pixels | - |
| `height` | `Float` | Path height in pixels | - |
| `cornerRadius` | `Float` | Corner radius in pixels (or `topLeft`, `topRight`, `bottomRight`, `bottomLeft`) | - |
| `extension` | `Float` | Same as for `squircleBackground` | `SquircleDefaults.Extension` (`1.1f`) |
| `squircleEnabled` | `Boolean` | Set to `false` for standard circular corners | `true` |

### `SquircleDefaults`

| Constant | Type | Description | Value |
| --- | --- | --- | ---: |
| `Extension` | `Float` | Default `extension` | `1.1` |
| `ExtensionMin` | `Float` | Lower bound for `Extension` | `1.0` |
| `ExtensionMax` | `Float` | Upper bound for `Extension` | `2.0` |

### Global Toggle & Shape Helpers

| Symbol | Package | Description |
| --- | --- | --- |
| `LocalSquircleEnabled` | `top.yukonga.miuix.kmp.squircle` | `CompositionLocal<Boolean>` controlling smooth corners in the subtree (defaults to `true`) |
| `isSquircleEnabled()` | `top.yukonga.miuix.kmp.squircle` | Effective squircle state combining `LocalSquircleEnabled` and `isRuntimeShaderSupported()` |
| `rememberSquircleShape(shape)` | `top.yukonga.miuix.kmp.squircle` | Resolves `RoundedCornerShape`, `AbsoluteRoundedCornerShape`, or `GlassShape` for the current setting |
| `GlassCapsule` | `top.yukonga.miuix.kmp.material` | Capsule `GlassShape` with radius equal to half the shorter side (stays circular when square) |
