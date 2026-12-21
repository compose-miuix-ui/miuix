// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.XiaoaiMemory: VariableSymbol
    get() = _xiaoaiMemory ?: VariableSymbol(
        name = "XiaoaiMemory",
        category = SymbolCategory.Content,
        encodedData = "^(o(.;]4Rj!/x=,ynd2P_@;!oU9#T]=!A#Y1lloRX/M>(E#!+![~xh)!3!w{5q>PF#p/gk*vfOo67E|[O-P}q,M4!!d-wR2?@#A)#P1t86||jr,~6}&_2~B!dQA8hCiD`%;y^9i#M1VkQ9Sgo7kHSm3!c!Nw895#T(?OUn)dD~Q9&!l@QE]oIQ29f^Ix:IIQo,.R;_Hi(~QxPiW3,&Y#}HF.n#')*&,8jrA#HArbrR@!Kn7WA8Y%h7'pA<zK5/l'tN@]r7Y(4(%NQbLQ@!cyWWA8Y%h7/pGk?Mqg&!l(D#W-`x3?}(;N:jj;l)uVB8Y%h7/pGk?Mqg&!#-Khp%A!@#VZN+<hV%e4''21R:G*A?^%,85pl>tK>PE&@W//M~5&D<h7{oyh,BMha%A!@#h*h9^%,8krsQ&GPy@U_gK;T!7b*PF/Dell6MRgq%?_eP*!9;GGo1`P4(PL!bKT3Z,<Z~Q.XgZ4w.i'%;`hU-GxaP52Ipyh1!qM>k`->#E-~vJ.v%:Y7?E:75,[J#|sj7{o#",
    ).also { _xiaoaiMemory = it }

private var _xiaoaiMemory: VariableSymbol? = null
