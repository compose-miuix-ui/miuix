// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Overview: VariableSymbol
    get() = _overview ?: VariableSymbol(
        name = "Overview",
        category = SymbolCategory.Content,
        encodedData = "8{0'g69@XFT>#lJcsr^:BKx5Zk[NE[I*&v7?,/qJCY*w2s+#q!w&.s&!Q57'D'l;>FF0b+]CP4s&^'%~B%t30!yTjDG'~hC/;4Nj'hT!LX)!hx#!r5f^(PiPl0ISK;1Ias-(NC1!NP/)Z=52yRNi~14.mi:Mg:&![)#P&!/IiD(~-!Kb.U0!K=#P/!Hs&~)!/bp'UE4yDVoGyi|457hk)Ij[a%~/Hu.8jr&~O#v[h'%B8]Q,bu4P*!A!z)VZau[h42V_};71m:E-~viD2+|<Sl?Hvx4V,Z&Fr+',`k0D.yfSX5Q%L8OjSgn1PVt)+Z_s)~,!'!+!A)f9d&z?#@'*@<:.!!U@8u@5GP+&.6AnIW-b*RF6[jx:Y+U/E-~viD/#LS3l?A]VBY;tuD,~@!m:E-<tH]T2FbGR-/55U-Gx#Pk!54U%e6>P4S(B<]z'yU.Rx3#Vj#!-<#VZ_u,<S,w.ll5M+hX-Tx0Pu%Demi:%e:bYQqDuj7'p<!",
    ).also { _overview = it }

private var _overview: VariableSymbol? = null
