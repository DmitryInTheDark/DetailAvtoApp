package com.example.detailsavtoapp.api.model.auth

import com.example.detailsavtoapp.api.model.Role
import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("userId") val userId: Long,
    @SerializedName("role") val role: Role,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String
)
