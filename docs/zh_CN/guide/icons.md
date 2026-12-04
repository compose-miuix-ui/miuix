# 图标系统

Miuix 提供了一套内置可变符号图标系统（`miuix-icons-symbol`），通过 `MiuixIcons.Symbol` 访问，支持 `150f..700f` 任意连续字重（`wght`）。

## 安装

```kotlin
// build.gradle.kts
commonMain.dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:<version>")
}
```

## 使用方法

从 `top.yukonga.miuix.kmp.icon.symbol` 导入图标，并通过 `Symbol`、`rememberSymbolPainter` 或 `toImageVector` 渲染：

```kotlin
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 直接以任意连续字重渲染
Symbol(
    symbol = MiuixIcons.Symbol.Search,
    contentDescription = "Search",
    weight = SymbolWeights.Medium,
    tint = MiuixTheme.colorScheme.onBackground,
    modifier = Modifier.size(24.dp),
)

// 通过 rememberSymbolPainter 接入 Miuix Icon
Icon(
    painter = rememberSymbolPainter(MiuixIcons.Symbol.Search, weight = 420f),
    contentDescription = "Search",
    modifier = Modifier.size(24.dp),
)

// 当 API 严格要求 ImageVector 时转为静态 ImageVector
val searchVector = MiuixIcons.Symbol.Search.toImageVector(weight = SymbolWeights.Regular)
```

## 图标粗细

可变符号支持 `SymbolWeights.Min`（`150f`）到 `SymbolWeights.Max`（`700f`）的无级字重，并提供与 HyperOS Symbols 可变字体对应的五个命名预设：

- `SymbolWeights.Light`（`250f`）
- `SymbolWeights.Normal`（`305f`）
- `SymbolWeights.Regular`（`330f`）— 默认值
- `SymbolWeights.Medium`（`430f`）
- `SymbolWeights.Demibold`（`500f`）

## 可用图标

### Symbol（可变符号图标）

可变符号图标位于 `miuix-icons-symbol` 构件中，通过 `MiuixIcons.Symbol` 访问，支持 `150f..700f` 任意连续字重。可在下方按图标名称或别名搜索，并通过滑块在命名字重档位间切换。

<IconExplorer />
