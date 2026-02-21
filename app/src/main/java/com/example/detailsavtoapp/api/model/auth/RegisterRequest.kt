package com.example.detailsavtoapp.api.model.auth

import com.example.detailsavtoapp.api.model.Role
import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("role") val role: Role,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("shopName") val shopName: String? = null,
    @SerializedName("shopAddress") val shopAddress: String? = null,
    @SerializedName("shopPhone") val shopPhone: String? = null,
    @SerializedName("shopDescription") val shopDescription: String? = null
)
