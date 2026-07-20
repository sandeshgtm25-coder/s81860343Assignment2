package com.example.myevents.di

import com.example.myevents.repository.DashboardRepository
import com.example.myevents.repository.DashboardRepositoryImpl
import com.example.myevents.repository.SampleEventsRepository
import com.example.myevents.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the [DashboardRepository] ViewModels depend on. Which implementation is chosen
 * is controlled entirely by [Constants.USE_BUNDLED_SAMPLE_EVENTS].
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideDashboardRepository(
        networkRepository: DashboardRepositoryImpl,
        sampleRepository: SampleEventsRepository
    ): DashboardRepository =
        if (Constants.USE_BUNDLED_SAMPLE_EVENTS) sampleRepository else networkRepository
}
