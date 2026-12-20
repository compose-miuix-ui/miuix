// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.PlaySurface: VariableSymbol
    get() = _playSurface ?: VariableSymbol(
        name = "PlaySurface",
        category = SymbolCategory.Content,
        encodedData = "Hx^%M0y/.K3mAsX2m+8<+KV4IT*I`[1~a!eZ#Pg1LTR,3pZ>X9<.U!4Ba0D}3m7P^9bb:QR+[!0me6(sP/STXGm%y0OhP)0FE-=tZFy3vg&%b&@#U-Gx=~:'vUi#G)R4k>&P9!h%z8}4.XuUA%*7Oj`:@3w44VqNxt|4~rvP<%z)WZ-b*RF69p(h1!_!r^B6NMZjhB?bWPF1cRj7mXA<L<=/4)_C?GH7'b/RL<n~pR^90#",
    ).also { _playSurface = it }

private var _playSurface: VariableSymbol? = null
