# Changelog

All notable changes to **EdgeVolume** are documented here.

## [1.0.0] - 2026-12-29

### Added
- **Floating Edge Handle** with left/right edge snapping, portrait/landscape persistence, and customizable size (`Compact`, `Normal`, `Tall`), accent style (`White`, `Slate`, `Cyan`), and idle opacity (`15%–90%`).
- **Two gesture modes**: `Swipe = Volume` (swipe up/down directly on edge bar for media volume; long-press + drag to reposition) and `Drag = Move`.
- **Expandable AMOLED Vertical Volume Panel** with `+`, `−`, custom Canvas vertical slider (`VolumeBarView`), smart Mute/Unmute (remembers previous volume level), and `•••` drawer for Ring, Alarm, Call, System UI, and Settings.
- **Silent Notification Controls** (`IMPORTANCE_MIN`) with `−`, `Mute`/`Unmute`, `+`, and `Hide`/`Show` actions.
- **Quick Settings Tile** (`Edge Volume`) to toggle the floating handle from the notification shade.
- **AMOLED True-Black Dashboard** (`MainActivity`) with live sliders, settings customization, optional boot auto-start, and 1-tap shortcuts for **Appear on top** and **Unrestricted battery**.
- **Zero-dependency release build**: 34.9 KB R8-minified, resource-shrunk, v2-signed APK with no `INTERNET`, no `WAKE_LOCK`, and no `AccessibilityService`.

### Verified
- Confirmed working on **Samsung Galaxy M51** (One UI).
