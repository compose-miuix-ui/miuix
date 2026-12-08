// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class)

package top.yukonga.miuix.kmp.style

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.style.Breadth
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.ProvidableStyleProperty
import androidx.compose.foundation.style.Shadows
import androidx.compose.foundation.style.checked
import androidx.compose.foundation.style.disabled
import androidx.compose.foundation.style.focused
import androidx.compose.foundation.style.hovered
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.selected
import androidx.compose.foundation.style.state
import androidx.compose.foundation.style.triStateToggleIndeterminate
import androidx.compose.foundation.style.triStateToggleOff
import androidx.compose.foundation.style.triStateToggleOn
import androidx.compose.runtime.CompositionLocalAccessorScope
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.LocalColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalColors
import top.yukonga.miuix.kmp.theme.LocalTextStyles
import top.yukonga.miuix.kmp.theme.TextStyles

/**
 * DSL scope marker preventing accidental outer-scope calls inside nested [MiuixStyle] blocks.
 */
@DslMarker
annotation class MiuixStyleDsl

/**
 * Identifies a named sub-part inside a compound Miuix component (such as a `Switch`'s thumb)
 * so parent styles and theme overrides can customize individual sub-parts via [MiuixStyleScope.part].
 */
@Immutable
class MiuixStylePartKey(val label: String) {
    override fun toString(): String = "MiuixStylePartKey($label)"
}

/**
 * A declarative, state-aware style recipe for Miuix components.
 *
 * [MiuixStyle] values are resolved outside composition via Compose Foundation's `StyleResolver`.
 * Reading [MiuixStyleScope.colors], [MiuixStyleScope.textStyles], or interactive states
 * (`pressed`, `hovered`, `focused`, `disabled`, `checked`, `selected`, `triStateToggle*`,
 * `holdDown`, `dragging`) inside a [MiuixStyle] updates layout and drawing without recomposing
 * the component.
 */
fun interface MiuixStyle {
    fun MiuixStyleScope.applyStyle()

    companion object : MiuixStyle {
        override fun MiuixStyleScope.applyStyle() = Unit
    }
}

/**
 * Merges [this] style with [other], where properties set in [other] override properties set in [this].
 */
infix fun MiuixStyle.then(other: MiuixStyle): MiuixStyle = when {
    this === MiuixStyle -> other
    other === MiuixStyle -> this
    else -> DualMiuixStyle(this, other)
}

/**
 * Combines multiple [MiuixStyle] values from left to right; later styles override earlier ones.
 */
fun MiuixStyle(vararg styles: MiuixStyle): MiuixStyle {
    var count = 0
    var single: MiuixStyle = MiuixStyle
    for (style in styles) {
        if (style !== MiuixStyle) {
            single = style
            count++
        }
    }
    return when (count) {
        0 -> MiuixStyle
        1 -> single
        else -> CombinedMiuixStyle(styles.filter { it !== MiuixStyle })
    }
}

/**
 * Converts a [MiuixStyle] into Foundation's [CommonStyle] for resolution by a `StyleResolver`.
 */
@ExperimentalFoundationStyleApi
fun MiuixStyle.toCommonStyle(): CommonStyle = if (this === MiuixStyle) {
    CommonStyle
} else {
    MiuixCommonStyleAdapter(this)
}

internal fun MiuixStyle.toInternalCommonStyle(): CommonStyle = toCommonStyle()

internal fun MiuixStyle.toPartCommonStyle(partKey: MiuixStylePartKey): CommonStyle = if (this === MiuixStyle) {
    CommonStyle
} else {
    MiuixPartCommonStyleAdapter(this, partKey)
}

private data class DualMiuixStyle(
    val first: MiuixStyle,
    val second: MiuixStyle,
) : MiuixStyle {
    override fun MiuixStyleScope.applyStyle() {
        with(first) { applyStyle() }
        with(second) { applyStyle() }
    }
}

private data class CombinedMiuixStyle(
    val styles: List<MiuixStyle>,
) : MiuixStyle {
    override fun MiuixStyleScope.applyStyle() {
        for (i in styles.indices) {
            with(styles[i]) { applyStyle() }
        }
    }
}

private data class MiuixCommonStyleAdapter(
    val style: MiuixStyle,
) : CommonStyle {
    override fun CommonStyleScope.applyStyle() {
        val scope = MiuixStyleScopeImpl(this, extractingPart = null)
        with(style) { scope.applyStyle() }
    }
}

private data class MiuixPartCommonStyleAdapter(
    val style: MiuixStyle,
    val partKey: MiuixStylePartKey,
) : CommonStyle {
    override fun CommonStyleScope.applyStyle() {
        val scope = MiuixStyleScopeImpl(this, extractingPart = partKey)
        with(style) { scope.applyStyle() }
    }
}

/**
 * Receiver scope for defining [MiuixStyle] recipes.
 */
@MiuixStyleDsl
interface MiuixStyleScope :
    Density,
    CompositionLocalAccessorScope {
    /** Current Miuix [Colors] resolved from `LocalColors` without causing composition reads. */
    val colors: Colors
        get() = LocalColors.currentValue

    /** Current Miuix [TextStyles] resolved from `LocalTextStyles`. */
    val textStyles: TextStyles
        get() = LocalTextStyles.currentValue

    /** Current [ColorSchemeMode] resolved from `LocalColorSchemeMode`. */
    val colorSchemeMode: ColorSchemeMode?
        get() = LocalColorSchemeMode.currentValue

    /** Whether a Monet dynamic color scheme is currently active. */
    val isDynamicColor: Boolean
        get() = when (colorSchemeMode) {
            ColorSchemeMode.MonetSystem,
            ColorSchemeMode.MonetLight,
            ColorSchemeMode.MonetDark,
            -> true

            else -> false
        }

    /** Low-level escape hatch to provide custom Foundation style properties. */
    @ExperimentalFoundationStyleApi
    fun <T> ProvidableStyleProperty<T>.provide(value: T)

    // Surface & shape
    fun background(color: Color) {
        MiuixStyleProperties.Background.provide(Fill(color))
    }

    fun background(brush: Brush) {
        MiuixStyleProperties.Background.provide(Fill(brush))
    }

    fun foreground(color: Color) {
        MiuixStyleProperties.Foreground.provide(Fill(color))
    }

    fun foreground(brush: Brush) {
        MiuixStyleProperties.Foreground.provide(Fill(brush))
    }

    fun contentColor(color: Color) {
        MiuixStyleProperties.ContentColor.provide(color)
    }

    fun cornerRadius(radius: Dp) {
        MiuixStyleProperties.CornerTopStart.provide(radius)
        MiuixStyleProperties.CornerTopEnd.provide(radius)
        MiuixStyleProperties.CornerBottomEnd.provide(radius)
        MiuixStyleProperties.CornerBottomStart.provide(radius)
    }

    fun cornerRadius(
        topStart: Dp = 0.dp,
        topEnd: Dp = 0.dp,
        bottomEnd: Dp = 0.dp,
        bottomStart: Dp = 0.dp,
    ) {
        MiuixStyleProperties.CornerTopStart.provide(topStart)
        MiuixStyleProperties.CornerTopEnd.provide(topEnd)
        MiuixStyleProperties.CornerBottomEnd.provide(bottomEnd)
        MiuixStyleProperties.CornerBottomStart.provide(bottomStart)
    }

    fun squircleExtension(extension: Float) {
        MiuixStyleProperties.SquircleExtension.provide(extension)
    }

    fun clip(clip: Boolean) {
        MiuixStyleProperties.Clip.provide(clip)
    }

    fun border(width: Dp, color: Color) {
        MiuixStyleProperties.BorderWidth.provide(width)
        MiuixStyleProperties.BorderFill.provide(Fill(color))
    }

    fun border(width: Dp, brush: Brush) {
        MiuixStyleProperties.BorderWidth.provide(width)
        MiuixStyleProperties.BorderFill.provide(Fill(brush))
    }

    fun borderWidth(width: Dp) {
        MiuixStyleProperties.BorderWidth.provide(width)
    }

    fun borderColor(color: Color) {
        MiuixStyleProperties.BorderFill.provide(Fill(color))
    }

    fun dropShadow(shadow: Shadow) {
        MiuixStyleProperties.DropShadow.provide(Shadows(shadow))
    }

    fun dropShadow(vararg shadows: Shadow) {
        MiuixStyleProperties.DropShadow.provide(Shadows(*shadows))
    }

    // Padding
    fun contentPadding(all: Dp) {
        MiuixStyleProperties.ContentPaddingStart.provide(all)
        MiuixStyleProperties.ContentPaddingEnd.provide(all)
        MiuixStyleProperties.ContentPaddingTop.provide(all)
        MiuixStyleProperties.ContentPaddingBottom.provide(all)
    }

    fun contentPadding(horizontal: Dp = Dp.Unspecified, vertical: Dp = Dp.Unspecified) {
        if (horizontal != Dp.Unspecified) {
            MiuixStyleProperties.ContentPaddingStart.provide(horizontal)
            MiuixStyleProperties.ContentPaddingEnd.provide(horizontal)
        }
        if (vertical != Dp.Unspecified) {
            MiuixStyleProperties.ContentPaddingTop.provide(vertical)
            MiuixStyleProperties.ContentPaddingBottom.provide(vertical)
        }
    }

    fun contentPadding(
        start: Dp = Dp.Unspecified,
        top: Dp = Dp.Unspecified,
        end: Dp = Dp.Unspecified,
        bottom: Dp = Dp.Unspecified,
    ) {
        if (start != Dp.Unspecified) MiuixStyleProperties.ContentPaddingStart.provide(start)
        if (top != Dp.Unspecified) MiuixStyleProperties.ContentPaddingTop.provide(top)
        if (end != Dp.Unspecified) MiuixStyleProperties.ContentPaddingEnd.provide(end)
        if (bottom != Dp.Unspecified) MiuixStyleProperties.ContentPaddingBottom.provide(bottom)
    }

    fun contentPadding(paddingValues: PaddingValues) {
        val direction = LocalLayoutDirection.currentValue
        val start = if (direction == LayoutDirection.Rtl) {
            paddingValues.calculateRightPadding(direction)
        } else {
            paddingValues.calculateLeftPadding(direction)
        }
        val end = if (direction == LayoutDirection.Rtl) {
            paddingValues.calculateLeftPadding(direction)
        } else {
            paddingValues.calculateRightPadding(direction)
        }
        MiuixStyleProperties.ContentPaddingStart.provide(start)
        MiuixStyleProperties.ContentPaddingTop.provide(paddingValues.calculateTopPadding())
        MiuixStyleProperties.ContentPaddingEnd.provide(end)
        MiuixStyleProperties.ContentPaddingBottom.provide(paddingValues.calculateBottomPadding())
    }

    fun externalPadding(all: Dp) {
        MiuixStyleProperties.ExternalPaddingStart.provide(all)
        MiuixStyleProperties.ExternalPaddingEnd.provide(all)
        MiuixStyleProperties.ExternalPaddingTop.provide(all)
        MiuixStyleProperties.ExternalPaddingBottom.provide(all)
    }

    fun externalPadding(horizontal: Dp = Dp.Unspecified, vertical: Dp = Dp.Unspecified) {
        if (horizontal != Dp.Unspecified) {
            MiuixStyleProperties.ExternalPaddingStart.provide(horizontal)
            MiuixStyleProperties.ExternalPaddingEnd.provide(horizontal)
        }
        if (vertical != Dp.Unspecified) {
            MiuixStyleProperties.ExternalPaddingTop.provide(vertical)
            MiuixStyleProperties.ExternalPaddingBottom.provide(vertical)
        }
    }

    fun externalPadding(
        start: Dp = Dp.Unspecified,
        top: Dp = Dp.Unspecified,
        end: Dp = Dp.Unspecified,
        bottom: Dp = Dp.Unspecified,
    ) {
        if (start != Dp.Unspecified) MiuixStyleProperties.ExternalPaddingStart.provide(start)
        if (top != Dp.Unspecified) MiuixStyleProperties.ExternalPaddingTop.provide(top)
        if (end != Dp.Unspecified) MiuixStyleProperties.ExternalPaddingEnd.provide(end)
        if (bottom != Dp.Unspecified) MiuixStyleProperties.ExternalPaddingBottom.provide(bottom)
    }

    // Sizing
    fun width(width: Dp) {
        MiuixStyleProperties.Width.provide(Breadth(width))
    }

    fun width(fraction: Float) {
        MiuixStyleProperties.Width.provide(Breadth(fraction))
    }

    fun height(height: Dp) {
        MiuixStyleProperties.Height.provide(Breadth(height))
    }

    fun height(fraction: Float) {
        MiuixStyleProperties.Height.provide(Breadth(fraction))
    }

    fun size(size: Dp) {
        width(size)
        height(size)
    }

    fun size(width: Dp, height: Dp) {
        width(width)
        height(height)
    }

    fun minWidth(width: Dp) {
        MiuixStyleProperties.MinWidth.provide(width)
    }

    fun minHeight(height: Dp) {
        MiuixStyleProperties.MinHeight.provide(height)
    }

    fun minSize(width: Dp = Dp.Unspecified, height: Dp = Dp.Unspecified) {
        if (width != Dp.Unspecified) MiuixStyleProperties.MinWidth.provide(width)
        if (height != Dp.Unspecified) MiuixStyleProperties.MinHeight.provide(height)
    }

    fun maxWidth(width: Dp) {
        MiuixStyleProperties.MaxWidth.provide(width)
    }

    fun maxHeight(height: Dp) {
        MiuixStyleProperties.MaxHeight.provide(height)
    }

    // Transforms
    fun alpha(alpha: Float) {
        MiuixStyleProperties.Alpha.provide(alpha)
    }

    fun scale(scale: Float) {
        MiuixStyleProperties.ScaleX.provide(scale)
        MiuixStyleProperties.ScaleY.provide(scale)
    }

    fun scale(scaleX: Float = 1f, scaleY: Float = 1f) {
        MiuixStyleProperties.ScaleX.provide(scaleX)
        MiuixStyleProperties.ScaleY.provide(scaleY)
    }

    fun translation(x: Float = 0f, y: Float = 0f) {
        MiuixStyleProperties.TranslationX.provide(x)
        MiuixStyleProperties.TranslationY.provide(y)
    }

    fun rotationX(degrees: Float) {
        MiuixStyleProperties.RotationX.provide(degrees)
    }

    fun rotationY(degrees: Float) {
        MiuixStyleProperties.RotationY.provide(degrees)
    }

    fun rotationZ(degrees: Float) {
        MiuixStyleProperties.RotationZ.provide(degrees)
    }

    fun transformOrigin(pivotFractionX: Float, pivotFractionY: Float) {
        MiuixStyleProperties.TransformOriginX.provide(pivotFractionX)
        MiuixStyleProperties.TransformOriginY.provide(pivotFractionY)
    }

    // Interactive states
    fun pressed(block: MiuixStyleScope.() -> Unit)
    fun hovered(block: MiuixStyleScope.() -> Unit)
    fun focused(block: MiuixStyleScope.() -> Unit)
    fun disabled(block: MiuixStyleScope.() -> Unit)
    fun selected(block: MiuixStyleScope.() -> Unit)
    fun checked(block: MiuixStyleScope.() -> Unit)
    fun triStateToggleOn(block: MiuixStyleScope.() -> Unit)
    fun triStateToggleOff(block: MiuixStyleScope.() -> Unit)
    fun triStateToggleIndeterminate(block: MiuixStyleScope.() -> Unit)
    fun holdDown(block: MiuixStyleScope.() -> Unit)
    fun dragging(block: MiuixStyleScope.() -> Unit)

    // Animations
    fun animate(
        spec: AnimationSpec<Float> = MiuixStyleMotion.Default,
        block: MiuixStyleScope.() -> Unit,
    ) = animate(toSpec = spec, fromSpec = spec, block = block)

    fun animate(
        toSpec: AnimationSpec<Float>,
        fromSpec: AnimationSpec<Float>,
        block: MiuixStyleScope.() -> Unit,
    )

    // Compound component sub-part styling
    fun part(key: MiuixStylePartKey, style: MiuixStyle)

    fun part(key: MiuixStylePartKey, block: MiuixStyleScope.() -> Unit) = part(key, MiuixStyle(block))
}

private class MiuixStyleScopeImpl(
    private val delegate: CommonStyleScope,
    private var extractingPart: MiuixStylePartKey? = null,
) : MiuixStyleScope,
    Density by delegate,
    CompositionLocalAccessorScope by delegate {

    override fun <T> ProvidableStyleProperty<T>.provide(value: T) {
        if (extractingPart == null) {
            with(delegate) { provide(value) }
        }
    }

    override fun pressed(block: MiuixStyleScope.() -> Unit) {
        delegate.pressed { block() }
    }

    override fun hovered(block: MiuixStyleScope.() -> Unit) {
        delegate.hovered { block() }
    }

    override fun focused(block: MiuixStyleScope.() -> Unit) {
        delegate.focused { block() }
    }

    override fun disabled(block: MiuixStyleScope.() -> Unit) {
        delegate.disabled { block() }
    }

    override fun selected(block: MiuixStyleScope.() -> Unit) {
        delegate.selected { block() }
    }

    override fun checked(block: MiuixStyleScope.() -> Unit) {
        delegate.checked { block() }
    }

    override fun triStateToggleOn(block: MiuixStyleScope.() -> Unit) {
        delegate.triStateToggleOn { block() }
    }

    override fun triStateToggleOff(block: MiuixStyleScope.() -> Unit) {
        delegate.triStateToggleOff { block() }
    }

    override fun triStateToggleIndeterminate(block: MiuixStyleScope.() -> Unit) {
        delegate.triStateToggleIndeterminate { block() }
    }

    override fun holdDown(block: MiuixStyleScope.() -> Unit) {
        delegate.state(MiuixStyleProperties.HoldDownStateKey) { block() }
    }

    override fun dragging(block: MiuixStyleScope.() -> Unit) {
        delegate.state(MiuixStyleProperties.DraggingStateKey) { block() }
    }

    override fun animate(
        toSpec: AnimationSpec<Float>,
        fromSpec: AnimationSpec<Float>,
        block: MiuixStyleScope.() -> Unit,
    ) {
        delegate.animate(toSpec = toSpec, fromSpec = fromSpec) { block() }
    }

    override fun part(key: MiuixStylePartKey, style: MiuixStyle) {
        val current = extractingPart
        if (current != null && current == key) {
            extractingPart = null
            try {
                with(style) { applyStyle() }
            } finally {
                extractingPart = current
            }
        }
    }
}
