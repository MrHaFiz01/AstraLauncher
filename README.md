# AstraLauncher

A modern, premium Android Minecraft Java Edition launcher built with Kotlin and Jetpack Compose. Inspired by PojavLauncher's core engine architecture, but redesigned from scratch with a futuristic UI and advanced features.

## ✨ Features

### Core Engine
- **ARM64 native libraries loader** — Dynamic loading of rendering and LWJGL native libraries
- **LWJGL runtime** — Full LWJGL support for Minecraft on Android
- **Bundled Java runtimes** — Java 8, 17, and 21 with automatic download
- **Minecraft version installer** — Install any release or snapshot version
- **Assets & libraries downloader** — Batch download manager with progress tracking
- **Mod loader support** — Forge, Fabric, and NeoForge integration
- **Authentication** — Offline mode + Microsoft account login
- **Game directory manager** — Full game file management
- **Log console & crash handler** — Real-time logs with filtering and export

### UI & Design
- **Futuristic glassmorphism** — Translucent panels with blur and glow effects
- **Animated particle background** — Connected particle network with pulsing colors
- **Smooth 60fps animations** — Spring physics, motion transitions, and easing
- **Landscape-first layout** — Side navigation rail with animated transitions
- **Material 3** — Full Material You dark theme
- **Animated splash screen** — Pulsing logo with fade-in

### Screens
| Screen | Description |
|--------|-------------|
| **Home** | Play button, version selector, account info, quick actions, status cards |
| **Versions** | Browse/install/remove MC versions, search, filter, mod loader install |
| **Renderer** | Select OpenGL/Vulkan/ANGLE/Zink, performance presets, render settings |
| **Plugins** | Import/manage renderer and utility plugins, enable/disable, hot reload |
| **Mods** | Import mods, enable/disable per-profile, filter by Fabric/Forge |
| **Settings** | Memory slider, Java args, toggles, account, appearance, background mode |
| **Logs** | Real-time console with level filtering, export, crash viewer |

### Advanced Features
- Plugin system with API for renderers, backgrounds, and utilities
- Video background engine (mp4/webm via ExoPlayer)
- Performance overlay (FPS/RAM/CPU)
- Download manager with concurrent batch downloads
- Profile system with per-version mod sets
- Controller and gesture support
- Auto dependency repair
- Fast launch mode

## 🏗️ Architecture

```
com.astra.launcher/
├── AstraApp.kt              # Application entry, manager initialization
├── MainActivity.kt          # Compose entry point with splash screen
├── ui/
│   ├── theme/               # Colors, typography, Material 3 theme
│   ├── navigation/          # Side nav rail + NavHost with animations
│   ├── screens/             # Home, Versions, Renderer, Plugins, Mods, Settings, Logs
│   └── components/          # GlassmorphicCard, PlayButton, SplashScreen, PerformanceOverlay
├── engine/
│   ├── GameEngine.kt        # Launch orchestration, classpath builder
│   └── GameActivity.kt      # Separate process for running Minecraft
├── runtime/
│   └── RuntimeManager.kt    # Java 8/17/21 runtime management
├── renderer/
│   └── RendererManager.kt   # Renderer selection + plugin loading
├── plugins/
│   └── PluginManager.kt     # Plugin lifecycle, import, enable/disable
├── background/
│   ├── BackgroundEngine.kt  # Particle, gradient, static backgrounds
│   └── VideoBackgroundEngine.kt  # ExoPlayer video backgrounds
├── downloader/
│   ├── AstraDownloadManager.kt   # OkHttp download engine with progress
│   └── DownloadService.kt        # Foreground service for downloads
├── profiles/
│   └── ProfileManager.kt    # Game profiles with per-version settings
├── auth/
│   └── AuthManager.kt       # Offline + Microsoft OAuth authentication
└── native/
    └── NativeLoader.kt      # ARM64 native library loading
```

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin 1.9 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM with StateFlow |
| Navigation | Compose Navigation |
| Networking | OkHttp 4 |
| Serialization | kotlinx.serialization |
| Video | Media3 ExoPlayer |
| Image Loading | Coil |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 34 (Android 14) |
| ABI | arm64-v8a |

## 📦 Build Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- NDK (for native library compilation)

### Build
```bash
# Clone the repository
git clone https://github.com/mrhafiz01/astralauncher.git
cd AstraLauncher

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install on device
./gradlew installDebug
```

### Project Setup
1. Open the project in Android Studio
2. Sync Gradle files
3. Connect an ARM64 Android device or emulator (API 26+)
4. Run the app

## 🔌 Plugin API Example

```kotlin
// Implement AstraPluginApi to create a custom plugin
class MyRendererPlugin : AstraPluginApi {
    override val pluginId = "my_renderer"
    override val pluginName = "My Custom Renderer"
    override val pluginVersion = "1.0.0"

    override fun onLoad(context: Context) {
        // Initialize plugin resources
    }

    override fun onEnable() {
        // Plugin activated
    }

    override fun onDisable() {
        // Plugin deactivated
    }

    override fun onUnload() {
        // Cleanup resources
    }
}
```

## 📄 License

This project is open source. See LICENSE file for details.

## 🙏 Credits

- Inspired by [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher) core architecture
- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- Material Design by [Google](https://m3.material.io/)
