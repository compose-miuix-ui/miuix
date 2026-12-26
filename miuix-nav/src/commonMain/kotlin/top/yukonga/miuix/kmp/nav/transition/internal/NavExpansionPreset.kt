// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionAnchor
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi

@OptIn(InternalSharedTransitionApi::class)
internal data class NavExpansionPreset(
    private val containerColor: Color,
    private val cornerRadius: Dp,
    override val motion: NavMotion,
    private val contentTransition: SharedContentTransition? = null,
    private val scaleMode: SharedElementScaleMode = SharedElementScaleMode.Crop,
) : NavTransition,
    NavTransitionHostBinding {
    override val needsSource: Boolean = true

    override fun Modifier.transformEntry(scope: NavTransitionScope): Modifier = this

    override fun bind(context: NavTransitionHostContext, entryKey: NavKey?): NavTransition {
        val anchor = entryKey?.let(context.expansion::anchorState)
        val color = { navExpansionContainerColor(containerColor, context.effects.backdropColor) }
        return NavExpansionTransition(
            state = context.expansion,
            anchor = anchor,
            containerColor = color,
            delegate = NavExpandTransition(
                containerColor = color,
                cornerRadius = cornerRadius,
                targetCornerRadius = { if (context.effects.enableCornerClip) context.effects.cornerClipRadius else 0.dp },
                initialScale = 0.85f,
                motion = motion,
                anchor = { anchor?.value },
                sharedElements = context.sharedElements,
                sharedSessionId = context.sharedSessionId,
                contentTransition = contentTransition,
                scaleMode = scaleMode,
            ),
        )
    }
}

private class NavExpansionTransition(
    private val state: NavExpansionState,
    private val anchor: State<NavTransitionAnchor?>?,
    private val containerColor: () -> Color,
    private val delegate: NavTransition,
) : NavTransition by delegate,
    NavHostTransition,
    NavTransitionReentry {
    // The upper page also governs the covered layer: resolve against its owner, not the
    // scope's entryKey, which belongs to whichever layer is currently being transformed.
    private val activeTransition by derivedStateOf(referentialEqualityPolicy()) {
        val source = anchor?.value ?: return@derivedStateOf NavTransitions.MiuixDefault
        if (navExpansionContainerColor(containerColor(), source.containerColor).isSpecified) delegate else NavTransitions.MiuixDefault
    }

    override fun Modifier.transformEntry(scope: NavTransitionScope): Modifier = with(activeTransition) { transformEntry(scope) }

    override fun Modifier.transformContent(scope: NavTransitionScope): Modifier = with(activeTransition) { transformContent(scope) }

    override fun handlesCornerClip(scope: NavTransitionScope): Boolean = activeTransition.handlesCornerClip(scope)

    override fun scrimFraction(scope: NavTransitionScope): Float = activeTransition.scrimFraction(scope)

    @Composable
    override fun rememberRenderer(scope: NavTransitionScope): NavEntryRenderer? = (activeTransition as? NavHostTransition)?.rememberRenderer(scope)

    override fun reentryAt(key: NavKey, host: LayoutCoordinates, positionInWindow: Offset): ((Offset) -> Unit)? = state.reentryAt(key, host, positionInWindow)
}

/** Explicit transparent color opting out of opaque backdrop/container fallback fills. */
internal fun Color.isExplicitTransparent(): Boolean = isSpecified && alpha == 0f

/** Opaque container color suitable for solid surface fills during expansion. */
internal fun Color.isOpaqueContainerColor(): Boolean = isSpecified && alpha == 1f

/**
 * Resolves the effective expansion surface color from [preferred] and [fallback].
 *
 * Explicit [Color.Transparent] (`alpha == 0f`) intentionally blocks opaque fallback so transparent
 * sources or transparent destination pages never receive an unwanted solid backdrop rectangle.
 * Leaving both [Color.Unspecified] still returns [Color.Unspecified] (falling back to MiuixDefault).
 */
internal fun navExpansionContainerColor(preferred: Color, fallback: Color): Color = when {
    preferred.isExplicitTransparent() -> Color.Transparent
    preferred.isOpaqueContainerColor() -> preferred
    fallback.isExplicitTransparent() -> Color.Transparent
    fallback.isOpaqueContainerColor() -> fallback
    else -> Color.Unspecified
}
