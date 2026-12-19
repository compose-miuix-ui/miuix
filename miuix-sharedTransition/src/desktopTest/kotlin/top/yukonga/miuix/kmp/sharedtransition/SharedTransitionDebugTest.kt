// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class SharedTransitionDebugTest {

    @Test
    fun debugOverlayDrawsUnpairedClipAndPairedFramesWhenEnabled() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var debugEnabled by mutableStateOf(false)
        var showUpper by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSharedTransitionDebug provides debugEnabled,
            ) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "lower",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedClipBounds(clipPadding = PaddingValues(16.dp)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 30.dp, y = 30.dp)
                                    .size(80.dp)
                                    .sharedElement(key = "hero-cover-very-long-key-name-for-truncation-check")
                                    .background(Color.White),
                            )
                            Box(
                                modifier = Modifier
                                    .offset(x = 30.dp, y = 140.dp)
                                    .size(60.dp)
                                    .sharedElement(key = "disabled-key", enabled = false)
                                    .background(Color.White),
                            )
                        }
                    }

                    if (showUpper) {
                        SharedTransitionScopeBox(
                            scopeKey = "upper",
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 140.dp, y = 150.dp)
                                    .size(110.dp)
                                    .sharedElement(key = "hero-cover-very-long-key-name-for-truncation-check")
                                    .background(Color.White),
                            )
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "debug-session",
                            lowerScopeKey = "lower",
                            upperScopeKey = "upper",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        assertFalse(hostState.coordinator.isDebugActive)
        val offMap = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, offMap[30, 30])

        debugEnabled = true
        waitForIdle()
        assertTrue(hostState.coordinator.isDebugActive)
        val idleOnMap = onRoot().captureToImage().toPixelMap()
        assertTrue(countNonWhitePixels(idleOnMap) > 100)

        showUpper = true
        progress = 0.5f
        waitForIdle()
        val flightMap = onRoot().captureToImage().toPixelMap()
        assertTrue(countNonWhitePixels(flightMap) > 200)

        showUpper = false
        progress = 0f
        debugEnabled = false
        waitForIdle()
        assertFalse(hostState.coordinator.isDebugActive)
        val offAgainMap = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, offAgainMap[30, 30])
    }

    @Test
    fun orphanSharedElementDrawsWarningOutlineOnlyWhenDebugEnabled() = runComposeUiTest {
        var debugEnabled by mutableStateOf(false)

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSharedTransitionDebug provides debugEnabled,
            ) {
                // Intentionally omit SharedTransitionHost / Scaffold / NavDisplay to simulate an orphan node.
                Box(
                    modifier = Modifier.size(120.dp).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .sharedElement(key = "orphan")
                            .background(Color.White),
                    )
                }
            }
        }

        waitForIdle()
        val offMap = onRoot().captureToImage().toPixelMap()
        assertEquals(0, countNonWhitePixels(offMap))

        debugEnabled = true
        waitForIdle()
        val onMap = onRoot().captureToImage().toPixelMap()
        assertTrue(countNonWhitePixels(onMap) > 50)

        debugEnabled = false
        waitForIdle()
        val offAgainMap = onRoot().captureToImage().toPixelMap()
        assertEquals(0, countNonWhitePixels(offAgainMap))
    }

    private fun countNonWhitePixels(map: androidx.compose.ui.graphics.PixelMap): Int {
        var count = 0
        for (y in 0 until map.height) {
            for (x in 0 until map.width) {
                val c = map[x, y]
                if (c.red < 0.98f || c.green < 0.98f || c.blue < 0.98f) {
                    count++
                }
            }
        }
        return count
    }
}
