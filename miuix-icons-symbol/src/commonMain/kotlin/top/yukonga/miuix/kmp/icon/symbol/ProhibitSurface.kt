// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.ProhibitSurface: VariableSymbol
    get() = _prohibitSurface ?: VariableSymbol(
        name = "ProhibitSurface",
        category = SymbolCategory.Content,
        encodedData = "'~d!x:]4QBO'S(<yq,WgM~`%%~7!yT|A9~A#_-@]U-(!X]!!_-8]g*za`!0,(!X]K+cUb~`%C1@<#!Q7,ycU!!_%a,@q](2!?t=(`_qh_;GxoR`,Dq<(3!X#_(Ob2Qh;I)QRa#xt@/!HO'sF44EVTj2:I!|6YQ|'U!M^8-l{8mn1#*!YBFcs^(~r_R98w:S&DP=%4,8P#id/j/!,->A1[;pU9TsRQ9&&>iE^I)W&XmQEh)0/&*;:I)}.8'L<d/][ZgUQW3#&%;l;Jy4V;;D<U3p+8'",
    ).also { _prohibitSurface = it }

private var _prohibitSurface: VariableSymbol? = null
