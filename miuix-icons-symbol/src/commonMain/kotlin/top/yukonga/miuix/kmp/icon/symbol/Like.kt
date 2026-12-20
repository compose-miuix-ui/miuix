// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Like: VariableSymbol
    get() = _like ?: VariableSymbol(
        name = "Like",
        category = SymbolCategory.Content,
        encodedData = "UgGRF0{6/5j{&UPhfG0!`!@%4iS!]%~f0,vpyGg*'Pe2a]6!s&g%<P{9;'2.|W/?)P0%-IR?%(J61,(!I)qmC%p/T@=!p/:^;&]i,!w6l_d6S!n%FJW!n%|3S!Gx#!:.B%K(#PS%*JBwt3;~x'wU@#j1Rgelp?hb`~a':.%!2=am]Q|KpD+%LM'E7hk##@&!b[C,Ets.d(Q&okL0>#FZBw-jL8@M.=TLuaVS_j]#()4eSg%4fhE&{(u0,8ig,(lK;[+T?wjE,~z(ZR.+d!oRX9[pSg_LzU6SvUqP*!vG_Rn*,,m(s!aP<(L<@#rY`u;hE/3pSg_LU/&-OT8ud6!yLS9%_.&~JJ`[y~5*}P4&@!v)7ZwUx;q25!VsC)oMSl4K^U+T>t:.,~h+)<G<v[^l.L5G,4tQj037v[/U3D-n'Wp6}#o2kG_=cBbU}1T@y[.0ZSOk,6Mhr)K5%%33uJ#",
    ).also { _like = it }

private var _like: VariableSymbol? = null
