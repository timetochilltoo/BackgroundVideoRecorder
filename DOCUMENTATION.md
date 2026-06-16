# Background Video Recorder - Complete Documentation

## Table of Contents
1. [Overview](#overview)
2. [Features](#features)
3. [Technical Specifications](#technical-specifications)
4. [Requirements](#requirements)
5. [Installation](#installation)
6. [User Guide](#user-guide)
7. [Settings Reference](#settings-reference)
8. [Developer Guide](#developer-guide)
9. [Troubleshooting](#troubleshooting)
10. [Known Limitations](#known-limitations)

---

## Overview

**Background Video Recorder** is a specialized Android application designed for high-quality video recording with minimal user interface. The app supports true 8K video recording using Android's Camera2 API and provides both in-app recording and quick-access widget functionality.

### Key Highlights
- True 8K (7680×4320) video recording at 30fps
- Background recording capability
- Minimal UI with custom design
- Home screen widget for quick recording
- Professional-grade video encoding (HEVC/H.265)

### Target Devices
- Samsung Galaxy S24 Ultra
- Samsung Galaxy Z Fold 6
- Any Android device with 8K camera support

---

## Features

### Video Recording
- **Multiple Quality Options:**
  - 8K UHD (7680×4320) @ 30fps - 100 Mbps
  - 4K UHD (3840×2160) @ 30fps - 50 Mbps
  - 2K QHD (2560×1440) @ 30fps - 20 Mbps
  - 1080p FHD (1920×1080) @ 30fps - 10 Mbps

- **Video Codec:** HEVC (H.265) for optimal compression and quality
- **Audio:** AAC encoding @ 128 Kbps, 44.1 kHz sampling rate
- **Orientation Support:** Automatic portrait/landscape detection
- **Camera Selection:** Front or back camera
- **Flash Support:** Torch mode during recording

### User Interface
- **Minimal Design:** Custom background image with invisible overlay controls
- **No Preview:** Clean interface without camera preview
- **Two Interaction Points:**
  - Top-left corner: Settings menu access
  - Center area: Start/stop recording

### Home Screen Widget
- **1×1 Compact Widget:** Minimal space usage
- **Quick Record:** Single tap to toggle recording
- **Custom Icon:** Red circular button with transparent background

### Storage
- **Location:** Movies/BackgroundVideoRecorder/
- **Format:** MP4 container
- **Naming:** VID_YYYYMMDD_HHMMSS.mp4
- **Immediate Indexing:** Automatic media scan for instant gallery availability

---

## Technical Specifications

### Platform
- **Minimum SDK:** Android 8.0 (API 26)
- **Target SDK:** API 36
- **Compile SDK:** API 36

### Key Dependencies
- Camera2 API (platform `android.hardware.camera2`)
- Material Components
- AndroidX Core KTX
- AndroidX Preference KTX

### Permissions Required
- Camera
- Record Audio
- Storage (Android 9 and below)
- Notifications (Android 13+)
- Foreground Service
- Vibrate

---

## Requirements

### Device Requirements
- Android Version: 8.0 (Oreo) or higher
- Camera with video recording capability
- 8K camera support for 8K recording
- Storage: ~750 MB per minute for 8K video

### Development Requirements
- Android Studio 2023.1.1+
- JDK 17 or higher
- Gradle 8.9
- Kotlin 1.9.0+

---

## Installation

### For End Users
1. Install APK file
2. Grant Camera, Microphone, and Notification permissions
3. (Optional) Add home screen widget

### For Developers
1. Open project in Android Studio
2. Build → Clean Project
3. Build → Rebuild Project
4. Run on device

---

## User Guide

### Recording Video

#### From Main App
1. Launch app
2. Tap center of screen (red button area)
3. Recording starts immediately
4. Tap center again to stop recording
5. Video saved to Movies/BackgroundVideoRecorder/

#### From Widget
1. Add widget to home screen (1×1 size)
2. Tap widget icon
3. Launches app and starts recording
4. Return to app to stop recording

### Accessing Recorded Videos

**Location:** Movies/BackgroundVideoRecorder/

Videos appear immediately in Gallery app after recording completes due to automatic media scanning.

### Background Recording

1. Start recording from app
2. Press Home button or switch apps
3. Recording continues in background
4. Notification shows "Recording in progress"
5. Return to app to stop recording

---

## Settings Reference

### Video Settings

#### Video Quality
- Options: 1080p, 2K, 4K, 8K
- Default: 1080p
- Note: Higher quality = larger file size

#### Default Camera
- Options: Back Camera, Front Camera
- Default: Back Camera

#### Enable Autofocus
- Type: Switch (On/Off)
- Default: On
- Continuous autofocus during recording

#### Video Stabilization
- Type: Switch (On/Off)
- Default: On
- Hardware video stabilization (if available)

#### Enable Flashlight
- Type: Switch (On/Off)
- Default: Off
- Turn on torch while recording

### Recording Settings

#### Vibrate on Start
- Type: Switch (On/Off)
- Default: On
- Haptic feedback when recording starts

#### Shutter Sound
- Type: Switch (On/Off)
- Default: On
- Audio feedback when recording starts

#### Stop Notification
- Type: Switch (On/Off)
- Default: On
- Show notification when recording stops

### Storage Settings

#### Storage Location
- Type: Information (read-only)
- Location: Movies/BackgroundVideoRecorder
- All videos saved to this folder

---

## Developer Guide

### Project Structure
```
app/src/main/java/com/example/backgroundvideorecorder/
├── MainActivity.kt                 # Main activity
├── VideoRecordingService.kt        # Recording service
├── VideoRecordingWidget.kt         # Home screen widget
├── SettingsActivity.kt             # Settings screen
└── PreferencesManager.kt           # Settings manager
```

### Key Classes

#### MainActivity.kt
- Main application entry point
- Permission handling
- Service communication

#### VideoRecordingService.kt
- Camera2 API management
- MediaRecorder configuration
- Video encoding
- File management
- Notification management

#### PreferencesManager.kt
- SharedPreferences wrapper
- Settings storage
- Default values

#### VideoRecordingWidget.kt
- Home screen widget provider
- Quick recording access

### Camera2 Implementation

#### Quality to Size Mapping
```kotlin
val videoSize = when (quality) {
    QUALITY_8K -> Size(7680, 4320)
    QUALITY_4K -> Size(3840, 2160)
    QUALITY_2K -> Size(2560, 1440)
    QUALITY_1080P -> Size(1920, 1080)
}
```

#### Bitrate Configuration
```kotlin
val bitrate = when (quality) {
    QUALITY_8K -> 100_000_000  // 100 Mbps
    QUALITY_4K -> 50_000_000   // 50 Mbps
    QUALITY_2K -> 20_000_000   // 20 Mbps
    QUALITY_1080P -> 10_000_000 // 10 Mbps
}
```

---

## Troubleshooting

### Common Issues

#### Gallery Shows 0:00 Duration Right After Recording
- On Android 10+, the app uses `IS_PENDING` while recording and clears it on stop so Gallery can read the final duration immediately.
- If you still see a brief 0:00, wait a few seconds and reopen Gallery.

#### Playback Stops Early (Truncated Video)
- The recorder now finalizes the file more safely by stopping the capture session before stopping `MediaRecorder`.
- If you still see truncation, try a lower quality (e.g., 4K/2K) and ensure the device isn’t overheating.

#### App Crashes on Launch
- Check permissions are granted
- Reinstall app
- Verify device API level (minimum API 24)

#### Recording Fails to Start
- Close other camera apps
- Free up storage space
- Grant camera permission

#### Video Not Found in Gallery
- Wait 30 seconds and refresh gallery
- Check: Movies/BackgroundVideoRecorder/
- Clear gallery app cache

#### App Stops Recording in Background
- Disable battery optimization for app
- Close other apps to free memory
- Don't force-stop the app

#### Widget Not Working
- Remove and re-add widget
- Reinstall app
- Try different launcher

---

## Known Limitations

### Technical Limitations
1. **8K Recording:** High battery consumption, heat generation, large files
2. **Background Recording:** May be terminated by battery optimization
3. **Widget:** Cannot show recording status (static icon)
4. **Camera:** Cannot record from front and back simultaneously
5. **Storage:** Fixed location (Movies/BackgroundVideoRecorder)

### Design Limitations
1. **No Preview:** Cannot see what's being recorded
2. **Minimal UI:** No visual recording indicator in app
3. **Single Purpose:** No editing, playback, or sharing features

### Device-Specific
- Samsung: Game Optimizer may limit performance
- Pixel: Adaptive Battery may stop service
- OnePlus/Oppo: Aggressive app killing

---

## Performance Considerations

### Battery Life
- 8K Recording: ~15-20% per 10 minutes
- 4K Recording: ~8-10% per 10 minutes
- Flashlight: Adds ~3-5% per 10 minutes

### Storage Usage
| Quality | Size per Minute | Size per Hour |
|---------|-----------------|---------------|
| 8K UHD  | ~750 MB         | ~45 GB        |
| 4K UHD  | ~375 MB         | ~22 GB        |
| 2K QHD  | ~150 MB         | ~9 GB         |
| 1080p FHD| ~75 MB         | ~4.5 GB       |

### Recommendations

1. **For Maximum Quality:**
   - Use 8K setting
   - Keep recordings under 10 minutes
   - Ensure good lighting

2. **For Long Recordings:**
   - Use 4K or 2K setting
   - Disable battery optimization
   - Keep device plugged in

3. **For Battery Efficiency:**
   - Use 1080p or 2K setting
   - Disable flashlight
   - Close other apps

---

## Quick Reference

### File Locations
- **Videos:** `/sdcard/Movies/BackgroundVideoRecorder/`
- **Settings:** SharedPreferences

### Key Components
- **Main Activity:** `MainActivity.kt`
- **Recording Service:** `VideoRecordingService.kt`
- **Settings Manager:** `PreferencesManager.kt`
- **Widget:** `VideoRecordingWidget.kt`

### Important Constants
```kotlin
// Video Quality
QUALITY_1080P = "1080p"
QUALITY_2K = "2k"
QUALITY_4K = "4k"
QUALITY_8K = "8k"

// Camera
CAMERA_BACK = "back"
CAMERA_FRONT = "front"
```

### Minimum Requirements
- Android: 8.0 (API 26)
- Storage: 1 GB free minimum
- RAM: 4 GB recommended
- Camera: 8K capable (for 8K mode)

---

**End of Documentation**

*Last Updated: February 3, 2026*  
*Version: 1.0.0*
