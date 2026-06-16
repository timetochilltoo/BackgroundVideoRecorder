# Background Video Recorder

A fully-featured Android application for recording videos in the background with extensive customization options.

## Features

### Core Functionality
- **Background Recording**: Record videos without keeping the app open
- **Minimal UI (No Preview)**: Tap-to-record screen without a camera preview
- **Widget Support**: Quick start/stop recording from home screen widget
- **Foreground Service**: Ensures reliable recording even when app is minimized

### Video Settings
- **Multiple Resolution Options**: 1080p, 2K, 4K, 8K
- **Camera Selection**: Choose between front and back camera
- **Autofocus**: Enable/disable automatic focus
- **Video Stabilization**: Reduce camera shake during recording
- **Flashlight**: Toggle flashlight while recording

### Recording Options
- **Vibration Feedback**: Vibrate when recording starts
- **Shutter Sound**: Audio feedback when recording begins
- **Stop Notification**: Get notified when recording stops with file location
- **Storage Selection**: Choose between internal or external storage

## Requirements

- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: API 36
- **Permissions**: Camera, Record Audio, Storage (Android 9 and below), Vibrate, Foreground Service, Post Notifications (Android 13+)

## Installation

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on your device or emulator

## Usage

### Main Activity
1. Launch the app and grant permissions
2. Tap the center area to start recording
3. Tap again to stop recording
4. Access Settings to customize

### Notes
- On Android 10+, the app finalizes recordings using MediaStore `IS_PENDING` to make duration available quickly in Gallery.
- If Gallery briefly shows 0:00, wait a few seconds and reopen.

### Home Screen Widget
1. Long press on home screen → Widgets
2. Find "Background Video Recorder"
3. Drag to home screen
4. Use widget button to start/stop recording

### Settings
- Video Quality, Camera, Autofocus, Stabilization, Flashlight
- Vibration, Shutter Sound, Notifications
- Storage Location

## Technical Details

- **Language**: Kotlin
- **Camera**: Camera2 API (direct `android.hardware.camera2` usage)
- **Service**: Foreground `Service`
- **UI**: Material Components (XML layouts)
- **Videos**: Saved as `VID_yyyyMMdd_HHmmss.mp4`

## Project Structure

```
app/src/main/java/com/example/backgroundvideorecorder/
├── MainActivity.kt              # Main UI with camera preview
├── VideoRecordingService.kt     # Background recording service
├── SettingsActivity.kt          # Settings management
├── VideoRecordingWidget.kt      # Home screen widget
└── PreferencesManager.kt        # Settings persistence
```

## Build and Run

```bash
./gradlew build
./gradlew installDebug
```

All features are ready to use!
