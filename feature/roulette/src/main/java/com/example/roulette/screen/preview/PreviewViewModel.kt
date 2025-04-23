package com.example.roulette.screen.preview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.RouletteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rouletteRepository: RouletteRepository
) : ViewModel() {
    val roulette = rouletteRepository.cachedRoulette.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun saveRoulette(onSaveSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val rouletteId = rouletteRepository.insertRoulette(roulette.value!!)
            onSaveSuccess(rouletteId)
        }
    }
}