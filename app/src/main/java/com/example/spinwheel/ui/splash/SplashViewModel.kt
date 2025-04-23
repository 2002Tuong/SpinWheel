package com.example.spinwheel.ui.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datastore.DataStoreSource
import com.example.domain.PrepopulateWheelDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prepopulateWheelDataUseCase: PrepopulateWheelDataUseCase,
    private val dataStoreSource: DataStoreSource
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }

            dataStoreSource.alreadyPopulateData.collectLatest { alreadyPopulateData ->
                if(!alreadyPopulateData) {

                    prepopulateWheelDataUseCase()
                    dataStoreSource.markPopulateData()
                }
                _uiState.update { it.copy(isComplete = true, loading = false) }
            }
        }
    }


    data class UiState(
        val loading: Boolean = false,
        val isComplete: Boolean = false
    )
}