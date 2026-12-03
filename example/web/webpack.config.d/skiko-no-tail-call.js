// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

// Kotlin generates this config in build/wasm/packages/composeApp.
config.module.rules.push({
  test: /[\\/]skiko\.mjs$/,
  loader: require("node:path").resolve(
    __dirname,
    "../../../../example/web/webpack.config.d/loaders/skiko-no-tail-call.cjs",
  ),
});
