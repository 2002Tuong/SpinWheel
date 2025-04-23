package com.example.data.repository

import com.example.database.AppDatabase
import com.example.database.converter.toDare
import com.example.database.converter.toDareEntity
import com.example.database.entity.DareEntity
import com.example.model.Dare
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface DareRepository {
    fun getDares(): Flow<List<Dare>>
    suspend fun insertDares(dares: List<Dare>)
}

@Singleton
class DareRepositoryImpl @Inject constructor(
    private val database: AppDatabase
): DareRepository {
    override fun getDares(): Flow<List<Dare>> {
        return database.dareDao().getAllDares().map { it.map(DareEntity::toDare) }
    }

    override suspend fun insertDares(dares: List<Dare>) {
        database.dareDao().insertDares(dares.map(Dare::toDareEntity))
    }
}