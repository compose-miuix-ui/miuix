// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

/**
 * [MiuixStyleSlotKey] registry for `miuix-preference` components.
 *
 * Registered externally via [MiuixStyles] and [MiuixStyles.Builder] extension properties so
 * companion modules extend the design-system theme without modifying `miuix-ui`.
 */
object PreferenceStyleSlots {
    val ArrowPreference = MiuixStyleSlotKey("Miuix.ArrowPreference")
    val SwitchPreference = MiuixStyleSlotKey("Miuix.SwitchPreference")
    val CheckboxPreference = MiuixStyleSlotKey("Miuix.CheckboxPreference")
    val RadioButtonPreference = MiuixStyleSlotKey("Miuix.RadioButtonPreference")
    val SliderPreference = MiuixStyleSlotKey("Miuix.SliderPreference")
    val DropdownPreference = MiuixStyleSlotKey("Miuix.DropdownPreference")
    val SpinnerPreference = MiuixStyleSlotKey("Miuix.SpinnerPreference")
    val DropdownMenu = MiuixStyleSlotKey("Miuix.DropdownMenu")
    val IconDropdownMenu = MiuixStyleSlotKey("Miuix.IconDropdownMenu")
}

val MiuixStyles.arrowPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.ArrowPreference]

val MiuixStyles.switchPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SwitchPreference]

val MiuixStyles.checkboxPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.CheckboxPreference]

val MiuixStyles.radioButtonPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.RadioButtonPreference]

val MiuixStyles.sliderPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SliderPreference]

val MiuixStyles.dropdownPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.DropdownPreference]

val MiuixStyles.spinnerPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SpinnerPreference]

val MiuixStyles.dropdownMenu: MiuixStyle
    get() = this[PreferenceStyleSlots.DropdownMenu]

val MiuixStyles.iconDropdownMenu: MiuixStyle
    get() = this[PreferenceStyleSlots.IconDropdownMenu]

var MiuixStyles.Builder.arrowPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.ArrowPreference]
    set(value) {
        this[PreferenceStyleSlots.ArrowPreference] = value
    }

var MiuixStyles.Builder.switchPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SwitchPreference]
    set(value) {
        this[PreferenceStyleSlots.SwitchPreference] = value
    }

var MiuixStyles.Builder.checkboxPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.CheckboxPreference]
    set(value) {
        this[PreferenceStyleSlots.CheckboxPreference] = value
    }

var MiuixStyles.Builder.radioButtonPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.RadioButtonPreference]
    set(value) {
        this[PreferenceStyleSlots.RadioButtonPreference] = value
    }

var MiuixStyles.Builder.sliderPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SliderPreference]
    set(value) {
        this[PreferenceStyleSlots.SliderPreference] = value
    }

var MiuixStyles.Builder.dropdownPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.DropdownPreference]
    set(value) {
        this[PreferenceStyleSlots.DropdownPreference] = value
    }

var MiuixStyles.Builder.spinnerPreference: MiuixStyle
    get() = this[PreferenceStyleSlots.SpinnerPreference]
    set(value) {
        this[PreferenceStyleSlots.SpinnerPreference] = value
    }

var MiuixStyles.Builder.dropdownMenu: MiuixStyle
    get() = this[PreferenceStyleSlots.DropdownMenu]
    set(value) {
        this[PreferenceStyleSlots.DropdownMenu] = value
    }

var MiuixStyles.Builder.iconDropdownMenu: MiuixStyle
    get() = this[PreferenceStyleSlots.IconDropdownMenu]
    set(value) {
        this[PreferenceStyleSlots.IconDropdownMenu] = value
    }
