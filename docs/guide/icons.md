# Icon System

Miuix provides a built-in variable symbol icon system (`miuix-icons-symbol`) exposed through `MiuixIcons.Symbol`, supporting any continuous weight (`wght`) in `150f..700f`.

## Installation

```kotlin
// build.gradle.kts
commonMain.dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:<version>")
}
```

## Usage

Import symbols from `top.yukonga.miuix.kmp.icon.symbol` and render them with `Symbol`, `rememberSymbolPainter`, or `toImageVector`:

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

// Render directly with any continuous weight
Symbol(
    symbol = MiuixIcons.Symbol.Search,
    contentDescription = "Search",
    weight = SymbolWeights.Medium,
    tint = MiuixTheme.colorScheme.onBackground,
    modifier = Modifier.size(24.dp),
)

// Pass into Miuix Icon via rememberSymbolPainter
Icon(
    painter = rememberSymbolPainter(MiuixIcons.Symbol.Search, weight = 420f),
    contentDescription = "Search",
    modifier = Modifier.size(24.dp),
)

// Materialize a static ImageVector when an API requires ImageVector
val searchVector = MiuixIcons.Symbol.Search.toImageVector(weight = SymbolWeights.Regular)
```

## Icon Weights

Symbols support continuous weights from `SymbolWeights.Min` (`150f`) to `SymbolWeights.Max` (`700f`), with five named presets matching the HyperOS Symbols variable font:

- `SymbolWeights.Light` (`250f`)
- `SymbolWeights.Normal` (`305f`)
- `SymbolWeights.Regular` (`330f`) — default
- `SymbolWeights.Medium` (`430f`)
- `SymbolWeights.Demibold` (`500f`)

## Available Icons

### Symbol Icons

Variable symbol icons ship in `miuix-icons-symbol` and are exposed through `MiuixIcons.Symbol`. They support any continuous `wght` in `150f..700f`. Search by icon name or alias below, then use the slider to switch between the named weight steps.

<IconExplorer />
