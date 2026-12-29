# Contributing to EdgeVolume

Thank you for helping improve **EdgeVolume**! Contributions, bug reports, and device compatibility confirmations are very welcome.

## Guiding Principles
1. **Zero bloat:** Keep zero third-party runtime dependencies so the APK stays tiny (~35 KB) and cold starts remain instant.
2. **Ultra-low battery:** Never add polling loops, background timers when idle, wake locks, or persistent `VOLUME_CHANGED_ACTION` listeners.
3. **Strict privacy:** Never add `INTERNET`, `ACCESSIBILITY_SERVICE`, analytics, or ad SDKs.
4. **AMOLED-friendly UI:** Stick to true-black backgrounds (`#000000`) and crisp, low-clutter dark surfaces.

## How to Submit Changes
1. Fork the repository and create a branch from `main`.
2. Make focused changes and verify the release APK builds cleanly:
   ```bash
   gradle assembleRelease -x lintVitalRelease
   ```
3. Test on a physical Android device when possible and mention your phone model and Android / One UI version in the pull request.

## Device Compatibility Reports
If you tested EdgeVolume on another Android phone (Pixel, Xiaomi, OnePlus, Motorola, other Samsung Galaxy models, etc.), feel free to open an issue noting whether it worked smoothly — this helps other users searching for a reliable volume rocker replacement!
