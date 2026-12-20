// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Percentage: VariableSymbol
    get() = _percentage ?: VariableSymbol(
        name = "Percentage",
        category = SymbolCategory.Content,
        encodedData = "V9J#=.=~y4t<%Sh/(/RmV(q@#PN0oJ)W'Bu#b)a+Dhl)>4%PD?r~t)q=q#&*N.s~G&%>nM1Ye#q,{ozjl6ua%PDY/?'PX5`_)!y`*PT!j<I4!!M!J*biN2W9Y?LXTg*#H*Qi!!k#Y1x2*PV~W?#!8Q)+vj,!?!{si0?!4#f^I!2#bYd5B%p?c'nEa]@i;!*_:.>13%D4p?u!_&tSpR`n*#]()Pj<E48TpRH*G7An9T@..sL+tgw%h-gJbU?P##O%)P%%DHp?sR@.wrn0275iw%*PT&-bi#R#AYUn(B9;v0>[##h0f65ie;vxhPV?OSo>w{U@C[K~=!S+v9j#CA:yXPV?OS32AY&*<[Gh(*E[0Pe0v6w%SOmyFVV?OS19c+{jN>LJ:TF[=~T&rU(#0#AY&*h4T]G*?_q#J7KmmSCAnb;TNF(0N1kj4(WLZVjWf9i#b(K!%^^(J!}]f0!HJ&J>Pm&*;[MEU29sA#2!aPs&E.@#VZNxvQm7/pSgd-pbaR@!>#'*f9i#)11PJ&J>aJuVxYjra(_9#!b(HEl&e-@#U-}ay#.8jrA#HArbrR@!cyWWA8Y%h7",
    ).also { _percentage = it }

private var _percentage: VariableSymbol? = null
