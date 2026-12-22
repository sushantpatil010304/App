# Ruko! — 100% On-Device Indian Focus App

A calm, Apple / Samsung One UI 7 inspired Android focus app that intercepts mindless app opening with an **escalating Friction Gate**, **original Hinglish roasts & Indian meme cards**, a **Focus Session toggle**, a **Thought Parking Lot**, and **local SQLite daily receipts** — with **zero network permissions**.

---

## Privacy Guarantee
- **Zero `INTERNET` permission** in `AndroidManifest.xml` — Android itself prevents any byte from leaving your phone.
- **No screen reading**: `canRetrieveWindowContent="false"` in `accessibility_service_config.xml`. Ruko only checks *which app package* just launched.
- **No cloud backup**: `android:allowBackup="false"` + strict `data_extraction_rules.xml`.
- **100% local storage**: Room (SQLite) + Jetpack DataStore + user-triggered JSON/Markdown export via Android Storage Access Framework.

---

## Features Built
1. **Instant Friction Gate (`AccessibilityService` + Full-Screen OLED Overlay)**
   - Detects tracked apps the millisecond they open.
   - Calm Apple Watch-style **Breathing Ring** with haptic tick when unlocked.
   - **Escalating cooldown timer**: `base → 2× → 4× → 6×` (capped at 60s; stricter during Focus Sessions).
   - **Automatic pass-expiry re-gate**: if your 2m/5m/10m/15m pass runs out while you're still scrolling, Ruko re-gates you immediately with a spicier roast!
   - Quick-pick **intent chips** (*"Reply to message"*, *"Look something up"*, *"Quick chai break"*, *"Work / Study"*, *"Bas bored hu"*) with witty Hinglish comebacks + optional note.
   - Bold thumb-zone **"Chhod, wapas chal"** primary button.
2. **Hinglish Meme & Roast Engine (`RoastEngine.kt`)**
   - 3 spice levels: **Sanskari** 🍵, **Desi Mom** 🩴, **Brutal Dost** 🔥.
   - Special late-night (`11 PM – 4 AM`) and Focus-Session betrayal cards (*"Gaddari korbe?"*).
   - Crisp editorial **Meme Poster Cards** rendered in Jetpack Compose (zero downloaded images, 100% offline).
3. **Focus Session Toggle**
   - Set a goal + duration (`25m` / `45m` / `60m` / `Open Flow`).
   - Automatically tightens Friction Gate pauses and pass options (`1m` / `2m` / `5m`).
4. **Thought Parking Lot**
   - 1-line quick capture on Home screen *and* directly inside the Friction Gate overlay so intrusive thoughts don't break flow.
5. **Minimal Daily Insights & Local Export**
   - Urges Paused, Resisted/Closed, Est. Time Saved, Top Distracting App, Peak Urge Hour, Intent Breakdown, and Hinglish Daily Chai Receipt.
   - 1-tap export to **Markdown (`.md`)** or **JSON (`.json`)**.
6. **Trust-Based Controls**
   - No harsh lockouts or Device Admin traps — pause anytime in Settings.
   - Instant **Live Gate Preview** right from Home or Settings.

---

## Project Structure
```
ruko-app/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/wrapper/gradle-wrapper.properties
└── app/src/main/
    ├── AndroidManifest.xml          # Zero INTERNET permission verified
    ├── res/
    │   ├── drawable/                # Adaptive launcher icons
    │   ├── mipmap-anydpi-v26/
    │   ├── values/                  # strings.xml, themes.xml
    │   └── xml/                     # accessibility_service_config.xml, data_extraction_rules.xml
    └── java/com/ruko/focus/
        ├── RukoApplication.kt
        ├── MainActivity.kt          # Floating pill bottom bar + 5 screens + SAF export
        ├── data/
        │   ├── db/                  # Room entities, DAOs, RukoDatabase
        │   ├── prefs/               # DataStore preferences & active passes
        │   ├── memes/               # RoastEngine (3 spice levels + Hinglish cards)
        │   ├── export/              # LocalExporter (JSON & Markdown)
        │   └── repository/          # FocusRepository (analytics + app discovery)
        ├── service/                 # RukoAccessibilityService, PermissionHelper, FocusNotificationHelper
        └── ui/
            ├── theme/               # Apple / One UI 7 Light & OLED Dark palettes
            ├── components/          # BreathingRing, MemePosterCard, OneUiCard, StatTile, AppIconImage
            ├── gate/                # GateActivity (full-screen Friction Gate overlay)
            └── screens/             # Home, Apps, ParkingLot, Insights, Settings
```

---

## How to Build & Run
1. Install **Android Studio** (Koala / Ladybug or newer) with JDK 17 and Android SDK 35.
2. Open the folder `e:\Video\ruko-app` in Android Studio.
3. Let Gradle sync (uses AGP `8.7.2`, Kotlin `2.0.21`, Compose BOM `2024.10.01`, Room `2.6.1`, KSP `2.0.21-1.0.28`).
4. Connect your Android phone (USB debugging on) or start an emulator (API 26–35) and press **Run**.
5. Inside **Ruko**:
   - Tap **Preview Friction Gate** first to see the Hinglish roast & breathing ring immediately.
   - Go to **Tune** → enable **Accessibility Service** (*Ruko Focus Gate*).
   - (On Samsung One UI / Xiaomi MIUI / OnePlus, also enable **Display Over Other Apps** and set battery optimization to *Unrestricted* for best reliability.)
   - Go to **Apps** and toggle Instagram, YouTube, Reddit, etc.

> Note: If you want to customize or add your own memes/roasts, just append entries to `RoastEngine.allMemes` in `app/src/main/java/com/ruko/focus/data/memes/RoastEngine.kt`.
