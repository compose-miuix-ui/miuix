// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.PauseSurface: VariableSymbol
    get() = _pauseSurface ?: VariableSymbol(
        name = "PauseSurface",
        category = SymbolCategory.Content,
        encodedData = "'~d!tF!5QBh%{Fp'%Gt3=!sFFJd,gkiDP'LXLleGQ9=!WG#Pt,0m#PP'W;+lSJ.#am!!.#bY>!.#cF)!/Qd,=!8,!!0!/h&~)!!5Ot=(y9J&R>[K,_W9D!=#z9M%?.z9&k2?]ssVuY.sE(>7:j%(t~J&:,uP'W>[d!(W>[D#G6^Mjh/(hQ&*T<u0,8{r;&`Ljb6S8;Du(0NSc>PL=b*WN[j~4&Y[bQH)=)k>9MsPt){YRsi00pdgn/(FG-4Zu0.85!",
    ).also { _pauseSurface = it }

private var _pauseSurface: VariableSymbol? = null
