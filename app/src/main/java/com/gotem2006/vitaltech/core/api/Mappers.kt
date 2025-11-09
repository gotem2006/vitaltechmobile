package com.gotem2006.vitaltech.core.api

import com.gotem2006.vitaltech.core.model.Cart
import com.gotem2006.vitaltech.core.model.CartItem
import com.gotem2006.vitaltech.core.model.Product

fun ProductDto.toDomain(): Product =
    Product(
        id = id.toString(),
        title = title,
        price = price.toLongOrNull() ?: 0L,
        imageUrl = images.firstOrNull()?.imageUrl
    )

fun CartResponseDto.toDomain(): Cart =
    Cart(
        items = cart.items.map { it.toDomain() },
        total = totalCost.toLongOrNull() ?: 0L
    )

fun CartItemDto.toDomain(): CartItem =
    CartItem(
        id = entityId,
        title = title,
        imageUrl = imageUrl,
        quantity = quantity,
        pricePerItem = costPerItem.toLongOrNull() ?: 0L,
        total = totalCost.toLongOrNull() ?: 0L,
        status = status,
        availableQuantity = availableQuantity,
        isSelected = isSelected
    )
