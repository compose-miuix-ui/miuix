// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Online: VariableSymbol
    get() = _online ?: VariableSymbol(
        name = "Online",
        category = SymbolCategory.Content,
        encodedData = "waJQf(Rj!/ESQQN'K(,yK+WgK!`%jrK!q,zaK!`%:8[;>5-!l;#!:8K;O2tr@#WG7!XTkDgg_%<8K;d6-!1)b3O/(~/!b!S;_4F4?`C5@.]?T'Rg9!D/WHzAw3!5FJSgV!T_Y4x'7/.RC5S!n%=5;[jT2FAELU{Aag>##{+P1%:.a!2%<4=v#!@4!!_p%8gkGJ0PX.I[j'p]c.-#<St;%(X:[+#iq]]4oU=P2*Vso%r(C;].6M-~C!M#g:53#V9#g4HyqR`#A^[.AB?'ME))pXSx]Pf/l[^%K+iD#P)!4:-(i@Kt{.&~!!k#yDN:r%4&Qj@<h9)'nN@]P7#KtQw!sP-U#4';@]R+a;A;91l9{1eVbR')u<S9mm<(5MRgf&Bt-ER+#KK&e-@#U-}ay#.8jrA#Y>GKwSW.%jI*`!^%,8(s_U9MI[f&BfME,~I8CG32qM4(PLPm)Wdu@P*",
    ).also { _online = it }

private var _online: VariableSymbol? = null
