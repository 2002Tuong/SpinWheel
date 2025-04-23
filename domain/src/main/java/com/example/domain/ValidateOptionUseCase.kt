package com.example.domain

import com.example.exception.validation.OptionException
import com.example.model.Option
import javax.inject.Inject

class ValidateOptionUseCase @Inject constructor() {
    operator fun invoke(options: List<Option>) {
        val emptyIndex = mutableListOf<Int>()
        options.forEachIndexed { index, option ->
            if(option.option.isEmpty()) emptyIndex.add(index)
        }
        if(emptyIndex.isNotEmpty()) throw OptionException(emptyIndex)
    }
}