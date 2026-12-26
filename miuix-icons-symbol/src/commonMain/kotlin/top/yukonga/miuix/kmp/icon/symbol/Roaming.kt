// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Roaming: VariableSymbol
    get() = _roaming ?: VariableSymbol(
        name = "Roaming",
        category = SymbolCategory.Content,
        encodedData = "f6JQD)!SzjRtUXsz0?C~u!X&^M!!Z&Rgw~W&fMbjlDggl#GxK!BV|aLPW&bM%~X&jru!X&YM&k}A7!v!-f^gG'--!!Y!:.pDY!lK)!ocOIpro0F(+t-%(!_JDq5m<!!!8+yL!!d-C3.fP#Z.n%Sk}@{o/!%~X&-5%~Gj(i<4!SR9<,v?@R;!qs[+9WM^Y4^UI#o=V.(~XXkP2V>Tt/%091Xhr6Yt^+pD/:_;A4^SOX)Ep(N*R&1?(V!VvRH:;WEM{:=;ESbm;TmDV&Zj?h+!>;A1_4%]*VSS{(`X.*<[Q1L4W'^G##-+kdb97&^M+l,!9&6RX4JJ9W6!R.M%d6Zg#!N#&:7'kD-~#",
    ).also { _roaming = it }

private var _roaming: VariableSymbol? = null
