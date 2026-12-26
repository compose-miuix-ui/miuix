// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Cleanup: VariableSymbol
    get() = _cleanup ?: VariableSymbol(
        name = "Cleanup",
        category = SymbolCategory.Content,
        encodedData = "HJw~08RpvX<GK+,|{o~^~5r44h~+FJ*n:'qiR8[!WW&~r)<y(7)YR9*#t3'Paq;[+~Z&jrt2idb:^&Ho)b1W4]72zXq:&/&Lf-r4;[c6a9~!!(zUh^zg0i/Ey6j:B':uc&EC0#K+^Uf9X29hn(]Q[;x3:4o%6?Q~L;Z26#-U{,z~c&d@|;c6mg,!}-d+|g%(hb6*'WR.**ngAQ!(l?yTSC7t4&[<t;53eJ)TLQ;[;'{9KSK>^?uVVqJsK~sG=Es,oruPq1j?('7F}Dc)NXZg6F*sT&C?fQq2'Sh:2*X:]+q]xh`/@.vPm!p+@<w38sh'3Fc.`(>P=%/8#PI#n6f~)#}%h/E0A.N~n1gJpRI5Z:m+(",
    ).also { _cleanup = it }

private var _cleanup: VariableSymbol? = null
