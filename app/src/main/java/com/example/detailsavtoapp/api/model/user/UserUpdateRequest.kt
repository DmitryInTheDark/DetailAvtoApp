package com.example.detailsavtoapp.api.model.user

import com.google.gson.annotations.SerializedName

data class UserUpdateRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String
)
