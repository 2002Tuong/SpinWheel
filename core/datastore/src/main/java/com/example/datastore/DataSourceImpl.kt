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

    override suspend fun markPopulateData() {
        dataStore.edit { preferences -> preferences[alreadyPopulateDataKey] = true }
    }
}