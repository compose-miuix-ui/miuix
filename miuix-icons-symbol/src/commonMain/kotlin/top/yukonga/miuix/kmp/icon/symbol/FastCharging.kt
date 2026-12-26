// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.FastCharging: VariableSymbol
    get() = _fastCharging ?: VariableSymbol(
        name = "FastCharging",
        category = SymbolCategory.Content,
        encodedData = "Hx^%(j1-!<N+?Pk7Y!NB%~|&CO5-P~ZR)!^&;[]~Y(_.`(945PR2pG0maU5^T9Z!:B!!!'hOq,%v;l.!E*!![![(z9?(n+Z9n1vG%n,1kQ*6OboU_9(PO%EM?h_;p9X--&T9Lk@<j4%=A'dl~T2yDYln>_42UX%iQ7sm1]o]ja@S*12Gk_~+U^4%IjR?(7fl]L5dM.N2x.G/{+Nn3KS?GSt|mDn*74@Rz=0it,kX_%9&t?h'Z9?hE)p@Qj43f1J>j6C5#",
    ).also { _fastCharging = it }

private var _fastCharging: VariableSymbol? = null
