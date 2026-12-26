// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.NetworkDiagnostics: VariableSymbol
    get() = _networkDiagnostics ?: VariableSymbol(
        name = "NetworkDiagnostics",
        category = SymbolCategory.Content,
        encodedData = "&P.%LJSE!-:3ECOs|A;jgGmg_l{o|DY~_&h[A/wdQ9i%:.K;d6E[@#^-(]q,(!UM!!)-gJt3)PR~]`2?`!33t3US!B]4@}|o`9O%T2(D2fI[b~]&/K5-O(,y!!x'IbQ9L]@(<iEEyY6MKP=#d37'[xg:W,{6iG~5?.`!](X#b)c6sDu!B(bM8TYG7!++v98TE5t!9QP:Xm>U?[%~n+O[&RZ4bU-P((8@MX)bm#(!=1<iX-^[#P:=j9[+%i:FS2zgKSp*H4;QOTK/J~~hLt0,-&zj(69K(TXqVFE/V!Q^%0}Gn=MEL4wP]QD]6&M<Tj08-hr)rY/tf).7H<G72m%P|%MQf0w6Sgp*!njTv=:.)/_+1jR9/EI'i@#0**S.V~#/44vPXn8:H'4!8]~(@?(##/6s^~&!H.uPp%0&^%",
    ).also { _networkDiagnostics = it }

private var _networkDiagnostics: VariableSymbol? = null
