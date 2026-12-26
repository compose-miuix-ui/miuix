// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Sensor: VariableSymbol
    get() = _sensor ?: VariableSymbol(
        name = "Sensor",
        category = SymbolCategory.Content,
        encodedData = "1?*Q-*#S!/!&yLY4>'Q9)#/?>~f!!@WE7'Jxi0Q9SgS!Q1A4C!aT]9k'kY`guIcU9r7'__#[YuOqA,!-RVc%H(|;WGB]-%UgaP,7-!|;#!D8D0X&(4!!J!NcA!bVlD1/*w[wUXL+#@rR3mLDVn;6|;oR-(lKD]`(ogJ&;MpU/!BVMXBF(D&{h^yrEEt1_bq'IH5nvYBS?3;N#pN;f2DFx*LC[['~{,3/-+mGD;|1mF]8'w(tl5?N>nHHMKUVO8_&4@7pSgR035eY6igFr+_!Y%k7{X;>dGYKWZjg#<m7Kpxk2WU!#Q)9{cC]X[ZRJ1zRa#D0<4HWLxTP01T4qRc+I^43/4V%N7]mTSOC!h&!2",
    ).also { _sensor = it }

private var _sensor: VariableSymbol? = null
