package com.example.detailsavtoapp.api.model.order

import com.google.gson.annotations.SerializedName

data class OrderItem(
    @SerializedName("id") val id: Long,
    @SerializedName("productId") val productId: Long,
    @SerializedName("productTitle") val productTitle: String,
    @SerializedName("qty") val qty: Int,
    @SerializedName("price") val price: Int
)
