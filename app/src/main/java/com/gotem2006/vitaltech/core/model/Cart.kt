package com.gotem2006.vitaltech.core.model

data class Cart(
    val items: List<CartItem>,
    val total: Long
)

data class CartItem(
    val id: Long,
    val title: String,
    val imageUrl: String?,
    val quantity: Int,
    val pricePerItem: Long,
    val total: Long,
    val status: Int? = null,
    val availableQuantity: Int? = null,
    val isSelected: Boolean = true
)
