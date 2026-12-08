// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.interfaces.HoldDownObserver
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [IconButton] component with Miuix style.
 *
 * Icon buttons help people take supplementary actions with a single tap. They’re used when a
 * compact button is required, such as in a toolbar or image list.
 *
 * Styles are merged from [IconButtonDefaults.DefaultStyle] -> `MiuixTheme.styles.iconButton` ->
 * [style]. State changes (`pressed`, `hovered`, `focused`, `disabled`, `holdDown`) resolve in
 * layout and draw phases without recomposing [content].
 *
 * @param onClick The callback when the [IconButton] is clicked.
 * @param modifier The modifier to be applied to the [IconButton].
 * @param enabled Whether the [IconButton] is enabled.
 * @param holdDownState Used to determine whether it is in the held-down state.
 * @param style The [MiuixStyle] overrides applied on top of default and theme icon button styles.
 * @param interactionSource An optional hoisted [MutableInteractionSource] for observing interactions.
 * @param indication The [Indication] to be shown when the [IconButton] is interacted with.
 * @param content The content of this icon button, typically an [Icon].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }

    HoldDownObserver(holdDownState, interactionSource)

    val currentOnClick by rememberUpdatedState(onClick)
    val clickableModifier = remember(enabled, interactionSource, indication) {
        if (enabled) {
            Modifier.clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = indication,
                onClick = { currentOnClick() },
            )
        } else {
            Modifier
        }
    }

    val themeStyle = MiuixTheme.styles.iconButton
    val mergedStyle = remember(themeStyle, style) {
        IconButtonDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isEnabled = enabled
        state[MiuixStyleProperties.HoldDownStateKey] = holdDownState
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .then(styleModifiers.outer)
                .then(clickableModifier)
                .then(styleModifiers.overlay),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = styleModifiers.contentPadding,
                contentAlignment = Alignment.Center,
            ) {
                content()
            }
        }
    }
}

object IconButtonDefaults {

    /**
     * The default minimum width of the [IconButton].
     */
    val MinWidth = 40.dp

    /**
     * The default minimum height of the [IconButton].
     */
    val MinHeight = 40.dp

    /**
     * The default corner radius of the [IconButton].
     */
    val CornerRadius = 40.dp

    /**
     * Default [MiuixStyle] for [IconButton].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        minSize(width = MinWidth, height = MinHeight)
        cornerRadius(CornerRadius)
        background(Color.Transparent)
        clip(true)
    }
}
