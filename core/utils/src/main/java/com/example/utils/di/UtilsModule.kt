package com.example.utils.di

import android.content.Context
import com.example.utils.AudioPlayer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UtilsModule {

    @Singleton
    @Provides
    fun provideAudioPlayer(@ApplicationContext context: Context): AudioPlayer = AudioPlayer(context)
}