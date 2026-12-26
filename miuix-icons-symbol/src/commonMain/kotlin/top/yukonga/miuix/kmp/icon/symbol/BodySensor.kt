// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BodySensor: VariableSymbol
    get() = _bodySensor ?: VariableSymbol(
        name = "BodySensor",
        category = SymbolCategory.Content,
        encodedData = "HJ_%~Ahj#,#SNZ&^&Pd,;[;[&#%'}Pz!sG3!.XGJx!{!fB>VvPE(@H/&BjC~v+;M*j~5rx{P0PW;+#c*qT~#I!~M#!:K[,7!p-Q9*#{_{o;[#lX!;[&~o4E%z5WG/#(,_BIJ4cD%jr1~o[s54ad63,g*)n0Re2~QY,Z&5nMX;E*'w/RsP,q6=iv%1K2V/W:s;'&EP#IC&:K#8&CS(=;EXkECggGW._z9]'W+[gu1`)>XNT6_P?oRX:f99ty*aQ=^<.jD(#K+HmG**_F:Q8kuu;X#Y/n(='t[R&KM6kq=/^f!tDVs'W}ABss&:M:&vMX4cR~]y0+*L!`[U&^<U%{'{.g*%bQQ83}(+Q6!3=EnPQas8*r]osi~u,jr!",
    ).also { _bodySensor = it }

private var _bodySensor: VariableSymbol? = null
