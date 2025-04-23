package com.example.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RouletteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int=0,
    val name: String
)
