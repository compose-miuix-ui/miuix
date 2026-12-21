// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationBarInsetsTest {
    @Test
    fun unknownCornerRadiusFallsBackToFixedGap() {
        assertEquals(FloatingNavigationBarFallbackBottomPadding, floatingNavigationBarMinimumBottomPadding(0.dp))
    }

    @Test
    fun gapScalesWithCornerRadiusWithinBounds() {
        assertEquals(FloatingNavigationBarMinBottomPadding, floatingNavigationBarMinimumBottomPadding(16.dp))
        assertEquals(38.dp * 0.38f, floatingNavigationBarMinimumBottomPadding(38.dp))
        assertEquals(55.dp * 0.38f, floatingNavigationBarMinimumBottomPadding(55.dp))
        assertEquals(FloatingNavigationBarMaxBottomPadding, floatingNavigationBarMinimumBottomPadding(200.dp))
    }

    @Test
    fun dockedGapScalesWithCornerRadiusAndVanishesWithoutCorners() {
        assertEquals(0.dp, navigationBarMinimumBottomPadding(0.dp))
        assertEquals(40.dp * 0.25f, navigationBarMinimumBottomPadding(40.dp))
        assertEquals(NavigationBarMaxBottomPadding, navigationBarMinimumBottomPadding(200.dp))
    }
}
