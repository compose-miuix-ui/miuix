// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Portal: VariableSymbol
    get() = _portal ?: VariableSymbol(
        name = "Portal",
        category = SymbolCategory.Content,
        encodedData = "'PI#>.!S!;!/#V&&vIDyg*zaLPA(;[u!=5.Pw~A(fMtSHJ7!yT%!fM8TkD9~A#FJ7!yT|A9~A#a-@]0,(!~E4aA.CP3%P4hx#!L4%~3%L4hxpRa9+#f+#P3%:.b!4%L4,y#!P4!!4%P4,y_U3P+#h+#PZ*oD[~9^/6%~W!W^Up0m@.IH/?(~Y!`_36!!X!|WfpgkW9)HiD?'.=9nl+Aj]PH0jU%Ps*}4eV{61%84X+kjOE](]Q#LS/7&L!?;6-_<c&T@O[>(9_z9(!u/X]U&L!VF*1exJ&M>FJ|QzK:s)~+48i8-FBR&/?&s=(A[%~D&?iM^.*i!lG:4~X))SSW?qXd+Dh+!R?d;,*j!+SE0*sB&i=iD{#/Il[)~a2FFS,CB:&%=1bzTQXRgV&5sE%K)t!SSe6t[&*;[I~j'#Z6s)~s/zE5&J!e#",
    ).also { _portal = it }

private var _portal: VariableSymbol? = null
