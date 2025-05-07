package com.example.ui.di

import com.example.ui.utils.ScreenshotStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class UiModule {
    @Singleton
    @Provides
    fun provideScreenshotStore() = ScreenshotStore()
}