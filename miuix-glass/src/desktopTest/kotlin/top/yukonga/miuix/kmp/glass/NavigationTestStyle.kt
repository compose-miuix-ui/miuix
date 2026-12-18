// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.style.MiuixStyle

/** A navigation [MiuixStyle] fixing the given destination tints and indicator fills. */
internal fun navigationTestStyle(
    indicator: Color? = null,
    indicatorPressed: Color? = null,
    selected: Color? = null,
    unselected: Color? = null,
): MiuixStyle = MiuixStyle {
    part(GlassNavigationBarDefaults.ItemPart) {
        if (unselected != null) contentColor(unselected)
        if (selected != null) {
            selected {
                contentColor(selected)
            }
        }
    }
    part(GlassNavigationBarDefaults.IndicatorPart) {
        if (indicator != null) background(indicator)
        if (indicatorPressed != null) {
            pressed {
                background(indicatorPressed)
            }
        }
    }
}
