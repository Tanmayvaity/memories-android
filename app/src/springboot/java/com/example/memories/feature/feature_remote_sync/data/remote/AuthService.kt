package com.example.memories.feature.feature_remote_sync.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthService {

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    @POST("api/login")
    suspend fun login(@Header("Authorization") credentials: String): UserResponse

    @POST("api/logout")
    suspend fun logout()
}
