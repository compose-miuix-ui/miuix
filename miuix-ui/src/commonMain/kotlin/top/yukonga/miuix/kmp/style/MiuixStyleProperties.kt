// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class)

package top.yukonga.miuix.kmp.style

import androidx.compose.animation.core.SpringSpec
import androidx.compose.foundation.style.Breadth
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.ProvidableStyleProperty
import androidx.compose.foundation.style.Shadows
import androidx.compose.foundation.style.StyleProperty
import androidx.compose.foundation.style.StyleStateKey
import androidx.compose.foundation.style.styleLocalOf
import androidx.compose.foundation.style.stylePropertyOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.interfaces.ExperimentalStyleApi
import top.yukonga.miuix.kmp.squircle.SquircleDefaults

/**
 * Default animation specs used by [MiuixStyleScope.animate] blocks.
 */
@ExperimentalStyleApi
object MiuixStyleMotion {
    val Default: SpringSpec<Float> = folmeSpring(damping = 0.99f, response = 0.25f)
    val PressEnter: SpringSpec<Float> = folmeSpring(damping = 0.99f, response = 0.15f)
    val PressExit: SpringSpec<Float> = folmeSpring(damping = 0.99f, response = 0.30f)
    val HoverEnter: SpringSpec<Float> = folmeSpring(damping = 1.0f, response = 0.60f)
    val HoverExit: SpringSpec<Float> = folmeSpring(damping = 0.96f, response = 0.20f)
}

/**
 * Core [StyleProperty] and [StyleStateKey] definitions owned by the Miuix design system.
 *
 * Defining properties at the Miuix layer keeps Miuix decoupled from deprecated Foundation
 * predefined style properties and lets Miuix render styles directly through `miuix-squircle`
 * and Miuix theme tokens without recomposition.
 */
@ExperimentalStyleApi
object MiuixStyleProperties {
    // Surface & shape
    val Background: ProvidableStyleProperty<Fill> = stylePropertyOf("miuix.background") { Fill.None }
    val Foreground: ProvidableStyleProperty<Fill> = stylePropertyOf("miuix.foreground") { Fill.None }
    val CornerTopStart: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.cornerTopStart") { 0.dp }
    val CornerTopEnd: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.cornerTopEnd") { 0.dp }
    val CornerBottomEnd: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.cornerBottomEnd") { 0.dp }
    val CornerBottomStart: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.cornerBottomStart") { 0.dp }
    val SquircleExtension: ProvidableStyleProperty<Float> =
        stylePropertyOf("miuix.squircleExtension") { SquircleDefaults.Extension }
    val Clip: ProvidableStyleProperty<Boolean> = stylePropertyOf("miuix.clip") { true }
    val BorderWidth: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.borderWidth") { 0.dp }
    val BorderFill: ProvidableStyleProperty<Fill> = stylePropertyOf("miuix.borderFill") { Fill.None }
    val DropShadow: ProvidableStyleProperty<Shadows> = stylePropertyOf("miuix.dropShadow") { Shadows.None }

    // Layout & spacing
    val ContentPaddingStart: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.contentPaddingStart") { Dp.Unspecified }
    val ContentPaddingEnd: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.contentPaddingEnd") { Dp.Unspecified }
    val ContentPaddingTop: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.contentPaddingTop") { Dp.Unspecified }
    val ContentPaddingBottom: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.contentPaddingBottom") { Dp.Unspecified }

    val ExternalPaddingStart: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.externalPaddingStart") { Dp.Unspecified }
    val ExternalPaddingEnd: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.externalPaddingEnd") { Dp.Unspecified }
    val ExternalPaddingTop: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.externalPaddingTop") { Dp.Unspecified }
    val ExternalPaddingBottom: ProvidableStyleProperty<Dp> =
        stylePropertyOf("miuix.externalPaddingBottom") { Dp.Unspecified }

    val Width: ProvidableStyleProperty<Breadth> = stylePropertyOf("miuix.width") { Breadth.None }
    val Height: ProvidableStyleProperty<Breadth> = stylePropertyOf("miuix.height") { Breadth.None }
    val MinWidth: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.minWidth") { Dp.Unspecified }
    val MaxWidth: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.maxWidth") { Dp.Unspecified }
    val MinHeight: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.minHeight") { Dp.Unspecified }
    val MaxHeight: ProvidableStyleProperty<Dp> = stylePropertyOf("miuix.maxHeight") { Dp.Unspecified }

    // Graphics layer transforms
    val Alpha: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.alpha") { 1f }
    val ScaleX: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.scaleX") { 1f }
    val ScaleY: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.scaleY") { 1f }
    val TranslationX: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.translationX") { 0f }
    val TranslationY: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.translationY") { 0f }
    val RotationX: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.rotationX") { 0f }
    val RotationY: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.rotationY") { 0f }
    val RotationZ: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.rotationZ") { 0f }
    val TransformOriginX: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.transformOriginX") { 0.5f }
    val TransformOriginY: ProvidableStyleProperty<Float> = stylePropertyOf("miuix.transformOriginY") { 0.5f }

    // Tree-inheriting style locals
    val ContentColor: ProvidableStyleProperty<Color> = styleLocalOf("miuix.contentColor") { Color.Unspecified }

    // Custom Miuix style states
    val HoldDownStateKey: StyleStateKey<Boolean> = StyleStateKey(false)
    val DraggingStateKey: StyleStateKey<Boolean> = StyleStateKey(false)

    internal val GraphicsLayerPropertySet: Set<StyleProperty<*>> = setOf(
        Alpha,
        ScaleX,
        ScaleY,
        TranslationX,
        TranslationY,
        RotationX,
        RotationY,
        RotationZ,
        TransformOriginX,
        TransformOriginY,
    )

    internal val PlacementPropertySet: Set<StyleProperty<*>> = setOf(
        Width,
        Height,
        MinWidth,
        MaxWidth,
        MinHeight,
        MaxHeight,
    )
}
