// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.CallHistory: VariableSymbol
    get() = _callHistory ?: VariableSymbol(
        name = "CallHistory",
        category = SymbolCategory.Content,
        encodedData = "'PvSd/FVuX[Fr+05#5H6a/bJ6]Of6_W~rY+~P/pQ,~MP4(v5Ta_U_94#l75=_UpDI<Q.1Pt3=.p+|u>k/8Lm<SCDh?Q!<#8:V^JQ#]U~acC/{%=sZFRg{]c2J;)4P,z+QYoD';=~U9-~c#`ZT9RPOj?lb5wUc:=&b!F%)r.!*&%=ZPw*QC195nu3w%r6Q9&!LM*!M%Q9d!M%WG<2J>#w,#y4Xu]w!!>!/t(~0!.#h'kN8#Xu(!X#`/!7Vkz3x-=vK+n9j#P.oRV9csL+sdQQe/z9DS%;;/d)A?X#0,MJ=~O%{R?hsFLm7P|6ZRm7a_xk(;V@+[`nS/O18S)<-/,*k.4w(uM7bPVUfIKxrR<!^xjQP2?Fn7<pcjzKm:;*f58<P,bS?BQ[{#b2.LGG28*/[VkWl9K4I;?2IC'y4(^LU5G^z3^Pi/Bs_%E:{VYZQ_fjC6Hx=nt*RPm(P`QE`.07>=hB*y/UJFX0*7dXe;a4fxYQz:aP;.J.`R/1BVxZm((;x2dp[>zR5!E!d('hc&58YE,+Ej4#N1tj:>5Fqg:#id=~P%`+9QM%&!`!C!R&0m9Qj=F.`(7s?'CA<y(W?8NFe0]usgr%(V2Y,be#i0LPSS0?)!>~*#`+uP#!3!/!(#c6DP'*6m@#.",
    ).also { _callHistory = it }

private var _callHistory: VariableSymbol? = null
