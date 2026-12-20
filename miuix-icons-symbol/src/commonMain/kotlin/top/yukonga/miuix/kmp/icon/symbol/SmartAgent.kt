// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.SmartAgent: VariableSymbol
    get() = _smartAgent ?: VariableSymbol(
        name = "SmartAgent",
        category = SymbolCategory.Content,
        encodedData = "nrI#u,@P!;!/tjgVZ9^hl#T8%=0?.PB#ua7!hWNX9~B#i-%^j1(!-^!!i-y]D0y3a!j1(!-^)1y3a!c%O1E=#!d-:o&*2Pb~_%_J!!b%%~A!A#o6Wh_U,~A!0m&!>s]iT9BPz'jr`!rYpDb~z'ZJosd62!~UUgRPzK;['~;##P'-~]jr)~Otjr)~S%:.L7/:%Pt&Rg8-*_Rg]!;[,<l0@<R99KFJ&PS%:.L7i?Sg8M2]G-*wiDC(j<qh1!`P5Uz?eyU-Gx6:o1zr&~_'|</k>,>#E-h]-^-8jr9#d@KhP%A!MnGWw6Y%h7%s5(VLua'PaCjE,~*EZR2+`!^%,8kg<(5M%hH-/wiD,~aCjE,~*EZR2+`!^%,8kg<(5M9bkW]xaP*!p9zQb(`!Hu-88E5(TLuabRe`IE,~o9_RS2aP<(5MqgX**wiDC(YB?kd->#E-W`dt-8jryh8?>P%!-!LP8#-!^M&kC.r!J&J>bxr)rYVs-1_9#!(!f9f~%!:,;KqR6!r!y<3,r!J&",
    ).also { _smartAgent = it }

private var _smartAgent: VariableSymbol? = null
