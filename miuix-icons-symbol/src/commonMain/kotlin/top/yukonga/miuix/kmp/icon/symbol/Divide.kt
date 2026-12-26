// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Divide: VariableSymbol
    get() = _divide ?: VariableSymbol(
        name = "Divide",
        category = SymbolCategory.Content,
        encodedData = "'PI#>.!l!G!5Rp,'Q'gR)6Gx+P0!om%P1!l%,(|K8##P#!8#:.A!@##PkrL~~#D~4#rz-!4#v-@!<#h7{oAjj6#Px#FJ!!_(FJ#PB|bU&h38Y!2.~5Gx-(lKjr4~2P=Q&!-%#P&!4P#P&!-%Du02#vKSQ>CKXZRxHP`4`!z#`-MvUnE[>#I-;w1El0HpUi&4V]G-!^Hu.8&sTS?M'h*'!^GG012hdlUL<cx^:8,tW2^sU(]EX]U-%b<i,1o9l&ZLIbmQ9i^%.1x[ll9MEhH-6w^Ei)B7{jR0m:F-6wHu08}rj#>?GhU&(>Hu081:5(UL?bvV5wYE-*1:5(Y>55V-Qxi#18~rb#Y>6c*WL?CGj7.7elTLAb*WexfQi)x[!",
    ).also { _divide = it }

private var _divide: VariableSymbol? = null
