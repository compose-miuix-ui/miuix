# miuix-apple

An Apple-style design language for Miuix: system color palette, `AppleTheme`, and `AppleSymbol`.

## Theme and palette

```kotlin
AppleTheme {
    // Miuix components now use Apple's system colors.
    val blue = AppleTheme.colors.blue
}
```

`AppleSystemColors.Light` / `.Dark` hold the system palette (accents, grays, labels, fills,
separators, backgrounds). `appleLightColorScheme()` / `appleDarkColorScheme()` map it onto Miuix's
`Colors` if you want to use `MiuixTheme` directly.

## Symbols

```kotlin
AppleSymbol(name = "house.fill", contentDescription = "Home", size = 28.dp, weight = SymbolWeight.Medium)
```

| Platform | What is drawn |
| :-- | :-- |
| iOS, iPadOS, macOS | The real SF Symbol, rendered by the operating system at runtime. |
| Android, desktop, web | Artwork from the active `SymbolProvider` (Phosphor by default). |

This library ships **no Apple artwork**: only symbol names. On Apple platforms the system supplies
the glyphs. Using SF Symbols is subject to Apple's SF Symbols license; see it before publishing an
app that uses them.

Native symbols are drawn as a single-color mask tinted with `tint`, so multicolor and hierarchical
rendering modes are flattened. Names the system does not know draw nothing on Apple platforms.

### Using another icon set off Apple platforms

```kotlin
val MyProvider = SymbolProvider { name, weight -> /* return an ImageVector or null */ }

AppleTheme(symbolProvider = MyProvider) { /* ... */ }
```

### Extending the Phosphor mapping

Edit `MAPPING` in `tools/generate_phosphor.py` and regenerate:

```
npm pack @phosphor-icons/core && tar xzf phosphor-icons-core-*.tgz
python3 miuix-apple/tools/generate_phosphor.py --phosphor ./package
```

A `.fill` suffix on an SF name selects Phosphor's fill weight automatically.
