package com.example.memories.di

import android.content.Context
import com.example.memories.BuildConfig
import com.example.memories.feature.feature_remote_sync.data.SpringBootSyncRepositoryImpl
import com.example.memories.feature.feature_remote_sync.data.data_source.PasswordCipher
import com.example.memories.feature.feature_remote_sync.data.data_source.SessionDatastore
import com.example.memories.feature.feature_remote_sync.data.remote.AuthService
import com.example.memories.feature.feature_remote_sync.data.remote.BasicAuthInterceptor
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SpringBootModule {

    // Not the shared OkHttpClient: it puts the Pexels key in the Authorization header.
    @Provides
    @Singleton
    fun provideAuthService(sessionDatastore: SessionDatastore): AuthService =
        Retrofit.Builder()
            .baseUrl(BuildConfig.backendUrl)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(BasicAuthInterceptor(sessionDatastore))
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthService::class.java)

    @Provides
    @Singleton
    fun provideSessionDatastore(@ApplicationContext context: Context): SessionDatastore =
        SessionDatastore(context, PasswordCipher())

    @Provides
    @Singleton
    fun provideRemoteSyncRepository(
        authService: AuthService,
        sessionDatastore: SessionDatastore,
    ): RemoteSyncRepository = SpringBootSyncRepositoryImpl(
        authService = authService,
        sessionDatastore = sessionDatastore,
        externalScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )
}
