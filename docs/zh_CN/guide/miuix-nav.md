# 导航支持

`miuix-nav` 是一个自研的 Compose Multiplatform 导航运行时，核心模型为**连续栈深度**。整条返回栈由单个 `Animatable<Float>`（`animatedTop`）驱动；每个 entry 的视觉是其相对深度的纯函数。由此，连续出入栈、完全自定义的 float 驱动转场、以及 1:1 跟手的手势返回都自然成立。它**零依赖** `androidx.navigation3`。

## 安装

在 `build.gradle.kts` 中添加依赖：

```kotlin
implementation("top.yukonga.miuix.kmp:miuix-nav:<version>")
```

为路由层级标注 `@Serializable`，使返回栈能在配置变更与进程死亡后保存与恢复。

## 基本用法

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

`rememberNavBackStack` 返回 `NavBackStack`（即 `SnapshotStateList<NavKey>`）。可直接操作它（`add` / `removeLastOrNull`），也可用 `NavController` 包装以使用 `push` / `pop` / `replace` / `popUntil`。

::: warning
`rememberNavBackStack` 是 `inline fun <reified T : NavKey>`。当你用单个具体 key 作种子时，请把路由**超类型**作为显式类型参数传入——`rememberNavBackStack<Route>(Route.Home)`——以保证整个密封层级可序列化。写成 `rememberNavBackStack(Route.Home)` 会把 `T` 推断为 `Route.Home`，之后 push 其它子类型（如 `Route.Detail`）在保存/恢复时会序列化失败。
:::

## 连续出入栈

由于整栈由单个 float 驱动，一次性 push 或 pop 多个 entry 会作为一段连续的运动播放，而不会塌缩成单次顶层交叉淡入：

```kotlin
// 一次 push 三个：animatedTop 经同一段共享动画从 N 连续扫到 N+3。
backStack.add(Route.Detail("1"))
backStack.add(Route.Detail("2"))
backStack.add(Route.Detail("3"))

// pop 回到根：animatedTop 从 N 连续退到 0，反向连续运动。
while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
```

reconciler 把每次变化分类为 `Push` / `Pop` / `MultiPush(n)` / `MultiPop(n)` / `Replace` / `ReplaceAll`，并经 `NavTransitionScope.change` 暴露给转场，使你能对「连续 pop n 层」与「单次 pop」做不同动画。

## 转场

内置预设库 `NavTransitions`：

| 预设 | 描述 |
| :-- | :-- |
| `MiuixDefault`（默认） | 全宽滑动 + 四分之一宽视差 + 被覆盖层轻微透明衰减 |
| `Modal` | 上滑、下层保留可见 |
| `Expansion` | 将绑定目标 route 的组件展开为页面 |
| `None` | 瞬时无动画 |

滑动预设的圆角裁剪由正交的 `NavDisplayEffects` 层提供，`Expansion` 自行控制动画裁剪。全屏调暗 scrim 仍由 `NavDisplayEffects.dimAmount` 提供，转场通过 `scrimFraction` 塑造调暗曲线。

在 `NavDisplay(transition = ...)` 上设全局默认，并用 `entry(transition = ...)` 按路由覆盖：

```kotlin
NavDisplay(backStack, transition = NavTransitions.MiuixDefault) {
    entry<Route.Home> { HomeScreen() }
    entry<Route.Detail>(transition = NavTransitions.Modal) { DetailScreen(it.id) }
}
```

## 组件展开（Expansion）

将 `NavTransitions.Expansion` 设为全局默认或指定 entry 的转场。来源组件绑定目标 route 后，沿用原来的导航调用。

<div style="position: relative; height: 420px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=navExpand" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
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
            BasicComponent(title = "打开详情")
        }
    }
    entry<Route.Detail> { route ->
        DetailScreen(route.id, onBack = { backStack.removeLastOrNull() })
    }
}
```

- 将 `navTransitionSource` 放在 padding 之后、背景 / 裁剪之前。传入来源组件的 `containerColor` 和 `shape`（支持 `RoundedCornerShape`、`CircleShape`、`RectangleShape` 或自定义 `Shape`，默认 `RoundedCornerShape(16.dp)`）；自定义形状须为不含孔洞的凸形或星形单轮廓（支持直线及贝塞尔曲线，如圆角五角星）。
- 对于实底页面，`Expansion` 依次从 `expansion(containerColor = ...)`、`NavDisplayEffects.backdropColor`、来源 `containerColor` 解析底色。若源组件本身无底色（例如渐变或透明顶栏上的裸图标按钮）或目标页面为透明 / 毛玻璃浮层，可在对应端显式传入 `Color.Transparent`（支持单端透明或两端均透明），以跳过该端的纯色兜底铺底，避免在透明源周围出现突兀的纯色块。`cornerClipRadius` 提供最后运动帧的圆角；稳定页面不保留转场裁剪。
- 来源和目标须在同一窗口中。打开页面时，若无法捕获来源，或预设、宿主 `backdropColor` 与来源三处均保持 `Color.Unspecified`（未指定任何颜色），会降级使用 `MiuixDefault`。同一 route 绑定多个来源时，以按下的组件为准。
- 已使用 Expansion 打开的页面返回时，原入口仍有可见区域才会缩回入口。入口可能随页面一起重建时，传入稳定的 `sourceKey` 来恢复绑定。同一来源页面和目标路由下的各个入口应使用不同的键。原入口仍未挂载或被完全裁切时，页面会居中缩小并淡出。
- 当目标页面支持切换条目（如内置 `HorizontalPager`）时，在目标页面调用 `NavExpansionReturnSource(sourceKey = ...)`（或 `route = ...`），即可将返回收拢目标重定向到当前展示条目对应的卡片，避免缩回最初打开时的旧卡片；若重定向目标当前滚出屏幕，则会平滑回退为居中缩小并淡出。
- **自定义容器内容交接（`contentTransition`）与 `scaleMode`**：可通过 `NavTransitions.expansion(contentTransition = ...)` 为路由设置默认的 `SharedContentTransition`（支持全部内置策略如 `Crossfade` / `Fade` / `scaleDissolve(...)` / `dissolve(...)` / `dipThrough(...)` / `flip(...)` / `wipe(...)` / `slide(...)`、`.withBlur()` 叠加与自定义 lambda），也可在单个卡片上通过 `Modifier.navTransitionSource(..., contentTransition = ...)` 覆盖策略（并随 `NavExpansionReturnSource` 重定向自动切换）；不传（`null`）或传入 `SharedContentTransition.Skip`（含 `Skip.withBlur()` 等装饰链）时统一回退到默认底色幕布渐显（仅录制源层，不额外录制目标层与合成层）。针对圆形/胶囊按钮（如液态玻璃图标按钮）展开整页时，可显式传入 `scaleMode = SharedElementScaleMode.Warp` 将源边缘平滑 UV 变形铺满展开轮廓（默认保持 `SharedElementScaleMode.Crop`）。虽然技术上可与内层 `sharedElement` 协同挖洞使用，但通常推荐二者独立使用以保持画面干净。

## 共享元素转场（Shared Element）

::: tip
底层共享元素与共享容器形变引擎位于独立模块 `miuix-sharedTransition`（已由 `miuix-nav` 传递暴露）。完整 API 参考、`OverlayDialog` / `OverlayBottomSheet` / 独立 `SharedTransitionHost` 接入、跨嵌套与 `MultiPush` / `MultiPop` 行为以及已知局限，请参阅 [共享元素转场](/zh_CN/guide/miuix-shared-transition)。
:::

在相邻两个 entry 中用相同的 `key` 标注 `Modifier.sharedElement`，`NavDisplay` 会自动在宿主顶层浮层中将匹配元素沿连续栈深度直飞到目标位置。由于飞行完全由单轴深度进度驱动，push、pop、系统预测返回、边缘滑动以及中途打断均 1:1 可逆；录制图层按需懒分配并在动画静止后回收，静止滚动时零常驻离屏层。

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// 列表页卡片内：放在静态 .clip(...) 之后、绘制内容之前
Box(
    modifier = Modifier
        .size(96.dp)
        .clip(RoundedCornerShape(14.dp))
        .sharedElement(key = "cover-${item.id}", shape = RoundedCornerShape(14.dp))
        .background(coverBrush),
)

// 贴在共享元素外围的装饰角标：飞行期间自动隐藏
Badge(modifier = Modifier.hideDuringSharedFlight("cover-${item.id}"))

// 详情页目标位置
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

`Modifier.sharedElement` 参数说明：

| 参数 | 默认值 | 说明 |
| :-- | :-- | :-- |
| `key` | 必填 | 跨相邻 entry 配对的稳定标识（支持任意可比较对象，如 `String` 或自定义 `data class`） |
| `shape` | `RectangleShape` | 当前端点的裁切 `Shape`（支持 `RoundedCornerShape`、RTL 下保持物理四角的 `AbsoluteRoundedCornerShape`、`CircleShape`、`RectangleShape` 及单端凸形或星形自定义 `Shape`） |
| `enabled` | `true` | 为 `false` 时退出配对，适合 `HorizontalPager` 仅激活当前页或按条件关闭返程飞行 |
| `captureLayer` | `true` | 是否录制该节点的离屏 `GraphicsLayer`；目标为加载骨架屏或占位框时传 `false`，仅提供精准落点而不覆盖源端清晰画面 |
| `clipToParentBounds` | `false` | 设为 `true` 时按最近外层 `sharedBounds` 的实时轮廓裁剪（最多 8 层嵌套） |
| `zIndex` | `0f` | 多个共享元素并行飞行时的浮层绘制顺序，值越大越靠上 |
| `spec` | `SharedElementSpec.Default` | 配置图层缩放模式 `scaleMode`（`Crop` / `Fit` / `Warp`）、内容交接策略 `contentTransition`（默认 `SharedContentTransition.Crossfade`；传入 `SharedContentTransition.Skip` 跳过目标端录制，仅推荐两端内容相同时使用）与边界变换 `boundsTransform: SharedBoundsTransform`（`arcBias`、`easing`、`startFraction..endFraction`） |

`SharedElementSpec.contentTransition` 支持将飞行轮廓 `destRect` 内的双端交接抽离为可插拔策略（`SharedContentTransition` 函数式接口），内置 9 种常量/工厂实现：

- `SharedContentTransition.Skip`：跳过目标端录制、全程仅飞源层（零 `saveLayer`，仅推荐两端视觉内容完全相同时使用）；
- `SharedContentTransition.Crossfade` / `crossfade(endFraction = 0.25f)` / `crossfade(startFraction, endFraction)`（默认）：源层托底、目标层在 `startFraction..endFraction` 内淡入覆盖；
- `SharedContentTransition.Fade` / `fade(exitStart, exitEnd, enterStart, enterEnd)`：源层与目标层按独立线性区间淡出/淡入（`SharedBoundsSpec` 默认）；
- `SharedContentTransition.scaleDissolve(scale = 1.05f, startFraction, endFraction)`：Smoothstep 对称微缩放交叉溶解（源层 `1 -> scale` 放散淡出、目标层 `scale -> 1` 聚焦落定，全程满幅不露边）；
- `SharedContentTransition.dissolve(featherFraction, followTravelDirection)`：沿飞行方向扫过的宽羽化渐变溶解（`BlendMode.DstIn`），全平台零硬边；
- `SharedContentTransition.dipThrough(dipColor, dipAlpha, startFraction, endFraction)`：色彩中继淡变，在中段叠加柔和中继色幕避免强反差叠图发灰；
- `SharedContentTransition.flip(axis / axisAngleDegrees, cameraDistance, direction, pivot, halfTurns)`：3D 翻牌交接（`halfTurns * 180°`），支持标准轴/斜角轴、自定义轴位置 `pivot` 与正反方向，中点侧身无痕切图（`FlipAxis`、`FlipDirection`）；
- `SharedContentTransition.wipe(direction)`：零透明度的硬裁切揭示（`SharedContentTransition.WipeDirection`：`StartToEnd` / `EndToStart` / `TopToBottom` / `BottomToTop` / `CircularReveal`）；
- `SharedContentTransition.slide(direction, parallaxFraction, scrimAlpha)`：对称缓动的视差叠层滑入，带底图微压暗与柔和进入边阴影（`SharedContentTransition.SlideDirection`）；
- 任意策略均可通过 `.withEasing(easing, startFraction, endFraction)` 定制节奏曲线与区间、通过 `.withRotate(direction, quarterTurns)` 叠加 90° 整数倍平面旋转（可与任意平面策略及 `flip(...)` 自由组合）、通过 `.withBlur(maxRadius, directional)` 叠加中段动态模糊，或通过 `.withRenderEffect { scope -> ... }` 叠加自定义 `RenderEffect`（如 AGSL `RuntimeShader`；直接装饰裸 `flip(...)` 或 `.withRotate(...)` 时复用单个合成层，多层 `RenderEffect` 装饰链式叠加时自动启用外层嵌套合成层）；
- 或直接传入自定义 `SharedContentTransition { scope -> ... }` lambda，通过 `scope.drawSource`、`scope.drawTarget` 与 `scope.withCompositeLayer` 自由绘制。

### 共享容器形变（Shared Bounds）

当两端共享的是**内部结构不同的容器**（如紧凑卡片展开为详情容器、搜索胶囊展开为搜索栏、或需要随宽度流式重排的文本容器）时，使用 `Modifier.sharedBounds`。它插值容器边界、圆角/形状与可选的 `containerColor` 底色，并在该轮廓内按 `SharedBoundsSpec.contentTransition` 混合两端内容。

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// 外层卡片挂 sharedBounds，内部封面挂 sharedElement
// 两者默认 zIndex 均为 0f，运行时按 modifier 树嵌套深度自动将容器排在子封面下方
Card(
    modifier = Modifier.sharedBounds(
        key = "card-${item.id}",
        containerColor = MiuixTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        spec = SharedBoundsSpec.ContainerTransform, // 或 SharedBoundsSpec.Remeasure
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

`Modifier.sharedBounds` 专有参数与 `SharedBoundsSpec`：

| 参数 / 配置 | 默认值 | 说明 |
| :-- | :-- | :-- |
| `containerColor` | `Color.Unspecified` | 飞行轮廓内填充的背景色；两端均指定时平滑插值，仅单端指定时与透明渐变 |
| `shape` | `RectangleShape` | 当前端点的裁切 `Shape`（支持 `RoundedCornerShape`、RTL 下保持物理四角的 `AbsoluteRoundedCornerShape`、`CircleShape`、`RectangleShape` 及单端凸形或星形自定义 `Shape`） |
| `clipToParentBounds` | `false` | 设为 `true` 时，在浮层中按最近外层 `sharedBounds` 的实时变形轮廓裁剪该元素（类似 ParentClip，适合贴边大圆角卡片封面）；同样支持在 `sharedElement` 上配置 |
| `zIndex` | `0f` | 与 `sharedElement` 同为 `0f`；`zIndex` 相同时自动按 modifier 树嵌套深度升序绘制（父容器在下、嵌套子元素在上） |
| `spec.resizeMode` | `SharedBoundsResizeMode.scaleToBounds()` | `scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.Center)` 零重测缩放对齐（高性能默认，支持全部 Compose `ContentScale`）；`WarpToBounds` 对圆形/圆角边缘做径向 UV 变形；`RemeasureToBounds` 在飞行中延迟读取进度实时重测子内容流式重排，同时锁定外层占位尺寸保证周边兄弟布局零抖动 |
| `spec.contentTransition` | `SharedContentTransition.Fade` | `SharedContentTransition` 交接策略（默认交叠淡变 `0..0.5` / `0.25..1`，传入 `SharedContentTransition.Skip` 会强制回退至 `Fade`，支持 `fade(...)`、全部内置策略、`.withBlur(...)`、`.withRenderEffect(...)` 或自定义 lambda） |
| `spec.boundsTransform` | `SharedBoundsTransform.Default` | 叠加在形变曲线之上的可选二次贝塞尔侧向弯弧 `arcBias`（`[-1, 1]`）、独立缓动 `easing` 与归一化错峰区间 `startFraction..endFraction` |

内置预设：`SharedBoundsSpec.Default`（交叠 `Fade` + `scaleToBounds()`）、`SharedBoundsSpec.ContainerTransform`（Material 容器形变风格错开 `fade(0f, 0.35f, 0.35f, 0.85f)` + `scaleToBounds()`）、`SharedBoundsSpec.Remeasure`（`RemeasureToBounds` + 交叠 `Fade`）。

### Overlay 裁剪与遮挡抬升

共享元素在所有 `NavEntryHost` 之上的顶层 Overlay 绘制。针对顶/底栏遮挡与悬浮前景，提供两个零 key 配对的配套修饰符：

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds

Scaffold(
    topBar = { TopAppBar(...) },
) { innerPadding ->
    // 1. 常规顶/底栏：给滚动容器挂 sharedClipBounds（沉浸式列表直接传 innerPadding）
    LazyColumn(
        modifier = Modifier.sharedClipBounds(clipPadding = innerPadding),
        contentPadding = innerPadding,
    ) { /* 共享卡片列表 */ }

    // 2. 异形悬浮前景 / 顶层悬浮按钮：挂 renderInSharedOverlay 按 zIndex 抬升
    FloatingActionButton(
        modifier = Modifier.renderInSharedOverlay(zIndex = 1f),
        onClick = { /* ... */ },
    ) { /* ... */ }
}
```

- **`Modifier.sharedClipBounds(clipPadding, shape, enabled)`**：
  - 挂在滚动容器或内容区上，自动覆盖内部全部 `sharedElement` / `sharedBounds`（支持多层嵌套取交集）；
  - **滚出自动过滤**：完全滚到顶/底栏背后尚未回收的卡片自动跳过配对、不再穿模，点击顶栏区域也不会误触背后卡片的按压预录；
  - **单端平滑展开**：仅一端有顶/底栏（如列表页有顶栏 → 详情页全屏）时，裁剪边沿随进度在裁剪区与全屏之间平滑插值，半露出卡片起飞零跳变且 1:1 可逆；
  - **常规顶/底栏首选它**：栏本体留在原页面中，保留 `NavDisplayEffects.dimAmount` 全屏暗幕压暗与新页面覆盖层次。
- **`Modifier.renderInSharedOverlay(zIndex = 1f, enabled = true, transition = SharedOverlayPinTransition.None)`**：
  - 仅在当前过渡边界存在活跃共享飞行时懒录制并临时抬升至 Overlay，与飞行元素按 `zIndex` 升序混排（默认 `1f` 高于飞行元素 `0f`），并实时跟随所属页面的平移/缩放变换矩阵；
  - **可选进出场动效（`transition`）**：支持传入 1:1 可逆的 `SharedOverlayPinTransition`（`fade` / `slideVertically` / `slideHorizontally` / `scale` / `custom`，通过 `+` 组合）随转场进度平滑进出；默认 `SharedOverlayPinTransition.None` 保持直接跟随所属页面变换与 `entryAlpha`；
  - **不触发按需挂载**：无共享元素参与的页面零 Overlay 挂载与零离屏图层成本；适合顶层页悬浮操作栏、圆形 FAB 或跨页常驻悬浮胶囊。

::: warning 透明模糊组件（`color = Color.Transparent`）的已知限制
如果页面内大量使用了模糊且背景透明（`color = Color.Transparent`）的顶栏或导航组件（例如 `GlassTopAppBar` 或玻璃导航栏），使用 `sharedClipBounds` 或 `renderInSharedOverlay` 的视觉效果往往会比直接关闭裁剪/抬升（允许穿模）更糟（前者会产生硬裁边破坏透明模糊感，后者会打破页面间遮盖层级或在淡出/形变转场中残留顶栏）。

**当前唯一有效的做法**是将可能产生穿模的顶栏与导航组件置于 `NavDisplay` 外层，直接采样整个app（此做法无需标注clip/overlay修饰符)。该问题将在 Android 平台全面应用 SurfaceFlinger 硬件合成采样后，配合 Android SDK >= 37.2 的 `RenderNode.setBackdropRenderEffect(RenderEffect)` API 自动得到解决。
:::

关键实践与边界规则：

- **修饰符顺序**：将 `sharedElement` 放在静态 `.clip(...)` 之后、背景或图片内容之前。这样录制的图层保留完整矩形像素，浮层在双向插值圆角（如 `14.dp ↔ 24.dp`）时四角饱满无透明缝隙。
- **容器与子元素协同**：外层容器使用 `sharedBounds`、内部封面或头像使用 `sharedElement` 时无需手动调 `zIndex`——两者同为默认 `0f`，嵌套深度排序会自动让封面稳居容器之上。
- **与 `Expansion` 联动**：外层卡片挂 `navTransitionSource`、内部封面挂 `sharedElement` 时，容器展开层会在绘制来源快照前自动通过 `ClipOp.Difference` 挖空正在飞行的子共享元素区域，避免封面与展开容器重影。
- **画廊翻页重定向**：详情页内置 `HorizontalPager` 时，对每页容器或封面传 `enabled = pagerState.currentPage == page`。若同时结合 `Expansion`，在详情页同步调用 `NavExpansionReturnSource(sourceKey = ...)`，返回时展开容器与共享封面会一并重定向回当前展示的新卡片（前提是该卡片仍在宿主可见区域内）。
- **自动降级**：`ReplaceAll`（整栈重置）不支持共享飞行，`Replace`（同层栈顶替换）或任一端已滚出 `NavDisplay` 可见视口时也会自动跳过直飞（`MultiPush` 与 `MultiPop` 已支持跨多步连续直飞；如需在 `Splash -> Home`、步骤页替换等一对一替换场景中使用共享元素，请改用 `SharedAnimatedContent`，或底层 `SharedTransitionHost` + `SharedTransitionScopeBox` + `BindSharedTransition`，详见 [共享元素转场](/zh_CN/guide/miuix-shared-transition)）。若同一页面中多个节点注册了相同的 `key`，优先匹配刚刚按下的节点。

## 滑动关闭方向

关闭顶层 entry 的交互式滑动手势，与转场**沿同一轴向**：水平滑动类转场用水平滑动关闭，底部上滑的 Modal 用下滑关闭。它是**按需开启**的——`dismissDirection` 默认为 `None`，且**所有内置预设默认都不开启**。请按路由用 `entry(swipeDismiss = ...)` 开启，或自定义转场时声明方向。

`NavSwipeDirection` 的取值是**物理屏幕方向**（手指往哪个方向移动），**不随布局方向镜像**，因此请按 LTR / RTL 选对方向：

| 方向 | 手指移动 |
| :-- | :-- |
| `LeftToRight` | 向右 —— LTR 下的返回滑动 |
| `RightToLeft` | 向左 —— RTL 下的返回滑动 |
| `TopToBottom` | 向下 —— 底部上滑 Modal 的关闭 |
| `BottomToTop` | 向上 |
| `None`（默认） | 禁用 —— 仅经返回按钮 / 系统返回 pop |

导航开始识别滑动时，交互子组件拥有优先权。第一次非零位置变化被消费后，会进入独立于导航 touch slop 的单次确认窗口：下一次位置变化仍被消费，表示内容拥有整个指针序列；下一次位置变化未被消费，则说明第一次消费可能只是 clickable 在取消按压。只有暂定消费被解除，且沿关闭方向的累计位移超过导航自己的 touch slop 后，导航才可接管。Compose 的消费作用于整个指针变化而不是某个轴，因此任意轴上重复消费位置变化都会被保守地视为内容已取得所有权。一旦子组件或导航取得所有权，在所有指针抬起前都不会再转移。导航接管后会消费两个轴向，因此跨轴的轻微滑动既不会抢走它、也不会中途取消；在释放前，页面内的点击 / 滚动都被屏蔽。可按路由设置或覆盖——包括用 `NavSwipeDirection.None` 让某路由仅按钮关闭：

```kotlin
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

NavDisplay(backStack) {
    // 在该路由上开启 LTR 返回滑动（默认关闭）。
    entry<Route.Home>(swipeDismiss = NavSwipeDirection.LeftToRight) { HomeScreen() }
    // 底部表单：下滑关闭。
    entry<Route.Sheet>(transition = NavTransitions.Modal, swipeDismiss = NavSwipeDirection.TopToBottom) { SheetScreen() }
    // 不设置（默认 None）：仅按钮关闭。
    entry<Route.Confirm> { ConfirmScreen() }
}
```

自定义转场仍可声明自然方向，供路由继承：`navGraphicsTransition(dismissDirection = NavSwipeDirection.LeftToRight) { ... }`。

## 自定义转场

读取原始 float 深度，自由写 `graphicsLayer`。该 block 在延迟读取的图层内执行，读 `relativeDepth` 不触发重组：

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

`NavTransitionScope` 暴露 `relativeDepth`、`role`、`change`、`gesture`、`isRunning`、`settle`、`layoutSize`、`layoutDirection`、`density`、`entryKey`、`layoutPositionInWindow`。`entryKey` 标识当前层，退出期间仍有效。窗口坐标换算使用 `windowToLocal(position)`，同时处理父布局变换。

entry 内容需要 Miuix 的实时导航状态时，可读取 `LocalNavTransitionScope.current`。
使用 `isRunning` 判断转场生命周期；实现 entry 局部效果时，`relativeDepth`、`gesture` 或
`settle` 应在 `graphicsLayer` 等延迟读取区中使用。

其他样式（淡入淡出、共享轴等）可以通过 builder 实现。例如交叉淡入淡出：

```kotlin
val fade = navGraphicsTransition { scope ->
    val d = scope.relativeDepth
    alpha = if (d <= 0f) (1f + d).coerceIn(0f, 1f) else 1f - d.coerceIn(0f, 1f)
}
```

转场同时拥有自己的 **scrim 曲线**：渲染在最顶层之下的全屏调暗遮罩由 `NavTransition.scrimFraction` 决定——曲线取自**上层**（即覆盖者）转场（与被覆盖层变换一致的边界归属规则），并以下方被覆盖层为参照求值（深度 0 = 完全显露，1 = 完全覆盖）——`NavDisplayEffects.dimAmount` 只封顶最大暗度。默认曲线随深度线性变化（下层显露得越多，调暗越浅）；经 `scrim` 参数传入自定义曲线，例如卡片式的「手势期间保持、提交后扫程内才淡出」：

```kotlin
val cardStyle = navGraphicsTransition(
    scrim = { scope ->
        val d = scope.relativeDepth.coerceIn(0f, 1f)
        val g = scope.gesture
        if (g != null) (d / (1f - g.progress).coerceAtLeast(0.001f)).coerceIn(0f, 1f) else d
    },
) { scope -> /* transform */ }
```

::: tip 进度饱和在 1 之下
`gesture.progress` 永远不会精确到达 `1`——驱动器把手指驱动的进度饱和在「完全弹出」边界之下（同时屏蔽了把返回手势进度报过 1 的设备）。因此除以 `1 - progress` 是安全的，**前提是分母的下限不超过该余量**（即上例的 `0.001`）。更大的下限（如 `0.01`）会在最后百分之一破坏拖拽恒等式 `depth == 1 - progress`，在这类设备上表现为 scrim 明显坍缩。
:::

一个完全基于该公共 API 实现的平台级完整转场——居中缩放、贴边、带阻尼的纵向跟手、提交后飞出以及上述手势保持 scrim——见示例应用中的 `CrossActivityTransition`（`example/shared/src/commonMain/kotlin/navigation/CrossActivityTransition.kt`）。

## Settle 物理

转场还通过 `NavTransition.motion` 声明自己的 **settle 物理**：当几何必须自行收敛时（手势松开、或程序化出入栈触发）所用的时间曲线。`NavMotion` 按相位各持一份 `NavSettleSpec`：

| 相位 | 触发时机 | 默认值 |
| :-- | :-- | :-- |
| `commit` | 手势松手提交 pop（预测返回 / 边缘滑动）；为 `Spring` 时以松手速度作为种子 | 临界阻尼弹簧（`dampingRatio 1`、`stiffness 146`） |
| `cancel` | 手势松手取消，条目弹回静止位 | 同上弹簧 |
| `programmatic` | 从静止出发的整步 push/pop（含多步） | 既有曲线（`NavProgrammaticEasing`）上的 500ms tween |

`NavSettleSpec` 二选一：`Spring(dampingRatio, stiffness, clampOvershoot)` 或固定时长 `Tween(durationMillis, easing)`：

```kotlin
val snappy = navGraphicsTransition(
    motion = NavMotion(
        // 快甩松手会过冲并弹回，幅度随甩速缩放。
        commit = NavSettleSpec.Spring(dampingRatio = 0.8f, stiffness = 280f, clampOvershoot = false),
        programmatic = NavSettleSpec.Tween(durationMillis = 450, easing = NavProgrammaticEasing),
    ),
) { scope -> /* transform */ }
```

宿主从**最顶 presented 条目**的有效转场解析 motion（per-route 覆写优先），因此 pop 期间由离场条目自己的 motion 驱动其退场。

过冲规则：

- 默认情况下，commit settle 会把种子速度钳在精确的无过冲下界上，导航永不回弹。传 `clampOvershoot = false` 保留完整松手速度；欠阻尼弹簧（`dampingRatio < 1`）从结构上必然过冲，**必须**显式传该 opt-out（构造器会拒绝歧义组合）。
- **cancel** settle 恒以静止位为边界钉住：越过静止位会翻转输入拦截、边界归属与调暗遮罩，因此 cancel 无论配什么弹簧都不会越界。
- `Tween` 无法携带松手速度：作为 commit 曲线时从提交点起跑（速度截断），携带速度的程序化 settle 会回退到弹簧。

### settle 上下文

driver 自行动画期间，scope 暴露 `settle: NavSettle?`——与 `gesture` 互补的自驱动上下文（手指驱动 → `gesture` 非空；settle 中 → `settle` 非空；静止 → 两者皆空）：

| 字段 | 含义 |
| :-- | :-- |
| `phase` | `Commit`（松手提交）/ `Cancel`（弹回静止）/ `Programmatic`（从静止的程序化出入栈） |
| `releaseVelocity` | 播种的松手速度，progress-units/s 朝 pop 为正；即使曲线是 `Tween`（无法消费速度）也照常记录 |
| `elapsedMillis` | settle 开始以来的墙钟毫秒数，逐帧延迟读取源（在 `graphicsLayer { }` 内读取） |

这使墙钟曲线与速度叠加无需任何额外动画机制即可表达——叠加弹簧就是基于 `(releaseVelocity, elapsedMillis)` 的闭式数学：

```kotlin
val withBounce = navGraphicsTransition(
    motion = NavMotion(commit = NavSettleSpec.Tween(450, NavProgrammaticEasing)),
) { scope ->
    val s = scope.settle
    // 确定性轨道来自 tween；其上叠加独立的速度比例回弹。
    if (s?.phase == NavSettlePhase.Commit) {
        val kick = (s.releaseVelocity * scope.layoutSize.width * 10f).coerceIn(0f, 1000f)
        val omega = sqrt(200f)
        val omegaD = omega * sqrt(1f - 0.75f * 0.75f)
        val t = s.elapsedMillis / 1000f
        val overlay = -(kick / omegaD) * exp(-0.75f * omega * t) * sin(omegaD * t)
        scaleX = ((100f + overlay) / 100f).coerceAtMost(1f)
        scaleY = scaleX
        // 与运动 easing 解耦的墙钟淡变：
        alpha = (1f - 5f * (s.elapsedMillis / 450f)).coerceAtLeast(0f)
    }
    /* 其余深度驱动几何照常 */
}
```

注意一点：grab-anytime 打断会替换 settle（`elapsedMillis` 重新计时）；墙钟曲线要么容忍重启，要么在 `settle == null` 时回退到深度轴公式。

## 程序化与预测性转场分离

默认情况下一套转场同时伺服两种驱动——视觉是深度的纯函数，手势与程序化 settle 重放同一份几何。当设计需要**两套独立效果**时（平台本身对返回键 pop 与预测返回手势就是完全不同的两套动画），用 `navDirectionalTransition` 组合：

```kotlin
val platformLike = navDirectionalTransition(
    push = classicOpen,          // 前进（及 replace/初始）
    pop = classicClose,          // 程序化 pop；缺省回落到 push
    predictivePop = gestureCard, // 手势驱动期间；缺省回落到 pop
)
```

分发规则：活动手势（预测返回或边缘滑动——上下文冻结贯穿整段松手 settle）恒选 `predictivePop`；否则 `NavChange.Pop` / `MultiPop` 选 `pop`，其余选 `push`。静态契约按自然来源合并：`opaqueDepth` 取三者最大值，`dismissDirection` 与 commit/cancel 物理来自 `predictivePop`，程序化曲线来自 `pop`（`push.motion` 永不被消费——路由级不对称请用 per-route 覆写）。

一个需要了解的取舍：手势可以在程序化 settle 中途抢占，抢占瞬间分发切到 `predictivePop`。若两个分支在该深度上的几何不一致，会有一帧风格跳变——在意时让两个分支在可抢占区间内保持几何接近。示例中的 `CrossActivityTransition` 正是这样构建的：程序化 push/pop 走经典 450ms 平移+淡变，预测返回走手势缩放卡片并配速度种子的回弹提交弹簧。

## 正交效果

`NavDisplayEffects` 承载叠加在当前转场之上的横切效果，按深度独立于转场本身计算：

| 属性 | 默认值 | 描述 |
| :-- | :-- | :-- |
| `enableCornerClip` | `true` | 顶层 entry 运动期间以平滑圆角裁剪；转场自带动画裁剪（`Expansion`）时跳过 |
| `cornerClipRadius` | `0.dp` | 裁剪半径；传 `rememberNavSystemCornerRadius()` 可跟随设备屏幕圆角（平台报告为 0 时同样不裁圆角） |
| `cornerClipMode` | `Leading` | 裁哪些角：`Leading` —— 与屏幕边缘相接的前缘角，适合滑动类转场；`All` —— 四角全裁，适合整页缩放的卡片类转场 |
| `dimAmount` | `0.5f` | 最顶层之下全屏调暗遮罩的最大 alpha；随运动的曲线归转场所有（`scrimFraction`），此处只封顶暗度。`0f` 关闭 |
| `blockInputDuringTransition` | `false` | 拦截转场中途 entry 上的触摸输入，点击不会落到半动画状态的页面 |
| `backdropColor` | `Unspecified` | 所有 entry 图层背后的纯色底——卡片类转场把下层页面缩到不足全尺寸、露出宿主背后的区域；传主题背景色使其读作页面向外延伸 |

`NavDisplayEffects.Default` 即上表默认值；`NavDisplayEffects.None` 全部关闭。卡片式配置示例：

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

## 手势返回

返回已内置，且与普通 pop **共用同一个 `animatedTop` 与同一套 `NavTransition`**——默认无需为预测返回单独维护一套动画（需要分离时用 [`navDirectionalTransition`](#程序化与预测性转场分离) 选择性开启）。手势进行中，手指以 1:1 驱动 `animatedTop`（`snapTo`，不过插值器）；松手时按「速度优先、位置兜底」判定 commit 或 cancel，并把松手瞬时速度作为初速度交接给有效 commit 曲线，保证运动连续。

两个来源汇入它：**页面内滑动**（全平台的 Compose 手势，按上文[滑动关闭方向](#滑动关闭方向)区分方向）与**平台返回**（系统预测返回 / ESC / 自定义触发）。二者流入同一驱动。

各平台的**输入来源与语义不同**——运行时把它们归一到同一条返回流，但跟手观感并非处处一致：

| 平台 | 来源 | 语义 |
| :-- | :-- | :-- |
| Android | 系统预测返回 | **连续**的系统手势：progress + 侧滑边沿全程流式上报；手指 1:1 驱动 `animatedTop`，松手按速度交接 commit/cancel |
| iOS | 交互式边缘侧滑 | **连续**的左边缘拖拽（运行时内实现）；与 Android 相同的 1:1 驱动与速度交接 |
| Desktop | `ESC` 键 | **离散**、非交互：按键触发一次性 commit 直接进入收敛弹簧（无逐帧跟手 progress） |
| Web | 自定义来源 | **由调用方定义**：从你自己的触发源（如浏览器返回键 / 自定义按钮）喂入同一返回流；语义取决于来源 |

## 保存与恢复

`rememberNavBackStack` 经 `rememberSaveable` + 基于 `kotlinx.serialization` 的 Saver 持久化返回栈。

::: warning
对 `rememberNavBackStack` 的栈而言，`@Serializable` 是**硬性要求**而非软提示。失败点有两处：key **类型**未标 `@Serializable` 时，`rememberNavBackStack` 首次组合即抛 `SerializationException`（序列化器在此捕获）；key **实例**逃出捕获的层级——或层级内存在非序列化子类型——则整个会话导航正常，到状态保存时才抛出（Android 上即应用退后台时）。若无法让 key 可序列化，请改用纯内存栈（`navBackStackOf`），不要使用 `rememberNavBackStack`。
:::

### 条目状态与 `contentKey`

每个条目的 `rememberSaveable` 状态以其 **contentKey** 为作用域——默认就是路由值本身，除非通过 `entry<T>(contentKey = { route -> ... })` 派生。在全栈唯一性检查之外还有两条要求：

- **不同的 key 必须打印出不同的字符串。** 可保存状态槽位以 contentKey 的 `toString()` 为键。两个*不相等*却打印出同一字符串的 key——不同包下同名的 `data class` 路由（`data class` 的 `toString()` 不含包名），或 contentKey 工厂分别返回的 `Int 1` 与 `String "1"`——会在 reconcile 时被一条可操作的 `IllegalArgumentException` 拒绝，而不是静默共享并互相破坏对方的已存状态。
- **字符串必须由值派生。** `data class` / `data object` 路由天然满足。保留默认恒等 `toString()`（`com.app.Detail@1a2b3c`）的路由类能通过所有运行时检查——字符串在会话内是唯一的——但进程死亡后会解析出全新的字符串，该条目的 `rememberSaveable` 状态会被静默重置。请坚持使用 `data class` / `data object` 路由，或让工厂返回由值派生的 key。

唯一性同时意味着**连点防抖**是应用层职责：导航按钮被快速点击两次会把同一路由值推入两次并被拒绝。请让 push 幂等——跳过已在栈上的 key（见示例应用的 `Navigator.push`）——或让每个实例携带唯一值。

## 条目生命周期与 ViewModel

每个 entry 均运行在独立的 `LifecycleOwner` 与 `ViewModelStoreOwner` 之下。对标 AndroidX Navigation 3，`collectAsStateWithLifecycle`、`viewModel()` 以及 Hilt（`hiltViewModel()` 与 `SavedStateHandle`）无需额外配置即可按屏幕划分作用域。

生命周期是深度的纯函数：静止的顶层为 `RESUMED`；被覆盖层、正在进入与正在离开的层为 `STARTED`；正在移除的 entry 降为 `CREATED` 直到卸载。**手势**驱动期间所有层封顶为 `STARTED`——`RESUMED` 意为「已静止的唯一顶层」，依赖它的逻辑不会因手指在转场阈值附近徘徊而反复触发。

ViewModel store 由 display 持有，而非 entry 的组合：被覆盖的 entry 只要仍在返回栈上就保留其 ViewModel，entry 被 pop 时清空对应 store。

## 嵌套 NavDisplay

`NavDisplay` 可以嵌套在 entry 内部（各 tab 持有自己的栈、流程内嵌子流程）。返回、状态与生命周期均正确嵌套：

- **返回**：entry 内的返回消费者（嵌套 display、entry 内的返回处理器）注册在一个仅当该 entry 是交互顶层时才激活的作用域派发器之下。顶层 entry 的内层栈优先消费返回；内层栈到达根后，返回穿透给外层 display。被覆盖 entry 的内层栈永远不会截获返回。
- **状态**：内层 display 的返回栈、可保存状态与 ViewModel 全部归属宿主 entry 的命名空间——pop 宿主 entry 会销毁整个嵌套作用域，内层 ViewModel（存放在宿主 entry 的 `ViewModelStore` 内）随之清理。
- **生命周期**：内层 entry 以宿主 entry 的上限封顶——宿主被覆盖时其内部所有内容不超过 `STARTED`。

一条须知规则：对于嵌套 display，当两个 display 的内容都没有消费位移时，**滑动**手势仍由外层 display 优先认领。请把可交互的内层栈放在外层**根** entry 上（那里外层滑动本就禁用），或在宿主路由上用 `entry(swipeDismiss = NavSwipeDirection.None)` 关闭外层手势。

## 多窗格布局（模式，而非 API）

库有意保持单一扁平栈；自适应布局在 `NavDisplay` **外围**组合实现。`NavDisplay` 以自身容器测量，放进窗格后所有转场与手势天然以窗格为参照，无需任何配置：

```kotlin
if (isWideScreen) {
    Row {
        NavigationRail(...)                                    // 常驻侧栏
        Box(Modifier.weight(1f).clipToBounds()) { NavDisplay(backStack, ...) { ... } }
    }
} else {
    NavDisplay(backStack, ...) { ... }
}
```

该模式的几条规则（均为实践验证）：

- **窗格必须裁剪**（`clipToBounds`）：转场图层会平移出窗格边界（被覆盖页视差、飞出动画），不裁剪会画到旁边的侧栏上。
- **窗格内屏幕圆角归零**（`cornerClipRadius = 0.dp`）：窗格边界在屏幕中间，设备圆角只属于物理屏幕边缘。
- **去掉侧栏已消费的边缘 insets**：紧贴 rail 右侧的窗格不应再叠加屏幕缺口的 start padding。
- **同一父级下多个 display 受支持**：ViewModel 注册表按 display 隔离，每个 display 的返回处理器仅在自身栈超过一个条目时启用。
- **详情窗格需要占位根路由**——空返回栈会被拒绝；且跨栈迁移 key 会丢失其状态（saveable/ViewModel 作用域按 display 隔离）；要在窗格形态切换时保住状态，请用 app 级 `movableContentOf` 移动**整个** `NavDisplay`，而不是迁移 key。

示例应用的宽屏布局（`example/shared/src/commonMain/kotlin/AppContent.kt`）实现了该模式的常驻 rail 变体。

## 向上一屏回传结果

v1 核心**不提供**内置结果通道（`NavController` 上没有 `navigateForResult` / `setResult`）。请把结果留在导航运行时之外，用你已有的状态机制传递，或自行在返回栈之上叠一层极小的结果总线。

推荐形态是在栈旁挂一个按 `requestKey` 寻址的总线——用 `MutableSharedFlow(replay = 1)` 或带缓冲的 `Channel`，确保 pop 前一刻发出的结果不会因调用方屏幕当时未在收集而丢失：

```kotlin
// navigateForResult(route, requestKey)：push 并为 requestKey 装一条通道。
// setResult(requestKey, value)：向通道 emit，然后 pop。
// observeResult(requestKey)：在调用方屏幕以 SharedFlow 收集结果。
```

把这套思路（或 `SavedStateHandle` 风格的持有者）移植到你自己的 app 层即可；它被有意排除在 `miuix-nav` v1 之外，以保持运行时是一个纯粹的深度驱动栈。

## 范围与扩展边界（v1）

`miuix-nav` v1 有意做成一个**单一、扁平的返回栈**。以下能力在 v1 中的支持边界明确如下：

| 能力 | v1 状态 |
| :-- | :-- |
| Dialog / 底部表单 场景策略（覆盖型目的地） | 不支持 |
| 跨目的地的共享元素与容器形变（`Modifier.sharedElement` / `Modifier.sharedBounds`） | 已支持（单步及 `MultiPush` / `MultiPop` 连续直飞与容器形变、实时重测重排、自动嵌套层级、视口裁剪 `sharedClipBounds`、父轮廓裁剪 `clipToParentBounds`、悬浮抬升 `renderInSharedOverlay`、手势 1:1 可逆与 `Expansion` 挖空；`Replace` / `ReplaceAll` 自动回退） |
| KSP / 注解式路由注册 | 不支持（用 `entry<T> { }` DSL 注册 entry） |
| `NavController` 内置结果通道 | 不支持（见上一节） |

这些边界的存在是为了让 v1 的 API 面保持精简、让连续深度模型保持唯一事实来源。尚未覆盖的能力留待 v2+。
