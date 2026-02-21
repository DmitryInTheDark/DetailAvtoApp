package com.example.detailsavtoapp.api.model.order

import com.google.gson.annotations.SerializedName

data class OrderCreateItem(
    @SerializedName("productId") val productId: Long,
    @SerializedName("qty") val qty: Int
)
