// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.graphics.Color.parseColor
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.palettes.TonalPalette
import org.json.JSONObject

private const val SYSTEM_PALETTE_SETTING = "theme_customization_overlay_packages"

private data class SystemPaletteInfo(
    val seedColor: Color,
    val paletteStyle: ThemePaletteStyle,
    val colorSpec: ThemeColorSpec,
)

@Composable
actual fun platformDynamicColors(dark: Boolean): Colors {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return remember(dark) { monetSystemColors(dark) }

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val resolver = context.contentResolver
    val setting = remember(resolver) { mutableStateOf(readSystemPaletteSetting(resolver)) }
    DisposableEffect(resolver, setting) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                setting.value = readSystemPaletteSetting(resolver)
            }
        }
        resolver.registerContentObserver(Settings.Secure.getUriFor(SYSTEM_PALETTE_SETTING), false, observer)
        setting.value = readSystemPaletteSetting(resolver)
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    val paletteSetting = setting.value
    return remember(context, configuration, paletteSetting, dark) {
        resolveSystemColors(context, paletteSetting, dark)
    }
}

private fun resolveSystemColors(context: Context, setting: String?, dark: Boolean): Colors {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && setting != null) {
        val paletteInfo = readSystemPaletteInfo(context, setting)
        if (paletteInfo != null) {
            return colorsFromSeed(
                seed = paletteInfo.seedColor,
                colorSpec = paletteInfo.colorSpec,
                paletteStyle = paletteInfo.paletteStyle,
                dark = dark,
            )
        }
    }
    return colorsFromSystemPalettes(context, dark)
}

private fun readSystemPaletteSetting(resolver: ContentResolver): String? = try {
    Settings.Secure.getString(resolver, SYSTEM_PALETTE_SETTING)
} catch (_: SecurityException) {
    null
}

@SuppressLint("InlinedApi", "UseKtx")
private fun readSystemPaletteInfo(context: Context, setting: String): SystemPaletteInfo? = try {
    val jsonObject = JSONObject(setting)

    val seedColor: Color
    val seedHex = jsonObject.optString("android.theme.customization.system_palette", "")
    if (seedHex.isNotBlank()) {
        val seedArgb = parseColor(if (seedHex.startsWith("#")) seedHex else "#$seedHex")
        seedColor = Color(seedArgb)
    } else {
        seedColor = systemColor(context, android.R.color.system_accent1_500)
    }

    val styleName = jsonObject.optString("android.theme.customization.theme_style", "TONAL_SPOT")
    val paletteStyle = mapAndroidStyleToThemePaletteStyle(styleName)

    val colorSpec = if (Build.VERSION.SDK_INT >= 36) {
        ThemeColorSpec.Spec2025
    } else {
        ThemeColorSpec.Spec2021
    }

    SystemPaletteInfo(seedColor, paletteStyle, colorSpec)
} catch (_: Exception) {
    null
}

private fun mapAndroidStyleToThemePaletteStyle(styleName: String): ThemePaletteStyle = when (styleName.uppercase()) {
    "TONAL_SPOT" -> ThemePaletteStyle.TonalSpot
    "VIBRANT" -> ThemePaletteStyle.Vibrant
    "EXPRESSIVE" -> ThemePaletteStyle.Expressive
    "SPRITZ" -> ThemePaletteStyle.Neutral
    "RAINBOW" -> ThemePaletteStyle.Rainbow
    "FRUIT_SALAD" -> ThemePaletteStyle.FruitSalad
    "MONOCHROMATIC" -> ThemePaletteStyle.Monochrome
    "MONOCHROME" -> ThemePaletteStyle.Monochrome
    "FIDELITY" -> ThemePaletteStyle.Fidelity
    "CONTENT" -> ThemePaletteStyle.Content
    "NEUTRAL" -> ThemePaletteStyle.Neutral
    "CMF" -> ThemePaletteStyle.Cmf
    else -> ThemePaletteStyle.TonalSpot
}

@SuppressLint("NewApi")
private fun systemColor(context: Context, resId: Int): Color = Color(context.resources.getColor(resId, context.theme))

@SuppressLint("InlinedApi")
private fun colorsFromSystemPalettes(context: Context, dark: Boolean): Colors {
    fun palette(resource: Int): TonalPalette = TonalPalette.fromInt(systemColor(context, resource).toArgb())

    return monetColors(
        primaryPalette = palette(android.R.color.system_accent1_500),
        secondaryPalette = palette(android.R.color.system_accent2_500),
        tertiaryPalette = palette(android.R.color.system_accent3_500),
        neutralPalette = palette(android.R.color.system_neutral1_500),
        neutralVariantPalette = palette(android.R.color.system_neutral2_500),
        errorPalette = TonalPalette.fromHueAndChroma(25.0, 84.0),
        dark = dark,
    )
}
