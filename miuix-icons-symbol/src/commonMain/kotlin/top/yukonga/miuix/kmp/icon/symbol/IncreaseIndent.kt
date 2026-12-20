// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.IncreaseIndent: VariableSymbol
    get() = _increaseIndent ?: VariableSymbol(
        name = "IncreaseIndent",
        category = SymbolCategory.Content,
        encodedData = ":{yh=.sg!GDT#l!GE/UQI7p?%Pv4;['~iN;['~C!8s-(.!_k%~(!fx#P(!2,5#j%X4.X}AS!^!D#!hn%C8=^9'4-ZNj1Hm;QGT:.(~K(NcF^8{@<(!I6Q9(!U{Q9(!c!x!N(.!rI%~(!E~Rg%!C!aHL(d@jrM'*_RgN7/?%PD!M!WR(!kF#P(!hx#P(!5YJ&PL1b}Q/&ZRg0Uji#01t!ll7Mkg&!S0i4zT;F_RI08:qmIQ|Em.M5jD~-a1k9m(@FL.n`v^/8kX;SPL5bARf#ZR&0UjjQ/1t!k>8MogF!S0i4YT;FZsj~#7r^i7|o=i21,:y'4_#P_''K=U5Mb[D&t=5QR+&s&~*!bCGGR+_!Y%h7{d4(PLua;Tex%Q*!A!J@NU34=j|4kXxkRQ:.)*?mAQ='w{Kl]2>#E-Gx(#/8jr'*UJo:8'-!K!<iKJ>#J-~vnE38%s&~*!+E)Q*!A!dKWZ*EY%h7{oUiULua'P*EZR2+`!^%!",
    ).also { _increaseIndent = it }

private var _increaseIndent: VariableSymbol? = null
