# EdgeVolume — Lightweight Android Volume Button Replacement APK (35 KB, No Ads, Zero Battery Drain)

[![License: MIT](https://img.shields.io/badge/License-MIT-38BDF8.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–33)-34D399.svg)](#compatibility)
[![APK Size](https://img.shields.io/badge/APK%20Size-34.9%20KB-38BDF8.svg)](#download)
[![No Ads](https://img.shields.io/badge/Ads-None-34D399.svg)](#permissions--privacy)
[![Internet Permission](https://img.shields.io/badge/Internet%20Permission-Not%20Requested-34D399.svg)](#permissions--privacy)
[![Build APK](https://github.com/AzwadFawadHasan/volume_rocker_apk/actions/workflows/build.yml/badge.svg)](https://github.com/AzwadFawadHasan/volume_rocker_apk/actions/workflows/build.yml)
[![Visitor Count](https://visitor-badge.laobi.icu/badge?page_id=AzwadFawadHasan.volume_rocker_apk)](https://github.com/AzwadFawadHasan/volume_rocker_apk)
[![GitHub Stars](https://img.shields.io/github/stars/AzwadFawadHasan/volume_rocker_apk?style=flat&color=38BDF8)](https://github.com/AzwadFawadHasan/volume_rocker_apk/stargazers)
[![Forks](https://img.shields.io/github/forks/AzwadFawadHasan/volume_rocker_apk?style=flat&color=38BDF8)](https://github.com/AzwadFawadHasan/volume_rocker_apk/network/members)
[![Open Issues](https://img.shields.io/github/issues/AzwadFawadHasan/volume_rocker_apk?color=34D399)](https://github.com/AzwadFawadHasan/volume_rocker_apk/issues)
[![Last Commit](https://img.shields.io/github/last-commit/AzwadFawadHasan/volume_rocker_apk?color=34D399)](https://github.com/AzwadFawadHasan/volume_rocker_apk/commits/main)
[![Repo Size](https://img.shields.io/github/repo-size/AzwadFawadHasan/volume_rocker_apk?color=38BDF8)](https://github.com/AzwadFawadHasan/volume_rocker_apk)

**EdgeVolume** is a free, open-source, **34.9 KB** Android APK that replaces a broken, stuck, or unreliable physical volume rocker with a subtle, AMOLED-friendly floating edge bar — built for **near-zero battery drain**, **no ads**, **no root**, **no internet permission**, and **no AccessibilityService**.

> **TL;DR — Best for:** Anyone with a broken or intermittent Android volume button (especially **Samsung Galaxy / One UI** phones like the **Galaxy M51**) who wants to adjust **media volume smoothly while watching Instagram Reels, YouTube Shorts, TikTok, or full-screen videos** without installing ad-heavy apps or granting invasive permissions.

---

## Download

- **Direct APK:** [`EdgeVolume-v1.0.apk`](EdgeVolume-v1.0.apk) (34.9 KB, v2-signed, R8-minified, resource-shrunk)
- **Repository:** https://github.com/AzwadFawadHasan/volume_rocker_apk
- **Landing Page & FAQ:** https://azwadfawadhasan.github.io/volume_rocker_apk/ *(once GitHub Pages is enabled)*

---

## Screenshots (Samsung Galaxy M51)

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/screenshots/dashboard-edge-handle.jpg" width="280" alt="EdgeVolume AMOLED true-black Android volume control dashboard with subtle floating edge handle visible on the right edge of a Samsung Galaxy M51" /><br />
      <sub><strong>Main Dashboard + Floating Edge Handle</strong><br />Live sliders &amp; subtle cyan bar on the right edge</sub>
    </td>
    <td align="center" valign="top">
      <img src="docs/screenshots/dashboard-full.jpg" width="220" alt="EdgeVolume full settings view showing volume controls, edge handle customization, gesture modes, opacity, auto-hide delay, and battery optimization shortcut" /><br />
      <sub><strong>Full Settings (Scrolling View)</strong><br />Edge side, gesture mode, size, opacity &amp; battery controls</sub>
    </td>
  </tr>
</table>

---

## Why EdgeVolume? (Comparison With Existing Solutions)

There are several ways to replace a broken Android volume rocker. Here is how **EdgeVolume** compares objectively against popular alternatives:

| Feature | **EdgeVolume** | Typical Play Store Volume Apps *(e.g. Assistive Volume Button, Volume Styles)* | Samsung **One Hand Operation +** | Android **Accessibility Menu** |
| :--- | :---: | :---: | :---: | :---: |
| **APK Size** | **34.9 KB** | Typically 5–30+ MB | ~10+ MB (Samsung only) | Built-in (0 KB) |
| **Ads / In-App Purchases** | **None (100% Free)** | Often ad-supported / paid tiers | None | None |
| **Internet Permission** | **Not requested** | Often requested (ads/analytics) | Varies | System |
| **Requires AccessibilityService** | **No** | Frequently yes | Yes | Yes (is one) |
| **Requires Root** | **No** | No | No | No |
| **Direct Edge Swipe for Media Volume** | **Yes** (no need to pause video) | Varies | Gesture-mapped steps | No (tap menu → tap buttons) |
| **AMOLED Vertical Volume Slider Panel** | **Yes** (true black, customizable) | Theme-dependent | Uses Quick Tools / system UI | System buttons only |
| **Smart Mute/Unmute (restores previous level)** | **Yes** | Rare | No | No |
| **Ring, Alarm & Call Sliders Included** | **Yes** | Varies | Via system panel | Via system panel |
| **Silent Notification Controls (`−` / `Mute` / `+` / `Hide`)** | **Yes** | Sometimes | No | No |
| **Quick Settings Tile** | **Yes** (`Edge Volume`) | Sometimes | No | No |
| **Open Source (Auditable Code)** | **Yes (MIT)** | Usually closed source | Closed source | System |
| **Works on Non-Samsung Android 8.0+ Phones** | **Yes** | Yes | No (Samsung Galaxy only) | Yes |

### When another option might be better
- If you already use **Samsung Good Lock / One Hand Operation +** and prefer mapping diagonal edge gestures to volume steps rather than a dedicated edge slider, Samsung's official module is a solid choice.
- If you want zero extra apps installed and don't mind opening a pop-up menu every time, Android's built-in **Accessibility Menu** works with zero setup.
- If you want a **tiny (34.9 KB), offline, ad-free, open-source, swipe-to-adjust edge slider** dedicated to replacing a failing volume rocker on any Android 8.0+ phone, **EdgeVolume** is purpose-built for that job.

---

## Features

### 1. Floating Edge Volume Handle
Sits quietly along the left or right edge of your screen with customizable **size** (`Compact`, `Normal`, `Tall`), **accent style** (`White`, `Slate`, `Cyan`), **idle opacity** (`15%–90%`), and **vertical position**:
- **Swipe up / down** directly on the edge bar to adjust **media volume** continuously while watching Reels, Shorts, or full-screen videos — shows a compact floating `%` readout and optional subtle haptic tick.
- **Tap** the edge bar to expand a compact **AMOLED vertical volume slider** (`+`, `−`, tactile pill slider, smart **Mute/Unmute** that restores your previous volume, and `•••` to reveal **Ring**, **Alarm**, **Call**, **System UI**, and **Settings**).
- **Long-press + drag** to reposition vertically or snap seamlessly between the left and right edge (persists across **portrait and landscape** orientation changes).
- **Tap anywhere outside** the panel to dismiss it instantly — never steals keyboard or media focus.
- **Gesture mode toggle:** Prefer dragging without long-press? Switch between `Swipe = Volume` and `Drag = Move` anytime.

### 2. Silent Notification Quick Controls
Runs with a low-priority silent notification (`IMPORTANCE_MIN` — no sound, no vibration, no pop-up) providing instant buttons right from your notification shade:
- **`−`** Volume Down
- **`Mute` / `Unmute`** (remembers previous media level)
- **`+`** Volume Up
- **`Hide` / `Show`** (temporarily hide the edge bar while gaming without stopping the service)

### 3. Quick Settings Tile
Includes an **`Edge Volume`** tile you can add to your Android / Samsung One UI Quick Settings shade to toggle the floating handle on or off in one tap.

### 4. AMOLED True-Black Control Dashboard
Clean, dependency-free dark settings dashboard matching Samsung One UI aesthetics:
- Live sliders for **Media**, **Ringtone**, **Alarm**, and **Call Voice**
- One-tap **Mute**, **Open Overlay**, and **System UI** buttons
- Full customization for edge side, gesture mode, handle size, accent color, idle opacity, and auto-hide delay (`2s` / `3.5s` / `5s`)
- Optional **Show Samsung system bar**, **Haptic feedback**, and **Start on boot** toggles
- One-tap shortcuts for **Appear on top** (`SYSTEM_ALERT_WINDOW`) and **Unrestricted battery** optimization

---

## Zero-Battery Architecture

EdgeVolume is engineered specifically to keep power and memory overhead negligible:
- **Pure Android Framework Java** — zero third-party dependencies (no AndroidX, no Jetpack Compose, no Kotlin runtime, no ad SDKs).
- **34.9 KB minified APK** using R8 shrinking and resource optimization.
- **No polling loops, no background timers when idle, no wake locks.**
- **No continuous animations or idle redraw loops** — views stay static until touched.
- **On-demand broadcast listener:** `VOLUME_CHANGED_ACTION` is registered **only while the expanded panel or app dashboard is open**, then immediately unregistered when closed.
- **Screen-off cleanup:** Listens to `ACTION_SCREEN_OFF` to cancel pending auto-hide callbacks and dismiss transient overlays immediately when you lock your phone.
- **True-black AMOLED styling** to draw minimal power on OLED / Super AMOLED displays such as the Samsung Galaxy M51.

---

## Permissions & Privacy

Every permission requested in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) has one clear purpose:

| Permission | Why It's Needed |
| :--- | :--- |
| `SYSTEM_ALERT_WINDOW` | Displays the floating edge handle and volume slider panel over other apps. |
| `FOREGROUND_SERVICE` | Keeps the lightweight overlay service alive so Android doesn't kill it during video playback. |
| `RECEIVE_BOOT_COMPLETED` | Optional auto-restart after reboot (controlled by the **Start on boot** toggle). |
| `POST_NOTIFICATIONS` | Required on Android 13+ for the silent quick-action notification (`−`, `Mute`, `+`, `Hide`). |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Powers the optional 1-tap button to prevent Samsung One UI from putting the handle to sleep. |
| `VIBRATE` | Optional subtle haptic tick on volume steps and long-press repositioning. |

**Explicitly NOT requested:**
- ❌ No `INTERNET` (100% offline — cannot send data anywhere)
- ❌ No `ACCESSIBILITY_SERVICE` / `BIND_ACCESSIBILITY_SERVICE` (cannot read screen contents or keystrokes)
- ❌ No `WAKE_LOCK`
- ❌ No location, contacts, storage, camera, microphone, or sensors
- ❌ No ads, trackers, telemetry, or analytics

---

## Compatibility

- **Verified working on:** **Samsung Galaxy M51** (confirmed on device)
- **Android versions:** Android **8.0 Oreo (API 26)** through Android **13+ (`targetSdk 33`)**
- Works on Samsung One UI, Pixel/stock Android, Xiaomi HyperOS/MIUI, OnePlus OxygenOS, Motorola, Realme, Oppo, and other Android devices supporting `SYSTEM_ALERT_WINDOW`.

---

## Installation

### Option 1: Direct APK Install (No PC Required)
1. Download [`EdgeVolume-v1.0.apk`](EdgeVolume-v1.0.apk).
2. Open the downloaded APK on your phone (enable **Install unknown apps** when prompted).
3. Open **EdgeVolume** and tap **Grant "Appear on top" Permission**.
4. *(Recommended on Samsung One UI)* Tap **Set Battery to Unrestricted** so the system doesn't kill the overlay during long videos.

### Option 2: Install via ADB (USB Debugging)
```bash
adb install -r EdgeVolume-v1.0.apk
```
On Windows PowerShell with Android SDK installed:
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r EdgeVolume-v1.0.apk
```

### Bonus: Add the Quick Settings Tile
Swipe down twice from the top of your screen → tap **Edit buttons** (or the pencil icon) → drag **Edge Volume** into your active Quick Settings panel.

---

## Build From Source

EdgeVolume has zero third-party Gradle dependencies and compiles cleanly with JDK 17 + Android SDK 33 (AGP 7.3.1, Gradle 7.5).

**Windows (PowerShell):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$gradle = "$env:USERPROFILE\.gradle\wrapper\dists\gradle-7.5-all\6qsw290k5lz422uaf8jf6m7co\gradle-7.5\bin\gradle.bat"
& $gradle assembleRelease --offline --no-daemon -x lintVitalRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease "-Pandroid.aapt2FromMavenOverride=$env:LOCALAPPDATA\Android\Sdk\build-tools\34.0.0\aapt2.exe"
```

**Linux / macOS:**
```bash
gradle assembleRelease -x lintVitalRelease
```

Output APK: `app/build/outputs/apk/release/app-release.apk`

---

## Project Structure

```text
app/src/main/java/com/edgevolume/app/
├── MainActivity.java               # AMOLED true-black settings & live volume dashboard
├── OverlayService.java             # Low-power foreground service managing handle, HUD & slider panel
├── EdgeHandleView.java             # Slim AMOLED edge handle with customizable opacity/accent/side
├── VolumeBarView.java              # Custom Canvas vertical volume slider (zero draw allocations)
├── VolumeHelper.java               # AudioManager wrapper, smart mute restore & gentle haptics
├── Prefs.java                      # Typed SharedPreferences wrapper
├── VolumeTileService.java          # Android Quick Settings tile ("Edge Volume")
├── BootReceiver.java               # Optional reboot / update auto-start receiver
└── NotificationActionReceiver.java # Routes silent notification action clicks to OverlayService
```

---

## Frequently Asked Questions (FAQ)

### My Android volume button is broken — what is the best lightweight replacement app?
**EdgeVolume** is built specifically for this use case: it is a **34.9 KB** open-source APK with no ads, no internet permission, and no AccessibilityService. Swipe up/down on the edge handle to change media volume immediately, or tap to open a full slider for Media, Ring, Alarm, and Call volume.

### Does EdgeVolume drain battery?
No. It uses pure Android framework views, has zero polling loops, zero wake locks, zero idle timers, zero internet activity, and registers its volume listener only while the panel or dashboard is visible. Its AMOLED true-black UI is also optimized for OLED screens.

### Is EdgeVolume safe to install?
Yes. All source code is open under the [MIT License](LICENSE). The app does **not** request `INTERNET`, `ACCESSIBILITY_SERVICE`, storage, location, camera, or microphone permissions, so it cannot read your screen or send any data off your device.

### Does it work while watching Instagram Reels, YouTube Shorts, or TikTok?
Yes. The edge handle floats unobtrusively along the screen edge so you can swipe up/down directly to adjust media volume without pausing, tapping into menus, or covering like/comment buttons.

### Does it work on Samsung Galaxy phones (One UI)?
Yes. It was built and verified on a **Samsung Galaxy M51**. For best reliability on One UI, tap **Set Battery to Unrestricted** inside EdgeVolume so Samsung's sleeping apps manager does not close the overlay.

### Do I need root access or a PC to use EdgeVolume?
No. Just install [`EdgeVolume-v1.0.apk`](EdgeVolume-v1.0.apk) on any Android 8.0+ device and grant the **Appear on top** permission.

### Why didn't you just use Samsung One Hand Operation + or Android Accessibility Menu?
Both are good built-in/official alternatives. **One Hand Operation +** is Samsung-only and maps discrete gestures to actions; **Accessibility Menu** requires opening a multi-button menu every time. **EdgeVolume** works on any Android 8.0+ phone, requires no AccessibilityService, and gives you a direct swipeable edge bar + vertical AMOLED volume slider with smart mute restore.

---

## Contributing & Issues

Found a bug or tested EdgeVolume on another Android device? Please [open an issue](https://github.com/AzwadFawadHasan/volume_rocker_apk/issues) or read [`CONTRIBUTING.md`](CONTRIBUTING.md).

## License

Licensed under the [MIT License](LICENSE).
