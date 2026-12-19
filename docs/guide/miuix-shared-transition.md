# Shared Transition

`miuix-sharedTransition` is Miuix's standalone shared element and shared bounds transition engine for Compose Multiplatform. It drives flights from a single continuous progress value in `[0f, 1f]` without `LookaheadScope`, making enter, exit, predictive back, drag-to-dismiss, and mid-flight interruption 1:1 reversible across navigation stacks, dialogs, bottom sheets, and custom in-page overlays.

## Overview & Core Architecture

### Module Position & Dependency Graph

`miuix-sharedTransition` sits near the bottom of the Miuix module graph:

- **Direct dependencies**: only `miuix-squircle` (exposed as `api`) and `compose.foundation`. It has zero dependency on `miuix-ui`, `miuix-nav`, or `androidx.navigation3`.
- **Transitive exposure**: both `miuix-ui` and `miuix-nav` re-export `miuix-sharedTransition` via `api`, so projects already depending on either module can import `top.yukonga.miuix.kmp.sharedtransition.*` directly without adding another Gradle entry.
- **Supported targets**: Android, Desktop (JVM), iOS, macOS (Native), and Web (WasmJs / Js).

```text
miuix-squircle  (+ compose.foundation)
       ▲ (api)
miuix-sharedTransition
   ▲ (api)         ▲ (api)
miuix-ui         miuix-nav
```

### Core Design

1. **No `LookaheadScope`, single continuous progress (`0f..1f`)**: every frame's bounds, corner radii, container color, and layer blend are pure functions of a deferred-read progress value (`() -> Float`). All per-frame work runs in the draw phase inside `SharedTransitionOverlay`, avoiding host recomposition and keeping forward transitions, reverse animations, drag gestures, and mid-flight grabs strictly 1:1 reversible.
2. **Dual-coordinate static projection (`outerRestingCoords` + `contentRootCoords`)**:
   - `contentRootCoords` sits *inside* a container's animated `graphicsLayer` or `Modifier.layout` slide transform, measuring each child's untransformed bounds relative to the panel's local `(0, 0)`.
   - `outerRestingCoords` sits *outside* that transform at the panel's resting placement, resolving the panel's static origin in the host (or recursively through `parentScope` for nested displays).
   - Summing both gives exact resting host-local coordinates from Frame 0 — even for centered dialogs, sliding bottom sheets, and nested `NavDisplay` panes that are actively translating or scaling.
3. **Lazy allocation & zero idle overhead**:
   - When no descendant attaches `Modifier.sharedElement` or `Modifier.sharedBounds`, hosts short-circuit both the pointer press observer and `SharedTransitionOverlay` completely.
   - Outside any shared-transition host, all shared modifiers degenerate into zero-cost no-ops.
   - Offscreen `GraphicsLayer`s are lazily allocated only on pointer press pre-recording or during an active session, and reclaimed immediately when the session settles — leaving idle scrolling with zero persistent offscreen layers.

## Setup & Usage

### Dependencies

If your project already depends on `miuix-ui` or `miuix-nav`, `miuix-sharedTransition` is transitively included. To use it standalone:

- Compose Multiplatform (`commonMain`):

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-sharedTransition:<version>")
        }
    }
}
```

- Android-only:

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-android:<version>")
}
```

- Standalone Kotlin/JVM Desktop:

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-desktop:<version>")
}
```

### Core Modifiers & Modifier Order

Place `Modifier.sharedElement` **after** static `.clip(...)` and **before** the drawn fill or image content. The recorded layer remains full-bleed while the overlay smoothly interpolates corner radii in both directions (for example `14.dp ↔ 24.dp`) without transparent corner seams.

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// Source endpoint
Box(
    modifier = Modifier
        .size(96.dp)
        .clip(RoundedCornerShape(14.dp))
        .sharedElement(key = "cover-${item.id}", shape = RoundedCornerShape(14.dp))
        .background(coverBrush),
)

// Decorative badge attached near the cover: hidden while "cover-${item.id}" is flying
Badge(modifier = Modifier.hideDuringSharedFlight("cover-${item.id}"))

// Destination endpoint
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
                contentTransition = SharedContentTransition.crossfade(endFraction = 0.25f),
            ),
        )
        .background(coverBrush),
)
```

For containers whose internal layout differs between endpoints (such as a compact card expanding into a detail sheet or text reflowing across widths), use `Modifier.sharedBounds`:

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// Both default to zIndex = 0f; modifier-tree nesting depth automatically draws the
// enclosing sharedBounds container behind nested sharedElement children.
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
            .size(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .sharedElement(
                key = "cover-${item.id}",
                shape = RoundedCornerShape(12.dp),
                clipToParentBounds = true,
            )
            .background(coverBrush),
    )
    Text(item.title)
}
```

Use `Modifier.sharedClipBounds` and `Modifier.renderInSharedOverlay` (both zero-key companion modifiers) to coordinate flights with app bars and floating chrome:

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds

Scaffold(
    topBar = { TopAppBar(...) },
) { innerPadding ->
    // 1. Clip descendant flights to the scrolling viewport & filter scrolled-off items
    LazyColumn(
        modifier = Modifier.sharedClipBounds(clipPadding = innerPadding),
        contentPadding = innerPadding,
    ) { /* shared cards */ }

    // 2. Temporarily elevate floating chrome above active flights (default zIndex = 1f)
    FloatingActionButton(
        modifier = Modifier.renderInSharedOverlay(zIndex = 1f),
        onClick = { /* ... */ },
    ) { /* ... */ }
}
```

- `Modifier.sharedClipBounds` intersects nested clip ancestors automatically, excludes items scrolled completely behind chrome from pairing and press pre-recording, and smoothly interpolates clip edges to the full host bounds when only one side defines a clip region.
- `Modifier.renderInSharedOverlay` activates only when the owning scope has active flights, tracks the scope's live transform matrix and real-time `entryAlpha`, and sorts with flights by ascending `zIndex`.

### Shared Text Transitions

Use `Modifier.sharedBounds` for text whose font size, weight, color, or line wrapping changes across screens:

- **Font size / color changes without reflow**: combine `Modifier.wrapContentWidth()` with `SharedBoundsResizeMode.scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.CenterStart)` (or `Alignment.TopStart` / `Alignment.Center`) so the text scales cleanly with container width without triggering line-wrap jitter or height-driven distortion. Rather than changing `TextAlign` between endpoints, keep the `Text` wrapped to its content width and position it with outer layout alignment so the bounds themselves animate. For borderless text, keep the same `fontWeight` on both endpoints with an overlapping fade window (so neither mid-flight darkening nor double-glyph ghosting occurs); if `fontWeight` or glyph metrics differ significantly, wrap the text inside a container with an opaque `containerColor` or use a shorter handoff window.
- **Multi-line text reflow**: pass `spec = SharedBoundsSpec.Remeasure` (`SharedBoundsResizeMode.RemeasureToBounds`) to remeasure and reflow lines dynamically as the animated width changes.
- **Difference from Google's `skipToLookaheadSize()`**: because `miuix-sharedTransition` does not use `LookaheadScope`, there is no `Modifier.skipToLookaheadSize()`. To keep a child heading scaling cleanly inside an outer `RemeasureToBounds` container without reflowing, attach a nested `Modifier.sharedBounds` with `SharedBoundsResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.CenterStart)` to that heading.

```kotlin
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds

private val SharedTitleSpec = SharedBoundsSpec(
    // Keep source and target overlapping (combined alpha >= ~0.89) so borderless text never dips dark mid-flight.
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.CenterStart,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0.25f,
        exitEnd = 1f,
        enterStart = 0f,
        enterEnd = 0.75f,
    ),
)

// Single-line / style-changing title: scales cleanly without reflow
Text(
    text = item.title,
    style = targetStyle,
    modifier = Modifier
        .wrapContentWidth()
        .sharedBounds(key = "title-${item.id}", spec = SharedTitleSpec),
)

// Multi-line body text: reflows dynamically as width animates
Text(
    text = item.summary,
    modifier = Modifier.sharedBounds(
        key = "summary-${item.id}",
        spec = SharedBoundsSpec.Remeasure,
    ),
)
```

### Content Transitions (`SharedContentTransition`) {#content-transitions}

Both `SharedElementSpec.contentTransition` and `SharedBoundsSpec.contentTransition` accept a `SharedContentTransition` strategy controlling how source and target layers blend inside `destRect`. Nine built-in strategies (constants + factory functions on `SharedContentTransition`) are provided:

| Strategy | Behavior | Key Parameters (Defaults) |
| :-- | :-- | :-- |
| `Skip` | Flies only the source layer with zero `saveLayer`, and skips destination (`upper`) layer capture in `sharedElement` | — |
| `Crossfade` / `crossfade(...)` | Keeps source opaque underneath while fading target in across `startFraction..endFraction` (default for `SharedElementSpec`) | `endFraction = 0.25f` (or `startFraction, endFraction`) |
| `Fade` / `fade(...)` | Independent linear fade-out and fade-in windows for source and target (default for `SharedBoundsSpec`) | `exitStart = 0f`, `exitEnd = 0.5f`, `enterStart = 0.25f`, `enterEnd = 1f` |
| `scaleDissolve(...)` | Smoothstep focus-zoom dissolve scaling source `1 -> scale` while settling target `scale -> 1` | `scale = 1.05f`, `startFraction = 0f`, `endFraction = 0.85f` |
| `dissolve(...)` | Directional feathered alpha-mask sweep (`BlendMode.DstIn`) along the flight vector | `featherFraction = 0.45f`, `followTravelDirection = true` |
| `dipThrough(...)` | Smoothstep crossfade with a subtle midpoint color veil to avoid muddy overlap between contrasting artworks | `dipColor = Color.Black`, `dipAlpha = 0.42f`, `startFraction = 0.1f`, `endFraction = 0.9f` |
| `flip(...)` | 3D card flip (`halfTurns * 180°`) around `axis` (`Horizontal`/`Vertical`) or an arbitrary oblique `axisAngleDegrees` through `pivot`; swaps edge-on near the midpoint without mirroring (`clipExternally = false`) | `axis = FlipAxis.Horizontal` (or `axisAngleDegrees`), `cameraDistance = 12f`, `direction = FlipDirection.Forward`, `pivot = TransformOrigin.Center`, `halfTurns = 1` |
| `wipe(...)` | Zero-alpha hard clip reveal | `direction = SharedContentTransition.WipeDirection.StartToEnd` (`EndToStart`, `TopToBottom`, `BottomToTop`, `CircularReveal`) |
| `slide(...)` | Smoothstep parallax slide with source dim scrim and leading-edge shadow | `direction = SharedContentTransition.SlideDirection.EndToStart`, `parallaxFraction = 0.28f`, `scrimAlpha = 0.22f` |

Any strategy can be decorated via `.withEasing(easing, startFraction, endFraction)` (remaps `scope.progress` through a custom time-based easing curve and sub-window), `.withRotate(direction, quarterTurns)` (in-plane `quarterTurns * 90°` clockwise/counter-clockwise rotation composable with any flat strategy or `flip(...)`), `.withBlur(maxRadius, directional)` (mid-flight bell-shaped motion blur), or `.withRenderEffect { scope -> ... }` (reusing a single composite layer when directly decorating `flip(...)` or `.withRotate(...)`, and allocating a nested composite layer only when stacking multiple `RenderEffect` decorators), or replaced with a custom lambda:

::: warning Using `SharedContentTransition.Skip`
Passing `contentTransition = SharedContentTransition.Skip` flies only the source layer with zero alpha compositing (no `saveLayer`), and skips capturing the destination (`upper`) endpoint's `GraphicsLayer` in `sharedElement`. In `SharedBoundsSpec`, passing `SharedContentTransition.Skip` (including decorated chains) automatically falls back to `SharedContentTransition.Fade`. **Only recommended when both endpoints render identical visual content** — upscaling a small source layer to a much larger target looks softer and snaps to crisp detail on settle, and popping from a large view back to a small thumbnail immediately swaps to the upscaled lower layer (or requires the lower scope to finish recording after cull restoration). For different resolutions or content, keep `SharedContentTransition.Crossfade` or choose another strategy.
:::

```kotlin
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.withBlur

// Combine a built-in strategy with mid-flight motion blur
val blurredFlip = SharedElementSpec(
    contentTransition = SharedContentTransition.flip(
        axis = SharedContentTransition.FlipAxis.Horizontal,
    ).withBlur(maxRadius = 12.dp, directional = true),
)

// Custom strategy using SharedContentScope
val customFade = SharedContentTransition { scope ->
    val t = scope.progress
    if (scope.hasSource) scope.drawSource(alpha = 1f - t)
    if (scope.hasTarget) scope.drawTarget(alpha = t)
}
```

### Per-Element Timing Curves & Staggering

Each `SharedElementSpec` and `SharedBoundsSpec` accepts a `boundsTransform: SharedBoundsTransform` carrying arc curvature (`arcBias`), an optional per-element `easing`, and a normalized progress window (`startFraction..endFraction`). This lets multiple elements in the same transition stagger cleanly while staying 1:1 reversible:

```kotlin
import androidx.compose.animation.core.FastOutSlowInEasing
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec

// Leading cover moves first; secondary badge follows slightly later
val coverSpec = SharedElementSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0f,
        endFraction = 0.85f,
    ),
)
val badgeSpec = SharedElementSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0.15f,
        endFraction = 1f,
    ),
)
```

## Integration Branches

### 1. `OverlayDialog` (Built-in)

`OverlayDialog` automatically enables shared transitions inside `Scaffold` with **no extra toggle parameter** (`enableSharedTransition = true` internally, short-circuited when unused). Simply place matching `Modifier.sharedElement` or `Modifier.sharedBounds` keys on the trigger screen and inside the dialog content:

```kotlin
Scaffold {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .sharedElement(key = "avatar", shape = RoundedCornerShape(14.dp))
            .clickable { showDialog = true },
    ) { AvatarImage() }

    OverlayDialog(
        show = showDialog,
        title = "Profile",
        onDismissRequest = { showDialog = false },
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(28.dp))
                .sharedElement(key = "avatar", shape = RoundedCornerShape(28.dp)),
        ) { AvatarImage() }
    }
}
```

- **Small screen (bottom slide-in)** & **large screen (centered scale/fade)**: `DialogContentLayout` wraps its panel transform with `outerRestingCoords` and `contentRootCoords`, so landing coordinates stay exact under both presentations and real-time `entryAlpha` is forwarded to `renderInSharedOverlay`.
- **Predictive back**: driven by `(animationProgress * (1f - backProgress)).coerceIn(0f, 1f)`, keeping shared elements synced 1:1 with system predictive back.
- **Why `WindowDialog` is not supported**: `WindowDialog` renders inside a separate OS native window (`WindowComponentHost`) with its own surface and coordinate space, which cannot share `Scaffold`'s `SharedTransitionOverlay`.

::: tip Keep content mounted until `onDismissFinished`
When driving `show` from a nullable selection (such as `show = selectedItem != null`), keep rendering the last non-null item inside `OverlayDialog` / `OverlayBottomSheet` until `onDismissFinished` clears it. Returning early when `selectedItem == null` unmounts the overlay's shared nodes on Frame 0 of dismissal and skips the reverse flight.
:::

### 2. `OverlayBottomSheet` (Built-in)

`OverlayBottomSheet` also enables shared transitions automatically inside `Scaffold` with no public switch:

- **Open / close**: flights normalize the sheet's visible displacement `(slideOffset + dragOffsetY).coerceAtLeast(0f)` against `sheetHeight` as `(1f - totalOffset / sheetHeight).coerceIn(0f, 1f)`, so both entering and dismissing traverse the full `0f..1f` range smoothly even on tall screens.
- **1:1 drag-to-dismiss & predictive back**: dragging the sheet downward increases `dragOffsetY` and scrubs the shared element back toward its origin 1:1; releasing to cancel snaps it smoothly back into the sheet.
- **Why `WindowBottomSheet` is not supported**: like `WindowDialog`, `WindowBottomSheet` hosts its content in a separate OS window that cannot share an overlay canvas with the caller page.

### 3. `NavDisplay` (Built-in)

`NavDisplay` integrates `SharedTransitionCoordinator` directly with its continuous stack depth (`animatedTop`):

- **Single-step Push / Pop / Gesture back**: adjacent entries pair automatically and follow `animatedTop` 1:1 across programmatic push/pop, edge swipe, predictive back, and mid-flight grab.
- **Cross-nested `NavDisplay` flights**: a nested `NavDisplay` automatically reuses its ancestor `LocalSharedTransitionCoordinator`, registers its active top entry as an active child scope of the enclosing entry, and applies an implicit `Modifier.sharedClipBounds()` to its own container. Outer transitions can therefore pair directly with elements inside the inner display's active screen.
- **`MultiPop` / `MultiPush` continuous flights**: multi-step stack jumps track the span between the starting top and ending top (`lowerIndex..upperIndex`), normalize `animatedTop` across that span into `0f..1f`, and temporarily keep both endpoint entries composed so matching elements fly continuously across multiple stack levels.
- **Replacements excluded (`Replace` / `ReplaceAll`)**: `NavChange.ReplaceAll` (full-stack resets) is not supported for shared flights. For one-for-one top replacements (such as `Splash -> Home`, step flows, or root tab swaps), `NavDisplay` unloads the replaced entry at the same stack index without driving `animatedTop`; use [`SharedAnimatedContent`](#high-level-containers) instead.
- **Cutout coordination with `NavTransitions.Expansion`**: when an expanding card (`navTransitionSource`) contains a flying `sharedElement`, the expansion layer queries `activeCutoutsForSession` and subtracts the child's region with `ClipOp.Difference` so the child never ghosts behind its own flight.

### 4. High-Level In-Page Containers (`SharedAnimatedContent` and `SharedOverlayBox`) {#high-level-containers}

For in-page state switches and local card expansion, `miuix-sharedTransition` provides two high-level declarative containers built on top of `SharedTransitionHost` that automatically manage `Animatable`, synchronous snapshot freezing (`prepareTransition`), Frame-0-safe session binding (`BindSharedTransition`), 1:1 mid-flight reversal, exit input blocking, and `onScopeRemoved` cleanup:

- **`SharedAnimatedContent` (mutually exclusive state switching, analogous to Compose `AnimatedContent`)**: ideal for `Compact <-> Expanded`, tabs, wizard steps, and `Splash -> Home`. Only the settled state stays mounted when idle; container size interpolates smoothly (`animateSize = true`) while measuring both states at resting constraints for drift-free shared bounds; reversing mid-flight is 1:1 reversible and three-way interruptions cap mounted slots at two.
- **`SharedOverlayBox` (persistent base + local scrim overlay expansion)**: ideal when the base list/cards stay visible underneath a translucent scrim while an expanded panel flies out, automatically enabling `hideLowerWhenSettled = true` while open.
- **Ancestor host reuse by default**: when nested inside `NavDisplay`, `Scaffold`, or an outer `SharedTransitionHost`, both containers reuse the enclosing `LocalSharedTransitionCoordinator` and forward their active child scope so elements inside can still participate in outer screen flights. Pass `isolateHost = true` to enforce a private local host and overlay boundary.

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayBox
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds

// 1. Mutually exclusive switch (~5 lines)
SharedAnimatedContent(targetState = expanded) { isExpanded ->
    if (isExpanded) {
        ExpandedCard(modifier = Modifier.sharedBounds(key = "card", spec = SharedBoundsSpec.ContainerTransform))
    } else {
        CompactCard(modifier = Modifier.sharedBounds(key = "card", spec = SharedBoundsSpec.ContainerTransform))
    }
}

// 2. Persistent base + scrim overlay expansion
SharedOverlayBox(
    expanded = expanded,
    onDismissRequest = { expanded = false },
    overlay = {
        ExpandedCard(modifier = Modifier.sharedBounds(key = "card"))
    },
) {
    CompactCard(modifier = Modifier.sharedBounds(key = "card"))
}
```

For gesture or slider scrubbing, pass `rememberSharedAnimatedContentState` (`animateTo`, `seekTo`, `seekBetween`, `progressFor`) or `rememberSharedOverlayBoxState` (`expand`, `collapse`, `seekTo`) to the `state` overload.

### 5. Low-Level Standalone `SharedTransitionHost` (Zero Navigation Dependency)

For custom multi-panel orchestration beyond the two high-level containers above, combine `SharedTransitionHost`, `SharedTransitionScopeBox`, `BindSharedTransition`, and `rememberSharedTransitionHostState` using purely public APIs (no `@OptIn(InternalSharedTransitionApi::class)` needed).

Wrap each participating state or panel in `SharedTransitionScopeBox(scopeKey = ...)`: put static layout/alignment modifiers on `modifier` (the `outerRestingCoords` resting slot) and animated visuals (`graphicsLayer`, `offset`, etc.) on `contentModifier` (the `contentRootCoords` layer):

```kotlin
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.BindSharedTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionHost
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionScopeBox
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedTransitionHostState
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

@Composable
fun ExpandableCardDemo() {
    val hostState = rememberSharedTransitionHostState()
    var expanded by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(if (expanded) 1f else 0f)

    SharedTransitionHost(
        modifier = Modifier.fillMaxSize(),
        state = hostState,
    ) {
        // Base scope
        SharedTransitionScopeBox(
            scopeKey = "base",
            modifier = Modifier.fillMaxSize(),
        ) {
            CompactCard(
                modifier = Modifier.sharedElement(key = "hero", shape = RoundedCornerShape(16.dp)),
                onClick = {
                    hostState.prepareTransition("base", "expanded")
                    expanded = true
                },
            )
        }

        // Expanded panel scope (mounted while opening, open, or closing)
        if (expanded || progress > 0.001f) {
            DisposableEffect(hostState) {
                onDispose { hostState.onScopeRemoved("expanded") }
            }
            SharedTransitionScopeBox(
                scopeKey = "expanded",
                modifier = Modifier.align(Alignment.Center),
                contentModifier = Modifier.graphicsLayer { alpha = progress },
                entryAlpha = { progress },
            ) {
                ExpandedCard(
                    modifier = Modifier.sharedElement(key = "hero", shape = RoundedCornerShape(24.dp)),
                    onClose = { expanded = false },
                )
            }
            BindSharedTransition(
                active = progress in 0.001f..0.999f,
                sessionId = "hero-session",
                lowerScopeKey = "base",
                upperScopeKey = "expanded",
                progressProvider = { progress },
            )
        }
    }
}
```

## Advanced Usage: Live-Refracting Glass Morph Transitions (`GlassNavTransition` / `GlassMorphOverlay`)

As noted in [Known Limitations & Caveats](#known-limitations-caveats), `SharedTransitionOverlay` composites offscreen `GraphicsLayer` recordings and cannot re-sample moving backdrops frame-by-frame while flying across regions. When you want a **glass button that refracts the live backdrop while morphing into a panel or full-screen page** (optionally paired with companion `Modifier.sharedElement` flights or `NavDisplay` swipe-back gestures), use a **layered architecture driven by a single shared `progressProvider: () -> Float`**:

1. **Live-refracting glass shell (`GlassMorphOverlay`)**: stays in the live composition tree, computes the dynamic `GlassShape` silhouette and rect from `progress`, applies `Modifier.glassPanel(backdrop, ...)` over the underlying `LayerBackdrop`, keeps `GlassShadows.Regular` unclipped, and blends in the destination surface veil (mounted only while transitioning for zero idle shader/backdrop cost).
2. **Destination page layer (optional `SharedTransitionScopeBox` integration)**: measures the destination page at full host size, clips it in host coordinates to the live glass silhouette, and scales/de-blurs it inside `placeWithLayer`. When paired with `SharedTransitionScopeBox`, keeping `outerRestingCoords` untransformed at host `(0, 0)` and `contentRootCoords` inside the scaled layer gives companion `Modifier.sharedElement` nodes drift-free 1:1 synchronized flights.
3. **Independent source icon handoff layer**: renders a sibling copy of the source button icon decoupled from the panel's alpha so bare top-bar icons hand off atomically on the exact landing frame without fading out with the panel.

::: info Why no built-in convenience wrapper is shipped
Due to **module hygiene** and **long-term architectural evolution** considerations, Miuix intentionally does **not** currently expose a built-in one-line wrapper for `GlassNavTransition` / `GlassMorphOverlay` in the library modules:

- **Clean module boundaries**: `miuix-sharedTransition` sits at the bottom of the dependency graph with zero dependency on `miuix-glass`, `miuix-blur`, or `miuix-nav`, and `miuix-glass` and `miuix-nav` remain decoupled from each other. Bundling a cross-cutting wrapper would introduce unwanted coupling or an extra glue artifact.
- **Room for future evolution**: live glass backdrop sampling, transition timelines, and page-level `LayerBackdrop` scheduling are still evolving; freezing a high-level wrapper into a stable public API too early would constrain future rendering pipeline improvements.

If you need this pattern in your app, copy or adapt the decoupled reference implementation in the `example` app (covering both in-page `SharedTransitionHost` expansion and embedded/full-screen `NavDisplay` navigation):

- Core morph engine: `example/shared/src/commonMain/kotlin/navigation/GlassMorphOverlay.kt`
- `NavDisplay` adapter: `example/shared/src/commonMain/kotlin/navigation/GlassNavTransition.kt` (`GlassNavTransitionState`, `GlassPageNavTransition`, `Modifier.glassNavBackdropHost`, `Modifier.glassNavTransitionSource`, `GlassNavTransitionContainer`)
- Interactive showcase (Category 6): `example/shared/src/commonMain/kotlin/sharedtransition/SharedGlassExpansionPage.kt`
:::

::: tip Two tips to prevent landing flicker
- **Match the resting button material with the morphing shell**: for floating pill anchors (`floating = true`), record a dedicated non-self-sampling `LayerBackdrop` behind the button and pass it to `GlassIconButton(backdrop = ...)` so the resting button uses the same `puredThinGlass` shader as the morphing shell instead of snapping to a flat opaque fallback fill on landing.
- **Avoid clipping the resting button's drop shadow**: do not attach `.clip(...)` tightly around the anchor button container, or `GlassShadows.Regular` will clip abruptly at the handoff frame.
:::

## API Reference

All public APIs live in package `top.yukonga.miuix.kmp.sharedtransition`.

### Modifiers

#### `Modifier.sharedElement`

| Parameter | Type | Default | Description |
| :-- | :-- | :-- | :-- |
| `key` | `Any` | Required | Stable identity matching source and destination endpoints |
| `shape` | `Shape` | `RectangleShape` | Clip `Shape` for this endpoint (`RoundedCornerShape`, `AbsoluteRoundedCornerShape` for physical corners in RTL, `CircleShape`, `RectangleShape`, or single-sided convex/star custom `Shape`) |
| `enabled` | `Boolean` | `true` | Excludes this node from pairing when `false` |
| `captureLayer` | `Boolean` | `true` | Lazily records this node into a `GraphicsLayer`; pass `false` on placeholder targets to supply landing bounds without covering the source layer |
| `clipToParentBounds` | `Boolean` | `false` | Clips this flight against the live silhouette of its nearest enclosing `sharedBounds` flight (up to 8 nested levels) |
| `zIndex` | `Float` | `0f` | Overlay draw order (must be finite; higher draws on top) |
| `spec` | `SharedElementSpec` | `SharedElementSpec.Default` | Scale mode, content transition, and bounds transform |

#### `Modifier.sharedBounds`

| Parameter | Type | Default | Description |
| :-- | :-- | :-- | :-- |
| `key` | `Any` | Required | Stable identity matching source and destination containers |
| `containerColor` | `Color` | `Color.Unspecified` | Fill painted behind content inside the morphing silhouette; always interpolated across endpoints (fades to/from transparent if specified on one side) |
| `shape` | `Shape` | `RectangleShape` | Clip `Shape` for this endpoint (`RoundedCornerShape`, `AbsoluteRoundedCornerShape` for physical corners in RTL, `CircleShape`, `RectangleShape`, or single-sided convex/star custom `Shape`) |
| `enabled` | `Boolean` | `true` | Excludes this container from pairing when `false` |
| `clipToParentBounds` | `Boolean` | `false` | Clips this flight against its nearest enclosing `sharedBounds` flight |
| `zIndex` | `Float` | `0f` | Overlay draw order (must be finite; ties break by ascending modifier-tree nesting depth) |
| `spec` | `SharedBoundsSpec` | `SharedBoundsSpec.Default` | Resize mode, content transition, and bounds transform |

#### Companion Modifiers

| Modifier | Parameters & Defaults | Description |
| :-- | :-- | :-- |
| `Modifier.hideDuringSharedFlight` | `key: Any` | Skips drawing this node while a flight with matching `key` is active |
| `Modifier.sharedClipBounds` | `clipPadding: PaddingValues = PaddingValues(0.dp)`, `shape: Shape = RectangleShape`, `enabled: Boolean = true` | Declares an inherited viewport clip region for all descendant `sharedElement` / `sharedBounds` nodes (nested clips intersect) |
| `Modifier.renderInSharedOverlay` | `zIndex: Float = 1f`, `enabled: Boolean = true`, `transition: SharedOverlayPinTransition = SharedOverlayPinTransition.None` | Temporarily elevates a non-shared composable into the overlay while its scope has active flights, tracking transform matrix and `entryAlpha`, with optional 1:1 reversible `SharedOverlayPinTransition` (`fade`, `slideVertically`, `slideHorizontally`, `scale`, `custom`, composed via `+`) |

### High-Level Declarative Containers

| API | Parameters / Members | Description |
| :-- | :-- | :-- |
| `SharedAnimatedContent` | `targetState: S` (or `state: SharedAnimatedContentState<S>`), `modifier`, `animationSpec = SharedAnimatedContentDefaults.AnimationSpec` (declarative overload), `contentAlignment`, `animateSize = true`, `contentFade = SharedAnimatedContentFade.Crossfade`, `isolateHost = false`, `contentKey = { it }` (declarative overload), `content` | Mutually exclusive state-switch container managing scopes, synchronous freezing, size interpolation, 1:1 reversals, three-way interruption, and exit input blocking; reuses ancestor hosts by default |
| `rememberSharedAnimatedContentState` / `SharedAnimatedContentState` | `currentState`, `targetState`, `progress`, `isRunning`, `progressFor(state)`, `animateTo(...)`, `seekTo(fraction, targetState)`, `seekBetween(startState, endState, fraction)`, `snapTo(...)` | Imperative and continuous scrubbing controller for `SharedAnimatedContent` |
| `SharedAnimatedContentFade` / `SharedAnimatedContentDefaults` | `Crossfade`, `Sequential`, `Overlap`, `None`; `SharedAnimatedContentDefaults.AnimationSpec` | Progress-driven fade windows for non-shared content (forwarded to `entryAlpha`) and default tween spec (`420ms`, `FastOutSlowInEasing`) |
| `SharedOverlayBox` | `expanded: Boolean` (or `state: SharedOverlayBoxState`), `overlay`, `modifier`, `onDismissRequest`, `scrimColor = SharedOverlayBoxDefaults.ScrimColor`, `animationSpec = SharedOverlayBoxDefaults.AnimationSpec` (declarative overload), `overlayAlignment = Alignment.Center`, `overlayFade = false`, `hideLowerWhenSettled = true`, `isolateHost = false`, `content` | Persistent base + on-demand scrim overlay container that automatically keeps matched base endpoints hidden while settled open |
| `rememberSharedOverlayBoxState` / `SharedOverlayBoxState` / `SharedOverlayBoxDefaults` | `isExpanded`, `progress`, `isRunning`, `expand(...)`, `collapse(...)`, `animateTo(...)`, `seekTo(fraction)`, `snapTo(...)`; `ScrimColor`, `AnimationSpec` | Imperative and continuous scrubbing controller and defaults for `SharedOverlayBox` |

### Host & Session APIs

| API | Signature / Members | Description |
| :-- | :-- | :-- |
| `rememberSharedTransitionHostState` | `@Composable fun rememberSharedTransitionHostState(): SharedTransitionHostState` | Remembers a host controller and disposes its layers when leaving composition |
| `SharedTransitionHost` | `modifier: Modifier = Modifier`, `state: SharedTransitionHostState = rememberSharedTransitionHostState()`, `content: @Composable BoxScope.() -> Unit` | Standalone host container with lazy press observer and overlay |
| `SharedTransitionScopeBox` | `scopeKey: Any`, `modifier: Modifier = Modifier`, `contentModifier: Modifier = Modifier`, `entryAlpha: () -> Float = { 1f }`, `contentAlignment: Alignment = Alignment.TopStart`, `content: @Composable BoxScope.() -> Unit` | Declares a named dual-coordinate scope inside `SharedTransitionHost`, `Scaffold`, or `NavDisplay`; `modifier` sets the resting slot (`outerRestingCoords`) and `contentModifier` carries animated transforms (`contentRootCoords`) |
| `BindSharedTransition` | `active: Boolean`, `sessionId: Any`, `lowerScopeKey: Any`, `upperScopeKey: Any`, `progressProvider: () -> Float`, `allowFrozenFallback: Boolean = true`, `hideLowerWhenSettled: Boolean = false` | Declaratively binds a transition session into the nearest host while `active` is `true`; when `hideLowerWhenSettled` is `true`, keeps matched lower endpoints hidden while the upper overlay stays settled open (zero offscreen layers) |
| `SharedTransitionHostState` | `prepareTransition(fromScopeKey, toScopeKey)`, `onScopeRemoved(scopeKey)`, `setActiveTransition(sessionId, lowerScopeKey, upperScopeKey, progressProvider, allowFrozenFallback = true)`, `holdLowerScope(sessionId, lowerScopeKey, upperScopeKey)`, `clearTransition(sessionId)` | Imperative session, settled-lower hold, and frozen-snapshot lifecycle control |
| `LocalSharedTransitionDebug` | `ProvidableCompositionLocal<Boolean>` (default `false`) | Optional diagnostic toggle; draws paired/unpaired frames, resting start/end landing frames, viewport clip regions, and key labels in `SharedTransitionOverlay`, plus in-place red warning borders on orphan nodes outside any host/scope |

### Specs, Enums & Helpers

#### `SharedBoundsTransform`

| Property / Preset | Type / Default | Description |
| :-- | :-- | :-- |
| `arcBias` | `Float = 0f` | Lateral quadratic Bezier arc curvature in `[-1, 1]` |
| `easing` | `Easing? = null` | Optional per-element easing applied to the normalized bounds progress |
| `startFraction` / `endFraction` | `Float = 0f` / `1f` | Normalized `[0, 1]` window within the transition where bounds animate |
| `SharedBoundsTransform.Default` / `copy(...)` | Preset / Method | Linear full-range `0f..1f` with `arcBias = 0f`; `copy(...)` derives modified instances |

#### `SharedElementSpec` & `SharedElementScaleMode`

| Property / Value | Type / Default | Description |
| :-- | :-- | :-- |
| `scaleMode` | `SharedElementScaleMode = Crop` | `Crop` (fill & crop overflow), `Fit` (fit inside without cropping), or `Warp` (center-preserving radial UV warp stretching rounded/circular rims to fill the silhouette; falls back to `Crop` when runtime shaders are unavailable) |
| `contentTransition` | `SharedContentTransition = SharedContentTransition.Crossfade` | Content handoff strategy; pass `SharedContentTransition.Skip` to skip destination (`upper`) layer capture and fly only the source layer with zero `saveLayer` (recommended only for identical content on both ends) |
| `boundsTransform` | `SharedBoundsTransform = SharedBoundsTransform.Default` | Arc curvature, easing, and stagger window |
| `SharedElementSpec.Default` / `copy(...)` | Preset / Method | Default values above; `copy(...)` derives modified specs (also available on `SharedBoundsSpec`) |

#### `SharedBoundsSpec` & `SharedBoundsResizeMode`

| Property / Preset | Type / Default | Description |
| :-- | :-- | :-- |
| `resizeMode` | `SharedBoundsResizeMode = SharedBoundsResizeMode.scaleToBounds()` | `SharedBoundsResizeMode.scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.Center)` (supports all Compose `ContentScale` values), `SharedBoundsResizeMode.WarpToBounds` (radial UV warp for circular/rounded rims; falls back to centered `Crop`), or `SharedBoundsResizeMode.RemeasureToBounds` |
| `contentTransition` | `SharedContentTransition = SharedContentTransition.Fade` | Content handoff strategy (defaults to overlapping `Fade` `0..0.5` / `0.25..1`; passing `SharedContentTransition.Skip` falls back to `Fade`; customize via `SharedContentTransition.fade(...)` or any other strategy) |
| `boundsTransform` | `SharedBoundsTransform = SharedBoundsTransform.Default` | Arc curvature, easing, and stagger window |
| `SharedBoundsSpec.Default` | Preset | Overlapping `Fade` (`0..0.5` / `0.25..1`) + `scaleToBounds()` |
| `SharedBoundsSpec.ContainerTransform` | Preset | Staggered `fade(0f, 0.35f, 0.35f, 0.85f)` + `scaleToBounds()` |
| `SharedBoundsSpec.Remeasure` | Preset | `RemeasureToBounds` + overlapping `Fade` |

#### `SharedContentTransition`, Decorators & Scopes

- `fun interface SharedContentTransition`: `fun DrawScope.drawContent(scope: SharedContentScope)`, `val clipExternally: Boolean = true`, `val requiresTargetLayer: Boolean = true` (override to `false` on single-layer custom transitions to skip target capture on `sharedElement`), and `val compositesAllContent: Boolean = false` (override to `true` when all output goes through `withCompositeLayer` so outer `withBlur` / `withRenderEffect` decorators merge into the same composite pass).
- Built-in constants & factories: `Skip`, `Crossfade` / `crossfade(...)`, `Fade` / `fade(...)`, `scaleDissolve(...)`, `dissolve(...)`, `dipThrough(...)`, `flip(...)`, `wipe(...)`, `slide(...)` (see table in [Content Transitions](#content-transitions)).
- Nested enums: `SharedContentTransition.FlipAxis` (`Horizontal`, `Vertical`), `SharedContentTransition.FlipDirection` (`Forward`, `Reverse`), `SharedContentTransition.RotateDirection` (`Clockwise`, `CounterClockwise`), `SharedContentTransition.WipeDirection` (`StartToEnd`, `EndToStart`, `TopToBottom`, `BottomToTop`, `CircularReveal`), `SharedContentTransition.SlideDirection` (`EndToStart`, `StartToEnd`, `BottomToTop`, `TopToBottom`).
- Decorators: `SharedContentTransition.withEasing(easing: Easing = LinearEasing, startFraction: Float = 0f, endFraction: Float = 1f)`, `SharedContentTransition.withRotate(direction: RotateDirection = RotateDirection.Clockwise, quarterTurns: Int = 1)`, `SharedContentTransition.withBlur(maxRadius: Dp = 14.dp, directional: Boolean = true)`, and `SharedContentTransition.withRenderEffect(effect: DrawScope.(SharedContentScope) -> RenderEffect?)`.
- `SharedContentScope`: exposes `destRect`, `startBounds`, `endBounds`, `silhouettePath`, `progress`, `scaleMode`, `hasSource`, `hasTarget`, `drawSource(alpha, offset, scale)`, `drawTarget(alpha, offset, scale)`, and `withCompositeLayer(clipToSilhouette = false, outsetPx = 0f, configure, recordContent)` (positive `outsetPx` expands the offscreen layer symmetrically around `destRect` to prevent clipping overflowing shaders, glow, or rotated geometry while keeping local coordinates and explicit `pivotOffset` aligned to `destRect`).
- `SharedCompositeScope`: exposes local-coordinate `drawSource(alpha, offset, scale)` and `drawTarget(alpha, offset, scale)`.

#### `SharedOverlayPinTransition` & `SharedOverlayPinTransform`

- `SharedOverlayPinTransition`: `None`, `fade(hiddenAlpha, startFraction, endFraction, easing)`, `slideVertically(startFraction, endFraction, easing, hiddenOffsetY)`, `slideHorizontally(startFraction, endFraction, easing, hiddenOffsetX)`, `scale(hiddenScale, transformOrigin, startFraction, endFraction, easing)`, `custom(evaluator)`, composed via `+`.
- `SharedOverlayPinTransform`: per-frame transform (`alpha`, `offsetX`, `offsetY`, `scaleX`, `scaleY`, `transformOrigin`) returned by `SharedOverlayPinTransition.custom(...)`.

### Dual-Endpoint Configuration Merging Rules

When two matched endpoints specify different options:

| Property | Merge Rule |
| :-- | :-- |
| `zIndex` | Upper (destination) endpoint wins if `!= 0f`; otherwise lower (source) endpoint's value is used |
| `SharedElementSpec` | Upper endpoint wins if `!= SharedElementSpec.Default`; otherwise lower endpoint's non-default spec is used |
| `SharedBoundsSpec` | Upper endpoint wins if `!= SharedBoundsSpec.Default`; otherwise lower endpoint's non-default spec is used |
| `containerColor` | Always smoothly interpolated between both endpoints (if specified on only one side, fades smoothly to/from transparent) |
| `clipToParentBounds` | Logical OR — enabled if either endpoint sets `true` |
| `nestingDepth` | `maxOf(upper, lower)` — breaks `zIndex` ties in ascending order so enclosing containers always draw behind nested children |

### Diagnostic Mode (`LocalSharedTransitionDebug`)

Because `Modifier.sharedElement` and `Modifier.sharedBounds` intentionally omit compile-time receiver scopes, misconfigurations (missing host, OS-window isolation, mismatched keys, resting-bounds drift, or viewport clipping) degrade silently. Wrap the host or app root to visualize live state during development:

```kotlin
CompositionLocalProvider(LocalSharedTransitionDebug provides true) {
    // Host subtree (NavDisplay / Scaffold / SharedTransitionHost)
}
```

- **Green solid (`[PAIRED]` / `[HELD]`)**: actively flying or settled-held paired bounds and `key`.
- **Cyan dashed (`START` / `END` + connector line)**: resting landing bounds on both ends to verify dual-coordinate static projection.
- **Orange solid / amber dashed / gray dashed (`[UNPAIRED]` / `[CLIPPED]` / `[OFF]`)**: registered nodes that are currently unpaired, clipped outside `sharedClipBounds`, or disabled.
- **Purple dashed (`CLIP`)**: effective viewport clip regions.
- **Red dashed + top-left corner marker**: orphan shared modifiers placed outside any shared-transition host or scope (such as inside `WindowDialog`).

Defaults to `false` with zero idle allocation or draw overhead.

### `@InternalSharedTransitionApi` Boundary

APIs annotated with `@InternalSharedTransitionApi` live exclusively in `top.yukonga.miuix.kmp.sharedtransition.internal.*` (with error-level opt-in) and are low-level plumbing meant for host integrations (`miuix-nav`, `miuix-ui`, or custom host containers). Their signatures may evolve between releases; application code should use the public modifiers, `SharedAnimatedContent`, `SharedOverlayBox`, `SharedTransitionHost`, `SharedTransitionScopeBox`, and `BindSharedTransition`.

## Known Limitations & Caveats

1. **No `LookaheadScope` sibling reflow**: because flights do not run Compose lookahead passes, surrounding siblings never relayout around a morphing container. `SharedBoundsResizeMode.RemeasureToBounds` intentionally locks the outer layout slot to its resting size to prevent sibling jitter, and falls back to `SharedBoundsResizeMode.scaleToBounds(ContentScale.Crop, Alignment.TopStart)` for 1 frame before the first resting size and live recorded layer match the animated bounds (within `2px`).
2. **Offscreen `GraphicsLayer` recording model**:
   - Under `scaleToBounds(...)`, extreme upscaling of small recorded layers can make text or thin strokes appear soft.
   - Composables that live-sample a moving background (such as `miuix-glass` over scrolling/animating content) and native platform views (Video, WebView, Maps) cannot refresh frame-by-frame inside a frozen or offscreen recorded layer.
3. **Per-layer `canvas.saveLayer` for translucent crossfades**: whenever a layer draws at `alpha < 0.999f`, the overlay wraps it in `canvas.saveLayer(saveBounds, alphaPaint)` instead of mutating `GraphicsLayer.alpha` directly (avoiding RenderThread mutation races). Overlapping crossfade windows therefore incur per-layer offscreen compositing cost while active.
4. **Custom `Shape` morphing scope**: standard rounded/rectangular shapes (`CircleShape`, `RoundedCornerShape`, `AbsoluteRoundedCornerShape`, `RectangleShape`) and `squircleEnabled` corner extension interpolate analytically across `[0, 1]`. Single-sided convex or star-shaped custom `Shape`s (such as polygons, straight or curved stars, and `CutCornerShape`) morph smoothly to/from a rounded or rectangular endpoint via the shared 64-plane support envelope and visibility-kernel concave fill. Dual non-rounded custom `Shape`s, non-star concave outlines, or multi-contour shapes with holes fall back to a discrete switch at `sizeFraction = 0.5f`.
5. **`Replace` / `ReplaceAll` excluded in `NavDisplay`**: `NavChange.ReplaceAll` (full-stack resets) is not supported, and `NavChange.Replace` does not advance `animatedTop` because the replaced entry shares the same stack index and unloads immediately. For one-for-one replacement flows (`Splash -> Home`, step transitions, root swaps), drive the transition with `SharedAnimatedContent` (or low-level `SharedTransitionHost` + `SharedTransitionScopeBox` + `BindSharedTransition`).
6. **Cannot cross OS native window boundaries**: `WindowDialog`, `WindowBottomSheet`, and standalone native `Popup` windows live in separate platform windows and cannot participate in flights hosted by the main window's `SharedTransitionOverlay`.

## Comparison with Google Compose `SharedTransitionLayout`

| Dimension | `miuix-sharedTransition` | Google Compose `SharedTransitionLayout` |
| :-- | :-- | :-- |
| **Core driver** | Single continuous float progress (`0f..1f`), draw-phase overlay | `LookaheadScope` + `AnimatedVisibilityScope` / `BoundsTransform` |
| **Lookahead dependency** | None | Required (`SharedTransitionLayout` wraps a `LookaheadScope`) |
| **Idle scrolling overhead** | Zero persistent offscreen layers, zero lookahead measurement pass, short-circuited when unused | Lookahead measurement pass active across subtree inside `SharedTransitionLayout` |
| **1:1 gesture / MultiPop reversibility** | Native — every frame is a pure function of continuous progress (drag, predictive back, `MultiPush`/`MultiPop`, mid-flight grab) | Requires explicit `SeekableTransitionState` coordination; multi-step jumps typically collapse |
| **Dialog / sheet / nested integration** | Built into `Scaffold` + `OverlayDialog` / `OverlayBottomSheet`, `NavDisplay` (including nested displays), or standalone `SharedTransitionHost` | Requires sharing one `SharedTransitionScope` and matching `AnimatedVisibilityScope` across screens/overlays |
| **Surrounding sibling reflow** | Not supported (`RemeasureToBounds` keeps outer slot fixed to avoid jitter) | Supported natively via `LookaheadScope` + `skipToLookaheadSize` |
| **Text / crisp vector scaling** | `scaleToBounds(...)` may soften under extreme upscaling; `RemeasureToBounds` remeasures live text cleanly | Live layout & vector draw inside animated bounds stays crisp at arbitrary scales |
| **Content handoff strategies** | 9 built-in `SharedContentTransition` strategies + `.withBlur()` / `.withRenderEffect()` + custom draw lambda | Standard `enter`/`exit` transitions & `resizeMode` (`ScaleToBounds` / `RemeasureToBounds`) |
| **Cross-OS-window flights** | Not supported (`WindowDialog` / `WindowBottomSheet` excluded) | Not supported across separate Android/Desktop OS windows |

### Choosing Between Them

- **Choose `miuix-sharedTransition`** when you use Miuix (`NavDisplay`, `OverlayDialog`, `OverlayBottomSheet`, or `Scaffold`), prioritize zero idle scrolling overhead, need 1:1 gesture-reversible flights (predictive back, drag-to-dismiss sheets, continuous `MultiPop`), or want rich built-in content handoffs (directional dissolve, 3D flip, motion blur, custom `RenderEffect`).
- **Choose Google Compose `SharedTransitionLayout`** when your layout requires surrounding sibling composables to dynamically reflow around an expanding container via `LookaheadScope`, or when you are already building on Jetpack Navigation / `AnimatedContent` without Miuix's navigation or overlay stack.
