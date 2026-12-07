package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.database.entity.RouletteEntity
import com.example.database.entity.RouletteWithOptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RouletteDao {
    @Query("SELECT * FROM RouletteEntity")
    @Transaction
    fun getAllRoulettes(): Flow<List<RouletteWithOptionEntity>>

    @Query("SELECT * FROM RouletteEntity WHERE id = :id")
    @Transaction
    fun getRoulette(id: Int): Flow<RouletteWithOptionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoulette(roulette: RouletteEntity): Long

    @Query("DELETE FROM RouletteEntity WHERE id = :id")
    suspend fun deleteRoulette(id: Int)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateRoulette(roulette: RouletteEntity)
}