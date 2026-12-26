# Navigation Support

`miuix-nav` is a self-contained Compose Multiplatform navigation runtime with **continuous stack depth** as its core model. The whole back stack is driven by a single `Animatable<Float>` (`animatedTop`); every entry's visuals are a pure function of its relative depth. This makes continuous push/pop, fully custom float-driven transitions, and 1:1 gesture back fall out naturally. It has **zero dependency** on `androidx.navigation3`.

## Setup

Add the dependency to your `build.gradle.kts`:

```kotlin
implementation("top.yukonga.miuix.kmp:miuix-nav:<version>")
```

Annotate your route hierarchy with `@Serializable` so the back stack can be saved and restored across configuration changes and process death.

## Basic usage

```kotlin
import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack

@Serializable
sealed interface Route : NavKey {
    @Serializable data object Home : Route
    @Serializable data class Detail(val id: String) : Route
}

@Composable
fun App() {
    val backStack = rememberNavBackStack<Route>(Route.Home)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
    ) {
        entry<Route.Home> {
            HomeScreen(onOpen = { id -> backStack.add(Route.Detail(id)) })
        }
        entry<Route.Detail> { route ->
            DetailScreen(route.id, onBack = { backStack.removeLastOrNull() })
        }
    }
}
```

`rememberNavBackStack` returns a `NavBackStack` (a `SnapshotStateList<NavKey>`). Operate it directly (`add` / `removeLastOrNull`) or wrap it in `NavController` for `push` / `pop` / `replace` / `popUntil`.

::: warning
`rememberNavBackStack` is `inline fun <reified T : NavKey>`. When you seed it with a single concrete key, pass the route **supertype** as the explicit type argument — `rememberNavBackStack<Route>(Route.Home)` — so the whole sealed hierarchy is serializable. Writing `rememberNavBackStack(Route.Home)` infers `T = Route.Home`, and pushing other subtypes (e.g. `Route.Detail`) will later fail to serialize for save/restore.
:::

## Continuous push and pop

Because the stack is driven by one float, pushing or popping several entries at once animates as a single continuous sweep instead of collapsing into one top-level cross-fade:

```kotlin
// Push three at once: animatedTop goes N -> N+3 over one shared animation.
backStack.add(Route.Detail("1"))
backStack.add(Route.Detail("2"))
backStack.add(Route.Detail("3"))

// Pop back to root: animatedTop goes N -> 0, continuous reverse motion.
while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
```

The reconciler classifies each change as `Push` / `Pop` / `MultiPush(n)` / `MultiPop(n)` / `Replace` / `ReplaceAll`, surfaced to transitions via `NavTransitionScope.change` so you can animate a multi-pop differently from a single pop.

## Transitions

A built-in preset library is available as `NavTransitions`:

| Preset | Description |
| :-- | :-- |
| `MiuixDefault` (default) | Full-width slide + quarter-width parallax + light covered alpha falloff |
| `Modal` | Bottom-up slide; lower layer stays visible |
| `Expansion` | Expands the component bound to the destination route into a page |
| `None` | Instant, no animation |

Sliding presets use the orthogonal `NavDisplayEffects` corner clip. `Expansion` owns its animated clip. The fullscreen dim scrim still comes from `NavDisplayEffects.dimAmount`; each transition shapes its curve via `scrimFraction`.

Set a global default on `NavDisplay(transition = ...)` and override per route with `entry(transition = ...)`:

```kotlin
NavDisplay(backStack, transition = NavTransitions.MiuixDefault) {
    entry<Route.Home> { HomeScreen() }
    entry<Route.Detail>(transition = NavTransitions.Modal) { DetailScreen(it.id) }
}
```

## Component expansion

Use `NavTransitions.Expansion` globally or per entry. Bind the source component to its destination route and navigate normally.

<div style="position: relative; height: 420px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../compose/index.html?id=navExpand" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

```kotlin
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource

NavDisplay(
    backStack,
    transition = NavTransitions.expansion(containerColor = MiuixTheme.colorScheme.surface),
) {
    entry<Route.Home> {
        val destination = Route.Detail("1")
        Card(
            modifier = Modifier.navTransitionSource(destination, containerColor = MiuixTheme.colorScheme.surfaceContainer),
            onClick = { if (destination !in backStack) backStack.add(destination) },
        ) {
            BasicComponent(title = "Open details")
        }
    }
    entry<Route.Detail> { route ->
        DetailScreen(route.id, onBack = { backStack.removeLastOrNull() })
    }
}
```

- Attach `navTransitionSource` after padding and before the background/clip. Match the source's `containerColor` and `shape` (`RoundedCornerShape`, `CircleShape`, `RectangleShape`, or a custom `Shape`, defaulting to `RoundedCornerShape(16.dp)`); custom shapes must be a single convex or star-shaped contour (polygonal or curved, such as a rounded star) without holes.
- For opaque pages, `Expansion` resolves its container fill from `expansion(containerColor = ...)`, `NavDisplayEffects.backdropColor`, or the source's `containerColor`. Pass explicit `Color.Transparent` on `navTransitionSource(containerColor = Color.Transparent)` (for frameless/transparent sources such as top-bar icon buttons) and/or `NavTransitions.expansion(containerColor = Color.Transparent)` (for translucent or glass destinations) to opt out of solid fallback fills on that end — including transparent-to-transparent handoffs. `cornerClipRadius` supplies the final moving-frame radius; settled pages are not clipped.
- Source and destination must share a window. Opening a page without a capturable source or any specified container color (leaving preset, backdrop, and source all `Color.Unspecified`) falls back to `MiuixDefault`. If multiple components bind the same route, the pressed source wins.
- When an Expansion entry returns, the original source must have a visible area within the navigation container. If an entry can be recomposed after being covered, pass a stable `sourceKey` to reconnect the source. Use a distinct key for each source within the same origin and destination. A source that is still detached or fully clipped uses the centered shrink and fade.
- If the destination lets the user switch items (for example via a `HorizontalPager`), call `NavExpansionReturnSource(sourceKey = ...)` (or `route = ...`) inside the destination so returning collapses back into the currently displayed item's card instead of the card that originally opened the page. If the redirected target is currently off-screen, returning gracefully falls back to centered shrink and fade.
- **Custom container content handoff (`contentTransition`) & `scaleMode`**: pass `contentTransition` to `NavTransitions.expansion(contentTransition = ...)` to hand off between the expanding source card and the destination page using any `SharedContentTransition` strategy (`Crossfade`, `Fade`, `scaleDissolve(...)`, `dissolve(...)`, `dipThrough(...)`, `flip(...)`, `wipe(...)`, `slide(...)`, `.withBlur()`, or custom lambdas), or override it per card with `Modifier.navTransitionSource(..., contentTransition = ...)` (which also follows `NavExpansionReturnSource` redirection). Leaving it `null` or passing `SharedContentTransition.Skip` (including decorated chains such as `Skip.withBlur()`) uses the default veil reveal (recording only the source layer without extra target or composite offscreen layers). Pass `scaleMode = SharedElementScaleMode.Warp` when expanding circular/pill sources (such as glass icon buttons) to UV-warp the source rim smoothly into the expanding container silhouette (defaults to `SharedElementScaleMode.Crop`). Nested `sharedElement` remains compatible via cutout subtraction, though standalone container handoff is generally recommended.

## Shared elements

::: tip
The underlying shared-element and shared-bounds engine lives in the standalone `miuix-sharedTransition` module (transitively exposed by `miuix-nav`). See [Shared Transition](/guide/miuix-shared-transition) for the full API reference, `OverlayDialog` / `OverlayBottomSheet` / standalone `SharedTransitionHost` integration, multi-step `MultiPush` / `MultiPop` flights, nested displays, and known limitations.
:::

Annotate matching elements in adjacent entries with `Modifier.sharedElement(key = ...)`. During a single-step transition, `NavDisplay` automatically pairs matching keys and flies them in a top-level overlay driven by the same continuous navigation depth — so push, pop, predictive back, swipe-to-dismiss, and mid-flight interruption stay 1:1 reversible. Recording layers are allocated lazily only on press or during an active flight and released as soon as the transition settles, leaving idle scrolling with zero persistent offscreen layers.

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// Source card: place after static .clip(...) and before the drawn fill/image
Box(
    modifier = Modifier
        .size(96.dp)
        .clip(RoundedCornerShape(14.dp))
        .sharedElement(key = "cover-${item.id}", shape = RoundedCornerShape(14.dp))
        .background(coverBrush),
)

// Decorative badge attached around the cover: hidden while the cover is flying
Badge(modifier = Modifier.hideDuringSharedFlight("cover-${item.id}"))

// Destination hero
Box(
    modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1.35f)
        .clip(RoundedCornerShape(24.dp))
        .sharedElement(
            key = "cover-${item.id}",
            shape = RoundedCornerShape(24.dp),
            spec = SharedElementSpec(
                scaleMode = SharedElementScaleMode.Crop,
            ),
        )
        .background(coverBrush),
)
```

`Modifier.sharedElement` parameters:

| Parameter | Default | Description |
| :-- | :-- | :-- |
| `key` | required | Stable identity matching source and destination nodes across adjacent entries |
| `shape` | `RectangleShape` | Clip `Shape` for this endpoint (`RoundedCornerShape`, `AbsoluteRoundedCornerShape` for physical corners in RTL, `CircleShape`, `RectangleShape`, or a single-sided convex/star custom `Shape`) |
| `enabled` | `true` | Excludes this node from pairing when `false` (ideal for gating the active page in a `HorizontalPager`) |
| `captureLayer` | `true` | Lazily records this node into a `GraphicsLayer`; pass `false` on skeleton/placeholder targets to supply landing bounds without overwriting the crisp source layer |
| `clipToParentBounds` | `false` | Clips this flight against the live silhouette of its nearest enclosing `sharedBounds` flight (up to 8 nested levels) |
| `zIndex` | `0f` | Draw order among concurrent shared elements in the overlay (higher draws on top) |
| `spec` | `SharedElementSpec.Default` | Configures `scaleMode` (`Crop` / `Fit` / `Warp`), pluggable `contentTransition` (defaults to `SharedContentTransition.Crossfade`; pass `SharedContentTransition.Skip` to skip destination capture for identical content), and `boundsTransform: SharedBoundsTransform` (`arcBias`, `easing`, `startFraction..endFraction`) |

`SharedElementSpec.contentTransition` accepts a `SharedContentTransition` functional interface controlling how source and target layers hand off inside `destRect`, with nine built-in strategies (constants + factory functions):

- `SharedContentTransition.Skip`: skips destination capture and flies only the source layer with zero `saveLayer` (recommended only when both endpoints render identical content);
- `SharedContentTransition.Crossfade` / `crossfade(endFraction = 0.25f)` / `crossfade(startFraction, endFraction)` (default): keeps the source opaque underneath while fading the target in across `startFraction..endFraction`;
- `SharedContentTransition.Fade` / `fade(exitStart, exitEnd, enterStart, enterEnd)`: independent linear fade-out and fade-in windows (default for `SharedBoundsSpec`);
- `SharedContentTransition.scaleDissolve(scale = 1.05f, startFraction, endFraction)`: smoothstep focus-zoom dissolve scaling source `1 -> scale` while settling target `scale -> 1`, staying full-bleed throughout;
- `SharedContentTransition.dissolve(featherFraction, followTravelDirection)`: soft-feathered directional gradient dissolve (`BlendMode.DstIn`) melting source into target along the flight vector across all platforms;
- `SharedContentTransition.dipThrough(dipColor, dipAlpha, startFraction, endFraction)`: color-relay crossfade peaking a subtle veil at the midpoint so contrasting artworks stay clean;
- `SharedContentTransition.flip(axis / axisAngleDegrees, cameraDistance, direction, pivot, halfTurns)`: 3D card flip (`halfTurns * 180°`) around horizontal/vertical or oblique axes through `pivot`, swapping edge-on near the midpoint (`FlipAxis`, `FlipDirection`);
- `SharedContentTransition.wipe(direction)`: zero-alpha clip reveal (`SharedContentTransition.WipeDirection`: `StartToEnd`, `EndToStart`, `TopToBottom`, `BottomToTop`, `CircularReveal`);
- `SharedContentTransition.slide(direction, parallaxFraction, scrimAlpha)`: symmetric smoothstep parallax-layered slide with a light source scrim and soft leading-edge shadow (`SharedContentTransition.SlideDirection`);
- Decorate any strategy via `.withEasing(easing, startFraction, endFraction)` (custom progress pacing curve), `.withRotate(direction, quarterTurns)` (`quarterTurns * 90°` in-plane rotation composable with flat strategies and `flip(...)`), `.withBlur(maxRadius, directional)`, or `.withRenderEffect { scope -> ... }` (reusing a single composite layer when directly decorating bare `flip(...)` or `.withRotate(...)`, and wrapping an outer composite layer when stacking multiple `RenderEffect` decorators);
- or pass a custom `SharedContentTransition { scope -> ... }` lambda using `scope.drawSource`, `scope.drawTarget`, and `scope.withCompositeLayer`.

### Shared bounds

When both screens share a **container whose internal layout differs across screens** (such as a compact card morphing into a detail container, a search pill expanding into a search bar, or text that reflows across widths), use `Modifier.sharedBounds`. It interpolates the container bounds, corner radii or shape, and optional `containerColor` fill while blending source and destination content inside that silhouette via `SharedBoundsSpec.contentTransition`.

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// Outer card uses sharedBounds while the nested cover uses sharedElement.
// Both default to zIndex = 0f; modifier-tree nesting depth automatically orders
// the enclosing container behind the nested child.
Card(
    modifier = Modifier.sharedBounds(
        key = "card-${item.id}",
        containerColor = MiuixTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        spec = SharedBoundsSpec.ContainerTransform, // or SharedBoundsSpec.Remeasure
    ),
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .sharedElement(key = "cover-${item.id}", shape = RoundedCornerShape(14.dp))
            .background(coverBrush),
    )
    Text(item.title)
}
```

`Modifier.sharedBounds` options and `SharedBoundsSpec`:

| Parameter / Option | Default | Description |
| :-- | :-- | :-- |
| `containerColor` | `Color.Unspecified` | Fill color painted behind crossfading content inside the morphing clip; interpolates across specified endpoints or fades cleanly to/from transparent when specified on one side |
| `shape` | `RectangleShape` | Clip `Shape` for this endpoint (`RoundedCornerShape`, `AbsoluteRoundedCornerShape` for physical corners in RTL, `CircleShape`, `RectangleShape`, or a single-sided convex/star custom `Shape`) |
| `clipToParentBounds` | `false` | When `true`, clips this flight in the overlay against the live interpolated silhouette of its nearest enclosing `sharedBounds` flight (ParentClip, ideal for edge-aligned artwork inside rounded cards); also supported on `sharedElement` |
| `zIndex` | `0f` | Matches `sharedElement`'s `0f` default; ties break by ascending modifier-tree nesting depth so enclosing containers always draw behind nested shared children |
| `spec.resizeMode` | `SharedBoundsResizeMode.scaleToBounds()` | `scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.Center)` scales and aligns recorded layers with zero remeasurement (default); `WarpToBounds` applies radial UV warping for circular/rounded rims; `RemeasureToBounds` remeasures child content live against the deferred animated bounds while keeping the outer layout slot fixed so surrounding siblings never shift |
| `spec.contentTransition` | `SharedContentTransition.Fade` | `SharedContentTransition` strategy (defaults to overlapping `Fade` `0..0.5` / `0.25..1`; passing `SharedContentTransition.Skip` falls back to `Fade`; customize via `SharedContentTransition.fade(...)`, any built-in strategy, `.withBlur(...)`, `.withRenderEffect(...)`, or a custom lambda) |
| `spec.boundsTransform` | `SharedBoundsTransform.Default` | Optional lateral quadratic Bezier arc `arcBias` (`[-1, 1]`), per-element `easing`, and normalized stagger window `startFraction..endFraction` |

Built-in presets: `SharedBoundsSpec.Default` (overlapping `Fade` + `scaleToBounds()`), `SharedBoundsSpec.ContainerTransform` (staggered Material container-transform `fade(0f, 0.35f, 0.35f, 0.85f)` + `scaleToBounds()`), and `SharedBoundsSpec.Remeasure` (`RemeasureToBounds` + overlapping `Fade`).

### Overlay clipping and elevation

Shared flights draw in a host-level overlay above every `NavEntryHost`. Two zero-key companion modifiers handle chrome occlusion and floating controls:

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds

Scaffold(
    topBar = { TopAppBar(...) },
) { innerPadding ->
    // 1. Regular top/bottom bars: clip descendant flights to the scrolling viewport
    LazyColumn(
        modifier = Modifier.sharedClipBounds(clipPadding = innerPadding),
        contentPadding = innerPadding,
    ) { /* shared item cards */ }

    // 2. Floating controls / irregular chrome: elevate into the overlay by zIndex
    FloatingActionButton(
        modifier = Modifier.renderInSharedOverlay(zIndex = 1f),
        onClick = { /* ... */ },
    ) { /* ... */ }
}
```

- **`Modifier.sharedClipBounds(clipPadding, shape, enabled)`**:
  - Applied to scrolling containers or content areas; automatically applies to all descendant `sharedElement` and `sharedBounds` nodes (nested clips intersect).
  - **Scrolled-off filtering**: items scrolled completely behind chrome (even before lazy disposal) are excluded from pairing and host press pre-recording so they never pop out from behind a top bar.
  - **Smooth single-sided interpolation**: when only one side defines clip bounds (e.g. a list with a top bar pushing into a full-screen detail page), the clip edges interpolate smoothly between the viewport and the full host bounds with 1:1 gesture reversibility.
  - **Preferred for regular top/bottom bars**: keeps chrome inside its own entry so the host `dimAmount` scrim and incoming-page occlusion stay intact.
- **`Modifier.renderInSharedOverlay(zIndex = 1f, enabled = true, transition = SharedOverlayPinTransition.None)`**:
  - Lazily records and temporarily elevates a non-shared composable into the overlay only while active shared flights exist on the animating boundary, sorting alongside flights by ascending `zIndex` (defaults to `1f`, above flights at `0f`) while tracking the owning entry's live transform matrix.
  - **Optional `transition`**: pass a 1:1 reversible `SharedOverlayPinTransition` (`fade`, `slideVertically`, `slideHorizontally`, `scale`, `custom`, composed via `+`) to animate elevated chrome in/out smoothly with the transition progress; leaving `SharedOverlayPinTransition.None` keeps following the owning entry's transform and `entryAlpha`.
  - **Zero idle overhead**: does not trigger overlay mounting on screens without shared flights; ideal for floating action buttons, translucent top-entry pills, or persistent floating bars.

::: warning Known limitation with blurred transparent (`color = Color.Transparent`) chrome
If a page makes heavy use of blurred components with `color = Color.Transparent` (such as `GlassTopAppBar` or glass navigation bars), using `sharedClipBounds` or `renderInSharedOverlay` can look worse than leaving both off and allowing flights to pass over the bar (clipping produces a hard seam against translucent blur, while overlay elevation breaks inter-page z-ordering or leaves chrome lingering during fade/morph transitions).

**The only reliable workaround today** is to hoist any navigation bars or top bars that would be overlapped outside `NavDisplay` and sample the whole app directly (no `clip` or `overlay` modifier needed). This limitation will be resolved automatically once SurfaceFlinger hardware composition sampling is broadly deployed alongside `RenderNode.setBackdropRenderEffect(RenderEffect)` (Android SDK >= 37.2).
:::

Key guidelines and fallback behavior:

- **Modifier order**: place `sharedElement` after the static `.clip(...)` and before the fill or image content. The recorded layer stays full-bleed while the overlay interpolates the corner radius cleanly in both directions (`14.dp ↔ 24.dp`) without transparent corner gaps.
- **Nesting containers and elements**: when an outer container uses `sharedBounds` and an inner cover or avatar uses `sharedElement`, no manual `zIndex` tuning is needed — both share default `0f`, and nesting-depth sorting keeps the child flying above its enclosing container.
- **Combining with `Expansion`**: when a card uses `navTransitionSource` and an inner cover uses `sharedElement`, the expansion renderer automatically cuts out the flying child region with `ClipOp.Difference` so the cover never ghosts behind the flight.
- **Pager return redirect**: inside a detail `HorizontalPager`, pass `enabled = pagerState.currentPage == page` on the card/cover. When combined with `Expansion`, also call `NavExpansionReturnSource(sourceKey = ...)` for the active item so both the collapsing container and the flying cover redirect together to the newly active card (as long as it intersects the `NavDisplay` viewport).
- **Graceful fallback**: `ReplaceAll` (full-stack resets) is not supported, and `Replace` (equal-depth top swap) or endpoints scrolled outside the `NavDisplay` bounds automatically skip flight (`MultiPush` and `MultiPop` support continuous cross-layer flights; for one-for-one replacement flows such as `Splash -> Home` or step swaps, use `SharedAnimatedContent`, or low-level `SharedTransitionHost` + `SharedTransitionScopeBox` + `BindSharedTransition` in [Shared Transition](/guide/miuix-shared-transition)). If multiple nodes in the same entry share a key, the most recently pressed node wins.

## Swipe-to-dismiss direction

The interactive swipe that pops the top entry runs along the **same axis as the transition**: a horizontal slide is dismissed by a horizontal swipe, a bottom-up modal by a downward swipe. It is **opt-in** — `dismissDirection` defaults to `None` and **none of the built-in presets enable it**. Turn it on per route with `entry(swipeDismiss = ...)`, or author a transition that declares a direction.

`NavSwipeDirection` values are **physical screen directions** (which way the finger moves) and are *not* mirrored for layout direction, so pick the right one per LTR / RTL:

| Direction | Finger motion |
| :-- | :-- |
| `LeftToRight` | Rightward — the back swipe under **LTR** |
| `RightToLeft` | Leftward — the back swipe under **RTL** |
| `TopToBottom` | Downward — dismiss for a bottom-up modal |
| `BottomToTop` | Upward |
| `None` (default) | Disabled — pop via back button / system back only |

Interactive children get first refusal while a swipe is being recognized. The first consumed non-zero position change opens a one-move confirmation window, independently of navigation touch slop: another consumed position change confirms that child content owns the entire pointer sequence, while an unconsumed position change means the first consumption only cancelled a clickable press. Navigation may engage only after that provisional evidence is released and dismiss-direction travel has crossed its own touch slop. Compose consumption applies to the whole pointer change rather than one axis, so repeated consumption on any axis is conservatively treated as child ownership. Once either child content or navigation wins, ownership cannot transfer before every pointer lifts. An engaged navigation swipe consumes both axes, so a cross-axis wiggle cannot steal it or cancel mid-swipe, and in-page taps / scrolls are suppressed until release. Set or override it per route — including `NavSwipeDirection.None` to keep a route button-only:

```kotlin
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

NavDisplay(backStack) {
    // Enable an LTR back swipe on this route (off by default).
    entry<Route.Home>(swipeDismiss = NavSwipeDirection.LeftToRight) { HomeScreen() }
    // Bottom sheet: swipe down to dismiss.
    entry<Route.Sheet>(transition = NavTransitions.Modal, swipeDismiss = NavSwipeDirection.TopToBottom) { SheetScreen() }
    // Left untouched (default None): button-only.
    entry<Route.Confirm> { ConfirmScreen() }
}
```

A custom transition can still declare a natural direction so routes inherit it: `navGraphicsTransition(dismissDirection = NavSwipeDirection.LeftToRight) { ... }`.

## Custom transitions

Build any transition by reading the raw float depth and writing a `graphicsLayer`. The block runs inside a deferred-read layer, so reading `relativeDepth` does not recompose:

```kotlin
import top.yukonga.miuix.kmp.nav.transition.navGraphicsTransition

val myTransition = navGraphicsTransition { scope ->
    val d = scope.relativeDepth          // animatedTop - index
    translationX = -d * scope.layoutSize.width.toFloat()
    scaleX = 1f - 0.1f * d.coerceIn(0f, 1f)
    scaleY = scaleX
    cameraDistance = 16f * scope.density.density
}
```

`NavTransitionScope` exposes `relativeDepth`, `role`, `change`, `gesture`, `isRunning`, `settle`, `layoutSize`, `layoutDirection`, `density`, `entryKey` and `layoutPositionInWindow`. `entryKey` identifies the layer, including during exit. Use `windowToLocal(position)` to convert window coordinates, including ancestor transforms.

Read `LocalNavTransitionScope.current` from entry content when it needs Miuix's live navigation
state. Use `isRunning` for the coarse transition lifecycle, and read `relativeDepth`, `gesture` or
`settle` in a deferred `graphicsLayer` block when implementing entry-local effects.

For other looks (fade, shared-axis, …), use this builder. A cross-fade, for instance:

```kotlin
val fade = navGraphicsTransition { scope ->
    val d = scope.relativeDepth
    alpha = if (d <= 0f) (1f + d).coerceIn(0f, 1f) else 1f - d.coerceIn(0f, 1f)
}
```

A transition also owns its **scrim curve**: the fullscreen dim rendered just beneath the top-most layer follows `NavTransition.scrimFraction` — taken from the transition governing the layer **above** (the covering entry's, the same boundary-ownership rule as the covered transform) and evaluated against the covered layer below (depth 0 = revealed, 1 = covered) — while `NavDisplayEffects.dimAmount` only caps how dark it gets. The default curve is linear in depth (the dim lightens as the layer below is revealed); pass a custom one via the `scrim` parameter, e.g. a card-style scrim that holds during a gesture and fades only across the post-commit sweep:

```kotlin
val cardStyle = navGraphicsTransition(
    scrim = { scope ->
        val d = scope.relativeDepth.coerceIn(0f, 1f)
        val g = scope.gesture
        if (g != null) (d / (1f - g.progress).coerceAtLeast(0.001f)).coerceIn(0f, 1f) else d
    },
) { scope -> /* transform */ }
```

::: tip Progress saturates below 1
`gesture.progress` never reaches exactly `1` — the driver saturates finger-driven progress just under the fully-popped boundary (also shielding devices that misreport back-gesture progress past 1). Division by `1 - progress` is therefore safe, **as long as any floor on the denominator stays at or below that headroom** (the `0.001` above). A larger floor (e.g. `0.01`) breaks the drag identity `depth == 1 - progress` in the last percent and visibly collapses the scrim on such devices.
:::

For a complete, platform-grade transition built entirely on this public API — centered scale, edge hug, damped vertical finger follow, post-commit fly-out and the gesture-held scrim above — see `CrossActivityTransition` in the example app (`example/shared/src/commonMain/kotlin/navigation/CrossActivityTransition.kt`).

## Settle physics

A transition also declares its **settle physics** via `NavTransition.motion`: the timing curves used once the geometry has to converge on its own (the gesture released, or a programmatic push/pop fired). `NavMotion` keys one `NavSettleSpec` per phase:

| Phase | Runs when | Default |
| :-- | :-- | :-- |
| `commit` | A gesture release commits the pop (predictive back / edge swipe); seeded with the release velocity when it is a `Spring` | Critically damped spring (`dampingRatio 1`, `stiffness 146`) |
| `cancel` | A gesture release cancels and the entry springs back to rest | Same spring |
| `programmatic` | A from-rest, full-step push/pop (multi-step included) | 500ms tween on the established curve (`NavProgrammaticEasing`) |

A `NavSettleSpec` is either a `Spring(dampingRatio, stiffness, clampOvershoot)` or a fixed-duration `Tween(durationMillis, easing)`:

```kotlin
val snappy = navGraphicsTransition(
    motion = NavMotion(
        // A flung release overshoots and bounces back, scaled by the throw.
        commit = NavSettleSpec.Spring(dampingRatio = 0.8f, stiffness = 280f, clampOvershoot = false),
        programmatic = NavSettleSpec.Tween(durationMillis = 450, easing = NavProgrammaticEasing),
    ),
) { scope -> /* transform */ }
```

The host resolves the motion from the **topmost presented entry's** governing transition (per-route overrides win), so during a pop the leaving entry's own motion carries its exit.

Overshoot rules:

- By default the commit settle floors its seed velocity at the exact no-overshoot bound, so navigation never bounces. Pass `clampOvershoot = false` to keep the full release velocity; an underdamped spring (`dampingRatio < 1`) overshoots by construction and **requires** that opt-out (the constructor rejects the ambiguous combination).
- The **cancel** settle always pins the rest position as a bound: input blocking, boundary ownership and the dim scrim all flip past rest, so a cancel may never cross it regardless of its spring.
- A `Tween` cannot carry a release velocity: as a commit spec it starts from the commit point with a velocity cut, and a velocity-carrying programmatic settle falls back to a spring.

### The settle context

While the driver animates on its own, the scope exposes `settle: NavSettle?` — the self-driven counterpart of `gesture` (finger driving → `gesture` non-null; settling → `settle` non-null; at rest → both null):

| Field | Meaning |
| :-- | :-- |
| `phase` | `Commit` (gesture release committed), `Cancel` (springing back) or `Programmatic` (from-rest push/pop) |
| `releaseVelocity` | The seeded release velocity, progress-units/sec toward pop; recorded even when the curve is a `Tween` (which cannot consume it) |
| `elapsedMillis` | Wall-clock since the settle started, a per-frame deferred-read source (read it inside `graphicsLayer { }`) |

This is what makes wall-clock curves and velocity overlays expressible without any extra animation machinery — an overlay spring is just closed-form math over `(releaseVelocity, elapsedMillis)`:

```kotlin
val withBounce = navGraphicsTransition(
    motion = NavMotion(commit = NavSettleSpec.Tween(450, NavProgrammaticEasing)),
) { scope ->
    val s = scope.settle
    // Deterministic track from the tween; a separate velocity-scaled bounce on top.
    if (s?.phase == NavSettlePhase.Commit) {
        val kick = (s.releaseVelocity * scope.layoutSize.width * 10f).coerceIn(0f, 1000f)
        val omega = sqrt(200f)
        val omegaD = omega * sqrt(1f - 0.75f * 0.75f)
        val t = s.elapsedMillis / 1000f
        val overlay = -(kick / omegaD) * exp(-0.75f * omega * t) * sin(omegaD * t)
        scaleX = ((100f + overlay) / 100f).coerceAtMost(1f)
        scaleY = scaleX
        // A wall-clock fade, independent of the motion easing:
        alpha = (1f - 5f * (s.elapsedMillis / 450f)).coerceAtLeast(0f)
    }
    /* depth-driven geometry as usual */
}
```

One caveat: a grab-anytime interruption replaces the settle (and restarts `elapsedMillis`); design wall-clock curves to tolerate a restart, or fall back to depth-axis formulas when `settle == null`.

## Programmatic vs. predictive transitions

By default one transition serves both drive modes — the visual is a pure function of depth, so the gesture and the programmatic settle replay the same geometry. When a design calls for **two distinct effect systems** (the platform itself animates a back-button pop and a predictive-back gesture completely differently), compose them with `navDirectionalTransition`:

```kotlin
val platformLike = navDirectionalTransition(
    push = classicOpen,          // forward changes (and replace/initial)
    pop = classicClose,          // programmatic pops; defaults to push
    predictivePop = gestureCard, // while a gesture drives; defaults to pop
)
```

Dispatch: a live gesture (predictive back or edge swipe — the context stays frozen through the whole release settle) always selects `predictivePop`; otherwise `NavChange.Pop` / `MultiPop` selects `pop`, and everything else selects `push`. Static contracts merge from their natural sources: `opaqueDepth` takes the max of the three, `dismissDirection` and the commit/cancel physics come from `predictivePop`, the programmatic curve from `pop` (`push.motion` is never consumed — use per-route overrides for route-level asymmetry).

One trade-off to know: a gesture may grab the stack mid-programmatic-settle, switching the dispatch to `predictivePop` at the grab instant. If the two branches disagree geometrically at that depth, the style jumps for one frame — author branches that stay close in the grabbable range when that matters. The example's `CrossActivityTransition` is built exactly this way: classic 450ms slide+fade for programmatic push/pop, the gesture-scaled card with a velocity-seeded bouncing commit spring for predictive back.

## Orthogonal effects

`NavDisplayEffects` holds the cross-cutting effects layered on top of the active transition, computed per depth independently of the transition itself:

| Property | Default | Description |
| :-- | :-- | :-- |
| `enableCornerClip` | `true` | Clip the transitioning top entry with smooth rounded corners; skipped when its transition owns an animated clip (`Expansion`) |
| `cornerClipRadius` | `0.dp` | Radius of that clip; pass `rememberNavSystemCornerRadius()` to follow the device screen corner (still no rounding where the platform reports 0) |
| `cornerClipMode` | `Leading` | Which corners to round: `Leading` — the corners meeting the screen edge, for slide-style transitions; `All` — every corner, for card-style transitions that scale the whole page |
| `dimAmount` | `0.5f` | Maximum alpha of the fullscreen dim scrim beneath the top-most layer; the curve along the motion belongs to the transition (`scrimFraction`), this only caps darkness. `0f` disables |
| `blockInputDuringTransition` | `false` | Swallow touch input on mid-transition entries, so taps cannot reach a half-animated screen |
| `backdropColor` | `Unspecified` | Solid fill behind every entry layer — card-style transitions scale pages below full size, revealing the area behind the host; pass the theme background so it reads as the page extending outward |

`NavDisplayEffects.Default` is the table above; `NavDisplayEffects.None` disables everything. A card-style setup:

```kotlin
NavDisplay(
    backStack = backStack,
    effects = NavDisplayEffects(
        cornerClipRadius = rememberNavSystemCornerRadius(),
        cornerClipMode = NavCornerClipMode.All,
        dimAmount = 0.32f,
        backdropColor = MiuixTheme.colorScheme.background,
    ),
) { /* ... */ }
```

## Gesture back

Back is built in and shares the same `animatedTop` and `NavTransition` as a normal pop — by default there is no separate predictive animation to maintain (opt into a split with [`navDirectionalTransition`](#programmatic-vs-predictive-transitions)). When a gesture is in progress the finger drives `animatedTop` 1:1 (`snapTo`, no interpolator); on release a velocity-first / position-fallback decision commits or cancels, handing the lift velocity to the governing commit curve so motion stays continuous.

Two sources feed it: the **in-content swipe** (an all-platform Compose gesture, direction-aware per [Swipe-to-dismiss direction](#swipe-to-dismiss-direction) above) and the **platform back** (system predictive back / ESC / a custom trigger). Both stream into the same driver.

The **input source** and its **semantics differ per platform** — the runtime normalizes them into the same back stream, but the gesture feel is not identical everywhere:

| Platform | Source | Semantics |
| :-- | :-- | :-- |
| Android | System predictive back | **Continuous** OS gesture: progress + swipe edge stream the whole pull; finger drives `animatedTop` 1:1, release commits/cancels with velocity handoff |
| iOS | Interactive edge swipe | **Continuous** left-edge drag implemented in-runtime; same 1:1 drive and velocity handoff as Android |
| Desktop | `ESC` key | **Discrete**, non-interactive: a key press triggers a single commit straight into the convergence spring (no per-finger progress) |
| Web | Custom source | **Caller-defined**: you feed the same back stream from your own trigger (e.g. browser back button / custom button); semantics are whatever the source provides |

## Save and restore

`rememberNavBackStack` persists the stack via `rememberSaveable` and a `kotlinx.serialization`-based saver.

::: warning
`@Serializable` is a **hard requirement** for every key in a `rememberNavBackStack` stack, not a soft hint. There are two distinct failure points: a key **type** that is not `@Serializable` throws `SerializationException` at the first composition of `rememberNavBackStack` (the serializer is captured there); a key **instance** outside the captured hierarchy — or a non-serializable subtype inside it — navigates fine all session and then throws at state-save time (on Android: when the app is backgrounded). If you cannot make keys serializable, build the stack with a plain in-memory list (`navBackStackOf`) instead of `rememberNavBackStack`.
:::

### Entry state and `contentKey`

Each entry's `rememberSaveable` state is scoped by its **contentKey** — the route value itself, unless you derive one via `entry<T>(contentKey = { route -> ... })`. Two requirements apply on top of the stack-wide uniqueness check:

- **Distinct keys must print distinct strings.** The saveable slot is keyed by the contentKey's `toString()`. Two *unequal* keys that print the same string — same-named `data class` routes in different packages (`data class` `toString()` omits the package), or an `Int 1` vs a `String "1"` returned from contentKey factories — are rejected at reconcile time with an actionable `IllegalArgumentException` instead of silently sharing and corrupting each other's saved state.
- **The string must be value-derived.** `data class` / `data object` routes qualify out of the box. A route class that keeps the default identity `toString()` (`com.app.Detail@1a2b3c`) passes every runtime check — the string is unique within the session — but resolves to a new string after process death, so the entry's `rememberSaveable` state silently resets. Stick to `data class` / `data object` routes, or return a value-derived key from the factory.

Uniqueness also makes **double taps** an app-level concern: a navigation button tapped twice in quick succession pushes the same route value twice and is rejected. Make pushes idempotent — skip keys already on the stack (see the example app's `Navigator.push`) — or give each instance a unique value.

## Entry lifecycle and ViewModels

Every entry runs under its own `LifecycleOwner` and `ViewModelStoreOwner`. Conforming to AndroidX Navigation 3, `collectAsStateWithLifecycle`, `viewModel()`, and Hilt (`hiltViewModel()` with `SavedStateHandle`) scope per screen out of the box with no extra setup.

Lifecycle is a pure function of depth: the settled top is `RESUMED`; covered, incoming and leaving layers are `STARTED`; an entry being removed drops to `CREATED` until it unloads. While a **gesture** drives the stack, everyone is capped at `STARTED` — `RESUMED` means "settled, sole top", so work keyed on it does not flap while a finger hovers around the transition thresholds.

ViewModel stores are owned by the display, not the entry's composition: a covered entry keeps its ViewModels for as long as it stays on the back stack, and the store is cleared when the entry is popped.

## Nesting a NavDisplay

A `NavDisplay` can be nested inside an entry (tabs hosting their own stacks, a flow within a flow). Back, state and lifecycle all nest correctly:

- **Back**: each entry's back consumers (a nested display, an in-entry back handler) register under an entry-scoped dispatcher that is active only while that entry is the interactive top. The top entry's inner stack consumes back first; once the inner stack is at its root, back falls through to the outer display. A covered entry's inner stack never intercepts.
- **State**: the inner display's back stack, saveable state and ViewModels are all namespaced under the hosting entry — popping the hosting entry disposes the whole nested scope, including inner ViewModels (they live inside the hosting entry's `ViewModelStore`).
- **Lifecycle**: inner entries cap at the hosting entry's ceiling — a covered host holds everything inside it at or below `STARTED`.

One rule to know: for nested displays, the **swipe** gesture is still claimed by the outer display first when neither display's content consumes the movement. Host an interactive inner stack in the outer **root** entry (where the outer swipe is disabled anyway), or disable the outer gesture on the hosting route with `entry(swipeDismiss = NavSwipeDirection.None)`.

## Multi-pane layouts (a pattern, not an API)

The library deliberately stays a single flat stack; adaptive layouts compose **around** `NavDisplay` instead. A `NavDisplay` measures its own container, so placing it in a pane makes every transition and gesture pane-relative with no configuration:

```kotlin
if (isWideScreen) {
    Row {
        NavigationRail(...)                                    // persistent chrome
        Box(Modifier.weight(1f).clipToBounds()) { NavDisplay(backStack, ...) { ... } }
    }
} else {
    NavDisplay(backStack, ...) { ... }
}
```

Rules of the pattern, each learned the hard way:

- **Clip the pane** (`clipToBounds`): transition layers translate outside the pane (covered-page parallax, fly-outs) and would otherwise draw over the chrome next to it.
- **Zero the screen-corner clip radius in panes** (`cornerClipRadius = 0.dp`): the pane edge is mid-screen; the device corner radius belongs to physical screen edges only.
- **Drop edge insets the chrome already consumed**: a pane sitting right of a rail must not add the display-cutout start padding again.
- **Two displays under one parent are supported**: ViewModel registries are per-display, and each display's back handler arms only while its own stack has more than one entry.
- **A detail pane needs a placeholder root** — an empty back stack is rejected — and moving keys between stacks loses their state (saveable/ViewModel scopes are per-display); to survive a posture change, move the whole `NavDisplay` between layout slots with an app-level `movableContentOf` instead.

The example app's wide-screen layout (`example/shared/src/commonMain/kotlin/AppContent.kt`) implements the persistent-rail variant of this pattern.

## Returning a result to a previous screen

The v1 core **does not** ship a built-in result channel (no `navigateForResult` / `setResult` on `NavController`). Keep results out of the navigation runtime and pass them with whatever state mechanism you already use, or layer a tiny result bus on top of the back stack yourself.

The recommended shape is a `requestKey`-addressed bus alongside the stack — use a `MutableSharedFlow(replay = 1)` or a buffered `Channel`, so the result emitted right before the pop is not lost if the caller screen is not actively collecting at that moment:

```kotlin
// navigateForResult(route, requestKey): push and arm a channel for requestKey.
// setResult(requestKey, value): emit on the channel, then pop.
// observeResult(requestKey): collect the result as a SharedFlow on the caller screen.
```

Port that approach (or a `SavedStateHandle`-style holder) into your own app layer; it is intentionally left out of `miuix-nav` v1 so the runtime stays a pure depth-driven stack.

## Scope and extension boundaries (v1)

`miuix-nav` v1 is deliberately a **single, flat back stack**. The current v1 support boundaries are:

| Capability | v1 status |
| :-- | :-- |
| Dialog / bottom-sheet scene strategy (overlay destinations) | Not supported |
| Shared elements & shared bounds across destinations (`Modifier.sharedElement` / `Modifier.sharedBounds`) | Supported (single-step & `MultiPush` / `MultiPop` flights and container transforms, live remeasurement, automatic nesting-depth ordering, viewport clipping via `sharedClipBounds`, `clipToParentBounds`, overlay elevation via `renderInSharedOverlay`, 1:1 gesture reversibility, and `Expansion` cutout; `Replace` / `ReplaceAll` fall back automatically) |
| KSP / annotation-based route registration | Not supported (register entries via the `entry<T> { }` DSL) |
| Built-in result channel on `NavController` | Not supported (see the section above) |

These boundaries exist so the v1 surface stays small and the continuous-depth model stays the single source of truth. Uncovered items are tracked for v2+.
