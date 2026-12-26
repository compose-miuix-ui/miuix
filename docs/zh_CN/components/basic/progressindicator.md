# ProgressIndicator

`ProgressIndicator` 是 Miuix 中的进度指示组件，用于展示操作的进度状态。提供了线性进度条、环形进度条和无限旋转指示器三种样式，适用于不同场景下的加载和进度展示需求。

<div style="position: relative; height: 250px; border-radius: 10px; overflow: hidden; border: 1px solid #777;">
    <iframe id="demoIframe" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: none;" src="../../../compose/index.html?id=progressIndicator" title="Demo" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin"></iframe>
</div>

## 引入

```kotlin
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator // 线性进度条
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator // 环形进度条
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator // 无限旋转指示器
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
```

## 基本用法

### 线性进度条

线性进度条可用于展示操作的进度：



```kotlin
// 确定进度的线性进度条
var progress by remember { mutableStateOf(0.3f) }

LinearProgressIndicator(progress = progress)

// 或传入 lambda 延迟至绘制阶段读取，避免帧率更新时触发重组
LinearProgressIndicator(progress = { progress })
```

```kotlin
// 不确定进度的线性进度条
LinearProgressIndicator()
```


### 环形进度条

环形进度条适用于需要节省空间的场景：

```kotlin
// 确定进度的环形进度条
var progress by remember { mutableStateOf(0.7f) }

CircularProgressIndicator(progress = progress)

// 或传入 lambda 延迟至绘制阶段读取，避免帧率更新时触发重组
CircularProgressIndicator(progress = { progress })
```

```kotlin
// 不确定进度的环形进度条
CircularProgressIndicator()
```

### 无限旋转指示器

无限旋转指示器适用于无法确定操作时长的场景：

```kotlin
InfiniteProgressIndicator()
```

## 组件状态

所有进度指示器组件都支持确定进度和不确定进度两种状态：

### 确定进度状态

当提供具体的进度值（0.0-1.0之间的浮点数）时，进度指示器会显示确切的进度：

```kotlin
var progress by remember { mutableStateOf(0.6f) }

LinearProgressIndicator(progress = progress)
CircularProgressIndicator(progress = progress)
```

### 不确定进度状态

当进度值为 null 时，进度指示器会显示动画效果，表示操作正在进行但无法确定具体进度：

```kotlin
LinearProgressIndicator(progress = null)
CircularProgressIndicator(progress = null)
```

## 属性

### LinearProgressIndicator 属性

| 属性名   | 类型       | 说明                                                                                                                   | 默认值     | 是否必须 |
| -------- | ---------- | ---------------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| modifier | Modifier   | 应用于进度条的修饰符                                                                                                   | Modifier   | 否       |
| progress | Float?     | 当前进度值（0.0–1.0），null 表示不确定状态                                                                             | null       | 否       |
| style    | MiuixStyle | 样式覆盖，合并在 `ProgressIndicatorDefaults.LinearDefaultStyle` 与 `MiuixTheme.styles.linearProgressIndicator` 之上    | MiuixStyle | 否       |

### LinearProgressIndicator（lambda-based）属性

| 属性名   | 类型        | 说明                                                                                                                   | 默认值     | 是否必须 |
| -------- | ----------- | ---------------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| progress | () -> Float | 进度提供函数（0.0–1.0），绘制阶段读取                                                                                  | -          | 是       |
| modifier | Modifier    | 应用于进度条的修饰符                                                                                                   | Modifier   | 否       |
| style    | MiuixStyle  | 样式覆盖，合并在 `ProgressIndicatorDefaults.LinearDefaultStyle` 与 `MiuixTheme.styles.linearProgressIndicator` 之上    | MiuixStyle | 否       |

### CircularProgressIndicator 属性

| 属性名   | 类型       | 说明                                                                                                                       | 默认值     | 是否必须 |
| -------- | ---------- | -------------------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| modifier | Modifier   | 应用于进度条的修饰符                                                                                                       | Modifier   | 否       |
| progress | Float?     | 当前进度值（0.0–1.0），null 表示不确定状态                                                                                 | null       | 否       |
| style    | MiuixStyle | 样式覆盖，合并在 `ProgressIndicatorDefaults.CircularDefaultStyle` 与 `MiuixTheme.styles.circularProgressIndicator` 之上    | MiuixStyle | 否       |

### CircularProgressIndicator（lambda-based）属性

| 属性名   | 类型        | 说明                                                                                                                       | 默认值     | 是否必须 |
| -------- | ----------- | -------------------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| progress | () -> Float | 进度提供函数（0.0–1.0），绘制阶段读取                                                                                      | -          | 是       |
| modifier | Modifier    | 应用于进度条的修饰符                                                                                                       | Modifier   | 否       |
| style    | MiuixStyle  | 样式覆盖，合并在 `ProgressIndicatorDefaults.CircularDefaultStyle` 与 `MiuixTheme.styles.circularProgressIndicator` 之上    | MiuixStyle | 否       |

### InfiniteProgressIndicator 属性

| 属性名          | 类型       | 说明                                                                                                                       | 默认值                                                                    | 是否必须 |
| --------------- | ---------- | -------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- | -------- |
| modifier        | Modifier   | 应用于进度条的修饰符                                                                                                       | Modifier                                                                  | 否       |
| style           | MiuixStyle | 样式覆盖，合并在 `ProgressIndicatorDefaults.InfiniteDefaultStyle` 与 `MiuixTheme.styles.infiniteProgressIndicator` 之上    | MiuixStyle                                                                | 否       |
| orbitingDotSize | Dp         | 环绕点的大小                                                                                                               | ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize | 否       |

::: tip 样式系统
进度指示器已接入统一的[样式系统](/zh_CN/guide/styles)，对应主题插槽为 `MiuixTheme.styles.linearProgressIndicator`、`MiuixTheme.styles.circularProgressIndicator` 与 `MiuixTheme.styles.infiniteProgressIndicator`：
- **`LinearProgressIndicator`**：`background(...)`（轨道）、`contentColor(...)`（进度条）、`height(...)`（厚度）、`cornerRadius(...)`、`border(...)`。
- **`CircularProgressIndicator`**：`background(...)`（轨道环）、`contentColor(...)`（进度弧）、`size(...)`（直径）、`borderWidth(...)`（描边宽度）。
- **`InfiniteProgressIndicator`**：`contentColor(...)`（圆环与环绕点颜色）、`size(...)`（直径）、`borderWidth(...)`（描边宽度）。

旧版 `colors`、`height`、`strokeWidth`、`size` 与 `color` 重载已标记为 `@Deprecated`，并将在一个过渡版本内保持兼容。
:::

### ProgressIndicatorDefaults 对象

`ProgressIndicatorDefaults` 对象提供了进度指示器组件的默认尺寸与内置样式。

#### 常量

| 常量名                                          | 类型       | 默认值                                           | 说明                                     |
| ----------------------------------------------- | ---------- | ------------------------------------------------ | ---------------------------------------- |
| DefaultLinearProgressIndicatorHeight            | Dp         | 6.dp                                             | 线性进度条的默认高度                     |
| DefaultCircularProgressIndicatorStrokeWidth     | Dp         | 4.dp                                             | 环形进度条的默认描边宽度                 |
| DefaultCircularProgressIndicatorSize            | Dp         | 30.dp                                            | 环形进度条的默认大小                     |
| DefaultInfiniteProgressIndicatorStrokeWidth     | Dp         | 2.dp                                             | 无限指示器的默认描边宽度                 |
| DefaultInfiniteProgressIndicatorOrbitingDotSize | Dp         | 2.dp                                             | 无限指示器默认环绕点大小                 |
| DefaultInfiniteProgressIndicatorSize            | Dp         | 20.dp                                            | 无限指示器的默认大小                     |
| LinearDefaultStyle                              | MiuixStyle | `ProgressIndicatorDefaults.LinearDefaultStyle`   | `LinearProgressIndicator` 内置默认样式   |
| CircularDefaultStyle                            | MiuixStyle | `ProgressIndicatorDefaults.CircularDefaultStyle` | `CircularProgressIndicator` 内置默认样式 |
| InfiniteDefaultStyle                            | MiuixStyle | `ProgressIndicatorDefaults.InfiniteDefaultStyle` | `InfiniteProgressIndicator` 内置默认样式 |

#### 方法（已废弃）

| 方法名                    | 类型                    | 说明                                                                                         |
| ------------------------- | ----------------------- | -------------------------------------------------------------------------------------------- |
| progressIndicatorColors() | ProgressIndicatorColors | *（已废弃）* 请改用 `ProgressIndicatorDefaults.LinearDefaultStyle` / `CircularDefaultStyle`  |

### ProgressIndicatorColors 类（已废弃）

*（已废弃）* 请改用 `MiuixStyle` 搭配 `LinearProgressIndicator(style = ...)` 或 `CircularProgressIndicator(style = ...)`。

| 属性名                  | 类型  | 说明                         |
| ----------------------- | ----- | ---------------------------- |
| foregroundColor         | Color | 进度指示器的前景色           |
| disabledForegroundColor | Color | 禁用状态时进度指示器的前景色 |
| backgroundColor         | Color | 进度指示器的背景色           |

## 进阶用法

### 自定义颜色的线性进度条

```kotlin
var progress by remember { mutableStateOf(0.4f) }

LinearProgressIndicator(
    progress = progress,
    style = MiuixStyle {
        contentColor(Color.Red)
        background(Color.LightGray)
    },
)
```

### 调整大小的环形进度条

```kotlin
var progress by remember { mutableStateOf(0.75f) }

CircularProgressIndicator(
    progress = progress,
    style = MiuixStyle {
        size(50.dp)
        borderWidth(6.dp)
    },
)
```

### 结合按钮使用的加载状态

```kotlin
var isLoading by remember { mutableStateOf(false) }
val scope = rememberCoroutineScope()

Button(
    onClick = {
        isLoading = true
        // 模拟操作
        scope.launch {
            delay(2000)
            isLoading = false
        }
    },
    enabled = !isLoading,
) {
    AnimatedVisibility(
        visible = isLoading,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.padding(end = 8.dp),
            style = MiuixStyle {
                size(20.dp)
                borderWidth(4.dp)
            },
        )
    }
    Text("提交")
}
```

### 自定义无限旋转指示器

```kotlin
InfiniteProgressIndicator(
    style = MiuixStyle {
        contentColor(colors.primary)
        size(40.dp)
        borderWidth(3.dp)
    },
    orbitingDotSize = 4.dp,
)
```

### 结合卡片使用的加载状态

```kotlin
var isLoading by remember { mutableStateOf(true) }

Card(
    modifier = Modifier
        .fillMaxWidth()
        .height(200.dp)
        .padding(16.dp)
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("加载中...")
            }
        } else {
            Text("内容已加载")
        }
    }
}
// 控制加载状态
LaunchedEffect(Unit) {
    delay(3000)
    isLoading = false
}
```
