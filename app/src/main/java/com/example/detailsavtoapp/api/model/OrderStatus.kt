package com.example.detailsavtoapp.api.model

import com.google.gson.annotations.SerializedName

enum class OrderStatus {
    @SerializedName("NEW") NEW,
    @SerializedName("CONFIRMED") CONFIRMED,
    @SerializedName("COMPLETED") COMPLETED,
    @SerializedName("CANCELLED") CANCELLED
}
