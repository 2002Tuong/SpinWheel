package com.example.spinwheel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datastore.DataStoreSource
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val audioPlayer: AudioPlayer,
    private val dataStore: DataStoreSource
) : ViewModel() {

    private val _shouldPlayAudio = MutableStateFlow(false)

    init {

        viewModelScope.launch {
            dataStore.audioPlayName.combine(dataStore.shouldPlayAudio) { audioName, shouldPlayAudio ->
                audioName to shouldPlayAudio
            }.collectLatest { (audioName, shouldPlayAudio) ->
                _shouldPlayAudio.update { shouldPlayAudio }
                //Log.d("xxx", "shoud play audio: $shouldPlayAudio")
                if (shouldPlayAudio) {
                    Log.d("xxx", "call play")
                    audioPlayer.playRepeat(audioName)
                } else {
                    Log.d("xxx", "call stop")
                    audioPlayer.stop()
                }
            }
        }
    }

    fun play() {
        if (_shouldPlayAudio.value) {
            audioPlayer.play()
        }
    }

    fun stop() {
        if (_shouldPlayAudio.value) {
            audioPlayer.stop()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}