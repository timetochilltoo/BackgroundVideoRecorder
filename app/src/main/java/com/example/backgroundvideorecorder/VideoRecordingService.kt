package com.example.backgroundvideorecorder

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.hardware.camera2.*
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.media.MediaCodecList
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.MediaFormat
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.Surface
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class VideoRecordingService : Service() {

    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var mediaRecorder: MediaRecorder? = null
    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null
    
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var cameraManager: CameraManager
    private var mediaPlayer: MediaPlayer? = null
    private var currentVideoFile: File? = null
    private var currentVideoUri: android.net.Uri? = null
    private var currentVideoPfd: ParcelFileDescriptor? = null

    companion object {
        const val ACTION_START_RECORDING = "com.example.backgroundvideorecorder.START_RECORDING"
        const val ACTION_STOP_RECORDING = "com.example.backgroundvideorecorder.STOP_RECORDING"
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "video_recording_channel"
        const val TAG = "VideoRecordingService"
        
        var isRecording = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        preferencesManager = PreferencesManager(this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        createNotificationChannel()
        startBackgroundThread()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_RECORDING -> {
                if (!isRecording) {
                    startForeground(NOTIFICATION_ID, createRecordingNotification("Starting recording..."))
                    startVideoRecording()
                }
            }
            ACTION_STOP_RECORDING -> {
                stopVideoRecording()
            }
        }
        
        return START_STICKY
    }

    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground").also { it.start() }
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        try {
            backgroundThread?.join()
            backgroundThread = null
            backgroundHandler = null
        } catch (e: InterruptedException) {
            Log.e(TAG, "Error stopping background thread", e)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startVideoRecording() {
        try {
            val cameraId = getCameraId()
            cameraManager.openCamera(cameraId, stateCallback, backgroundHandler)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open camera", e)
            Toast.makeText(this, "Camera error: ${e.message}", Toast.LENGTH_LONG).show()
            stopSelf()
        }
    }

    private fun getCameraId(): String {
        val facing = if (preferencesManager.getCameraFacing() == PreferencesManager.CAMERA_FRONT) {
            CameraCharacteristics.LENS_FACING_FRONT
        } else {
            CameraCharacteristics.LENS_FACING_BACK
        }
        
        for (cameraId in cameraManager.cameraIdList) {
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            if (characteristics.get(CameraCharacteristics.LENS_FACING) == facing) {
                return cameraId
            }
        }
        return cameraManager.cameraIdList[0]
    }

    private val stateCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(camera: CameraDevice) {
            cameraDevice = camera
            Log.d(TAG, "Camera opened successfully")
            setupMediaRecorderAndStart()
        }

        override fun onDisconnected(camera: CameraDevice) {
            camera.close()
            cameraDevice = null
            Log.w(TAG, "Camera disconnected")
        }

        override fun onError(camera: CameraDevice, error: Int) {
            camera.close()
            cameraDevice = null
            Log.e(TAG, "Camera error: $error")
            Toast.makeText(this@VideoRecordingService, "Camera error occurred", Toast.LENGTH_SHORT).show()
            stopSelf()
        }
    }

    private fun setupMediaRecorderAndStart() {
        try {
            val videoSize = getVideoSize()
            Log.d(TAG, "Recording with resolution: ${videoSize.width}x${videoSize.height}")
            
            if (preferencesManager.isVibrateOnStartEnabled()) {
                vibrate()
            }
            if (preferencesManager.isShutterSoundEnabled()) {
                playShutterSound()
            }
            
            setupMediaRecorder(videoSize)
            startCaptureSession()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setup MediaRecorder", e)
            Toast.makeText(this, "Recording setup failed: ${e.message}", Toast.LENGTH_LONG).show()
            stopSelf()
        }
    }

    private fun getVideoSize(): Size {
        return when (preferencesManager.getVideoQuality()) {
            PreferencesManager.QUALITY_8K -> Size(7680, 4320)  // True 8K
            PreferencesManager.QUALITY_4K -> Size(3840, 2160)  // 4K UHD
            PreferencesManager.QUALITY_2K -> Size(2560, 1440)  // 2K QHD
            else -> Size(1920, 1080)  // 1080p FHD
        }
    }

    private fun setupMediaRecorder(videoSize: Size) {
        val fileName = "VID_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
        
        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        
        mediaRecorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BackgroundVideoRecorder")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
                currentVideoUri = uri
                uri?.let {
                    currentVideoPfd = contentResolver.openFileDescriptor(it, "w")
                    currentVideoPfd?.let { descriptor ->
                        setOutputFile(descriptor.fileDescriptor)
                    }
                }
            } else {
                val storageDir = getStorageDirectory()
                val videoFile = File(storageDir, fileName)
                currentVideoFile = videoFile
                setOutputFile(videoFile.absolutePath)
            }
            
            setVideoEncodingBitRate(getDynamicBitRate(videoSize))
            setVideoFrameRate(30)
            setVideoSize(videoSize.width, videoSize.height)
            setVideoEncoder(MediaRecorder.VideoEncoder.HEVC)  // H.265 for better compression
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128000)
            setAudioSamplingRate(44100)
            
            // Set orientation hint based on device rotation
            setOrientationHint(getVideoOrientation())
            
            prepare()
        }
    }

    @SuppressLint("ServiceCast")
    private fun getVideoOrientation(): Int {
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        @Suppress("DEPRECATION")
        val rotation = windowManager.defaultDisplay.rotation
        
        val cameraId = getCameraId()
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        val sensorOrientation = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
        
        val degrees = when (rotation) {
            Surface.ROTATION_0 -> 0
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
        
        val isFrontCamera = preferencesManager.getCameraFacing() == PreferencesManager.CAMERA_FRONT
        
        return if (isFrontCamera) {
            (sensorOrientation + degrees) % 360
        } else {
            (sensorOrientation - degrees + 360) % 360
        }
    }

    private fun getDynamicBitRate(videoSize: Size): Int {
        val fps = 30
        val mime = MediaFormat.MIMETYPE_VIDEO_HEVC
        val estimated = (videoSize.width.toLong() * videoSize.height.toLong() * fps * 0.12).toLong()
        val fallback = getFixedBitRate(videoSize)

        return try {
            val codecList = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            val encoderInfos = codecList.codecInfos.filter { info ->
                info.isEncoder && info.supportedTypes.any { it.equals(mime, ignoreCase = true) }
            }

            for (info in encoderInfos) {
                val caps = info.getCapabilitiesForType(mime)
                val videoCaps = caps.videoCapabilities ?: continue
                if (!videoCaps.isSizeSupported(videoSize.width, videoSize.height)) continue
                if (!videoCaps.areSizeAndRateSupported(videoSize.width, videoSize.height, fps.toDouble())) continue

                val range = videoCaps.bitrateRange
                val result = range.upper
                Log.d(TAG, "Dynamic bitrate ${info.name}: using max=${range.upper} (range ${range.lower}-${range.upper})")
                return result
            }

            Log.w(TAG, "No suitable HEVC encoder found for ${videoSize.width}x${videoSize.height}, using fallback")
            fallback
        } catch (e: Exception) {
            Log.w(TAG, "Dynamic bitrate lookup failed, using fallback", e)
            fallback
        }
    }

    private fun getFixedBitRate(videoSize: Size): Int {
        return when {
            videoSize.width >= 7680 -> 100_000_000  // 100 Mbps for 8K
            videoSize.width >= 3840 -> 50_000_000   // 50 Mbps for 4K
            videoSize.width >= 2560 -> 20_000_000   // 20 Mbps for 2K
            else -> 10_000_000                       // 10 Mbps for 1080p
        }
    }

    private fun startCaptureSession() {
        val camera = cameraDevice ?: return
        val recorder = mediaRecorder ?: return
        
        try {
            val surface = recorder.surface
            val previewRequestBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD).apply {
                addTarget(surface)
                
                // Enable torch if needed
                if (preferencesManager.isFlashlightEnabled()) {
                    set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH)
                }
            }
            
            val stateCallback = object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    try {
                        session.setRepeatingRequest(previewRequestBuilder.build(), null, backgroundHandler)
                        recorder.start()
                        isRecording = true
                        updateNotification("Recording in progress")
                        Log.d(TAG, "Recording started - Quality: ${preferencesManager.getVideoQuality()}, Orientation: ${getVideoOrientation()}°")
                        Toast.makeText(this@VideoRecordingService, "Recording started", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to start recording", e)
                        stopSelf()
                    }
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {
                    Log.e(TAG, "Failed to configure capture session")
                    Toast.makeText(this@VideoRecordingService, "Failed to start recording", Toast.LENGTH_SHORT).show()
                    stopSelf()
                }
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val outputConfig = OutputConfiguration(surface)
                val sessionConfig = SessionConfiguration(
                    SessionConfiguration.SESSION_REGULAR,
                    listOf(outputConfig),
                    ContextCompat.getMainExecutor(this),
                    stateCallback
                )
                camera.createCaptureSession(sessionConfig)
            } else {
                @Suppress("DEPRECATION")
                camera.createCaptureSession(listOf(surface), stateCallback, backgroundHandler)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create capture session", e)
            stopSelf()
        }
    }

    private fun stopVideoRecording() {
        var stopFailed = false
        try {
            try {
                captureSession?.stopRepeating()
                captureSession?.abortCaptures()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to stop capture session cleanly", e)
            }

            try {
                mediaRecorder?.stop()
            } catch (e: RuntimeException) {
                stopFailed = true
                Log.e(TAG, "MediaRecorder stop failed, output may be corrupt", e)
            }
            mediaRecorder?.release()
            mediaRecorder = null
            
            captureSession?.close()
            captureSession = null
            
            cameraDevice?.close()
            cameraDevice = null
            
            isRecording = false
            
            currentVideoPfd?.close()
            currentVideoPfd = null

            if (stopFailed) {
                currentVideoUri?.let { uri ->
                    contentResolver.delete(uri, null, null)
                }
                currentVideoFile?.let { file ->
                    file.delete()
                }
                Toast.makeText(this, "Recording failed, file discarded", Toast.LENGTH_LONG).show()
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    currentVideoUri?.let { uri ->
                        val values = ContentValues().apply {
                            put(MediaStore.Video.Media.IS_PENDING, 0)
                        }
                        contentResolver.update(uri, values, null, null)
                    }
                }

                val savedPath = currentVideoUri?.toString() ?: currentVideoFile?.absolutePath ?: "Unknown"
                Log.d(TAG, "Video saved successfully: $savedPath")
                Toast.makeText(this, "Video saved successfully!", Toast.LENGTH_SHORT).show()
                
                // Trigger media scan immediately for faster gallery update
                triggerMediaScan()
                
                if (preferencesManager.isShowStopNotificationEnabled()) {
                    showStopNotification(savedPath)
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping recording", e)
        } finally {
            stopSelf()
        }
    }
    
    private fun triggerMediaScan() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For Android 10+, MediaStore handles this automatically, but we can notify explicitly
                currentVideoUri?.let { uri ->
                    contentResolver.notifyChange(uri, null)
                    Log.d(TAG, "Media scan triggered for URI: $uri")
                }
            } else {
                // For older Android versions, trigger file system scan
                currentVideoFile?.let { file ->
                    MediaScannerConnection.scanFile(
                        this,
                        arrayOf(file.absolutePath),
                        arrayOf("video/mp4")
                    ) { path, uri ->
                        Log.d(TAG, "Media scan completed for: $path -> $uri")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error triggering media scan", e)
        }
    }

    private fun getStorageDirectory(): File {
        val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
        val dir = File(baseDir, "BackgroundVideoRecorder")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200)
        }
    }

    private fun playShutterSound() {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(this, android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION))
            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play shutter sound", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background video recording notifications"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createRecordingNotification(text: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Background Video Recorder")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        notificationManager.notify(NOTIFICATION_ID, createRecordingNotification(text))
    }

    private fun showStopNotification(videoPath: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recording Stopped")
            .setContentText("Video saved to: $videoPath")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID + 1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            mediaRecorder?.release()
            mediaRecorder = null
            captureSession?.close()
            captureSession = null
            cameraDevice?.close()
            cameraDevice = null
            currentVideoPfd?.close()
            currentVideoPfd = null
            mediaPlayer?.release()
            mediaPlayer = null
            stopBackgroundThread()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onDestroy", e)
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}
