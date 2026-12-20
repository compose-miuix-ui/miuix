// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.EarthquakeWarning: VariableSymbol
    get() = _earthquakeWarning ?: VariableSymbol(
        name = "EarthquakeWarning",
        category = SymbolCategory.Content,
        encodedData = "+_a'lT8pCG=G480`GJFR)!,0#P<!G'2F!!.#]H#!O[#P5#;[%!&;{Dp(o]@~'Q2b.>y43e2:1'[bZQ3b{:(!F%#P%!f=iD~#)15FU-lD+~<#jr&~x333ZoO2/~MPh6Vg|'TJ9Py#*s&*d6XPo+fGcg9,aJCPT&O?GWkD}P[;FmNB!wtD<'bmUU]Z5)[TI?p;d5i_0?1PJ#y00LU0*/Dh!;H)WE1))IJ&bBjxY'8PL#p+bj@<s84VH'HC+h['(Hi<T9'b4!F);Ef=2?JP`%e@&s'~!;jr/%v(Q#lI/?%SR5G;%0]X5P<AAbaUF1-jn7SS0?%PN#I-GwRFc;<).S_#';G*#EHu-8hJU(9ax38VDwFFy9Ceel;RB@bYVcq0h75q(phb6@7P/IOtf0iu}ii6/EO%lGAQt,(V&k/8ZP&!j6+/(W;M[h].",
    ).also { _earthquakeWarning = it }

private var _earthquakeWarning: VariableSymbol? = null
