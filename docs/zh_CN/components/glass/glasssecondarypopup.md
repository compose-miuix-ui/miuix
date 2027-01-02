---
title: GlassSecondaryPopup
---

# GlassSecondaryPopup

`GlassSecondaryPopup` 是以一级菜单中的菜单行为锚点的玻璃二级菜单。

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=glassSecondaryPopup" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

::: warning 背景采样
使用背景采样时，`backdrop` 应记录组件后方的不透明内容，不能包含使用该采样的玻璃表面。配置方式见[玻璃表面](/zh_CN/guide/glass#background-sampling)。
:::

## 引入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
```

## 基本用法

- 将两级弹窗放在整页 Box 中，避免父级裁剪；锚点按窗口坐标比较。
- 按需提供系统栏和输入法内边距；返回处理需要 `LocalNavigationEventDispatcherOwner`。
- 用 `show` 控制显隐，不要用 `if (show)` 包裹调用。

第一个 backdrop 记录页面。第二个 backdrop 记录页面与一级菜单，二级菜单放在该采样层之外：

```kotlin
val anchor = rememberGlassPopupAnchor()
val secondaryBackdrop = rememberLayerBackdrop()
val density = LocalDensity.current
var show by remember { mutableStateOf(false) }
var secondary by remember { mutableStateOf(false) }
var stacked by remember { mutableStateOf(false) }
var rowBounds by remember { mutableStateOf(Rect.Zero) }
var frozenBounds by remember { mutableStateOf(Rect.Zero) }
var primaryWidth by remember { mutableStateOf(GlassPopupDefaults.MinWidth) }

Box(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize().layerBackdrop(secondaryBackdrop)) {
        Box(Modifier.fillMaxSize().background(MiuixTheme.colorScheme.background)) {
            GlassIconButton(
                onClick = { show = true },
                backdrop = backdrop,
                modifier = Modifier.glassPopupAnchor(anchor, cornerRadius = 20.dp),
            ) {
                Text("⋯", modifier = Modifier.glassPopupAnchorContent(anchor))
            }
        }
        GlassTransformPopup(
            show = show,
            onDismissRequest = { show = false },
            anchor = anchor,
            backdrop = backdrop,
            anchorContent = { Text("⋯") },
            stacked = stacked,
            onMeasured = { primaryWidth = with(density) { it.width.toDp() } },
        ) {
            GlassPopupItem(
                text = "排序方式",
                showArrow = true,
                arrowRotation = { if (stacked) 90f * (1f - anchor.secondaryBackProgress) else 0f },
                modifier = Modifier.onGloballyPositioned {
                    if (!stacked) rowBounds = it.boundsInWindow()
                },
                onClick = {
                    frozenBounds = rowBounds
                    stacked = true
                    secondary = true
                },
            )
        }
    }
    GlassSecondaryPopup(
        show = secondary,
        onDismissRequest = { secondary = false },
        anchorBounds = frozenBounds,
        backdrop = secondaryBackdrop,
        materialAnchor = anchor,
        sizing = GlassPopupSizing(minWidth = primaryWidth),
        onDismissFinished = { stacked = false },
    ) {
        GlassPopupItem(text = "返回", onClick = { secondary = false })
        GlassPopupItem(text = "名称", onClick = { secondary = false })
        GlassPopupItem(text = "日期", onClick = { secondary = false })
    }
}
```

## 属性

### GlassSecondaryPopup 属性

| 属性名 | 类型 | 说明 | 默认值 | 是否必须 |
| --- | --- | --- | --- | --- |
| show | Boolean | 二级菜单是否打开；收起期间仍须保留调用 | - | 是 |
| onDismissRequest | () -> Unit | 外部点击或返回时调用，回到一级菜单 | - | 是 |
| anchorBounds | Rect | 冻结的触发行静止范围（窗口坐标） | - | 是 |
| backdrop | Backdrop? | 包含页面和一级菜单但排除本菜单的场景；null 先尝试 materialAnchor 的按钮 backdrop，仍不存在时使用解析后外观的 containerColor | - | 是 |
| modifier | Modifier | 作用于面板的修饰符 | Modifier | 否 |
| materialAnchor | GlassPopupAnchor? | 共享一级锚点的展开外观与返回进度 | null | 否 |
| sizing | GlassPopupSizing | 面板限制；minWidth 应设置为一级面板宽度 | GlassPopupSizing() | 否 |
| visuals | GlassPopupVisuals | 仅在 materialAnchor 未发布展开弹窗外观时使用；已发布外观即使 material = null 也优先 | GlassPopupDefaults.visuals() | 否 |
| cornerRadius | Dp | 变换期间的面板圆角 | GlassPopupDefaults.CornerRadius（24.dp） | 否 |
| contentPadding | PaddingValues | 菜单行周围的内边距 | PaddingValues(vertical = GlassPopupDefaults.ContentPaddingVertical) | 否 |
| onDismissFinished | (() -> Unit)? | 打开后收起动画完成时调用；初始关闭状态不调用 | null | 否 |
| content | @Composable ColumnScope.() -> Unit | 请求收起的标题行及后续选项 | - | 是 |

### 默认值

尺寸和外观选项见 [GlassPopup 共享默认值](./glasspopup#shared-defaults)。

## 进阶用法

使用 [`GlassIconDropdownMenu`](./glassicondropdownmenu) 可自动管理选项。传入 `entries` 可显示由分隔线隔开的分组选项，传入 `entry` 可使用单个 `DropdownEntry`。菜单行会渲染 `DropdownItem` 的图标和摘要，`children` 非空的选项会打开子菜单。设置 `collapseOnSelection = true` 可在选中选项后关闭两级菜单，设为 `false` 则保持子菜单打开。

### 叠层与关闭

在设置 `stacked = true` 前冻结触发行。使用 `onMeasured` 测量一级宽度，并将它传给 `minWidth`。在 `onDismissFinished` 前保持一级菜单 stacked：

```kotlin
GlassSecondaryPopup(
    show = secondary,
    onDismissRequest = { secondary = false },
    anchorBounds = frozenBounds,
    backdrop = secondaryBackdrop,
    materialAnchor = anchor,
    sizing = GlassPopupSizing(minWidth = primaryWidth),
    onDismissFinished = { stacked = false },
) {
    GlassPopupItem(text = "返回", onClick = { secondary = false })
}
```

需显式传入二级背景采样源；`materialAnchor` 共享一级菜单的外观，不继承其场景采样。

在 `GlassIconDropdownMenu` 上设置 `dismissAllOnBackOrOutside = true`，可在系统返回或点击两级菜单之外时关闭整个菜单。默认值 `false` 先收起二级菜单。点击二级菜单标题或被遮罩的一级菜单仍只收起二级菜单。预测性返回遵循所选策略，取消手势后恢复两级菜单。
