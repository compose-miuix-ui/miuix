// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.runtime.Composable

/**
 * Makes sure the window hosting this composition receives the progress of the system back
 * gesture, so predictive back follows the finger.
 *
 * Android 17 marks every activity and dialog window as generating its own back progress from the
 * touches it receives (`PRIVATE_FLAG_APP_PROGRESS_GENERATION_ALLOWED`), and the system then stops
 * sending progress itself. Some OEM gesture stacks (ColorOS 17 among them) still intercept the edge
 * swipe before the window sees it, so the window never gets a touch and every gesture reports a
 * progress of zero. Re-applying the window attributes drops the flag and returns the window to
 * the system-generated progress. Other platforms have nothing to do.
 */
@Composable
internal expect fun PlatformBackProgressSource()
