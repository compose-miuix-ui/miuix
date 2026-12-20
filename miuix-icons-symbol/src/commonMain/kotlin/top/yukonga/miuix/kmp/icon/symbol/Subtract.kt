// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Subtract: VariableSymbol
    get() = _subtract ?: VariableSymbol(
        name = "Subtract",
        category = SymbolCategory.Content,
        encodedData = "%PH##Y?>2F^N<#5-{oSgW95h#!e*Rg#!Y9Rg#!2!T{1j)!qAQ9CO}agPh()QN22!U#h/BV0mzA*PUPB'G;39Z{ZjY>6c*WL?CGj7.7elTLAb*WexfQi)x[<(9?o:WZPx!",
    ).also { _subtract = it }

private var _subtract: VariableSymbol? = null
