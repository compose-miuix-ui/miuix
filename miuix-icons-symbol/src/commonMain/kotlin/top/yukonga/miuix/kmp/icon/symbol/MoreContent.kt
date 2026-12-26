// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.MoreContent: VariableSymbol
    get() = _moreContent ?: VariableSymbol(
        name = "MoreContent",
        category = SymbolCategory.Content,
        encodedData = "1m=%05#5+l_Ur[y-*_Q95!8~EQ%!D,!!cg)!8sM(.!]#s&#PH#g*](5Qa'iD#!48iD&~5!L{@<(!mK!!m7f1l>;M/h)*[x9Q38Js>%u=Gh{'PFv^08S46UVL{VWZYx,<m7;pfi3=dbKTdJCG/8'yc>QL)b0U0w-Eo7Zp(hU7ObLQC*-jk79v=U6MJ@E-1wGG/8rrN~]-,sN~u%`!",
    ).also { _moreContent = it }

private var _moreContent: VariableSymbol? = null
