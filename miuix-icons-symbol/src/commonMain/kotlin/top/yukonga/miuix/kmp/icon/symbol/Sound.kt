// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Sound: VariableSymbol
    get() = _sound ?: VariableSymbol(
        name = "Sound",
        category = SymbolCategory.Content,
        encodedData = "&P`RbU#;');4zW(x<[@!t!R&aL!!S&%~c,3ZiD+~6!qV'P6!o,9r7'tD~~K%_6%~L%iD|!L%V6xh%!c6!!Xq@u)~<!n!Sl0!J!3?#P,_B~>#[(K[!!?'swgklD=~)#b-!!*#jrm!](2?=~A#`-Whq,)!hh!!`-Gh&*A[`!q,)!Z>%!Y+Wh'WYgb~/%84%~}AyPm+gd`h'6}aVS6bZRo7zpIAxaPs2/,IjDQ*XvYmK:,o``/wCGm72p|g&4_P_%!-}PS&9!fE*1+s[Sr?`UUSN.S/t&8!yPG*_<c&V@d[7~0*3h.%7!^E;+#ZRF~.<~HPw&4B?h#6.4aRYQ[/n+;Mi#)1n98'IJ;h^.UM]i9']J{Qb2>F%0^<9<v?Mx&Pt(;ht&&&jQ)1t9>%-*3!!!-%0muPF5+/d)NXY9j*c(%P+",
    ).also { _sound = it }

private var _sound: VariableSymbol? = null
