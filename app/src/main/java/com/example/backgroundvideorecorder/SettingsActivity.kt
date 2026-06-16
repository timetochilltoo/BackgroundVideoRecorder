package com.example.backgroundvideorecorder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.ListPreference
import androidx.preference.PreferenceFragmentCompat

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        setSupportActionBar(findViewById(R.id.settingsToolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_arrow_back_24)
        
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings_container, SettingsFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)
            
            val videoQualityPref = findPreference<ListPreference>(PreferencesManager.KEY_VIDEO_QUALITY)
            videoQualityPref?.summaryProvider = ListPreference.SimpleSummaryProvider.getInstance()
            
            val cameraFacingPref = findPreference<ListPreference>(PreferencesManager.KEY_CAMERA_FACING)
            cameraFacingPref?.summaryProvider = ListPreference.SimpleSummaryProvider.getInstance()
        }
    }
}
