// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SwitchInteractionTest {
    @Test
    fun mouseClickRespectsTheTrackShape() = runComposeUiTest {
        val squircleEnabled = mutableStateOf(true)
        val changes = mutableListOf<Boolean>()
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides squircleEnabled.value) {
                Switch(
                    checked = false,
                    onCheckedChange = { changes += it },
                    modifier = Modifier.testTag("switch"),
                )
            }
        }

        val switch = onNodeWithTag("switch")
        for (enabled in listOf(true, false)) {
            runOnIdle {
                squircleEnabled.value = enabled
                changes.clear()
            }
            switch.performMouseInput { click(Offset(1f, 1f)) }
            runOnIdle { assertEquals(emptyList(), changes, "Corner click with squircle enabled = $enabled") }

            switch.performMouseInput { click(center) }
            runOnIdle { assertEquals(listOf(true), changes, "Center click with squircle enabled = $enabled") }
        }
    }
}
