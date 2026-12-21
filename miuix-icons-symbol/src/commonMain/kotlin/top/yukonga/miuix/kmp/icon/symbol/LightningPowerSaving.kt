// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.LightningPowerSaving: VariableSymbol
    get() = _lightningPowerSaving ?: VariableSymbol(
        name = "LightningPowerSaving",
        category = SymbolCategory.Content,
        encodedData = "1m=%!5!5NsGjHsE0s+Di-DWJcQs]X])6^UI!R&/?N:A)t-hGt,<#A/c.y#9tJ[a#M[4#f5*_G!2&@<)Q&*z-&J;Tz^->+Bl9q]Bs+*8s~%01.:y'PJuPo+Epk&8FZ.}Q~Wb?WVlqTuE/',DljI1KPUA1_%%BtUU!/7h6E;]EK)Ga3;I0U8T7Zm:Y@cha.I;sk6Y9O%gG>:V3Z<m;Z9~?pU+",
    ).also { _lightningPowerSaving = it }

private var _lightningPowerSaving: VariableSymbol? = null
