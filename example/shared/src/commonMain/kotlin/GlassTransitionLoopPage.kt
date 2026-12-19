// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import navigation.Route
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme
import utils.LocalTopAppBarCenterObstructionStart
import utils.appPageTopBarInsets
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

@Immutable
private data class LoopAccentPalette(
    val name: String,
    val startColor: Color,
    val endColor: Color,
)

private val LoopAccents = listOf(
    LoopAccentPalette("Aurora", Color(0xFF0EA5E9), Color(0xFF14B8A6)),
    LoopAccentPalette("Sunset", Color(0xFFF97316), Color(0xFFEC4899)),
    LoopAccentPalette("Indigo", Color(0xFF6366F1), Color(0xFF3B82F6)),
    LoopAccentPalette("Emerald", Color(0xFF10B981), Color(0xFF84CC16)),
    LoopAccentPalette("Orchid", Color(0xFFA855F7), Color(0xFFF43F5E)),
    LoopAccentPalette("Amber", Color(0xFFEAB308), Color(0xFFF97316)),
)

/**
 * Repeatable destination for testing [top.yukonga.miuix.kmp.nav.transition.NavTransitions.expansion]
 * with and without a blur [top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition].
 *
 * The top-right action button pushes another layer indefinitely using the shared toggle, while the
 * centered button pops the entire loop back to [Route.SharedElement].
 */
@Composable
fun GlassTransitionLoopPage(
    depth: Int,
    enteredWithBlur: Boolean,
    useBlurTransition: Boolean,
    onToggleBlurTransition: (Boolean) -> Unit,
    padding: PaddingValues,
) {
    val navigator = LocalNavigator.current
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val barBackdrop = rememberBlurBackdrop()
    val scrollBehavior = MiuixScrollBehavior()
    val scrollState = rememberScrollState()
    val contentUnderTopBar by remember(scrollState, scrollBehavior) {
        derivedStateOf { scrollState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f }
    }
    val isDark = isInDarkTheme()
    val glassStyle = remember(isDark) { GlassDefaults.style(isDark) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val bandBrush = remember(surfaceColor) { GlassTopAppBarDefaults.bandBrush(surfaceColor) }
    val accent = LoopAccents[(depth - 1).mod(LoopAccents.size)]
    val nextRoute = if (useBlurTransition) Route.GlassLoop(depth + 1) else Route.PlainLoop(depth + 1)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (appState.showTopAppBar) {
                GlassTopAppBar(
                    title = "Loop #$depth",
                    isContentScrolled = contentUnderTopBar,
                    subtitle = if (enteredWithBlur) "Blur Expansion" else "Default Expansion",
                    contentModifier = Modifier.appPageTopBarInsets(),
                    expandable = !isWideScreen,
                    defaultWindowInsetsPadding = false,
                    centerObstructionStart = LocalTopAppBarCenterObstructionStart.current(),
                    backdrop = barBackdrop,
                    scrollBehavior = scrollBehavior,
                    progressiveBlur = appState.enableBlur,
                    style = glassStyle,
                    bandBrush = bandBrush,
                    bandOverhang = GlassTopAppBarDefaults.BandOverhang,
                    navigationIcon = {
                        GlassIconButton(onClick = { navigator.pop() }) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronBackward),
                                contentDescription = "Back",
                                modifier = Modifier.size(28.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    actions = {
                        GlassIconButton(
                            onClick = { navigator.push(nextRoute) },
                            modifier = Modifier.navTransitionSource(
                                route = nextRoute,
                                shape = CircleShape,
                                // The top-bar icon button is transparent over the tinted gradient header;
                                // opt out of solid fallback fills so no dark patch appears around the icon.
                                containerColor = Color.Transparent,
                                sourceKey = "loop-action-$depth",
                            ),
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                contentDescription = "Push next layer",
                                modifier = Modifier.size(28.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraTop = 12.dp, extraBottom = 24.dp)
        val gradientTint = remember(accent, isDark) {
            val topAlpha = if (isDark) 0.22f else 0.16f
            val bottomAlpha = if (isDark) 0.08f else 0.06f
            Brush.verticalGradient(
                listOf(
                    accent.startColor.copy(alpha = topAlpha),
                    accent.endColor.copy(alpha = bottomAlpha),
                    Color.Transparent,
                ),
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .then(if (barBackdrop != null) Modifier.layerBackdrop(barBackdrop) else Modifier)
                .background(gradientTint),
        ) {
            val compactHeight = maxHeight < 480.dp
            val onExitLoop: () -> Unit = remember(navigator) {
                { navigator.popUntil { (it !is Route.GlassLoop) && (it !is Route.PlainLoop) } }
            }

            if (compactHeight) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .pageScrollModifiers(
                            enableScrollEndHaptic = appState.enableScrollEndHaptic,
                            showTopAppBar = appState.showTopAppBar,
                            topAppBarScrollBehavior = scrollBehavior,
                        )
                        .verticalScroll(scrollState)
                        .padding(contentPadding)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LoopStatusHeader(
                        depth = depth,
                        accent = accent,
                        enteredWithBlur = enteredWithBlur,
                        useBlurTransition = useBlurTransition,
                        onToggleBlur = onToggleBlurTransition,
                    )
                    ExitLoopAction(
                        depth = depth,
                        onExitLoop = onExitLoop,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LoopStatusHeader(
                        depth = depth,
                        accent = accent,
                        enteredWithBlur = enteredWithBlur,
                        useBlurTransition = useBlurTransition,
                        onToggleBlur = onToggleBlurTransition,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        ExitLoopAction(
                            depth = depth,
                            onExitLoop = onExitLoop,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoopStatusHeader(
    depth: Int,
    accent: LoopAccentPalette,
    enteredWithBlur: Boolean,
    useBlurTransition: Boolean,
    onToggleBlur: (Boolean) -> Unit,
) {
    val badgeBrush = remember(accent) {
        Brush.linearGradient(listOf(accent.startColor, accent.endColor))
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "#$depth",
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${accent.name} · Layer $depth",
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (enteredWithBlur) {
                            "Entered via Expansion(contentTransition = scaleDissolve().withBlur())"
                        } else {
                            "Entered via default NavTransitions.Expansion"
                        },
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            SwitchPreference(
                title = "Blur content transition",
                summary = if (useBlurTransition) {
                    "Shared across loop pages · Expansion(scaleDissolve().withBlur())"
                } else {
                    "Shared across loop pages · default Expansion"
                },
                checked = useBlurTransition,
                onCheckedChange = onToggleBlur,
            )
        }
    }
}

@Composable
private fun ExitLoopAction(
    depth: Int,
    onExitLoop: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = onExitLoop,
            colors = ButtonDefaults.buttonColorsPrimary(),
            modifier = Modifier.widthIn(min = 180.dp),
        ) {
            Text(
                text = "Exit Loop",
                style = MiuixTheme.textStyles.button,
                color = MiuixTheme.colorScheme.onPrimary,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Pop all $depth ${if (depth == 1) "layer" else "layers"} back to Shared Element",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
        )
    }
}
