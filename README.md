# SpeedLimit Pro

Android starter project for a GPS-based speed-limit assistant, designed for Android head units such as the Junsun V3 Plus.

## Current status

This is an **early starter**, not a finished navigation or speed-limit application. It provides:
- A native Android app shell with a dark automotive-style interface.
- Location permission flow and a basic live GPS speed display.
- A foreground location service foundation.
- A GitHub Actions workflow to build a debug APK.

## Important limitations

- Speed limits are not yet retrieved from DGT or OpenStreetMap.
- The displayed speed is GPS speed, **not** the legal speed limit.
- No road matching, offline map cache, audible alerts, or floating overlay is implemented yet.
- Do not use this starter as a substitute for road signs or the vehicle speedometer.

## Build

Open the project in Android Studio, or run:

```bash
./gradlew assembleDebug
```

The GitHub Actions workflow builds the debug APK on pushes to `main` and manual dispatch.

## Planned roadmap

1. Reliable GPS speed and road matching.
2. DGT road-sign data and OpenStreetMap `maxspeed` fallback.
3. Confidence-aware speed-limit display (show “—” when unknown).
4. Offline region cache.
5. Optional floating overlay and configurable alerts.
6. Real-world validation before any release APK.
