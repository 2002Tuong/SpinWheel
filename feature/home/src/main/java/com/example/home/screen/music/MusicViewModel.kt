package com.example.home.screen.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datastore.DataStoreSource
import com.example.utils.AudioPlayer
import com.example.utils.AudioPlayer.Companion.AUDIO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MusicViewModel @Inject constructor(
    private val audioPlayer: AudioPlayer,
    private val dataSource: DataStoreSource
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dataSource.audioPlayName.collectLatest { name ->
                _uiState.update { it.copy(selectSong = name) }
            }
        }
    }

    fun selectedSong(audio: AUDIO) {
        _uiState.update { it.copy(selectSong = audio.fileName) }
        audioPlayer.playRepeat(audio.fileName)
    }

    fun save() {
        viewModelScope.launch(Dispatchers.IO) {
            dataSource.setAudioName(_uiState.value.selectSong)
        }
    }

    data class UiState(
        val selectSong: String = "",
        val listSong: List<AUDIO> = listOf(AUDIO.AUDIO1, AUDIO.AUDIO2, AUDIO.AUDIO3)
    )

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}