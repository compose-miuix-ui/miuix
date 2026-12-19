// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.apple.icon.PhosphorData

/**
 * Supplies vector artwork for symbol names on platforms where the real SF Symbols are not
 * available (everything except iOS, iPadOS and macOS).
 *
 * Implement this to plug in any icon set your app has the rights to use, then provide it with
 * [LocalSymbolProvider] or `AppleTheme(symbolProvider = ...)`.
 */
fun interface SymbolProvider {
    /** Returns the artwork for the SF Symbols [name] at [weight], or null if there is none. */
    fun imageVector(name: String, weight: SymbolWeight): ImageVector?
}

/** The [SymbolProvider] used for symbols without native support. Defaults to Phosphor. */
val LocalSymbolProvider = staticCompositionLocalOf<SymbolProvider> { PhosphorSymbolProvider }

/**
 * Default fallback: maps SF Symbols names to the open-source Phosphor icon set (MIT).
 *
 * A `.fill` suffix selects Phosphor's fill weight; weights below Semibold use regular, Semibold and
 * above use bold. Names without a mapping return null.
 */
object PhosphorSymbolProvider : SymbolProvider {
    private val cache = HashMap<String, ImageVector>()

    override fun imageVector(name: String, weight: SymbolWeight): ImageVector? {
        val phosphorName = SfToPhosphorNames[name]
            ?: SfToPhosphorNames[name.removeSuffix(".fill")]
            ?: return null
        val variant = when {
            name.endsWith(".fill") -> "fill"
            weight >= SymbolWeight.Semibold -> "bold"
            else -> "regular"
        }
        val key = "$phosphorName:$variant"
        cache[key]?.let { return it }
        val data = PhosphorData.paths[key] ?: PhosphorData.paths["$phosphorName:regular"] ?: return null
        return buildVector(key, data).also { cache[key] = it }
    }

    private fun buildVector(name: String, data: String): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 256f,
            viewportHeight = 256f,
        )
        for (path in data.split('|')) {
            builder.addPath(
                pathData = PathParser().parsePathString(path).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        return builder.build()
    }
}
