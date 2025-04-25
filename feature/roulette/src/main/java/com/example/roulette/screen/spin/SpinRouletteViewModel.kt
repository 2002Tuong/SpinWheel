package com.example.roulette.screen.spin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.data.repository.RouletteRepository
import com.example.model.Option
import com.example.model.Roulette
import com.example.roulette.navigation.RouletteRoute
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SpinRouletteViewModel @Inject constructor(
    private val rouletteRepository: RouletteRepository,
    private val audioPlayer: AudioPlayer,
    private val saveStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    private val routeId = saveStateHandle.toRoute<RouletteRoute.Spin>().id

    init {
        viewModelScope.launch {
            rouletteRepository.getRoulette(routeId).collectLatest { roulette ->
                _uiState.update { it.copy(roulette = roulette) }
            }
        }
    }


    //param: index: index of piece result
    fun onSpinEnd(index: Int) {
        audioPlayer.playSpinResultAudio()
        val options = _uiState.value.roulette!!
        var count = 0
        options.options.forEach { option: Option ->
            (1..option.quantity).forEach { _ ->
                if(count == index) {
                    _uiState.update {
                        it.copy(
                            result = option,
                            showResult = true,
                            playingResultAnimation = true
                        )
                    }
                    return
                }
                count++
            }
        }
    }

    fun onSpinStart() {
        audioPlayer.playSpinAudio()
    }

    fun removeOption() {
        _uiState.value.result?.let { option ->
            val roulette = _uiState.value.roulette!!
            val updateOptions = roulette.options
                .map { item ->
                    if(item == option)  {
                        item.copy(quantity = item.quantity - 1)
                    } else {
                        item
                    }
                }.filter { item -> item.quantity > 0 }

            _uiState.update { it.copy(roulette = roulette.copy(options = updateOptions)) }

        }
    }

    fun closeDialogResult() {
        _uiState.update { it.copy(showResult = false, playingResultAnimation = false) }
    }

    data class UiState(
        val roulette: Roulette? = null,
        val result: Option? = null,
        val showResult: Boolean = false,
        val playingResultAnimation: Boolean = false,
    )
}