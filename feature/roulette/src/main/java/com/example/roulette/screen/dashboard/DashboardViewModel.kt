package com.example.roulette.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.RouletteRepository
import com.example.model.Roulette
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val rouletteRepository: RouletteRepository,
) : ViewModel(){
    val roulettes = rouletteRepository.getRoulettes().stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = emptyList())
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()


    fun openMenu() {
        _uiState.update { it.copy(showMenuDialog = true) }
    }

    fun closeMenu() {
        _uiState.update { it.copy(showMenuDialog = false) }
    }

    fun selectItem(index: Int) {
        _uiState.update { it.copy(deleteIndex = index) }
    }

    fun deleteItem() {
        _uiState.value.deleteIndex?.let {
            viewModelScope.launch {
                rouletteRepository.deleteRoulette(it)
            }
        }
    }
    data class UiState (
        val showMenuDialog: Boolean = false,
        val deleteIndex: Int? = 0
    )
}