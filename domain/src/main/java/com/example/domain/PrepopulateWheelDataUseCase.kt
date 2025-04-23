package com.example.domain

import android.content.Context
import android.util.Log
import com.example.data.repository.DareRepository
import com.example.data.repository.RouletteRepository
import com.example.model.Dare
import com.example.model.Roulette
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import javax.inject.Inject

@OptIn(ExperimentalSerializationApi::class)
class PrepopulateWheelDataUseCase @Inject constructor (
    @ApplicationContext private val context: Context,
    private val dareRepository: DareRepository,
    private val rouletteRepository: RouletteRepository
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues  = true // Use default value if null
    }

    suspend operator fun invoke() {
        val rouletteData = try {
            loadJsonFromFile<Roulette>(context, R.raw.wheel)
        } catch (e: Exception) {
            emptyList()
        }
        val dareData = try {
            loadJsonFromFile<Dare>(context, R.raw.dare)
        } catch (e: Exception) {
            emptyList()
        }

        if(rouletteData.isNotEmpty()) {
            rouletteData.forEach { rouletteRepository.insertRoulette(it)}
        }

        if(dareData.isNotEmpty()) {
            dareRepository.insertDares(dareData)
        }
    }

    private inline fun<reified T> loadJsonFromFile(context: Context, resId: Int): List<T> {
        val inputStream = context.resources.openRawResource(resId)
        return json.decodeFromStream<List<T>>(inputStream)
    }
}