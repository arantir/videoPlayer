package com.example.videoplayer

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class VideoState(
    val videoUri: Uri? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Int = 0,
    val duration: Int = 0
) : Parcelable

data class PlayerControlsState(
    val isPlayEnabled: Boolean = false,
    val isPauseEnabled: Boolean = false,
    val isFileSelected: Boolean = false
)