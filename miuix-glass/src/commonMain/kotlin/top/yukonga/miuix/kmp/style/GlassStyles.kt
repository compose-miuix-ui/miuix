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
