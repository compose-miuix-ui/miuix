// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout

/**
 * A preference row with a Scaffold-hosted [GlassDropdownPopup] and a simple string list.
 *
 * Selection is caller-controlled. The [backdrop] must exclude the popup host to avoid self-sampling.
 *
 * @param onSelectedIndexChange Called with the selected option's index.
 * @param items Available options. An empty list disables the preference.
 * @param selectedIndex Index of the currently selected option.
 * @param title Preference title, using the standard [BasicComponent] typography.
 * @param backdrop Page backdrop; `null` uses an opaque popup fill.
 * @param modifier Modifier applied to the preference row.
 * @param enabled Whether the row can open the popup.
 * @param showValue Whether to display the selected option beside the arrow.
 * @param renderInRootScaffold Whether the outermost Scaffold hosts the popup.
 * @param titleColor Enabled and disabled title colors.
 * @param summary Optional supporting text beneath the title.
 * @param summaryColor Enabled and disabled summary colors.
 * @param startAction Optional leading content.
 * @param bottomAction Optional content below the row.
 * @param insideMargin Row padding, shared with standard preferences.
 * @param sizing Popup size limits and window margin.
 * @param visuals Popup material, stroke, shadow and fallback color.
 * @param onExpandedChange Called when the popup is opened or dismissed.
 */
@Composable
fun GlassDropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val currentOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)
    val entry = remember(items, selectedIndex) {
        DropdownEntry(
            items.mapIndexed { index, item ->
                DropdownItem(
                    text = item,
                    selected = index == selectedIndex,
                    onClick = { currentOnSelectedIndexChange(index) },
                )
            },
        )
    }
    val selectedValueText = remember(entry) {
        entry.items.firstOrNull { it.selected }?.text?.takeIf { it.isNotEmpty() }
    }
    val entries = remember(entry) { listOf(entry) }
    GlassDropdownPreferenceImpl(
        entries = entries,
        selectedValueText = selectedValueText,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = sizing,
        visuals = visuals,
        collapseOnSelection = true,
        onExpandedChange = onExpandedChange,
    )
}

/**
 * A preference row with a Scaffold-hosted [GlassDropdownPopup] for one [DropdownEntry].
 *
 * Selection is caller-controlled through item state and callbacks. The [backdrop] must exclude
 * the popup host to avoid self-sampling.
 *
 * @param entry Entry supplying the options, selected state and click callbacks.
 * @param title Preference title, using the standard [BasicComponent] typography.
 * @param backdrop Page backdrop; `null` uses an opaque popup fill.
 * @param modifier Modifier applied to the preference row.
 * @param enabled Whether the row can open the popup.
 * @param showValue Whether to display the first selected option beside the arrow.
 * @param renderInRootScaffold Whether the outermost Scaffold hosts the popup.
 * @param titleColor Enabled and disabled title colors.
 * @param summary Optional supporting text beneath the title.
 * @param summaryColor Enabled and disabled summary colors.
 * @param startAction Optional leading content.
 * @param bottomAction Optional content below the row.
 * @param insideMargin Row padding, shared with standard preferences.
 * @param sizing Popup size limits and window margin.
 * @param visuals Popup material, stroke, shadow and fallback color.
 * @param collapseOnSelection Whether a click dismisses the popup.
 * @param onExpandedChange Called when the popup is opened or dismissed.
 */
@Composable
fun GlassDropdownPreference(
    entry: DropdownEntry,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val selectedValueText = remember(entry) {
        entry.items.firstOrNull { it.selected }?.text?.takeIf { it.isNotEmpty() }
    }
    val entries = remember(entry) { listOf(entry) }
    GlassDropdownPreferenceImpl(
        entries = entries,
        selectedValueText = selectedValueText,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = sizing,
        visuals = visuals,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
    )
}

/**
 * A preference row with a Scaffold-hosted [GlassDropdownPopup] for grouped [DropdownEntry]s.
 *
 * Groups are separated by dividers. Selection is caller-controlled through item state and
 * callbacks. The [backdrop] must exclude the popup host to avoid self-sampling.
 *
 * @param entries Entry groups shown in the popup. Empty groups are skipped.
 * @param title Preference title, using the standard [BasicComponent] typography.
 * @param backdrop Page backdrop; `null` uses an opaque popup fill.
 * @param modifier Modifier applied to the preference row.
 * @param enabled Whether the row can open the popup.
 * @param showValue Whether to display the selected options beside the arrow.
 * @param renderInRootScaffold Whether the outermost Scaffold hosts the popup.
 * @param titleColor Enabled and disabled title colors.
 * @param summary Optional supporting text beneath the title.
 * @param summaryColor Enabled and disabled summary colors.
 * @param startAction Optional leading content.
 * @param bottomAction Optional content below the row.
 * @param insideMargin Row padding, shared with standard preferences.
 * @param sizing Popup size limits and window margin.
 * @param visuals Popup material, stroke, shadow and fallback color.
 * @param collapseOnSelection Whether a click dismisses the popup. Defaults to closing when there
 *   is at most one group.
 * @param onExpandedChange Called when the popup is opened or dismissed.
 */
@Composable
fun GlassDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val nonEmptyEntries = remember(entries) { entries.filter { it.items.isNotEmpty() } }
    val selectedValueText = remember(nonEmptyEntries) {
        nonEmptyEntries
            .asSequence()
            .flatMap { group -> group.items }
            .filter { it.selected }
            .map { it.text }
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .ifBlank { null }
    }
    GlassDropdownPreferenceImpl(
        entries = nonEmptyEntries,
        selectedValueText = selectedValueText,
        title = title,
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = sizing,
        visuals = visuals,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
    )
}

@Composable
private fun GlassDropdownPreferenceImpl(
    entries: List<DropdownEntry>,
    selectedValueText: String?,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val nonEmptyEntries = remember(entries) { entries.filter { it.items.isNotEmpty() } }
    var expanded by remember { mutableStateOf(false) }
    var mounted by remember { mutableStateOf(false) }
    val popupOpened = remember { booleanArrayOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val actualEnabled = enabled && nonEmptyEntries.isNotEmpty()
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val setExpanded: (Boolean) -> Unit = remember {
        { next ->
            if (expanded != next) {
                expanded = next
                if (next) {
                    mounted = true
                } else if (!popupOpened[0]) {
                    mounted = false
                }
                currentOnExpandedChange?.invoke(next)
            }
        }
    }
    LaunchedEffect(actualEnabled) {
        if (!actualEnabled) setExpanded(false)
    }
    val hapticFeedback = LocalHapticFeedback.current
    val actionColor = if (actualEnabled) {
        MiuixTheme.colorScheme.onSurfaceVariantActions
    } else {
        MiuixTheme.colorScheme.disabledOnSecondaryVariant
    }

    BasicComponent(
        modifier = modifier,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        endActions = {
            Row(
                modifier = Modifier.glassPopupAnchorValue(anchor, trackBounds = mounted),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showValue && !selectedValueText.isNullOrEmpty()) {
                    Text(
                        text = selectedValueText,
                        modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = actionColor,
                        textAlign = TextAlign.End,
                    )
                }
                DropdownArrowEndAction(actionColor = actionColor)
            }
        },
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        onClick = {
            setExpanded(!expanded)
            if (expanded) hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
        },
        role = Role.DropdownList,
        holdDownState = mounted,
        enabled = actualEnabled,
    )

    if (!mounted) return
    DisposableEffect(anchor) {
        onDispose {
            anchor.dropdownValueBounds = null
            popupOpened[0] = false
        }
    }

    val show = expanded && actualEnabled
    LaunchedEffect(show) {
        if (!show && !popupOpened[0]) {
            mounted = false
        }
    }

    // Allocate a fresh host visibility state per mount so rapid reopen never collides with a closing entry.
    val visibleState = remember { mutableStateOf(true) }
    PopupLayout(
        visible = visibleState,
        enableWindowDim = false,
        enableBackHandler = false,
        enterTransition = EnterTransition.None,
        exitTransition = ExitTransition.None,
        renderInRootScaffold = renderInRootScaffold,
        enableTouchBlocking = show,
    ) {
        // Wait for fresh anchor bounds before opening.
        val bounds = anchor.dropdownValueBounds
        if (show && bounds == null) return@PopupLayout
        SideEffect {
            if (show) popupOpened[0] = true
        }
        // Full-page dismiss area.
        Box(modifier = Modifier.fillMaxSize()) {
            GlassDropdownPopup(
                entries = nonEmptyEntries,
                show = show,
                onDismissRequest = { setExpanded(false) },
                anchorBounds = bounds ?: Rect.Zero,
                backdrop = backdrop,
                anchor = anchor,
                sizing = sizing,
                visuals = visuals,
                collapseOnSelection = collapseOnSelection,
                onDismissFinished = {
                    popupOpened[0] = false
                    if (!(expanded && actualEnabled)) {
                        mounted = false
                    }
                },
            )
        }
    }
}
