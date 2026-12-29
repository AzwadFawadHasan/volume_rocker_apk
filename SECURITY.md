# Security & Privacy Policy

## Privacy Guarantee

**EdgeVolume** is built to be auditable, offline, and minimal:

- **No `INTERNET` permission** — the app cannot transmit data or connect to any server.
- **No `ACCESSIBILITY_SERVICE`** — the app cannot read screen contents, UI events, or keystrokes.
- **No `WAKE_LOCK`, sensors, location, storage, camera, or microphone permissions.**
- **No ads, analytics, crash-reporting SDKs, or trackers.**
- Preferences (edge side, position, opacity, accent color, mute restore level) are stored strictly on-device in private `SharedPreferences`.

You can independently verify the exact permission list in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) or by running:

```bash
aapt2 dump badging EdgeVolume-v1.0.apk | grep uses-permission
```

## Reporting a Vulnerability

If you discover a security or privacy issue, please open an issue on GitHub or contact the maintainer directly through the [GitHub repository](https://github.com/AzwadFawadHasan/volume_rocker_apk).
