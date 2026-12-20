// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BatteryLevel: VariableSymbol
    get() = _batteryLevel ?: VariableSymbol(
        name = "BatteryLevel",
        category = SymbolCategory.Content,
        encodedData = "T9_g{FZ:@WvXz/b4:Y[Vm<QWw]k<vVcwS+}gl*.@ITg2<]V:5MTgD#Gx-Q94R:;4X_Li&PD.'!3'#P%!}%DP<(X9P#^(4m#!(!.(%~W~*(hx~Uq6-Q<;5MR!V:D*#Hg*8cm[_`(3?;:p`:1#ua>!?Omr%nFJ,<?;iHSmbNCE>P;{)!V:'!m,%~1#&s{'5SClG./KNRbUZg'~t,:.&~1!*y%P1!:*#P(N!W'P+!=!#P0%Y)b]LJEQII_,R<r6:,.RK%;[~%jrC:2#L@'Wddv9O%wX0m81wP^%lkyDL#]!66%~I%F.T%EH)jt_:L%SAc2sI~C*66%~}.jrY!3t&sj~?1j~6*f|*_P2TxK!1#^!J6!!H%b94%3K_R!BH#J*J<sgW&))-UGJ&!k.%!mrcQ06*cjW`JRRj7!pSg1!+,SlwF8VYWbn!//#_!,<q7^pV=vDF]Y*hQ?G08CsJ)6WX]t,!sK;C5Eb!&0I@#U-#wUER+8)QTy8[K7ZOx(P*!{((<e6vUpR`GTP5&{(^%,8jr>~()DeJ>:FA/c,skCt/1Gs%(:KdKXZ`x,<n7Gp{j[E|bvVbqDun7VpC>CH}J+TbQd/1+JSdlPLua'PW.(<H7-bpR>FChC)tUK;B5*s-P|%S/5-XuU9/#6H;l!BwPA,NqZ.O#t.#(+K^U[TS'i0`5?_j<0=FypU9Ij^(7DjZ91!:)#(,K5b)WbX0iN1nj*>HJA[X~1!^!)j)7xd~i*BL:J'I8u0,8<s&~n*<VW'%B<]Q,bu<P*!%7Hu,8mx]S7DT@YZLm-ji7,pyha&ky,[3wxtd5qj{91!K&lloK;E4)4iq]w,u[4(QLuaWP&>+G;4o+`kAH|U7P@!>#E-!w'/7,p.@'1=*cRYvrSh1+ISk>9Mug%&9;u0.8|rY#o/W/V-(p?hQ+/hiT'I^~C&;FAE5&/&^%,8jron.]Vy%YPq+/l0V1Ah^+B#}XPqVFV?_!-jL6`MXhy*q:D&OF8uF5kb?**;z)W-tx.k5?emx'qK_sA/h6+:X&h?>UJMRg<1}]L0K>&4n!t2UjniH[E/E,Nw6F&/_!",
    ).also { _batteryLevel = it }

private var _batteryLevel: VariableSymbol? = null
