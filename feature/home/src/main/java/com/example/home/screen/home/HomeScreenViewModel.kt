package com.example.home.screen.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datastore.DataStoreSource
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val dataStore: DataStoreSource,
    private val audioPlayer: AudioPlayer
) : ViewModel()  {

    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()
    private var audioName: String = ""
    init {
        viewModelScope.launch {
            dataStore.shouldPlayAudio.collectLatest { shouldPlayAudio ->
                _uiState.update { it.copy(shouldPlayAudio = shouldPlayAudio) }
            }
        }

        viewModelScope.launch {
            dataStore.audioPlayName.collectLatest { fileName ->
                audioName = fileName
            }
        }
    }


   fun disableAudio() {
       viewModelScope.launch(Dispatchers.IO) {
           dataStore.disableAudio()
       }
   }

   fun enableAudio() {
       viewModelScope.launch(Dispatchers.IO) {
           dataStore.enableAudio()
       }
   }

    fun playAudioIfNeed() {
        if (_uiState.value.shouldPlayAudio) {
            if (audioName.isNotEmpty()) {
                Log.d("xxx", "playAudioIfNeed: $audioName")
                audioPlayer.playRepeat(audioName)
            } else {
                audioPlayer.play()
            }

        }
    }

   data class UiState(
       val shouldPlayAudio: Boolean = true,
   )
}