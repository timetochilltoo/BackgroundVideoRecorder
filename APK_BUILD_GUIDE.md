# APK Build Guide - Background Video Recorder

## Quick Methods

### Method 1: Debug APK (Quick & Easy)
**For testing only - Use this for personal use on your devices**

1. **In Android Studio:**
   - Open your project
   - Click **Build** menu → **Build Bundle(s) / APK(s)** → **Build APK(s)**
   - Wait for build to complete
   - Click **"locate"** link in the notification popup

2. **APK Location:**
   ```
   C:\Users\patri\AndroidStudioProjects\BackgroundVideoRecorder\app\build\outputs\apk\debug\app-debug.apk
   ```

3. **Install on Device:**
   - Transfer APK to your phone via USB, email, or cloud
   - Open the APK file on your phone
   - Tap "Install"
   - Grant "Install from Unknown Sources" if prompted

---

### Method 2: Release APK (Signed - For Distribution)
**For sharing with others or publishing**

## Step-by-Step: Generate Signed Release APK

### Step 1: Create Keystore (First Time Only)

1. **In Android Studio:**
   - Click **Build** menu → **Generate Signed Bundle / APK**
   - Select **APK**
   - Click **Next**

2. **Create New Keystore:**
   - Click **"Create new..."**
   - Fill in the form:

   ```
   Key store path: C:\Users\patri\AndroidStudioProjects\BackgroundVideoRecorder\background-video-recorder.jks
   Password: [Choose a strong password - SAVE THIS!]
   Confirm: [Same password]
   
   Alias: background-video-recorder
   Password: [Choose an alias password - SAVE THIS!]
   Confirm: [Same password]
   Validity: 25 years (default)
   
   Certificate:
   First and Last Name: Your Name
   Organizational Unit: (Optional)
   Organization: (Optional)
   City: (Optional)
   State: (Optional)
   Country Code: US (or your country)
   ```

3. **Click OK**

⚠️ **IMPORTANT:** Save your keystore file and passwords securely! You'll need them for future updates.

### Step 2: Build Signed APK

1. **After creating keystore (or if you already have one):**
   - Key store path: Browse to your .jks file
   - Key store password: Enter your password
   - Key alias: Select your alias
   - Key password: Enter alias password
   - Click **Next**

2. **Select Build Options:**
   - Destination Folder: (default is fine)
   - Build Variants: Select **release**
   - Signature Versions: Check **V1** and **V2** (both)
   - Click **Finish**

3. **Wait for Build:**
   - Android Studio will build and sign the APK
   - Notification will appear when complete

4. **APK Location:**
   ```
   C:\Users\patri\AndroidStudioProjects\BackgroundVideoRecorder\app\release\app-release.apk
   ```

---

## Alternative Method: Using Gradle Command

### Build Debug APK via Terminal

1. **Open Terminal in Android Studio** (Alt + F12)

2. **Run command:**
   ```bash
   gradlew assembleDebug
   ```

3. **APK Location:**
   ```
   app\build\outputs\apk\debug\app-debug.apk
   ```

### Build Release APK via Terminal (Requires keystore setup)

1. **Open Terminal in Android Studio**

2. **Run command:**
   ```bash
   gradlew assembleRelease
   ```

3. **APK Location:**
   ```
   app\build\outputs\apk\release\app-release.apk
   ```

---

## Installing APK on Your Device

### Method 1: Via USB Cable

1. **Connect phone to computer via USB**
2. **Copy APK to phone:**
   - Open phone's file system in File Explorer
   - Copy APK to Downloads folder
3. **On phone:**
   - Open File Manager / My Files
   - Navigate to Downloads
   - Tap the APK file
   - Tap "Install"
   - Allow installation from unknown sources if prompted

### Method 2: Via Google Drive / Dropbox

1. **Upload APK to cloud storage**
2. **On phone:**
   - Open cloud storage app
   - Download the APK
   - Open downloaded file
   - Tap "Install"

### Method 3: Via Email

1. **Email APK to yourself** (if under 25 MB)
2. **On phone:**
   - Open email
   - Download attachment
   - Open APK file
   - Tap "Install"

### Method 4: Direct Install (ADB)

1. **Connect phone via USB**
2. **Enable USB Debugging on phone:**
   - Settings → About Phone → Tap "Build Number" 7 times
   - Settings → Developer Options → Enable "USB Debugging"
3. **In Android Studio Terminal:**
   ```bash
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

---

## APK Types Explained

### Debug APK
- **Purpose:** Testing and personal use
- **Signing:** Automatically signed with debug certificate
- **Size:** Slightly larger (includes debug symbols)
- **Security:** Less secure
- **Good for:** Your own devices (S24 Ultra, Fold 6)

### Release APK
- **Purpose:** Distribution to others, publishing
- **Signing:** Signed with your personal keystore
- **Size:** Optimized and smaller
- **Security:** More secure
- **Good for:** Sharing with friends, publishing

---

## Optimizing Release APK

### Enable Code Shrinking (Optional)

1. **Edit:** `app/build.gradle.kts`

2. **Find `buildTypes` section and modify `release`:**
   ```kotlin
   release {
       isMinifyEnabled = true
       isShrinkResources = true
       proguardFiles(
           getDefaultProguardFile("proguard-android-optimize.txt"),
           "proguard-rules.pro"
       )
   }
   ```

3. **Build again:**
   - Build → Generate Signed Bundle / APK
   - Select APK → Next → Finish

**Benefits:**
- Smaller APK size (can reduce by 30-50%)
- Faster app performance
- Code obfuscation (harder to reverse engineer)

**Note:** First build with minification may take longer and might require fixing ProGuard rules if errors occur.

---

## Troubleshooting

### Build Fails

**Problem:** Build errors appear

**Solutions:**
1. **Clean Project:**
   - Build → Clean Project
   - Build → Rebuild Project

2. **Invalidate Caches:**
   - File → Invalidate Caches → Invalidate and Restart

3. **Check Gradle Sync:**
   - File → Sync Project with Gradle Files

### Keystore Problems

**Problem:** Lost keystore password

**Solution:**
- Unfortunately, if you lose your keystore password, you cannot update your app
- You'll need to create a new keystore and treat it as a new app
- Always backup your keystore file!

**Problem:** Cannot find keystore file

**Solution:**
- Search your computer for `.jks` or `.keystore` files
- Check: `C:\Users\patri\AndroidStudioProjects\BackgroundVideoRecorder\`

### Installation Fails on Device

**Problem:** "App not installed" error

**Solutions:**
1. **Uninstall old version first:**
   - Settings → Apps → Background Video Recorder → Uninstall
   - Then install new APK

2. **Enable Unknown Sources:**
   - Settings → Security → Install unknown apps
   - Allow your file manager/browser

3. **Check Storage:**
   - Ensure phone has at least 100 MB free space

4. **Different Signature:**
   - If previously installed from Play Store or different keystore
   - Must uninstall old version first

---

## APK File Names

### Debug APK
```
app-debug.apk
```

### Release APK (Default)
```
app-release.apk
```

### Recommended Naming for Distribution
Rename to include version:
```
BackgroundVideoRecorder-v1.0.0.apk
```

---

## Sharing Your APK

### Safe Sharing Methods

1. **Google Drive / Dropbox:**
   - Upload APK
   - Share link with recipients
   - Recipients download and install

2. **Direct File Transfer:**
   - USB transfer
   - Bluetooth
   - Nearby Share (Android)

3. **Email:**
   - Attach APK (if under size limit)
   - Or share download link

4. **Self-Hosting:**
   - Upload to your web server
   - Share download URL

### What to Include When Sharing

1. **APK File**
2. **Installation Instructions:**
   ```
   Installation Steps:
   1. Download BackgroundVideoRecorder-v1.0.0.apk
   2. Open the file on your Android device
   3. Tap "Install"
   4. If prompted, allow installation from this source
   5. Open app and grant Camera and Microphone permissions
   ```

3. **Minimum Requirements:**
   ```
   Requirements:
   - Android 7.0 or higher
   - Camera with video recording
   - Recommended: Samsung Galaxy S24 Ultra or Z Fold 6 for 8K
   ```

---

## Version Management

### Updating Version Number

Before building new release:

1. **Edit:** `app/build.gradle.kts`

2. **Find `defaultConfig` section:**
   ```kotlin
   defaultConfig {
       applicationId = "com.example.backgroundvideorecorder"
       minSdk = 24
       targetSdk = 36
       versionCode = 1        // Increment this (1, 2, 3, ...)
       versionName = "1.0.0"  // Update this (1.0.0, 1.0.1, 1.1.0, ...)
   }
   ```

3. **Update both values:**
   - `versionCode`: Must increase by 1 each release (Android requirement)
   - `versionName`: Visible to users (e.g., "1.0.0" → "1.0.1")

4. **Sync and rebuild**

---

## Quick Command Reference

### Build Commands (in Terminal)

```bash
# Clean build
gradlew clean

# Build debug APK
gradlew assembleDebug

# Build release APK (requires keystore)
gradlew assembleRelease

# Install debug APK directly to connected device
gradlew installDebug

# Build and install release APK
gradlew installRelease

# Check build configuration
gradlew tasks
```

---

## Checklist Before Building Release APK

- [ ] Code is tested and working
- [ ] Version number updated in build.gradle.kts
- [ ] DOCUMENTATION.md is up to date
- [ ] Keystore file is backed up
- [ ] Keystore passwords are saved securely
- [ ] Debug logging is disabled (optional)
- [ ] All TODO comments are resolved
- [ ] App tested on target devices (S24 Ultra, Fold 6)

---

## Summary

### For Personal Use (Quick)
1. Build → Build Bundle(s) / APK(s) → Build APK(s)
2. Find APK in: `app\build\outputs\apk\debug\app-debug.apk`
3. Transfer to phone and install

### For Distribution (Proper)
1. Build → Generate Signed Bundle / APK
2. Create keystore (first time)
3. Select release variant
4. Find APK in: `app\release\app-release.apk`
5. Share with others

---

## Need Help?

### Common Questions

**Q: Which APK should I use?**  
A: For your S24 Ultra and Fold 6 only → Debug APK is fine  
   For sharing with others → Use signed Release APK

**Q: How big is the APK?**  
A: ~10-20 MB depending on resources and optimization

**Q: Can I install on multiple devices?**  
A: Yes! The same APK works on all compatible Android devices

**Q: Do I need Google Play Store?**  
A: No! This is a standalone APK that installs directly

**Q: What if I lost my keystore?**  
A: Create a new one, but you cannot update apps signed with the old keystore

---

**Last Updated:** January 24, 2025  
**App Version:** 1.0.0
