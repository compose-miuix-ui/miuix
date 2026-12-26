// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleNodeModifier
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.hasFocusReassignBug

/**
 * A [SearchBar] component with Miuix style.
 *
 * Styles are merged from [SearchBarDefaults.DefaultStyle] -> [style] for the search bar wrapper's
 * input-field margin (`contentPadding`) and optional container decoration. Theme-level styling for
 * the search bar capsule itself is applied through `MiuixTheme.styles.searchBar` on [InputField].
 *
 * @param inputField the input field to input a query in the [SearchBar].
 * @param onExpandedChange the callback to be invoked when the [SearchBar]'s expanded state is
 *   changed.
 * @param modifier the [Modifier] to be applied to the [SearchBar].
 * @param expanded whether the [SearchBar] is expanded and showing search results.
 * @param style [MiuixStyle] overrides applied on top of [SearchBarDefaults.DefaultStyle].
 * @param outsideEndAction the action to be shown at the end side of the [SearchBar] when it is
 *   expanded.
 * @param content the content to be shown when the [SearchBar] is expanded.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    style: MiuixStyle = MiuixStyle,
    outsideEndAction: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    val mergedStyle = remember(style) { SearchBarDefaults.DefaultStyle then style }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    Column(
        modifier = modifier
            .then(modifiers.outer)
            .then(modifiers.overlay),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(modifiers.contentPadding),
            ) {
                inputField()
            }
            CapturedAnimatedVisibility(
                visible = expanded,
                enter = SearchBarEnterTransition,
                exit = SearchBarExitTransition,
            ) {
                outsideEndAction?.invoke()
            }
        }

        AnimatedVisibility(
            visible = expanded,
        ) {
            content()
        }
    }

    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = expanded,
        onBackCompleted = {
            currentOnExpandedChange(false)
        },
    )
}

/**
 * A text field to input a query in a search bar with Miuix style.
 *
 * Styles are merged from [SearchBarDefaults.InputFieldDefaultStyle] -> `MiuixTheme.styles.searchBar`
 * -> [style]. The root scope styles the input capsule (`background`, `cornerRadius`, `border`,
 * `minHeight`, `focused`, `disabled`), [SearchBarDefaults.LabelPart] styles the placeholder label,
 * and [SearchBarDefaults.LeadingIconPart] styles the default leading search icon.
 *
 * @param query the query text to be shown in the input field.
 * @param onQueryChange the callback to be invoked when the input service updates the query. An
 *   updated text comes as a parameter of the callback.
 * @param onSearch the callback to be invoked when the input service triggers the
 *   [ImeAction.Search] action. The current [query] comes as a parameter of the callback.
 * @param expanded whether the search bar is expanded and showing search results.
 * @param onExpandedChange the callback to be invoked when the search bar's expanded state is
 *   changed.
 * @param modifier the [Modifier] to be applied to this input field.
 * @param label the label to be shown when the input field is not focused.
 * @param enabled the enabled state of this input field. When `false`, this component will not
 *   respond to user input, and it will appear visually disabled and disabled to accessibility
 *   services.
 * @param textStyle Style configuration that applies at character level such as color, font etc.
 * @param style [MiuixStyle] overrides applied on top of default and theme search bar styles.
 * @param leadingIcon the leading icon to be displayed at the start of the input field.
 * @param trailingIcon the trailing icon to be displayed at the end of the input field.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting [Interaction]s for this input field. You can use this to change the search bar's
 *   appearance or preview the search bar in different states. Note that if `null` is provided,
 *   interactions will still happen internally.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun InputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    enabled: Boolean = true,
    textStyle: TextStyle? = null,
    style: MiuixStyle = MiuixStyle,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    val currentOnSearch by rememberUpdatedState(onSearch)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val currentQuery by rememberUpdatedState(query)

    val focused = internalInteractionSource.collectIsFocusedAsState().value
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val textAlpha = remember { Animatable(1f) }

    val textColor = LocalContentColor.current
    val baseMainStyle = MiuixTheme.textStyles.main
    val inputTextStyle = remember(baseMainStyle, textStyle, textColor) {
        baseMainStyle
            .copy(fontWeight = FontWeight.Medium)
            .merge(textStyle)
            .copy(color = textColor)
    }

    val primaryColor = MiuixTheme.colorScheme.primary
    val cursorBrush = remember(primaryColor) { SolidColor(primaryColor) }
    val keyboardActions = remember { KeyboardActions(onSearch = { currentOnSearch(currentQuery) }) }
    val labelText by remember(query, expanded, label) {
        computedStateOf { if (!(query.isNotEmpty() || expanded)) label else "" }
    }

    val themeStyle = MiuixTheme.styles.searchBar
    val mergedStyle = remember(themeStyle, style) {
        SearchBarDefaults.InputFieldDefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(internalInteractionSource) { s ->
        s.isEnabled = enabled
    }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)

    // On API 26-27, focus is incorrectly reassigned after clearFocus(), preventing the
    // SearchBar from closing. Workaround: disable the TextField when collapsed and use
    // pointerInput to handle tap-to-expand. https://issuetracker.google.com/issues/433382598
    val workaroundEnabled = !hasFocusReassignBug || expanded
    val expandOnTapModifier = if (workaroundEnabled || !enabled) {
        Modifier
    } else {
        Modifier.pointerInput(Unit) { detectTapGestures { currentOnExpandedChange(true) } }
    }

    @Suppress("DEPRECATION")
    BasicTextField(
        value = query,
        onValueChange = currentOnQueryChange,
        modifier = modifier
            .then(expandOnTapModifier)
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) currentOnExpandedChange(true) }
            .semantics {
                onClick {
                    focusRequester.requestFocus()
                    true
                }
            },
        enabled = enabled && workaroundEnabled,
        singleLine = true,
        textStyle = inputTextStyle,
        cursorBrush = cursorBrush,
        keyboardOptions = SearchKeyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = internalInteractionSource,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .then(rootModifiers.outer)
                    .then(rootModifiers.overlay),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(rootModifiers.contentPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        leadingIcon()
                    } else {
                        val iconResolver = rememberMiuixStylePartResolver(
                            style = mergedStyle,
                            partKey = SearchBarDefaults.LeadingIconPart,
                            styleState = styleState,
                        )
                        val iconModifier = rememberMiuixStyleNodeModifier(iconResolver)
                        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainerHigh) {
                            ProvideMiuixStyleContent(iconResolver) {
                                Icon(
                                    modifier = Modifier
                                        .padding(
                                            start = SearchBarDefaults.LeadingIconStartPadding,
                                            end = SearchBarDefaults.LeadingIconEndPadding,
                                        )
                                        .then(iconModifier),
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Search, defaultSize = 20.dp),
                                    contentDescription = "Search",
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        val baseLabelStyle = MiuixTheme.textStyles.main
                        val mergedLabelStyle = remember(baseLabelStyle, textStyle) {
                            baseLabelStyle.copy(fontSize = SearchBarDefaults.InputFieldFontSize, fontWeight = FontWeight.Medium)
                                .merge(textStyle)
                        }
                        val labelResolver = rememberMiuixStylePartResolver(
                            style = mergedStyle,
                            partKey = SearchBarDefaults.LabelPart,
                            styleState = styleState,
                        )
                        val labelModifier = rememberMiuixStyleNodeModifier(labelResolver)
                        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainerHigh) {
                            ProvideMiuixStyleContent(labelResolver) {
                                Text(
                                    text = labelText,
                                    style = mergedLabelStyle,
                                    modifier = labelModifier,
                                )
                            }
                        }
                        Box(modifier = Modifier.graphicsLayer { alpha = textAlpha.value }) {
                            innerTextField()
                        }
                    }
                    if (trailingIcon != null) {
                        trailingIcon()
                    } else {
                        CapturedAnimatedVisibility(
                            visible = query.isNotEmpty(),
                            enter = SearchCleanupEnterTransition,
                            exit = SearchCleanupExitTransition,
                        ) {
                            SearchClearButton(
                                onClick = { currentOnQueryChange("") },
                                modifier = Modifier.padding(
                                    start = SearchBarDefaults.TrailingIconStartPadding,
                                    end = SearchBarDefaults.TrailingIconEndPadding,
                                ),
                                contentDescription = "Search Cleanup",
                            )
                        }
                    }
                }
            }
        },
    )

    LaunchedEffect(expanded) {
        if (expanded) {
            // Explicitly request focus when expanded. On API 26-27, the workaround disables
            // the TextField when collapsed, so the initial tap doesn't grant focus — this
            // ensures the keyboard appears after the TextField becomes enabled again.
            focusRequester.requestFocus()
        } else if (focused) {
            delay(100)
            if (query.isNotEmpty()) {
                textAlpha.animateTo(0f)
                currentOnQueryChange("")
                textAlpha.snapTo(1f)
            }
            focusManager.clearFocus()
        }
    }
}

/** Contains default values used by [SearchBar] and [InputField]. */
object SearchBarDefaults {
    /** Sub-part key targeting the placeholder label inside [InputField]. */
    val LabelPart = MiuixStylePartKey("SearchBar.Label")

    /** Sub-part key targeting the default leading search icon inside [InputField]. */
    val LeadingIconPart = MiuixStylePartKey("SearchBar.LeadingIcon")

    /** The default inside margin of the [SearchBar]. */
    val InsideMargin = DpSize(12.dp, 0.dp)

    /** The default minimum height of the [InputField]. */
    val InputFieldMinHeight = 45.dp

    /** The default font size for the [InputField] label. */
    val InputFieldFontSize = 17.sp

    /** The start padding for the default leading icon. */
    val LeadingIconStartPadding = 16.dp

    /** The end padding for the default leading icon. */
    val LeadingIconEndPadding = 8.dp

    /** The start padding for the default trailing icon. */
    val TrailingIconStartPadding = 8.dp

    /** The end padding for the default trailing icon. */
    val TrailingIconEndPadding = 16.dp

    /** Built-in default [MiuixStyle] for the [SearchBar] wrapper. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        contentPadding(horizontal = InsideMargin.width, vertical = InsideMargin.height)
    }

    /** Built-in default [MiuixStyle] for [InputField] (`MiuixTheme.styles.searchBar`). */
    val InputFieldDefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surfaceContainerHigh)
        cornerRadius(50.dp)
        squircleExtension(1f)
        clip(true)
        minHeight(InputFieldMinHeight)
        part(LabelPart) {
            contentColor(colors.onSurfaceContainerHigh)
        }
        part(LeadingIconPart) {
            contentColor(colors.onSurfaceContainerHigh)
        }
    }
}

private val SearchBarEnterTransition = expandHorizontally() + slideInHorizontally(initialOffsetX = { it })
private val SearchBarExitTransition = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it })
private val SearchCleanupEnterTransition = fadeIn()
private val SearchCleanupExitTransition = fadeOut()
private val SearchKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
