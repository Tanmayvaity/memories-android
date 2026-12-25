package com.example.memories.feature.feature_remote_sync.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthService {

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    @POST("api/login")
    suspend fun login(@Header("Authorization") credentials: String): UserResponse

    @POST("api/logout")
    suspend fun logout()

    @GET("api/me")
    suspend fun getUser(): UserResponse

    @PATCH("api/me")
    suspend fun updateUser(@Body request: UpdateUserRequest): UserResponse

    @GET("api/usernames/{username}/availability")
    suspend fun checkUsername(@Path("username") username: String): UsernameAvailabilityResponse
}
