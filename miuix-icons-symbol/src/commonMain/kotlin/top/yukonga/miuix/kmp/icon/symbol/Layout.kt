// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Layout: VariableSymbol
    get() = _layout ?: VariableSymbol(
        name = "Layout",
        category = SymbolCategory.Content,
        encodedData = "sR4&3,z9@WvXx^+?9WYFw:_9HR<%p[V,veC>=6?nwk!!:,#P-+:.Z!bN*Pa54H7qeGZP=PRX)!St%!e,!!0#)E{'Es}i~,}JWG!!r'#P('iD>P^GoD%6~J[,JH#y>~.K&!TH#!|;cN#!v0Q9m&CznU}yy0_.E{1h;!|0!!0mu%I!hW&!jrg%Z!K'HD>{w:A.A/a%;8;t_B/?y^nK6!`P^-~)#Vp9|h>B@<T9y1<!#P2!a:w*{:Rsy-5Pd!N#V!YI!!QL.V|T3bHiV,+Yll5MRg&!}%&FQ,'bzQ%6DmV~*!A!55VZcudh42V_};]2m:E-~viD/#*Y3l?ApbBY=tuD,~@!nhX-A!L@6Z)pdht2F_<;k(>#FZ?wZRo7Js=(`LuaWP'>;Ga56S`kDH8VgSC*Y%n%x[,((IksR,gu}P4%`!GGo7ZpSgE'#FA,LckF%6Cm>~*!A!55VZbudhu2X_};71(FE-~viD/#*Y3leBtbBY<tuD,~@!m:E-=tP]93FbGRR055U-Gx#P4%v[h'JCShQ,cu4P*!A!6cIZ@!m:%-]nws#/2bQ#?,@#U-fxGG38ZpelCMRgq%<B_R%6mJH'*It[5&G1^%i#,YR>BH*@CY?tIE/#_!ZR38Js&~_'OS;lZ@EhA,-w=E,~@!>#",
    ).also { _layout = it }

private var _layout: VariableSymbol? = null
