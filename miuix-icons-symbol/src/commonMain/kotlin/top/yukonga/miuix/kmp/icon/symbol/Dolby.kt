// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Dolby: VariableSymbol
    get() = _dolby ?: VariableSymbol(
        name = "Dolby",
        category = SymbolCategory.Content,
        encodedData = "waOh{T#ibB6MQ!am4?*!.s!!c2.sn%+P}!:.1!xho%3~}!p*VJeP&!Ct%!p*NJePxaO!.R&!_JIQxaQ~{#s,.s!!=-!!@</4@!N2OE~(#S_:V&=!K!!!A)rUYT!Sd/^.JjQ9%!!!c.1,v(xRr1t?oUYQ;h#)vu(<L7=?%P&!!!7hO28s-(-B@#h*Q9!!%~=.Kh7-wu+;g/Js=(",
    ).also { _dolby = it }

private var _dolby: VariableSymbol? = null
