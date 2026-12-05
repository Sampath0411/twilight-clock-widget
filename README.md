# Twilight Clock Widget

A live clock widget styled after a twilight-sky reference design: big elegant serif numerals over a sunset sky, with a crescent moon, sparkles, a bougainvillea branch, and a handwritten-style date with a heart divider.

![Design: hour stacked over minutes, PM in script, date on the right — Sat, Dec 06 style]

## Features
- **Live time** — updates every second, 12-hour format with AM/PM (tap the widget to switch to 24-hour)
- **Live date** — `Sat, Dec 06` format, updates automatically
- Pure HTML / CSS / JavaScript — no build step, no dependencies except Google Fonts
- Responsive — scales from phone to desktop, rounded widget frame like the reference

## Run it
Open `index.html` in a browser, or serve the folder:

```bash
python3 -m http.server 8000
# then visit http://localhost:8000
```

## Deploy on GitHub Pages
1. Push this repo to GitHub
2. Repo **Settings → Pages → Source: Deploy from a branch → `main` / root**
3. Your widget goes live at `https://<username>.github.io/twilight-clock-widget/`

## Files
- `index.html` — layout (sky, moon, sparkles, branch, clock, date)
- `style.css` — twilight gradient, typography (Cormorant Garamond + Caveat), layout
- `script.js` — live clock/date logic + procedurally scattered bougainvillea flowers

## Native Android app (`android/`)
Real native app — Kotlin, custom Canvas rendering, **no Flutter, no WebView**. The same twilight scene is drawn natively by `TwilightRenderer.kt` and shared by both surfaces:

- **App** — full-screen live clock, updates every second, tap toggles 12h / 24h
- **Home-screen widget** — `TwilightWidgetProvider` renders the scene to a bitmap; add it from your launcher's widget picker ("Twilight Clock")

### Get the APK (no Android Studio needed)
Every push that touches `android/` runs the **Build Android APK** GitHub Action:
repo **Actions tab → latest run → Artifacts → `twilight-clock-debug-apk`** — download, install on your phone (allow "install unknown apps" once).

### Build locally
Open the `android/` folder in Android Studio, or:

```bash
gradle -p android assembleDebug
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```

Package: `com.sampath.twilightclock` · minSdk 26 · targetSdk 35 · Kotlin 2.0 / AGP 8.5
