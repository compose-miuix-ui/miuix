// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BatteryProtection: VariableSymbol
    get() = _batteryProtection ?: VariableSymbol(
        name = "BatteryProtection",
        category = SymbolCategory.Content,
        encodedData = "~oD&r1|GO^2k%`S_XBN=P`G.bQ@53sL]o%ag,#vKESr#nQc<~Go%BVua@~p8Ug&-k`kIj6@~A[.f#!gc!!K%!!?~IJs.]-4b9#!(Y'%~Z!^USg]~*PoDf6BE|,qI#y>~SL&!?G#!<-Qj|'*,0]i/V.5-61{gi*9?UPw%u#F*~A(hL'vh.h;[3RO%b9AYB{S+(#l+3Sp?kD>~k#4BWh(*NPh'sKXg6R}Rpgi*ua#PE(jr2,0m#!J#G?3Se(&:n%Xu!!A!lK+~[!B/,e7hq%:#cgT@+?}Nvj%Cg|j[=~P+mrTguaUUXZ<[&*+*@4n%>.vEU-.~B:%);b~%}:?!vP4%2VIQc(Js<(8MRgq%I?YQ;'Z:w-|%^iV2G)<P!&dhl+XXK;c/E!~P7,QbyTIJ(Pg!#-g:q,trX#{:^9'~6%4y~UM<c:Q,2pcgj!~6(<#624[Q58AEO%B1J<W7nKK.R#Y]_-9y>*;apxSR}+C'nEN+UgE%nW)bJCsE#.b&=@zYG~_P56InEV0E^1,>&7U;^>rKNirYu]@(6S(<&/`bsVrYjrf):SzjK>v3lQ`9iPu&`+i#)1Q9D!P+Z.j#W#Ct)1c9b#E[t!FkC<p9Z#/;h/b/axU%,=vUgP[#|/e0d6k9_-vx`R!&G;A/P{rj2?*Pv!n!e.B&/8t[=(yR/hE)HP3StDQE!)~R';}4%Y]lgNYh`+OIvv3F=.0~O!U!Xi33#4Mi:3aPX'/",
    ).also { _batteryProtection = it }

private var _batteryProtection: VariableSymbol? = null
