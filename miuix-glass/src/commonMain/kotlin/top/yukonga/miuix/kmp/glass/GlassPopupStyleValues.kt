// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class, InternalMiuixStyleApi::class)

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.style.InternalMiuixStyleApi
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.MiuixStyleResolver
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.contentPaddingValues
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then

/**
 * Popup geometry read from a merged [MiuixStyle] while the panel lays out.
 *
 * Popups animate their corner radius, so the style's `cornerRadius` is read as the settled
 * radius inside the frame computation rather than applied as a static shape. Bind [bind] to the
 * panel node that computes the frame.
 */
@Stable
internal class GlassPopupStyleValues(
    private val resolver: MiuixStyleResolver,
    fallbackRadius: Dp,
) {
    private var lastRadius = fallbackRadius

    /** The style's `contentPadding`, read during layout. */
    val contentPadding: PaddingValues = resolver.contentPaddingValues()

    /** The settled corner radius; call while the bound node measures or draws. */
    fun cornerRadius(): Dp = resolver.resolve(lastRadius) {
        MiuixStyleProperties.CornerTopStart.value
    }.also { lastRadius = it }

    fun bind(modifier: Modifier): Modifier = modifier.bindMiuixStyleResolver(resolver)
}

/** Merges [defaultStyle] -> [themeStyle] -> [style] and exposes the popup geometry it sets. */
@Composable
internal fun rememberGlassPopupStyle(
    defaultStyle: MiuixStyle,
    themeStyle: MiuixStyle,
    style: MiuixStyle,
    fallbackRadius: Dp,
): GlassPopupStyleValues {
    val merged = remember(defaultStyle, themeStyle, style) { defaultStyle then themeStyle then style }
    val resolver = rememberMiuixStyleResolver(merged)
    return remember(resolver, fallbackRadius) { GlassPopupStyleValues(resolver, fallbackRadius) }
}
