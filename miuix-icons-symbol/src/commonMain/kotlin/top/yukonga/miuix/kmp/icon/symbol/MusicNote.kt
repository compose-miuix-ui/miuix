// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.MusicNote: VariableSymbol
    get() = _musicNote ?: VariableSymbol(
        name = "MusicNote",
        category = SymbolCategory.Content,
        encodedData = "0?d&y/K1s/Hx~gm'Q*(<*#e(FP~y|[fw8MaPB)w(Y#3F%E3%>!,4%~`%aaU~U%iD4~-,@.^!a%xlS!FJ)!@}#P+~UgLXZ&zA!!VQL/rMAP`'L#_i5McjfB<y0Pi#1Qm~}.~UuP5Z66!Cn&-i&*.Pv~|'Ch^(A?k%F;#2Gnv=fh;+-fzr}'c[U%83))OR`(!!#P&!iJCSZ@,]-+4p3;N0HVEVeX5QA(?7cjqBS54]B*5uq7{MO:Q2_(x'4S#io+~dO:}M1Gs5.^>vW>Y:F(8Dmy3Y`X(iB/f+h:3%>mDPz3W!7~f(J:G*7_8#?.kJf@3_u._+k|iu;Ad[TV/b)^D/6E'G1,R[!",
    ).also { _musicNote = it }

private var _musicNote: VariableSymbol? = null
