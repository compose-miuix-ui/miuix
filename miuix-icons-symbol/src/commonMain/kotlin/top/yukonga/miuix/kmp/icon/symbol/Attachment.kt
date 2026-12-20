// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Attachment: VariableSymbol
    get() = _attachment ?: VariableSymbol(
        name = "Attachment",
        category = SymbolCategory.Content,
        encodedData = "^(o(sX(in=SE`;IQB[2P+#=h;!*IzE&#>+0#&!UFG/3,i!;/Vt.1&hN7s#L({KH#9AE~~fmyWgy'.#^E=P}rI%I6R__gs1IJ)ZA,bn!Cdebgrw&!%+:dIz_|%~*.33#:5!o~z3#PK'OCH]-~>F>V=U!pDrlZ)PLGHxJUINw*_*}#Lit8B,fn_BFyKNvMr-_2qC_va!^cB[aA&`%:4'>@5V3%BFT!qnph)!?I(u-1V?5(1KuJ9W,wH]U2X?[&VL4V:W%zksw,X?]SQ7n)U-.pC;'6,s%Pz8VVIWIM9%h7jX.=}FSb'PNM?;N1Kp};A39K*T)E,<N1k<,lbNQ9`(?_IQ)!zNT0o1X?bT}M/?0Uu]T]+~SMp;N1k<;><MmD?(?_.F+~BPh;N1HB]l;Ml[H*Sxc:52k<6=:Ml[I*nu)Q2+k<6=682#gZdn(0c5vuSg882]f!+-xt`5)VN==F[E*'.-80o2uaG:i;/n4VC1l;N2kDAPE(57H#o%gJ,X{3B~k~z?TyV-0mw:o17b&~<-w<6=_@.#h-hk[/N1",
    ).also { _attachment = it }

private var _attachment: VariableSymbol? = null
