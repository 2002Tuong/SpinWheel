package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class Roulette(
    val id: Int = 0,
    val name: String,
    val options: List<Option>
)
