package com.example.detailsavtoapp.api.model.order

import com.example.detailsavtoapp.api.model.OrderStatus
import com.google.gson.annotations.SerializedName

data class Order(
    @SerializedName("id") val id: Long,
    @SerializedName("userId") val userId: Long,
    @SerializedName("shopId") val shopId: Long,
    @SerializedName("status") val status: OrderStatus,
    @SerializedName("totalPrice") val totalPrice: Int,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("contactName") val contactName: String,
    @SerializedName("contactPhone") val contactPhone: String,
    @SerializedName("deliveryMethod") val deliveryMethod: String,
    @SerializedName("items") val items: List<OrderItem>
)
