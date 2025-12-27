package com.example.videoplayer

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.videoplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var playerManager: VideoPlayerManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openFilePicker()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            playerManager.selectVideo(it)
            binding.videoView.setVideoURI(it)
            updateFileName(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playerManager = VideoPlayerManager(this)

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        playerManager.controlsState.observe(this) { controlsState ->
            binding.btnPlay.isEnabled = controlsState.isPlayEnabled
            binding.btnPause.isEnabled = controlsState.isPauseEnabled
        }
    }

    private fun setupClickListeners() {
        binding.btnSelectFile.setOnClickListener {
            checkPermissionAndOpenPicker()
        }

        binding.btnPlay.setOnClickListener {
            playerManager.playVideo()
            binding.videoView.start()
        }

        binding.btnPause.setOnClickListener {
            playerManager.pauseVideo()
            binding.videoView.pause()
        }
    }

    private fun updateFileName(uri: Uri) {
        try {
            val fileName = getFileNameFromUri(uri)
            binding.tvFileName.text = fileName
        } catch (e: Exception) {
            binding.tvFileName.text = "Selected video"
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        return when (uri.scheme) {
            "content" -> {
                val cursor = contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val displayNameIndex = it.getColumnIndex("_display_name")
                        if (displayNameIndex != -1) {
                            return it.getString(displayNameIndex)
                        }
                    }
                }
                uri.lastPathSegment ?: "Unknown"
            }
            "file" -> {
                uri.lastPathSegment ?: "Unknown"
            }
            else -> uri.toString().substringAfterLast('/')
        }
    }

    private fun checkPermissionAndOpenPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val permission = android.Manifest.permission.READ_EXTERNAL_STORAGE
            
            when {
                ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                    openFilePicker()
                }
                shouldShowRequestPermissionRationale(permission) -> {
                    showPermissionRationaleDialog(permission)
                }
                else -> {
                    requestPermissionLauncher.launch(permission)
                }
            }
        } else {
            openFilePicker()
        }
    }

    private fun openFilePicker() {
        filePickerLauncher.launch("video/*")
    }

    private fun showPermissionRationaleDialog(permission: String) {
        AlertDialog.Builder(this)
            .setTitle("Permission Required")
            .setMessage("Storage permission is required to select video files")
            .setPositiveButton("OK") { _, _ ->
                requestPermissionLauncher.launch(permission)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        if (binding.videoView.isPlaying) {
            binding.videoView.pause()
        }
    }
}