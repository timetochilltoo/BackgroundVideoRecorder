package com.example.backgroundvideorecorder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val PERMISSIONS_REQUEST_CODE = 100
    private val requiredPermissions = mutableListOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    ).apply {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()

    private lateinit var recordButton: View
    private lateinit var menuButton: View
    private lateinit var stopIcon: View
    private lateinit var statusLabel: TextView
    private lateinit var statusDescription: TextView
    private lateinit var recordHint: TextView
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        preferencesManager = PreferencesManager(this)

        initializeViews()
        checkPermissions()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        updateRecordingUi()
    }

    private fun initializeViews() {
        recordButton = findViewById(R.id.recordButton)
        menuButton = findViewById(R.id.menuButton)
        stopIcon = findViewById(R.id.stopIcon)
        statusLabel = findViewById(R.id.statusLabel)
        statusDescription = findViewById(R.id.statusDescription)
        recordHint = findViewById(R.id.recordHint)
    }

    private fun setupClickListeners() {
        recordButton.setOnClickListener {
            if (VideoRecordingService.isRecording) {
                stopRecording()
            } else {
                startRecording()
            }
        }

        menuButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun startRecording() {
        if (!hasAllPermissions()) {
            Toast.makeText(this, "Please grant all permissions", Toast.LENGTH_SHORT).show()
            checkPermissions()
            return
        }

        val intent = Intent(this, VideoRecordingService::class.java)
        intent.action = VideoRecordingService.ACTION_START_RECORDING
        ContextCompat.startForegroundService(this, intent)
        updateRecordingUi(isRecording = true)
    }

    private fun stopRecording() {
        val intent = Intent(this, VideoRecordingService::class.java)
        intent.action = VideoRecordingService.ACTION_STOP_RECORDING
        startService(intent)
        updateRecordingUi(isRecording = false)
    }

    private fun updateRecordingUi(isRecording: Boolean = VideoRecordingService.isRecording) {
        recordButton.setBackgroundResource(
            if (isRecording) R.drawable.bg_record_active else R.drawable.bg_record_idle
        )
        stopIcon.visibility = if (isRecording) View.VISIBLE else View.GONE
        statusLabel.text = getString(
            if (isRecording) R.string.status_recording else R.string.status_ready
        )
        statusDescription.text = getString(
            if (isRecording) R.string.status_recording_description else R.string.status_ready_description
        )
        recordHint.text = getString(
            if (isRecording) R.string.tap_to_stop else R.string.tap_to_record
        )
    }

    private fun checkPermissions() {
        val permissionsNeeded = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsNeeded.toTypedArray(),
                PERMISSIONS_REQUEST_CODE
            )
        }
    }

    private fun hasAllPermissions(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show()
                updateRecordingUi()
            } else {
                Toast.makeText(this, "Some permissions denied", Toast.LENGTH_LONG).show()
            }
        }
    }

}
