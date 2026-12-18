# CheckboxPreference

`CheckboxPreference` 是 Miuix 中的复选框组件，提供了标题、摘要和复选框控件，支持点击交互，常用于多选项设置和选择列表中。

<div style="position: relative; height: 293px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=checkboxPreference" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.CheckboxLocation
```

## 基本用法

CheckboxPreference 组件提供了基本的复选框功能：

```kotlin
var isChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "复选框选项",
    checked = isChecked,
    onCheckedChange = { isChecked = it }
)
```

## 带摘要的复选框

```kotlin
var notificationsEnabled by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "通知",
    summary = "接收来自应用的推送通知",
    checked = notificationsEnabled,
    onCheckedChange = { notificationsEnabled = it }
)
```

## 组件状态

### 禁用状态

```kotlin
CheckboxPreference(
    title = "禁用复选框",
    summary = "此复选框当前不可用",
    checked = true,
    onCheckedChange = {},
    enabled = false
)
```

## 复选框位置

CheckboxPreference 支持将复选框放置在起始端或结束端：

### 起始端复选框（默认）

```kotlin
var startChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "起始端复选框",
    summary = "复选框位于起始端（默认）",
    checked = startChecked,
    onCheckedChange = { startChecked = it },
    checkboxLocation = CheckboxLocation.Start // 默认值
)
```

### 结束端复选框

```kotlin
var endChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "结束端复选框",
    summary = "复选框位于结束端",
    checked = endChecked,
    onCheckedChange = { endChecked = it },
    checkboxLocation = CheckboxLocation.End
)
```

## 属性

::: tip 样式与主题插槽
行样式按 `BasicComponentDefaults.DefaultStyle` → `MiuixTheme.styles.basicComponent` → `MiuixTheme.styles.checkboxPreference` → `style` 顺序合并，内嵌 `Checkbox` 按 `CheckboxDefaults.DefaultStyle` → `MiuixTheme.styles.checkbox` → `checkboxStyle` 顺序合并。详见[样式系统](/zh_CN/guide/styles)；旧版颜色与边距参数重载在当前过渡版本中保留为 `@Deprecated`。
:::

### CheckboxPreference 属性

| 属性名           | 类型                               | 说明                                 | 默认值                 | 是否必须 |
| ---------------- | ---------------------------------- | ------------------------------------ | ---------------------- | -------- |
| title            | String                             | 复选框项的标题                       | -                      | 是       |
| checked          | Boolean                            | 复选框的选中状态                     | -                      | 是       |
| onCheckedChange  | ((Boolean) -> Unit)?               | 复选框状态变化时的回调               | -                      | 是       |
| modifier         | Modifier                           | 应用于组件的修饰符                   | Modifier               | 否       |
| summary          | String?                            | 复选框项的摘要说明                   | null                   | 否       |
| startAction      | @Composable (() -> Unit)?          | 左侧自定义内容                       | null                   | 否       |
| endActions       | @Composable (RowScope.() -> Unit)? | 右侧自定义内容                       | null                   | 否       |
| checkboxLocation | CheckboxLocation                   | 复选框的位置                         | CheckboxLocation.Start | 否       |
| bottomAction     | @Composable (() -> Unit)?          | 底部自定义内容                       | null                   | 否       |
| holdDownState    | Boolean                            | 组件是否处于按下状态                 | false                  | 否       |
| enabled          | Boolean                            | 组件是否可交互                       | true                   | 否       |
| style            | MiuixStyle                         | 应用于底层 `BasicComponent` 行的样式 | MiuixStyle             | 否       |
| checkboxStyle    | MiuixStyle                         | 应用于内嵌 `Checkbox` 控件的样式     | MiuixStyle             | 否       |

## 进阶用法

### 带右侧额外内容

```kotlin
var backupEnabled by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "自动备份",
    summary = "定期备份您的数据",
    checked = backupEnabled,
    onCheckedChange = { backupEnabled = it },
    endActions = {
        Text(
            text = if (backupEnabled) "已启用" else "未启用",
            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
            modifier = Modifier.padding(end = 6.dp)
        )
    }
)
```

### 嵌套复选框

```kotlin
var allSelected by remember { mutableStateOf(false) }
var option1 by remember { mutableStateOf(false) }
var option2 by remember { mutableStateOf(false) }
var option3 by remember { mutableStateOf(false) }

Column {
    CheckboxPreference(
        title = "选择全部",
        checked = allSelected,
        onCheckedChange = { newState ->
            allSelected = newState
            option1 = newState
            option2 = newState
            option3 = newState
        }
    )
    CheckboxPreference(
        title = "选项 1",
        checked = option1,
        onCheckedChange = {
            option1 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
    CheckboxPreference(
        title = "选项 2",
        checked = option2,
        onCheckedChange = {
            option2 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
    CheckboxPreference(
        title = "选项 3",
        checked = option3,
        onCheckedChange = {
            option3 = it
            allSelected = option1 && option2 && option3
        },
        modifier = Modifier.padding(start = 24.dp)
    )
}
```

### 自定义样式

```kotlin
var customChecked by remember { mutableStateOf(false) }

CheckboxPreference(
    title = "自定义样式",
    summary = "使用自定义行样式与复选框样式",
    checked = customChecked,
    onCheckedChange = { customChecked = it },
    style = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.secondary)
        }
    },
    checkboxStyle = MiuixStyle {
        triStateToggleOn {
            background(colors.secondary)
            contentColor(Color.Red)
        }
    }
)
```

### 结合对话框使用

```kotlin
var showDialog by remember { mutableStateOf(false) }
var privacyOption by remember { mutableStateOf(false) }
var analyticsOption by remember { mutableStateOf(false) }

Scaffold {
    ArrowPreference(
        title = "隐私设置",
        onClick = { showDialog = true },
        holdDownState = showDialog
    )

    OverlayDialog(
        title = "隐私设置",
        show = showDialog,
        onDismissRequest = { showDialog = false } // 关闭对话框
    ) {
        Card {
            CheckboxPreference(
                title = "隐私政策",
                summary = "同意隐私政策条款",
                checked = privacyOption,
                onCheckedChange = { privacyOption = it }
            )

            CheckboxPreference(
                title = "分析数据",
                summary = "允许收集匿名使用数据以改进服务",
                checked = analyticsOption,
                onCheckedChange = { analyticsOption = it }
            )
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            TextButton(
                text = "取消",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            TextButton(
                text = "确认",
                onClick = { showDialog = false }, // 关闭对话框
                modifier = Modifier.weight(1f),
                style = ButtonDefaults.PrimaryStyle
            )
        }
    }
}
```
