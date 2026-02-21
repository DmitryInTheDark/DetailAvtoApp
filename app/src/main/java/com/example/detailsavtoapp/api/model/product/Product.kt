package com.example.detailsavtoapp.api.model.product

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id") val id: Long,
    @SerializedName("shopId") val shopId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("brand") val brand: String,
    @SerializedName("model") val model: String,
    @SerializedName("category") val category: String,
    @SerializedName("price") val price: Int,
    @SerializedName("stock") val stock: Int,
    @SerializedName("photoUrl") val photoUrl: String?,
    @SerializedName("active") val active: Boolean
)
