# Getting Started

Supported platforms: **Android** / **Desktop (JVM)** / **iOS** / **WasmJs** / **Js** / **macOS (Native)**

::: warning
This library is experimental, and APIs may change in future versions without notice.
:::

## Adding Dependencies

To use Miuix in your project, follow these steps to add dependencies:

### Gradle (Kotlin DSL)

1. Add the following to the root `settings.gradle.kts` file (usually already included):

```kotlin
repositories {
    mavenCentral()
}
```

2. Check the latest version on Maven Central:
   [![Maven Central](https://img.shields.io/maven-central/v/top.yukonga.miuix.kmp/miuix-ui)](https://search.maven.org/search?q=g:top.yukonga.miuix.kmp)

3. Add dependencies to your project's `build.gradle.kts`:

Miuix is composed of several modules that can be used independently:

| Module              | Description                                                |
| ------------------- | ---------------------------------------------------------- |
| `miuix-ui`          | Core UI component library                                  |
| `miuix-preference`  | Preference components library, depends on `miuix-ui`       |
| `miuix-icons-symbol` | Built-in variable symbol icon library, can be used independently |
| `miuix-material`    | Render primitives and material definitions                 |
| `miuix-blur`        | Blur effect library, can be used independently             |
| `miuix-squircle`    | Squircle shapes library, can be used independently         |
| `miuix-sharedTransition` | Shared element & shared bounds transition engine (transitively included by `miuix-ui` and `miuix-nav`; can also be used independently) |
| `miuix-glass`       | Glass surfaces and components library                      |
| `miuix-nav`         | Navigation library, can be used independently              |
| `miuix-window`      | Desktop window & caption bar styling library (Desktop JVM) |

`miuix-blur` requires `minSdk` 33 on Android; `miuix-glass` targets 24 and falls back to opaque surfaces below API 33.

- For Compose Multiplatform projects:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-ui:<version>") // [!code ++]
            // Optional: Add miuix-preference for preference components
            implementation("top.yukonga.miuix.kmp:miuix-preference:<version>")
            // Optional: Add miuix-icons-symbol for the variable Symbol icon set
            implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:<version>")
            // Optional: Add miuix-material for render primitives and material definitions
            implementation("top.yukonga.miuix.kmp:miuix-material:<version>")
            // Optional: Add miuix-blur for blur effects (requires minSdk 33 on Android)
            implementation("top.yukonga.miuix.kmp:miuix-blur:<version>")
            // Optional: Add miuix-squircle for squircle (smooth rounded corner) shapes
            implementation("top.yukonga.miuix.kmp:miuix-squircle:<version>")
            // Optional: Add miuix-sharedTransition for standalone shared transitions (already included via miuix-ui / miuix-nav)
            implementation("top.yukonga.miuix.kmp:miuix-sharedTransition:<version>")
            // Optional: Add miuix-glass for the glass surfaces and components
            implementation("top.yukonga.miuix.kmp:miuix-glass:<version>")
            // Optional: Add miuix-nav for navigation
            implementation("top.yukonga.miuix.kmp:miuix-nav:<version>")
        }
        // Optional: Add miuix-window for desktop window and caption bar styling (Desktop JVM)
        desktopMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-window:<version>")
        }
    }
}
```

- For Android Compose projects:

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-ui-android:<version>") // [!code ++]
    // Optional: Add miuix-preference for preference components
    implementation("top.yukonga.miuix.kmp:miuix-preference-android:<version>")
    // Optional: Add miuix-icons-symbol for the variable Symbol icon set
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol-android:<version>")
    // Optional: Add miuix-material for render primitives and material definitions
    implementation("top.yukonga.miuix.kmp:miuix-material-android:<version>")
    // Optional: Add miuix-blur for blur effects (requires minSdk 33)
    implementation("top.yukonga.miuix.kmp:miuix-blur-android:<version>")
    // Optional: Add miuix-squircle for squircle (smooth rounded corner) shapes
    implementation("top.yukonga.miuix.kmp:miuix-squircle-android:<version>")
    // Optional: Add miuix-sharedTransition for standalone shared transitions (already included via miuix-ui / miuix-nav)
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-android:<version>")
    // Optional: Add miuix-glass for the glass surfaces and components
    implementation("top.yukonga.miuix.kmp:miuix-glass-android:<version>")
    // Optional: Add miuix-nav for navigation
    implementation("top.yukonga.miuix.kmp:miuix-nav-android:<version>")
}
```

- For standalone Kotlin/JVM desktop projects:

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-ui-desktop:<version>")
    // Optional: Add miuix-preference for preference components
    implementation("top.yukonga.miuix.kmp:miuix-preference-desktop:<version>")
    // Optional: Add miuix-icons-symbol for variable Symbol icons
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol-desktop:<version>")
    // Optional: Add miuix-material for render primitives and material definitions
    implementation("top.yukonga.miuix.kmp:miuix-material-desktop:<version>")
    // Optional: Add miuix-blur for blur effects
    implementation("top.yukonga.miuix.kmp:miuix-blur-desktop:<version>")
    // Optional: Add miuix-squircle for smooth rounded corner shapes
    implementation("top.yukonga.miuix.kmp:miuix-squircle-desktop:<version>")
    // Optional: Add miuix-sharedTransition for standalone shared transitions (already included via miuix-ui / miuix-nav)
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-desktop:<version>")
    // Optional: Add miuix-glass for glass surfaces and components
    implementation("top.yukonga.miuix.kmp:miuix-glass-desktop:<version>")
    // Optional: Add miuix-nav for navigation
    implementation("top.yukonga.miuix.kmp:miuix-nav-desktop:<version>")
    // Optional: Add window and caption bar styling
    implementation("top.yukonga.miuix.kmp:miuix-window-desktop:<version>")
}
```

### Kotlin Archive publications

From `0.9.5`, each module bundles its iOS, macOS Native, JS, and Wasm JS artifacts into a [Kotlin Archive (`.kar.xz`)](https://kotlinlang.org/docs/whatsnew25.html#new-publication-format-for-kotlin-multiplatform-libraries). Android AARs and Desktop JVM JARs remain separate.

Use unsuffixed coordinates in KMP projects, such as `top.yukonga.miuix.kmp:miuix-ui:<version>`. Gradle selects the target variant. When upgrading, remove any `-iosarm64`, `-iossimulatorarm64`, `-macosarm64`, `-js`, or `-wasm-js` suffixes.

## Basic Usage

### Applying the Miuix Theme

```kotlin
@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    // Available modes: System, Light, Dark, MonetSystem, MonetLight, MonetDark
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    return MiuixTheme(
        controller = controller,
        content = content
    )
}
```

### Using the Miuix Scaffold

```kotlin
Scaffold(
    topBar = {
        // TopBar
    },
    bottomBar = {
        // BottomBar
    },
    floatingActionButton = {
        // FloatingActionButton
    },
    floatingToolbar = {
        // FloatingToolbar
    }
) {
    // Content...
}
```

::: warning
The Scaffold component provides a suitable container for cross-platform popup windows.
Components such as `OverlayDialog`, `OverlayDropdownPreference`, `OverlaySpinnerPreference`, and `OverlayListPopup` are
all implemented based on this and therefore need to be wrapped by this component.
:::

## API Documentation

- View the [API Documentation](/miuix/dokka/index.html){target="_blank"},
  generated using Dokka, which contains detailed information about all APIs.
