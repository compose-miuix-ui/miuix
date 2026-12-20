// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.ControllerBatteryLevel: VariableSymbol
    get() = _controllerBatteryLevel ?: VariableSymbol(
        name = "ControllerBatteryLevel",
        category = SymbolCategory.Content,
        encodedData = "kdK#>.;!A#OX#l!G!/r/QT#G|4<I2G;!r#W+Gh6{SgD&Gx'P)#W+%~B!P2!!U~/%(4{N*_p!{N)1_g(#Gx+Pg*kNHD~.&P2!@0!!!;.y%Pm'!!&PuPGx'P_);[y9z{R9m'%~O!FT_U8*+#:.(!5]d+Li@<`&O?zA^94]b+#PL!&0Qit3@.z?XutFYb}#v-%~5^?.%~;[d2[|jrEB2|#!&%t*jAg`Q9?!uaRgX3zASgy#RgK&VV%n&P&!5!#P%!-!UEt,:!3'F*{o5%D0^U#Pd/:.&~9!PcuVJ!.#Gh_(oDT1M!a#1Y(!;;.1I!h7!!K!Gx(Ps*;[i007Sg=#/?6-;!<,!!/!#P%PK&%~0'%=&!/'!!R!*Z)1>.%=6?-Qp%z=yD7-Zx3;;.-/vV#Zzr-1V9_%Q71KES%>lG^;,b+&WEuP+*`[U%N7wm+VpI|KQ`/ifQ,1tr#P%!!!~96-!7'k;FD:0(w2R&/?D.PR;?uPvS6!E!!!](j9S&vKv~Z#7!*NKl8?r!1j1?JPD&#LStY-@bKSO>84+Qy%B:#0e6dgw%sPr)`NqDi~r%n9!!'!3!C!f~n%B:}(e6d!A)ua#P^47?qR0B0i&0yu&k3?JP5!n!(&K;:.p9B&h=yDJ~`#R.f~n%f9X4HJUP3Dvb.XVj1^5-vu(<N7DmkQ71k:6-QxuP-*x[=UCMlh8-wu0<N7*s=(<MRg&!L5t[(~t=&F9--H?'ME](1RFMCh&!*;1EN%T+l!2&|A6:**b[''&I[[i~1!R4iTFC1E4&F[!!#!!!lUCSm=zEg0j6Sg/*,:C&vK9E6-XuQ9R+Hsz#2!x[<(H<(#s,,s^%38Fsy'mU@#6,Kbv=7Fq.O(rNCtt,-sE%N7#yyTNJ=Q7-cu%~W-Y[_R.8|rd&vKd[5&vu(<H)v[,(_@W/V-Qx_RR+mm=UDMEQw-A{(<J7Hm>UCM!h:'",
    ).also { _controllerBatteryLevel = it }

private var _controllerBatteryLevel: VariableSymbol? = null
