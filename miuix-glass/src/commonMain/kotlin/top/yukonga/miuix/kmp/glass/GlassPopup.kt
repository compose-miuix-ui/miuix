// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class, InternalMiuixStyleApi::class)

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.layout.CascadingPopupDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.style.InternalMiuixStyleApi
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.glassPopup
import top.yukonga.miuix.kmp.style.glassPopupItem
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

/** Default values for [GlassPopup]. */
object GlassPopupDefaults {

    /**
     * Built-in [MiuixStyle] for [GlassPopup], [GlassSecondaryPopup] and [GlassTransformPopup]:
     * the expanded [CornerRadius] and vertical [ContentPaddingVertical] around the rows.
     * The panel's fill comes from [GlassPopupVisuals], not from `background`.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        cornerRadius(CornerRadius)
        contentPadding(vertical = ContentPaddingVertical)
    }

    /** Minimum popup width. */
    val MinWidth: Dp = 200.dp

    /** Maximum popup width. */
    val MaxWidth: Dp = 288.dp

    /** Maximum popup height before content scrolls. */
    val MaxHeight: Dp = 416.dp

    /** Minimum margin from the window's safe area and the popup host edges. */
    val SafeMargin: Dp = 12.dp

    /** Vertical content padding. */
    val ContentPaddingVertical: Dp = 8.dp

    /** Corner radius of an anchored menu. */
    val CornerRadius: Dp = 24.dp

    /** Corner radius of a list dropdown. */
    val DropdownCornerRadius: Dp = 24.dp

    /** Minimum menu item height. */
    val ItemMinHeight: Dp = 44.dp

    /** Horizontal menu item padding. */
    val ItemPaddingHorizontal: Dp = 20.dp

    /** Vertical menu item padding. */
    val ItemPaddingVertical: Dp = 10.dp

    /** Leading icon size. */
    val ItemIconSize: Dp = 24.dp

    /** Spacing between an item label and adjacent icons. */
    val ItemIconGap: Dp = 8.dp

    /** Horizontal divider inset. */
    val DividerPaddingHorizontal: Dp = 20.dp

    /** Vertical divider padding. */
    val DividerPaddingVertical: Dp = 7.75.dp

    /** Divider thickness. */
    val DividerThickness: Dp = 0.5.dp

    /** Selected item checkmark size. */
    val ItemTickSize: Dp = 16.dp

    /** Submenu chevron size. */
    val ItemArrowSize: Dp = 32.dp

    /** Horizontal inset of the pressed item background. */
    val ItemPressInset: Dp = 7.dp

    /** Corner radius of the pressed item background. */
    val ItemPressRadius: Dp = 15.dp

    /** Pressed item background color. */
    @Composable
    @ReadOnlyComposable
    fun itemPressedColor(): Color = if (MiuixTheme.colorScheme.background.luminance() < 0.5f) {
        Color.White.copy(alpha = 0.1f)
    } else {
        Color.Black.copy(alpha = 0.1f)
    }

    /** Press feedback for [GlassPopupItem], tinted with [pressedColor]. */
    @Composable
    fun itemIndication(pressedColor: Color = itemPressedColor()): Indication = remember(pressedColor) {
        MiuixIndication(color = pressedColor.copy(alpha = 1f), pressAlpha = pressedColor.alpha)
    }

    /** Style part for a [GlassPopupItem]'s summary line and submenu chevron. */
    val ItemSummaryPart = MiuixStylePartKey("GlassPopupItem.Summary")

    /** Style part for a [GlassPopupItem]'s selection tick. */
    val ItemIndicatorPart = MiuixStylePartKey("GlassPopupItem.Indicator")

    /**
     * Built-in [MiuixStyle] for [GlassPopupItem]: label colours for the normal, `selected` and
     * `disabled` states, the summary and tick parts, the pressed-highlight corner and the row
     * padding inside the press inset.
     */
    val ItemStyle: MiuixStyle = MiuixStyle {
        contentColor(colors.onSurfaceContainer)
        cornerRadius(ItemPressRadius)
        clip(true)
        contentPadding(horizontal = ItemPaddingHorizontal - ItemPressInset, vertical = ItemPaddingVertical)
        selected {
            contentColor(colors.primary)
        }
        disabled {
            contentColor(colors.onSurfaceContainer.copy(alpha = 0.4f))
        }
        part(ItemSummaryPart) {
            contentColor(colors.onSurfaceContainerVariant)
        }
        part(ItemIndicatorPart) {
            contentColor(Color.Transparent)
            selected {
                contentColor(colors.primary)
            }
        }
    }

    /** Overlay color for a primary menu behind a secondary menu. */
    @Composable
    @ReadOnlyComposable
    fun maskColor(): Color = if (MiuixTheme.colorScheme.background.luminance() < 0.5f) {
        Color.Black.copy(alpha = 0.4f)
    } else {
        Color.White.copy(alpha = 0.4f)
    }

    /** Creates the popup surface appearance. */
    @Composable
    fun visuals(
        style: GlassStyle = GlassDefaults.Style,
        alpha: Float = 1f,
        stroke: EdgeStroke? = stroke(),
        shadow: GlassShadow? = GlassShadows.Regular,
        material: GlassMaterial? = material(),
        containerColor: Color = containerColor(),
    ): GlassPopupVisuals = remember(style, alpha, stroke, shadow, material, containerColor) {
        GlassPopupVisuals(style, alpha, stroke, shadow, material, containerColor)
    }

    /** Creates the popup shape. */
    @Composable
    fun shape(cornerRadius: Dp = CornerRadius): GlassShape = remember(cornerRadius) { GlassShape(cornerRadius) }

    /** Default popup material for the current theme. */
    @Composable
    fun material(): GlassMaterial = dynamicGlassMaterial(
        GlassMaterials.popupViewGlass(
            isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f,
        ),
        tint = MiuixTheme.colorScheme.surfaceContainer,
        alpha = 0.72f,
    )

    /** Default popup bloom stroke for the current theme. */
    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = GlassEdgeStrokes.forTheme(
        isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f,
        light = GlassEdgeStrokes.SmallLight,
        dark = GlassEdgeStrokes.SmallDark,
    )

    /** Opaque fallback color for the current theme. */
    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MiuixTheme.colorScheme.surfaceContainer
}

/**
 * A glass menu anchored to a control, with an edge-reveal transition.
 *
 * Place it in the page's root [BoxScope] to avoid clipping by the anchor's container.
 * Keep it composed until the exit animation finishes.
 *
 * @param show Whether the popup is open.
 * @param onDismissRequest Called when an outside tap or Back requests dismissal.
 * @param anchorBounds Trigger bounds in window coordinates (`boundsInWindow()`); use resting
 *   bounds when the anchor belongs to a scaled primary menu.
 * @param backdrop Background sampled by the panel. Exclude the popup itself. `null` uses an
 *   opaque fill while retaining the configured bloom stroke and shadow.
 * @param modifier Modifier applied to the panel.
 * @param sizing Panel size limits and window margin.
 * @param visuals Panel surface appearance.
 * @param secondary Whether to use [GlassSecondaryPopup] geometry. Use that component directly
 *   to share the primary popup's appearance through `materialAnchor`.
 * @param horizontalAlignment Horizontal alignment of the popup relative to [anchorBounds].
 * @param style The [MiuixStyle] for the panel: the expanded `cornerRadius` and `contentPadding`
 *   around the items, merged over [GlassPopupDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.glassPopup`.
 * @param content Menu items.
 */
@Composable
fun BoxScope.GlassPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    secondary: Boolean = false,
    horizontalAlignment: Alignment.Horizontal = Alignment.End,
    style: MiuixStyle = MiuixStyle,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (secondary) {
        GlassSecondaryPopup(
            show = show,
            onDismissRequest = onDismissRequest,
            anchorBounds = anchorBounds,
            backdrop = backdrop,
            modifier = modifier,
            sizing = sizing,
            visuals = visuals,
            style = style,
            content = content,
        )
        return
    }
    val progress = animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = GlassMotion.popupMorph(),
        label = "glassPopupBounds",
    )
    val fade = animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = GlassMotion.popupMorphFade(show),
        label = "glassPopupFade",
    )
    val sharpness = animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = GlassMotion.popupMorphBlur(),
        label = "glassPopupBlur",
    )
    val active by remember(show, progress) {
        computedStateOf { progress.value > 0.001f || show }
    }
    rememberGlassPopupBackProgress(
        show = show,
        active = active,
        enabled = show,
        retainWhenInactive = false,
        resetSpec = GlassMotion.popupMorph(),
        onDismissRequest = onDismissRequest,
    )
    if (!active) return

    val startRadius = GlassMotion.POPUP_START_CORNER_DP.dp
    val layoutDirection = LocalLayoutDirection.current
    val popupStyle = rememberGlassPopupStyle(
        defaultStyle = GlassPopupDefaults.DefaultStyle,
        themeStyle = MiuixTheme.styles.glassPopup,
        style = style,
        fallbackRadius = GlassPopupDefaults.CornerRadius,
    )
    GlassPopupSurface(
        onDismissRequest = onDismissRequest,
        backdrop = backdrop,
        sizing = sizing,
        visuals = visuals,
        contentPadding = popupStyle.contentPadding,
        panelLayer = {},
        overlay = {},
        frame = { end, windowBounds ->
            val settled = placeGlassPopup(anchorBounds, end, sizing.safeMargin.toPx(), windowBounds, layoutDirection, horizontalAlignment)
            directionFrame(
                anchorBounds,
                settled,
                end,
                progress.value,
                startRadius,
                popupStyle.cornerRadius(),
                layoutDirection,
                horizontalAlignment,
            )
        },
        contentLayer = { _, _ ->
            val t = progress.value.coerceAtLeast(0f)
            val scale = GlassMotion.POPUP_START_WIDTH + (1f - GlassMotion.POPUP_START_WIDTH) * t
            scaleX = scale
            scaleY = scale
            val blur = (1f - sharpness.value) * GlassMotion.POPUP_MORPH_BLUR_PX
            renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
            alpha = fade.value
        },
        modifier = popupStyle.bind(modifier),
        scrollable = true,
        content = content,
    )
}

/** Interpolates the panel bounds while keeping two edges fixed. */
internal fun directionFrame(
    anchor: Rect,
    placement: GlassPopupPlacement,
    end: Size,
    progress: Float,
    startRadius: Dp,
    endRadius: Dp,
    layoutDirection: LayoutDirection,
    horizontalAlignment: Alignment.Horizontal = Alignment.End,
): GlassPopupFrame {
    // Keep the spring's overshoot so the silhouette and rows rebound together.
    val t = progress.coerceAtLeast(0f)
    val width = end.width * (GlassMotion.POPUP_START_WIDTH + (1f - GlassMotion.POPUP_START_WIDTH) * t)
    val endRatio = if (end.width > 0f) end.height / end.width else 1f
    val ratio = GlassMotion.POPUP_START_RATIO + (endRatio - GlassMotion.POPUP_START_RATIO) * t
    val height = width * ratio
    val left = alignPopupLeft(placement.rect.left, placement.rect.right, width, layoutDirection, horizontalAlignment)
    val pivotY = when {
        end.height > 0f && anchor.top > placement.rect.top && anchor.bottom < placement.rect.bottom ->
            ((anchor.center.y - placement.rect.top) / end.height).coerceIn(0f, 1f)

        placement.alignTop -> 0f

        else -> 1f
    }
    val top = placement.rect.top + (end.height - height) * pivotY
    return GlassPopupFrame(
        rect = Rect(left, top, left + width, top + height),
        cornerRadius = startRadius + (endRadius - startRadius) * t,
    )
}

/**
 * A menu item with an optional icon, summary, selection checkmark and submenu chevron.
 *
 * Styles are merged from [GlassPopupDefaults.ItemStyle] -> `MiuixTheme.styles.glassPopupItem` ->
 * [style]. The root `contentColor` (with `selected` / `disabled` states) colours the label and
 * icon, [GlassPopupDefaults.ItemSummaryPart] the second line and chevron, and
 * [GlassPopupDefaults.ItemIndicatorPart] the tick.
 *
 * @param text The label.
 * @param onClick Called when the row is tapped.
 * @param modifier The modifier applied to the row.
 * @param icon Optional icon before the label.
 * @param summary Optional second line under the label. Usually the row's current setting.
 * @param enabled Whether the row responds to a tap.
 * @param selected Whether to show a selection checkmark.
 * @param showArrow Whether to show a submenu chevron.
 * @param arrowRotation Chevron rotation in degrees. An open submenu uses
 *   [CascadingPopupDefaults.arrowRotation].
 * @param style The [MiuixStyle] for the row: content colours, the pressed-highlight
 *   `cornerRadius` and `contentPadding`.
 * @param indication Press feedback drawn behind the row content.
 */
@Composable
fun GlassPopupItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    showArrow: Boolean = false,
    arrowRotation: () -> Float = { 0f },
    style: MiuixStyle = MiuixStyle,
    indication: Indication? = GlassPopupDefaults.itemIndication(),
) {
    GlassPopupItemLayout(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        iconContent = null,
        summary = summary,
        enabled = enabled,
        selected = selected,
        showArrow = showArrow,
        arrowRotation = arrowRotation,
        style = style,
        indication = indication,
    )
}

/**
 * A menu row built from a [DropdownItem].
 *
 * The row renders [DropdownItem.text], [DropdownItem.summary], [DropdownItem.icon] and the
 * item's enabled and selected state. [DropdownItem.onClick] is not invoked automatically; pass
 * the row action through [onClick].
 *
 * @param item Item supplying the row content and state.
 * @param onClick Called when the row is tapped.
 * @param modifier The modifier applied to the row.
 * @param enabled Whether the row responds to a tap. Defaults to [DropdownItem.enabled]; pass
 *   `entryEnabled && item.enabled` when the row belongs to a [DropdownEntry].
 * @param showArrow Whether to show a submenu chevron.
 * @param arrowRotation Chevron rotation in degrees. An open submenu uses
 *   [CascadingPopupDefaults.arrowRotation].
 * @param style The [MiuixStyle] for the row: content colours, the pressed-highlight
 *   `cornerRadius` and `contentPadding`.
 * @param indication Press feedback drawn behind the row content.
 */
@Composable
fun GlassPopupItem(
    item: DropdownItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = item.enabled,
    showArrow: Boolean = false,
    arrowRotation: () -> Float = { 0f },
    style: MiuixStyle = MiuixStyle,
    indication: Indication? = GlassPopupDefaults.itemIndication(),
) {
    GlassPopupItemLayout(
        text = item.text,
        onClick = onClick,
        modifier = modifier,
        icon = null,
        iconContent = item.icon,
        summary = item.summary,
        enabled = enabled,
        selected = item.selected,
        showArrow = showArrow,
        arrowRotation = arrowRotation,
        style = style,
        indication = indication,
    )
}

@Composable
private fun GlassPopupItemLayout(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector?,
    iconContent: (@Composable (Modifier) -> Unit)?,
    summary: String?,
    enabled: Boolean,
    selected: Boolean,
    showArrow: Boolean,
    arrowRotation: () -> Float,
    style: MiuixStyle,
    indication: Indication?,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val themeStyle = MiuixTheme.styles.glassPopupItem
    val mergedStyle = remember(themeStyle, style) { GlassPopupDefaults.ItemStyle then themeStyle then style }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isSelected = selected
        state.isEnabled = enabled
    }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)
    val summaryResolver = rememberMiuixStylePartResolver(mergedStyle, GlassPopupDefaults.ItemSummaryPart, styleState)
    val indicatorResolver = rememberMiuixStylePartResolver(mergedStyle, GlassPopupDefaults.ItemIndicatorPart, styleState)
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = GlassPopupDefaults.ItemMinHeight)
            .padding(horizontal = GlassPopupDefaults.ItemPressInset)
            .then(rootModifiers.outer)
            .bindMiuixStyleResolver(summaryResolver)
            .bindMiuixStyleResolver(indicatorResolver)
            .selectable(
                selected = selected,
                enabled = enabled,
                interactionSource = interactionSource,
                indication = indication,
            ) { onClick() }
            .then(rootModifiers.overlay)
            .then(rootModifiers.contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceContainer) {
            ProvideMiuixStyleContent(rootResolver) {
                iconContent?.invoke(
                    Modifier
                        .sizeIn(
                            minWidth = GlassPopupDefaults.ItemIconSize,
                            minHeight = GlassPopupDefaults.ItemIconSize,
                        )
                        .padding(end = GlassPopupDefaults.ItemIconGap),
                )
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = GlassPopupDefaults.ItemIconGap)
                            .size(
                                width = maxOf(GlassPopupDefaults.ItemIconSize, icon.defaultWidth),
                                height = maxOf(GlassPopupDefaults.ItemIconSize, icon.defaultHeight),
                            ),
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceContainer) {
                ProvideMiuixStyleContent(rootResolver) {
                    Text(
                        text = text,
                        fontSize = MiuixTheme.textStyles.body1.fontSize,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (summary != null) {
                CompositionLocalProvider(LocalContentColor provides colors.onSurfaceContainerVariant) {
                    ProvideMiuixStyleContent(summaryResolver) {
                        Text(
                            text = summary,
                            style = MiuixTheme.textStyles.body2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides colors.primary) {
            ProvideMiuixStyleContent(indicatorResolver) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok, weight = SymbolWeights.Max),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = GlassPopupDefaults.ItemIconGap)
                        .size(GlassPopupDefaults.ItemTickSize),
                )
            }
        }
        if (showArrow) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceContainerVariant) {
                ProvideMiuixStyleContent(summaryResolver) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Next),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = GlassPopupDefaults.ItemIconGap)
                            .size(width = GlassPopupDefaults.ItemTickSize, height = GlassPopupDefaults.ItemArrowSize)
                            .graphicsLayer { rotationZ = arrowRotation() },
                    )
                }
            }
        }
    }
}
