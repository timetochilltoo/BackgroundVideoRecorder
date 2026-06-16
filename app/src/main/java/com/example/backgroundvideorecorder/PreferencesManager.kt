package com.example.backgroundvideorecorder

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    companion object {
        const val KEY_VIDEO_QUALITY = "video_quality"
        const val KEY_CAMERA_FACING = "camera_facing"
        const val KEY_ENABLE_STABILIZATION = "enable_stabilization"
        const val KEY_ENABLE_FLASHLIGHT = "enable_flashlight"
        const val KEY_VIBRATE_ON_START = "vibrate_on_start"
        const val KEY_SHUTTER_SOUND = "shutter_sound"
        const val KEY_SHOW_STOP_NOTIFICATION = "show_stop_notification"
        const val KEY_STORAGE_LOCATION = "storage_location"
        const val KEY_ENABLE_AUTOFOCUS = "enable_autofocus"
        
        const val QUALITY_1080P = "1080p"
        const val QUALITY_2K = "2k"
        const val QUALITY_4K = "4k"
        const val QUALITY_8K = "8k"
        
        const val CAMERA_BACK = "back"
        const val CAMERA_FRONT = "front"
        
        const val STORAGE_MOVIES = "movies"
        const val STORAGE_DCIM = "dcim"
        const val STORAGE_DOWNLOADS = "downloads"
    }

    fun getVideoQuality(): String {
        return prefs.getString(KEY_VIDEO_QUALITY, QUALITY_1080P) ?: QUALITY_1080P
    }

    fun setVideoQuality(quality: String) {
        prefs.edit().putString(KEY_VIDEO_QUALITY, quality).apply()
    }

    fun getCameraFacing(): String {
        return prefs.getString(KEY_CAMERA_FACING, CAMERA_BACK) ?: CAMERA_BACK
    }

    fun setCameraFacing(facing: String) {
        prefs.edit().putString(KEY_CAMERA_FACING, facing).apply()
    }

    fun isStabilizationEnabled(): Boolean {
        return prefs.getBoolean(KEY_ENABLE_STABILIZATION, true)
    }

    fun setStabilizationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLE_STABILIZATION, enabled).apply()
    }

    fun isFlashlightEnabled(): Boolean {
        return prefs.getBoolean(KEY_ENABLE_FLASHLIGHT, false)
    }

    fun setFlashlightEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLE_FLASHLIGHT, enabled).apply()
    }

    fun isVibrateOnStartEnabled(): Boolean {
        return prefs.getBoolean(KEY_VIBRATE_ON_START, true)
    }

    fun setVibrateOnStartEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATE_ON_START, enabled).apply()
    }

    fun isShutterSoundEnabled(): Boolean {
        return prefs.getBoolean(KEY_SHUTTER_SOUND, true)
    }

    fun setShutterSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHUTTER_SOUND, enabled).apply()
    }

    fun isShowStopNotificationEnabled(): Boolean {
        return prefs.getBoolean(KEY_SHOW_STOP_NOTIFICATION, true)
    }

    fun setShowStopNotificationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_STOP_NOTIFICATION, enabled).apply()
    }

    fun getStorageLocation(): String {
        return prefs.getString(KEY_STORAGE_LOCATION, STORAGE_MOVIES) ?: STORAGE_MOVIES
    }

    fun setStorageLocation(location: String) {
        prefs.edit().putString(KEY_STORAGE_LOCATION, location).apply()
    }

    fun isAutofocusEnabled(): Boolean {
        return prefs.getBoolean(KEY_ENABLE_AUTOFOCUS, true)
    }

    fun setAutofocusEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLE_AUTOFOCUS, enabled).apply()
    }
}
