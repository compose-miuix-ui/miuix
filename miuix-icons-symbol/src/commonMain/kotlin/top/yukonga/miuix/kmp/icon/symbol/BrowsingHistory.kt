// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BrowsingHistory: VariableSymbol
    get() = _browsingHistory ?: VariableSymbol(
        name = "BrowsingHistory",
        category = SymbolCategory.Content,
        encodedData = "6?ch3,?~Di,1JWEi/;f;!/:7^_7%:kSt28##H*OSXkbJb+[[*'C[[!E):.ap7{2~'#h*a]yTUgfF3F+G89n_rDMEuo*GI#F6ua(!U9]~%7E.EO6)_g~Rbh(-T@J[ZhqRf98#n3YQY%~U!!L++P|tTg!Ff=h;W3&BY~)T)*%sQ&|'5f#Py3M~9#a:V~Q2;~e(OA^Avg[|oBM%x'R.#!DD&kB#^+,iO`*!Li!!b+<iO`+Pc~1%H4!!3%#Pa!2%@4~v#!H4!!3%<4~v{A3P*#b+#PY#|D3,;[#P%%Rgn%|3Q9+!)!hx#P(!S1ttn%S!3S*!9!u(A)!)Y#CC-!g:'~7m1|!!^+#PJ%2wX~Ef1%^5Ajml~RI/<P%s[R}~Tg+~n!x'lDA98tGsh(hBzm8R!nvVzY`[f0G1S<)#O[i#z3ZgE~+*4]w-v6=iz,KEc&O2Vgs&L<t!R&NyB&-*T.s)5ZiuD<{9nSV51j19a(*P#PR9%~1,Ym&(j>S+r)D^swmD%:wP:1s:x-x6-^K~:!hEw*CcFs+*Nb%U{MD4WS)7T<<;Q+S9s!K&k&>3wJ/Rn6R:w-)1R97!y!Y=eCguf;06<cr]i/x._-o~kRm7njuS>PQE!)tR/hP+N<R9A'IhV*(WmDO%rR]iX@(,F*h5Uvp?`(FPa@@]-+*bX#b/hU]inK8sBR:Mj~_%J5X]|.,~8P1%v9oRz:*s3&M<)QV-Gxs>_4xU3SeUvQs25SGka@)tZ_EC3sF(-Na#(=p?AU}9pSZAldH:=%#c!Ywk}DJ~Q###x-W+tg+!o+9j5364`R38)E)#N+Rgn%ag^%n=Ns{-uj~=wFB4WP:1B:c)U+v~)#6_(#d;X4_UB<f9i#)1#iq86ytVAF~D1#o!V_M10YU%G7Nm#S78D]6-.pOhS&1?9!",
    ).also { _browsingHistory = it }

private var _browsingHistory: VariableSymbol? = null
