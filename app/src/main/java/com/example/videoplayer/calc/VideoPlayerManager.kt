package com.example.videoplayer

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class VideoPlayerManager(private val context: Context) {

    private val _videoState = MutableLiveData<VideoState>()
    val videoState: LiveData<VideoState> = _videoState

    private val _controlsState = MutableLiveData<PlayerControlsState>(
        PlayerControlsState(
            isPlayEnabled = false,
            isPauseEnabled = false,
            isFileSelected = false
        )
    )
    val controlsState: LiveData<PlayerControlsState> = _controlsState

    fun selectVideo(uri: Uri) {
        _videoState.value = VideoState(
            videoUri = uri,
            isPlaying = false,
            currentPosition = 0,
            duration = 0
        )

        _controlsState.value = PlayerControlsState(
            isPlayEnabled = true,
            isPauseEnabled = false,
            isFileSelected = true
        )
    }

    fun playVideo() {
        _videoState.value?.let { currentState ->
            _videoState.value = currentState.copy(isPlaying = true)
            _controlsState.value = PlayerControlsState(
                isPlayEnabled = false,
                isPauseEnabled = true,
                isFileSelected = true
            )
        }
    }

    fun pauseVideo() {
        _videoState.value?.let { currentState ->
            _videoState.value = currentState.copy(isPlaying = false)
            _controlsState.value = PlayerControlsState(
                isPlayEnabled = true,
                isPauseEnabled = false,
                isFileSelected = true
            )
        }
    }

    fun updatePosition(position: Int) {
        _videoState.value?.let { currentState ->
            _videoState.value = currentState.copy(currentPosition = position)
        }
    }

    fun updateDuration(duration: Int) {
        _videoState.value?.let { currentState ->
            _videoState.value = currentState.copy(duration = duration)
        }
    }

    fun saveState(): VideoState? {
        return _videoState.value
    }

    fun restoreState(state: VideoState?) {
        state?.let {
            _videoState.value = it
            _controlsState.value = PlayerControlsState(
                isPlayEnabled = !it.isPlaying,
                isPauseEnabled = it.isPlaying,
                isFileSelected = it.videoUri != null
            )
        }
    }
}