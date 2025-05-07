package com.example.touch.screen.dare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.data.repository.DareRepository
import com.example.model.Dare
import com.example.touch.navigation.TouchRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DareScreenViewModel @Inject constructor(
    stateHandle: SavedStateHandle,
    private val dareRepository: DareRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    private val quantityFlipped = stateHandle.toRoute<TouchRoute.Dare>().quantity

    init {
        viewModelScope.launch {
            dareRepository.getDares().collectLatest { dares ->
                _uiState.update { it.copy(question = dares) }
                _uiState.update { it.copy(isFlipped = List(dares.size) { false }) }
            }
        }
    }


    fun flip(index: Int) {
        if (_uiState.value.numberQuestionFlipped == quantityFlipped) {
            _uiState.update { it.copy(error = "You have exceeded the number of boxes allowed") }
            return
        }
        _uiState.update { it.copy(numberQuestionFlipped = it.numberQuestionFlipped + 1) }
        _uiState.update {
            it.copy(
                isFlipped = it.isFlipped.toMutableList().apply { this[index] = true })
        }
    }

    fun resetErrorMessage() {
        _uiState.update { it.copy(error = "") }
    }

    data class UiState(
        val numberQuestionFlipped: Int = 0,
        val question: List<Dare> = emptyList(),
        val isFlipped: List<Boolean> = emptyList(),
        val error: String = ""
    )
}