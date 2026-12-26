// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import LocalNavigator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import navigation.Route
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val StarShape = GenericShape { size, _ ->
    repeat(10) { index ->
        val angle = -PI / 2 + index * PI / 5
        val radius = if (index % 2 == 0) 0.5f else 0.25f
        val x = size.width * (0.5f + radius * cos(angle).toFloat())
        val y = size.height * (0.5f + radius * sin(angle).toFloat())
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val RoundedStarShape = GenericShape { size, _ ->
    val pts = List(10) { index ->
        val angle = -PI / 2 + index * PI / 5
        val radius = if (index % 2 == 0) 0.5f else 0.25f
        Offset(
            x = size.width * (0.5f + radius * cos(angle).toFloat()),
            y = size.height * (0.5f + radius * sin(angle).toFloat()),
        )
    }
    for (i in pts.indices) {
        val prev = pts[(i + pts.size - 1) % pts.size]
        val curr = pts[i]
        val next = pts[(i + 1) % pts.size]
        val pIn = curr + (prev - curr) * 0.22f
        val pOut = curr + (next - curr) * 0.22f
        if (i == 0) moveTo(pIn.x, pIn.y) else lineTo(pIn.x, pIn.y)
        quadraticTo(curr.x, curr.y, pOut.x, pOut.y)
    }
    close()
}

fun LazyListScope.navigationExpansionSection(origin: String) {
    item(key = "nav_expansion") {
        SmallTitle(text = "Component expansion")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            ExpansionPreference(
                destination = Route.ExpansionDetail(origin, 1),
                cornerRadius = CardDefaults.CornerRadius,
            )
        }
        Row(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpansionCard(Route.ExpansionDetail(origin, 3), Modifier.weight(1f))
            ExpansionShapeCard(Route.ExpansionDetail(origin, 4), CircleShape, "Circle", Modifier.weight(1f))
            ExpansionShapeCard(Route.ExpansionDetail(origin, 5), StarShape, "Star", Modifier.weight(1f))
            ExpansionShapeCard(Route.ExpansionDetail(origin, 6), RoundedStarShape, "Curved", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ExpansionPreference(
    destination: Route.ExpansionDetail,
    cornerRadius: Dp,
) {
    val navigator = LocalNavigator.current
    val sourceColor = MiuixTheme.colorScheme.surfaceContainer
    ArrowPreference(
        title = "Push another Navigation page",
        summary = "Component expansion",
        modifier = Modifier.navTransitionSource(destination, shape = RoundedCornerShape(cornerRadius), containerColor = sourceColor, sourceKey = "expansion-${destination.id}")
            .squircleSurface(sourceColor, cornerRadius),
        onClick = { navigator.push(destination) },
    )
}

@Composable
private fun ExpansionCard(destination: Route.ExpansionDetail, modifier: Modifier = Modifier) {
    val navigator = LocalNavigator.current
    val sourceColor = MiuixTheme.colorScheme.surfaceContainer
    Card(
        modifier = modifier.aspectRatio(1f).navTransitionSource(destination, shape = RoundedCornerShape(CardDefaults.CornerRadius), containerColor = sourceColor, sourceKey = "expansion-${destination.id}"),
        onClick = { navigator.push(destination) },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Title")
        }
    }
}

@Composable
private fun ExpansionShapeCard(
    destination: Route.ExpansionDetail,
    shape: Shape,
    label: String,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    val sourceColor = MiuixTheme.colorScheme.surfaceContainer
    Card(
        modifier = modifier.aspectRatio(1f)
            .navTransitionSource(destination, shape = shape, containerColor = sourceColor, sourceKey = "expansion-${destination.id}")
            .clip(shape),
        cornerRadius = 0.dp,
        onClick = { navigator.push(destination) },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = label)
        }
    }
}
