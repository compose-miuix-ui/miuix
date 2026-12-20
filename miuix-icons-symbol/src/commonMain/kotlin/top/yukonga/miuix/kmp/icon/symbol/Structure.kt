// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Structure: VariableSymbol
    get() = _structure ?: VariableSymbol(
        name = "Structure",
        category = SymbolCategory.Content,
        encodedData = "[G^iy'ag!GRyfZ@vbu2!U!t3z#e#++b)iUf%N2%~.!IA~y2iXJ&PtDW2F'RgKAH>6JO2atBNddTg&'FJf]U4v#e#*+62^(~aL+#PQ9~#X2Uf!!]3E5P`or'#((1b6{%!{c%~0IoF?(Q0Vc7h]9h#k)!Cq,cg&~?(P0gc-%QJR!<?+QO5hd~vQ9}jdlfLsc[Tqy5^'HvRK&W>eLxWj.kR7,3hnlJMVP;[:Pa'+>Vj3>PVi:[-Xx>w~&a~)jS7zmbT}1!dFZxq)P~AZJR#p;9^*!SSfUXP(0njX,w{ll>MQhN+Y[8<{:_<%n8TqDm#K*,t&/k?5(]LtbvVzNlGU&o!BQ01>VmljL[b@5|Gu0l7+qxk=?1tP/TxW'4~S2H[P#RE-n@!t3%",
    ).also { _structure = it }

private var _structure: VariableSymbol? = null
