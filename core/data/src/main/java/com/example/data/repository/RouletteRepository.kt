package com.example.data.repository

import androidx.room.Transaction
import com.example.database.AppDatabase
import com.example.database.converter.toOptionEntity
import com.example.database.converter.toRoulette
import com.example.database.converter.toRouletteEntity
import com.example.database.entity.RouletteWithOptionEntity
import com.example.model.Roulette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

interface RouletteRepository {
    val cachedRoulette: Flow<Roulette?>
    fun getRoulettes(): Flow<List<Roulette>>
    fun getRoulette(rouletteId: Int): Flow<Roulette>
    suspend fun deleteRoulette(rouletteId: Int)
    //Insert Roulette with its options
    suspend fun insertRoulette(roulette: Roulette): Int
    suspend fun updateRoulette(roulette: Roulette): Int
    fun updateCache(roulette: Roulette)
}

@Singleton
class RouletteRepositoryImpl @Inject constructor(
    private val database: AppDatabase
): RouletteRepository {
    private val _cachedRoulette = MutableStateFlow<Roulette?>(null)
    override val cachedRoulette = _cachedRoulette.asStateFlow()

    override fun getRoulettes(): Flow<List<Roulette>> {
        return database.rouletteDao().getAllRoulettes().map { it.map(RouletteWithOptionEntity::toRoulette) }
    }

    override fun getRoulette(rouletteId: Int): Flow<Roulette> {
        return database.rouletteDao().getRoulette(rouletteId).map(RouletteWithOptionEntity::toRoulette)
    }

    override suspend fun deleteRoulette(rouletteId: Int) {
        database.rouletteDao().deleteRoulette(rouletteId)
    }

    @Transaction
    override suspend fun insertRoulette(roulette: Roulette): Int {
        val rouletteId = database.rouletteDao().insertRoulette(roulette.toRouletteEntity())
        database.optionDao().addOptions(roulette.options.map { it.toOptionEntity(rouletteId.toInt()) })
        return rouletteId.toInt()
    }

    @Transaction
    override suspend fun updateRoulette(roulette: Roulette): Int {

        val rouletteId = database.rouletteDao().insertRoulette(roulette.toRouletteEntity())
        database.optionDao()
            .addOptions(roulette.options.map { it.toOptionEntity(rouletteId.toInt()) })
        database.rouletteDao().deleteRoulette(roulette.id)
        database.optionDao().deleteOptions(roulette.id)
        return rouletteId.toInt()
    }

    override fun updateCache(roulette: Roulette) {
        _cachedRoulette.update { roulette }
    }
}