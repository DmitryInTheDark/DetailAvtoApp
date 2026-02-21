package com.example.detailsavtoapp.data

import com.example.detailsavtoapp.api.model.product.Product

data class CartItem(
    val product: Product,
    var qty: Int
)

object CartManager {

    private val items = mutableListOf<CartItem>()

    fun add(product: Product) {
        val existing = items.firstOrNull { it.product.id == product.id }
        if (existing != null) {
            existing.qty += 1
        } else {
            items += CartItem(product, 1)
        }
    }

    fun remove(productId: Long) {
        items.removeAll { it.product.id == productId }
    }

    fun clear() {
        items.clear()
    }

    fun getItems(): List<CartItem> = items.toList()

    fun getTotalPrice(): Int = items.sumOf { it.product.price * it.qty }
}

