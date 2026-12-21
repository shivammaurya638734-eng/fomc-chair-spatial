# FOMC Chair Spatial (PICO OS 6 · Kotlin)

An interactive spatial macroeconomics simulator built natively with **PICO OS 6 Spatial SDK (`6.3.4`)**, Kotlin, and declarative spatial Compose UI. Step into the Chair's seat during the **2008 Global Financial Crisis**, inspect market shock briefings, tap historical milestone markers for Taylor Rule benchmarks, lock rate calls across three FOMC meetings, and receive a deterministic post-crisis policy scorecard.

> **Current Build Status:** Stage 1 & Stage 2 (`MT-01` – `MT-15`) complete and compiling cleanly (`app-debug.apk`).

---

## Features

- **Native PICO OS 6 Spatial Glass Panels:** Multi-window workspace (`YearNavRail` + `BriefingPanel` + `RateCallPanel` + `RealityVsCallPanel`) styled with PICO OS 6 `backgroundMaterial(...)` and translucent frosted borders.
- **Dark Frost & Light Frost Themes:** Defaults to **Dark Frost** (`#CC1E2024` panel, `#4A8CFF` accent) with a live **Dark / Light** toggle pill inside the Briefing and Scorecard headers.
- **4 Playable Macro Crises (3 Meetings Each):**
  - **2008 Global Financial Crisis:** Sept 08 `2.00% → -50 bps`, Oct 08 `-50 bps`, Dec 08 `-75 bps`, **Sept 15 Lehman Collapse** milestone (`Taylor Rule Benchmark: 1.75%`).
  - **2020 COVID-19 Shock:** Pandemic liquidity crunch, unlimited QE launch, and zero-rate dot plot freeze.
  - **2022 Inflation Surge:** CPI `8.6%`, Unemployment `3.6%`, Fed Funds `1.00%`, `+75 bps` tightening cycle and Jackson Hole.
  - **Today's Live Call:** Default live macro briefing ready to receive real-time scenario overrides via the local **MCP Bridge (`localhost:8765`)**.
- **Animated Line Chart & Native `SpatialPopup`:** `800ms` animated trend path, 4 horizontal gridlines, dashed milestone drop guide, and a glowing dot with a `36.dp` hit target that toggles a PICO `SpatialPopup`.
- **Reality vs. Your Call Panel:** 3rd floating window with animated dual-path chart (dashed `Actual Path` vs. solid blue `Your Call`), FOMC Minutes quote card, and 3 dynamic **Counterfactual Trade-Offs** (`Liquidity`, `Inflation Risk`, `Economic Drag`).
- **Chair Scorecard & Floating Ornament Dock:** Post-Meeting-3 summary matching the spatial glass layout — 3-meeting timeline, `YOUR RECORD` vs. `ACTUAL FED` animated `ScoreProgressBar` comparison, dynamic 2-sentence AI Verdict, and bottom floating dock (`Replay`, `Try Next Crisis`, `Today's Live Call`).
- **Deterministic Taylor Rule Simulation Engine:** Clamped `35..98` scoring across **Inflation Control**, **Employment Protection**, and **Market Stability**.
- **Zero-Subscription Local MCP Bridge:** Optional loopback HTTP bridge (`127.0.0.1:8765`) + companion Python MCP server (`mcp-server/server.py`) with zero external API keys required.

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
├── mcp-server/
│   ├── requirements.txt                        # Python MCP dependency (mcp>=1.0.0)
│   └── server.py                               # push_fomc_scenario(...) MCP tool
└── app/
    ├── build.gradle.kts                        # Kotlin + Compose + PICO Spatial SDK
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml             # PICO WindowContainer metadata + INTERNET
        │   └── java/com/fomcchair/spatial/
        │       ├── Main.kt                     # SpatialAppScope / DefaultWindowContainer
        │       ├── MainActivity.kt             # FomcSpatialWorkspace + MCP bridge lifecycle
        │       ├── platform/
        │       │   ├── SpatialApplication.kt   # Application calling launch(::mainApp)
        │       │   └── LaunchActivity.kt       # SpatialLaunchActivity entry point
        │       ├── model/FomcModels.kt         # Core domain models
        │       ├── data/
        │       │   ├── CrisisRepository.kt     # 2008, 2020, 2022 & Today's Live Call datasets
        │       │   └── LocalMcpBridgeServer.kt # Loopback ServerSocket on 127.0.0.1:8765
        │       ├── domain/MacroSimulationEngine.kt # Deterministic Taylor Rule scorer
        │       ├── state/FomcViewModel.kt      # StateFlow UI state
        │       └── ui/
        │           ├── theme/SpatialGlassTheme.kt  # Dark/Light Frost tokens + spatialGlass()
        │           ├── components/
        │           │   ├── GlassCard.kt            # GlassPanel, InnerGlassCard, PillBadge, KpiMetricCard
        │           │   ├── YearNavRail.kt          # Left rail: 2008, 2020, 2022, Today
        │           │   ├── AnimatedLineChart.kt    # 800ms path chart + 36.dp clickable milestone dot
        │           │   ├── DualPathChart.kt        # Actual Path vs Your Call dual-line chart
        │           │   ├── ScoreProgressBar.kt     # Animated comparison bar with glowing knob
        │           │   └── MilestonePopup.kt       # Native PICO SpatialPopup card
        │           └── panels/
        │               ├── BriefingPanel.kt        # Left panel: KPIs, chart, headlines, theme toggle
        │               ├── RateCallPanel.kt        # Center panel: bps tiles, guidance, Lock
        │               ├── RealityVsCallPanel.kt   # Right panel: dual chart, minutes, trade-offs
        │               └── ChairScorecardView.kt   # Post-Meeting-3 scorecard + ornament dock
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

## Local MCP Bridge (Today's Live Call)

The app hosts a loopback-only HTTP server (`LocalMcpBridgeServer`) on `127.0.0.1:8765` with zero API keys required.

1. Forward port `8765` to the PICO Emulator or headset:
   ```bash
   adb forward tcp:8765 tcp:8765
   ```
2. Install the companion MCP server dependencies:
   ```bash
   pip install -r mcp-server/requirements.txt
   ```
3. Push a live test scenario from the command line:
   ```bash
   python mcp-server/server.py --test
   ```
   Or send JSON directly via `curl`:
   ```bash
   curl -X POST http://127.0.0.1:8765/api/scenario \
     -H "Content-Type: application/json" \
     -d '{"title":"2026 Tariff Shock","inflation":"3.8%","unemployment":"4.4%","current_rate":4.25,"headline":"Import Prices Surge as Supply Chains Reprice","taylor_rule_target":4.00}'
   ```
4. Register `mcp-server/server.py` in Claude Desktop, Cursor, or Antigravity as a stdio MCP server to expose the `push_fomc_scenario(...)` tool.

---

## License

Licensed under the [MIT License](LICENSE).
