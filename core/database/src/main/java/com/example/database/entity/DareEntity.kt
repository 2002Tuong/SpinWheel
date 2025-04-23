package com.example.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DareEntity(
    @PrimaryKey
    val question: String
)
