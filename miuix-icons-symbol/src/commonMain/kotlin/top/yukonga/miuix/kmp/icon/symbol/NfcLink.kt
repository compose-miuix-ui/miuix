// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.NfcLink: VariableSymbol
    get() = _nfcLink ?: VariableSymbol(
        name = "NfcLink",
        category = SymbolCategory.Content,
        encodedData = "%P(*#Y7@XF!5L^2kf5RoqU&!q,&*6!m(h@r)_iP22P#)rGSg*!1#_kz8[EczA<-!LH&!N0Po;[A[?FcU@!BV#!s>k1ig:Tk]h[k#b!l+!!w'%~^98{f[8*mCtFP+?:2.PL;[=18z)!x7q,I!+[t`Q%RR4?jg@.[~#!'![!%Q`(i@7OXT%!)r!!}Q;6f^jDg+ME*!*F!!a===p_]V]_k]1E4~4%iDL%5M0PSz.VIWGBQi0+Q7iD!!`!ePt,vrn~:'/SkgO7U?ITt=l/@/N+XhH<`9l#Bf-v7&0)|Sr?~Uu&~Asg%!A'(]y'K.a#j1=?:QD.J:c)oRj93,c(%P31J:G*1_`h'63bkQ[24#f!GMGhM+W[2&B<U9#&9W.s8&OPZ)2*KKVZA{x!gSW@`[G~f(;hX'^+i#N2}DI#|,gs&*^UDPt,B.6~(!V<y#Q2bxjT~H5Ev&V[4P58oJnX._f9m#=1K;y'DV,[hdfjW&^?}is,q.eSW@`[G~f(;ht&#&jQN2}DI#|,gs&*_U4Pt,>.6~E)g.s&~A.:u,nrn~:'.&0h)6b[]+wYR.1%)4bQ^(Ch;.EcR_|:#hxRr1D4t&~Asgf!A'(]8'n(3;j1=?:QD.J:c)qRY9j*c(EP21J:G*1_!",
    ).also { _nfcLink = it }

private var _nfcLink: VariableSymbol? = null
