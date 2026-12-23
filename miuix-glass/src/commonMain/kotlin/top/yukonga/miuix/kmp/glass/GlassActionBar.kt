// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalGraphicsResourceApi::class)

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.rememberGraphicsResourceGeneration
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A centered glass bar for contextual actions. Place it in a page's bottom bar slot, including
 * pages whose primary navigation is elsewhere. It shares the capsule and item styling of
 * [GlassNavigationBar] and gives each action a momentary capsule highlight on press.
 *
 * @param items The actions in display order. Use a label or content description for each action.
 * @param onAction Invoked with the index of the activated action.
 * @param backdrop The backdrop behind the bar, or null for a solid surface.
 * @param modifier Modifier applied to the outer container.
 * @param visible Whether the action bar is visible.
 * @param defaultWindowInsetsPadding Apply horizontal window insets and the floating bottom gap.
 * @param enterDelayMillis Delay before entering, for example 100 when replacing a navigation bar.
 * @param style Glass rendering style.
 * @param alpha Opacity multiplier for the glass surface.
 * @param stroke Capsule stroke.
 * @param material Optional glass body material.
 * @param shadow Shadow outside the capsule.
 * @param height Minimum action height.
 * @param contentColor Icon and label tint.
 * @param indicatorColor Pressed capsule tint.
 */
@Composable
fun GlassActionBar(
    items: List<GlassNavigationItem>,
    onAction: (Int) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    enterDelayMillis: Long = 0L,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    stroke: EdgeStroke? = GlassNavigationBarDefaults.stroke(),
    material: GlassMaterial? = GlassNavigationBarDefaults.material(),
    shadow: GlassShadow? = GlassShadows.Float,
    height: Dp = GlassNavigationBarDefaults.Height,
    contentColor: Color = MiuixTheme.colorScheme.onBackground,
    indicatorColor: Color = GlassNavigationBarDefaults.indicatorPressedColor(),
) {
    if (items.isEmpty()) return
    val presented = remember { MutableTransitionState(visible && enterDelayMillis == 0L) }
    LaunchedEffect(visible, enterDelayMillis) {
        if (visible && presented.isIdle && !presented.currentState) delay(enterDelayMillis)
        presented.targetState = visible
    }
    val horizontalInsets = if (defaultWindowInsetsPadding) {
        val cutout = WindowInsets.displayCutout
        val bars = WindowInsets.navigationBars
        Modifier.windowInsetsPadding(remember(cutout, bars) { cutout.union(bars).only(WindowInsetsSides.Horizontal) })
    } else {
        Modifier
    }

    AnimatedVisibility(
        visibleState = presented,
        modifier = modifier.then(if (visible) Modifier else Modifier.clearAndSetSemantics { }),
        enter = EnterTransition.None,
        exit = ExitTransition.None,
    ) {
        val opacity by transition.animateFloat(
            transitionSpec = { GlassMotion.actionBarFade() },
            label = "actionBarOpacity",
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        val offset by transition.animateFloat(
            transitionSpec = { GlassMotion.actionBarSlide() },
            label = "actionBarOffset",
        ) { if (it == EnterExitState.Visible) 0f else GlassMotion.ACTION_BAR_OFFSET_DP }
        val density = LocalDensity.current
        val shadowOutsets = remember(density, shadow) { with(density) { barTransitionOutsets(shadow) } }
        if (!visible && opacity <= 0f) return@AnimatedVisibility
        val iconGeneration = rememberGraphicsResourceGeneration()
        val labelSize = glassBarLabelSize()
        val tint = remember(contentColor) { ColorProducer { contentColor } }
        val shape = remember { GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50)) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(horizontalInsets)
                .then(glassNavigationBarBottomPadding(defaultWindowInsetsPadding)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = GlassNavigationBarDefaults.maxWidth(items.size))
                    .fillMaxWidth()
                    .graphicsLayer {
                        outsets = if (opacity < 1f) shadowOutsets else LayerOutsets.Zero
                        this.alpha = opacity
                        translationY = offset.dp.toPx()
                        val blur = ((1f - opacity) * GlassMotion.NAV_HIDE_BLUR_DP).dp.toPx()
                        renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
                    }
                    .glassPanel(
                        backdrop = backdrop,
                        shape = shape,
                        style = style,
                        material = material,
                        alpha = alpha,
                        stroke = stroke,
                        shadow = shadow,
                        shading = false,
                        fallback = if (backdrop == null || !isRuntimeShaderSupported()) {
                            Modifier.clip(shape).background(MiuixTheme.colorScheme.surfaceContainer)
                        } else {
                            null
                        },
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GlassNavigationBarDefaults.ContentPaddingHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        key(item) {
                            val interactionSource = remember { MutableInteractionSource() }
                            val pressed by interactionSource.collectIsPressedAsState()
                            val pressAlpha = animateFloatAsState(
                                if (pressed) GlassNavigationBarDefaults.PressedAlpha else 1f,
                                animationSpec = GlassMotion.navContentFloat(),
                                label = "actionPress",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = height)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        enabled = visible,
                                        role = Role.Button,
                                        onClick = { onAction(index) },
                                    )
                                    .semantics {
                                        item.contentDescription?.let { contentDescription = it }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                GlassNavigationIndicator(
                                    pressed = pressed,
                                    height = height - GlassNavigationBarDefaults.IndicatorPaddingVertical * 2,
                                    color = Color.Transparent,
                                    pressedColor = indicatorColor,
                                    scaleOnPress = false,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .padding(vertical = GlassNavigationBarDefaults.IndicatorPaddingVertical)
                                        .layout { measurable, constraints ->
                                            val overhang = GlassNavigationBarDefaults.IndicatorOverhang.roundToPx()
                                            val placeable = measurable.measure(constraints.offset(horizontal = overhang * 2))
                                            layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(-overhang, 0) }
                                        },
                                )
                                Box(
                                    modifier = Modifier.graphicsLayer { this.alpha = pressAlpha.value }.padding(
                                        horizontal = GlassNavigationBarDefaults.IndicatorOverhang,
                                        vertical = GlassNavigationBarDefaults.ContentPaddingVertical,
                                    ),
                                ) {
                                    GlassBarItemContent(item, tint, labelSize, iconGeneration)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
