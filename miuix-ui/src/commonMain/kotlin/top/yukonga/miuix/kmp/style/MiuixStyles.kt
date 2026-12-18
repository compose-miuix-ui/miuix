// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Identifies a theme-level component style slot inside [MiuixStyles].
 *
 * Components in `miuix-ui`, companion modules (`miuix-preference`, `miuix-glass`), or application
 * design systems can define their own [MiuixStyleSlotKey] without modifying [MiuixStyles],
 * preserving binary compatibility as component coverage grows.
 */
@Immutable
class MiuixStyleSlotKey(val name: String) {
    override fun toString(): String = "MiuixStyleSlotKey($name)"
}

/**
 * Built-in [MiuixStyleSlotKey] registry for core `miuix-ui` components.
 */
object MiuixStyleSlots {
    val Button = MiuixStyleSlotKey("Miuix.Button")
    val Card = MiuixStyleSlotKey("Miuix.Card")
    val Switch = MiuixStyleSlotKey("Miuix.Switch")
    val Checkbox = MiuixStyleSlotKey("Miuix.Checkbox")
    val RadioButton = MiuixStyleSlotKey("Miuix.RadioButton")
    val IconButton = MiuixStyleSlotKey("Miuix.IconButton")
    val FloatingActionButton = MiuixStyleSlotKey("Miuix.FloatingActionButton")
    val Surface = MiuixStyleSlotKey("Miuix.Surface")
    val TabRow = MiuixStyleSlotKey("Miuix.TabRow")
    val TabRowWithContour = MiuixStyleSlotKey("Miuix.TabRowWithContour")
    val TextField = MiuixStyleSlotKey("Miuix.TextField")
    val Badge = MiuixStyleSlotKey("Miuix.Badge")
    val Divider = MiuixStyleSlotKey("Miuix.Divider")
    val SmallTitle = MiuixStyleSlotKey("Miuix.SmallTitle")
    val LinearProgressIndicator = MiuixStyleSlotKey("Miuix.LinearProgressIndicator")
    val CircularProgressIndicator = MiuixStyleSlotKey("Miuix.CircularProgressIndicator")
    val InfiniteProgressIndicator = MiuixStyleSlotKey("Miuix.InfiniteProgressIndicator")
    val Snackbar = MiuixStyleSlotKey("Miuix.Snackbar")
    val Slider = MiuixStyleSlotKey("Miuix.Slider")
    val BasicComponent = MiuixStyleSlotKey("Miuix.BasicComponent")
    val BreadcrumbBar = MiuixStyleSlotKey("Miuix.BreadcrumbBar")
    val FloatingToolbar = MiuixStyleSlotKey("Miuix.FloatingToolbar")
    val SearchBar = MiuixStyleSlotKey("Miuix.SearchBar")
    val TopAppBar = MiuixStyleSlotKey("Miuix.TopAppBar")
    val NavigationBar = MiuixStyleSlotKey("Miuix.NavigationBar")
    val FloatingNavigationBar = MiuixStyleSlotKey("Miuix.FloatingNavigationBar")
    val NavigationBarItem = MiuixStyleSlotKey("Miuix.NavigationBarItem")
    val NavigationRail = MiuixStyleSlotKey("Miuix.NavigationRail")
    val NavigationRailItem = MiuixStyleSlotKey("Miuix.NavigationRailItem")
    val PlainTooltip = MiuixStyleSlotKey("Miuix.PlainTooltip")
    val RichTooltip = MiuixStyleSlotKey("Miuix.RichTooltip")
    val DropdownItem = MiuixStyleSlotKey("Miuix.DropdownItem")
    val ListPopup = MiuixStyleSlotKey("Miuix.ListPopup")
    val Dialog = MiuixStyleSlotKey("Miuix.Dialog")
    val BottomSheet = MiuixStyleSlotKey("Miuix.BottomSheet")
    val NumberPicker = MiuixStyleSlotKey("Miuix.NumberPicker")
    val PullToRefresh = MiuixStyleSlotKey("Miuix.PullToRefresh")
    val ScrollBar = MiuixStyleSlotKey("Miuix.ScrollBar")
}

/**
 * Theme-level component style overrides applied on top of each component's built-in default style
 * and beneath call-site `style` parameters.
 *
 * All slots default to [MiuixStyle] (no-op), so existing themes retain standard Miuix styling
 * until explicitly customized via `MiuixTheme(styles = ...)` or [ProvideMiuixStyles].
 */
@Immutable
class MiuixStyles private constructor(
    private val overrides: Map<MiuixStyleSlotKey, MiuixStyle>,
) {
    /** Returns the theme-level style registered for [key], or [MiuixStyle] (no-op) if unset. */
    operator fun get(key: MiuixStyleSlotKey): MiuixStyle = overrides[key] ?: MiuixStyle

    val button: MiuixStyle get() = this[MiuixStyleSlots.Button]
    val card: MiuixStyle get() = this[MiuixStyleSlots.Card]
    val switch: MiuixStyle get() = this[MiuixStyleSlots.Switch]
    val checkbox: MiuixStyle get() = this[MiuixStyleSlots.Checkbox]
    val radioButton: MiuixStyle get() = this[MiuixStyleSlots.RadioButton]
    val iconButton: MiuixStyle get() = this[MiuixStyleSlots.IconButton]
    val floatingActionButton: MiuixStyle get() = this[MiuixStyleSlots.FloatingActionButton]
    val surface: MiuixStyle get() = this[MiuixStyleSlots.Surface]
    val tabRow: MiuixStyle get() = this[MiuixStyleSlots.TabRow]
    val tabRowWithContour: MiuixStyle get() = this[MiuixStyleSlots.TabRowWithContour]
    val textField: MiuixStyle get() = this[MiuixStyleSlots.TextField]
    val badge: MiuixStyle get() = this[MiuixStyleSlots.Badge]
    val divider: MiuixStyle get() = this[MiuixStyleSlots.Divider]
    val smallTitle: MiuixStyle get() = this[MiuixStyleSlots.SmallTitle]
    val linearProgressIndicator: MiuixStyle get() = this[MiuixStyleSlots.LinearProgressIndicator]
    val circularProgressIndicator: MiuixStyle get() = this[MiuixStyleSlots.CircularProgressIndicator]
    val infiniteProgressIndicator: MiuixStyle get() = this[MiuixStyleSlots.InfiniteProgressIndicator]
    val snackbar: MiuixStyle get() = this[MiuixStyleSlots.Snackbar]
    val slider: MiuixStyle get() = this[MiuixStyleSlots.Slider]
    val basicComponent: MiuixStyle get() = this[MiuixStyleSlots.BasicComponent]
    val breadcrumbBar: MiuixStyle get() = this[MiuixStyleSlots.BreadcrumbBar]
    val floatingToolbar: MiuixStyle get() = this[MiuixStyleSlots.FloatingToolbar]
    val searchBar: MiuixStyle get() = this[MiuixStyleSlots.SearchBar]
    val topAppBar: MiuixStyle get() = this[MiuixStyleSlots.TopAppBar]
    val navigationBar: MiuixStyle get() = this[MiuixStyleSlots.NavigationBar]
    val floatingNavigationBar: MiuixStyle get() = this[MiuixStyleSlots.FloatingNavigationBar]
    val navigationBarItem: MiuixStyle get() = this[MiuixStyleSlots.NavigationBarItem]
    val navigationRail: MiuixStyle get() = this[MiuixStyleSlots.NavigationRail]
    val navigationRailItem: MiuixStyle get() = this[MiuixStyleSlots.NavigationRailItem]
    val plainTooltip: MiuixStyle get() = this[MiuixStyleSlots.PlainTooltip]
    val richTooltip: MiuixStyle get() = this[MiuixStyleSlots.RichTooltip]
    val dropdownItem: MiuixStyle get() = this[MiuixStyleSlots.DropdownItem]
    val listPopup: MiuixStyle get() = this[MiuixStyleSlots.ListPopup]
    val dialog: MiuixStyle get() = this[MiuixStyleSlots.Dialog]
    val bottomSheet: MiuixStyle get() = this[MiuixStyleSlots.BottomSheet]
    val numberPicker: MiuixStyle get() = this[MiuixStyleSlots.NumberPicker]
    val pullToRefresh: MiuixStyle get() = this[MiuixStyleSlots.PullToRefresh]
    val scrollBar: MiuixStyle get() = this[MiuixStyleSlots.ScrollBar]

    /**
     * Merges [other] on top of [this]. Slots present in both are combined via [MiuixStyle.then].
     */
    infix fun then(other: MiuixStyles): MiuixStyles {
        if (overrides.isEmpty()) return other
        if (other.overrides.isEmpty()) return this
        val merged = overrides.toMutableMap()
        for ((key, style) in other.overrides) {
            val existing = merged[key]
            merged[key] = if (existing != null) existing then style else style
        }
        return MiuixStyles(merged)
    }

    override fun equals(other: Any?): Boolean = other is MiuixStyles && overrides == other.overrides

    override fun hashCode(): Int = overrides.hashCode()

    override fun toString(): String = "MiuixStyles(slots=${overrides.keys})"

    /**
     * Mutable builder used by [MiuixStyles] DSL construction for both core and custom module slots.
     *
     * Companion modules (such as `miuix-preference` or `miuix-glass`) can define extension
     * properties on both [MiuixStyles] and [MiuixStyles.Builder] backed by their own
     * [MiuixStyleSlotKey] without breaking binary compatibility.
     */
    @MiuixStyleDsl
    class Builder internal constructor(
        initial: Map<MiuixStyleSlotKey, MiuixStyle> = emptyMap(),
    ) {
        private val map = initial.toMutableMap()

        operator fun get(key: MiuixStyleSlotKey): MiuixStyle = map[key] ?: MiuixStyle

        operator fun set(key: MiuixStyleSlotKey, style: MiuixStyle) {
            if (style === MiuixStyle) {
                map.remove(key)
            } else {
                map[key] = style
            }
        }

        var button: MiuixStyle
            get() = this[MiuixStyleSlots.Button]
            set(value) {
                this[MiuixStyleSlots.Button] = value
            }

        var card: MiuixStyle
            get() = this[MiuixStyleSlots.Card]
            set(value) {
                this[MiuixStyleSlots.Card] = value
            }

        var switch: MiuixStyle
            get() = this[MiuixStyleSlots.Switch]
            set(value) {
                this[MiuixStyleSlots.Switch] = value
            }

        var checkbox: MiuixStyle
            get() = this[MiuixStyleSlots.Checkbox]
            set(value) {
                this[MiuixStyleSlots.Checkbox] = value
            }

        var radioButton: MiuixStyle
            get() = this[MiuixStyleSlots.RadioButton]
            set(value) {
                this[MiuixStyleSlots.RadioButton] = value
            }

        var iconButton: MiuixStyle
            get() = this[MiuixStyleSlots.IconButton]
            set(value) {
                this[MiuixStyleSlots.IconButton] = value
            }

        var floatingActionButton: MiuixStyle
            get() = this[MiuixStyleSlots.FloatingActionButton]
            set(value) {
                this[MiuixStyleSlots.FloatingActionButton] = value
            }

        var surface: MiuixStyle
            get() = this[MiuixStyleSlots.Surface]
            set(value) {
                this[MiuixStyleSlots.Surface] = value
            }

        var tabRow: MiuixStyle
            get() = this[MiuixStyleSlots.TabRow]
            set(value) {
                this[MiuixStyleSlots.TabRow] = value
            }

        var tabRowWithContour: MiuixStyle
            get() = this[MiuixStyleSlots.TabRowWithContour]
            set(value) {
                this[MiuixStyleSlots.TabRowWithContour] = value
            }

        var textField: MiuixStyle
            get() = this[MiuixStyleSlots.TextField]
            set(value) {
                this[MiuixStyleSlots.TextField] = value
            }

        var badge: MiuixStyle
            get() = this[MiuixStyleSlots.Badge]
            set(value) {
                this[MiuixStyleSlots.Badge] = value
            }

        var divider: MiuixStyle
            get() = this[MiuixStyleSlots.Divider]
            set(value) {
                this[MiuixStyleSlots.Divider] = value
            }

        var smallTitle: MiuixStyle
            get() = this[MiuixStyleSlots.SmallTitle]
            set(value) {
                this[MiuixStyleSlots.SmallTitle] = value
            }

        var linearProgressIndicator: MiuixStyle
            get() = this[MiuixStyleSlots.LinearProgressIndicator]
            set(value) {
                this[MiuixStyleSlots.LinearProgressIndicator] = value
            }

        var circularProgressIndicator: MiuixStyle
            get() = this[MiuixStyleSlots.CircularProgressIndicator]
            set(value) {
                this[MiuixStyleSlots.CircularProgressIndicator] = value
            }

        var infiniteProgressIndicator: MiuixStyle
            get() = this[MiuixStyleSlots.InfiniteProgressIndicator]
            set(value) {
                this[MiuixStyleSlots.InfiniteProgressIndicator] = value
            }

        var snackbar: MiuixStyle
            get() = this[MiuixStyleSlots.Snackbar]
            set(value) {
                this[MiuixStyleSlots.Snackbar] = value
            }

        var slider: MiuixStyle
            get() = this[MiuixStyleSlots.Slider]
            set(value) {
                this[MiuixStyleSlots.Slider] = value
            }

        var basicComponent: MiuixStyle
            get() = this[MiuixStyleSlots.BasicComponent]
            set(value) {
                this[MiuixStyleSlots.BasicComponent] = value
            }

        var breadcrumbBar: MiuixStyle
            get() = this[MiuixStyleSlots.BreadcrumbBar]
            set(value) {
                this[MiuixStyleSlots.BreadcrumbBar] = value
            }

        var floatingToolbar: MiuixStyle
            get() = this[MiuixStyleSlots.FloatingToolbar]
            set(value) {
                this[MiuixStyleSlots.FloatingToolbar] = value
            }

        var searchBar: MiuixStyle
            get() = this[MiuixStyleSlots.SearchBar]
            set(value) {
                this[MiuixStyleSlots.SearchBar] = value
            }

        var topAppBar: MiuixStyle
            get() = this[MiuixStyleSlots.TopAppBar]
            set(value) {
                this[MiuixStyleSlots.TopAppBar] = value
            }

        var navigationBar: MiuixStyle
            get() = this[MiuixStyleSlots.NavigationBar]
            set(value) {
                this[MiuixStyleSlots.NavigationBar] = value
            }

        var floatingNavigationBar: MiuixStyle
            get() = this[MiuixStyleSlots.FloatingNavigationBar]
            set(value) {
                this[MiuixStyleSlots.FloatingNavigationBar] = value
            }

        var navigationBarItem: MiuixStyle
            get() = this[MiuixStyleSlots.NavigationBarItem]
            set(value) {
                this[MiuixStyleSlots.NavigationBarItem] = value
            }

        var navigationRail: MiuixStyle
            get() = this[MiuixStyleSlots.NavigationRail]
            set(value) {
                this[MiuixStyleSlots.NavigationRail] = value
            }

        var navigationRailItem: MiuixStyle
            get() = this[MiuixStyleSlots.NavigationRailItem]
            set(value) {
                this[MiuixStyleSlots.NavigationRailItem] = value
            }

        var plainTooltip: MiuixStyle
            get() = this[MiuixStyleSlots.PlainTooltip]
            set(value) {
                this[MiuixStyleSlots.PlainTooltip] = value
            }

        var richTooltip: MiuixStyle
            get() = this[MiuixStyleSlots.RichTooltip]
            set(value) {
                this[MiuixStyleSlots.RichTooltip] = value
            }

        var dropdownItem: MiuixStyle
            get() = this[MiuixStyleSlots.DropdownItem]
            set(value) {
                this[MiuixStyleSlots.DropdownItem] = value
            }

        var listPopup: MiuixStyle
            get() = this[MiuixStyleSlots.ListPopup]
            set(value) {
                this[MiuixStyleSlots.ListPopup] = value
            }

        var dialog: MiuixStyle
            get() = this[MiuixStyleSlots.Dialog]
            set(value) {
                this[MiuixStyleSlots.Dialog] = value
            }

        var bottomSheet: MiuixStyle
            get() = this[MiuixStyleSlots.BottomSheet]
            set(value) {
                this[MiuixStyleSlots.BottomSheet] = value
            }

        var numberPicker: MiuixStyle
            get() = this[MiuixStyleSlots.NumberPicker]
            set(value) {
                this[MiuixStyleSlots.NumberPicker] = value
            }

        var pullToRefresh: MiuixStyle
            get() = this[MiuixStyleSlots.PullToRefresh]
            set(value) {
                this[MiuixStyleSlots.PullToRefresh] = value
            }

        var scrollBar: MiuixStyle
            get() = this[MiuixStyleSlots.ScrollBar]
            set(value) {
                this[MiuixStyleSlots.ScrollBar] = value
            }

        fun build(): MiuixStyles = if (map.isEmpty()) Default else MiuixStyles(map.toMap())
    }

    companion object {
        /** Empty [MiuixStyles] leaving all components at their built-in Miuix default styles. */
        val Default: MiuixStyles = MiuixStyles(emptyMap())
    }
}

/**
 * Builds a [MiuixStyles] instance using slot properties or custom [MiuixStyleSlotKey] entries.
 */
fun MiuixStyles(block: MiuixStyles.Builder.() -> Unit): MiuixStyles = MiuixStyles.Builder().apply(block).build()

/**
 * CompositionLocal supplying theme-level [MiuixStyles] overrides to styleable Miuix components.
 */
val LocalMiuixStyles = staticCompositionLocalOf { MiuixStyles.Default }

/**
 * Provides theme-level [MiuixStyles] to [content] for subtree-scoped design system overrides.
 */
@Composable
fun ProvideMiuixStyles(
    styles: MiuixStyles,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMiuixStyles provides styles,
        content = content,
    )
}
