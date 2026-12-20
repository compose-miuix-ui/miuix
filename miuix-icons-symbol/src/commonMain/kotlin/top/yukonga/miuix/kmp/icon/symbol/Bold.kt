// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Bold: VariableSymbol
    get() = _bold ?: VariableSymbol(
        name = "Bold",
        category = SymbolCategory.Content,
        encodedData = "ZGUii*PTlx48+Q?%SI6B;!i!0XI#i~5TK!T)Q9V!](/~<!.#-1%~.#:.=P1%990L[EC)9P&!P,K+xa=~C#p-]iN2)!g{#!/WP#L(%~(!.#xQ[k!!{#?`oCprW~oCkrC#!!PLva&!B&eP{A&@(#ua(P)0q3U~t2kr=#iD4(?,AQVZlr]PH7qr&~C(ZB7kH.>#E-FC[.?&kSdlQLuabRu]IE,~}/CG38jrI#d@Khq%A!eyGWf9Y%h7Zp5(2!>V<()B@#V-GxaP321pSg_LyVWZ*EY%h7|oe;VLua'Po9ZR32rM<(5MiD'!n(i]U-Ix#PH)9EY#2!`!_Ro7{oqhGAtb&S@!>#W*B8^%,8Jsml1!qMc>DAcyE-~v|[S2yr&~38`!",
    ).also { _bold = it }

private var _bold: VariableSymbol? = null
