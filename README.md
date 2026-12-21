# Binga TV - Premium Android TV Home Launcher

A clean, modern, minimalistic, and high-performance custom Android TV Home Launcher built natively in Kotlin for 16:9 television displays.

---

## Highlights & Visual Features

* **Glassmorphic Floating App Dock**: Wide, translucent dark slate floating dock with Tailwind-style `rounded-md` (`8dp`) cards and subtle cyan glow borders on focus selection.
* **Custom Analog Clock**: Smooth real-time analog clock widget featuring a dark glass dial, radial hour indicators, and a vibrant cyan second hand.
* **Live Local Weather**: Real-time weather integration powered by Open-Meteo and IP geolocation. Displays current temperature, weather conditions, daily highs/lows, humidity, and day/night icons without requiring API keys.
* **Month Calendar Grid Widget**: Clean 7-column calendar widget displaying the current month and highlighting today's date with a cyan accent badge.
* **Google Sans Typography**: Clean, modern typography applied across all launcher text, dates, weather details, and app tiles.
* **Smart App Prioritization**: Automatically prioritizes favorite streaming apps (`YouTube`, `Netflix`, `Spotify`, `Streamflix`, `YouCine`, `Playfy`) first, followed by all installed Leanback and launcher apps.

---

## Android TV Remote Navigation & Performance

* **D-Pad Optimization**: Fluid remote control navigation (`UP`, `DOWN`, `LEFT`, `RIGHT`) with zero focus traps.
* **Auto-Centering Dock**: Smooth horizontal auto-scrolling keeps the selected app tile centered on screen.
* **Home Launcher Lifecycle**: Configured with `CATEGORY_HOME`, `CATEGORY_LEANBACK_LAUNCHER`, `launchMode="singleTask"`, and back-button interception to keep the launcher active when pressing `BACK` on TV remotes.
* **Asynchronous Execution**: Live weather fetching and app discovery run off the main thread for instant startup and 60 FPS UI performance.

---

## Project Structure

```
BingaTV/
├── app/
│   ├── src/main/
│   │   ├── java/com/binga/bingatv/
│   │   │   ├── MainActivity.kt        # Primary launcher activity & D-pad focus management
   │   │   ├── AnalogClockView.kt     # Custom Canvas-drawn analog clock View
   │   │   └── WeatherFetcher.kt      # Asynchronous live weather fetcher & WMO parser
   │   ├── res/
   │   │   ├── font/                  # Google Sans font configuration
   │   │   ├── layout/                # activity_main.xml, item_app.xml
   │   │   └── drawable/              # bg_launcher, bg_main_dock, bg_app_tile, etc.
   │   └── AndroidManifest.xml        # TV HOME & LEANBACK launcher manifest declarations
   └── src/test/                      # LauncherUnitTest suite
├── Jenkinsfile                        # Jenkins CI/CD build & test pipeline
├── build.gradle.kts                   # Project Gradle configuration
└── README.md
```

---

## Build & Test Commands

### **Compile Debug APK**
```bash
./gradlew assembleDebug
```

### **Run Unit Tests**
```bash
./gradlew test
```

---

## Installation & Setting as Default Launcher

1. Build and install the APK onto your Android TV or emulator via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
2. Press the **HOME** button on your Android TV remote.
3. Select **Binga TV** from the prompt and choose **"Always"** to set it as your default TV Home Launcher.
