package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.database.entity.OptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OptionDao {
    @Query("SELECT * FROM OptionEntity")
    fun getAllOptions(): Flow<List<OptionEntity>>

    @Query("SELECT * FROM OptionEntity WHERE id = :id")
    fun getOption(id: Int): Flow<OptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addOption(option: OptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addOptions(options: List<OptionEntity>)

    @Query("Delete from OptionEntity where roulette_id = :rouletteId")
    suspend fun deleteOptions(rouletteId: Int)
}