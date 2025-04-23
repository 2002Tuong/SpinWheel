package com.example.data.repository.di

import com.example.data.repository.DareRepository
import com.example.data.repository.DareRepositoryImpl
import com.example.data.repository.OptionRepository
import com.example.data.repository.OptionRepositoryImpl
import com.example.data.repository.RouletteRepository
import com.example.data.repository.RouletteRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    internal abstract fun bindDareRepository(dareRepositoryImpl: DareRepositoryImpl): DareRepository

    @Binds
    internal abstract fun bindOptionRepository(optionRepositoryImpl: OptionRepositoryImpl): OptionRepository

    @Binds
    internal abstract fun bindRouletteRepository(rouletteRepositoryImpl: RouletteRepositoryImpl): RouletteRepository

}