// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Apple's system color palette (accent colors, grays, labels, fills, separators and backgrounds),
 * as published in the Human Interface Guidelines, in light and dark variants.
 *
 * Names follow the platform's semantic names so they are easy to look up. Values are plain colors;
 * no Apple assets are involved.
 */
@Immutable
class AppleSystemColors(
    // Accents
    val red: Color,
    val orange: Color,
    val yellow: Color,
    val green: Color,
    val mint: Color,
    val teal: Color,
    val cyan: Color,
    val blue: Color,
    val indigo: Color,
    val purple: Color,
    val pink: Color,
    val brown: Color,
    // Grays
    val gray: Color,
    val gray2: Color,
    val gray3: Color,
    val gray4: Color,
    val gray5: Color,
    val gray6: Color,
    // Labels
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val quaternaryLabel: Color,
    val placeholderText: Color,
    val link: Color,
    // Separators
    val separator: Color,
    val opaqueSeparator: Color,
    // Fills
    val fill: Color,
    val secondaryFill: Color,
    val tertiaryFill: Color,
    val quaternaryFill: Color,
    // Backgrounds
    val systemBackground: Color,
    val secondarySystemBackground: Color,
    val tertiarySystemBackground: Color,
    // Grouped backgrounds (inset grouped lists)
    val systemGroupedBackground: Color,
    val secondarySystemGroupedBackground: Color,
    val tertiarySystemGroupedBackground: Color,
) {
    companion object {
        val Light = AppleSystemColors(
            red = Color(0xFFFF3B30),
            orange = Color(0xFFFF9500),
            yellow = Color(0xFFFFCC00),
            green = Color(0xFF34C759),
            mint = Color(0xFF00C7BE),
            teal = Color(0xFF30B0C7),
            cyan = Color(0xFF32ADE6),
            blue = Color(0xFF007AFF),
            indigo = Color(0xFF5856D6),
            purple = Color(0xFFAF52DE),
            pink = Color(0xFFFF2D55),
            brown = Color(0xFFA2845E),
            gray = Color(0xFF8E8E93),
            gray2 = Color(0xFFAEAEB2),
            gray3 = Color(0xFFC7C7CC),
            gray4 = Color(0xFFD1D1D6),
            gray5 = Color(0xFFE5E5EA),
            gray6 = Color(0xFFF2F2F7),
            label = Color(0xFF000000),
            secondaryLabel = Color(0x993C3C43),
            tertiaryLabel = Color(0x4D3C3C43),
            quaternaryLabel = Color(0x2E3C3C43),
            placeholderText = Color(0x4D3C3C43),
            link = Color(0xFF007AFF),
            separator = Color(0x4A3C3C43),
            opaqueSeparator = Color(0xFFC6C6C8),
            fill = Color(0x33787880),
            secondaryFill = Color(0x29787880),
            tertiaryFill = Color(0x1F767680),
            quaternaryFill = Color(0x14747480),
            systemBackground = Color(0xFFFFFFFF),
            secondarySystemBackground = Color(0xFFF2F2F7),
            tertiarySystemBackground = Color(0xFFFFFFFF),
            systemGroupedBackground = Color(0xFFF2F2F7),
            secondarySystemGroupedBackground = Color(0xFFFFFFFF),
            tertiarySystemGroupedBackground = Color(0xFFF2F2F7),
        )

        val Dark = AppleSystemColors(
            red = Color(0xFFFF453A),
            orange = Color(0xFFFF9F0A),
            yellow = Color(0xFFFFD60A),
            green = Color(0xFF30D158),
            mint = Color(0xFF63E6E2),
            teal = Color(0xFF40C8E0),
            cyan = Color(0xFF64D2FF),
            blue = Color(0xFF0A84FF),
            indigo = Color(0xFF5E5CE6),
            purple = Color(0xFFBF5AF2),
            pink = Color(0xFFFF375F),
            brown = Color(0xFFAC8E68),
            gray = Color(0xFF8E8E93),
            gray2 = Color(0xFF636366),
            gray3 = Color(0xFF48484A),
            gray4 = Color(0xFF3A3A3C),
            gray5 = Color(0xFF2C2C2E),
            gray6 = Color(0xFF1C1C1E),
            label = Color(0xFFFFFFFF),
            secondaryLabel = Color(0x99EBEBF5),
            tertiaryLabel = Color(0x4DEBEBF5),
            quaternaryLabel = Color(0x29EBEBF5),
            placeholderText = Color(0x4DEBEBF5),
            link = Color(0xFF0984FF),
            separator = Color(0x99545458),
            opaqueSeparator = Color(0xFF38383A),
            fill = Color(0x5C787880),
            secondaryFill = Color(0x52787880),
            tertiaryFill = Color(0x3D767680),
            quaternaryFill = Color(0x2E747480),
            systemBackground = Color(0xFF000000),
            secondarySystemBackground = Color(0xFF1C1C1E),
            tertiarySystemBackground = Color(0xFF2C2C2E),
            systemGroupedBackground = Color(0xFF000000),
            secondarySystemGroupedBackground = Color(0xFF1C1C1E),
            tertiarySystemGroupedBackground = Color(0xFF2C2C2E),
        )
    }
}
