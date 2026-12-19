# 共享元素转场

`miuix-sharedTransition` 是 Miuix 面向 Compose Multiplatform 的独立共享元素与共享容器形变引擎。它不依赖 `LookaheadScope`，完全由 `[0f, 1f]` 区间内的单一连续进度驱动飞行，使前进、返回、系统预测返回、跟手拖拽关闭及中途打断天然保持 1:1 可逆，并统一覆盖导航栈、对话框、底部抽屉与自定义同页浮层。

## 简介与核心架构

### 模块定位与依赖图

`miuix-sharedTransition` 位于 Miuix 依赖图底层：

- **直接依赖**：仅依赖 `miuix-squircle`（以 `api` 传递）与 `compose.foundation`，零依赖 `miuix-ui`、`miuix-nav` 与 `androidx.navigation3`。
- **上层传递暴露**：`miuix-ui` 与 `miuix-nav` 均通过 `api` 传递暴露 `miuix-sharedTransition`。已接入上述任一模块的项目可直接导入 `top.yukonga.miuix.kmp.sharedtransition.*`，无需重复添加依赖。
- **支持平台**：Android、Desktop（JVM）、iOS、macOS（Native）与 Web（WasmJs / Js）。

```text
miuix-squircle  (+ compose.foundation)
       ▲ (api)
miuix-sharedTransition
   ▲ (api)         ▲ (api)
miuix-ui         miuix-nav
```

### 核心设计

1. **无 `LookaheadScope`，单一连续进度（`0f..1f`）**：每一帧的轮廓边界、圆角、容器底色与图层混合都是延迟读取进度（`() -> Float`）的纯函数。逐帧渲染全部发生在 `SharedTransitionOverlay` 的绘制阶段，不触发宿主重组，使进入、退出、拖拽、预测返回与中途抢断严格 1:1 可逆。
2. **双坐标静态投影（`outerRestingCoords` + `contentRootCoords`）**：
   - `contentRootCoords` 位于面板动画 `graphicsLayer` 或 `Modifier.layout` 位移变换**内侧**，采集子节点相对面板局部 `(0, 0)` 的未变形静态边界；
   - `outerRestingCoords` 位于变换**外侧**的静止占位处，计算面板在宿主中的静止原点（嵌套宿主场景下沿 `parentScope` 递归累加）；
   - 两者相加即可从 Frame 0 起得到宿主局部坐标系下的精确静止边界——即便居中对话框、底部抽屉或嵌套 `NavDisplay` 正在缩放或平移，落点依然零漂移。
3. **按需懒分配与零闲置开销**：
   - 宿主子树中没有任何 `Modifier.sharedElement` 或 `Modifier.sharedBounds` 节点时，宿主自动短路按压监听与 `SharedTransitionOverlay` 挂载；
   - 在无共享转场宿主的环境中使用相关修饰符时，自动退化为零成本 no-op；
   - 离屏 `GraphicsLayer` 仅在按压命中预录或会话激活期间懒分配，动画静止后立即回收，静止列表滚动零常驻离屏层。

## 安装与用法

### 添加依赖

若项目已依赖 `miuix-ui` 或 `miuix-nav`，`miuix-sharedTransition` 已被传递包含。如需独立引入：

- Compose Multiplatform（`commonMain`）：

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-sharedTransition:<version>")
        }
    }
}
```

- 仅 Android 项目：

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-android:<version>")
}
```

- 独立 Kotlin/JVM 桌面项目：

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-desktop:<version>")
}
```

### 核心修饰符与组合顺序

将 `Modifier.sharedElement` 放在静态 `.clip(...)` **之后**、背景或图片绘制**之前**。这样录制图层保留完整矩形像素，浮层双向插值圆角（如 `14.dp ↔ 24.dp`）时四角饱满无透明缝隙。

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

// 源端元素
Box(
    modifier = Modifier
        .size(96.dp)
        .clip(RoundedCornerShape(14.dp))
        .sharedElement(key = "cover-${item.id}", shape = RoundedCornerShape(14.dp))
        .background(coverBrush),
)

// 贴在共享元素外围的装饰角标：对应 key 飞行期间自动隐藏
Badge(modifier = Modifier.hideDuringSharedFlight("cover-${item.id}"))

// 目标端元素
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

当两端共享的是内部排版不同的容器（例如紧凑卡片展开为详情容器，或需要随宽度流式重排的文本容器）时，使用 `Modifier.sharedBounds`：

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement

// 外层容器与内部封面默认 zIndex 同为 0f，运行时按 modifier 树嵌套深度自动将容器排在子元素下方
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

针对顶/底栏遮挡与悬浮前景控件，使用零 key 配对的配套修饰符 `Modifier.sharedClipBounds` 与 `Modifier.renderInSharedOverlay`：

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds

Scaffold(
    topBar = { TopAppBar(...) },
) { innerPadding ->
    // 1. 裁剪滚动区域内的后代飞行元素，并自动过滤滚出可视区的条目
    LazyColumn(
        modifier = Modifier.sharedClipBounds(clipPadding = innerPadding),
        contentPadding = innerPadding,
    ) { /* 共享卡片列表 */ }

    // 2. 活跃飞行期间临时抬升悬浮前景（默认 zIndex = 1f，高于飞行元素 0f）
    FloatingActionButton(
        modifier = Modifier.renderInSharedOverlay(zIndex = 1f),
        onClick = { /* ... */ },
    ) { /* ... */ }
}
```

- `Modifier.sharedClipBounds` 支持多层嵌套自动求交集，自动将完全滚到栏背后的条目排除在配对与按压预录之外；仅单端声明裁剪区域时，裁剪边沿随进度在视口与全宿主范围间平滑插值。
- `Modifier.renderInSharedOverlay` 仅在所属作用域存在活跃飞行时懒录制并抬升，实时跟随所属面板的变换矩阵与 `entryAlpha`，按 `zIndex` 与飞行元素统一排序。

### 文本共享转场

当文本在两端存在字号、字重、颜色或折行变化时，统一使用 `Modifier.sharedBounds`：

- **字号 / 颜色变化（不触发折行重排）**：将 `Modifier.wrapContentWidth()` 与 `SharedBoundsResizeMode.scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.CenterStart)`（或 `Alignment.TopStart` / `Alignment.Center`）组合使用，使文字按宽度平滑缩放而避免逐帧重排抖动或高度变化引发的变形。文本对齐变化不要通过切换 `TextAlign` 实现，而是保持文本包裹内容宽度，由外层容器控制对齐位置，让边界自身平滑位移。无底色纯文本建议两端保持相同 `fontWeight` 配合高重叠淡变区间，可同时避免中段发暗和字宽差异造成的重影；若两端字重或字形宽度差异较大，建议放在带不透明 `containerColor` 的容器内或缩短交接窗口。
- **多行文本流式重排**：传入 `spec = SharedBoundsSpec.Remeasure`（即 `SharedBoundsResizeMode.RemeasureToBounds`），按当前动画宽度逐帧重新测量并流式折行。
- **与官方 `skipToLookaheadSize()` 的差异**：由于不依赖 `LookaheadScope`，本模块不提供 `Modifier.skipToLookaheadSize()`。若外层容器使用 `RemeasureToBounds` 但希望内部某个标题保持缩放不折行，为该标题单独挂一个使用 `SharedBoundsResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.CenterStart)` 的 `Modifier.sharedBounds` 即可。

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
    // 保持较高的源/目标淡变重叠（合成透明度 >= 0.89），避免无底色文本在中途变暗发黑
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

// 单行或字号/字重变化的标题：平滑缩放不折行
Text(
    text = item.title,
    style = targetStyle,
    modifier = Modifier
        .wrapContentWidth()
        .sharedBounds(key = "title-${item.id}", spec = SharedTitleSpec),
)

// 多行正文：随动画宽度实时流式重排
Text(
    text = item.summary,
    modifier = Modifier.sharedBounds(
        key = "summary-${item.id}",
        spec = SharedBoundsSpec.Remeasure,
    ),
)
```

### 内容交接策略（`SharedContentTransition`） {#content-transitions}

`SharedElementSpec.contentTransition` 与 `SharedBoundsSpec.contentTransition` 均接受 `SharedContentTransition` 策略，控制源层与目标层在 `destRect` 内的交接方式。内置 9 种策略（通过 `SharedContentTransition` 伴生常量与工厂函数提供）：

| 策略 | 效果说明 | 主要参数（默认值） |
| :-- | :-- | :-- |
| `Skip` | 全程仅绘制源层、零 `saveLayer` 开销，并在 `sharedElement` 中跳过目标端（`upper`）录制 | — |
| `Crossfade` / `crossfade(...)` | 源层托底、目标层在 `startFraction..endFraction` 内淡入覆盖（`SharedElementSpec` 默认） | `endFraction = 0.25f`（或 `startFraction, endFraction`） |
| `Fade` / `fade(...)` | 源层与目标层按独立线性区间淡出/淡入（`SharedBoundsSpec` 默认） | `exitStart = 0f`, `exitEnd = 0.5f`, `enterStart = 0.25f`, `enterEnd = 1f` |
| `scaleDissolve(...)` | Smoothstep 微缩放交叉溶解，源层 `1 -> scale` 散开、目标层 `scale -> 1` 聚焦 | `scale = 1.05f`, `startFraction = 0f`, `endFraction = 0.85f` |
| `dissolve(...)` | 沿飞行方向扫过的宽羽化渐变溶解（`BlendMode.DstIn`），全平台无硬边 | `featherFraction = 0.45f`, `followTravelDirection = true` |
| `dipThrough(...)` | Smoothstep 淡变并在中段叠加柔和色彩幕布，避免强反差画面叠合发灰 | `dipColor = Color.Black`, `dipAlpha = 0.42f`, `startFraction = 0.1f`, `endFraction = 0.9f` |
| `flip(...)` | 3D 翻牌（`halfTurns * 180°`），支持标准轴（`Horizontal`/`Vertical`）或任意斜角轴（`axisAngleDegrees`）、自定义轴位置 `pivot`（如左边缘翻书）与正反方向；在侧身 90° 无痕切图且不镜像（`clipExternally = false`） | `axis = FlipAxis.Horizontal`（或 `axisAngleDegrees`）, `cameraDistance = 12f`, `direction = FlipDirection.Forward`, `pivot = TransformOrigin.Center`, `halfTurns = 1` |
| `wipe(...)` | 零透明度的硬边裁剪揭示 | `direction = SharedContentTransition.WipeDirection.StartToEnd`（含 `EndToStart` / `TopToBottom` / `BottomToTop` / `CircularReveal`） |
| `slide(...)` | Smoothstep 视差叠层滑入，带底图压暗与进入边阴影 | `direction = SharedContentTransition.SlideDirection.EndToStart`, `parallaxFraction = 0.28f`, `scrimAlpha = 0.22f` |

任意策略均可通过 `.withEasing(easing, startFraction, endFraction)`（定制基于进度的节奏曲线与生效子区间）、`.withRotate(direction, quarterTurns)`（90° 整数倍顺/逆时针平面旋转，可与任意平面策略或 `flip(...)` 自由组合）、`.withBlur(maxRadius, directional)`（中段钟形动态模糊）或 `.withRenderEffect { scope -> ... }` 叠加效果（直接装饰如 `flip(...)` 或 `.withRotate(...)` 时复用单个合成层；连续叠加多层 `RenderEffect` 装饰器时按需启用嵌套合成层），也可以直接传入自定义 lambda：

::: warning 使用 `SharedContentTransition.Skip` 的风险
传入 `contentTransition = SharedContentTransition.Skip` 全程仅绘制源端（`lower`）图层并省去 `saveLayer` 混合开销，且在 `sharedElement` 中直接跳过目标端（`upper`）的 `GraphicsLayer` 录制；在 `SharedBoundsSpec` 中传入 `SharedContentTransition.Skip`（含装饰链）会强制回退至 `SharedContentTransition.Fade`。**仅推荐在两端视觉内容完全相同时使用**：若源端尺寸远小于目标端，大幅放大期间会偏软并在落地交还真实节点时出现清晰度突变；从大图返回（Pop）时首帧也会立刻切回放大的源端图层（且底层页面刚从裁剪恢复时需等待源层录制就绪）。两端分辨率或内容不同时，请保持默认的 `SharedContentTransition.Crossfade` 或选用其他交接策略。
:::

```kotlin
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.withBlur

// 在内置策略上叠加中段动态模糊
val blurredFlip = SharedElementSpec(
    contentTransition = SharedContentTransition.flip(
        axis = SharedContentTransition.FlipAxis.Horizontal,
    ).withBlur(maxRadius = 12.dp, directional = true),
)

// 使用 SharedContentScope 编写自定义交接
val customFade = SharedContentTransition { scope ->
    val t = scope.progress
    if (scope.hasSource) scope.drawSource(alpha = 1f - t)
    if (scope.hasTarget) scope.drawTarget(alpha = t)
}
```

### 每元素错峰区间与独立缓动

`SharedElementSpec` 与 `SharedBoundsSpec` 均通过 `boundsTransform: SharedBoundsTransform` 配置弯弧（`arcBias`）、独立缓动曲线（`easing`）与边界动画生效区间（`startFraction..endFraction`），让同一次转场中的多个元素自然错峰，同时保持 1:1 可逆：

```kotlin
import androidx.compose.animation.core.FastOutSlowInEasing
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec

// 主封面先行起飞，附属角标稍后跟进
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

## 分支与集成场景

### 1. `OverlayDialog`（自动内置）

在 `Scaffold` 中使用 `OverlayDialog` 时，共享元素转场**自动内置启用，无需任何开关参数**（内部固定开启 `enableSharedTransition = true`，无参与者时完全短路）。只需在触发页面和弹窗内容中标注相同 `key` 的 `Modifier.sharedElement` 或 `Modifier.sharedBounds`：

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
        title = "个人资料",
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

- **小屏底部滑入 / 大屏居中缩放**：`DialogContentLayout` 在面板位移与缩放变换两侧分别挂接 `outerRestingCoords` 与 `contentRootCoords`，两种形态下均从 Frame 0 锁定精确落点，并将大屏淡入时的实时 `entryAlpha` 同步给 `renderInSharedOverlay`。
- **预测返回**：飞行进度由 `(animationProgress * (1f - backProgress)).coerceIn(0f, 1f)` 驱动，随系统预测返回手势 1:1 收缩回源位置。
- **为什么 `WindowDialog` 不支持**：`WindowDialog` 通过 `WindowComponentHost` 渲染在独立的 OS 原生窗口中，与主窗口坐标系和渲染表面完全隔离，无法共用 `Scaffold` 的 `SharedTransitionOverlay`。

::: tip 关闭动画期间请保持弹窗/抽屉内容挂载
当使用可空数据驱动显示状态（例如 `show = selectedItem != null`）时，请缓存最近展示的非空 item，并在 `onDismissFinished` 回调中再清空；若在 `onDismissRequest` 置空后立刻 `return`，弹窗内的共享节点会在退场第 0 帧被销毁，从而跳过回飞动画。
:::

### 2. `OverlayBottomSheet`（自动内置）

`OverlayBottomSheet` 同样在 `Scaffold` 中自动内置支持共享元素转场，无需额外开关：

- **展开与关闭**：飞行进度按抽屉实际可见位移相对抽屉高度归一化计算：`(1f - (slideOffset + dragOffsetY).coerceAtLeast(0f) / sheetHeight).coerceIn(0f, 1f)`，确保不同屏幕高度下展开与关闭均完整走完 `0f..1f` 全程。
- **1:1 跟手拖拽关闭与预测返回**：向下拖拽抽屉增大 `dragOffsetY` 时共享元素 1:1 退回源位，松手取消时平滑弹回抽屉内。
- **为什么 `WindowBottomSheet` 不支持**：与 `WindowDialog` 相同，它运行在独立的系统窗口中，无法跨 OS 窗口共享浮层画布。

### 3. `NavDisplay`（自动内置）

`NavDisplay` 将 `SharedTransitionCoordinator` 直接绑定到连续栈深度 `animatedTop`：

- **单步 Push / Pop / 手势返回**：相邻路由间的匹配节点自动配对，在程序化跳转、边缘滑动、系统预测返回和中途打断中严格 1:1 可逆。
- **跨嵌套 `NavDisplay` 共享飞行与隐式裁剪**：内层 `NavDisplay` 自动复用外层 `LocalSharedTransitionCoordinator`，将当前活跃顶层 entry 注册为外层宿主作用域的活跃子作用域，并对自身容器自动附加隐式 `Modifier.sharedClipBounds()`。外层页面切换时，内层栈当前页中的元素可直接参与外层共享飞行。
- **`MultiPop` / `MultiPush` 跨多步连续飞行**：一次推入或弹出多层时，`NavDisplay` 追踪起止栈顶跨度（`lowerIndex..upperIndex`），将 `animatedTop` 归一化到 `0f..1f` 并临时保持起止两端 entry 挂载，使匹配元素跨越多层连续直飞。
- **`Replace` / `ReplaceAll` 排除**：`NavChange.ReplaceAll`（整栈重置）不支持共享飞行；同层一对一替换（`NavChange.Replace`，如 `Splash -> Home`、向导步骤页、根路由切换）因栈深度不变且旧页同帧卸载，同样不在 `NavDisplay` 内驱动，请改用 [`SharedAnimatedContent`](#high-level-containers)。
- **与 `NavTransitions.Expansion` 的挖空协同**：当展开卡片（`navTransitionSource`）内部嵌套了正在飞行的 `sharedElement` 时，展开渲染层会调用 `activeCutoutsForSession` 并通过 `ClipOp.Difference` 挖空子元素区域，避免卡片快照与飞行子元素重影。

### 4. 同页高层声明式容器（`SharedAnimatedContent` 与 `SharedOverlayBox`） {#high-level-containers}

针对同页局部切换与展开场景，`miuix-sharedTransition` 在 `SharedTransitionHost` 之上提供了两个开箱即用的高层声明式组件，自动接管 `Animatable`、同步冻结（`prepareTransition`）、首帧防闪烁会话绑定（`BindSharedTransition`）、1:1 中途折返、退场点击屏蔽与 `onScopeRemoved` 清理：

- **`SharedAnimatedContent`（互斥状态切换，对标 Compose `AnimatedContent`）**：适合 `Compact ↔ Expanded`、Tab / 向导步骤、`Splash → Home` 等任意多态互斥切换。静止时仅挂载当前状态；过渡期默认平滑插值容器尺寸（`animateSize = true`）并保持共享元素静止坐标零漂移；中途切回原态自动 1:1 原路折返，三态抢断自动丢弃旧槽位并限制最多双挂载。
- **`SharedOverlayBox`（底座常驻 + 原地遮罩浮层展开）**：适合底层列表/卡片始终可见、上方叠加半透明遮罩展开详情浮层的场景，自动启用 `hideLowerWhenSettled = true` 在展开静止期隐藏底座匹配源节点。
- **默认复用外层宿主**：两者在 `NavDisplay`、`Scaffold` 或外层 `SharedTransitionHost` 内部使用时，默认复用外层 `LocalSharedTransitionCoordinator` 并注册活跃子作用域，保证内部元素仍可参与跨页共享飞行；若需要独立局部画布与裁切隔离，传入 `isolateHost = true` 即可。

```kotlin
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayBox
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds

// 1. 互斥状态切换（~5 行极简写法）
SharedAnimatedContent(targetState = expanded) { isExpanded ->
    if (isExpanded) {
        ExpandedCard(modifier = Modifier.sharedBounds(key = "card", spec = SharedBoundsSpec.ContainerTransform))
    } else {
        CompactCard(modifier = Modifier.sharedBounds(key = "card", spec = SharedBoundsSpec.ContainerTransform))
    }
}

// 2. 底座常驻 + 遮罩展开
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

如需手势或进度条跟手拖拽（Scrubbing），可使用 `rememberSharedAnimatedContentState`（`animateTo` / `seekTo` / `seekBetween` / `progressFor`）或 `rememberSharedOverlayBoxState`（`expand` / `collapse` / `seekTo`）对应的 `state` 重载。

### 5. 底层独立 `SharedTransitionHost`（零导航依赖）

当上述两个高层组件无法满足高度定制的多面板编排时，可直接组合 `SharedTransitionHost`、`SharedTransitionScopeBox`、`BindSharedTransition` 与 `rememberSharedTransitionHostState` 驱动共享飞行，全程使用纯公开 API（无需 `@OptIn(InternalSharedTransitionApi::class)`）。

用 `SharedTransitionScopeBox(scopeKey = ...)` 包裹每个参与切换的状态或面板：静态布局与对齐修饰符放在 `modifier`（绑定 `outerRestingCoords` 静止占位），动画变换修饰符（如 `graphicsLayer`、`offset`）放在 `contentModifier`（绑定 `contentRootCoords` 内容层）：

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
        // 基础层作用域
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

        // 展开面板作用域（展开中、展开后、收起中保持挂载）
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

## 进阶使用：实时折射玻璃形变转场（`GlassNavTransition` / `GlassMorphOverlay`）

如「[已知的缺陷与局限](#已知的缺陷与局限)」所述，`SharedTransitionOverlay` 基于离屏 `GraphicsLayer` 录制合成，无法在元素跨区移动期间逐帧重新采样沿途动态背景。因此，当你需要实现**玻璃按钮实时折射背景并平滑形变为整页或面板**的效果（类似 `GlassTransformPopup` 的液态玻璃转场，同时还希望叠加伴随 `Modifier.sharedElement` 飞行或接入 `NavDisplay` 手势侧滑返回）时，应采用**共享单一连续进度 `progressProvider: () -> Float` 的分层协作模式**：

1. **外壳实时折射层（`GlassMorphOverlay`）**：在真实组合树中按 `progress` 计算动态轮廓（`GlassShape`）与位置，挂接 `Modifier.glassPanel(backdrop, ...)` 实时折射下层 `LayerBackdrop`，外层保留未裁切的 `GlassShadows.Regular`，内层按进度叠加目标页面底色幕布（仅在过渡期开启，静止期零 shader/backdrop 开销）。
2. **目标内容层（可选集成 `SharedTransitionScopeBox`）**：将目标页面按完整宿主尺寸测量，在宿主坐标系裁切到当前玻璃轮廓并缩放退模糊；若需要伴随共享元素，在 `SharedTransitionScopeBox` 上保持 `outerRestingCoords` 位于未变换的宿主 `(0, 0)` 而 `contentRootCoords` 位于缩放层内部，即可与玻璃外壳共享同一份 `progress` 实现零漂移 1:1 同步飞行。
3. **独立源图标交接层**：将源按钮图标放在与面板平级的独立兄弟层，使无底色裸图标在落定瞬间与底层源按钮原子交接、不随面板淡出。

::: info 为何不直接提供开箱即用的库级包装器
基于**模块卫生**与**长期演进方向**的考虑，Miuix 当前**不计划在 `miuix-sharedTransition` 或 `miuix-nav` 中直接提供 `GlassNavTransition` / `GlassMorphOverlay` 的高层简洁包装器**：

- **模块边界隔离**：`miuix-sharedTransition` 位于依赖图底层（零依赖 `miuix-glass`、`miuix-blur` 与 `miuix-nav`），而 `miuix-glass` 与 `miuix-nav` 也彼此独立；强行内置跨三者的封装会引入跨模块耦合或额外的胶水模块。
- **长期演进保留空间**：液态玻璃的采样机制、转场时间轴与页面级 `LayerBackdrop` 调度仍在持续演进，过早固化为稳定公开 API 会限制底层渲染管线的重构。

如需在项目中使用该模式，请直接参考并按需定制 `example` 模块中的完整参考实现（同时覆盖同页 `SharedTransitionHost` 版与 `NavDisplay` 内嵌/全屏导航版）：

- 核心形变引擎：`example/shared/src/commonMain/kotlin/navigation/GlassMorphOverlay.kt`
- `NavDisplay` 导航适配层：`example/shared/src/commonMain/kotlin/navigation/GlassNavTransition.kt`（`GlassNavTransitionState`、`GlassPageNavTransition`、`Modifier.glassNavBackdropHost`、`Modifier.glassNavTransitionSource`、`GlassNavTransitionContainer`）
- 完整交互示例（第 6 类）：`example/shared/src/commonMain/kotlin/sharedtransition/SharedGlassExpansionPage.kt`
:::

::: tip 避免落地闪烁的两个要点
- **保持源按钮与过渡外壳材质一致**：若锚点按钮为悬浮玻璃胶囊（`floating = true`），请为其背后的独立壁纸/底色层挂接 `LayerBackdrop` 并传入 `GlassIconButton(backdrop = ...)`（避免自采样），使静止态与过渡态使用同一套 `puredThinGlass` shader 而非实色兜底。
- **不要裁切源按钮外阴影**：不要在紧贴按钮的外层容器上使用 `.clip(...)` 截断 `GlassShadows.Regular`，否则落地瞬间阴影会出现突变。
:::

## API 参考

以下公开 API 均位于包 `top.yukonga.miuix.kmp.sharedtransition`。

### 修饰符

#### `Modifier.sharedElement`

| 参数 | 类型 | 默认值 | 说明 |
| :-- | :-- | :-- | :-- |
| `key` | `Any` | 必填 | 跨作用域配对源端与目标端的稳定标识 |
| `shape` | `Shape` | `RectangleShape` | 当前端点的裁切 `Shape`（支持 `RoundedCornerShape`、RTL 下保持物理四角的 `AbsoluteRoundedCornerShape`、`CircleShape`、`RectangleShape` 及单端凸形或星形自定义 `Shape`） |
| `enabled` | `Boolean` | `true` | 为 `false` 时退出配对 |
| `captureLayer` | `Boolean` | `true` | 是否懒录制离屏 `GraphicsLayer`；目标端为占位骨架屏时传 `false`，仅提供落点而不覆盖源端清晰图层 |
| `clipToParentBounds` | `Boolean` | `false` | 设为 `true` 时按最近外层 `sharedBounds` 的实时轮廓裁剪（最多 8 层嵌套） |
| `zIndex` | `Float` | `0f` | 浮层绘制顺序（必须有限，值越大越靠上） |
| `spec` | `SharedElementSpec` | `SharedElementSpec.Default` | 缩放模式、内容交接策略与边界变换 |

#### `Modifier.sharedBounds`

| 参数 | 类型 | 默认值 | 说明 |
| :-- | :-- | :-- | :-- |
| `key` | `Any` | 必填 | 跨作用域配对容器的稳定标识 |
| `containerColor` | `Color` | `Color.Unspecified` | 轮廓内填充的容器底色；始终在双端之间平滑插值（仅单端指定时与透明渐变） |
| `shape` | `Shape` | `RectangleShape` | 当前端点的裁切 `Shape`（支持 `RoundedCornerShape`、RTL 下保持物理四角的 `AbsoluteRoundedCornerShape`、`CircleShape`、`RectangleShape` 及单端凸形或星形自定义 `Shape`） |
| `enabled` | `Boolean` | `true` | 为 `false` 时退出配对 |
| `clipToParentBounds` | `Boolean` | `false` | 按最近外层 `sharedBounds` 实时轮廓裁剪 |
| `zIndex` | `Float` | `0f` | 浮层绘制顺序（必须有限；同值时按 modifier 树嵌套深度升序绘制） |
| `spec` | `SharedBoundsSpec` | `SharedBoundsSpec.Default` | 缩放/重测模式、内容交接策略与边界变换 |

#### 配套修饰符

| 修饰符 | 参数与默认值 | 说明 |
| :-- | :-- | :-- |
| `Modifier.hideDuringSharedFlight` | `key: Any` | 匹配 `key` 正在飞行时在绘制阶段隐藏当前节点 |
| `Modifier.sharedClipBounds` | `clipPadding: PaddingValues = PaddingValues(0.dp)`、`shape: Shape = RectangleShape`、`enabled: Boolean = true` | 为内部所有 `sharedElement` / `sharedBounds` 后代声明视口裁剪区域（嵌套自动求交集） |
| `Modifier.renderInSharedOverlay` | `zIndex: Float = 1f`、`enabled: Boolean = true`、`transition: SharedOverlayPinTransition = SharedOverlayPinTransition.None` | 所属作用域有活跃飞行时临时抬升非共享组件至浮层，同步跟踪变换矩阵与 `entryAlpha`，并支持 1:1 可逆的 `SharedOverlayPinTransition`（`fade` / `slideVertically` / `slideHorizontally` / `scale` / `custom`，通过 `+` 组合） |

### 高层声明式容器 API

| API | 主要参数 / 成员 | 说明 |
| :-- | :-- | :-- |
| `SharedAnimatedContent` | `targetState: S`（或 `state: SharedAnimatedContentState<S>`）、`modifier`、`animationSpec = SharedAnimatedContentDefaults.AnimationSpec`（声明式重载）、`contentAlignment`、`animateSize = true`、`contentFade = SharedAnimatedContentFade.Crossfade`、`isolateHost = false`、`contentKey = { it }`（声明式重载）、`content` | 互斥状态切换容器，自动管理双坐标作用域、同步冻结、尺寸插值、1:1 折返、三态抢断与退出态点击屏蔽；默认复用外层宿主以支持跨层飞行 |
| `rememberSharedAnimatedContentState` / `SharedAnimatedContentState` | `currentState`、`targetState`、`progress`、`isRunning`、`progressFor(state)`、`animateTo(...)`、`seekTo(fraction, targetState)`、`seekBetween(startState, endState, fraction)`、`snapTo(...)` | `SharedAnimatedContent` 的命令式与连续拖拽控制器 |
| `SharedAnimatedContentFade` / `SharedAnimatedContentDefaults` | `Crossfade`、`Sequential`、`Overlap`、`None`；`SharedAnimatedContentDefaults.AnimationSpec` | 控制过渡期间非共享内容的淡出/淡入进度窗口（同步传递至 `entryAlpha`）与默认缓动规格（`tween` `420ms`、`FastOutSlowInEasing`） |
| `SharedOverlayBox` | `expanded: Boolean`（或 `state: SharedOverlayBoxState`）、`overlay`、`modifier`、`onDismissRequest`、`scrimColor = SharedOverlayBoxDefaults.ScrimColor`、`animationSpec = SharedOverlayBoxDefaults.AnimationSpec`（声明式重载）、`overlayAlignment = Alignment.Center`、`overlayFade = false`、`hideLowerWhenSettled = true`、`isolateHost = false`、`content` | 底座常驻 + 原地遮罩浮层展开容器，展开静止期自动保持底座匹配元素隐藏（零离屏层） |
| `rememberSharedOverlayBoxState` / `SharedOverlayBoxState` / `SharedOverlayBoxDefaults` | `isExpanded`、`progress`、`isRunning`、`expand(...)`、`collapse(...)`、`animateTo(...)`、`seekTo(fraction)`、`snapTo(...)`；`ScrimColor`、`AnimationSpec` | `SharedOverlayBox` 的命令式与连续拖拽控制器及默认常量 |

### 宿主与会话 API

| API | 签名 / 成员 | 说明 |
| :-- | :-- | :-- |
| `rememberSharedTransitionHostState` | `@Composable fun rememberSharedTransitionHostState(): SharedTransitionHostState` | 创建宿主控制器并在退出组合时自动释放图层 |
| `SharedTransitionHost` | `modifier: Modifier = Modifier`、`state: SharedTransitionHostState = rememberSharedTransitionHostState()`、`content: @Composable BoxScope.() -> Unit` | 独立共享转场宿主容器，内置按需按压预录与顶层浮层 |
| `SharedTransitionScopeBox` | `scopeKey: Any`、`modifier: Modifier = Modifier`、`contentModifier: Modifier = Modifier`、`entryAlpha: () -> Float = { 1f }`、`contentAlignment: Alignment = Alignment.TopStart`、`content: @Composable BoxScope.() -> Unit` | 在 `SharedTransitionHost`、`Scaffold` 或 `NavDisplay` 中声明具名双坐标静态投影作用域；`modifier` 决定静止占位（`outerRestingCoords`），`contentModifier` 承载动画变换（`contentRootCoords`） |
| `BindSharedTransition` | `active: Boolean`、`sessionId: Any`、`lowerScopeKey: Any`、`upperScopeKey: Any`、`progressProvider: () -> Float`、`allowFrozenFallback: Boolean = true`、`hideLowerWhenSettled: Boolean = false` | 在 `active == true` 期间声明式向最近宿主注册转场会话；`hideLowerWhenSettled = true` 时，上层浮层展开静止期间保持下层匹配源隐藏（零离屏层），避免半透明遮罩下出现双份元素 |
| `SharedTransitionHostState` | `prepareTransition(fromScopeKey, toScopeKey)`、`onScopeRemoved(scopeKey)`、`setActiveTransition(sessionId, lowerScopeKey, upperScopeKey, progressProvider, allowFrozenFallback = true)`、`holdLowerScope(sessionId, lowerScopeKey, upperScopeKey)`、`clearTransition(sessionId)` | 命令式管理会话、静止下层隐藏保持与冻结快照生命周期 |
| `LocalSharedTransitionDebug` | `ProvidableCompositionLocal<Boolean>`（默认 `false`） | 可选诊断开关；开启后在 `SharedTransitionOverlay` 绘制已配对/未配对边框、起止静息落点框、视口裁剪区与 `key` 标签，并在无宿主/无作用域的孤儿节点原位绘制红色警示框 |

### 规格、枚举与工具类型

#### `SharedBoundsTransform`

| 属性 / 预设 | 类型 / 默认值 | 说明 |
| :-- | :-- | :-- |
| `arcBias` | `Float = 0f` | 二次贝塞尔侧向弯弧曲率（`[-1, 1]`） |
| `easing` | `Easing? = null` | 作用于归一化边界进度的独立缓动曲线 |
| `startFraction` / `endFraction` | `Float = 0f` / `1f` | 边界动画生效的归一化区间（`[0, 1]`） |
| `SharedBoundsTransform.Default` / `copy(...)` | 预设 / 方法 | `arcBias = 0f`、全区间 `0f..1f` 无额外缓动；支持 `copy(...)` 派生微调实例 |

#### `SharedElementSpec` 与 `SharedElementScaleMode`

| 属性 / 枚举值 | 类型 / 默认值 | 说明 |
| :-- | :-- | :-- |
| `scaleMode` | `SharedElementScaleMode = Crop` | `Crop`（铺满裁边）、`Fit`（完整居中容纳）或 `Warp`（中心保形径向 UV 变形，将圆角/圆形边缘无缝铺满当前轮廓，不支持 RuntimeShader 时回退为 `Crop`） |
| `contentTransition` | `SharedContentTransition = SharedContentTransition.Crossfade` | 内容交接策略；传入 `SharedContentTransition.Skip` 时跳过目标端（`upper`）录制并全程只飞源层、零 `saveLayer`（仅推荐两端内容完全相同时使用） |
| `boundsTransform` | `SharedBoundsTransform = SharedBoundsTransform.Default` | 轨迹弯弧、缓动与错峰窗口 |
| `SharedElementSpec.Default` / `copy(...)` | 预设 / 方法 | 上述默认配置；支持 `copy(...)` 派生规格（`SharedBoundsSpec` 同） |

#### `SharedBoundsSpec` 与 `SharedBoundsResizeMode`

| 属性 / 预设 | 类型 / 默认值 | 说明 |
| :-- | :-- | :-- |
| `resizeMode` | `SharedBoundsResizeMode = SharedBoundsResizeMode.scaleToBounds()` | `SharedBoundsResizeMode.scaleToBounds(contentScale = ContentScale.FillWidth, alignment = Alignment.Center)`（支持 Compose 全系列 `ContentScale`）、`SharedBoundsResizeMode.WarpToBounds`（圆形/圆角边缘径向 UV 变形，不支持 shader 时回退居中 `Crop`）或 `SharedBoundsResizeMode.RemeasureToBounds` |
| `contentTransition` | `SharedContentTransition = SharedContentTransition.Fade` | 内容交接策略（默认交叠淡变 `0..0.5` / `0.25..1`，传入 `SharedContentTransition.Skip` 会强制回退至 `Fade`，可通过 `SharedContentTransition.fade(...)` 或任意其他策略定制） |
| `boundsTransform` | `SharedBoundsTransform = SharedBoundsTransform.Default` | 轨迹弯弧、缓动与错峰窗口 |
| `SharedBoundsSpec.Default` | 预设 | 交叠 `Fade`（`0..0.5` / `0.25..1`）+ `scaleToBounds()` |
| `SharedBoundsSpec.ContainerTransform` | 预设 | 错开 `fade(0f, 0.35f, 0.35f, 0.85f)` + `scaleToBounds()` |
| `SharedBoundsSpec.Remeasure` | 预设 | `RemeasureToBounds` + 交叠 `Fade` |

#### `SharedContentTransition`、装饰器与作用域接口

- `fun interface SharedContentTransition`：定义 `fun DrawScope.drawContent(scope: SharedContentScope)`、`val clipExternally: Boolean = true`、`val requiresTargetLayer: Boolean = true`（自定义单层过渡可覆写为 `false`，使 `sharedElement` 跳过目标层录制）与 `val compositesAllContent: Boolean = false`（若全部输出均经由 `withCompositeLayer` 绘制，可覆写为 `true`，让外层 `withBlur` / `withRenderEffect` 合并到同一张离屏层）。
- 内置常量与工厂：`Skip`、`Crossfade` / `crossfade(...)`、`Fade` / `fade(...)`、`scaleDissolve(...)`、`dissolve(...)`、`dipThrough(...)`、`flip(...)`、`wipe(...)`、`slide(...)`（见上文 [内容交接策略](#content-transitions)）。
- 内嵌方向/轴向枚举：`SharedContentTransition.FlipAxis`（`Horizontal` / `Vertical`）、`SharedContentTransition.FlipDirection`（`Forward` / `Reverse`）、`SharedContentTransition.RotateDirection`（`Clockwise` / `CounterClockwise`）、`SharedContentTransition.WipeDirection`（`StartToEnd` / `EndToStart` / `TopToBottom` / `BottomToTop` / `CircularReveal`）、`SharedContentTransition.SlideDirection`（`EndToStart` / `StartToEnd` / `BottomToTop` / `TopToBottom`）。
- 装饰器扩展：`SharedContentTransition.withEasing(easing: Easing = LinearEasing, startFraction: Float = 0f, endFraction: Float = 1f)`、`SharedContentTransition.withRotate(direction: RotateDirection = RotateDirection.Clockwise, quarterTurns: Int = 1)`、`SharedContentTransition.withBlur(maxRadius: Dp = 14.dp, directional: Boolean = true)`、`SharedContentTransition.withRenderEffect(effect: DrawScope.(SharedContentScope) -> RenderEffect?)`。
- `SharedContentScope`：提供 `destRect`、`startBounds`、`endBounds`、`silhouettePath`、`progress`、`scaleMode`、`hasSource`、`hasTarget`、`drawSource(alpha, offset, scale)`、`drawTarget(alpha, offset, scale)` 与 `withCompositeLayer(clipToSilhouette = false, outsetPx = 0f, configure, recordContent)`（`outsetPx > 0` 会在 `destRect` 四周对称扩边，避免外溢着色器、发光或旋转几何被离屏层裁切，同时 `recordContent` 与显式 `pivotOffset` 仍沿用 `destRect` 局部坐标系）。
- `SharedCompositeScope`：在局部合成层坐标系内提供 `drawSource(alpha, offset, scale)` 与 `drawTarget(alpha, offset, scale)`。

#### `SharedOverlayPinTransition` 与 `SharedOverlayPinTransform`

- `SharedOverlayPinTransition`：`None`、`fade(hiddenAlpha, startFraction, endFraction, easing)`、`slideVertically(startFraction, endFraction, easing, hiddenOffsetY)`、`slideHorizontally(startFraction, endFraction, easing, hiddenOffsetX)`、`scale(hiddenScale, transformOrigin, startFraction, endFraction, easing)`、`custom(evaluator)`，支持通过 `+` 组合。
- `SharedOverlayPinTransform`：供 `SharedOverlayPinTransition.custom(...)` 返回的逐帧局部变换（`alpha`、`offsetX`、`offsetY`、`scaleX`、`scaleY`、`transformOrigin`）。

### 双端配置合并规则

当源端（下层）与目标端（上层）传入不同配置时，运行时按以下规则合并：

| 配置项 | 合并规则 |
| :-- | :-- |
| `zIndex` | 上层显式非默认（`!= 0f`）时取上层；否则取下层配置 |
| `SharedElementSpec` | 上层显式非默认（`!= SharedElementSpec.Default`）时取上层；否则若下层非默认则取下层 |
| `SharedBoundsSpec` | 上层显式非默认（`!= SharedBoundsSpec.Default`）时取上层；否则若下层非默认则取下层 |
| `containerColor` | 始终在双端之间平滑插值（仅单端指定时与透明平滑过渡） |
| `clipToParentBounds` | 双端逻辑或——任一端为 `true` 即启用 |
| `nestingDepth` | 取 `maxOf(上层, 下层)`；`zIndex` 相等时按嵌套深度升序排列，确保父容器始终绘制在子元素下方 |

### 诊断模式（`LocalSharedTransitionDebug`）

由于 `Modifier.sharedElement` / `Modifier.sharedBounds` 不要求编译期 Receiver Scope，在缺失宿主、跨窗口、key 拼写不一致、坐标投影偏移或被裁剪区过滤时会静默不生效。开发期可在宿主或应用根节点开启诊断模式：

```kotlin
CompositionLocalProvider(LocalSharedTransitionDebug provides true) {
    // 宿主子树（NavDisplay / Scaffold / SharedTransitionHost）
}
```

- **绿色实线（`[PAIRED]` / `[HELD]`）**：当前已配对的飞行或停留元素边框与 `key`。
- **青色虚线（`START` / `END` + 连线）**：双端静息落点框，用于校验双坐标静态投影是否准确。
- **橙色实线 / 琥珀虚线 / 灰色虚线（`[UNPAIRED]` / `[CLIPPED]` / `[OFF]`）**：未配对、被 `sharedClipBounds` 裁出视口或 `enabled = false` 的已注册节点与 `key`。
- **紫色虚线（`CLIP`）**：当前生效的视口裁剪区域。
- **红色虚线 + 左上角方块**：脱离任意共享转场宿主或作用域的孤儿节点（如 `WindowDialog` 或未包裹宿主容器）。

默认值为 `false`，关闭时保持零闲置分配与零绘制开销。

### `@InternalSharedTransitionApi` 边界

标注 `@InternalSharedTransitionApi` 的类型与函数统一收敛在 `top.yukonga.miuix.kmp.sharedtransition.internal.*`（编译错误级 Opt-in），仅供宿主集成方（`miuix-nav`、`miuix-ui` 或自定义宿主容器）使用。其签名不作为稳定应用 API 承诺，业务代码应使用公开修饰符、`SharedAnimatedContent`、`SharedOverlayBox`、`SharedTransitionHost`、`SharedTransitionScopeBox` 与 `BindSharedTransition`。

## 已知的缺陷与局限

1. **无 `LookaheadScope`，周围兄弟节点不会动态重排**：共享容器变形期间不会驱动周边兄弟节点重新布局。`SharedBoundsResizeMode.RemeasureToBounds` 会刻意锁定外层占位尺寸（`restingSize`）以避免兄弟抖动；在首帧静止尺寸尚未稳定或实时录制图层与动画边界偏差大于 `2px` 时，会有 1 帧回退为 `SharedBoundsResizeMode.scaleToBounds(ContentScale.Crop, Alignment.TopStart)`。
2. **离屏 `GraphicsLayer` 录制模型限制**：
   - `scaleToBounds(...)` 对小尺寸录制图层做极端放大时，文字与细线条会偏软；
   - 依赖实时采样动态背景的组件（例如处于移动背景之上的 `miuix-glass`）以及原生平台视图（Video / WebView / Map 等）无法在冻结或离屏录制图层内逐帧刷新。
3. **重叠半透明交叉淡入需逐层 `canvas.saveLayer`**：当图层透明度 `alpha < 0.999f` 时，渲染器通过 `canvas.saveLayer(saveBounds, alphaPaint)` 合成，而不是直接修改 `GraphicsLayer.alpha`（避免触发 RenderThread 竞态），因此半透明重叠期间会产生逐层离屏合成开销。
4. **自定义 `Shape` 形变范围**：标准圆角与矩形 `Shape`（`CircleShape`、`RoundedCornerShape`、`AbsoluteRoundedCornerShape`、`RectangleShape`）以及 `squircleEnabled` 平滑圆角延伸率均在 `[0, 1]` 区间内解析连续插值；单端凸形或星形自定义 `Shape`（如多边形、直线/圆角五角星、`CutCornerShape`）与圆角/矩形之间通过 64 方向支撑包络与可见核凹口填平实现平滑形变。双端均为非圆角自定义 `Shape`、无可见核的复杂凹形或带孔洞的多轮廓路径，降级在 `sizeFraction = 0.5f` 处离散切换。
5. **`NavDisplay` 中 `Replace` / `ReplaceAll` 不触发共享飞行**：`ReplaceAll`（整栈重置）不支持共享元素；`Replace` 因新旧栈顶索引相同且旧页同帧卸载，不会驱动 `animatedTop`。如需在 `Splash -> Home`、步骤页替换或根路由切换等一对一替换场景中使用共享元素，请改用 `SharedAnimatedContent`（或底层 `SharedTransitionHost` + `SharedTransitionScopeBox` + `BindSharedTransition`）。
6. **无法跨越 OS 原生窗口边界**：`WindowDialog`、`WindowBottomSheet` 以及独立系统 `Popup` 窗口运行在独立窗口表面，无法与主窗口共享 `SharedTransitionOverlay`。

## 与 Google Compose `SharedTransitionLayout` 的对照

| 对比维度 | `miuix-sharedTransition` | Google Compose `SharedTransitionLayout` |
| :-- | :-- | :-- |
| **核心驱动原理** | 单一连续进度（`0f..1f`）+ 绘制阶段浮层合成 | `LookaheadScope` + `AnimatedVisibilityScope` / `BoundsTransform` |
| **Lookahead 依赖** | 无 | 强依赖（`SharedTransitionLayout` 内部包裹 `LookaheadScope`） |
| **闲置滚动性能** | 零常驻离屏层、无 lookahead 测量开销、无参与者时完全短路 | `SharedTransitionLayout` 子树内持续存在 lookahead 测量流程 |
| **连续手势 / MultiPop 1:1 可逆性** | 原生 1:1 可逆（拖拽、预测返回、`MultiPush` / `MultiPop`、中途打断） | 需配合 `SeekableTransitionState` 显式编排；多步跳栈通常折叠 |
| **弹窗 / 同页 / 跨嵌套接入** | 原生内置于 `Scaffold` + `OverlayDialog` / `OverlayBottomSheet`、`NavDisplay`（含嵌套）及独立 `SharedTransitionHost` | 需在页面与浮层间共享同一个 `SharedTransitionScope` 并传递 `AnimatedVisibilityScope` |
| **周围兄弟布局重排** | 不支持（`RemeasureToBounds` 锁定外层占位防止兄弟抖动） | 原生支持（通过 `LookaheadScope` 与 `skipToLookaheadSize`） |
| **文字缩放清晰度** | `scaleToBounds(...)` 极端放大偏软；`RemeasureToBounds` 可实时重排保持清晰 | 在动画边界内实时布局与矢量绘制，任意缩放比例均保持清晰 |
| **内容过渡策略** | 内置 9 种 `SharedContentTransition` + `.withBlur()` / `.withRenderEffect()` + 自定义绘制 lambda | 标准 `enter` / `exit` 动画与 `resizeMode`（`ScaleToBounds` / `RemeasureToBounds`） |
| **跨 OS 窗口限制** | 不支持（不含 `WindowDialog` / `WindowBottomSheet`） | 同样无法跨越 Android / Desktop 独立系统窗口 |

### 架构取舍与选型建议

- **优先选择 `miuix-sharedTransition`**：当你基于 Miuix（`NavDisplay`、`OverlayDialog`、`OverlayBottomSheet`、`Scaffold`）构建界面，看重列表闲置滚动的零开销、需要预测返回 / 拖拽抽屉 / 多步连续跳栈的 1:1 可逆手感，或希望直接使用方向溶解、3D 翻牌、动态模糊与自定义 `RenderEffect` 等丰富交接策略时。
- **优先选择 Google Compose `SharedTransitionLayout`**：当界面明确需要周围兄弟组件随共享容器展开/收起实时联动重排（依赖 `LookaheadScope`），或项目本身基于官方 Jetpack Navigation / `AnimatedContent` 体系而非 Miuix 导航与浮层栈时。
