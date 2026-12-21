// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.CloseRecording: VariableSymbol
    get() = _closeRecording ?: VariableSymbol(
        name = "CloseRecording",
        category = SymbolCategory.Content,
        encodedData = "L++&RK=G6#r8hO};n%Jje%c8sw6MI.!/k!d/kJ('w%yTE))x[NyrC#s-H<+!H)w%5uE)b/oR#iC#v-6{HeA.o(G!!/)7LSP#@<~({z-fYga!f%>F3/Pf5a<;91!j0!spB>1R84}T)sdh`'kPx'1_#Pk'a5*&e6*sx'<T'El'?!Dir,S+,hX,@e~iJ.[nbYs=krw,V)Cl(6}s@]R+=#*!qJ}i];%4G%pIh?RRN8b^7@*_~i%-syAYzK,uW:71~;0!PvClVSK?}T)sdh`'1Kx'1_#P/(M!hhy'?",
    ).also { _closeRecording = it }

private var _closeRecording: VariableSymbol? = null
