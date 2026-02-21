package com.example.detailsavtoapp.api.model.order

import com.example.detailsavtoapp.api.model.OrderStatus
import com.google.gson.annotations.SerializedName

data class OrderStatusUpdateRequest(
    @SerializedName("status") val status: OrderStatus
)
