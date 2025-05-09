package com.example.home.screen.setting

import androidx.lifecycle.ViewModel
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    audioPlayer: AudioPlayer,
) : ViewModel() {
    init {
        audioPlayer.stop()
    }
}