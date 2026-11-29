# Hamon

**Hamon** is a Kotlin Multiplatform + Compose Multiplatform GitHub Actions CI/CD workflow monitor and artifact downloader for Android and Desktop (macOS Apple Silicon `arm64`, Windows, and Linux), licensed under **GPL-3.0**.

## Modules

- `:shared` — Compose Multiplatform UI (`PulseDashboardScreen`, `RunInspectorScreen`, `SettingsScreen`), `HamonViewModel`, `GitHubActionsClient` (Ktor + `kotlinx.serialization`), `HamonSettings` (`multiplatform-settings`), and `expect/actual` `PlatformFileSaver`.
- `:androidApp` — Android application (`minSdk = 26`, `targetSdk = 35`) with edge-to-edge `#0A0A0D` styling and adaptive launcher icon.
- `:desktopApp` — Compose Desktop JVM application with native macOS dark window framing, `MenuBar` shortcuts, and `.dmg` / uber-jar packaging.

## Building

```bash
# Android Debug APK
./gradlew :androidApp:assembleDebug

# macOS Desktop DMG / Uber JAR
./gradlew :desktopApp:packageDmg :desktopApp:packageUberJarForCurrentOS
```
