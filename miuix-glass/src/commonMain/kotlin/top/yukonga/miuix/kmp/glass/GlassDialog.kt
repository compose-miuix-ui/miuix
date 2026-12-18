// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassDialog
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A Scaffold-hosted glass dialog with an animated scrim and predictive-back support.
 *
 * The centered panel scales and fades on entry and exit.
 *
 * The [backdrop] must include the page and bars but exclude the dialog host and its scrim.
 * A `null` backdrop or unavailable runtime shaders use [containerColor]. Use [GlassDialogButton]
 * for dialog actions.
 *
 * Styles are merged from the [OverlayDialog] defaults -> `MiuixTheme.styles.dialog` ->
 * `MiuixTheme.styles.glassDialog` -> [style]. The panel fill comes from [material] and
 * [containerColor], so a `background` in [style] has no effect.
 *
 * @param onDismissRequest Called on an outside tap or completed back gesture.
 * @param show Whether the dialog is shown.
 * @param backdrop Page backdrop; `null` uses an opaque fill.
 * @param modifier Modifier applied to the dialog panel.
 * @param enableWindowDim Whether to draw and sample the animated [dimColor].
 * @param defaultWindowInsetsPadding Whether the host applies default system/IME insets.
 * @param renderInRootScaffold Whether the outermost Scaffold hosts the dialog.
 * @param largeScreen Override for centered scale/fade presentation; null detects window size.
 * @param title Optional host-rendered title.
 * @param summary Optional host-rendered summary.
 * @param maxWidth Maximum panel width.
 * @param outsideMargin Panel external margins.
 * @param material Blur input and ordered color layers.
 * @param stroke Optional bloom stroke.
 * @param containerColor Opaque fallback fill.
 * @param dimColor Scrim color before the host applies animation progress.
 * @param style The [MiuixStyle] for the panel: `cornerRadius`, `contentPadding`, and
 *   `DialogDefaults.TitlePart` / `SummaryPart` text colors.
 * @param onDismissFinished Called after the hide animation completes.
 * @param content Dialog content, drawn sharply above the material.
 */
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    summary: String? = null,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    containerColor: Color = GlassDialogDefaults.containerColor(),
    dimColor: Color = GlassDialogDefaults.ScrimColor,
    style: MiuixStyle = MiuixStyle,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.glassDialog
    val mergedStyle = remember(themeStyle, style) { themeStyle then style }
    OverlayDialog(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        dimColor = dimColor,
        motion = DialogMotion.Glass,
        surface = glassDialogSurface(backdrop, material, stroke, containerColor),
        style = mergedStyle,
        content = content,
    )
}
