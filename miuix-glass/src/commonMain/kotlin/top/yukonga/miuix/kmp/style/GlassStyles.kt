// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

/**
 * [MiuixStyleSlotKey] registry for `miuix-glass` components.
 *
 * Registered externally via [MiuixStyles] and [MiuixStyles.Builder] extension properties so
 * companion modules extend the design-system theme without modifying `miuix-ui`.
 */
object GlassStyleSlots {
    val GlassCard = MiuixStyleSlotKey("Miuix.GlassCard")
    val GlassTextField = MiuixStyleSlotKey("Miuix.GlassTextField")
    val GlassDropdownPreference = MiuixStyleSlotKey("Miuix.GlassDropdownPreference")
    val GlassDialog = MiuixStyleSlotKey("Miuix.GlassDialog")
    val GlassBottomSheet = MiuixStyleSlotKey("Miuix.GlassBottomSheet")
    val GlassDialogButton = MiuixStyleSlotKey("Miuix.GlassDialogButton")
    val GlassPopup = MiuixStyleSlotKey("Miuix.GlassPopup")
    val GlassDropdownPopup = MiuixStyleSlotKey("Miuix.GlassDropdownPopup")
    val GlassPopupItem = MiuixStyleSlotKey("Miuix.GlassPopupItem")
    val GlassNavigationBar = MiuixStyleSlotKey("Miuix.GlassNavigationBar")
    val GlassNavigationRail = MiuixStyleSlotKey("Miuix.GlassNavigationRail")
    val GlassTabRow = MiuixStyleSlotKey("Miuix.GlassTabRow")
    val GlassSegmentedTabRow = MiuixStyleSlotKey("Miuix.GlassSegmentedTabRow")
}

val MiuixStyles.glassCard: MiuixStyle
    get() = this[GlassStyleSlots.GlassCard]

var MiuixStyles.Builder.glassCard: MiuixStyle
    get() = this[GlassStyleSlots.GlassCard]
    set(value) {
        this[GlassStyleSlots.GlassCard] = value
    }

val MiuixStyles.glassTextField: MiuixStyle
    get() = this[GlassStyleSlots.GlassTextField]

var MiuixStyles.Builder.glassTextField: MiuixStyle
    get() = this[GlassStyleSlots.GlassTextField]
    set(value) {
        this[GlassStyleSlots.GlassTextField] = value
    }

val MiuixStyles.glassDropdownPreference: MiuixStyle
    get() = this[GlassStyleSlots.GlassDropdownPreference]

var MiuixStyles.Builder.glassDropdownPreference: MiuixStyle
    get() = this[GlassStyleSlots.GlassDropdownPreference]
    set(value) {
        this[GlassStyleSlots.GlassDropdownPreference] = value
    }

val MiuixStyles.glassDialog: MiuixStyle
    get() = this[GlassStyleSlots.GlassDialog]

var MiuixStyles.Builder.glassDialog: MiuixStyle
    get() = this[GlassStyleSlots.GlassDialog]
    set(value) {
        this[GlassStyleSlots.GlassDialog] = value
    }

val MiuixStyles.glassBottomSheet: MiuixStyle
    get() = this[GlassStyleSlots.GlassBottomSheet]

var MiuixStyles.Builder.glassBottomSheet: MiuixStyle
    get() = this[GlassStyleSlots.GlassBottomSheet]
    set(value) {
        this[GlassStyleSlots.GlassBottomSheet] = value
    }

val MiuixStyles.glassDialogButton: MiuixStyle
    get() = this[GlassStyleSlots.GlassDialogButton]

var MiuixStyles.Builder.glassDialogButton: MiuixStyle
    get() = this[GlassStyleSlots.GlassDialogButton]
    set(value) {
        this[GlassStyleSlots.GlassDialogButton] = value
    }

val MiuixStyles.glassPopup: MiuixStyle
    get() = this[GlassStyleSlots.GlassPopup]

var MiuixStyles.Builder.glassPopup: MiuixStyle
    get() = this[GlassStyleSlots.GlassPopup]
    set(value) {
        this[GlassStyleSlots.GlassPopup] = value
    }

val MiuixStyles.glassDropdownPopup: MiuixStyle
    get() = this[GlassStyleSlots.GlassDropdownPopup]

var MiuixStyles.Builder.glassDropdownPopup: MiuixStyle
    get() = this[GlassStyleSlots.GlassDropdownPopup]
    set(value) {
        this[GlassStyleSlots.GlassDropdownPopup] = value
    }

val MiuixStyles.glassPopupItem: MiuixStyle
    get() = this[GlassStyleSlots.GlassPopupItem]

var MiuixStyles.Builder.glassPopupItem: MiuixStyle
    get() = this[GlassStyleSlots.GlassPopupItem]
    set(value) {
        this[GlassStyleSlots.GlassPopupItem] = value
    }

val MiuixStyles.glassNavigationBar: MiuixStyle
    get() = this[GlassStyleSlots.GlassNavigationBar]

var MiuixStyles.Builder.glassNavigationBar: MiuixStyle
    get() = this[GlassStyleSlots.GlassNavigationBar]
    set(value) {
        this[GlassStyleSlots.GlassNavigationBar] = value
    }

val MiuixStyles.glassNavigationRail: MiuixStyle
    get() = this[GlassStyleSlots.GlassNavigationRail]

var MiuixStyles.Builder.glassNavigationRail: MiuixStyle
    get() = this[GlassStyleSlots.GlassNavigationRail]
    set(value) {
        this[GlassStyleSlots.GlassNavigationRail] = value
    }

val MiuixStyles.glassTabRow: MiuixStyle
    get() = this[GlassStyleSlots.GlassTabRow]

var MiuixStyles.Builder.glassTabRow: MiuixStyle
    get() = this[GlassStyleSlots.GlassTabRow]
    set(value) {
        this[GlassStyleSlots.GlassTabRow] = value
    }

val MiuixStyles.glassSegmentedTabRow: MiuixStyle
    get() = this[GlassStyleSlots.GlassSegmentedTabRow]

var MiuixStyles.Builder.glassSegmentedTabRow: MiuixStyle
    get() = this[GlassStyleSlots.GlassSegmentedTabRow]
    set(value) {
        this[GlassStyleSlots.GlassSegmentedTabRow] = value
    }
