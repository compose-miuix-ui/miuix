// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import top.yukonga.miuix.kmp.material.GlassShadows

/**
 * Lays out a glass navigation capsule and an independent trailing action.
 *
 * The action's measured width and [spacing] are reserved before measuring [content], so both fit
 * within the same constraints and are centered as a group. A null [trailingAction] reserves no
 * space after its exit animation completes. Width, spacing, scale and opacity animate together.
 * Placement follows the current layout direction.
 *
 * @param modifier Modifier applied to the combined layout.
 * @param spacing Space between the capsule and the action.
 * @param capsuleMaxWidth Maximum width of the capsule, excluding the action and spacing.
 * @param trailingAction Optional independent action, such as an icon button.
 * @param content Navigation capsule, excluding outer margins and system bar insets.
 */
@Composable
internal fun GlassNavigationBarLayout(
    modifier: Modifier = Modifier,
    spacing: Dp = GlassNavigationBarDefaults.ActionSpacing,
    capsuleMaxWidth: Dp = Dp.Unspecified,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val shadowOutsets = remember(density) { with(density) { barTransitionOutsets(GlassShadows.Regular) } }
    val retainedAction = remember { mutableStateOf(trailingAction) }
    val actionProgress = animateFloatAsState(
        targetValue = if (trailingAction != null) 1f else 0f,
        animationSpec = GlassMotion.navShowHide(),
        label = "glassNavigationAction",
    )
    SideEffect {
        if (trailingAction != null || actionProgress.value == 0f) retainedAction.value = trailingAction
    }
    val showRetainedAction by remember(actionProgress) {
        computedStateOf { actionProgress.value > 0f }
    }
    val presentedAction = trailingAction ?: retainedAction.value.takeIf { showRetainedAction }
    Layout(
        modifier = modifier,
        content = {
            Box(propagateMinConstraints = true) { content() }
            if (presentedAction != null) {
                Box(
                    Modifier.focusProperties { canFocus = trailingAction != null }.then(
                        if (trailingAction == null) {
                            Modifier.clearAndSetSemantics { }.pointerInput(Unit) {
                                awaitPointerEventScope { while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() } }
                            }
                        } else {
                            Modifier
                        },
                    ),
                ) { presentedAction() }
            }
        },
    ) { measurables, constraints ->
        val action = measurables.getOrNull(1)?.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val fraction = actionProgress.value.coerceIn(0f, 1f)
        val actionWidth = ((action?.width ?: 0) * fraction).toInt()
        val gap = if (action != null) {
            (spacing.toPx() * fraction).toInt().coerceIn(0, (constraints.maxWidth - actionWidth).coerceAtLeast(0))
        } else {
            0
        }
        val available = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - actionWidth - gap).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val capsuleLimit = if (capsuleMaxWidth.isSpecified) capsuleMaxWidth.roundToPx().coerceAtLeast(0) else available
        val capsuleWidth = minOf(available, capsuleLimit)
        val bar = measurables[0].measure(
            constraints.copy(
                minWidth = (constraints.minWidth - actionWidth - gap).coerceIn(0, capsuleWidth),
                maxWidth = capsuleWidth,
            ),
        )
        val groupWidth = bar.width + gap + actionWidth
        val width = constraints.constrainWidth(groupWidth)
        val height = constraints.constrainHeight(maxOf(bar.height, action?.height ?: 0))
        layout(width, height) {
            val start = (width - groupWidth) / 2
            bar.placeRelative(start, (height - bar.height) / 2)
            if (action != null) {
                // Keep the action's full-size slot in place as its reserved space changes.
                val fullGap = spacing.toPx().toInt().coerceIn(0, (width - action.width).coerceAtLeast(0))
                val fullGroupWidth = if (capsuleMaxWidth.isSpecified) {
                    val fullActionSpace = action.width + fullGap
                    minOf(capsuleLimit, width - fullActionSpace) + fullActionSpace
                } else {
                    width
                }
                val actionEnd = (width + fullGroupWidth) / 2
                // The action grows about a fixed center. Only expose the portion that fits
                // between that center and the moving capsule, including the scaled gap.
                val clearance = actionEnd - (start + bar.width) - action.width / 2f
                val reach = action.width / 2f + fullGap
                val progress = if (reach > 0f) (clearance / reach).coerceIn(0f, fraction) else fraction
                if (progress > 0f) {
                    action.placeRelativeWithLayer(actionEnd - action.width, (height - action.height) / 2) {
                        outsets = shadowOutsets
                        transformOrigin = TransformOrigin.Center
                        scaleX = progress
                        scaleY = progress
                        alpha = progress
                        val blur = ((1f - progress) * GlassMotion.NAV_HIDE_BLUR_DP).dp.toPx()
                        renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
                    }
                }
            }
        }
    }
}
