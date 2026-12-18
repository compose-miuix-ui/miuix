# BasicComponent

`BasicComponent` 是 Miuix 中的基础标准组件。提供了标题、摘要以及左右两侧的可自定义内容区域，常用于构建列表项、设置项等界面元素。

本项目以此为基础提供了一些扩展组件，方便开发者快速构建符合设计规范的 UI 组件，详见[扩展组件](../#扩展组件)的使用。

<div style="position: relative; height: 350px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=basicComponent" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

BasicComponent 组件可以用于展示标题和摘要信息：

```kotlin
BasicComponent(
    title = "设置项标题",
    summary = "这里是设置项的描述文本"
)
```

## 组件变体

### 可点击组件

```kotlin
BasicComponent(
    title = "Wi-Fi",
    summary = "已连接到 MIUI-WiFi",
    onClick = { /* 处理点击事件 */ }
)
```

### 带左侧图标的组件

```kotlin
BasicComponent(
    title = "昵称",
    summary = "一段简介",
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Contacts,
            contentDescription = "头像图标",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    onClick = { /* 处理点击事件 */ }
)
```

### 带右侧操作的组件

```kotlin
var isFlightMode by remember { mutableStateOf(false) }

BasicComponent(
    title = "飞行模式",
    endActions = {
        Switch(
            checked = isFlightMode,
            onCheckedChange = { isFlightMode = it }
        )
    }
)
```

### 自定义内容变体

除了带标题和摘要的形式外，BasicComponent 还提供了一个接收自定义内容的重载。当你希望完全掌控组件内部布局，但仍复用容器与交互效果时，可以使用该形式：

```kotlin
BasicComponent(
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Contacts,
            contentDescription = "头像图标",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    endActions = {
        Text("详情")
    }
) {
    Text(
        text = "自定义标题",
        style = MiuixTheme.textStyles.headline1
    )
    Text(
        text = "自定义内容说明",
        style = MiuixTheme.textStyles.body2
    )
}
```

## 组件状态

### 禁用状态

```kotlin
BasicComponent(
    title = "移动网络",
    summary = "SIM卡未插入",
    enabled = false
)
```

## 属性

### BasicComponent 属性（标题和摘要变体）

| 属性名            | 类型                               | 说明                                                                                                 | 默认值     | 是否必须 |
| ----------------- | ---------------------------------- | ---------------------------------------------------------------------------------------------------- | ---------- | -------- |
| modifier          | Modifier                           | 应用于组件的修饰符                                                                                   | Modifier   | 否       |
| title             | String?                            | 组件标题                                                                                             | null       | 否       |
| summary           | String?                            | 组件摘要                                                                                             | null       | 否       |
| startAction       | @Composable (() -> Unit)?          | 组件左侧的可组合内容                                                                                 | null       | 否       |
| endActions        | @Composable (RowScope.() -> Unit)? | 组件右侧的可组合内容                                                                                 | null       | 否       |
| bottomAction      | @Composable (() -> Unit)?          | 组件底部的可组合内容                                                                                 | null       | 否       |
| onClick           | (() -> Unit)?                      | 点击组件时触发的回调                                                                                 | null       | 否       |
| onClickLabel      | String?                            | 无障碍点击操作描述                                                                                   | null       | 否       |
| role              | Role?                              | 无障碍语义角色                                                                                       | null       | 否       |
| holdDownState     | Boolean                            | 显示按下反馈，无需 `onClick`                                                                         | false      | 否       |
| enabled           | Boolean                            | 组件是否可用                                                                                         | true       | 否       |
| style             | MiuixStyle                         | 样式覆盖，合并在 `BasicComponentDefaults.DefaultStyle` 与 `MiuixTheme.styles.basicComponent` 之上    | MiuixStyle | 否       |
| interactionSource | MutableInteractionSource?          | 组件的交互源                                                                                         | null       | 否       |

### BasicComponent 属性（自定义内容变体）

| 属性名            | 类型                               | 说明                                                                                                 | 默认值     | 是否必须 |
| ----------------- | ---------------------------------- | ---------------------------------------------------------------------------------------------------- | ---------- | -------- |
| modifier          | Modifier                           | 应用于组件的修饰符                                                                                   | Modifier   | 否       |
| startAction       | @Composable (() -> Unit)?          | 组件左侧的可组合内容                                                                                 | null       | 否       |
| endActions        | @Composable (RowScope.() -> Unit)? | 组件右侧的可组合内容                                                                                 | null       | 否       |
| bottomAction      | @Composable (() -> Unit)?          | 组件底部的可组合内容                                                                                 | null       | 否       |
| onClick           | (() -> Unit)?                      | 点击组件时触发的回调                                                                                 | null       | 否       |
| onClickLabel      | String?                            | 无障碍点击操作描述                                                                                   | null       | 否       |
| role              | Role?                              | 无障碍语义角色                                                                                       | null       | 否       |
| holdDownState     | Boolean                            | 显示按下反馈，无需 `onClick`                                                                         | false      | 否       |
| enabled           | Boolean                            | 组件是否可用                                                                                         | true       | 否       |
| style             | MiuixStyle                         | 样式覆盖，合并在 `BasicComponentDefaults.DefaultStyle` 与 `MiuixTheme.styles.basicComponent` 之上    | MiuixStyle | 否       |
| interactionSource | MutableInteractionSource?          | 组件的交互源                                                                                         | null       | 否       |
| content           | @Composable ColumnScope.() -> Unit | 组件内部的可组合内容                                                                                 | -          | 是       |

::: tip 样式系统
`BasicComponent` 已接入统一的[样式系统](/zh_CN/guide/styles)（主题插槽：`MiuixTheme.styles.basicComponent`）。根作用域用于设置内边距（`contentPadding`）、最小高度（`minHeight`）、背景/边框与交互态（`pressed`、`hovered`、`focused`、`disabled`、`holdDown`）；标题与摘要文本分别通过 `part(BasicComponentDefaults.TitlePart)` 与 `part(BasicComponentDefaults.SummaryPart)` 定制。旧版 `titleColor`、`summaryColor` 与 `insideMargin` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### BasicComponentDefaults 对象

`BasicComponentDefaults` 对象提供了 `BasicComponent` 的默认尺寸、子部位键和内置样式。

#### BasicComponentDefaults 常量

| 常量名       | 类型              | 说明                                                | 默认值                                       |
| ------------ | ----------------- | --------------------------------------------------- | -------------------------------------------- |
| TitlePart    | MiuixStylePartKey | 标题文本子部位键                                    | `MiuixStylePartKey("BasicComponent.Title")`  |
| SummaryPart  | MiuixStylePartKey | 摘要文本子部位键                                    | `MiuixStylePartKey("BasicComponent.Summary")` |
| InsideMargin | PaddingValues     | 组件默认内部边距                                    | `PaddingValues(16.dp)`                       |
| MinHeight    | Dp                | 组件默认最小高度                                    | `56.dp`                                      |
| DefaultStyle | MiuixStyle        | 内置默认样式（最小高度、内边距及标题/摘要子部位）   | `BasicComponentDefaults.DefaultStyle`        |

#### BasicComponentDefaults 方法

| 方法名         | 类型                 | 说明                                                                         |
| -------------- | -------------------- | ---------------------------------------------------------------------------- |
| titleColor()   | BasicComponentColors | *（已废弃）* 创建标题颜色配置，请改用 `BasicComponentDefaults.TitlePart`     |
| summaryColor() | BasicComponentColors | *（已废弃）* 创建摘要颜色配置，请改用 `BasicComponentDefaults.SummaryPart`   |

### BasicComponentColors 类（已废弃）

*（已废弃）* 请改用 `MiuixStyle` 搭配 `BasicComponentDefaults.TitlePart` 与 `BasicComponentDefaults.SummaryPart`。

| 属性名        | 类型  | 说明           |
| ------------- | ----- | -------------- |
| color         | Color | 正常状态的颜色 |
| disabledColor | Color | 禁用状态的颜色 |

## 进阶用法

### 复杂布局组件

```kotlin
BasicComponent(
    title = "音量",
    summary = "媒体音量：70%",
    startAction = {
        Icon(
            modifier = Modifier.padding(end = 16.dp),
            imageVector = MiuixIcons.Play,
            contentDescription = "音量图标",
            tint = MiuixTheme.colorScheme.onBackground
        )
    },
    endActions = {
        IconButton(onClick = { /* 减小音量 */ }) {
            Icon(
                imageVector = MiuixIcons.Remove,
                contentDescription = "减小音量",
                tint = MiuixTheme.colorScheme.onBackground
            )
        }
        Text("70%")
        IconButton(onClick = { /* 增大音量 */ }) {
            Icon(
                imageVector = MiuixIcons.Add,
                contentDescription = "增大音量",
                tint = MiuixTheme.colorScheme.onBackground
            )
        }
    }
)
```

### 自定义样式组件

```kotlin
BasicComponent(
    title = "自定义组件",
    summary = "使用自定义颜色",
    style = MiuixStyle {
        contentPadding(horizontal = 24.dp, vertical = 12.dp)
        part(BasicComponentDefaults.TitlePart) {
            contentColor(Color.Blue)
            disabled {
                contentColor(Color.Gray)
            }
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(Color.DarkGray)
            disabled {
                contentColor(Color.LightGray)
            }
        }
    },
    onClick = { /* 处理选项点击 */ },
)
```

### 列表中使用

```kotlin
val options = listOf("选项1", "选项2", "选项3", "选项4")

Column {
    options.forEach { option ->
        BasicComponent(
            title = option,
            onClick = { /* 处理选项点击 */ }
        )
    }
}
```
