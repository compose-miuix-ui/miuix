# NavigationBar

`NavigationBar` 是 Miuix 中的底部导航栏组件，用于在应用底部创建导航菜单，支持 2 到 5 个导航项，提供不同的显示模式（仅图标、图标和文本、仅选中项显示文本）。

`FloatingNavigationBar` 是一个悬浮样式的底部导航栏组件，同样支持 2 到 5 个导航项，仅显示图标。

这些组件通常与 `Scaffold` 组件结合使用，以便在应用程序的不同页面中保持一致的布局和行为。

<div style="position: relative; height: 300px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=navigationBar" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDefaults
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

### NavigationBar

NavigationBar 组件可用于创建固定在底部的导航菜单：

```kotlin
var selectedIndex by remember { mutableStateOf(0) }
val items = listOf("首页", "我的", "设置")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)

Scaffold(
    bottomBar = {
        NavigationBar {
            items.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
)
```

### FloatingNavigationBar

FloatingNavigationBar 组件可用于创建悬浮在底部的导航菜单：

```kotlin
var selectedIndex by remember { mutableStateOf(0) }
val items = listOf("首页", "我的", "设置")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)

Scaffold(
    bottomBar = {
        FloatingNavigationBar {
            items.forEachIndexed { index, label ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
)
```

### 自定义颜色

两种导航项都支持通过 `style: MiuixStyle` 搭配 `selected`、`pressed` 与 `disabled` 状态块定制外观。例如，将选中项设为主题主色：

```kotlin
val itemStyle = MiuixStyle {
    contentColor(colors.onSurfaceContainer.copy(alpha = NavigationBarDefaults.UnselectedAlpha))
    pressed {
        contentColor(colors.onSurfaceContainer.copy(alpha = NavigationBarDefaults.UnselectedPressedAlpha))
    }
    selected {
        contentColor(colors.primary)
        pressed {
            contentColor(colors.primary.copy(alpha = NavigationBarDefaults.SelectedPressedAlpha))
        }
    }
}

NavigationBar {
    items.forEachIndexed { index, label ->
        NavigationBarItem(
            selected = selectedIndex == index,
            onClick = { selectedIndex = index },
            icon = icons[index],
            label = label,
            style = itemStyle,
        )
    }
}
```

在 `FloatingNavigationBar` 内向 `FloatingNavigationBarItem` 传入同样的 `style = itemStyle`，即可自定义其图标颜色。状态驱动的颜色变化在绘制阶段解析，不会触发重组。

## 组件状态

### 选中状态

`NavigationBarItem` 会自动处理选中项的视觉样式，选中项将显示粗体文本并高亮图标/文本。`FloatingNavigationBarItem` 在选中时高亮图标。

## 属性

### NavigationBar 属性

| 属性名                     | 类型                            | 说明                                                                                               | 默认值                               | 是否必须 |
| -------------------------- | ------------------------------- | -------------------------------------------------------------------------------------------------- | ------------------------------------ | -------- |
| modifier                   | Modifier                        | 应用于导航栏的修饰符                                                                               | Modifier                             | 否       |
| showDivider                | Boolean                         | 是否显示顶部分割线                                                                                 | true                                 | 否       |
| defaultWindowInsetsPadding | Boolean                         | 是否应用窗口嵌入边距及基于屏幕圆角的底部间距，见[处理窗口边距](#处理窗口边距) | true                                 | 否       |
| mode                       | NavigationBarDisplayMode        | 导航项的显示模式                                                                                   | NavigationBarDisplayMode.IconAndText | 否       |
| style                      | MiuixStyle                      | 样式覆盖，合并在 `NavigationBarDefaults.DefaultStyle` 与 `MiuixTheme.styles.navigationBar` 之上    | MiuixStyle                           | 否       |
| content                    | @Composable RowScope.() -> Unit | 导航栏的内容                                                                                       | -                                    | 是       |

### NavigationBarItem 属性

| 属性名   | 类型                      | 说明                                                                                                      | 默认值     | 是否必须 |
| -------- | ------------------------- | --------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| selected | Boolean                   | 是否选中                                                                                                  | -          | 是       |
| onClick  | () -> Unit                | 点击时的回调                                                                                              | -          | 是       |
| icon     | ImageVector               | 图标                                                                                                      | -          | 是       |
| label    | String                    | 文本标签                                                                                                  | -          | 是       |
| modifier | Modifier                  | 应用于导航项的修饰符                                                                                      | Modifier   | 否       |
| enabled  | Boolean                   | 是否启用                                                                                                  | true       | 否       |
| style    | MiuixStyle                | 样式覆盖，合并在 `NavigationBarDefaults.ItemDefaultStyle` 与 `MiuixTheme.styles.navigationBarItem` 之上   | MiuixStyle | 否       |
| badge    | (@Composable () -> Unit)? | 显示在该项图标上的可选徽章，通常是一个 `Badge`                                                            | null       | 否       |

### FloatingNavigationBar 属性

| 属性名                     | 类型                   | 说明                                                                                                                  | 默认值                                                 | 是否必须 |
| -------------------------- | ---------------------- | --------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ | -------- |
| modifier                   | Modifier               | 应用于导航栏的修饰符                                                                                                  | Modifier                                               | 否       |
| horizontalAlignment        | Alignment.Horizontal   | 导航栏在其父容器中的水平对齐方式                                                                                      | CenterHorizontally                                     | 否       |
| horizontalOutSidePadding   | Dp                     | 导航栏外部的水平内边距                                                                                                | FloatingNavigationBarDefaults.HorizontalOutSidePadding | 否       |
| showDivider                | Boolean                | 是否显示导航栏周围的分割线边框                                                                                        | false                                                  | 否       |
| defaultWindowInsetsPadding | Boolean                | 是否应用窗口嵌入边距及基于屏幕圆角的底部间距，见[处理窗口边距](#处理窗口边距) | true                                                   | 否       |
| style                      | MiuixStyle             | 样式覆盖，合并在 `FloatingNavigationBarDefaults.DefaultStyle` 与 `MiuixTheme.styles.floatingNavigationBar` 之上       | MiuixStyle                                             | 否       |
| content                    | @Composable () -> Unit | 导航栏的内容                                                                                                          | -                                                      | 是       |

### FloatingNavigationBarItem 属性

| 属性名   | 类型                      | 说明                                                                                                      | 默认值     | 是否必须 |
| -------- | ------------------------- | --------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| selected | Boolean                   | 是否选中                                                                                                  | -          | 是       |
| onClick  | () -> Unit                | 点击时的回调                                                                                              | -          | 是       |
| icon     | ImageVector               | 图标                                                                                                      | -          | 是       |
| label    | String                    | 文本标签                                                                                                  | -          | 是       |
| modifier | Modifier                  | 应用于导航项的修饰符                                                                                      | Modifier   | 否       |
| enabled  | Boolean                   | 是否启用                                                                                                  | true       | 否       |
| style    | MiuixStyle                | 样式覆盖，合并在 `NavigationBarDefaults.ItemDefaultStyle` 与 `MiuixTheme.styles.navigationBarItem` 之上   | MiuixStyle | 否       |
| badge    | (@Composable () -> Unit)? | 显示在该项图标上的可选徽章，通常是一个 `Badge`                                                            | null       | 否       |

::: tip 样式系统
`NavigationBar`（`MiuixTheme.styles.navigationBar`）、`FloatingNavigationBar`（`MiuixTheme.styles.floatingNavigationBar`）与两种导航项（`MiuixTheme.styles.navigationBarItem`）均已接入统一的[样式系统](/zh_CN/guide/styles)。旧版 `color`、`cornerRadius`、`shadowElevation` 与 `colors` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### NavigationBarDefaults 对象

`NavigationBarDefaults` 对象提供了 `NavigationBar`、`NavigationBarItem` 与 `FloatingNavigationBarItem` 的默认尺寸和内置样式。

#### 常量

| 常量名                 | 类型       | 说明                                                                          | 默认值                                   |
| ---------------------- | ---------- | ----------------------------------------------------------------------------- | ---------------------------------------- |
| ItemHeight             | Dp         | 导航项的基准高度                                                              | 56.dp                                    |
| IconSize               | Dp         | 图标尺寸                                                                      | 26.dp                                    |
| LabelFontSize          | TextUnit   | 标签字号                                                                      | 12.sp                                    |
| IconTopPadding         | Dp         | 图标顶部内边距                                                                | 8.dp                                     |
| BottomPadding          | Dp         | 导航项高度最多可缩减的量                                                      | 8.dp                                     |
| SelectedPressedAlpha   | Float      | 选中项按压时的透明度                                                          | 0.5f                                     |
| UnselectedPressedAlpha | Float      | 未选中项按压时的透明度                                                        | 0.6f                                     |
| UnselectedAlpha        | Float      | 未选中项的透明度                                                              | 0.4f                                     |
| DefaultStyle           | MiuixStyle | `NavigationBar` 内置默认样式（`background(colors.surface)`）                  | `NavigationBarDefaults.DefaultStyle`     |
| ItemDefaultStyle       | MiuixStyle | `NavigationBarItem` 与 `FloatingNavigationBarItem` 的内置默认样式             | `NavigationBarDefaults.ItemDefaultStyle` |

#### navigationBarItemColors()（已废弃）

*（已废弃）* 请改用 `MiuixStyle` 搭配 `NavigationBarItem(style = ...)` / `FloatingNavigationBarItem(style = ...)`。`NavigationBarItemColors` 同样已标记为 `@Deprecated`。

| 参数                   | 类型  | 说明                 | 默认值                                    |
| ---------------------- | ----- | -------------------- | ----------------------------------------- |
| unselectedContentColor | Color | 未选中内容的基础颜色 | MiuixTheme.colorScheme.onSurfaceContainer |
| selectedContentColor   | Color | 选中内容的基础颜色   | MiuixTheme.colorScheme.onSurfaceContainer |

### FloatingNavigationBarDefaults 对象

`FloatingNavigationBarDefaults` 对象提供了 `FloatingNavigationBar` 与 `FloatingNavigationBarItem` 的默认尺寸和内置样式。

#### 常量

| 常量名                   | 类型       | 说明                                                                                 | 默认值                                       |
| ------------------------ | ---------- | ------------------------------------------------------------------------------------ | -------------------------------------------- |
| HorizontalOutSidePadding | Dp         | 外部水平内边距                                                                       | 36.dp                                        |
| ShadowElevation          | Dp         | 阴影高度                                                                             | 1.dp                                         |
| HorizontalPadding        | Dp         | 内部水平内边距                                                                       | 12.dp                                        |
| ItemSpacing              | Dp         | 项目间距                                                                             | 12.dp                                        |
| IconSize                 | Dp         | 图标尺寸                                                                             | 28.dp                                        |
| IconPadding              | Dp         | 图标周围的内边距                                                                     | 10.dp                                        |
| UnselectedAlpha          | Float      | 未选中项的透明度                                                                     | 0.4f                                         |
| MinHeight                | Dp         | 悬浮导航栏的默认最小高度                                                             | 52.dp                                        |
| DefaultStyle             | MiuixStyle | 内置默认样式（`background`、`cornerRadius`、`clip`、`minHeight`、`contentPadding`、`dropShadow`） | `FloatingNavigationBarDefaults.DefaultStyle` |

### NavigationBarDisplayMode 枚举

| 值                    | 说明                   |
| --------------------- | ---------------------- |
| IconAndText           | 显示图标和文本         |
| IconOnly              | 仅显示图标             |
| IconWithSelectedLabel | 始终显示图标，仅选中时显示文本 |

## 进阶用法

### NavigationBar

#### 自定义颜色

```kotlin
NavigationBar(
    style = MiuixStyle {
        background(Color.Red.copy(alpha = 0.3f))
    },
) {
    // ... items ...
}
```

#### 无分割线

```kotlin
NavigationBar(
    showDivider = false
) {
    // ... items ...
}
```

#### 处理窗口边距

`defaultWindowInsetsPadding = true`（默认）时，底栏底部间距取系统底部嵌入边距（导航栏、显示挖孔或标题栏）与基于屏幕圆角半径 `R` 的最小间距中的较大值：

| 组件                  | 最小底部间距                         | `R` 未知或为 0     |
| --------------------- | ------------------------------------ | ------------------ |
| NavigationBar         | `min(R × 0.25, 21.dp)`               | 无，贴底显示       |
| FloatingNavigationBar | `(R × 0.38).coerceIn(12.dp, 28.dp)`  | 21.dp              |

Android 会读取屏幕圆角半径。圆角半径未知或为 0 时，`NavigationBar` 不增加最小间距，`FloatingNavigationBar` 使用 21.dp。`NavigationBar` 会在标签下保留至少 `IconTopPadding` 的空间，并在底部嵌入边距超过 21.dp 时将导航项最多缩减 `BottomPadding`。

设置 `defaultWindowInsetsPadding = false` 可自行处理窗口边距，此时以上规则均不生效：

```kotlin
NavigationBar(
    defaultWindowInsetsPadding = false // 自行处理窗口嵌入边距
) {
    // ... items ...
}
```

### FloatingNavigationBar

#### 自定义颜色和圆角

```kotlin
FloatingNavigationBar(
    style = MiuixStyle {
        background(colors.primaryContainer)
        cornerRadius(28.dp)
    },
) {
    // ... items ...
}
```

#### 自定义对齐和边距

```kotlin
FloatingNavigationBar(
    horizontalAlignment = Alignment.Start, // 左对齐
    horizontalOutSidePadding = 16.dp // 设置外部边距
) {
    // ... items ...
}
```

### 结合页面切换使用（使用脚手架）

#### 使用 NavigationBar

```kotlin
val pages = listOf("首页", "我的", "设置")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)
var selectedIndex by remember { mutableStateOf(0) }

Scaffold(
    bottomBar = {
        NavigationBar {
            pages.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
) { paddingValues ->
    // 内容区域需要考虑 padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "当前页面：${pages[selectedIndex]}",
            style = MiuixTheme.textStyles.title1
        )
    }
}
```

#### 使用 FloatingNavigationBar

```kotlin
val pages = listOf("首页", "我的", "设置")
val icons = listOf(MiuixIcons.VerticalSplit, MiuixIcons.Contacts, MiuixIcons.Settings)
var selectedIndex by remember { mutableStateOf(0) }

Scaffold(
    bottomBar = {
        FloatingNavigationBar {
            pages.forEachIndexed { index, label ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = icons[index],
                    label = label
                )
            }
        }
    }
) { paddingValues ->
    // 内容区域需要考虑 padding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "当前页面：${pages[selectedIndex]}",
            style = MiuixTheme.textStyles.title1
        )
    }
}
```
