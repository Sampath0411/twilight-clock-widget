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
