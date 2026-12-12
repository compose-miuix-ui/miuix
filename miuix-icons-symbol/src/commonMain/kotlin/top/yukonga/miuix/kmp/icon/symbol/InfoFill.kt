// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.InfoFill: VariableSymbol
    get() = _infoFill ?: VariableSymbol(
        name = "InfoFill",
        category = SymbolCategory.Core,
        encodedData = "lDI#=.!Sx/#l1~:RX&*NBV`U9~B#ua7!hWqR9~B#i-%^j1(!-^!!i-y]D0y3a!j1(!-^)1y3a!c%K1E=#!iDxQ8!b/'!.!O!Bj(!:!Qn'P9!Fy.[V`,s+~/!5h&~)!A3#P18|[#!1!A!P](~.!^C#PxK{s-88E5(TLuabRv]IE,~o9,<N1rM<(5M[[i*Ox#P*!+E_RR+`!Hu2,_!Duj7Ce4(PL{JWZB.f~A)KxPP}-T4>Uk=<.5PO#|/h73psj{84cQ)U9ZR32rM<(5Msgi*Ox#PC(ZBGkH.>#FZV``ti7{oSgA34c+T@!(FH'A!AQV-+E^%,82b4(D0t3)T+wME01+,glE3r!J&J>{JXZmxDT01aP]i'",
    ).also { _infoFill = it }

private var _infoFill: VariableSymbol? = null
