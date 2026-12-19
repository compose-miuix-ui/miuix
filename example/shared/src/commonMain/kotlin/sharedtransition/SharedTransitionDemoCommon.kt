// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayPinTransition
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.appPageTopBarInsets
import utils.nativeBackdropBlur
import kotlin.math.roundToInt

/** Shared sample card model reused across overlay, navigation, and stagger showcases. */
@Immutable
internal data class SharedTransitionDemoItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tag: String,
    val startColor: Color,
    val endColor: Color,
)

internal val SharedTransitionDemoItems = listOf(
    SharedTransitionDemoItem(
        id = 0,
        title = "Aurora Horizon",
        subtitle = "Shared cover + container bounds",
        tag = "HERO",
        startColor = Color(0xFF1F7AE0),
        endColor = Color(0xFF64D2FF),
    ),
    SharedTransitionDemoItem(
        id = 1,
        title = "Amber Canyon",
        subtitle = "1:1 reversible drag & gesture",
        tag = "SHEET",
        startColor = Color(0xFFE05A2B),
        endColor = Color(0xFFFFB347),
    ),
    SharedTransitionDemoItem(
        id = 2,
        title = "Emerald Mist",
        subtitle = "Nested NavDisplay cross-layer",
        tag = "NESTED",
        startColor = Color(0xFF148A5E),
        endColor = Color(0xFF6BE3A4),
    ),
    SharedTransitionDemoItem(
        id = 3,
        title = "Violet Nebula",
        subtitle = "MultiPush / MultiPop span flight",
        tag = "SPAN",
        startColor = Color(0xFF6B42D8),
        endColor = Color(0xFFC084FC),
    ),
)

internal val CoverStaggerSpec = SharedElementSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0f,
        endFraction = 0.85f,
    ),
)

internal val TitleStaggerSpec = SharedBoundsSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0.12f,
        endFraction = 0.96f,
    ),
)

internal val TagStaggerSpec = SharedBoundsSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0.24f,
        endFraction = 1f,
    ),
)

/** Top-bar occlusion modes synchronized across list and detail showcase pages. */
internal enum class TopBarOcclusionMode(val label: String) {
    Clip("Clip"),
    Overlay("Overlay"),
    Off("Off"),
}

/** Pin animation presets applied when [TopBarOcclusionMode.Overlay] elevates the top bar. */
internal enum class TopBarPinPreset(val label: String) {
    None("None (follow host)"),
    FadeSlideTop("Fade + SlideTop"),
    FadeScale("Fade + Scale"),
}

internal val TopBarOcclusionModeOptions = TopBarOcclusionMode.entries.map { it.label }
internal val TopBarPinPresetOptions = TopBarPinPreset.entries.map { it.label }

/** Shared occlusion state synchronized between list and pushed detail routes. */
internal var sharedTopBarOcclusionMode by mutableStateOf(TopBarOcclusionMode.Off)
internal var sharedTopBarPinPreset by mutableStateOf(TopBarPinPreset.None)

private val TopBarFadeSlideTransition =
    SharedOverlayPinTransition.fade() + SharedOverlayPinTransition.slideVertically { -it }

private val TopBarFadeScaleTransition =
    SharedOverlayPinTransition.fade() +
        SharedOverlayPinTransition.scale(
            hiddenScale = 0.92f,
            transformOrigin = TransformOrigin(0.5f, 0f),
        )

internal fun resolveTopBarPinTransition(preset: TopBarPinPreset): SharedOverlayPinTransition = when (preset) {
    TopBarPinPreset.None -> SharedOverlayPinTransition.None
    TopBarPinPreset.FadeSlideTop -> TopBarFadeSlideTransition
    TopBarPinPreset.FadeScale -> TopBarFadeScaleTransition
}

/**
 * Shared top bar that switches between `sharedClipBounds`, `renderInSharedOverlay`
 * (with optional [SharedOverlayPinTransition] and Android SDK >= 37.2 hardware backdrop blur),
 * and unclipped overlay flights.
 */
@Composable
internal fun SharedDemoTopBar(
    title: String,
    showTopAppBar: Boolean,
    isWideScreen: Boolean,
    scrollBehavior: ScrollBehavior,
    backdrop: LayerBackdrop?,
    blurActive: Boolean,
    barColor: Color,
    useNativeBackdropBlur: Boolean,
    occlusionMode: TopBarOcclusionMode,
    pinPreset: TopBarPinPreset = sharedTopBarPinPreset,
    isContentScrolled: Boolean? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (!showTopAppBar) return
    val overlayModifier = if (occlusionMode == TopBarOcclusionMode.Overlay) {
        Modifier.renderInSharedOverlay(
            zIndex = 2f,
            transition = resolveTopBarPinTransition(pinPreset),
        )
    } else {
        Modifier
    }
    if (useNativeBackdropBlur) {
        Box(
            modifier = overlayModifier.nativeBackdropBlur(
                blurRadius = 25.dp,
                tintColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.72f),
            ),
        ) {
            TopAppBar(
                title = title,
                modifier = Modifier.appPageTopBarInsets(),
                expandable = !isWideScreen,
                color = Color.Transparent,
                scrollBehavior = scrollBehavior,
                defaultWindowInsetsPadding = false,
                navigationIcon = navigationIcon,
                actions = actions,
            )
        }
    } else {
        Box(modifier = overlayModifier) {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = title,
                    showTopAppBar = true,
                    isWideScreen = isWideScreen,
                    scrollBehavior = scrollBehavior,
                    color = barColor,
                    isContentScrolled = isContentScrolled,
                    navigationIcon = navigationIcon,
                    actions = actions,
                )
            }
        }
    }
}

/** Gradient artwork tile used across shared-element cards and details. */
@Composable
internal fun DemoCoverArtwork(
    item: SharedTransitionDemoItem,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    label: String = item.tag,
) {
    Box(
        modifier = modifier.background(
            brush = Brush.linearGradient(listOf(item.startColor, item.endColor)),
            shape = RoundedCornerShape(cornerRadius),
        ),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.headline2,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(12.dp),
        )
    }
}

/** Compact pill badge used as a companion shared-bounds element. */
@Composable
internal fun DemoTagPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.footnote1,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Shared toggle + percentage + 1:1 scrub slider bar reused by in-page interactive demos. */
@Composable
internal fun ScrubControlRow(
    progress: Float,
    toggleLabel: String,
    onToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onToggle,
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(toggleLabel, style = MiuixTheme.textStyles.footnote1)
        }
        Text(
            text = "${(progress * 100f).roundToInt()}%",
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.width(38.dp),
        )
        Slider(
            value = progress,
            onValueChange = onSeek,
            modifier = Modifier.weight(1f),
        )
    }
}
