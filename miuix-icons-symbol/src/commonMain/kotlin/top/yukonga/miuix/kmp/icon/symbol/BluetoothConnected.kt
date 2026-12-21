// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BluetoothConnected: VariableSymbol
    get() = _bluetoothConnected ?: VariableSymbol(
        name = "BluetoothConnected",
        category = SymbolCategory.Content,
        encodedData = "nDB#7%MxsFJG&u{6F}.6R`*E0#a]0]4FG]a#.!O[}XH?;KjWm[DhK1*_C;?kaBgk'W2P|~01m]s&E{3o2,RJqR3?xD~!i-VcU-A?r)C5XuA'I.L!T&;-p`!!S2Q9UQR#!%IMsV8T`(>%xY%hq(a@4~R~c%!3}(uD-vL>Qm]0L+MJ?U~2._-~04A.#&w*'OVZ4?B!0m:~h9E#m2+|N2-sX!a]0]4FG]a#.!O[}XH?;KjWm[DhK1*_C;?kGx%~2,6VyT5_h;w9E1~;a#Hcm[cn_F12*p_:pD`zgZK#u[-*q[^Pr!-h''|ajrj'_C(<=5C[iT^NH.b%rgW')!G?F:L*b16=^@ushZgk]]M1%#;S}FqmGP)Lt/)0S_p'REy4L+~vXT/~3ZZ%b@{o),k--^?/G.h:q1M?I#x,imE~%65bzT4pHiX,Cv}Ph*&4=%q]St'6=s]SE,L0.2`uC;z3DPN%8%Lmv3^gLPJ!}/40*~g2A^A/nXTgY9T:]+g]:./2BjHh]23ngae2ht32t_4('=,4eVqrsg!/]gh*&*|Eo(1-a#T&v9q<:M6]{*Vc'h|@W4MUm@#6{~Y`eF``z:q[N1ZMUi*/wP=%y%sgc)Ipf=tDYh;1*",
    ).also { _bluetoothConnected = it }

private var _bluetoothConnected: VariableSymbol? = null
