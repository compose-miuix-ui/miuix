// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Switch: VariableSymbol
    get() = _switch ?: VariableSymbol(
        name = "Switch",
        category = SymbolCategory.Content,
        encodedData = "kD{Qy3!,#YI4AbTS7_Yh`S]((P66iD=.-s!!U!FJ!!>(5M#PH&Rg>Rz3RgK!t3jr^(edh!Pp1mwDc#P{Aj)!F'Rg)!xuQ9*!=>Rg^4yJ%PW&jr'~iN?[F)J[pgY%1n1`5m*&6:/?d:{MT4ZZSx]P]-IEt&;8MnWZ]x-jm7=pbmWQzh2/(>v0789@I,+k}(qUm`_F<-'y4([LMnXZUx'Sy9bpbm8_V]J-8^QIuFmU#S`N0:I-/wAE<-&sGRaLMb}Q@!Kn.U@!>#E-1wGG/8jr*)tPBcC]z(Z%t72TEqjd[9`(SMAQ*!A!MnWZdJY%h7fp@?EM&in.yNv0h4~s#XtF)KF-V#v0/8vr#!",
    ).also { _switch = it }

private var _switch: VariableSymbol? = null
