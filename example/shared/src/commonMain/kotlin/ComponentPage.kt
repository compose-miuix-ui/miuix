// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import component.CascadingGlassMenu
import component.CascadingMenuTopBarAction
import component.arrowSection
import component.basicSliderSection
import component.bottomSheetSection
import component.cascadingMenuTestSection
import component.checkboxPreferenceSection
import component.colorPaletteSection
import component.colorPickerSection
import component.dialogSection
import component.dropdownPopupSection
import component.dropdownSection
import component.foregroundBlurSection
import component.iconMenuSection
import component.numberPickerSection
import component.progressiveBlurSection
import component.radioButtonSection
import component.rangeSliderSection
import component.sliderSection
import component.snackbarSection
import component.spinnerSection
import component.switchPreferenceSection
import component.textFieldPreferenceSection
import component.textMenuSection
import component.textureBlurSection
import component.verticalSliderSection
import navigation.ComponentDemo
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.LocalAppPageInsets
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

@Composable
fun ComponentPage(
    demo: ComponentDemo,
    padding: PaddingValues,
) {
    val navigator = LocalNavigator.current
    val glassTopBar = LocalAppState.current.topAppBarStyle == 1
    var useGlassPopup by remember { mutableStateOf(glassTopBar) }
    var showGlassMenu by remember { mutableStateOf(false) }
    val glassAnchor = rememberGlassPopupAnchor()
    var useWindowPopup by remember { mutableStateOf(false) }
    var dismissAllOnBackOrOutside by remember { mutableStateOf(false) }
    var cascadingSelection by remember { mutableStateOf("Name") }
    if (demo == ComponentDemo.Snackbar) {
        val snackbarHostState = remember { SnackbarHostState() }
        ComponentPageContent(
            title = demo.title,
            padding = padding,
            onBack = { navigator.pop() },
            extraTop = 0.dp,
            snackbarHost = { SnackbarHost(state = snackbarHostState) },
        ) {
            snackbarSection(snackbarHostState)
        }
    } else {
        ComponentPageContent(
            title = demo.title,
            padding = padding,
            onBack = { navigator.pop() },
            glassEnabled = isRuntimeShaderSupported() && when (demo) {
                ComponentDemo.Dialog, ComponentDemo.BottomSheet, ComponentDemo.ColorPicker, ComponentDemo.NumberPicker, ComponentDemo.Preferences -> true
                else -> false
            },
            extraTop = when (demo) {
                ComponentDemo.Dialog, ComponentDemo.BottomSheet, ComponentDemo.Slider, ComponentDemo.Preferences -> 0.dp
                else -> 12.dp
            },
            actions = {
                if (demo == ComponentDemo.Preferences) {
                    CascadingMenuTopBarAction(
                        onSelect = { cascadingSelection = it },
                        onShowGlassMenu = { showGlassMenu = !showGlassMenu },
                        selection = cascadingSelection,
                        glassAnchor = glassAnchor,
                        useGlassPopup = useGlassPopup,
                        useWindowPopup = useWindowPopup,
                        dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
                    )
                }
            },
            popups = { glassBackdrop ->
                if (demo == ComponentDemo.Preferences && useGlassPopup) {
                    CascadingGlassMenu(
                        onSelect = { cascadingSelection = it },
                        onDismissRequest = { showGlassMenu = false },
                        selection = cascadingSelection,
                        anchor = glassAnchor,
                        backdrop = glassBackdrop,
                        show = showGlassMenu,
                        dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
                    )
                }
            },
        ) { glassBackdrop ->
            when (demo) {
                ComponentDemo.Dialog -> dialogSection(glassBackdrop)

                ComponentDemo.BottomSheet -> bottomSheetSection(glassBackdrop)

                ComponentDemo.Slider -> {
                    basicSliderSection()
                    verticalSliderSection()
                }

                ComponentDemo.ColorPicker -> colorPickerSection(glassBackdrop)

                ComponentDemo.ColorPalette -> colorPaletteSection()

                ComponentDemo.NumberPicker -> numberPickerSection(glassBackdrop)

                ComponentDemo.Preferences -> {
                    cascadingMenuTestSection(
                        onUseGlassPopupChange = {
                            useGlassPopup = it
                            showGlassMenu = false
                        },
                        onUseWindowPopupChange = { useWindowPopup = it },
                        onDismissAllChange = { dismissAllOnBackOrOutside = it },
                        useGlassPopup = useGlassPopup,
                        useWindowPopup = useWindowPopup,
                        dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
                    )
                    switchPreferenceSection()
                    checkboxPreferenceSection()
                    radioButtonSection()
                    sliderSection()
                    rangeSliderSection()
                    arrowSection()
                    textFieldPreferenceSection()
                    dropdownSection()
                    spinnerSection()
                    textMenuSection()
                    dropdownPopupSection()
                    iconMenuSection()
                }

                ComponentDemo.TextureBlur -> textureBlurSection()

                ComponentDemo.ForegroundBlur -> foregroundBlurSection()

                ComponentDemo.ProgressiveBlur -> progressiveBlurSection()

                ComponentDemo.Snackbar -> error("Snackbar requires its own host")
            }
        }
    }
}

@Composable
private fun ComponentPageContent(
    title: String,
    padding: PaddingValues,
    onBack: () -> Unit,
    extraTop: Dp = 12.dp,
    snackbarHost: @Composable () -> Unit = {},
    glassEnabled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    popups: @Composable BoxScope.(LayerBackdrop?) -> Unit = {},
    content: LazyListScope.(LayerBackdrop?) -> Unit,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberBlurBackdrop()
    val glassBackdrop = if (glassEnabled) rememberLayerBackdrop() else null
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()
    val contentUnderTopBar by remember(lazyListState) {
        computedStateOf { lazyListState.canScrollBackward }
    }

    Box {
        Scaffold(
            modifier = Modifier.imePadding().then(if (glassBackdrop != null) Modifier.layerBackdrop(glassBackdrop) else Modifier),
            topBar = {
                BlurredBar(backdrop, backdrop != null) {
                    AdaptiveTopAppBar(
                        title = title,
                        showTopAppBar = appState.showTopAppBar,
                        isWideScreen = isWideScreen,
                        scrollBehavior = topAppBarScrollBehavior,
                        isContentScrolled = contentUnderTopBar,
                        color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                        navigationIcon = { BackNavigationIcon(onClick = onBack) },
                        actions = actions,
                    )
                }
            },
            snackbarHost = snackbarHost,
            contentWindowInsets = LocalAppPageInsets.current.contentInsets,
        ) { innerPadding ->
            val contentPadding = pageContentPadding(
                innerPadding,
                padding,
                extraTop = extraTop,
            )
            Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                    overscrollEffect = null,
                    contentPadding = contentPadding,
                ) {
                    content(glassBackdrop)
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
                VerticalScrollBar(
                    adapter = rememberScrollBarAdapter(lazyListState),
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    trackPadding = contentPadding,
                    topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
                )
            }
        }
        popups(glassBackdrop)
    }
}
