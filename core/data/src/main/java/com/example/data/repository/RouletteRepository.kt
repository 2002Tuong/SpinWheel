package com.example.data.repository

import com.example.database.AppDatabase
import com.example.database.inTransaction
import com.example.database.converter.toOptionEntity
import com.example.database.converter.toRoulette
import com.example.database.converter.toRouletteEntity
import com.example.database.entity.RouletteWithOptionEntity
import com.example.model.Roulette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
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
    suspend fun insertRoulettes(roulettes: List<Roulette>)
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
        // The row can disappear (deleted / replaced) while a screen still observes it.
        // Room then emits null, which used to crash inside toRoulette().
        return database.rouletteDao().getRoulette(rouletteId)
            .filterNotNull()
            .map(RouletteWithOptionEntity::toRoulette)
    }

    override suspend fun deleteRoulette(rouletteId: Int) {
        database.inTransaction {
            database.optionDao().deleteOptions(rouletteId)
            database.rouletteDao().deleteRoulette(rouletteId)
        }
    }

    // Note: androidx.room.Transaction only works on DAO methods, so it had no effect here.
    // inTransaction() makes the roulette + its options insert atomic.
    override suspend fun insertRoulette(roulette: Roulette): Int = database.inTransaction {
        insertRouletteInternal(roulette)
    }

    override suspend fun insertRoulettes(roulettes: List<Roulette>) {
        database.inTransaction {
            roulettes.forEach { insertRouletteInternal(it) }
        }
    }

    private suspend fun insertRouletteInternal(roulette: Roulette): Int {
        val rouletteId = database.rouletteDao()
            .insertRoulette(roulette.toRouletteEntity().copy(id = 0))
            .toInt()
        database.optionDao().addOptions(roulette.options.map { it.toOptionEntity(rouletteId) })
        return rouletteId
    }

    // Update in place: the roulette keeps its id, its options are replaced atomically.
    override suspend fun updateRoulette(roulette: Roulette): Int = database.inTransaction {
        database.rouletteDao().updateRoulette(roulette.toRouletteEntity())
        database.optionDao().deleteOptions(roulette.id)
        database.optionDao().addOptions(roulette.options.map { it.toOptionEntity(roulette.id) })
        roulette.id
    }

    override fun updateCache(roulette: Roulette) {
        _cachedRoulette.update { roulette }
    }
}