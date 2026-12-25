# Fonts

**English** | [简体中文](README_zh-CN.md)

A native Android client for **Google Fonts** and **Material Symbols**, built with Jetpack Compose and Material 3 Expressive. Designed as a fast, offline-friendly alternative to the mobile web experience—with live variable font rendering, real UI typography previews, developer code export, and zero API key setup.

> **Disclaimer**: Fonts is an independent, unofficial open-source client. It is not affiliated with, endorsed by, sponsored by, or officially connected with Google LLC. "Google", "Google Fonts", "Material Symbols", "Material Icons", "Noto", and "Android" are trademarks of Google LLC.

## Features

- **Material Symbols & Material Icons**: Browse the live icon catalog with real-time variable axis controls (`FILL`, `wght`, `GRAD`, `opsz`), style switching (Outlined / Rounded / Sharp / Classic), instant preview, and export to static SVG, Android VectorDrawable XML, Jetpack Compose `ImageVector`, or PNG.
- **Google Fonts & Typography Lab**: Explore the full Google Fonts catalog with live TTF preview, custom sample text, interactive variable font axes, `lineHeight` & `letterSpacing` controls, and real UI scene previews (Article, Card, and Heading + Body Pairing).
- **Side-by-Side Comparison & Noto Hub**: Compare multiple typefaces directly and browse the dedicated **Noto** global writing-system hub with script-specific samples.
- **Knowledge**: Built-in bilingual (English / Simplified Chinese) typography guides, glossary, and FAQs available offline.
- **Library & Selection Bag**: Bookmark favorite icons and fonts, revisit recent history, and collect items in the Selection Bag to export ready-to-use Web (`<link>` / `@import` / CSS) or Jetpack Compose (`FontFamily`) snippets.
- **Adaptive Layout & Keyboard Shortcuts**: Edge-to-Edge Material 3 Expressive UI with Dynamic Color, manual dark/light toggle, Navigation Rail on tablets/foldables (`WindowSizeClass`), and external keyboard shortcuts (`Ctrl+K` to search, `Esc` to dismiss/back, `Ctrl+1/2/3` to switch tabs).
- **Privacy & Transparency**: HTTPS-only network requests (`usesCleartextTraffic="false"`), single `INTERNET` permission, built-in cache size breakdown & one-tap clear, and a dedicated in-app Open-source licenses screen.

## Screenshots

| Icons | Icon Detail | Fonts |
| :---: | :---: | :---: |
| ![Icons](docs/screenshots/01_icons_home.jpg) | ![Icon Detail](docs/screenshots/02_icon_detail.jpg) | ![Fonts](docs/screenshots/03_font_home.jpg) |

| Font Detail & Typography Lab | Side-by-Side Comparison | Knowledge (Dark Mode) |
| :---: | :---: | :---: |
| ![Font Detail](docs/screenshots/04_font_detail.jpg) | ![Font Comparison](docs/screenshots/05_font_comparison.jpg) | ![Dark Knowledge](docs/screenshots/06_dark_knowledge.jpg) |

## Requirements

- **Android**: 13+ (API 33+, `arm64-v8a`)
- **Languages**: English & Simplified Chinese (supports Android 13+ per-app language settings)
- **Debug / Release Coexistence**: Debug builds use `dev.iamqwert.fonts.debug` (`Fonts Debug`) and can be installed alongside Release (`dev.iamqwert.fonts`).

## Building from Source

Prerequisites: **JDK 17+** and Android SDK (API 37.2 / `compileSdk 37.2`).

```powershell
# Run unit tests and build Debug + Release APKs
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon --warning-mode=summary
```

### Optional Release Signing

If `keystore.properties` is not present in the project root, Release builds fall back to the debug keystore. To sign with your own release key, create `keystore.properties` (already ignored by `.gitignore`):

```properties
storeFile=release.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

## Tech Stack

- **Language & Build**: Kotlin 2.5, AGP 9.5, Gradle 9.9
- **UI**: Jetpack Compose, Material 3 Expressive (`1.5.0`), Adaptive Navigation Suite (`WindowSizeClass`), Navigation 3
- **Data & Networking**: OkHttp 5, Kotlinx Serialization, Coroutines, DataStore Preferences
- **Performance**: R8 full minification, resource shrinking, Baseline Profile (`ProfileInstaller`)

## License & Third-Party Notices

This project is licensed under the **Apache License 2.0**—see [LICENSE](LICENSE) and [NOTICE](NOTICE) for full details.

- **Material Symbols & Material Icons**: Copyright Google LLC, licensed under Apache-2.0.
- **Google Fonts & Noto Typefaces**: Fetched on demand from Google Fonts; individual font families are licensed by their respective designers and foundries (primarily SIL Open Font License 1.1, Apache-2.0, or Ubuntu Font License 1.0). Please verify each font's license before commercial redistribution.
