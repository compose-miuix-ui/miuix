# IconButton

`IconButton` 是 Miuix 中的图标按钮组件，用于提供辅助操作的交互点。它们通常用于需要紧凑按钮的场景，如工具栏或图片列表中。

<div style="position: relative; height: 160px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=iconButton" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

IconButton 组件可以用于触发操作或事件：

```kotlin
IconButton(
    onClick = { /* 处理点击事件 */ }
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites"
    )
}
```

## 组件状态

### 禁用状态

```kotlin
IconButton(
    onClick = { /* 处理点击事件 */ },
    enabled = false
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites"
    )
}
```

### 按下状态

IconButton 支持通过 `holdDownState` 参数控制按下状态，通常用于显示弹出对话框时的视觉反馈：

```kotlin
var showDialog by remember { mutableStateOf(false) }

Scaffold {
    IconButton(
        onClick = { showDialog = true },
        holdDownState = showDialog
    ) {
        Icon(
            imageVector = MiuixIcons.Favorites,
            contentDescription = "Favorites"
        )
    }
    // 在其他地方定义对话框
    OverlayDialog(
        title = "对话框",
        show = showDialog,
        onDismissRequest = { showDialog = false } // 关闭对话框
    ) {
        // 对话框内容
    }
}
```

## 属性

### IconButton 属性

| 属性名            | 类型                      | 说明                                                                                     | 默认值                  | 是否必须 |
| ----------------- | ------------------------- | ---------------------------------------------------------------------------------------- | ----------------------- | -------- |
| onClick           | () -> Unit                | 点击按钮时触发的回调                                                                     | -                       | 是       |
| modifier          | Modifier                  | 应用于按钮的修饰符                                                                       | Modifier                | 否       |
| enabled           | Boolean                   | 按钮是否可点击                                                                           | true                    | 否       |
| holdDownState     | Boolean                   | 是否处于按下状态                                                                         | false                   | 否       |
| style             | MiuixStyle                | 样式覆盖，合并在 `IconButtonDefaults.DefaultStyle` 与 `MiuixTheme.styles.iconButton` 之上 | MiuixStyle              | 否       |
| interactionSource | MutableInteractionSource? | 可选的外部提升交互源                                                                     | null                    | 否       |
| indication        | Indication?               | 交互时显示的反馈效果                                                                     | LocalIndication.current | 否       |
| content           | @Composable () -> Unit    | 按钮内容，通常是 `Icon`                                                                  | -                       | 是       |

::: tip 样式系统
`IconButton` 已接入统一的[样式系统](/zh_CN/guide/styles)（主题插槽：`MiuixTheme.styles.iconButton`），可通过 `style = MiuixStyle { ... }` 定制背景、内容颜色、最小尺寸、圆角、内边距以及交互态（`pressed`、`hovered`、`focused`、`disabled`、`holdDown`）。旧版 `backgroundColor`、`cornerRadius`、`minHeight` 与 `minWidth` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### IconButtonDefaults 对象

`IconButtonDefaults` 对象提供了图标按钮组件的默认尺寸与内置样式。

#### 常量

| 常量名       | 类型       | 说明                                             | 默认值                            |
| ------------ | ---------- | ------------------------------------------------ | --------------------------------- |
| MinWidth     | Dp         | 按钮默认最小宽度                                 | 40.dp                             |
| MinHeight    | Dp         | 按钮默认最小高度                                 | 40.dp                             |
| CornerRadius | Dp         | 按钮默认圆角半径                                 | 40.dp                             |
| DefaultStyle | MiuixStyle | 内置默认样式（40.dp 圆形透明容器并开启裁切）     | `IconButtonDefaults.DefaultStyle` |

## 进阶用法

### 自定义背景颜色

```kotlin
IconButton(
    onClick = { /* 处理点击事件 */ },
    style = MiuixStyle {
        background(Color.LightGray.copy(alpha = 0.3f))
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### 自定义大小和圆角

```kotlin
IconButton(
    onClick = { /* 处理点击事件 */ },
    style = MiuixStyle {
        minSize(width = 48.dp, height = 48.dp)
        cornerRadius(12.dp)
    },
) {
    Icon(
        imageVector = MiuixIcons.Favorites,
        contentDescription = "Favorites",
    )
}
```

### 结合其他组件使用

```kotlin
Surface {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { /* 处理点击事件 */ }
        ) {
            Icon(
                imageVector = MiuixIcons.Add,
                tint = MiuixTheme.colorScheme.onBackground,
                contentDescription = "添加"
            )
        }
        Text("添加新项目")
    }
}
```

### 动态图标按钮

```kotlin
var isLiked by remember { mutableStateOf(false) }

IconButton(
    onClick = { isLiked = !isLiked }
) {
    Icon(
        imageVector = if (isLiked) MiuixIcons.FavoritesFill else MiuixIcons.Favorites,
        contentDescription = if (isLiked) "喜欢" else "不喜欢",
        tint = if (isLiked) Color.Red else MiuixTheme.colorScheme.onBackground
    )
}
```

