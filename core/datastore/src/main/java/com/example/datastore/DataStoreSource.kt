package com.example.datastore

import kotlinx.coroutines.flow.Flow

interface DataStoreSource {
    val alreadyPopulateData: Flow<Boolean>
    val audioPlayName: Flow<String>
    val shouldPlayAudio: Flow<Boolean>
    suspend fun markPopulateData()
    suspend fun enableAudio()
    suspend fun disableAudio()
    suspend fun setAudioName(name: String)

}