// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.HorizontalRuler
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.VerticalRuler
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFirst
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleResolver
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.LocalTextStyles
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Miuix badge box.
 *
 * A badge represents dynamic information such as a number of pending requests in a navigation bar.
 *
 * Badges can be icon only or contain short text.
 *
 * A common use case is to display a badge with navigation bar items.
 *
 * @param badge the badge to be displayed - typically a [Badge]
 * @param modifier the [Modifier] to be applied to this BadgedBox
 * @param content the anchor to which this badge will be positioned
 */
@Composable
fun BadgedBox(
    badge: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            Box(
                modifier = Modifier.layoutId("anchor"),
                contentAlignment = Alignment.Center,
                content = content,
            )
            Box(modifier = Modifier.layoutId("badge"), content = badge)
        },
    ) { measurables, constraints ->
        val badgePlaceable =
            measurables
                .fastFirst { it.layoutId == "badge" }
                .measure(
                    // Measure with unbounded width and loose height so the badge never wraps
                    // inside tight anchor constraints (e.g., FlexBox or fixed-size icon slots).
                    constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Constraints.Infinity),
                )

        val anchorPlaceable = measurables.fastFirst { it.layoutId == "anchor" }.measure(constraints)

        val firstBaseline = anchorPlaceable[FirstBaseline]
        val lastBaseline = anchorPlaceable[LastBaseline]
        val totalWidth = anchorPlaceable.width
        val totalHeight = anchorPlaceable.height

        val alignmentLines: Map<AlignmentLine, Int> =
            if (firstBaseline == AlignmentLine.Unspecified && lastBaseline == AlignmentLine.Unspecified) {
                emptyMap()
            } else {
                mapOf(FirstBaseline to firstBaseline, LastBaseline to lastBaseline)
            }

        layout(
            width = totalWidth,
            height = totalHeight,
            // Provide custom baselines based only on the anchor content to avoid default baseline
            // calculations from including by any badge content.
            alignmentLines = alignmentLines,
        ) {
            // Use the width of the badge to infer whether it has any content (based on radius used
            // in [Badge]) and determine its horizontal offset.
            val hasContent = badgePlaceable.width > (BadgeDefaults.Size.roundToPx())
            val badgeHorizontalOffset =
                if (hasContent) BadgeWithContentHorizontalOffset else BadgeOffset
            val badgeVerticalOffset =
                if (hasContent) BadgeWithContentVerticalOffset else BadgeOffset

            anchorPlaceable.placeRelative(0, 0)

            // Desired Badge placement
            val badgeX =
                minOf(
                    anchorPlaceable.width - badgeHorizontalOffset.roundToPx(),
                    BadgeEndRuler.current(Float.POSITIVE_INFINITY).toInt() - badgePlaceable.width,
                )

            val badgeY =
                maxOf(
                    -badgePlaceable.height + badgeVerticalOffset.roundToPx(),
                    BadgeTopRuler.current(Float.NEGATIVE_INFINITY).toInt(),
                )

            badgePlaceable.placeRelative(badgeX, badgeY)
        }
    }
}

private val BadgeDotBaseStyle: MiuixStyle = MiuixStyle {
    minSize(width = BadgeDefaults.Size, height = BadgeDefaults.Size)
}

private val BadgeContentBaseStyle: MiuixStyle = MiuixStyle {
    minSize(width = BadgeDefaults.LargeSize, height = BadgeDefaults.LargeSize)
    contentPadding(horizontal = BadgeWithContentHorizontalPadding)
}

/**
 * A badge represents dynamic information such as a number of pending requests in a navigation bar.
 *
 * Badges can be icon only or contain short text.
 *
 * Styles are merged from [BadgeDefaults.DefaultStyle] -> `MiuixTheme.styles.badge` -> [style].
 * Descendant Miuix `Text` and `Icon` components inherit `contentColor` in the draw phase without
 * recomposing.
 *
 * See [BadgedBox] for a top level layout that will properly place the badge relative to content
 * such as text or an icon.
 *
 * @param modifier the [Modifier] to be applied to this badge
 * @param style the [MiuixStyle] overrides applied on top of default and theme badge styles
 * @param content optional content to be rendered inside this badge
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    content: @Composable (RowScope.() -> Unit)? = null,
) {
    val hasContent = content != null
    val themeStyle = MiuixTheme.styles.badge
    val mergedStyle = remember(hasContent, themeStyle, style) {
        val sizeBase = if (hasContent) BadgeContentBaseStyle else BadgeDotBaseStyle
        sizeBase then BadgeDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    Box(
        modifier = modifier
            .then(styleModifiers.outer)
            .then(styleModifiers.overlay),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Row(
            modifier = styleModifiers.contentPadding,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (content != null) {
                // Not using Surface composable because it blocks touch propagation behind it.
                // Center the single-line label within an explicit line height so the digits are
                // vertically centered consistently across platforms (footnote2 alone carries no
                // line-height style, leaving placement to platform-dependent font metrics).
                val baseStyle = MiuixTheme.textStyles.footnote2
                val textStyle = remember(baseStyle) {
                    baseStyle.copy(
                        lineHeight = 16.sp,
                        lineHeightStyle = BadgeLineHeightStyle,
                    )
                }
                ProvideBadgeContentStyle(
                    resolver = resolver,
                    baselineContentColor = MiuixTheme.colorScheme.onError,
                    textStyle = textStyle,
                    content = { content() },
                )
            }
        }
    }
}

/** Default values used for [Badge] implementations. */
object BadgeDefaults {
    /** Default size of an icon-only badge (no content). */
    val Size = 6.dp

    /** Default size of a badge containing content. */
    val LargeSize = 16.dp

    /** Default [MiuixStyle] for [Badge]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.error)
        contentColor(colors.onError)
        cornerRadius(50.dp)
        squircleExtension(1f)
    }

    /** Default container color for a badge. */
    @Deprecated(
        message = "Use BadgeDefaults.DefaultStyle with Badge(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    val containerColor: Color
        @Composable
        @ReadOnlyComposable
        get() = MiuixTheme.colorScheme.error

    /** Default content color for a badge. */
    @Deprecated(
        message = "Use BadgeDefaults.DefaultStyle with Badge(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() = MiuixTheme.colorScheme.onError
}

/**
 * Provides baseline [LocalContentColor], merged badge [LocalTextStyles], and draw-phase
 * [ProvideMiuixStyleContent] so bare `Text` / `Icon` children pick up badge styling automatically.
 */
@Composable
private fun ProvideBadgeContentStyle(
    resolver: MiuixStyleResolver,
    baselineContentColor: Color,
    textStyle: TextStyle,
    content: @Composable () -> Unit,
) {
    val textStyles = LocalTextStyles.current
    val mainStyle = textStyles.main
    val badgeTextStyles = remember(textStyles, mainStyle, textStyle) {
        textStyles.copy(main = mainStyle.merge(textStyle))
    }
    CompositionLocalProvider(
        LocalContentColor provides baselineContentColor,
        LocalTextStyles provides badgeTextStyles,
    ) {
        ProvideMiuixStyleContent(resolver, content = content)
    }
}

/*@VisibleForTesting*/
// Leading and trailing text padding when a badge is displaying text that is too long to fit in
// a circular badge, e.g. if badge number is greater than 9.
internal val BadgeWithContentHorizontalPadding = 4.dp

/*@VisibleForTesting*/
// Offsets for badge when there is short or long content
// Horizontally align start/end of text badge 12.dp from the top end corner of its anchor
// Vertical overlap with anchor is 14.dp
internal val BadgeWithContentHorizontalOffset = 12.dp
internal val BadgeWithContentVerticalOffset = 14.dp

/*@VisibleForTesting*/
// Offsets for badge when there is no content
// Horizontally align start/end of icon only badge 6.dp from the end/start edge of anchor
// Vertical overlap with anchor is 6.dp
internal val BadgeOffset = 6.dp

internal val BadgeTopRuler = HorizontalRuler()
internal val BadgeEndRuler = VerticalRuler()

internal fun Modifier.badgeBounds() = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(
        width = placeable.width,
        height = placeable.height,
        rulers = {
            // use provides instead of provideRelative cause we will place relative
            // in the badge code
            BadgeEndRuler provides coordinates.size.width.toFloat()
            BadgeTopRuler provides 0f
        },
    ) {
        placeable.place(0, 0)
    }
}

private val BadgeLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)
