// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.ColorPicker: VariableSymbol
    get() = _colorPicker ?: VariableSymbol(
        name = "ColorPicker",
        category = SymbolCategory.Content,
        encodedData = "B<ykQXrTdlh;:c+6%P%#d*A!LP2YrnNR7!JmAYW5W!6*D5rI6eGj+:YE|U^QDf80!OV{jkNC&#<P2!=.-+kg{g?'ObEamK_9_7E5i#x''by'u,#P`%D5l_-%#PTPsY|/_.Hmpr_bo%A?YQR,LXF%@0z9IHi:q#e,uq3t(sC%.1!;z'2mcRO#jE-+(S#i/!qUQQ'!8VX#T2ogH#r6y<n%hUTP#!w!_&4@j_B>N7j?d&uDH#>.1hnU^#VVSYgu!h|--Y<(YG#]H*Amsgi)s{:>7M8s9*'&s&8,7)`RV2{JeS|K7t1+PSd9&&&091b]ZF@.a!Q^L1&vO'vMX4JW7!*0X4C&tto1NbfUhP#y|TlXQ%>4h+wi8D{41UVMW;-7jj7kr6~hk.an[ty3Rg#!*!cJ8#F0)4F%)6!KqR.;zEE6{o|;i/sP1)|Y6sm#K_uip1r?r)wY^Er%)V:&)6FJlT(;]#&0;p}i5?BPp%TJM%c6Rg#!*!/IBF+1:.z#j6~9%!N0bby'jrjrH6*_P<|:BP?%Q5y]}.M.F%]-_s&*TJi#+1yrE%s1<ycVTX3h%)L_Aj(",
    ).also { _colorPicker = it }

private var _colorPicker: VariableSymbol? = null
