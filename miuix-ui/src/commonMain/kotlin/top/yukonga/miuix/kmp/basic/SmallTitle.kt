// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [SmallTitle] with Miuix style.
 *
 * Styles are merged from [SmallTitleDefaults.DefaultStyle] -> `MiuixTheme.styles.smallTitle` ->
 * [style]. Text color resolves `contentColor` in the draw phase without recomposing.
 *
 * @param text The text to be displayed in the [SmallTitle].
 * @param modifier The modifier to be applied to the [SmallTitle].
 * @param style The [MiuixStyle] overrides applied on top of default and theme small title styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun SmallTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val themeStyle = MiuixTheme.styles.smallTitle
    val mergedStyle = remember(themeStyle, style) {
        SmallTitleDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .then(styleModifiers.outer)
                .then(styleModifiers.overlay),
        ) {
            Text(
                modifier = styleModifiers.contentPadding,
                text = text,
                style = MiuixTheme.textStyles.subtitle,
            )
        }
    }
}

/** Contains default values used by [SmallTitle]. */
object SmallTitleDefaults {
    /** The default inside margin of the [SmallTitle]. */
    val InsideMargin = PaddingValues(28.dp, 8.dp)

    /** Default [MiuixStyle] for [SmallTitle]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        contentColor(colors.onBackgroundVariant)
        contentPadding(InsideMargin)
    }
}
