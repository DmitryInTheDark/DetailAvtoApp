package com.example.detailsavtoapp.api.model.shop

import com.google.gson.annotations.SerializedName

data class Shop(
    @SerializedName("id") val id: Long,
    @SerializedName("ownerUserId") val ownerUserId: Long,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("description") val description: String
)
