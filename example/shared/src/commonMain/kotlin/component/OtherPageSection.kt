// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import LocalNavigator
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import navigation.Route
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.random.Random

fun LazyListScope.otherPageSection() {
    item(key = "otherTitle") {
        SmallTitle(text = "Other")
    }
    groupedCardItems(
        keyPrefix = "other",
        outerTopPadding = 0.dp,
        outerBottomPadding = 0.dp,
        items = listOf(
            CardItem("navigationTest") {
                val navigator = LocalNavigator.current
                val destination = Route.Navigation(rememberSaveable { Random.nextLong().toString() })
                ArrowPreference(
                    title = "Navigation test",
                    summary = "Navigate to a Navigation Page",
                    modifier = Modifier.navTransitionSource(
                        destination,
                        shape = RoundedCornerShape(topStart = CardDefaults.CornerRadius, topEnd = CardDefaults.CornerRadius),
                        containerColor = MiuixTheme.colorScheme.surfaceContainer,
                        sourceKey = "navigationTest",
                    ),
                    onClick = { navigator.push(destination) },
                )
            },
            CardItem("multiScaffoldTest") {
                val navigator = LocalNavigator.current
                ArrowPreference(
                    title = "MultiScaffold Test",
                    summary = "Navigate to a MultiScaffold Page",
                    modifier = Modifier.navTransitionSource(Route.MultiScaffold, shape = RectangleShape, containerColor = MiuixTheme.colorScheme.surfaceContainer, sourceKey = "multiScaffoldTest"),
                    onClick = { navigator.push(Route.MultiScaffold) },
                )
            },
            CardItem("nestedNavTest") {
                val navigator = LocalNavigator.current
                ArrowPreference(
                    title = "Nested Navigation Test",
                    summary = "A NavDisplay nested inside an entry",
                    modifier = Modifier.navTransitionSource(Route.NestedNav, shape = RectangleShape, containerColor = MiuixTheme.colorScheme.surfaceContainer, sourceKey = "nestedNavTest"),
                    onClick = { navigator.push(Route.NestedNav) },
                )
            },
            CardItem("sharedElementTest") {
                val navigator = LocalNavigator.current
                ArrowPreference(
                    title = "Shared Element Test",
                    summary = "Hero flight, Expansion cutout & pager redirect",
                    modifier = Modifier.navTransitionSource(Route.SharedElement, shape = RectangleShape, containerColor = MiuixTheme.colorScheme.surfaceContainer, sourceKey = "sharedElementTest"),
                    onClick = { navigator.push(Route.SharedElement) },
                )
            },
            CardItem("sharedTransitionTest") {
                val navigator = LocalNavigator.current
                ArrowPreference(
                    title = "Shared Transition Test",
                    summary = "Dialog, BottomSheet, Host, Nested Nav & MultiPop",
                    modifier = Modifier.navTransitionSource(Route.SharedTransition, shape = RectangleShape, containerColor = MiuixTheme.colorScheme.surfaceContainer, sourceKey = "sharedTransitionTest"),
                    onClick = { navigator.push(Route.SharedTransition) },
                )
            },
            CardItem("overscrollLoadMoreTest") {
                val navigator = LocalNavigator.current
                ArrowPreference(
                    title = "Overscroll + Load More Test",
                    summary = "Fling to the bottom, then fling again",
                    modifier = Modifier.navTransitionSource(
                        Route.OverscrollLoadMore,
                        shape = RoundedCornerShape(bottomStart = CardDefaults.CornerRadius, bottomEnd = CardDefaults.CornerRadius),
                        containerColor = MiuixTheme.colorScheme.surfaceContainer,
                        sourceKey = "overscrollLoadMoreTest",
                    ),
                    onClick = { navigator.push(Route.OverscrollLoadMore) },
                )
            },
        ),
    )
}
