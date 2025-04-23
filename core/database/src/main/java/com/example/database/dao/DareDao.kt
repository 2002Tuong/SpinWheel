package com.example.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.database.entity.DareEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DareDao {
    @Query("SELECT * FROM DareEntity")
    fun getAllDares(): Flow<List<DareEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDare(dare: DareEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDares(dare: List<DareEntity>)

    @Delete
    suspend fun deleteDare(dare: DareEntity)

    @Query("DELETE from DareEntity")
    suspend fun deleteAllDare()

}