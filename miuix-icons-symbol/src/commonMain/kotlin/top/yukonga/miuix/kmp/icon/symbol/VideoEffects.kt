// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.VideoEffects: VariableSymbol
    get() = _videoEffects ?: VariableSymbol(
        name = "VideoEffects",
        category = SymbolCategory.Content,
        encodedData = "S9I#c(:1&0KV<~+R~&!7bjed9!bj#!+7&ked9!!#%(;K!!&(!!!#&(+Kua(!;K!!&(!KuaKJP!:#'-!!#'Wfj1)1*!}H*1X9]!!'Q9]!)1A.]!!'{BAjA<1!nEK+5;I)QxZTV+@.wWXG9!ie#!F6GW6Mig(#YdH'|hKt](HEl&e-@#U-}aLi-8jrA#HArbrR@!cyWWA8Y%h7Es&~C(ZBGkH.>#FZV``ti7{o{jEhGzja-OsvVKnB^9n*&!fE=5/jL4.O*I!G3#C#HAnbrR@!cyWW@8Y%h7/p7k?Mqg&!I.4]p%A!+t=Puubio)t!^%,8jr,!2#P]+[^9UgynQ9V5_BU'K+0#&R=!zDlD|o!!P,c&C%-jY~uXA[>a+_3IhW!",
    ).also { _videoEffects = it }

private var _videoEffects: VariableSymbol? = null
