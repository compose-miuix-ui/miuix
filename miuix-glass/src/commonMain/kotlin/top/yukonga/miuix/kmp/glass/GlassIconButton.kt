// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.internal.GlassHeaderContext
import top.yukonga.miuix.kmp.glass.internal.LocalGlassHeaderContext
import top.yukonga.miuix.kmp.glass.internal.LocalGlassTopAppBarButtonProgress
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.material.withUnderlayBlur
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape
import top.yukonga.miuix.kmp.utils.MiuixIndication

/**
 * A round glass icon button that inherits material and motion inside [GlassTopAppBar] or
 * [GlassBottomSheet].
 *
 * @param onClick Called when the button is tapped.
 * @param backdrop Optional backdrop. Inside a glass header, the button inherits the header
 *   backdrop; elsewhere `null` uses [fill].
 * @param modifier Modifier applied to the button.
 * @param inheritTopBarMaterial Whether to inherit the header's backdrop and underlay material. When
 *   false, use the button's own material over [backdrop], falling back to the header's backdrop.
 * @param surfaceAlpha Opacity multiplier for the pill colour layers and stroke.
 * @param style Glass style forwarded to the renderer.
 * @param material Explicit button material. `null` inherits the header material when
 *   [inheritTopBarMaterial] is true, otherwise uses [GlassTopAppBarDefaults.buttonMaterial].
 *   An inherited header underlay contributes its blur to an explicit material.
 * @param size Button diameter.
 * @param shape Button silhouette.
 * @param shadow Shadow beneath the button; `null` disables it.
 * @param stroke Optional bloom stroke.
 * @param content Button content.
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inheritTopBarMaterial: Boolean = true,
    backdrop: Backdrop? = null,
    surfaceAlpha: Float = 1f,
    style: GlassStyle = LocalGlassHeaderContext.current?.style ?: GlassDefaults.Style,
    material: GlassMaterial? = null,
    size: Dp = LocalGlassHeaderContext.current?.size ?: GlassTopAppBarDefaults.ButtonSize,
    shape: GlassShape = LocalGlassHeaderContext.current?.shape ?: remember(size) { GlassShape(size / 2) },
    fill: Color = LocalGlassHeaderContext.current?.fill ?: GlassTopAppBarDefaults.buttonFill(),
    stroke: EdgeStroke? = LocalGlassHeaderContext.current.let { if (it != null) it.stroke else GlassTopAppBarDefaults.buttonStroke() },
    shadow: GlassShadow? = LocalGlassHeaderContext.current.let { if (it != null) it.shadow else GlassShadows.Regular },
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val headerContext = LocalGlassHeaderContext.current
    val buttonProgress = LocalGlassTopAppBarButtonProgress.current
    val transitionModifier = if (buttonProgress != null) {
        val density = LocalDensity.current
        val shadowOutsets = remember(density, shadow) { with(density) { barTransitionOutsets(shadow) } }
        Modifier.graphicsLayer {
            val progress = buttonProgress.value.coerceIn(0f, 1f)
            val scale = GlassMotion.NAV_HIDE_SCALE + (1f - GlassMotion.NAV_HIDE_SCALE) * progress
            scaleX = scale
            scaleY = scale
            val blur = ((1f - progress) * GlassMotion.NAV_HIDE_BLUR_DP).dp.toPx()
            renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
            outsets = if (progress < 1f) shadowOutsets else LayerOutsets.Zero
        }
    } else {
        Modifier
    }
    val usesHeaderButtonBackdrop = headerContext?.onButtonBackdropConsumerChange != null &&
        (inheritTopBarMaterial || backdrop == null)
    DisposableEffect(headerContext, usesHeaderButtonBackdrop) {
        val callback = if (usesHeaderButtonBackdrop) headerContext.onButtonBackdropConsumerChange else null
        callback?.invoke(1)
        onDispose { callback?.invoke(-1) }
    }
    val materialContext = headerContext.takeIf { inheritTopBarMaterial }
    GlassButtonSurface(
        backdrop = materialContext?.buttonBackdrop ?: backdrop ?: headerContext?.buttonBackdrop,
        surfaceAlpha = surfaceAlpha * (headerContext?.alpha ?: 1f),
        style = style,
        material = remember(material, materialContext?.buttonUnderlayMaterial) {
            material?.withUnderlayBlur(materialContext?.buttonUnderlayMaterial)
        } ?: materialContext?.material ?: GlassTopAppBarDefaults.buttonMaterial(),
        underlayMaterial = materialContext?.buttonUnderlayMaterial,
        shape = shape,
        size = size,
        fill = fill,
        stroke = stroke,
        shadow = shadow,
        headerContext = headerContext,
        interactionSource = interactionSource,
        modifier = modifier.then(transitionModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        content = content,
    )
}

// foldIn reads the anchor marker. Only the root Box applies the modifier.
@Composable
@Suppress("ktlint:compose:modifier-reused-check")
internal fun GlassButtonSurface(
    backdrop: Backdrop?,
    surfaceAlpha: Float,
    style: GlassStyle,
    material: GlassMaterial,
    underlayMaterial: GlassMaterial?,
    fill: Color,
    shape: GlassShape,
    size: Dp,
    stroke: EdgeStroke?,
    shadow: GlassShadow?,
    modifier: Modifier = Modifier,
    interactionSource: InteractionSource? = null,
    headerContext: GlassHeaderContext? = null,
    content: @Composable () -> Unit,
) {
    val surfaceShape = rememberSquircleShape(shape)
    val popupAnchor = modifier.foldIn<GlassPopupAnchor?>(null) { found, element ->
        if (element is GlassPopupAnchorElement) element.anchor else found
    }
    DisposableEffect(popupAnchor) {
        onDispose { popupAnchor?.surface = null }
    }
    val progress = headerContext?.materialProgress
    val keepMaterial = headerContext?.keepMaterial ?: true
    val shadowAlpha = remember(surfaceAlpha, progress) {
        { surfaceAlpha * (progress?.value ?: 1f) }
    }
    val opacity = surfaceAlpha.coerceIn(0f, 1f)
    val runtimeShaderSupported = isRuntimeShaderSupported()
    val effectiveBackdrop = backdrop?.takeIf { runtimeShaderSupported }
    val anchorSurface = if (popupAnchor != null) {
        remember(effectiveBackdrop, style, material, underlayMaterial, stroke, fill, shadow) {
            GlassAnchorSurface(effectiveBackdrop, style, material, underlayMaterial, stroke, fill, shadow)
        }
    } else {
        null
    }
    SideEffect {
        val anchor = popupAnchor ?: return@SideEffect
        anchor.surface = anchorSurface
        anchor.surfaceProgress = progress
        anchor.surfaceMaterialAlpha = opacity
        anchor.surfaceFloating = headerContext?.floating ?: true
    }
    val pressedOverlay = GlassTopAppBarDefaults.buttonPressedOverlay()

    Box(
        modifier = modifier
            .size(size)
            .glassShadow(surfaceShape, shadow, shadowAlpha),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    alpha = progress?.value ?: 1f
                    if (effectiveBackdrop == null) {
                        this.shape = surfaceShape
                        clip = true
                        if (runtimeShaderSupported) compositingStrategy = CompositingStrategy.Offscreen
                    }
                }
                .then(
                    if (effectiveBackdrop != null) {
                        if (underlayMaterial != null) {
                            Modifier.glassOnActionBar(
                                backdrop = effectiveBackdrop,
                                shape = surfaceShape,
                                style = style,
                                alpha = opacity,
                                material = material,
                                underlayMaterial = underlayMaterial,
                                stroke = stroke.takeIf { keepMaterial },
                                enabled = keepMaterial,
                            )
                        } else {
                            Modifier.glass(
                                backdrop = effectiveBackdrop,
                                shape = surfaceShape,
                                style = style,
                                alpha = opacity,
                                material = material,
                                stroke = stroke.takeIf { keepMaterial },
                                enabled = keepMaterial,
                                shading = false,
                            )
                        }
                    } else {
                        Modifier
                            .background(fill.copy(alpha = fill.alpha * opacity))
                            .drawWithContent {
                                drawContent()
                                if (stroke != null && keepMaterial) {
                                    drawEdgeStroke(surfaceShape, stroke, opacity)
                                }
                            }
                    },
                ),
        )
        if (interactionSource != null) {
            val indication = remember(pressedOverlay) {
                MiuixIndication(
                    color = pressedOverlay.copy(alpha = 1f),
                    pressAlpha = pressedOverlay.alpha,
                    hoverAlpha = 0f,
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(surfaceShape)
                    .indication(interactionSource, indication),
            )
        }
        content()
    }
}
