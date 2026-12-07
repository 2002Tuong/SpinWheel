package com.example.roulette.screen.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.data.repository.RouletteRepository
import com.example.designsystem.theme.pickerColor
import com.example.domain.ValidateOptionUseCase
import com.example.domain.ValidateRouletteNameUseCase
import com.example.exception.validation.OptionException
import com.example.exception.validation.QuantityException
import com.example.exception.validation.RouletteException
import com.example.model.Option
import com.example.model.Roulette
import com.example.roulette.navigation.RouletteRoute
import com.example.utils.Constants
import com.example.utils.toAARRGGBBLong
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditRouletteViewModel @Inject constructor(
    private val rouletteRepository: RouletteRepository,
    private val validateRouletteNameUseCase: ValidateRouletteNameUseCase,
    private val validateOptionUseCase: ValidateOptionUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val route = savedStateHandle.toRoute<RouletteRoute.Edit>()
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()
    init {
        viewModelScope.launch {
            if (route.id != null) {
                rouletteRepository.getRoulette(route.id).collect { roulette ->
                    _uiState.update { it.copy(
                        roulette = roulette,
                        rouletteName = roulette.name,
                        options = roulette.options,
                        isEditing = true,
                        isOptionError = roulette.options.map { false }) }
                }

            } else {
                val fakeOption = Option("", color = pickerColor[0].toAARRGGBBLong())
                _uiState.update { it.copy(options = listOf(fakeOption),
                    isEditing = false,
                    isOptionError = listOf(false)) }
            }
        }
    }

    fun changeName(name: String) {
        _uiState.update { it.copy(rouletteName = name) }
    }

    fun editOption(index: Int, option: String) {
        val options = _uiState.value.options.toMutableList()
        options[index] = options[index].copy(option = option)
        _uiState.update { it.copy(options = options) }
    }

    fun editQuantity(index: Int, quantity: Int) {
        val options = _uiState.value.options.toMutableList()
        options[index] = options[index].copy(quantity = quantity)
        _uiState.update { it.copy(options = options) }
    }

    fun addOption(option: String, color: Long) {
        try {
            if(_uiState.value.options.size == Constants.MAXIMUM_OPTION)  {
                throw QuantityException("You can add up to ${Constants.MAXIMUM_OPTION} options")
            }
        } catch (e: QuantityException) {
            _uiState.update { it.copy(quantityErrorMessage = e.message) }
            return
        }

        try {
            if (color == 0L) {
                throw Exception("Please pick a color")
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(quantityErrorMessage = e.message) }
            return
        }

        val options = _uiState.value.options.toMutableList()
        val optionsError = _uiState.value.isOptionError.toMutableList()
        options.add(Option(option, color))
        optionsError.add(false)
        _uiState.update { it.copy(options = options, isOptionError = optionsError) }
    }

    fun removeOption(index: Int) {
        val options = _uiState.value.options.toMutableList()
        val optionsError = _uiState.value.isOptionError.toMutableList()
        options.removeAt(index)
        optionsError.removeAt(index)
        _uiState.update { it.copy(options = options) }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isAddOptionDialogOpen = true) }
    }

    fun closeAddDialog() {
        _uiState.update { it.copy(isAddOptionDialogOpen = false) }
    }

    fun openConfirmDeleteDialog() {
        _uiState.update { it.copy(isDeleteDialogOpen = true) }
    }

    fun closeConfirmDeleteDialog() {
        _uiState.update { it.copy(isDeleteDialogOpen = false) }
    }

    private fun validateRoulette(): Boolean {
        var isValidateFail = false
        try {
            validateRouletteNameUseCase(_uiState.value.rouletteName)
        } catch (e: RouletteException) {
            _uiState.update { it.copy(isNameError = true) }
            isValidateFail = true
        }

        try {
            validateOptionUseCase(_uiState.value.options)
        } catch (e: OptionException) {
            val optionsError = _uiState.value.isOptionError.toMutableList()
            e.optionIndex.forEach {
                optionsError[it] = true
            }
            _uiState.update { it.copy(isOptionError = optionsError) }
            isValidateFail = true
        }

        try {
            if(_uiState.value.options.size < Constants.MINIMUM_OPTION) {
                throw QuantityException("Need at least ${Constants.MINIMUM_OPTION} options")
            }
        } catch (e: QuantityException) {
            isValidateFail = true
            _uiState.update { it.copy(quantityErrorMessage = e.message) }
        }

        return isValidateFail
    }

    fun resetErrorMessage() {
        _uiState.update { it.copy(quantityErrorMessage = null) }
    }

    fun preview(onValidSuccess: () -> Unit) {
        if(!validateRoulette()) {
            val roulette = Roulette(
                id = _uiState.value.roulette?.id ?: 0,
                name = _uiState.value.rouletteName,
                options = _uiState.value.options
            )
            _uiState.update { it.copy(roulette = roulette)}
            rouletteRepository.updateCache(roulette)
            onValidSuccess()
        }
    }

    fun saveAndSpin(onValidSuccess: (Int) -> Unit) {
        if(!validateRoulette()) {
            val roulette = Roulette(
                id = _uiState.value.roulette?.id ?: 0,
                name = _uiState.value.rouletteName,
                options = _uiState.value.options
            )

            _uiState.update { it.copy(roulette = roulette)}
            viewModelScope.launch {
                val rouletteId = if (!_uiState.value.isEditing) {
                    rouletteRepository.insertRoulette(roulette)
                } else {
                    rouletteRepository.updateRoulette(roulette)
                }
                onValidSuccess(rouletteId)
            }

        }
    }

    data class UiState(
        val roulette: Roulette? = null,
        val rouletteName: String = "",
        val options: List<Option> = emptyList(),
        val isEditing: Boolean = roulette != null,
        val isAddOptionDialogOpen: Boolean = false,
        val isDeleteDialogOpen: Boolean = false,
        val isNameError: Boolean = false,
        val isOptionError: List<Boolean> = options.map { false },
        val quantityErrorMessage: String? = null
    )
}