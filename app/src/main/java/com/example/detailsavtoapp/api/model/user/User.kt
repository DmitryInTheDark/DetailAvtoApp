package com.example.detailsavtoapp.api.model.user

import com.example.detailsavtoapp.api.model.Role
import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") val id: Long,
    @SerializedName("role") val role: Role,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String
)
