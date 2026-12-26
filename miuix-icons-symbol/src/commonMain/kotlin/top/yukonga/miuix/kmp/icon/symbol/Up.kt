// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Up: VariableSymbol
    get() = _up ?: VariableSymbol(
        name = "Up",
        category = SymbolCategory.Content,
        encodedData = "Hx1jWl!G)x9MU!~E*!b!hR*!Y!0#U-E!@#Ajagxg?&@4'*iDV:!/kg!!0+|dQP#'<:V0sYNF!%&3Tii!Um6R.=[?~(iDV:eU1mUP`9|[K#8;n^K7)yEUwMl+<(}691y:IP@']SO?cRPT6FL*dPu(UE?KyZ.~O[_(NjDP))n1g=1U`(_Q-^l/P~u#w&BBmBE@tY!-&ZjQJkABH&=l&Zesw&!euiZ-6,a?QC%t;1&;)0y9K&Z<B8eFM.",
    ).also { _up = it }

private var _up: VariableSymbol? = null
