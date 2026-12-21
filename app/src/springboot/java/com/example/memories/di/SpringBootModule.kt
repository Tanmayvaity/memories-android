package com.example.memories.di

import com.example.memories.feature.feature_remote_sync.data.SpringBootSyncRepositoryImpl
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SpringBootModule {

    @Provides
    @Singleton
    fun provideRemoteSyncRepository(): RemoteSyncRepository = SpringBootSyncRepositoryImpl()
}
