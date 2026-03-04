package com.example.comunidadfrontmobile.core.util

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class MediaCaptureHelper(
    private val activity: Activity,
    private val onPhotoCapture: (Uri, File) -> Unit,
    private val onAudioCapture: (File) -> Unit,
    private val onVideoCapture: (Uri, File) -> Unit,
    private val onError: (String) -> Unit
) {
    
    private var currentPhotoUri: Uri? = null
    private var currentPhotoFile: File? = null
    private var currentVideoUri: Uri? = null
    private var currentVideoFile: File? = null
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var isRecording = false
    
    // Launchers
    private var cameraLauncher: ActivityResultLauncher<Uri>? = null
    private var videoLauncher: ActivityResultLauncher<Uri>? = null
    private var cameraPermissionLauncher: ActivityResultLauncher<String>? = null
    private var audioPermissionLauncher: ActivityResultLauncher<Array<String>>? = null
    
    fun registerLaunchers(
        cameraLauncher: ActivityResultLauncher<Uri>,
        cameraPermissionLauncher: ActivityResultLauncher<String>,
        audioPermissionLauncher: ActivityResultLauncher<Array<String>>,
        videoLauncher: ActivityResultLauncher<Uri>
    ) {
        this.cameraLauncher = cameraLauncher
        this.cameraPermissionLauncher = cameraPermissionLauncher
        this.audioPermissionLauncher = audioPermissionLauncher
        this.videoLauncher = videoLauncher
    }
    
    // ==================== FOTO ====================
    
    fun capturePhoto() {
        when {
            hasCameraPermission() -> launchCamera()
            else -> requestCameraPermission()
        }
    }
    
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestCameraPermission() {
        cameraPermissionLauncher?.launch(Manifest.permission.CAMERA)
    }
    
    fun onCameraPermissionResult(granted: Boolean) {
        if (granted) {
            launchCamera()
        } else {
            onError("Permiso de cámara denegado")
        }
    }
    
    private fun launchCamera() {
        try {
            val photoFile = createImageFile()
            currentPhotoFile = photoFile
            currentPhotoUri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                photoFile
            )
            currentPhotoUri?.let { uri ->
                cameraLauncher?.launch(uri)
            }
        } catch (e: IOException) {
            onError("Error al crear archivo de foto: ${e.message}")
        }
    }
    
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = activity.getExternalFilesDir("Pictures")
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }
    
    fun onCameraResult(success: Boolean) {
        if (success) {
            val uri = currentPhotoUri
            val file = currentPhotoFile
            if (uri != null && file != null && file.exists()) {
                onPhotoCapture(uri, file)
            } else {
                onError("Error al capturar foto")
            }
        }
    }
    
    // ==================== AUDIO ====================
    
    fun recordAudio() {
        when {
            isRecording -> stopRecording()
            hasAudioPermissions() -> startRecording()
            else -> requestAudioPermissions()
        }
    }
    
    private fun hasAudioPermissions(): Boolean {
        val micPermission = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        
        // Para Android 13+, verificar permiso de audio
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val audioPermission = ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.READ_MEDIA_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            micPermission && audioPermission
        } else {
            micPermission
        }
    }
    
    private fun requestAudioPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        }
        audioPermissionLauncher?.launch(permissions)
    }
    
    fun onAudioPermissionsResult(permissions: Map<String, Boolean>) {
        if (permissions.values.all { it }) {
            startRecording()
        } else {
            onError("Permisos de audio denegados")
        }
    }
    
    private fun startRecording() {
        try {
            audioFile = createAudioFile()
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(activity)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile?.absolutePath)
                
                prepare()
                start()
            }
            
            isRecording = true
        } catch (e: Exception) {
            onError("Error al iniciar grabación: ${e.message}")
            releaseMediaRecorder()
        }
    }
    
    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
            
            audioFile?.let { file ->
                if (file.exists() && file.length() > 0) {
                    onAudioCapture(file)
                } else {
                    onError("Archivo de audio vacío")
                }
            } ?: onError("Error al guardar audio")
            
        } catch (e: Exception) {
            onError("Error al detener grabación: ${e.message}")
            releaseMediaRecorder()
        }
    }
    
    private fun createAudioFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = activity.getExternalFilesDir("Audio")
        return File(storageDir, "AUDIO_${timeStamp}.m4a")
    }
    
    private fun releaseMediaRecorder() {
        mediaRecorder?.release()
        mediaRecorder = null
        isRecording = false
    }
    
    fun isCurrentlyRecording(): Boolean = isRecording
    
    fun cleanup() {
        releaseMediaRecorder()
    }
    
    // ==================== VIDEO ====================
    
    fun captureVideo() {
        when {
            hasCameraPermission() -> launchVideo()
            else -> requestCameraPermission()
        }
    }
    
    private fun launchVideo() {
        try {
            val videoFile = createVideoFile()
            currentVideoFile = videoFile
            currentVideoUri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                videoFile
            )
            currentVideoUri?.let { uri ->
                videoLauncher?.launch(uri)
            }
        } catch (e: IOException) {
            onError("Error al crear archivo de video: ${e.message}")
        }
    }
    
    private fun createVideoFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = activity.getExternalFilesDir("Videos")
        return File.createTempFile(
            "VIDEO_${timeStamp}_",
            ".mp4",
            storageDir
        )
    }
    
    fun onVideoResult(success: Boolean) {
        if (success) {
            val uri = currentVideoUri
            val file = currentVideoFile
            if (uri != null && file != null && file.exists()) {
                onVideoCapture(uri, file)
            } else {
                onError("Error al capturar video")
            }
        }
    }
}
