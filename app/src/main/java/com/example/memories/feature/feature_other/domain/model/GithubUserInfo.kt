package com.example.memories.feature.feature_other.domain.model

import com.google.gson.annotations.SerializedName

data class GithubUserInfo(
    val id : Int,
    val login : String,
    @SerializedName("avatar_url") val avatarUrl : String?,
    @SerializedName("html_url") val profileUrl : String?,
    val location : String?,
    val name : String?,
    val bio : String?,
    @SerializedName("created_at") val createdAt : String?
)
