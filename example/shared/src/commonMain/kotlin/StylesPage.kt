// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbBarDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RangeSlider
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarDefaults
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.TooltipDefaults
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.AppSettings
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleMotion
import top.yukonga.miuix.kmp.style.MiuixStyles
import top.yukonga.miuix.kmp.style.ProvideMiuixStyles
import top.yukonga.miuix.kmp.style.arrowPreference
import top.yukonga.miuix.kmp.style.dropdownPreference
import top.yukonga.miuix.kmp.style.radioButtonPreference
import top.yukonga.miuix.kmp.style.switchPreference
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.MiuixPopupHost
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.LocalAppPageInsets
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

private val PresetTabs = listOf("Miuix", "Outlined", "Soft Pill")
private val ContourDemoTabs = listOf("All", "Buttons", "Inputs", "Tabs", "Cards", "Surfaces")
private val DemoBreadcrumbs = listOf(
    BreadcrumbItem("miuix", "Miuix"),
    BreadcrumbItem("styles", "Styles"),
    BreadcrumbItem("nav", "Navigation"),
    BreadcrumbItem("preview", "Preview"),
)

private val OutlinedDesignStyles = MiuixStyles {
    button = MiuixStyle {
        cornerRadius(8.dp)
        border(1.5.dp, colors.outline)
        pressed {
            animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
                scale(0.96f)
                borderColor(colors.primary)
            }
        }
    }
    card = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
    }
    switch = MiuixStyle {
        cornerRadius(6.dp)
        part(SwitchDefaults.ThumbPart) {
            cornerRadius(4.dp)
        }
    }
    checkbox = MiuixStyle {
        cornerRadius(6.dp)
        border(1.5.dp, colors.outline)
        triStateToggleOn {
            borderColor(colors.primary)
        }
        triStateToggleIndeterminate {
            borderColor(colors.primary)
        }
        disabled {
            borderColor(colors.outline.copy(alpha = 0.45f))
            triStateToggleOn {
                borderColor(colors.disabledPrimaryButton)
            }
            triStateToggleIndeterminate {
                borderColor(colors.disabledPrimaryButton)
            }
        }
    }
    radioButton = MiuixStyle {
        cornerRadius(6.dp)
        border(1.5.dp, colors.outline)
        selected {
            borderColor(colors.primary)
        }
        disabled {
            borderColor(colors.outline.copy(alpha = 0.45f))
            selected {
                borderColor(colors.disabledPrimaryButton)
            }
        }
    }
    iconButton = MiuixStyle {
        cornerRadius(8.dp)
        border(1.dp, colors.outline)
        holdDown {
            animate {
                borderColor(colors.primary)
                background(colors.tertiaryContainer)
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    floatingActionButton = MiuixStyle {
        cornerRadius(14.dp)
        border(1.5.dp, colors.onPrimary.copy(alpha = 0.35f))
        pressed {
            animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
                scale(0.94f)
            }
        }
    }
    surface = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
    }
    tabRow = MiuixStyle {
        part(TabRowDefaults.IndicatorPart) {
            cornerRadius(6.dp)
            border(1.dp, colors.primary)
        }
        part(TabRowDefaults.TabPart) {
            cornerRadius(6.dp)
        }
    }
    tabRowWithContour = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
        part(TabRowDefaults.IndicatorPart) {
            cornerRadius(6.dp)
            border(1.dp, colors.primary)
        }
        part(TabRowDefaults.TabPart) {
            cornerRadius(6.dp)
        }
    }
    textField = MiuixStyle {
        cornerRadius(8.dp)
        background(colors.surface)
        animate {
            border(1.dp, colors.outline)
        }
        focused {
            animate {
                border(2.dp, colors.primary)
            }
        }
        part(TextFieldDefaults.LabelPart) {
            focused {
                contentColor(colors.primary)
            }
        }
    }
    badge = MiuixStyle {
        cornerRadius(6.dp)
        border(1.dp, colors.onError.copy(alpha = 0.35f))
    }
    divider = MiuixStyle {
        background(colors.outline)
    }
    smallTitle = MiuixStyle {
        contentColor(colors.primary)
    }
    linearProgressIndicator = MiuixStyle {
        cornerRadius(3.dp)
        height(8.dp)
        border(1.dp, colors.outline)
    }
    circularProgressIndicator = MiuixStyle {
        borderWidth(3.dp)
    }
    infiniteProgressIndicator = MiuixStyle {
        contentColor(colors.primary)
    }
    snackbar = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
        part(SnackbarDefaults.ActionPart) {
            cornerRadius(6.dp)
        }
    }
    slider = MiuixStyle {
        cornerRadius(6.dp)
        border(1.dp, colors.outline)
    }
    basicComponent = MiuixStyle {
        holdDown {
            background(colors.tertiaryContainer)
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.primary)
        }
    }
    breadcrumbBar = MiuixStyle {
        part(BreadcrumbBarDefaults.ItemPart) {
            cornerRadius(6.dp)
            border(1.dp, colors.outline)
            selected {
                borderColor(colors.primary)
            }
        }
    }
    floatingToolbar = MiuixStyle {
        cornerRadius(12.dp)
        border(1.dp, colors.outline)
    }
    searchBar = MiuixStyle {
        cornerRadius(8.dp)
        background(colors.surface)
        border(1.dp, colors.outline)
        focused {
            animate {
                border(2.dp, colors.primary)
            }
        }
    }
    topAppBar = MiuixStyle {
        background(colors.surfaceContainer)
        border(1.dp, colors.outline)
        contentColor(colors.primary)
    }
    navigationBar = MiuixStyle {
        background(colors.surfaceContainer)
        border(1.dp, colors.outline)
    }
    floatingNavigationBar = MiuixStyle {
        cornerRadius(12.dp)
        border(1.dp, colors.outline)
    }
    navigationBarItem = MiuixStyle {
        selected {
            contentColor(colors.primary)
        }
    }
    navigationRail = MiuixStyle {
        background(colors.surfaceContainer)
    }
    navigationRailItem = MiuixStyle {
        selected {
            contentColor(colors.primary)
        }
        part(NavigationRailDefaults.IndicatorPart) {
            cornerRadius(6.dp)
            selected {
                border(1.dp, colors.primary)
            }
        }
    }
    plainTooltip = MiuixStyle {
        cornerRadius(6.dp)
        border(1.dp, colors.outline)
    }
    richTooltip = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
        part(TooltipDefaults.TitlePart) {
            contentColor(colors.primary)
        }
    }
    dropdownItem = MiuixStyle {
        selected {
            contentColor(colors.primary)
        }
    }
    listPopup = MiuixStyle {
        cornerRadius(10.dp)
        border(1.dp, colors.outline)
    }
    dialog = MiuixStyle {
        cornerRadius(14.dp)
        border(1.5.dp, colors.outline)
        part(DialogDefaults.TitlePart) {
            contentColor(colors.primary)
        }
    }
    bottomSheet = MiuixStyle {
        cornerRadius(topStart = 14.dp, topEnd = 14.dp)
        border(1.dp, colors.outline)
        part(BottomSheetDefaults.DragHandlePart) {
            contentColor(colors.primary.copy(alpha = 0.35f))
        }
    }
    numberPicker = MiuixStyle {
        selected {
            contentColor(colors.primary)
        }
    }
    pullToRefresh = MiuixStyle {
        contentColor(colors.primary)
    }
    scrollBar = MiuixStyle {
        contentColor(colors.primary.copy(alpha = 0.35f))
        width(4.dp)
    }
    arrowPreference = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.primary)
        }
    }
    switchPreference = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 14.dp)
    }
    dropdownPreference = MiuixStyle {
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.primary)
        }
    }
    radioButtonPreference = MiuixStyle {
        contentPadding(horizontal = 16.dp, vertical = 12.dp)
    }
}

private val SoftPillDesignStyles = MiuixStyles {
    button = MiuixStyle {
        cornerRadius(24.dp)
        pressed {
            animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
                scale(0.95f)
            }
        }
    }
    card = MiuixStyle {
        cornerRadius(24.dp)
    }
    switch = MiuixStyle {
        checked {
            background(colors.tertiaryContainer)
        }
        part(SwitchDefaults.ThumbPart) {
            checked {
                background(colors.onTertiaryContainer)
            }
        }
    }
    checkbox = MiuixStyle {
        triStateToggleOn {
            background(colors.tertiaryContainer)
            contentColor(colors.onTertiaryContainer)
        }
        triStateToggleIndeterminate {
            background(colors.tertiaryContainer)
            contentColor(colors.onTertiaryContainer)
        }
    }
    radioButton = MiuixStyle {
        contentColor(colors.onTertiaryContainer)
        selected {
            background(colors.tertiaryContainer)
        }
    }
    iconButton = MiuixStyle {
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
        holdDown {
            animate {
                background(colors.primary)
                contentColor(colors.onPrimary)
            }
        }
    }
    floatingActionButton = MiuixStyle {
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
        pressed {
            animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
                scale(0.93f)
            }
        }
    }
    surface = MiuixStyle {
        cornerRadius(22.dp)
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    tabRow = MiuixStyle {
        part(TabRowDefaults.IndicatorPart) {
            cornerRadius(20.dp)
            background(colors.tertiaryContainer)
        }
        part(TabRowDefaults.TabPart) {
            cornerRadius(20.dp)
            selected {
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    tabRowWithContour = MiuixStyle {
        cornerRadius(22.dp)
        part(TabRowDefaults.IndicatorPart) {
            cornerRadius(18.dp)
            background(colors.tertiaryContainer)
        }
        part(TabRowDefaults.TabPart) {
            cornerRadius(18.dp)
            selected {
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    textField = MiuixStyle {
        cornerRadius(24.dp)
        background(colors.tertiaryContainer.copy(alpha = 0.65f))
        focused {
            animate {
                border(2.dp, colors.onTertiaryContainer)
            }
        }
        part(TextFieldDefaults.LabelPart) {
            focused {
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    badge = MiuixStyle {
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    divider = MiuixStyle {
        background(colors.tertiaryContainer)
    }
    smallTitle = MiuixStyle {
        contentColor(colors.onTertiaryContainer)
    }
    linearProgressIndicator = MiuixStyle {
        height(10.dp)
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    circularProgressIndicator = MiuixStyle {
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    infiniteProgressIndicator = MiuixStyle {
        contentColor(colors.onTertiaryContainer)
    }
    snackbar = MiuixStyle {
        cornerRadius(24.dp)
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
        part(SnackbarDefaults.ActionPart) {
            background(colors.onTertiaryContainer)
            contentColor(colors.tertiaryContainer)
        }
        part(SnackbarDefaults.DismissActionPart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
    slider = MiuixStyle {
        contentColor(colors.tertiaryContainer)
        part(SliderDefaults.ThumbPart) {
            background(colors.onTertiaryContainer)
        }
    }
    basicComponent = MiuixStyle {
        holdDown {
            background(colors.tertiaryContainer.copy(alpha = 0.6f))
        }
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
    breadcrumbBar = MiuixStyle {
        part(BreadcrumbBarDefaults.ItemPart) {
            selected {
                background(colors.tertiaryContainer)
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    floatingToolbar = MiuixStyle {
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    searchBar = MiuixStyle {
        background(colors.tertiaryContainer.copy(alpha = 0.65f))
        focused {
            animate {
                border(2.dp, colors.onTertiaryContainer)
            }
        }
    }
    topAppBar = MiuixStyle {
        background(colors.tertiaryContainer.copy(alpha = 0.45f))
        contentColor(colors.onTertiaryContainer)
    }
    navigationBar = MiuixStyle {
        background(colors.tertiaryContainer.copy(alpha = 0.45f))
    }
    floatingNavigationBar = MiuixStyle {
        background(colors.tertiaryContainer)
    }
    navigationBarItem = MiuixStyle {
        contentColor(colors.onTertiaryContainer.copy(alpha = 0.45f))
        selected {
            contentColor(colors.onTertiaryContainer)
        }
    }
    navigationRail = MiuixStyle {
        background(colors.tertiaryContainer.copy(alpha = 0.45f))
    }
    navigationRailItem = MiuixStyle {
        selected {
            contentColor(colors.onTertiaryContainer)
        }
        part(NavigationRailDefaults.IndicatorPart) {
            cornerRadius(24.dp)
            selected {
                background(colors.tertiaryContainer)
            }
        }
    }
    plainTooltip = MiuixStyle {
        cornerRadius(16.dp)
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
    }
    richTooltip = MiuixStyle {
        cornerRadius(22.dp)
        background(colors.tertiaryContainer)
        contentColor(colors.onTertiaryContainer)
        part(TooltipDefaults.TitlePart) {
            contentColor(colors.onTertiaryContainer)
        }
        part(TooltipDefaults.ActionPart) {
            contentColor(colors.primary)
        }
    }
    dropdownItem = MiuixStyle {
        selected {
            background(colors.tertiaryContainer)
            contentColor(colors.onTertiaryContainer)
        }
        part(DropdownDefaults.IndicatorPart) {
            selected {
                contentColor(colors.onTertiaryContainer)
            }
        }
    }
    listPopup = MiuixStyle {
        cornerRadius(22.dp)
    }
    dialog = MiuixStyle {
        cornerRadius(28.dp)
        background(colors.surfaceContainerHigh)
        part(DialogDefaults.TitlePart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
    bottomSheet = MiuixStyle {
        cornerRadius(topStart = 32.dp, topEnd = 32.dp)
        part(BottomSheetDefaults.DragHandlePart) {
            contentColor(colors.onTertiaryContainer.copy(alpha = 0.35f))
        }
    }
    numberPicker = MiuixStyle {
        selected {
            contentColor(colors.onTertiaryContainer)
        }
    }
    pullToRefresh = MiuixStyle {
        contentColor(colors.onTertiaryContainer)
    }
    scrollBar = MiuixStyle {
        contentColor(colors.onTertiaryContainer.copy(alpha = 0.35f))
        width(5.dp)
    }
    arrowPreference = MiuixStyle {
        background(colors.tertiaryContainer.copy(alpha = 0.35f))
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
    switchPreference = MiuixStyle {
        contentPadding(horizontal = 18.dp, vertical = 14.dp)
    }
    dropdownPreference = MiuixStyle {
        part(BasicComponentDefaults.SummaryPart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
    radioButtonPreference = MiuixStyle {
        part(BasicComponentDefaults.TitlePart) {
            contentColor(colors.onTertiaryContainer)
        }
    }
}

private val PaddedCardStyle = MiuixStyle {
    contentPadding(16.dp)
}

private val StatefulPressButtonStyle = ButtonDefaults.PrimaryStyle then MiuixStyle {
    pressed {
        animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
            scale(0.95f)
            background(colors.primaryVariant)
        }
    }
    hovered {
        animate(MiuixStyleMotion.HoverEnter, MiuixStyleMotion.HoverExit) {
            border(2.dp, colors.onPrimary.copy(alpha = 0.4f))
        }
    }
}

private val HoldDownCardStyle = MiuixStyle {
    contentPadding(16.dp)
    holdDown {
        animate {
            border(2.dp, colors.primary)
            background(colors.surfaceContainerHigh)
        }
    }
}

private val CustomPartSwitchStyle = MiuixStyle {
    border(1.dp, colors.outline)
    checked {
        borderColor(colors.primary)
    }
    part(SwitchDefaults.ThumbPart) {
        size(18.dp)
        cornerRadius(9.dp)
    }
}

private val InteractiveSurfaceStyle = MiuixStyle {
    contentPadding(horizontal = 14.dp, vertical = 12.dp)
    pressed {
        animate(MiuixStyleMotion.PressEnter, MiuixStyleMotion.PressExit) {
            scale(0.97f)
            border(1.5.dp, colors.primary)
        }
    }
}

@Composable
fun StylesPage(
    padding: PaddingValues,
) {
    val navigator = LocalNavigator.current
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val focusManager = LocalFocusManager.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()

    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface

    val lazyListState = rememberLazyListState()
    val contentUnderTopBar by remember(lazyListState) {
        computedStateOf { lazyListState.canScrollBackward }
    }

    var selectedPreset by rememberSaveable { mutableIntStateOf(0) }
    var controlsEnabled by rememberSaveable { mutableStateOf(true) }
    var cardHoldDown by rememberSaveable { mutableStateOf(false) }
    var switchA by rememberSaveable { mutableStateOf(true) }
    var switchB by rememberSaveable { mutableStateOf(false) }
    var checkboxStateIndex by rememberSaveable { mutableIntStateOf(1) }
    var selectedRadio by rememberSaveable { mutableIntStateOf(0) }
    var iconHoldDown by rememberSaveable { mutableStateOf(false) }
    var fabClicks by rememberSaveable { mutableIntStateOf(0) }
    var surfaceClicks by rememberSaveable { mutableIntStateOf(0) }
    var contourTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var sliderValue by rememberSaveable { mutableFloatStateOf(0.6f) }
    var rangeStart by rememberSaveable { mutableFloatStateOf(0.2f) }
    var rangeEnd by rememberSaveable { mutableFloatStateOf(0.8f) }
    var basicHoldDown by rememberSaveable { mutableStateOf(false) }
    var breadcrumbIndex by rememberSaveable { mutableIntStateOf(DemoBreadcrumbs.lastIndex) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var previewNavIndex by rememberSaveable { mutableIntStateOf(0) }
    var previewRailIndex by rememberSaveable { mutableIntStateOf(0) }
    var pickerValue by rememberSaveable { mutableIntStateOf(5) }
    var showDemoDialog by remember { mutableStateOf(false) }
    var showDemoSheet by remember { mutableStateOf(false) }
    var showDemoPopup by remember { mutableStateOf(false) }
    var selectedPopupOption by rememberSaveable { mutableIntStateOf(0) }
    var prefSwitchEnabled by rememberSaveable { mutableStateOf(true) }
    var prefDropdownIndex by rememberSaveable { mutableIntStateOf(0) }
    var prefRadioSelected by rememberSaveable { mutableIntStateOf(0) }
    val plainTooltipState = rememberTooltipState(isPersistent = false)
    val richTooltipState = rememberTooltipState(isPersistent = true)
    val textFieldState = rememberTextFieldState(initialText = "")
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val checkboxState = when (checkboxStateIndex) {
        0 -> ToggleableState.Off
        1 -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }

    val activeStyles = when (selectedPreset) {
        1 -> OutlinedDesignStyles
        2 -> SoftPillDesignStyles
        else -> MiuixStyles.Default
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Styles API",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = topAppBarScrollBehavior,
                    isContentScrolled = contentUnderTopBar,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(
                            onClick = { navigator.pop() },
                        )
                    },
                )
            }
        },
        snackbarHost = {
            ProvideMiuixStyles(activeStyles) {
                SnackbarHost(snackbarHostState)
            }
        },
        popupHost = {
            ProvideMiuixStyles(activeStyles) {
                MiuixPopupHost()
            }
        },
        contentWindowInsets = LocalAppPageInsets.current.contentInsets,
    ) { innerPadding ->
        val contentPadding = pageContentPadding(
            innerPadding,
            padding,
            extraBottom = 12.dp,
        )
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            ProvideMiuixStyles(activeStyles) {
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
                    item(key = "preset") {
                        SmallTitle(text = "Theme-Level Design System Preset")
                        TabRow(
                            tabs = PresetTabs,
                            selectedTabIndex = selectedPreset,
                            onTabSelected = { selectedPreset = it },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "buttons") {
                        SmallTitle(text = "Styled Buttons & Inherited ContentColor")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                TextButton(
                                    text = "Default",
                                    onClick = {},
                                    enabled = controlsEnabled,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = {},
                                    enabled = controlsEnabled,
                                    style = StatefulPressButtonStyle,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Stateful",
                                        style = MiuixTheme.textStyles.button,
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = "Enable controls")
                                Switch(
                                    checked = controlsEnabled,
                                    onCheckedChange = { controlsEnabled = it },
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "card") {
                        SmallTitle(text = "Custom HoldDown State on Card")
                        Card(
                            style = HoldDownCardStyle,
                            holdDownState = cardHoldDown,
                            onClick = { cardHoldDown = !cardHoldDown },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (cardHoldDown) "HoldDown Active" else "Tap to Toggle HoldDown",
                                    style = MiuixTheme.textStyles.headline2,
                                )
                                Text(
                                    text = "Border and surface animate in draw phase via holdDown state.",
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "selection") {
                        SmallTitle(text = "Switch, Checkbox & RadioButton")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = "Theme-styled Switch")
                                Switch(
                                    checked = switchA,
                                    onCheckedChange = { switchA = it },
                                    enabled = controlsEnabled,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = "Custom Track + ThumbPart")
                                Switch(
                                    checked = switchB,
                                    onCheckedChange = { switchB = it },
                                    enabled = controlsEnabled,
                                    style = CustomPartSwitchStyle,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = "Tri-state Checkbox (${checkboxState.name})")
                                Checkbox(
                                    state = checkboxState,
                                    onClick = { checkboxStateIndex = (checkboxStateIndex + 1) % 3 },
                                    enabled = controlsEnabled,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = "RadioButton Selection")
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    RadioButton(
                                        selected = selectedRadio == 0,
                                        onClick = { selectedRadio = 0 },
                                        enabled = controlsEnabled,
                                    )
                                    RadioButton(
                                        selected = selectedRadio == 1,
                                        onClick = { selectedRadio = 1 },
                                        enabled = controlsEnabled,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "actions_surface") {
                        SmallTitle(text = "IconButton, FAB & Surface")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                IconButton(
                                    onClick = { iconHoldDown = !iconHoldDown },
                                    enabled = controlsEnabled,
                                    holdDownState = iconHoldDown,
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Favorites),
                                        contentDescription = "Toggle favorite",
                                    )
                                }
                                FloatingActionButton(
                                    onClick = { fabClicks++ },
                                    enabled = controlsEnabled,
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                                        contentDescription = "FAB action",
                                    )
                                }
                                Surface(
                                    onClick = { surfaceClicks++ },
                                    enabled = controlsEnabled,
                                    style = InteractiveSurfaceStyle,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Surface ($surfaceClicks)",
                                            style = MiuixTheme.textStyles.headline2,
                                        )
                                        Text(
                                            text = "FAB: $fabClicks · Icon: ${if (iconHoldDown) "Held" else "Idle"}",
                                            style = MiuixTheme.textStyles.body2,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "tabrow_contour") {
                        SmallTitle(text = "Scrollable TabRowWithContour")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            TabRowWithContour(
                                tabs = ContourDemoTabs,
                                selectedTabIndex = contourTabIndex,
                                onTabSelected = { contourTabIndex = it },
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Selected tab: ${ContourDemoTabs[contourTabIndex]}",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "textfield") {
                        SmallTitle(text = "Styled TextField (Focus & LabelPart)")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            TextField(
                                state = textFieldState,
                                label = "Search or enter text",
                                enabled = controlsEnabled,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                onKeyboardAction = { focusManager.clearFocus() },
                                leadingIcon = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(start = 14.dp, end = 8.dp)
                                            .size(20.dp),
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "slider_progress") {
                        SmallTitle(text = "Slider, RangeSlider & Progress")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Slider(
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                enabled = controlsEnabled,
                                steps = 4,
                                showKeyPoints = true,
                            )
                            Spacer(Modifier.height(12.dp))
                            RangeSlider(
                                value = rangeStart..rangeEnd,
                                onValueChange = { range ->
                                    rangeStart = range.start
                                    rangeEnd = range.endInclusive
                                },
                                enabled = controlsEnabled,
                            )
                            Spacer(Modifier.height(14.dp))
                            LinearProgressIndicator(progress = { sliderValue })
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                CircularProgressIndicator(progress = { sliderValue })
                                InfiniteProgressIndicator()
                                Text(
                                    text = "Progress ${(sliderValue * 100).toInt()}%",
                                    style = MiuixTheme.textStyles.body2,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "badge_divider_snackbar") {
                        SmallTitle(text = "Badge, Divider & Snackbar")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                BadgedBox(badge = { Badge() }) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Favorites),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                VerticalDivider(modifier = Modifier.height(24.dp))
                                BadgedBox(badge = { Badge { Text("99+") } }) {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(
                                    text = "Show Snackbar",
                                    onClick = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Styled with ${PresetTabs[selectedPreset]}",
                                                actionLabel = "Action",
                                                withDismissAction = true,
                                            )
                                        }
                                    },
                                    enabled = controlsEnabled,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Badge, dividers, SmallTitle & Snackbar follow the active theme preset.",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "basic_breadcrumb") {
                        SmallTitle(text = "BasicComponent & BreadcrumbBar")
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            BasicComponent(
                                title = "Styled BasicComponent",
                                summary = if (basicHoldDown) "HoldDown active" else "Tap to toggle HoldDown",
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Favorites),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                endActions = {
                                    Text(
                                        text = if (basicHoldDown) "Held" else "Idle",
                                        style = MiuixTheme.textStyles.body2,
                                    )
                                },
                                onClick = { basicHoldDown = !basicHoldDown },
                                holdDownState = basicHoldDown,
                                enabled = controlsEnabled,
                            )
                            HorizontalDivider()
                            BreadcrumbBar(
                                items = DemoBreadcrumbs,
                                onItemClick = { breadcrumbIndex = it },
                                highlightIndex = breadcrumbIndex,
                                enabled = controlsEnabled,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "searchbar") {
                        SmallTitle(text = "SearchBar & InputField")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            SearchBar(
                                inputField = {
                                    InputField(
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it },
                                        onSearch = { searchExpanded = false },
                                        expanded = searchExpanded,
                                        onExpandedChange = { searchExpanded = it },
                                        label = "Search components",
                                        enabled = controlsEnabled,
                                    )
                                },
                                onExpandedChange = { searchExpanded = it },
                                expanded = searchExpanded,
                                outsideEndAction = {
                                    TextButton(
                                        text = "Cancel",
                                        onClick = {
                                            searchQuery = ""
                                            searchExpanded = false
                                        },
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                },
                            ) {
                                Text(
                                    text = if (searchQuery.isEmpty()) "Type to filter..." else "Query: $searchQuery",
                                    style = MiuixTheme.textStyles.body2,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "navigation_chrome") {
                        SmallTitle(text = "TopAppBar, Navigation & Toolbar")
                        val navHomeIcon = remember { MiuixIcons.Symbol.HomeScreen.toImageVector() }
                        val navFavIcon = remember { MiuixIcons.Symbol.Favorites.toImageVector() }
                        val navSettingsIcon = remember { MiuixIcons.Symbol.AppSettings.toImageVector() }
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            SmallTopAppBar(
                                title = "Preview TopAppBar",
                                subtitle = PresetTabs[selectedPreset],
                                defaultWindowInsetsPadding = false,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                            NavigationBar(
                                defaultWindowInsetsPadding = false,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                NavigationBarItem(
                                    selected = previewNavIndex == 0,
                                    onClick = { previewNavIndex = 0 },
                                    icon = navHomeIcon,
                                    label = "Home",
                                    enabled = controlsEnabled,
                                )
                                NavigationBarItem(
                                    selected = previewNavIndex == 1,
                                    onClick = { previewNavIndex = 1 },
                                    icon = navFavIcon,
                                    label = "Saved",
                                    enabled = controlsEnabled,
                                )
                                NavigationBarItem(
                                    selected = previewNavIndex == 2,
                                    onClick = { previewNavIndex = 2 },
                                    icon = navSettingsIcon,
                                    label = "Settings",
                                    enabled = controlsEnabled,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    FloatingNavigationBar(
                                        defaultWindowInsetsPadding = false,
                                        horizontalAlignment = Alignment.Start,
                                        horizontalOutSidePadding = 0.dp,
                                    ) {
                                        FloatingNavigationBarItem(
                                            selected = previewNavIndex == 0,
                                            onClick = { previewNavIndex = 0 },
                                            icon = navHomeIcon,
                                            label = "Home",
                                            enabled = controlsEnabled,
                                        )
                                        FloatingNavigationBarItem(
                                            selected = previewNavIndex == 1,
                                            onClick = { previewNavIndex = 1 },
                                            icon = navFavIcon,
                                            label = "Saved",
                                            enabled = controlsEnabled,
                                        )
                                    }
                                }
                                FloatingToolbar(
                                    outSidePadding = PaddingValues(0.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        IconButton(onClick = { previewNavIndex = (previewNavIndex + 1) % 3 }) {
                                            Icon(
                                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                                                contentDescription = "Cycle Nav",
                                            )
                                        }
                                        IconButton(onClick = { previewRailIndex = (previewRailIndex + 1) % 2 }) {
                                            Icon(
                                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                                                contentDescription = "Cycle Rail",
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NavigationRail(
                                    defaultWindowInsetsPadding = false,
                                ) {
                                    NavigationRailItem(
                                        selected = previewRailIndex == 0,
                                        onClick = { previewRailIndex = 0 },
                                        icon = navHomeIcon,
                                        label = "Home",
                                        enabled = controlsEnabled,
                                    )
                                    NavigationRailItem(
                                        selected = previewRailIndex == 1,
                                        onClick = { previewRailIndex = 1 },
                                        icon = navSettingsIcon,
                                        label = "Prefs",
                                        enabled = controlsEnabled,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Rail: ${if (previewRailIndex == 0) "Home" else "Prefs"} · Nav: $previewNavIndex",
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "overlays_pickers") {
                        SmallTitle(text = "Overlays, Tooltips & NumberPicker")
                        Card(
                            style = PaddedCardStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TextButton(
                                    text = "Dialog",
                                    onClick = { showDemoDialog = true },
                                    enabled = controlsEnabled,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    text = "Sheet",
                                    onClick = { showDemoSheet = true },
                                    enabled = controlsEnabled,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    TextButton(
                                        text = "Popup",
                                        onClick = { showDemoPopup = true },
                                        enabled = controlsEnabled,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OverlayListPopup(
                                        show = showDemoPopup,
                                        onDismissRequest = { showDemoPopup = false },
                                        renderInRootScaffold = false,
                                    ) {
                                        ListPopupColumn {
                                            PresetTabs.forEachIndexed { idx, label ->
                                                DropdownImpl(
                                                    text = label,
                                                    optionSize = PresetTabs.size,
                                                    isSelected = selectedPopupOption == idx,
                                                    index = idx,
                                                    onSelectedIndexChange = {
                                                        selectedPopupOption = it
                                                        showDemoPopup = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TooltipBox(
                                    text = "PlainTooltip (${PresetTabs[selectedPreset]})",
                                    state = plainTooltipState,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    TextButton(
                                        text = "Plain Tip",
                                        onClick = { coroutineScope.launch { plainTooltipState.show() } },
                                        enabled = controlsEnabled,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                RichTooltipBox(
                                    title = "Rich Tooltip",
                                    text = "Styled via MiuixTheme.styles.richTooltip.",
                                    actionText = "Got it",
                                    state = richTooltipState,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    TextButton(
                                        text = "Rich Tip",
                                        onClick = { coroutineScope.launch { richTooltipState.show() } },
                                        enabled = controlsEnabled,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "NumberPicker: $pickerValue",
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                                NumberPicker(
                                    value = pickerValue,
                                    onValueChange = { pickerValue = it },
                                    range = 0..10,
                                    visibleItemCount = 3,
                                    enabled = controlsEnabled,
                                    modifier = Modifier.width(96.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item(key = "preferences") {
                        SmallTitle(text = "Preferences (Cross-Module Slots)")
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            ArrowPreference(
                                title = "ArrowPreference",
                                summary = "Styled via MiuixStyles.arrowPreference slot",
                                onClick = {},
                                enabled = controlsEnabled,
                            )
                            SwitchPreference(
                                checked = prefSwitchEnabled,
                                onCheckedChange = { prefSwitchEnabled = it },
                                title = "SwitchPreference",
                                summary = "Row + Switch merge independent slots",
                                enabled = controlsEnabled,
                            )
                            OverlayDropdownPreference(
                                items = PresetTabs,
                                selectedIndex = prefDropdownIndex,
                                title = "OverlayDropdownPreference",
                                summary = "Popup items follow dropdownItem slot",
                                enabled = controlsEnabled,
                                renderInRootScaffold = false,
                                onSelectedIndexChange = { prefDropdownIndex = it },
                            )
                            RadioButtonPreference(
                                title = "Radio Option A",
                                selected = prefRadioSelected == 0,
                                onClick = { prefRadioSelected = 0 },
                                enabled = controlsEnabled,
                            )
                            RadioButtonPreference(
                                title = "Radio Option B",
                                selected = prefRadioSelected == 1,
                                onClick = { prefRadioSelected = 1 },
                                enabled = controlsEnabled,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
                VerticalScrollBar(
                    adapter = rememberScrollBarAdapter(lazyListState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                    trackPadding = contentPadding,
                    topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
                )
            }
            OverlayDialog(
                show = showDemoDialog,
                title = "Styled OverlayDialog",
                summary = "Preset: ${PresetTabs[selectedPreset]}",
                onDismissRequest = { showDemoDialog = false },
                renderInRootScaffold = false,
            ) {
                TextButton(
                    text = "Dismiss",
                    onClick = { showDemoDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OverlayBottomSheet(
                show = showDemoSheet,
                title = "Styled OverlayBottomSheet",
                onDismissRequest = { showDemoSheet = false },
                renderInRootScaffold = false,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Surface, border, title, and drag handle follow MiuixTheme.styles.bottomSheet.",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    TextButton(
                        text = "Close Sheet",
                        onClick = { showDemoSheet = false },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
