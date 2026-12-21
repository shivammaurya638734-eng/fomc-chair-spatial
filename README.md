# FOMC Chair Spatial (PICO OS 6 · Kotlin)

An interactive spatial macroeconomics simulator built natively with **PICO OS 6 Spatial SDK (`6.3.4`)**, Kotlin, and declarative spatial Compose UI. Step into the Chair's seat during the **2008 Global Financial Crisis**, inspect market shock briefings, tap historical milestone markers for Taylor Rule benchmarks, lock rate calls across three FOMC meetings, and receive a deterministic post-crisis policy scorecard.

> **Current Build Status:** Stage 1 Fast-Track MVP (`MT-01` – `MT-09`) complete and compiling cleanly (`app-debug.apk`).

---

## Features (Stage 1 MVP)

- **Native PICO OS 6 Spatial Glass Panels:** Dual floating windows (`BriefingPanel` + `RateCallPanel`) styled with PICO OS 6 `backgroundMaterial(...)` and translucent frosted borders.
- **Dark Frost & Light Frost Themes:** Defaults to **Dark Frost** (`#CC1E2024` panel, `#4A8CFF` accent) with a live **Dark / Light** toggle pill inside the Briefing header.
- **2008 Global Financial Crisis (3-Meeting Playthrough):**
  - **Meeting 1 — Sept 2008:** Fed Funds `2.00%` (actual `-50 bps`), CPI `4.9%`, Unemployment `6.1%`, S&P 500 `-18%`, **Sept 15 Lehman Collapse** milestone popup (`Taylor Rule Benchmark: 1.75%`).
  - **Meeting 2 — Oct 2008:** Coordinated global emergency cut (`-50 bps` actual, `1.00%` Taylor Rule benchmark).
  - **Meeting 3 — Dec 2008:** Zero Lower Bound shift (`-75 bps` actual, `0.25%` Taylor Rule benchmark).
- **Animated Line Chart & Native `SpatialPopup`:** `800ms` animated trend path, 4 horizontal gridlines, dashed milestone drop guide, and a glowing dot with a `36.dp` hit target that toggles a PICO `SpatialPopup`.
- **Deterministic Taylor Rule Simulation Engine:** Clamped `35..98` scoring across **Inflation Control**, **Employment Protection**, and **Market Stability**, plus a dynamic 2-sentence verdict citing your exact locked bps calls.
- **Offline-First Architecture:** All crisis datasets and Taylor Rule scoring run deterministically on-device with zero external API keys or subscriptions required.

---

## Tech Stack

- **Platform:** PICO OS 6 (`minSdk = 35`, `targetSdk = 35`, `compileSdk = 35`, `arm64-v8a`)
- **SDK:** PICO Native Spatial SDK BOM `com.pico.spatial:bom:6.3.4` (`core`, `ui:platform`, `ui:foundation`, `ui:design`, `sense`, `tracking`)
- **Language & Build:** Kotlin `2.1.20`, Gradle `8.13`, AGP `8.13.2`, Java 11 bytecode target (built with OpenJDK 21 / 17)
- **State Management:** Unidirectional `StateFlow<FomcUiState>` via `FomcViewModel`
- **Repository:** `https://artifact.bytedance.com/repository/Volcengine`

---

## Project Structure

```text
fomc-chair-spatial/
├── LICENSE                                     # MIT License
├── README.md                                   # Setup, architecture & emulator guide
├── .gitignore                                  # Android / Gradle ignores
├── build.gradle.kts
├── settings.gradle.kts                         # Includes Volcengine Maven repo
├── gradle/libs.versions.toml                   # PICO Spatial BOM 6.3.4 catalog
└── app/
    ├── build.gradle.kts                        # Kotlin + Compose + PICO Spatial SDK
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml             # PICO WindowContainer metadata + INTERNET
        │   └── java/com/fomcchair/spatial/
        │       ├── Main.kt                     # SpatialAppScope / DefaultWindowContainer
        │       ├── MainActivity.kt             # FomcSpatialWorkspace layout
        │       ├── platform/
        │       │   ├── SpatialApplication.kt   # Application calling launch(::mainApp)
        │       │   └── LaunchActivity.kt       # SpatialLaunchActivity entry point
        │       ├── model/FomcModels.kt         # Core domain models
        │       ├── data/CrisisRepository.kt    # 2008 GFC 3-meeting dataset
        │       ├── domain/MacroSimulationEngine.kt # Deterministic Taylor Rule scorer
        │       ├── state/FomcViewModel.kt      # StateFlow UI state
        │       └── ui/
        │           ├── theme/SpatialGlassTheme.kt  # Dark/Light Frost tokens + spatialGlass()
        │           ├── components/
        │           │   ├── GlassCard.kt            # GlassPanel, InnerGlassCard, PillBadge, KpiMetricCard
        │           │   ├── AnimatedLineChart.kt    # 800ms path chart + 36.dp clickable milestone dot
        │           │   └── MilestonePopup.kt       # Native PICO SpatialPopup card
        │           └── panels/
        │               ├── BriefingPanel.kt        # Left panel: KPIs, chart, headlines, theme toggle
        │               └── RateCallPanel.kt        # Center panel: bps tiles, guidance, Lock & Scorecard
        └── test/
            └── java/com/fomcchair/spatial/domain/
                └── MacroSimulationEngineTest.kt    # Unit tests for scoring bounds & verdicts
```

---

## Prerequisites & Setup

1. **Android Studio** (with OpenJDK 17/21 and Android SDK Platform 35 installed).
2. **Node.js 20+** and **PICO CLI**:
   ```bash
   npm install -g @picoxr/pico-cli
   pico-cli setup
   ```
3. **Environment variables** (Windows PowerShell example):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
   ```
4. Ensure `local.properties` points to your local Android SDK (`sdk.dir`) and PICO SDK (`spatial.tools.dir`). This file is gitignored and generated automatically by `pico-cli` or Android Studio.

---

## Build & Test

Run from the repository root:

```bash
# List Gradle tasks
./gradlew tasks

# Run unit tests (Taylor Rule scoring & bounds)
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug
```

Output APK location:

```text
app/build/outputs/apk/debug/app-debug.apk
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

---

## Run in PICO Emulator

1. Install and start the PICO Emulator via `pico-cli` (first-time download):
   ```bash
   pico-cli emulator install
   pico-cli emulator start
   ```
2. Install and launch the built APK:
   ```bash
   pico-cli app install --apk app/build/outputs/apk/debug/app-debug.apk
   pico-cli app launch --package com.fomcchair.spatial
   ```
   *(Or open `fomc-chair-spatial/` in Android Studio with the PICO Spatial Plugin and press **Run** targeting the PICO Emulator.)*

---

## Roadmap (Stage 2 — Upcoming)

- Additional crisis cases: **2020 COVID-19 Shock**, **2022 Inflation Surge**, and **Today's Live Call** with left-side `YearNavRail`.
- 3rd floating window (`RealityVsCallPanel`) with dashed `Actual Path` vs. solid blue `Your Call` dual-path chart and FOMC Minutes quotes.
- Full-width post-Meeting-3 `ChairScorecardView` with animated bars and bottom ornament dock.
- Optional zero-API-key local MCP bridge (`localhost:8765` + companion Python MCP server) to push live macro scenarios over `adb forward`.

---

## License

Licensed under the [MIT License](LICENSE).
