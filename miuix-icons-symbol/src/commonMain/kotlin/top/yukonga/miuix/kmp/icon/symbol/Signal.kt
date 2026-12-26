// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Signal: VariableSymbol
    get() = _signal ?: VariableSymbol(
        name = "Signal",
        category = SymbolCategory.Content,
        encodedData = "'!e!o%|3#Y#l!G!50vD~[hYE]('PK2:.C5UP%P(#%~&~_4^U&~r&^UQT4D](;!&k8?RP5i:.+~)/jrB5WP%P(#%~&~_4^U%P&)%~P'5D](;!&k~a^P5i:.+~~):.C5UP%P(#%~&~_4^U%PP&:.!,Ff:.S!8TN[{~5i:.+~x&:.C5UP%P(#%~&~_4^U&~}!^UQT4D](;!/?nhu)(>_R.8|9=(:Mygu)@wRF-*,Yc>T>35F-,wRF385sb#81*F(*M?GG.85s5(ZLAbFSDWNFi)w[4(ZLdKXZPxuP016sj#S0dKXZG_ZRj72p{jYL?bVSX[ZRl0-Y<(:MyPW-QxqPl0[p'k7135GZ*ZCGj73p@'`Lzb*W3ZDu=4B75(ZL~bYZ_xfQ01aPH'>?dKXZ`xY%n7Gp{j[E|bvVX[,<n7rMml>MGho+axjQl0OSmlwD?QHZ5w@0n7Fp'k@Fnh>+4Z^%182V=(?MEh_+@wsF01B7elXEbKG-6w{F38=sK&>?@#o+Y[Hu08",
    ).also { _signal = it }

private var _signal: VariableSymbol? = null
