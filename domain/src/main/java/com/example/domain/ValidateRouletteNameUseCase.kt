package com.example.domain

import com.example.exception.validation.RouletteException
import javax.inject.Inject

class ValidateRouletteNameUseCase @Inject constructor() {
    operator fun invoke(rouletteName: String) {
        if(rouletteName.isEmpty()) throw RouletteException()
    }
}