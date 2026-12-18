// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class)

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.StyleProperty
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.style.MiuixStyleResolver

/**
 * A [CornerSize] read from a host's resolved `style` while the shape is laid out or drawn, so a
 * custom surface follows `style = MiuixStyle { cornerRadius(...) }` without recomposing.
 * Without a [resolver], [fallback] is used.
 */
internal class StyleCornerSize(
    private val resolver: MiuixStyleResolver?,
    private val property: StyleProperty<Dp>,
    private val fallback: Dp,
) : CornerSize {
    private var last: Dp = fallback

    override fun toPx(shapeSize: Size, density: Density): Float {
        val radius = resolver?.resolve(last) { property.value }?.also { last = it } ?: fallback
        return with(density) { radius.toPx() }
    }

    override fun equals(other: Any?): Boolean = other is StyleCornerSize &&
        resolver == other.resolver &&
        property == other.property &&
        fallback == other.fallback

    override fun hashCode(): Int {
        var result = resolver?.hashCode() ?: 0
        result = 31 * result + property.hashCode()
        result = 31 * result + fallback.hashCode()
        return result
    }

    override fun toString(): String = "StyleCornerSize(fallback=$fallback)"
}

/** Root resolver of the bottom sheet whose surface slot is being composed. */
internal val LocalBottomSheetStyleResolver = compositionLocalOf<MiuixStyleResolver?> { null }
