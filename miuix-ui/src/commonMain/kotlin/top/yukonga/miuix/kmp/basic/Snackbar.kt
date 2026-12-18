// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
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
import kotlin.time.Duration.Companion.milliseconds

/**
 * Possible durations of the [Snackbar].
 */
sealed interface SnackbarDuration {
    /** Show the Snackbar for a short period of time. */
    data object Short : SnackbarDuration

    /** Show the Snackbar for a long period of time. */
    data object Long : SnackbarDuration

    /** Show the Snackbar indefinitely until dismissed. */
    data object Indefinite : SnackbarDuration

    /** Show the Snackbar for a custom period of time. */
    data class Custom(val durationMillis: kotlin.Long) : SnackbarDuration {
        init {
            require(durationMillis > 0) { "durationMillis must be greater than 0" }
        }
    }
}

/**
 * Possible results of the [Snackbar].
 */
enum class SnackbarResult {
    /** The Snackbar was dismissed. */
    Dismissed,

    /** The Snackbar's action was performed. */
    ActionPerformed,
}

/**
 * Visuals for a [Snackbar].
 *
 * @param message text to be shown in the Snackbar
 * @param actionLabel optional action label to be shown in the Snackbar
 * @param withDismissAction whether to show a dismiss action in the Snackbar
 * @param duration duration of the Snackbar
 */
@Immutable
data class SnackbarVisuals(
    val message: String,
    val actionLabel: String?,
    val withDismissAction: Boolean,
    val duration: SnackbarDuration,
)

/**
 * Interface representing the data of a [Snackbar].
 */
@Stable
interface SnackbarData {
    /** Visuals of the Snackbar. */
    val visuals: SnackbarVisuals

    /** Dismiss the Snackbar. */
    suspend fun dismiss()

    /** Perform the action of the Snackbar. */
    suspend fun performAction()
}

private enum class SnackbarSwipeToDismissValue {
    StartToEnd,
    EndToStart,
    Settled,
}

/** Gap kept between the newest snackbar and the bottom edge of the [SnackbarHost]. */
private val HostBottomPadding = 12.dp

private val SnackbarShadow = Shadow(
    radius = 10.dp,
    color = Color.Black,
    alpha = 0.1f,
)

/**
 * State of the [SnackbarHost].
 *
 * It allows to show a [Snackbar] with a message and an optional action.
 */
@Stable
class SnackbarHostState {
    private val entries = mutableStateListOf<SnackbarEntry>()
    internal val currentSnackbars: List<SnackbarEntry> get() = entries
    suspend fun newestSnackbarData(): SnackbarData? = mutex.withLock {
        entries.firstOrNull { it.visible }?.data
    }

    suspend fun oldestSnackbarData(): SnackbarData? = mutex.withLock {
        entries.lastOrNull { it.visible }?.data
    }

    private val mutex = Mutex()
    private var idCounter = 0L

    internal suspend fun removeEntry(entry: SnackbarEntry) {
        mutex.withLock {
            entries.remove(entry)
        }
    }

    /**
     * Shows a [Snackbar] with the provided [message].
     *
     * @param message text to be shown in the Snackbar
     * @param actionLabel optional action label to be shown in the Snackbar
     * @param withDismissAction whether to show a dismiss action in the Snackbar
     * @param duration duration of the Snackbar
     * @return result of the Snackbar
     */
    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short,
    ): SnackbarResult {
        val result = CompletableDeferred<SnackbarResult>()
        val visuals = SnackbarVisuals(message, actionLabel, withDismissAction, duration)

        mutex.withLock {
            val currentId = ++idCounter
            val data = object : SnackbarData {
                override val visuals = visuals
                private val snackbarMutex = Mutex()
                private var completed = false

                override suspend fun dismiss() {
                    snackbarMutex.withLock {
                        if (completed) return
                        completed = true
                    }
                    if (!result.isCompleted) result.complete(SnackbarResult.Dismissed)
                    clear()
                }

                override suspend fun performAction() {
                    snackbarMutex.withLock {
                        if (completed) return
                        completed = true
                    }
                    if (!result.isCompleted) result.complete(SnackbarResult.ActionPerformed)
                    clear()
                }

                private suspend fun clear() {
                    this@SnackbarHostState.mutex.withLock {
                        val index = entries.indexOfFirst { it.id == currentId }
                        if (index != -1) entries[index] = entries[index].copy(visible = false)
                    }
                }
            }
            val entry = SnackbarEntry(currentId, data)
            entries.add(0, entry)
        }

        return result.await()
    }

    @Immutable
    internal data class SnackbarEntry(
        val id: Long,
        val data: SnackbarData,
        val visible: Boolean = true,
    )
}

/**
 * Convert [SnackbarDuration] to milliseconds, taking into account accessibility settings.
 */
internal fun SnackbarDuration.toMillis(
    hasAction: Boolean,
    accessibilityManager: AccessibilityManager?,
): Long {
    val original = when (this) {
        SnackbarDuration.Indefinite -> Long.MAX_VALUE
        SnackbarDuration.Long -> 10000L
        SnackbarDuration.Short -> 4000L
        is SnackbarDuration.Custom -> durationMillis
    }
    if (accessibilityManager == null) {
        return original
    }
    return accessibilityManager.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = original,
        containsIcons = true,
        containsText = true,
        containsControls = hasAction,
    )
}

/**
 * Host for [Snackbar]s to be shown.
 *
 * @param state state of the [SnackbarHost]
 * @param modifier modifier to be applied to the [SnackbarHost]
 * @param canSwipeToDismiss flag of can be dismissed by swipe of the current [SnackbarHost]
 * @param content content of the [SnackbarHost]
 */
@Composable
fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    canSwipeToDismiss: Boolean = true,
    content: @Composable (SnackbarData) -> Unit = { Snackbar(it) },
) {
    val bottomPaddingPx = with(LocalDensity.current) { HostBottomPadding.roundToPx() }
    Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
        LazyColumn(
            reverseLayout = true,
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = HostBottomPadding),
        ) {
            itemsIndexed(state.currentSnackbars, key = { _, entry -> entry.id }) { index, entry ->
                val visibleState = remember { MutableTransitionState(false) }
                val accessibilityManager = LocalAccessibilityManager.current

                val anchoredDraggableState = remember {
                    AnchoredDraggableState(
                        initialValue = SnackbarSwipeToDismissValue.Settled,
                    )
                }

                val visible = entry.visible
                val dismissedBySwipe = if (visible) {
                    anchoredDraggableState.settledValue != SnackbarSwipeToDismissValue.Settled
                } else {
                    remember { anchoredDraggableState.settledValue != SnackbarSwipeToDismissValue.Settled }
                }
                // A cancelled drag or ongoing fling must not move a dismissing snackbar sideways.
                val exitOffset = if (visible) null else remember { anchoredDraggableState.offset }
                visibleState.targetState = visible

                if (!visibleState.targetState && visibleState.isIdle) {
                    LaunchedEffect(entry) { state.removeEntry(entry) }
                }

                LaunchedEffect(entry) {
                    val duration = entry.data.visuals.duration.toMillis(
                        entry.data.visuals.actionLabel != null,
                        accessibilityManager,
                    )
                    delay(duration.milliseconds)

                    if (anchoredDraggableState.settledValue != SnackbarSwipeToDismissValue.Settled) return@LaunchedEffect
                    entry.data.dismiss()
                }

                LaunchedEffect(dismissedBySwipe) {
                    if (dismissedBySwipe) {
                        entry.data.dismiss()
                    }
                }

                val exitMotion = when {
                    dismissedBySwipe -> ExitTransition.None
                    index == 0 -> slideOutVertically(targetOffsetY = { bottomPaddingPx })
                    else -> fadeOut(spring(stiffness = Spring.StiffnessMedium))
                }
                AnimatedVisibility(
                    modifier = Modifier
                        .onSizeChanged { size ->
                            val width = size.width.toFloat()

                            val anchors = DraggableAnchors {
                                SnackbarSwipeToDismissValue.Settled at 0f
                                SnackbarSwipeToDismissValue.StartToEnd at width
                                SnackbarSwipeToDismissValue.EndToStart at -width
                            }
                            anchoredDraggableState.updateAnchors(anchors)
                        }
                        .anchoredDraggable(
                            state = anchoredDraggableState,
                            orientation = Orientation.Horizontal,
                            enabled = visible && canSwipeToDismiss,
                            flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                                state = anchoredDraggableState,
                                positionalThreshold = { distance: Float -> distance * 0.5f },
                            ),
                        )
                        .offset {
                            val offset = exitOffset ?: anchoredDraggableState.offset
                            IntOffset(if (offset.isNaN()) 0 else offset.fastRoundToInt(), 0)
                        }
                        .zIndex((state.currentSnackbars.size - index).toFloat())
                        .drawWithContent {
                            // The queue still closes the gap after the horizontal exit.
                            if (!dismissedBySwipe) drawContent()
                        },
                    visibleState = visibleState,
                    // No animateItem (placement lag gets clipped), no alpha on moving parts
                    // (fading layers clip to their bounds), and the exit's clip applies to enter.
                    enter = slideInVertically(initialOffsetY = { bottomPaddingPx }) + expandVertically(
                        expandFrom = Alignment.Top,
                        clip = false,
                    ),
                    exit = exitMotion + shrinkVertically(shrinkTowards = Alignment.Top, clip = false),
                ) {
                    content(entry.data)
                }
            }
        }
    }
}

private val SnackbarActionTextStyle = TextStyle(fontSize = 15.sp)

/**
 * A Snackbar is a temporary message that appears at the bottom of the screen.
 *
 * Styles are merged from [SnackbarDefaults.DefaultStyle] -> `MiuixTheme.styles.snackbar` ->
 * [style]. The root scope styles the snackbar container and message text (`contentColor`),
 * [SnackbarDefaults.ActionPart] styles the action button pill, and
 * [SnackbarDefaults.DismissActionPart] styles the dismiss icon.
 *
 * @param data data of the [Snackbar]
 * @param modifier modifier to be applied to the [Snackbar]
 * @param style [MiuixStyle] overrides applied on top of default and theme snackbar styles
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun Snackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val visuals = data.visuals
    val scope = rememberCoroutineScope()
    val themeStyle = MiuixTheme.styles.snackbar
    val mergedStyle = remember(themeStyle, style) {
        SnackbarDefaults.DefaultStyle then themeStyle then style
    }
    val rootStyleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, rootStyleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)

    CompositionLocalProvider(
        LocalContentColor provides MiuixTheme.colorScheme.secondaryVariant,
    ) {
        ProvideMiuixStyleContent(rootResolver) {
            Box(
                modifier = modifier
                    .semantics(mergeDescendants = false) {
                        isTraversalGroup = true
                        liveRegion = LiveRegionMode.Polite
                    }
                    .padding(SnackbarDefaults.OuterPadding)
                    .then(rootModifiers.outer)
                    .pointerInput(Unit) {
                        detectTapGestures { /* Consume click */ }
                    }
                    .then(rootModifiers.overlay),
                contentAlignment = Alignment.CenterStart,
                propagateMinConstraints = true,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = rootModifiers.contentPadding,
                ) {
                    Text(
                        text = visuals.message,
                        style = MiuixTheme.textStyles.body2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    if (!visuals.actionLabel.isNullOrEmpty()) {
                        val onAction by rememberUpdatedState(data::performAction)
                        val actionInteractionSource = remember { MutableInteractionSource() }
                        val actionStyleState = rememberUpdatedStyleState(actionInteractionSource)
                        val actionResolver = rememberMiuixStylePartResolver(
                            style = mergedStyle,
                            partKey = SnackbarDefaults.ActionPart,
                            styleState = actionStyleState,
                        )
                        val actionModifiers = rememberMiuixStyleModifiers(actionResolver)
                        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onPrimary) {
                            ProvideMiuixStyleContent(actionResolver) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .semantics { role = Role.Button }
                                        .then(actionModifiers.outer)
                                        .clickable(
                                            interactionSource = actionInteractionSource,
                                            indication = LocalIndication.current,
                                            onClick = { scope.launch { onAction() } },
                                        )
                                        .then(actionModifiers.overlay),
                                    contentAlignment = Alignment.Center,
                                    propagateMinConstraints = true,
                                ) {
                                    Box(
                                        modifier = actionModifiers.contentPadding,
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = visuals.actionLabel,
                                            style = SnackbarActionTextStyle,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (visuals.withDismissAction) {
                        val onDismiss by rememberUpdatedState(data::dismiss)
                        val dismissResolver = rememberMiuixStylePartResolver(
                            style = mergedStyle,
                            partKey = SnackbarDefaults.DismissActionPart,
                            styleState = rootStyleState,
                        )
                        val dismissModifier = rememberMiuixStyleNodeModifier(dismissResolver)
                        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainerVariant) {
                            ProvideMiuixStyleContent(dismissResolver) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1),
                                    contentDescription = "Dismiss",
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .size(20.dp)
                                        .then(dismissModifier)
                                        .clickable(
                                            indication = null,
                                            interactionSource = null,
                                        ) {
                                            scope.launch { onDismiss() }
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Colors for [Snackbar].
 *
 * @param containerColor container color of the Snackbar
 * @param contentColor content color of the Snackbar
 * @param actionContentColor content color of the action label pill of the Snackbar
 * @param dismissActionContentColor content color of the dismiss action of the Snackbar
 * @param actionContainerColor container color of the action label pill of the Snackbar; pair it
 *   with [actionContentColor] so the label keeps enough contrast against the pill
 */
@Deprecated(
    message = "Use MiuixStyle with Snackbar(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class SnackbarColors(
    val containerColor: Color,
    val contentColor: Color,
    val actionContentColor: Color,
    val dismissActionContentColor: Color,
    val actionContainerColor: Color,
)

/**
 * Defaults for [Snackbar].
 */
object SnackbarDefaults {
    /** Sub-part key targeting the action pill button inside [Snackbar]. */
    val ActionPart: MiuixStylePartKey = MiuixStylePartKey("Snackbar.Action")

    /**
     * Sub-part key targeting the dismiss icon inside [Snackbar].
     *
     * Supports `contentColor` and graphics-layer transforms (`alpha`, `scale`, `translation`,
     * `rotationZ`, `transformOrigin`).
     */
    val DismissActionPart: MiuixStylePartKey = MiuixStylePartKey("Snackbar.DismissAction")

    /** The default corner radius. */
    val CornerRadius = 16.dp

    /** The default inside margin. */
    val InsideMargin = PaddingValues(all = 12.dp)

    /** The default outer padding around the Snackbar. */
    val OuterPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp)

    /** The default corner radius of the action label pill. */
    val ActionCornerRadius = 50.dp

    /** The default inside margin of the action label pill. */
    val ActionInsideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp)

    /** Default [MiuixStyle] for [Snackbar], including [ActionPart] and [DismissActionPart]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.onSecondaryVariant)
        contentColor(colors.secondaryVariant)
        cornerRadius(CornerRadius)
        minHeight(48.dp)
        contentPadding(InsideMargin)
        dropShadow(SnackbarShadow)
        part(ActionPart) {
            background(colors.primary)
            contentColor(colors.onPrimary)
            cornerRadius(ActionCornerRadius)
            clip(true)
            minSize(width = 26.dp, height = 26.dp)
            contentPadding(ActionInsideMargin)
        }
        part(DismissActionPart) {
            contentColor(colors.onSurfaceContainerVariant)
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use SnackbarDefaults.DefaultStyle with Snackbar(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    fun snackbarColors(
        containerColor: Color = MiuixTheme.colorScheme.onSecondaryVariant,
        contentColor: Color = MiuixTheme.colorScheme.secondaryVariant,
        actionContentColor: Color = MiuixTheme.colorScheme.onPrimary,
        dismissActionContentColor: Color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        actionContainerColor: Color = MiuixTheme.colorScheme.primary,
    ): SnackbarColors = remember(
        containerColor,
        contentColor,
        actionContentColor,
        dismissActionContentColor,
        actionContainerColor,
    ) {
        SnackbarColors(
            containerColor = containerColor,
            contentColor = contentColor,
            actionContentColor = actionContentColor,
            dismissActionContentColor = dismissActionContentColor,
            actionContainerColor = actionContainerColor,
        )
    }
}
