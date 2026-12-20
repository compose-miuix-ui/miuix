// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Extend: VariableSymbol
    get() = _extend ?: VariableSymbol(
        name = "Extend",
        category = SymbolCategory.Content,
        encodedData = "8{g%TX[1l49@nWeu{aDh0#6,#P:%jrb#oRI:D1Ah[1?Z-^RLrD/!cw(!H4!!e1Dir?5EG*Y@}D*!+#:.^!K+aUie3_vQY?Q1<;g+O%;l&!D2PmmKA[C6sGFlmpf?AR<%:.Z!`/-!Li)11UK1yXhnF5mg|#M'Rgb#iD1~tkjD3~ET#!Ty%~1?LhK*_{1m21`EX7S2)!LH%!MbYZSx#P*!j+)j#6cJt&(Iwgl#A!@#VZKxiPW,2HF=p6Q/F-'wiD,~}/i0`5sG?kBH,VWP@!>#E-#w//x,BEmS/6H@WZHx#P*!G1(<#6cJt&(IMEQ244*P?T#!H4#042uj*#ua<Pk2oDXF|u&i2/0cBY*w1E,~@!bKWZ*EY%h7{ok9R0(cyW7IX0j7&pSg1!1:5UTLh?/X5p5Q()}<<(5MRgl#_<FR63<sh'qKZg&!2!,,k>qKCEz*mnO/-*v.4(PLua]Q8;+Gr2Lp3l1DdnKbNTjD<,=:7%<!OKm+PJL]m+pU6R%6|rg~*!A!@#",
    ).also { _extend = it }

private var _extend: VariableSymbol? = null
