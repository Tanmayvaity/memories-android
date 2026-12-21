package com.example.memories.di

import com.example.memories.feature.feature_remote_sync.data.FirebaseManager
import com.example.memories.feature.feature_remote_sync.data.FirebaseSyncRepositoryImpl
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseManager(): FirebaseManager = FirebaseManager()

    @Provides
    @Singleton
    fun provideRemoteSyncRepository(
        firebaseManager: FirebaseManager,
    ): RemoteSyncRepository = FirebaseSyncRepositoryImpl(firebaseManager)
}
