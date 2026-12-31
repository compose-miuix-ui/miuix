// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class NavSystemCornerRadiusTest {

    @Test
    fun multiWindowReturnsZeroWithoutReadingResources() {
        val radius = resolveNavSystemCornerRadiusPx(
            isInMultiWindowMode = true,
            matchesMaxWindowBounds = true,
            hasWindowInsetsCornerApi = true,
            hasWindowInsets = true,
            insetsCornerRadiusPx = 120,
            resourceCornerRadiusPx = { fail("multi-window should not query screen corner dimen") },
        )
        assertEquals(0, radius)
    }

    @Test
    fun nonMaxWindowBoundsReturnsZeroEvenWhenMultiWindowReportsFalse() {
        assertEquals(
            0,
            resolveNavSystemCornerRadiusPx(
                isInMultiWindowMode = false,
                matchesMaxWindowBounds = false,
                hasWindowInsetsCornerApi = true,
                hasWindowInsets = true,
                insetsCornerRadiusPx = 120,
                resourceCornerRadiusPx = { fail("floating window should not query screen corner dimen") },
            ),
        )
        assertEquals(
            0,
            resolveNavSystemCornerRadiusPx(
                isInMultiWindowMode = false,
                matchesMaxWindowBounds = false,
                hasWindowInsetsCornerApi = true,
                hasWindowInsets = false,
                insetsCornerRadiusPx = null,
                resourceCornerRadiusPx = { fail("floating window before insets attach should not query screen corner dimen") },
            ),
        )
    }

    @Test
    fun api31WithInsetsUsesInsetsRadiusDirectly() {
        val radius = resolveNavSystemCornerRadiusPx(
            isInMultiWindowMode = false,
            matchesMaxWindowBounds = true,
            hasWindowInsetsCornerApi = true,
            hasWindowInsets = true,
            insetsCornerRadiusPx = 132,
            resourceCornerRadiusPx = { fail("present API 31+ insets should not fall back to dimen") },
        )
        assertEquals(132, radius)
    }

    @Test
    fun api31WithInsetsAndNullCornerReturnsZeroWithoutResourceFallback() {
        val radius = resolveNavSystemCornerRadiusPx(
            isInMultiWindowMode = false,
            matchesMaxWindowBounds = true,
            hasWindowInsetsCornerApi = true,
            hasWindowInsets = true,
            insetsCornerRadiusPx = null,
            resourceCornerRadiusPx = { fail("null RoundedCorner on attached API 31+ insets must not fall back to physical screen dimen") },
        )
        assertEquals(0, radius)
    }

    @Test
    fun api31BeforeInsetsAttachFallsBackToResource() {
        val radius = resolveNavSystemCornerRadiusPx(
            isInMultiWindowMode = false,
            matchesMaxWindowBounds = true,
            hasWindowInsetsCornerApi = true,
            hasWindowInsets = false,
            insetsCornerRadiusPx = null,
            resourceCornerRadiusPx = { 96 },
        )
        assertEquals(96, radius)
    }

    @Test
    fun preApi31UsesResourceFallbackAndClampsNegativeValues() {
        assertEquals(
            84,
            resolveNavSystemCornerRadiusPx(
                isInMultiWindowMode = false,
                matchesMaxWindowBounds = true,
                hasWindowInsetsCornerApi = false,
                hasWindowInsets = true,
                insetsCornerRadiusPx = 120,
                resourceCornerRadiusPx = { 84 },
            ),
        )
        assertEquals(
            0,
            resolveNavSystemCornerRadiusPx(
                isInMultiWindowMode = false,
                matchesMaxWindowBounds = true,
                hasWindowInsetsCornerApi = false,
                hasWindowInsets = true,
                insetsCornerRadiusPx = null,
                resourceCornerRadiusPx = { -1 },
            ),
        )
    }
}
