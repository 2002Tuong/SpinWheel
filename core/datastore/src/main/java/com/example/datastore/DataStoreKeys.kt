package com.example.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

val alreadyPopulateDataKey = booleanPreferencesKey("alreadyPopulateData")
val audioPlayNameKey = stringPreferencesKey("audioName")
val shouldPlayAudioKey = booleanPreferencesKey("shouldPlayAudio")