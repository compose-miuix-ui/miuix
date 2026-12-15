// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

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
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RangeSlider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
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
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleMotion
import top.yukonga.miuix.kmp.style.MiuixStyles
import top.yukonga.miuix.kmp.style.ProvideMiuixStyles
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.LocalAppPageInsets
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

private val PresetTabs = listOf("Miuix", "Outlined", "Soft Pill")
private val ContourDemoTabs = listOf("All", "Buttons", "Inputs", "Tabs", "Cards", "Surfaces")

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
        popupHost = {},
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
    }
}
