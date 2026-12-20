// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Description: VariableSymbol
    get() = _description ?: VariableSymbol(
        name = "Description",
        category = SymbolCategory.Content,
        encodedData = "lDI#O+!S{FiVv9O'S(<yq,WgM~`%%~7!yT|A9~A#_-@]U-(!X]!!_-8]g*za`!0,(!X]K+cUb~`%C1@<#!J#f#TJt!b)/?Q9S,LXRg('t3ITs=;[)~,!-h#!(!;3@,&%@@'P6!~?eY6!r!p'1!K!a#j6K!*:E/7Sh:p!gMYj9,.#|+nkCt]4mU-P},>:O%<!-Qd):?TPY'xd<io=t~K&M>sJ(WA[U~9'O[(#<'LP%iX>5KESJ'iP%!J<v~U!N0i45S@!U/0/#lpG^;u3[QuDv9'!0/.*OXc<=1;;&S!>WS/?wVAFZsb)RXmi3?cP~+)-#03,?4zjK>yJuV~Y*s}4b9S&3?#P`%zYjr@(.7qh,!)V@#-!K!",
    ).also { _description = it }

private var _description: VariableSymbol? = null
