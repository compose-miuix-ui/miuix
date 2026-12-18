// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.StyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastFirstOrNull
import top.yukonga.miuix.kmp.interfaces.HoldDownObserver
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleNodeModifier
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A basic component with Miuix style. Widely used in other extension components.
 *
 * Styles are merged from [BasicComponentDefaults.DefaultStyle] -> `MiuixTheme.styles.basicComponent`
 * -> [style]. The root scope styles container padding (`contentPadding`), sizing (`minHeight`),
 * optional surface/border, and interactive states (`pressed`, `hovered`, `focused`, `disabled`,
 * `holdDown`). [BasicComponentDefaults.TitlePart] and [BasicComponentDefaults.SummaryPart] style
 * the [title] and [summary] text in the draw phase without recomposition.
 *
 * @param modifier The modifier to be applied to the [BasicComponent].
 * @param title The title of the [BasicComponent].
 * @param summary The summary of the [BasicComponent].
 * @param startAction The [Composable] content on the start side of the [BasicComponent].
 * @param endActions The [Composable] content on the end side of the [BasicComponent].
 * @param bottomAction The [Composable] content at the bottom of the [BasicComponent].
 * @param onClick The callback when the [BasicComponent] is clicked.
 * @param onClickLabel Optional label describing the click action for accessibility services.
 * @param role The semantic [Role] of the [BasicComponent] for accessibility services.
 * @param holdDownState Whether to show pressed feedback, even without [onClick].
 * @param enabled Whether the [BasicComponent] is enabled.
 * @param style [MiuixStyle] overrides applied on top of default and theme component styles.
 * @param interactionSource Optional [MutableInteractionSource] for observing or emitting interactions.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
) {
    BasicComponentImpl(
        modifier = modifier,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = style,
        interactionSource = interactionSource,
    ) { mergedStyle, styleState ->
        if (title != null) {
            val titleResolver = rememberMiuixStylePartResolver(
                style = mergedStyle,
                partKey = BasicComponentDefaults.TitlePart,
                styleState = styleState,
            )
            val titleModifier = rememberMiuixStyleNodeModifier(titleResolver)
            CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onBackground) {
                ProvideMiuixStyleContent(titleResolver) {
                    Text(
                        text = title,
                        fontSize = MiuixTheme.textStyles.headline1.fontSize,
                        fontWeight = FontWeight.Medium,
                        modifier = titleModifier,
                    )
                }
            }
        }
        if (summary != null) {
            val summaryResolver = rememberMiuixStylePartResolver(
                style = mergedStyle,
                partKey = BasicComponentDefaults.SummaryPart,
                styleState = styleState,
            )
            val summaryModifier = rememberMiuixStyleNodeModifier(summaryResolver)
            CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary) {
                ProvideMiuixStyleContent(summaryResolver) {
                    Text(
                        text = summary,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        modifier = summaryModifier,
                    )
                }
            }
        }
    }
}

/**
 * A basic component with Miuix style. Widely used in other extension components.
 *
 * Styles are merged from [BasicComponentDefaults.DefaultStyle] -> `MiuixTheme.styles.basicComponent`
 * -> [style].
 *
 * @param modifier The modifier to be applied to the [BasicComponent].
 * @param startAction The [Composable] content on the start side of the [BasicComponent].
 * @param endActions The [Composable] content on the end side of the [BasicComponent].
 * @param bottomAction The [Composable] content at the bottom of the [BasicComponent].
 * @param onClick The callback when the [BasicComponent] is clicked.
 * @param onClickLabel Optional label describing the click action for accessibility services.
 * @param role The semantic [Role] of the [BasicComponent] for accessibility services.
 * @param holdDownState Whether to show pressed feedback, even without [onClick].
 * @param enabled Whether the [BasicComponent] is enabled.
 * @param style [MiuixStyle] overrides applied on top of default and theme component styles.
 * @param interactionSource Optional [MutableInteractionSource] for observing or emitting interactions.
 * @param content The content of the [BasicComponent].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BasicComponentImpl(
        modifier = modifier,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        style = style,
        interactionSource = interactionSource,
    ) { _, _ ->
        content()
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun BasicComponentImpl(
    startAction: @Composable (() -> Unit)?,
    endActions: @Composable (RowScope.() -> Unit)?,
    bottomAction: (@Composable () -> Unit)?,
    onClick: (() -> Unit)?,
    onClickLabel: String?,
    role: Role?,
    holdDownState: Boolean,
    enabled: Boolean,
    style: MiuixStyle,
    interactionSource: MutableInteractionSource?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(mergedStyle: MiuixStyle, styleState: StyleState) -> Unit,
) {
    val effectiveInteractionSource = interactionSource ?: if (onClick != null) {
        remember { MutableInteractionSource() }
    } else {
        // Keep the source alive for the release animation.
        val holdSource = remember { lazy(LazyThreadSafetyMode.NONE) { MutableInteractionSource() } }
        if (holdDownState || holdSource.isInitialized()) holdSource.value else null
    }

    if (effectiveInteractionSource != null) {
        HoldDownObserver(holdDownState, effectiveInteractionSource)
    }

    val clickableModifier = if (enabled && onClick != null) {
        val currentOnClick by rememberUpdatedState(onClick)
        remember(effectiveInteractionSource, role, onClickLabel) {
            Modifier.clickable(
                interactionSource = effectiveInteractionSource,
                onClickLabel = onClickLabel,
                role = role,
                onClick = { currentOnClick() },
            )
        }
    } else {
        Modifier
    }

    // An internal hold must not replace the clickable's existing interactions.
    val holdIndication = if (enabled && effectiveInteractionSource != null && onClick == null) {
        Modifier.indication(effectiveInteractionSource, LocalIndication.current)
    } else {
        Modifier
    }

    val themeStyle = MiuixTheme.styles.basicComponent
    val mergedStyle = remember(themeStyle, style) {
        BasicComponentDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(effectiveInteractionSource) { s ->
        s.isEnabled = enabled
        s[MiuixStyleProperties.HoldDownStateKey] = holdDownState
    }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)

    val resolvedContent: @Composable ColumnScope.() -> Unit = {
        content(mergedStyle, styleState)
    }

    ProvideMiuixStyleContent(rootResolver) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .then(rootModifiers.outer)
                .then(clickableModifier)
                .then(holdIndication)
                .then(rootModifiers.overlay)
                .then(rootModifiers.contentPadding),
            verticalArrangement = Arrangement.Center,
        ) {
            if (startAction == null && endActions == null) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                    content = resolvedContent,
                )
            } else {
                Layout(
                    content = {
                        startAction?.let {
                            Column(
                                modifier = Modifier.layoutId("start"),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.Start,
                            ) { it() }
                        }
                        Column(
                            modifier = Modifier.layoutId("center"),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.Start,
                            content = resolvedContent,
                        )
                        endActions?.let {
                            Column(
                                modifier = Modifier.layoutId("end"),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.End,
                            ) {
                                Row { it() }
                            }
                        }
                    },
                ) { measurables, constraints ->
                    val spacerPx = 8.dp.roundToPx()

                    val startMeasurable = measurables.fastFirstOrNull { it.layoutId == "start" }
                    val centerMeasurable = measurables.fastFirst { it.layoutId == "center" }
                    val endMeasurable = measurables.fastFirstOrNull { it.layoutId == "end" }

                    val maxWidth = constraints.maxWidth
                    val maxHeight = constraints.maxHeight
                    val hasBoundedWidth = constraints.hasBoundedWidth

                    val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

                    val startPlaceable = startMeasurable?.measure(looseConstraints)
                    val startWidth = startPlaceable?.width ?: 0
                    val startSpacerWidth = if (startWidth > 0) spacerPx else 0
                    val widthAfterStart = (maxWidth - startWidth - startSpacerWidth).coerceAtLeast(0)

                    val endPlaceable = if (hasBoundedWidth) {
                        val endIntrinsicWidth = endMeasurable?.maxIntrinsicWidth(maxHeight) ?: 0
                        val endHardCap = (widthAfterStart - spacerPx).coerceAtLeast(0) * 6 / 10
                        val endTargetWidth = endIntrinsicWidth.coerceAtMost(endHardCap)
                        endMeasurable?.measure(looseConstraints.copy(maxWidth = endTargetWidth))
                    } else {
                        endMeasurable?.measure(looseConstraints)
                    }
                    val endActualWidth = endPlaceable?.width ?: 0
                    val endSpacerWidth = if (endActualWidth > 0) spacerPx else 0

                    val centerPlaceable = centerMeasurable.measure(
                        if (hasBoundedWidth) {
                            val widthForCenter = (widthAfterStart - endActualWidth - endSpacerWidth).coerceAtLeast(0)
                            looseConstraints.copy(maxWidth = widthForCenter)
                        } else {
                            looseConstraints
                        },
                    )

                    val startHeight = startPlaceable?.height ?: 0
                    val endHeight = endPlaceable?.height ?: 0
                    val rowHeight = maxOf(startHeight, centerPlaceable.height, endHeight)
                    val layoutHeight = rowHeight
                        .coerceIn(constraints.minHeight, maxHeight.takeIf { it != Constraints.Infinity } ?: rowHeight)
                    val layoutWidth = if (hasBoundedWidth) {
                        maxWidth
                    } else {
                        (
                            startWidth + startSpacerWidth + centerPlaceable.width +
                                endSpacerWidth + endActualWidth
                            ).coerceAtLeast(constraints.minWidth)
                    }

                    layout(width = layoutWidth, height = layoutHeight) {
                        val startTop = (rowHeight - startHeight).coerceAtLeast(0) / 2
                        val centerTop = (rowHeight - centerPlaceable.height) / 2
                        val endTop = (rowHeight - endHeight).coerceAtLeast(0) / 2

                        startPlaceable?.placeRelative(0, startTop)

                        val centerX = startWidth + startSpacerWidth
                        centerPlaceable.placeRelative(centerX, centerTop)

                        endPlaceable?.let {
                            val endX = layoutWidth - it.width
                            it.placeRelative(endX, endTop)
                        }
                    }
                }
            }

            if (bottomAction != null) {
                Spacer(modifier = Modifier.height(8.dp))
                bottomAction()
            }
        }
    }
}

object BasicComponentDefaults {

    /** Sub-part key targeting the title text inside [BasicComponent]. */
    val TitlePart = MiuixStylePartKey("BasicComponent.Title")

    /** Sub-part key targeting the summary text inside [BasicComponent]. */
    val SummaryPart = MiuixStylePartKey("BasicComponent.Summary")

    /**
     * The default margin inside the [BasicComponent].
     */
    val InsideMargin = PaddingValues(16.dp)

    /**
     * The default minimum height of the [BasicComponent].
     */
    val MinHeight = 56.dp

    /**
     * Built-in default [MiuixStyle] for [BasicComponent].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        minHeight(MinHeight)
        contentPadding(InsideMargin)
        part(TitlePart) {
            contentColor(colors.onBackground)
            disabled {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
        part(SummaryPart) {
            contentColor(colors.onSurfaceVariantSummary)
            disabled {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
    }

    /**
     * The default color of the title.
     */
    @Deprecated(
        message = "Use BasicComponentDefaults.TitlePart inside BasicComponent(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun titleColor(
        color: Color = MiuixTheme.colorScheme.onBackground,
        disabledColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
    ): BasicComponentColors = remember(color, disabledColor) {
        BasicComponentColors(
            color = color,
            disabledColor = disabledColor,
        )
    }

    /**
     * The default color of the summary.
     */
    @Deprecated(
        message = "Use BasicComponentDefaults.SummaryPart inside BasicComponent(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun summaryColor(
        color: Color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        disabledColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
    ): BasicComponentColors = remember(color, disabledColor) {
        BasicComponentColors(
            color = color,
            disabledColor = disabledColor,
        )
    }
}

@Deprecated(
    message = "Use MiuixStyle with BasicComponentDefaults.TitlePart / SummaryPart instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class BasicComponentColors(
    val color: Color,
    val disabledColor: Color,
) {
    @Stable
    internal fun color(enabled: Boolean): Color = if (enabled) color else disabledColor
}
