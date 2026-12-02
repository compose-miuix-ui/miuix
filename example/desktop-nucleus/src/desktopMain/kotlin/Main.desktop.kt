// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.nucleusframework.application.DecoratedWindow
import dev.nucleusframework.application.nucleusApplication
import dev.nucleusframework.window.NucleusDecoratedWindowTheme
import dev.nucleusframework.window.TitleBar
import dev.nucleusframework.window.WindowScaffold
import dev.nucleusframework.window.styling.TitleBarColors
import dev.nucleusframework.window.styling.TitleBarMetrics
import dev.nucleusframework.window.styling.TitleBarStyle
import dev.nucleusframework.window.tao.v2.WindowBoundsProvider
import dev.nucleusframework.window.tao.v2.WindowPositionProvider
import dev.nucleusframework.window.tao.v2.WindowSizeProvider
import dev.nucleusframework.window.tao.v2.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.shared.generated.resources.Res
import top.yukonga.miuix.kmp.shared.generated.resources.icon
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.AppTheme
import ui.keyColorFor

@OptIn(ExperimentalComposeUiApi::class)
fun main(args: Array<String>) = nucleusApplication(args) {
    val windowState = rememberWindowState(
        initialBoundsProvider = WindowBoundsProvider(
            sizeProvider = WindowSizeProvider.Fixed(420.dp, 840.dp),
            positionProvider = WindowPositionProvider.AlignedToScreenAvailableBounds(Alignment.Center),
        ),
    )
    val isHotReloadMode = System.getProperty("app.mode") == "hot"
    var appState by remember { mutableStateOf(AppState()) }
    val updateAppState: ((AppState) -> AppState) -> Unit = remember {
        { transform -> appState = transform(appState) }
    }

    AppTheme(
        colorMode = appState.colorMode,
        keyColor = keyColorFor(appState.seedIndex),
        paletteStyle = appState.paletteStyle,
        colorSpec = appState.colorSpec,
        isDark = isSystemInDarkTheme(),
    ) {
        val isDark = MiuixTheme.colorScheme.surface.luminance() < 0.5f
        val titleBarStyle = TitleBarStyle(
            colors = TitleBarColors(
                background = MiuixTheme.colorScheme.surface,
                inactiveBackground = MiuixTheme.colorScheme.surface,
                content = MiuixTheme.colorScheme.onSurface,
                border = Color.Transparent,
            ),
            metrics = TitleBarMetrics(height = 40.dp),
        )

        NucleusDecoratedWindowTheme(isDark = isDark, titleBarStyle = titleBarStyle) {
            DecoratedWindow(
                onCloseRequest = ::exitApplication,
                state = windowState,
                alwaysOnTop = isHotReloadMode,
                title = "Miuix",
                icon = painterResource(Res.drawable.icon),
                minSize = DpSize(380.dp, 600.dp),
            ) {
                val titleBar: @Composable () -> Unit = {
                    TitleBar {
                        Row(
                            modifier = Modifier.align(Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(Modifier.width(10.dp))
                            Image(
                                painter = painterResource(Res.drawable.icon),
                                contentDescription = "Miuix",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Miuix",
                                style = MiuixTheme.textStyles.body2,
                            )
                        }
                    }
                }
                WindowScaffold(
                    modifier = Modifier.background(MiuixTheme.colorScheme.surface),
                    titleBar = titleBar.takeUnless { state.isFullscreen },
                ) { padding ->
                    App(
                        appState = appState,
                        onUpdateAppState = updateAppState,
                        padding = padding,
                    )
                }
            }
        }
    }
}
