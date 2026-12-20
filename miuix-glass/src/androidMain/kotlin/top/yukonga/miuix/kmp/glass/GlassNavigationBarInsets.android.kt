// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.internal.InternalNavigationBarApi
import top.yukonga.miuix.kmp.internal.navigationBarBottomPadding

@OptIn(InternalNavigationBarApi::class)
@Composable
internal actual fun glassNavigationBarBottomPadding(enabled: Boolean): Modifier = navigationBarBottomPadding(enabled)
