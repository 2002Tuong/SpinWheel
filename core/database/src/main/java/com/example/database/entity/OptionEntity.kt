package com.example.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity
data class OptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int=0,
    @ColumnInfo("roulette_id")
    val rouletteCreatedId: Int,
    val option: String,
    val color: Long,
    val quantity: Int
)

data class  RouletteWithOptionEntity(
    @Embedded val roulette: RouletteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "roulette_id"
    )
    val options: List<OptionEntity>
)