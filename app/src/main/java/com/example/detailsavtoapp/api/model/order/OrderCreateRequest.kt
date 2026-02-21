package com.example.detailsavtoapp.api.model.order

import com.google.gson.annotations.SerializedName

data class OrderCreateRequest(
    @SerializedName("items") val items: List<OrderCreateItem>,
    @SerializedName("contactName") val contactName: String,
    @SerializedName("contactPhone") val contactPhone: String,
    @SerializedName("deliveryMethod") val deliveryMethod: String
)
