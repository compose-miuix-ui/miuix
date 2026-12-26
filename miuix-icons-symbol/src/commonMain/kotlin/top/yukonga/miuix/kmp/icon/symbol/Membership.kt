// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Membership: VariableSymbol
    get() = _membership ?: VariableSymbol(
        name = "Membership",
        category = SymbolCategory.Content,
        encodedData = "HJD;RX~XfX#lcoUn,p:?kIU3l;Fq)=Xh^(LV`'[MrYTMoD[ZjDy'+;_9A#J1MP^~[<%DyTg6[>CPN#wJ&![O/Oq%}]X'Z-X}~5omhSDB4#@imrq9t,(PO%<M`h8'8&g:;T7mc!.%3!E~]iJxCPt,+/NR:M,#j7&Hw=:FPsa%*Ey#83))X'5M8:z*d`#0R+sMn=UEDV>X(wiD,~I8Ns43zaWR93h!B&}:x[)#m9%%_(z3kg0,]J[Qa#&F?(OPlS)6f)'Wg6PP(#y30#Y>b)%V+S,<)75Bz<U>Z4'P1Siij037]l:M_.#),S<ib(`!^%,8Hsk>!BEht)xk;[b.QB{jT>J@&-#Zdt73]xOR,B<y_cbU=PC'-C'krK:s)*R[y#",
    ).also { _membership = it }

private var _membership: VariableSymbol? = null
