// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalTestApi::class)
class SurfaceScopeStyleTest {
    private val unitDensity = Density(1f)
    private val shapeSize = Size(200f, 200f)

    @Test
    fun dialogSurfaceCornersFollowStyleCornerRadius() = runComposeUiTest {
        var scope: DialogSurfaceScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides unitDensity) {
                MiuixTheme(colors = lightColorScheme()) {
                    Scaffold(modifier = Modifier.size(360.dp, 360.dp)) {
                        OverlayDialog(
                            show = true,
                            enableWindowDim = false,
                            largeScreen = true,
                            surface = {
                                scope = this
                                Modifier.background(Color.Black)
                            },
                            style = MiuixStyle {
                                cornerRadius(topStart = 7.dp, topEnd = 8.dp, bottomEnd = 9.dp, bottomStart = 10.dp)
                            },
                        ) {
                            Box(Modifier.size(80.dp, 20.dp))
                        }
                    }
                }
            }
        }
        mainClock.advanceTimeBy(600)
        waitForIdle()

        val captured = assertNotNull(scope, "OverlayDialog must invoke the custom surface")
        runOnIdle {
            assertEquals(7f, captured.cornerTopStart.toPx(shapeSize, unitDensity))
            assertEquals(8f, captured.cornerTopEnd.toPx(shapeSize, unitDensity))
            assertEquals(9f, captured.cornerBottomEnd.toPx(shapeSize, unitDensity))
            assertEquals(10f, captured.cornerBottomStart.toPx(shapeSize, unitDensity))
        }
    }

    @Test
    fun dialogSurfaceCornersFallBackToHostRadius() = runComposeUiTest {
        var scope: DialogSurfaceScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides unitDensity) {
                MiuixTheme(colors = lightColorScheme()) {
                    Scaffold(modifier = Modifier.size(360.dp, 360.dp)) {
                        OverlayDialog(
                            show = true,
                            enableWindowDim = false,
                            largeScreen = true,
                            surface = {
                                scope = this
                                Modifier.background(Color.Black)
                            },
                        ) {
                            Box(Modifier.size(80.dp, 20.dp))
                        }
                    }
                }
            }
        }
        mainClock.advanceTimeBy(600)
        waitForIdle()

        val captured = assertNotNull(scope, "OverlayDialog must invoke the custom surface")
        runOnIdle {
            assertEquals(captured.cornerRadius.value, captured.cornerTopStart.toPx(shapeSize, unitDensity))
            assertEquals(captured.cornerRadius.value, captured.cornerBottomEnd.toPx(shapeSize, unitDensity))
        }
    }

    @Test
    fun bottomSheetSurfaceCornersFollowStyleCornerRadius() = runComposeUiTest {
        var scope: BottomSheetSurfaceScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides unitDensity) {
                MiuixTheme(colors = lightColorScheme()) {
                    Scaffold(modifier = Modifier.size(360.dp, 360.dp)) {
                        OverlayBottomSheet(
                            show = true,
                            enableWindowDim = false,
                            surface = {
                                scope = this
                                Modifier.background(Color.Black)
                            },
                            style = MiuixStyle {
                                cornerRadius(topStart = 11.dp, topEnd = 12.dp)
                            },
                        ) {
                            Box(Modifier.fillMaxWidth().size(80.dp, 40.dp))
                        }
                    }
                }
            }
        }
        mainClock.advanceTimeBy(600)
        waitForIdle()

        val captured = assertNotNull(scope, "OverlayBottomSheet must invoke the custom surface")
        runOnIdle {
            assertEquals(11f, captured.cornerTopStart.toPx(shapeSize, unitDensity))
            assertEquals(12f, captured.cornerTopEnd.toPx(shapeSize, unitDensity))
        }
    }
}
