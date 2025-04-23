package com.example.data.repository

import com.example.database.AppDatabase
import com.example.database.converter.toOptionEntity
import com.example.model.Option
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface OptionRepository {
    suspend fun addOptions(options: List<Option>, rouletteId: Int)
    suspend fun deleteOptions(rouletteId: Int)
}

@Singleton
class OptionRepositoryImpl @Inject constructor(
    private val database: AppDatabase
): OptionRepository {
    override suspend fun addOptions(options: List<Option>, rouletteId: Int) {
        database.optionDao().addOptions(options.map { it.toOptionEntity(rouletteId) })
    }

    override suspend fun deleteOptions(rouletteId: Int) {
        database.optionDao().deleteOptions(rouletteId)
    }
}