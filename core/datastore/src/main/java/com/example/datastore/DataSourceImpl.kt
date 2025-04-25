package com.example.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore by preferencesDataStore("app_shared")

class DataSourceImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
): DataStoreSource  {
    private val masterData = dataStore.data

    override val alreadyPopulateData: Flow<Boolean>
        get() = masterData.map { preferences -> preferences[alreadyPopulateDataKey] == true }

    override val audioPlayName: Flow<String>
        get() = masterData.map { preferences -> preferences[audioPlayNameKey] ?: "Fate's Chime.mp3" }

    override val shouldPlayAudio: Flow<Boolean>
        get() = masterData.map { preferences -> preferences[shouldPlayAudioKey] ?: true }

    override suspend fun markPopulateData() {
        dataStore.edit { preferences -> preferences[alreadyPopulateDataKey] = true }
    }

    override suspend fun enableAudio() {
        dataStore.edit { preferences -> preferences[shouldPlayAudioKey] = true  }
    }

    override suspend fun disableAudio() {
        dataStore.edit { preferences -> preferences[shouldPlayAudioKey] = false  }
    }

    override suspend fun setAudioName(name: String) {
        dataStore.edit { preferences -> preferences[audioPlayNameKey] = name  }
    }
}