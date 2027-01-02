---
title: GlassIconDropdownMenu
---

# GlassIconDropdownMenu

`GlassIconDropdownMenu` 从已有的 `GlassIconButton` 锚点变换展开，并自动管理最多两级菜单。它保留玻璃材质、一级菜单缩小和遮罩、二级菜单展开以及返回按钮形态的动画。

<div style="position: relative; height: 280px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../compose/index.html?id=glassIconDropdownMenu" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 导入

```kotlin
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
```

## 基本用法

将菜单放在与按钮相同的页面根 `Box` 中，位于其他内容之后。`backdrop` 只录制菜单背后的页面；排除两级菜单自身。关闭时保持组件在组合中，直到退出动画结束。系统返回需要 `LocalNavigationEventDispatcherOwner`。

```kotlin
val anchor = rememberGlassPopupAnchor()
var show by remember { mutableStateOf(false) }
val entry = DropdownEntry(
    items = listOf(
        DropdownItem(text = "Favorites"),
        DropdownItem(
            text = "Sort by",
            children = listOf(DropdownItem(text = "Name"), DropdownItem(text = "Newest")),
        ),
    ),
)

Box(Modifier.fillMaxSize()) {
    // 使用 backdrop 录制页面，排除菜单浮层。
    GlassIconButton(
        onClick = { show = true },
        modifier = Modifier.glassPopupAnchor(anchor, cornerRadius = 24.dp, floating = true),
        backdrop = backdrop,
    ) {
        Text("⋯", Modifier.glassPopupAnchorContent(anchor))
    }
    GlassIconDropdownMenu(
        show = show,
        onDismissRequest = { show = false },
        anchor = anchor,
        anchorContent = { Text("⋯") },
        entry = entry,
        backdrop = backdrop,
        dismissAllOnBackOrOutside = true,
    )
}
```

## 属性

| 属性名 | 类型 | 说明 | 默认值 | 必填 |
| --- | --- | --- | --- | --- |
| show | Boolean | 菜单是否打开 | - | 是 |
| onDismissRequest | () -> Unit | 请求关闭整个菜单；调用方应更新 show | - | 是 |
| anchor | GlassPopupAnchor | 按钮与菜单共用的锚点 | - | 是 |
| anchorContent | @Composable () -> Unit | 变换过程中复制的按钮内容 | - | 是 |
| entry / entries | DropdownEntry / List&lt;DropdownEntry&gt; | 单组或分组菜单项；children 非空时打开二级菜单 | - | 是 |
| backdrop | Backdrop? | 页面背景采样；null 回退到按钮背景，再回退到不透明材质 | - | 是 |
| modifier | Modifier | 应用到一级面板的修饰符 | Modifier | 否 |
| secondaryBackdrop | Backdrop? | 与一级菜单录制层组合的二级菜单背景；不包含二级自身 | backdrop | 否 |
| sizing | GlassPopupSizing | 面板尺寸和安全边距 | GlassPopupSizing() | 否 |
| horizontalAlignment | Alignment.Horizontal | 相对按钮的水平对齐方式 | Alignment.End | 否 |
| visuals | GlassPopupVisuals | 展开后的玻璃外观 | GlassPopupDefaults.visuals() | 否 |
| collapseOnSelection | Boolean | 选中末级菜单项后关闭整个菜单 | true（entry）；entries.size &lt;= 1（entries） | 否 |
| dismissAllOnBackOrOutside | Boolean | 系统返回或点击两级菜单之外时关闭整个菜单；false 先收起二级 | false | 否 |

## 关闭策略

默认 `dismissAllOnBackOrOutside = false` 保持逐级关闭：二级展开时，点击两级菜单之外或系统返回先收起二级，再次操作关闭一级。设置为 `true` 时，两种操作均一次关闭整个菜单。

两种策略下，点击二级菜单标题或被遮罩的一级菜单都只收起二级，不触发一级菜单项。`collapseOnSelection` 独立控制末级选项的选择行为。

预测性返回按所选策略预览二级收起或整组关闭。取消手势会恢复展开的两级菜单。菜单打开期间参数更新立即生效。

关闭整个菜单时，二级面板立即退出，一级菜单保留原有按钮形变和玻璃材质动画。仅收回二级时，仍播放原有收回动画。

底层手动管理接口见 [GlassTransformPopup](./glasstransformpopup) 和 [GlassSecondaryPopup](./glasssecondarypopup)。
