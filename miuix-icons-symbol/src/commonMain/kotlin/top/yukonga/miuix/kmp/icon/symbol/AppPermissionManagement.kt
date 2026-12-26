// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.AppPermissionManagement: VariableSymbol
    get() = _appPermissionManagement ?: VariableSymbol(
        name = "AppPermissionManagement",
        category = SymbolCategory.Content,
        encodedData = "1?>%O+hX%)!&Kd^U,_l!b)@<?!o2;7w@%B;!@PXcTP,'y']Tx&@yW'5!Q!oJ!!p=6st&zH`a=vJ,#PC%;[{!LzrT9#2FUf!dxaAP1';[_!lK+Pa~1'@D#qHx1!)r#!@DDqkr2P*%jr@!-fxaB~*%^3cwlK*!x'qJlS<AK?QR2-`+8#6%ChV~V9W9BVjD2F)1h+H#6%2:V~,pd:^,rpu@1_[~c#f&P#{.`(Hhz,H:EU@HIb:TzDk:d)&BRgz's(DSwKjE/+>S3lwM0mFS7Fo.e)C_d;8,/Qf-=t=E,~m2CG)7`uXhI5~[d&s=H]B)OJ0#B)FJ#PK#*ss&BMLP2/|KxZurR:')O1n%Q9/!ZQ}3-Qr,B{n~,#J!e#",
    ).also { _appPermissionManagement = it }

private var _appPermissionManagement: VariableSymbol? = null
