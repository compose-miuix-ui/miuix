// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BadgeTest {

    @Test
    fun singleDigitBadgeIsAtLeastCircularAndCapsFontScale() = runComposeUiTest {
        val fontScale = mutableFloatStateOf(1f)
        setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = fontScale.floatValue),
            ) {
                MiuixTheme {
                    Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                        Badge(modifier = Modifier.testTag("badge")) { Text("1") }
                    }
                }
            }
        }

        val defaultBounds = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        assertTrue(
            defaultBounds.width >= defaultBounds.height - 0.5f,
            "1.0x badge should be at least circular: ${defaultBounds.width}x${defaultBounds.height}",
        )

        runOnIdle { fontScale.floatValue = 1.5f }
        val scaledBounds = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        assertTrue(
            scaledBounds.width >= scaledBounds.height - 0.5f,
            "1.5x badge should be at least circular: ${scaledBounds.width}x${scaledBounds.height}",
        )

        runOnIdle { fontScale.floatValue = 2.0f }
        val maxScaledBounds = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        assertTrue(
            maxScaledBounds.width >= maxScaledBounds.height - 0.5f,
            "2.0x badge should be at least circular: ${maxScaledBounds.width}x${maxScaledBounds.height}",
        )
        assertEquals(scaledBounds.height, maxScaledBounds.height, 0.5f)
        assertTrue(
            maxScaledBounds.height <= with(density) { 20.dp.toPx() },
            "Capped badge height ${maxScaledBounds.height} should stay compact",
        )
    }

    @Test
    fun customTallTextBadgeStaysAtLeastCircular() = runComposeUiTest {
        setContent {
            MiuixTheme {
                Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Badge(modifier = Modifier.testTag("badge")) { Text("1", fontSize = 20.sp) }
                }
            }
        }

        val bounds = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        assertTrue(
            bounds.width >= bounds.height - 0.5f,
            "Tall badge should remain at least circular: ${bounds.width}x${bounds.height}",
        )
    }

    @Test
    fun multiDigitBadgeExpandsHorizontally() = runComposeUiTest {
        setContent {
            MiuixTheme {
                Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Badge(modifier = Modifier.testTag("badge")) { Text("99+") }
                }
            }
        }

        val bounds = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        assertTrue(
            bounds.width > bounds.height,
            "Multi-digit badge should expand into a horizontal pill: ${bounds.width}x${bounds.height}",
        )
    }

    @Test
    fun badgedBoxPlacesContentAndDotBadgesAtExpectedOffsets() = runComposeUiTest {
        setContent {
            MiuixTheme {
                Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                    BadgedBox(
                        badge = { Badge(modifier = Modifier.testTag("contentBadge")) { Text("2") } },
                    ) {
                        Box(Modifier.size(25.dp).testTag("contentAnchor"))
                    }
                    BadgedBox(
                        badge = { Badge(modifier = Modifier.testTag("dotBadge")) },
                    ) {
                        Box(Modifier.size(25.dp).testTag("dotAnchor"))
                    }
                }
            }
        }

        val contentAnchor = onNodeWithTag("contentAnchor").fetchSemanticsNode().boundsInRoot
        val contentBadge = onNodeWithTag("contentBadge").fetchSemanticsNode().boundsInRoot
        assertEquals(
            contentAnchor.right - with(density) { BadgeWithContentHorizontalOffset.toPx() },
            contentBadge.left,
            1f,
        )
        assertEquals(
            contentAnchor.top + with(density) { BadgeWithContentVerticalOffset.toPx() },
            contentBadge.bottom,
            1f,
        )

        val dotAnchor = onNodeWithTag("dotAnchor").fetchSemanticsNode().boundsInRoot
        val dotBadge = onNodeWithTag("dotBadge").fetchSemanticsNode().boundsInRoot
        assertEquals(
            dotAnchor.right - with(density) { BadgeOffset.toPx() },
            dotBadge.left,
            1f,
        )
        assertEquals(
            dotAnchor.top + with(density) { BadgeOffset.toPx() },
            dotBadge.bottom,
            1f,
        )
    }
}
