// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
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
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.toImageVector
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassNavigationBarBadgeTest {

    @Test
    fun badgesStayCircularAndInsideBarAtLargeFontScale() = runComposeUiTest {
        val items = listOf(
            GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Home"),
            GlassNavigationItem(
                MiuixIcons.Symbol.Search.toImageVector(),
                "Superuser",
                badge = { Badge(modifier = Modifier.testTag("badge2")) { Text("2") } },
            ),
            GlassNavigationItem(
                MiuixIcons.Symbol.Search.toImageVector(),
                "Module",
                badge = { Badge(modifier = Modifier.testTag("badge1")) { Text("1") } },
            ),
            GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Settings"),
        )
        setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.5f),
            ) {
                DialogTestHost {
                    Box(Modifier.size(360.dp, 120.dp), contentAlignment = Alignment.BottomCenter) {
                        GlassNavigationBar(
                            items = items,
                            selectedIndex = 2,
                            onSelect = {},
                            backdrop = null,
                            modifier = Modifier.testTag("bar"),
                            defaultWindowInsetsPadding = false,
                            stroke = null,
                            shadow = null,
                        )
                    }
                }
            }
        }

        val bar = onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        for (tag in listOf("badge2", "badge1")) {
            val badge = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue(
                badge.width >= badge.height - 0.5f,
                "$tag should stay at least circular: ${badge.width}x${badge.height}",
            )
            assertTrue(badge.top >= bar.top - 0.5f, "$tag top ${badge.top} overflowed bar top ${bar.top}")
            assertTrue(badge.right <= bar.right + 0.5f, "$tag right ${badge.right} overflowed bar right ${bar.right}")
        }
    }

    @Test
    fun oversizedBadgeIsClampedInsideGlassNavigationBar() = runComposeUiTest {
        val items = listOf(
            GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Home"),
            GlassNavigationItem(
                MiuixIcons.Symbol.Search.toImageVector(),
                "Settings",
                badge = { Badge(modifier = Modifier.testTag("oversized")) { Text("999+", fontSize = 24.sp) } },
            ),
        )
        setContent {
            DialogTestHost {
                Box(Modifier.size(220.dp, 120.dp), contentAlignment = Alignment.BottomCenter) {
                    GlassNavigationBar(
                        items = items,
                        selectedIndex = 0,
                        onSelect = {},
                        backdrop = null,
                        modifier = Modifier.testTag("bar"),
                        defaultWindowInsetsPadding = false,
                        stroke = null,
                        shadow = null,
                    )
                }
            }
        }

        val bar = onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        val badge = onNodeWithTag("oversized", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(badge.top >= bar.top - 0.5f, "badge top ${badge.top} should clamp to bar top ${bar.top}")
        assertTrue(badge.right <= bar.right + 0.5f, "badge right ${badge.right} should clamp to bar right ${bar.right}")
    }
}
