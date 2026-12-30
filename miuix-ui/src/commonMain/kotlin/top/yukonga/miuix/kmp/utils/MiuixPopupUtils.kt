// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import top.yukonga.miuix.kmp.anim.DecelerateEasing
import top.yukonga.miuix.kmp.anim.SinOutEasing
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A util class for show popup and dialog.
 */
class MiuixPopupUtils {

    @Stable
    class PopupState(
        val showState: MutableState<Boolean>,
        val zIndex: Float,
    ) {
        var enterTransition by mutableStateOf<EnterTransition?>(null)
        var exitTransition by mutableStateOf<ExitTransition?>(null)
        var enableWindowDim by mutableStateOf(true)
        var enableBackHandler by mutableStateOf(true)
        var enableTouchBlocking by mutableStateOf(true)
        var dimEnterTransition by mutableStateOf<EnterTransition?>(null)
        var dimExitTransition by mutableStateOf<ExitTransition?>(null)
        var content by mutableStateOf<@Composable () -> Unit>({})
    }

    @Stable
    class DialogState(
        val showState: MutableState<Boolean>,
        val zIndex: Float,
    ) {
        var enterTransition by mutableStateOf<EnterTransition?>(null)
        var exitTransition by mutableStateOf<ExitTransition?>(null)
        var enableWindowDim by mutableStateOf(true)
        var enableAutoLargeScreen by mutableStateOf(true)
        var dimEnterTransition by mutableStateOf<EnterTransition?>(null)
        var dimExitTransition by mutableStateOf<ExitTransition?>(null)
        var dimAlpha by mutableStateOf<MutableState<Float>?>(null)
        var onDismissFinished by mutableStateOf<(() -> Unit)?>(null)
        var content by mutableStateOf<@Composable () -> Unit>({})
    }

    companion object {
        private var nextZIndex = 1f

        private val DialogDimEnter: EnterTransition =
            fadeIn(animationSpec = tween(300, easing = DecelerateEasing(1.5f)))
        private val DialogDimExit: ExitTransition =
            fadeOut(animationSpec = tween(250, easing = DecelerateEasing(1.5f)))

        private val PopupDimEnter: EnterTransition =
            fadeIn(animationSpec = tween(300, easing = SinOutEasing))
        private val PopupDimExit: ExitTransition =
            fadeOut(animationSpec = tween(150, easing = SinOutEasing))

        private val ConsumeAllPointerInput: Modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    var i = 0
                    val n = event.changes.size
                    while (i < n) {
                        event.changes[i].consume()
                        i++
                    }
                }
            }
        }

        @Composable
        private fun rememberDefaultDialogEnterTransition(largeScreen: Boolean): EnterTransition = remember(largeScreen) {
            if (largeScreen) {
                fadeIn(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 438.6f, visibilityThreshold = 0.001f),
                ) + scaleIn(
                    initialScale = 0.8f,
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 438.6f, visibilityThreshold = 0.001f),
                )
            } else {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 450f),
                )
            }
        }

        @Composable
        private fun rememberDefaultDialogExitTransition(largeScreen: Boolean): ExitTransition = remember(largeScreen) {
            if (largeScreen) {
                fadeOut(
                    animationSpec = tween(200, easing = DecelerateEasing(1.5f)),
                ) + scaleOut(
                    targetScale = 0.8f,
                    animationSpec = tween(200, easing = DecelerateEasing(1.5f)),
                )
            } else {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(200, easing = DecelerateEasing(1.5f)),
                )
            }
        }

        @Composable
        private fun rememberDefaultPopupEnterTransition(): EnterTransition = remember {
            fadeIn(animationSpec = tween(durationMillis = 200))
        }

        @Composable
        private fun rememberDefaultPopupExitTransition(): ExitTransition = remember {
            fadeOut(animationSpec = tween(durationMillis = 150))
        }

        /**
         * Create a dialog layout.
         *
         * @param visible The show state controller for this specific dialog.
         * @param enterTransition Optional, custom enter animation for dialog content.
         * @param exitTransition Optional, custom exit animation for dialog content.
         * @param enableWindowDim Whether to dim the window behind the dialog.
         * @param enableAutoLargeScreen Whether to automatically detect large screen and adjust animations.
         * @param dimEnterTransition Optional, custom enter animation for dim layer.
         * @param dimExitTransition Optional, custom exit animation for dim layer.
         * @param dimAlpha Optional, a mutable state to dynamically control the dim layer alpha (0f-1f).
         *   When provided, the dim layer will use this alpha value instead of default animations.
         * @param onDismissFinished The callback when the [OverlayDialog] is completely dismissed.
         * @param renderInRootScaffold Whether to render the dialog in the root (outermost) [Scaffold].
         *   When true (default), the dialog covers the full screen. When false, it renders within the
         *   current [Scaffold]'s bounds.
         * @param content The [Composable] content of the dialog.
         */
        @Composable
        fun DialogLayout(
            visible: MutableState<Boolean>,
            enterTransition: EnterTransition? = null,
            exitTransition: ExitTransition? = null,
            enableWindowDim: Boolean = true,
            enableAutoLargeScreen: Boolean = true,
            dimEnterTransition: EnterTransition? = null,
            dimExitTransition: ExitTransition? = null,
            dimAlpha: MutableState<Float>? = null,
            onDismissFinished: (() -> Unit)? = null,
            renderInRootScaffold: Boolean = true,
            content: (@Composable () -> Unit)? = null,
        ) {
            if (content == null) {
                if (visible.value) visible.value = false
                return
            }

            val dialogStates = if (renderInRootScaffold) {
                LocalRootDialogStates.current ?: LocalDialogStates.current
            } else {
                LocalDialogStates.current
            }

            val state = remember(visible, dialogStates) {
                Snapshot.withoutReadObservation {
                    dialogStates.firstOrNull { it.showState === visible }
                } ?: DialogState(showState = visible, zIndex = nextZIndex++)
            }

            val latestEnter by rememberUpdatedState(enterTransition)
            val latestExit by rememberUpdatedState(exitTransition)
            val latestEnableDim by rememberUpdatedState(enableWindowDim)
            val latestEnableAutoLargeScreen by rememberUpdatedState(enableAutoLargeScreen)
            val latestDimEnter by rememberUpdatedState(dimEnterTransition)
            val latestDimExit by rememberUpdatedState(dimExitTransition)
            val latestDimAlpha by rememberUpdatedState(dimAlpha)
            val latestOnDismissFinished by rememberUpdatedState(onDismissFinished)
            val latestContent by rememberUpdatedState(content)

            SideEffect {
                state.enterTransition = latestEnter
                state.exitTransition = latestExit
                state.enableWindowDim = latestEnableDim
                state.enableAutoLargeScreen = latestEnableAutoLargeScreen
                state.dimEnterTransition = latestDimEnter
                state.dimExitTransition = latestDimExit
                state.dimAlpha = latestDimAlpha
                state.onDismissFinished = latestOnDismissFinished
                state.content = latestContent
            }

            LaunchedEffect(visible.value) {
                if (visible.value && dialogStates.none { it.showState === state.showState }) {
                    dialogStates.add(state)
                }
            }

            DisposableEffect(state.showState) {
                if (dialogStates.none { it.showState === state.showState }) {
                    dialogStates.add(state)
                }
                onDispose {
                    if (state.showState.value) {
                        state.showState.value = false
                    }
                }
            }
        }

        /**
         * Create a popup layout.
         *
         * @param visible The show state controller for this specific popup.
         * @param enterTransition Optional, custom enter animation for popup content.
         * @param exitTransition Optional, custom exit animation for popup content.
         * @param enableWindowDim Whether to dim the window behind the popup.
         * @param enableBackHandler Whether to intercept back events while the popup is visible.
         * @param dimEnterTransition Optional, custom enter animation for dim layer.
         * @param dimExitTransition Optional, custom exit animation for dim layer.
         * @param renderInRootScaffold Whether to render the popup in the root (outermost) [Scaffold].
         *   When true (default), the popup covers the full screen. When false, it renders within the
         *   current [Scaffold]'s bounds.
         * @param enableTouchBlocking Whether the popup's backdrop layer consumes touches behind the
         *   popup. Set to `false` during exit animations to let touches pass through immediately.
         * @param content The [Composable] content of the popup.
         */
        @Composable
        fun PopupLayout(
            visible: MutableState<Boolean>,
            enterTransition: EnterTransition? = null,
            exitTransition: ExitTransition? = null,
            enableWindowDim: Boolean = true,
            enableBackHandler: Boolean = true,
            dimEnterTransition: EnterTransition? = null,
            dimExitTransition: ExitTransition? = null,
            renderInRootScaffold: Boolean = true,
            enableTouchBlocking: Boolean = true,
            content: (@Composable () -> Unit)? = null,
        ) {
            if (content == null) {
                if (visible.value) visible.value = false
                return
            }

            val popupStates = if (renderInRootScaffold) {
                LocalRootPopupStates.current ?: LocalPopupStates.current
            } else {
                LocalPopupStates.current
            }

            val state = remember(visible, popupStates) {
                Snapshot.withoutReadObservation {
                    popupStates.firstOrNull { it.showState === visible }
                } ?: PopupState(showState = visible, zIndex = nextZIndex++)
            }

            val latestEnter by rememberUpdatedState(enterTransition)
            val latestExit by rememberUpdatedState(exitTransition)
            val latestEnableDim by rememberUpdatedState(enableWindowDim)
            val latestEnableBackHandler by rememberUpdatedState(enableBackHandler)
            val latestEnableTouchBlocking by rememberUpdatedState(enableTouchBlocking)
            val latestDimEnter by rememberUpdatedState(dimEnterTransition)
            val latestDimExit by rememberUpdatedState(dimExitTransition)
            val latestContent by rememberUpdatedState(content)

            SideEffect {
                state.enterTransition = latestEnter
                state.exitTransition = latestExit
                state.enableWindowDim = latestEnableDim
                state.enableBackHandler = latestEnableBackHandler
                state.enableTouchBlocking = latestEnableTouchBlocking
                state.dimEnterTransition = latestDimEnter
                state.dimExitTransition = latestDimExit
                state.content = latestContent
            }

            LaunchedEffect(visible.value) {
                if (visible.value && popupStates.none { it.showState === state.showState }) {
                    popupStates.add(state)
                }
            }

            DisposableEffect(state.showState) {
                if (popupStates.none { it.showState === state.showState }) {
                    popupStates.add(state)
                }
                onDispose {
                    if (state.showState.value) {
                        state.showState.value = false
                    }
                }
            }
        }

        @Composable
        private fun DialogEntry(
            dialogState: DialogState,
            largeScreen: Boolean,
        ) {
            val visibleState = remember { MutableTransitionState(false) }
            var pendingOpen by remember { mutableStateOf(false) }
            var lastTarget by remember { mutableStateOf(false) }
            val contentMounted = remember { booleanArrayOf(false) }
            val hasFocus = remember { booleanArrayOf(false) }
            val keyboardController = LocalSoftwareKeyboardController.current
            val dialogStates = LocalDialogStates.current

            LaunchedEffect(dialogState.showState.value) {
                val newTarget = dialogState.showState.value
                if (newTarget) {
                    if (!visibleState.isIdle && !lastTarget) {
                        pendingOpen = true
                    } else {
                        visibleState.targetState = true
                    }
                } else {
                    if (hasFocus[0]) {
                        keyboardController?.hide()
                    }
                    pendingOpen = false
                    visibleState.targetState = false
                    if (!contentMounted[0] && !visibleState.currentState && visibleState.isIdle) {
                        dialogStates.removeAll { it.showState === dialogState.showState }
                    }
                }
                lastTarget = newTarget
            }
            LaunchedEffect(visibleState.isIdle, pendingOpen) {
                if (pendingOpen && visibleState.isIdle) {
                    pendingOpen = false
                    visibleState.targetState = true
                }
            }

            val effectiveLargeScreen = largeScreen && dialogState.enableAutoLargeScreen

            Box(modifier = Modifier.fillMaxSize()) {
                if (dialogState.enableWindowDim) {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        modifier = Modifier.zIndex(dialogState.zIndex - 0.001f),
                        enter = dialogState.dimEnterTransition ?: DialogDimEnter,
                        exit = dialogState.dimExitTransition ?: DialogDimExit,
                    ) {
                        val baseColor = MiuixTheme.colorScheme.windowDimming
                        val dimAlphaState = dialogState.dimAlpha

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(ConsumeAllPointerInput)
                                .drawBehind {
                                    val alpha = dimAlphaState?.value?.coerceIn(0f, 1f) ?: 1f
                                    drawRect(baseColor.copy(alpha = baseColor.alpha * alpha))
                                },
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        modifier = Modifier.zIndex(dialogState.zIndex - 0.002f),
                        enter = dialogState.dimEnterTransition ?: EnterTransition.None,
                        exit = dialogState.dimExitTransition ?: ExitTransition.None,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(ConsumeAllPointerInput),
                        )
                    }
                }

                AnimatedVisibility(
                    visibleState = visibleState,
                    modifier = Modifier.zIndex(dialogState.zIndex),
                    enter = dialogState.enterTransition ?: rememberDefaultDialogEnterTransition(effectiveLargeScreen),
                    exit = dialogState.exitTransition ?: rememberDefaultDialogExitTransition(effectiveLargeScreen),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onFocusChanged { hasFocus[0] = it.hasFocus },
                    ) {
                        // Defer insertion via movableContentOf until caller slots finish recomposing,
                        // preventing stale lambda captures on the opening frame.
                        val content = remember(dialogState) { movableContentOf { dialogState.content() } }
                        content()
                    }
                    DisposableEffect(dialogState.showState) {
                        contentMounted[0] = true
                        onDispose {
                            contentMounted[0] = false
                            hasFocus[0] = false
                            if (!dialogState.showState.value) {
                                dialogState.onDismissFinished?.invoke()
                                dialogStates.removeAll { it.showState === dialogState.showState }
                            }
                        }
                    }
                }
            }
        }

        @OptIn(ExperimentalComposeUiApi::class)
        @Composable
        private fun PopupEntry(
            popupState: PopupState,
        ) {
            val visibleState = remember { MutableTransitionState(false) }
            var pendingOpen by remember { mutableStateOf(false) }
            var lastTarget by remember { mutableStateOf(false) }
            val contentMounted = remember { booleanArrayOf(false) }
            val popupStates = LocalPopupStates.current
            LaunchedEffect(popupState.showState.value) {
                val newTarget = popupState.showState.value
                if (newTarget) {
                    if (!visibleState.isIdle && !lastTarget) {
                        pendingOpen = true
                    } else {
                        visibleState.targetState = true
                    }
                } else {
                    pendingOpen = false
                    visibleState.targetState = false
                    if (!contentMounted[0] && !visibleState.currentState && visibleState.isIdle) {
                        popupStates.removeAll { it.showState === popupState.showState }
                    }
                }
                lastTarget = newTarget
            }
            LaunchedEffect(visibleState.isIdle, pendingOpen) {
                if (pendingOpen && visibleState.isIdle) {
                    pendingOpen = false
                    visibleState.targetState = true
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (popupState.enableWindowDim) {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        modifier = Modifier.zIndex(popupState.zIndex - 0.001f),
                        enter = popupState.dimEnterTransition ?: PopupDimEnter,
                        exit = popupState.dimExitTransition ?: PopupDimExit,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (popupState.enableTouchBlocking) ConsumeAllPointerInput else Modifier)
                                .background(MiuixTheme.colorScheme.windowDimming),
                        )
                    }
                } else if (popupState.enableTouchBlocking) {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        modifier = Modifier.zIndex(popupState.zIndex - 0.002f),
                        enter = popupState.dimEnterTransition ?: EnterTransition.None,
                        exit = popupState.dimExitTransition ?: ExitTransition.None,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(ConsumeAllPointerInput),
                        )
                    }
                }

                AnimatedVisibility(
                    visibleState = visibleState,
                    modifier = Modifier.zIndex(popupState.zIndex),
                    enter = popupState.enterTransition ?: rememberDefaultPopupEnterTransition(),
                    exit = popupState.exitTransition ?: rememberDefaultPopupExitTransition(),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Defer insertion until caller slots finish recomposing; see DialogEntry.
                        val content = remember(popupState) { movableContentOf { popupState.content() } }
                        content()
                    }
                    DisposableEffect(popupState.showState) {
                        contentMounted[0] = true
                        onDispose {
                            contentMounted[0] = false
                            if (!popupState.showState.value) {
                                popupStates.removeAll { it.showState === popupState.showState }
                            }
                        }
                    }
                }

                val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
                NavigationBackHandler(
                    state = navigationEventState,
                    isBackEnabled = popupState.enableBackHandler && (visibleState.currentState || visibleState.targetState),
                    onBackCompleted = {
                        popupState.showState.value = false
                    },
                )
            }
        }

        /**
         * A host for show popup and dialog. Already added to the [Scaffold] by default.
         */
        @Composable
        fun MiuixPopupHost() {
            val dialogStates = LocalDialogStates.current
            val popupStates = LocalPopupStates.current
            val largeScreen = isLargeScreen()

            for (state in dialogStates) {
                key(state.showState) {
                    DialogEntry(
                        dialogState = state,
                        largeScreen = largeScreen,
                    )
                }
            }

            for (state in popupStates) {
                key(state.showState) {
                    PopupEntry(
                        popupState = state,
                    )
                }
            }

            LaunchedEffect(dialogStates.size, popupStates.size) {
                if (dialogStates.isEmpty() && popupStates.isEmpty()) {
                    nextZIndex = 1f
                }
            }
            DisposableEffect(Unit) {
                onDispose {
                    // Do not clear the currently displayed window to prevent it from getting stuck in the display state.
                    dialogStates.removeAll {
                        !it.showState.value
                    }
                    popupStates.removeAll {
                        !it.showState.value
                    }
                    // nextZIndex = 1f // Allow Z to continue stacking.
                }
            }
        }
    }
}

@Composable
internal fun isLargeScreen(): Boolean {
    val windowInfo = LocalWindowInfo.current
    val windowWidth = windowInfo.containerDpSize.width
    val windowHeight = windowInfo.containerDpSize.height
    return windowHeight >= 480.dp && windowWidth >= 840.dp
}

internal val LocalPopupStates = staticCompositionLocalOf { mutableStateListOf<MiuixPopupUtils.PopupState>() }
internal val LocalDialogStates = staticCompositionLocalOf { mutableStateListOf<MiuixPopupUtils.DialogState>() }
internal val LocalRootDialogStates = staticCompositionLocalOf<MutableList<MiuixPopupUtils.DialogState>?> { null }
internal val LocalRootPopupStates = staticCompositionLocalOf<MutableList<MiuixPopupUtils.PopupState>?> { null }
