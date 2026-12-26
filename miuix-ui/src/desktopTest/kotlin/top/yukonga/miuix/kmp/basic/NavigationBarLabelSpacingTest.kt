// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalPlatformWindowInsets
import androidx.compose.ui.platform.PlatformInsets
import androidx.compose.ui.platform.PlatformWindowInsets
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class NavigationBarLabelSpacingTest {

    @Test
    fun spaceBelowLabelIsAtLeastSpaceAboveIcon() = runComposeUiTest {
        val navigationBottom = mutableIntStateOf(0)
        val insets = object : PlatformWindowInsets {
            override val navigationBars = PlatformInsets(getBottom = { navigationBottom.intValue })
        }
        setContent {
            // A larger font scale makes the label taller, as on devices whose system font has more line height.
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalPlatformWindowInsets provides insets,
                LocalDensity provides Density(baseDensity.density, fontScale = 1.3f),
            ) {
                MiuixTheme {
                    Box(Modifier.size(300.dp, 160.dp).testTag("scene"), contentAlignment = Alignment.BottomCenter) {
                        NavigationBar {
                            NavigationBarItem(
                                selected = true,
                                onClick = {},
                                icon = MiuixIcons.Symbol.Search.toImageVector(),
                                label = "Home",
                                modifier = Modifier.testTag("item"),
                            )
                        }
                    }
                }
            }
        }

        for (systemBottom in listOf(0.dp, 2.dp, 4.dp, 8.dp, 16.dp)) {
            runOnIdle { navigationBottom.intValue = with(density) { systemBottom.roundToPx() } }
            val itemTop = onNodeWithTag("item").fetchSemanticsNode().boundsInRoot.top
            val labelBottom = onNodeWithText("Home", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.bottom
            val sceneBottom = onNodeWithTag("scene").fetchSemanticsNode().boundsInRoot.bottom
            val above = with(density) { NavigationBarDefaults.IconTopPadding.toPx() }
            val below = sceneBottom - labelBottom
            assertTrue(below >= above - 0.5f, "inset=$systemBottom: below label $below < above icon $above (item top $itemTop)")
        }
    }
}
