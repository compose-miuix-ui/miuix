---
name: create-component
description: Add a new public Compose Multiplatform UI component to Miuix (新增 Miuix 组件), including the example app, interactive docs demo, and English and Simplified Chinese documentation.
---

# Create a Miuix Component

Read the repository's `AGENTS.md` for API conventions, platform constraints, and verification. Use the closest existing component and its demos to settle routine design choices. Ask for input when an unresolved choice would materially change the public API or interaction.

## Library source

Use the owning module's `src/commonMain/kotlin/top/yukonga/miuix/kmp/` tree. Introduce platform code only for behavior that requires it.

| Component | Module and package | Starting point |
| --- | --- | --- |
| Basic control, container, or layout | `miuix-ui` · `basic/` or `layout/` | `Button.kt`, `Card.kt`, or `NavigationRail.kt` |
| Scaffold-hosted or platform-window surface | `miuix-ui` · `overlay/` or `window/` | `OverlayDialog.kt` or `WindowDialog.kt` |
| Preference, menu, or list popup | `miuix-preference` · `preference/`, `menu/`, or `popup/` | `SwitchPreference.kt` for row semantics or the closest Overlay/Window variant for its host contract |
| Glass component | `miuix-glass` · `glass/` | `GlassCard.kt` for a wrapper, `GlassNavigationRail.kt` for a backdrop-backed component, or `GlassSearchOverlay.kt` for hoisted state |

- Follow the nearest public API for modifier placement, state hoisting, slots, and KDoc. Reuse existing state, defaults, and colors when their contracts fit. Use Miuix theme tokens and existing squircle primitives for matching surfaces, borders, and clips.
- Match the control's semantics, disabled behavior, and keyboard and pointer interactions. For a toggle with haptics, trigger feedback from the user action or gesture so programmatic updates stay silent. Check RTL for directional layout and icons.
- Use the same host in the component demos that its API expects. For example, `OverlayDialog` needs a Miuix `Scaffold`, and anchored `GlassPopup` expects a full-page `BoxScope`. When the glass surface samples a backdrop, record the opaque background separately from that surface. Follow the matching demo for fallbacks and sampling order.

## Example app

Under `example/shared/src/commonMain/kotlin/`, choose the integration that fits the component:

- **Inline control**. Add a section in `component/` and call it from the appropriate group in `MainPage.kt`, or extend an existing related section. Follow `component/BadgeSection.kt` for a small standalone section.
- **Dedicated page**. Register the entry in `navigation/ComponentDemo.kt` and render it in `ComponentPage.kt`. `MainPage.kt` lists these entries by group. Follow `component/NumberPickerSection.kt` and its route for a dedicated control, or the existing `Preferences` page for a settings row.
- **Glass**. For a catalog demo, use `GlassPage.kt` and extract substantial content into `component/` as needed. For app-shell navigation such as a glass bar or rail, use its actual integration in `AppContent.kt`.

Demonstrate the default behavior and the states that matter to the component, such as disabled, selected, expanded, or narrow versus wide.

## Documentation

1. Add or extend an interactive demo under `docs/demo/src/commonMain/kotlin/`. For a standalone demo, register it in `Demo.kt` under `availableComponents` with a unique lower-camel-case ID. Reuse the ID of an existing demo when it already shows the new API.
2. Create equivalent English and Simplified Chinese pages under `docs/components/` and `docs/zh_CN/components/`, in the matching `basic/`, `extended/`, or `glass/` directory. For a companion API that belongs on an existing page, document it there. Follow a neighboring page for public parameters, defaults, code samples, and any host requirements.
3. Use the same demo ID in both iframe URLs and size the frame to the content. From a category component page the URLs are `../../compose/index.html?id=...` in English and `../../../compose/index.html?id=...` in Chinese.
4. Add standalone pages to the category sidebar in `docs/.vitepress/locales/en_US.ts` and `zh_CN.ts`. Update the component overview (`components/index.md`) and the relevant category index in both locales for catalog entries.

## Verify

- Compile the owning library and the example with `./gradlew compileKotlinDesktop :example:android:compileDebugKotlin`. Run the example on Android and Desktop per `AGENTS.md` and exercise the relevant interactions.
- If the browser demo changed, run `./gradlew :docs:demo:compileKotlinWasmJs` and check the embedded demo in a browser. Check both locales' links and matching demo IDs.
- Run `./gradlew spotlessCheck`. Report any platform or interactive checks you could not run.
