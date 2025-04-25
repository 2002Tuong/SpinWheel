package com.example.home.screen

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
    private val audioPlayer: AudioPlayer,
    private val dataStore: DataStoreSource
) : ViewModel()  {

    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.shouldPlayAudio.collectLatest { shouldPlayAudio ->
                _uiState.update { it.copy(shouldPlayAudio = shouldPlayAudio) }
            }
        }

        viewModelScope.launch {
            dataStore.audioPlayName.collectLatest { name ->
                Log.d("HomeScreenViewModel", "collect: $name")
                _uiState.update { it.copy(audioName = name) }
            }
        }
    }

    fun playAudio() {
        Log.d("HomeScreenViewModel", "playAudio: ${_uiState.value.audioName}")
        _uiState.value.audioName?.let {
            audioPlayer.playFromAssets(it)
        }
    }

    fun stopAudio() {
        audioPlayer.stop()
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

   fun releaseAudio() {
       audioPlayer.release()
   }

   override fun onCleared() {
       super.onCleared()
       releaseAudio()
   }

   data class UiState(
       val shouldPlayAudio: Boolean = true,
       val audioName: String? = null
   )
}