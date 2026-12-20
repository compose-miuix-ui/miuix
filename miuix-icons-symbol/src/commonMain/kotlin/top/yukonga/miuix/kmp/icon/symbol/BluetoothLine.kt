// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BluetoothLine: VariableSymbol
    get() = _bluetoothLine ?: VariableSymbol(
        name = "BluetoothLine",
        category = SymbolCategory.Content,
        encodedData = "lDsj-%QK'jTT6hI&B8G/7{KJ)QA'~r;;/2^~F*11o2k1{3pP*(W[(#-4[!QDi6Li](_gl!M%1?1#>cPu%BC.?RK&08l+Z#{w#/708uWG[g]!';mDc+9We9@#Sm}@RLF#w*B%},LlrRiga%u2f~V,D8hG>5I.~!g_u9p(~/v0X2sjJ>PJlQa29%E^Z93:W%>,jQr/fQ)1e62j:8Asr#w3I/V0W22_o1IBO:6kua[[.b80x&&=E;1=5bV-PxsFWL.#c>nLCG*Psn.jH.(:@maNdE~+F''s<-!Hu+J>Dy[T5-xt12Hpe(0RX4IZ]w2Fs+EBX:EMGEy*A;J&F0F4'PhB-zD0UXS;8,Yx;&cLEb4)tnL',8)tmC<!Ub&",
    ).also { _bluetoothLine = it }

private var _bluetoothLine: VariableSymbol? = null
