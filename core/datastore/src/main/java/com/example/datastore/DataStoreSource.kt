package com.example.datastore

import kotlinx.coroutines.flow.Flow

interface DataStoreSource {
    val alreadyPopulateData: Flow<Boolean>
    suspend fun markPopulateData()
}