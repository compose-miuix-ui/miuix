// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import top.yukonga.miuix.kmp.layout.BottomSheetContentLayout
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.SheetMotion
import top.yukonga.miuix.kmp.style.MiuixStyle

/**
 * A bottom sheet that slides up from the bottom of the screen, rendered at window level without `Scaffold`.
 *
 * Styles are merged from [BottomSheetDefaults.DefaultStyle] -> `MiuixTheme.styles.bottomSheet` ->
 * [style]. Root `background`, `cornerRadius`, `border`, and `contentPadding` style the sheet panel,
 * while [BottomSheetDefaults.TitlePart] and [BottomSheetDefaults.DragHandlePart] style the header
 * title and top drag handle.
 *
 * Use [LocalDismissState] inside `content` to request dismissal from inner composables.
 *
 * @param show Whether the [WindowBottomSheet] is shown.
 * @param modifier The modifier to be applied to the [WindowBottomSheet].
 * @param title Optional title. The header takes up space if any of [title], [startAction], or
 *   [endAction] is non-null (including `title = ""`). The drag handle is unaffected.
 * @param startAction Optional [Composable] to display on the start side of the title (e.g. a close button).
 * @param endAction Optional [Composable] to display on the end side of the title (e.g. a submit button).
 * @param enableWindowDim Whether to dim the window behind the [WindowBottomSheet].
 * @param sheetMaxWidth The maximum width of the [WindowBottomSheet].
 * @param onDismissRequest Will called when the user tries to dismiss the Dialog by clicking outside or pressing the back button.
 * @param onDismissFinished The callback when the [WindowBottomSheet] is completely dismissed.
 * @param outsideMargin The margin outside the [WindowBottomSheet].
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param allowDismiss Whether to allow dismissing the sheet via drag or back gesture.
 * @param enableNestedScroll Whether to enable nested scrolling for the content.
 * @param motion The enter, exit and settle motion. See [SheetMotion].
 * @param style [MiuixStyle] overrides applied on top of default and theme bottom sheet styles.
 * @param content The [Composable] content of the [WindowBottomSheet].
 */
@Composable
fun WindowBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    motion: SheetMotion = SheetMotion.Default,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val currentOnDismissRequest = rememberUpdatedState(onDismissRequest)

    BottomSheetContentLayout(
        show = show,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            if (visible) {
                WindowComponentHost(
                    onDismissRequest = {
                        if (allowDismiss) {
                            currentOnDismissRequest.value?.invoke()
                        }
                    },
                    content = hostContent,
                )
            }
        },
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        motion = motion,
        style = style,
        content = content,
    )
}
