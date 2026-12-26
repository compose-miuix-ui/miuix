// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.CloudService: VariableSymbol
    get() = _cloudService ?: VariableSymbol(
        name = "CloudService",
        category = SymbolCategory.Content,
        encodedData = "kD`RIJ`;sJH09)5a*Ba9*#j+Az&*<4%~.a:.W~]NB[V~B^*!Li!!^+gkO`*!LP1%i4!!52,PS!RgYgU!6%A9!!4%!!=P3%A9'xva_g)#FJO!!!A!@#SSXG1~c~e%@4XT#!2V3SoD8!CC0m_gzd&,#PP!uc|k2FoD.CAjR9P'b+~5ddT[)*Xx5~;'N_u;c-=/1)[@EEy'](<i/8@sy'O<W/A){%`h2,F46*ok~EY3iM5iV+=/2V48T]5-wx?RRC[/l*]19ItF}UxU?a{JySN!;z_XC8^9I*D{Zgn*y.u)f`P]+#21n~3&!!2:n+[jd;[-U!AQJ#ggi#-!4yLX_gy#T2Y?.%E5d[j#X+1Qm78pOkvW:yzPG4ckH=:Hf@g]>.-#?b+SL7",
    ).also { _cloudService = it }

private var _cloudService: VariableSymbol? = null
