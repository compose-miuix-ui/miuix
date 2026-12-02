// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.InternalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.window.ComposeViewport
import compose_miuix_ui.example.web.generated.resources.Res
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.withFontFamily
import utils.LocalAboutLibrariesJsonLoader
import webfont.installOnDemandWebFonts
import webfont.queryParam

private const val DEFAULT_CSS_URL =
    "https://i02.appmifile.com/i18n/fonts/MiSans/vf/index.css"

@OptIn(ExperimentalComposeUiApi::class, InternalComposeApi::class)
fun main() {
    val cssUrl = queryParam("cssUrl").ifBlank { DEFAULT_CSS_URL }
    ComposeViewport(
        viewportContainerId = "composeApp",
        configure = { enableBrowserWindowInsets = true },
    ) {
        // Preload core Latin subsets for English/numbers and fetch CJK subsets on-demand via WebUnresolvedSymbolsRegistry.
        val fontFamilyResolver = LocalFontFamilyResolver.current
        val scope = rememberCoroutineScope()
        var miSansFamily by remember { mutableStateOf<FontFamily?>(null) }
        DisposableEffect(cssUrl, fontFamilyResolver, scope) {
            val handle = installOnDemandWebFonts(
                cssUrl = cssUrl,
                resolver = fontFamilyResolver,
                scope = scope,
                onLatinFamilyLoaded = { family ->
                    miSansFamily = family
                },
            )
            onDispose {
                handle.close()
            }
        }

        val baseTextStyles = MiuixTheme.textStyles
        val textStyles = remember(miSansFamily, baseTextStyles) {
            miSansFamily?.let { baseTextStyles.withFontFamily(it) } ?: baseTextStyles
        }

        LaunchedEffect(Unit) {
            withFrameNanos {} // let the first frame paint behind the overlay
            platformHideLoading()
        }
        val loadAboutLibrariesJson: suspend () -> String = remember {
            { Res.readBytes("files/aboutlibraries.json").decodeToString() }
        }
        CompositionLocalProvider(LocalAboutLibrariesJsonLoader provides loadAboutLibrariesJson) {
            App(textStyles = textStyles)
        }
    }
}
