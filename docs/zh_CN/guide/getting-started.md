# 快速开始

当前支持的平台: **Android** / **Desktop(JVM)** / **iOS** / **WasmJs** / **Js** / **macOS(Native)**

::: warning 注意
此库处于实验阶段，API 可能会在未来版本中变更而不另行通知
:::

## 添加依赖

要在您的项目中使用 Miuix，请按照以下步骤添加依赖：

### Gradle (Kotlin DSL)

1. 在根目录的 settings.gradle.kts 添加（正常情况应已包含）：

```kotlin
repositories {
    mavenCentral()
}
```

2. 检查 Maven Central 当前最新版本：
   [![Maven Central](https://img.shields.io/maven-central/v/top.yukonga.miuix.kmp/miuix-ui)](https://search.maven.org/search?q=g:top.yukonga.miuix.kmp)

3. 在项目的 build.gradle.kts 中添加依赖：

Miuix 由多个可独立使用的模块组成：

| 模块 | 说明 |
|---|---|
| `miuix-ui` | 核心 UI 组件库（自动包含 `miuix-core`） |
| `miuix-preference` | Preference 组件（SwitchPreference、CheckboxPreference 等），依赖 `miuix-ui` |
| `miuix-icons-symbol` | 内置可变 Symbol 图标库，可独立使用 |
| `miuix-material` | 渲染原语与材质定义 |
| `miuix-blur` | 模糊效果库，可独立使用 |
| `miuix-squircle` | 平滑圆角形状，可独立使用（已由 `miuix-ui` 传递包含） |
| `miuix-sharedTransition` | 共享元素与共享容器形变引擎（已由 `miuix-ui` 与 `miuix-nav` 传递包含，也可独立使用） |
| `miuix-glass` | 玻璃表面与组件库 |
| `miuix-nav` | 自包含导航库，可独立使用 |
| `miuix-window` | 桌面端窗口与自绘标题栏样式库（仅支持 Desktop JVM） |

`miuix-blur` 的 Android 端需要 `minSdk` 33；`miuix-glass` 为 24，低于 API 33 时退化为不透明表面。

- 在 Compose Multiplatform 项目目录的 build.gradle.kts 中：

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-ui:<version>") // [!code ++]
            // 可选：添加 miuix-preference 以获取 Preference 组件
            implementation("top.yukonga.miuix.kmp:miuix-preference:<version>")
            // 可选：添加 miuix-icons-symbol 以获取可变 Symbol 图标
            implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:<version>")
            // 可选：添加 miuix-material 以获取渲染原语与材质定义
            implementation("top.yukonga.miuix.kmp:miuix-material:<version>")
            // 可选：添加 miuix-blur 以获取模糊效果（Android 端需要 minSdk 33）
            implementation("top.yukonga.miuix.kmp:miuix-blur:<version>")
            // 可选：添加 miuix-squircle 以获取平滑圆角形状
            implementation("top.yukonga.miuix.kmp:miuix-squircle:<version>")
            // 可选：独立添加 miuix-sharedTransition 以获取共享元素转场（已由 miuix-ui / miuix-nav 传递包含）
            implementation("top.yukonga.miuix.kmp:miuix-sharedTransition:<version>")
            // 可选：添加 miuix-glass 以获取玻璃表面与组件
            implementation("top.yukonga.miuix.kmp:miuix-glass:<version>")
            // 可选：添加 miuix-nav 以获取导航支持
            implementation("top.yukonga.miuix.kmp:miuix-nav:<version>")
        }
        // 可选：添加 miuix-window 以获取桌面端窗口与标题栏支持（仅 Desktop JVM）
        desktopMain.dependencies {
            implementation("top.yukonga.miuix.kmp:miuix-window:<version>")
        }
    }
}
```

- 在 Android Compose 项目目录的 build.gradle.kts 中：

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-ui-android:<version>") // [!code ++]
    // 可选：添加 miuix-preference 以获取 Preference 组件
    implementation("top.yukonga.miuix.kmp:miuix-preference-android:<version>")
    // 可选：添加 miuix-icons-symbol 以获取可变 Symbol 图标
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol-android:<version>")
    // 可选：添加 miuix-material 以获取渲染原语与材质定义
    implementation("top.yukonga.miuix.kmp:miuix-material-android:<version>")
    // 可选：添加 miuix-blur 以获取模糊效果（需要 minSdk 33）
    implementation("top.yukonga.miuix.kmp:miuix-blur-android:<version>")
    // 可选：添加 miuix-squircle 以获取平滑圆角形状
    implementation("top.yukonga.miuix.kmp:miuix-squircle-android:<version>")
    // 可选：独立添加 miuix-sharedTransition 以获取共享元素转场（已由 miuix-ui / miuix-nav 传递包含）
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-android:<version>")
    // 可选：添加 miuix-glass 以获取玻璃表面与组件
    implementation("top.yukonga.miuix.kmp:miuix-glass-android:<version>")
    // 可选：添加 miuix-nav 以获取导航支持
    implementation("top.yukonga.miuix.kmp:miuix-nav-android:<version>")
}
```

- 在独立的 Kotlin/JVM 桌面项目中：

```kotlin
dependencies {
    implementation("top.yukonga.miuix.kmp:miuix-ui-desktop:<version>")
    // 可选：添加 miuix-preference 以获取 Preference 组件
    implementation("top.yukonga.miuix.kmp:miuix-preference-desktop:<version>")
    // 可选：添加 miuix-icons-symbol 以获取可变 Symbol 图标
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol-desktop:<version>")
    // 可选：添加 miuix-material 以获取渲染原语与材质定义
    implementation("top.yukonga.miuix.kmp:miuix-material-desktop:<version>")
    // 可选：添加 miuix-blur 以获取模糊效果
    implementation("top.yukonga.miuix.kmp:miuix-blur-desktop:<version>")
    // 可选：添加 miuix-squircle 以获取平滑圆角形状
    implementation("top.yukonga.miuix.kmp:miuix-squircle-desktop:<version>")
    // 可选：独立添加 miuix-sharedTransition 以获取共享元素转场（已由 miuix-ui / miuix-nav 传递包含）
    implementation("top.yukonga.miuix.kmp:miuix-sharedTransition-desktop:<version>")
    // 可选：添加 miuix-glass 以获取玻璃表面与组件
    implementation("top.yukonga.miuix.kmp:miuix-glass-desktop:<version>")
    // 可选：添加 miuix-nav 以获取导航支持
    implementation("top.yukonga.miuix.kmp:miuix-nav-desktop:<version>")
    // 可选：添加桌面端窗口和标题栏样式支持
    implementation("top.yukonga.miuix.kmp:miuix-window-desktop:<version>")
}
```

### Kotlin Archive 发布格式

从 `0.9.5` 起，每个模块的 iOS、macOS Native、JS 和 Wasm JS 产物合并为一个 [Kotlin Archive（`.kar.xz`）](https://kotlinlang.org/docs/whatsnew25.html#new-publication-format-for-kotlin-multiplatform-libraries)。Android AAR 和 Desktop JVM JAR 仍单独发布。

KMP 项目使用不带平台后缀的坐标，例如 `top.yukonga.miuix.kmp:miuix-ui:<version>`，由 Gradle 选择目标变体。升级时请移除 `-iosarm64`、`-iossimulatorarm64`、`-macosarm64`、`-js` 或 `-wasm-js` 后缀。

## 基本用法

### 应用 Miuix 主题

```kotlin
@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    // 可用模式: System, Light, Dark, MonetSystem, MonetLight, MonetDark
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    return MiuixTheme(
        controller = controller,
        content = content
    )
}
```

### 使用 Miuix 脚手架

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

::: warning 注意
Scaffold 组件为跨平台提供了一个合适的弹出窗口的容器。`OverlayDialog`、`OverlayDropdownPreference`、`OverlaySpinnerPreference`、
`OverlayListPopup` 等组件都基于此实现弹出窗口，因此都需要被该组件包裹。
:::

## API 文档

- 查看 [API 文档](/miuix/dokka/index.html){target="_blank"}，此文档使用 Dokka 生成，包含了所有 API
  的详细信息。
