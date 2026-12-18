// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.preference

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.switchPreference
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A switch with a title and a summary.
 *
 * Row styles are merged from `BasicComponentDefaults.DefaultStyle` ->
 * `MiuixTheme.styles.basicComponent` -> `MiuixTheme.styles.switchPreference` -> [style].
 * The trailing [Switch] merges `SwitchDefaults.DefaultStyle` -> `MiuixTheme.styles.switch` ->
 * [switchStyle].
 *
 * @param checked The checked state of the [SwitchPreference].
 * @param onCheckedChange The callback when the checked state of the [SwitchPreference] is changed.
 * @param title The title of the [SwitchPreference].
 * @param modifier The modifier to be applied to the [SwitchPreference].
 * @param summary The summary of the [SwitchPreference].
 * @param startAction The [Composable] content on the start side of the [SwitchPreference].
 * @param endActions The [Composable] content on the end side of the [SwitchPreference].
 * @param bottomAction The [Composable] content at the bottom of the [SwitchPreference].
 * @param holdDownState Used to determine whether it is in the pressed state.
 * @param enabled Whether the [SwitchPreference] is clickable.
 * @param style [MiuixStyle] overrides applied to the underlying [BasicComponent] row.
 * @param switchStyle [MiuixStyle] overrides applied to the trailing [Switch].
 */
@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptySwitchEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    switchStyle: MiuixStyle = MiuixStyle,
) {
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val currentChecked by rememberUpdatedState(checked)
    val currentEnabled by rememberUpdatedState(enabled)
    val onRowClick = remember {
        { currentOnCheckedChange.takeIf { currentEnabled }?.invoke(!currentChecked) ?: Unit }
    }
    val themeStyle = MiuixTheme.styles.switchPreference
    val mergedStyle = remember(themeStyle, style) { themeStyle then style }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        startAction = startAction,
        endActions = {
            if (endActions !== EmptySwitchEndActions) {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                ) {
                    endActions()
                }
            }
            SwitchPreferenceEndActions(
                checked = checked,
                onCheckedChange = currentOnCheckedChange,
                enabled = enabled,
                switchStyle = switchStyle,
            )
        },
        bottomAction = bottomAction,
        onClick = onRowClick,
        role = Role.Switch,
        holdDownState = holdDownState,
        enabled = enabled,
        style = mergedStyle,
    )
}

@Composable
private fun SwitchPreferenceEndActions(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean,
    switchStyle: MiuixStyle,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        style = switchStyle,
    )
}

internal val EmptySwitchEndActions: @Composable RowScope.() -> Unit = {}
