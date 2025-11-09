package com.gotem2006.vitaltech.core.repo

import com.gotem2006.vitaltech.core.api.ProductIdBody
import com.gotem2006.vitaltech.core.api.VitalApi
import com.gotem2006.vitaltech.core.api.toDomain
import com.gotem2006.vitaltech.core.model.Cart

object CartRepository {
    suspend fun load(): Cart =
        VitalApi.service.getCart().toDomain()

    suspend fun add(productId: Long): Cart {
        VitalApi.service.addToCart(ProductIdBody(productId))
        return load()
    }

    suspend fun decrease(productId: Long): Cart {
        VitalApi.service.decreaseFromCart(ProductIdBody(productId))
        return load()
    }

    suspend fun delete(productId: Long): Cart {
        VitalApi.service.deleteFromCart(ProductIdBody(productId))
        return load()
    }

    // NEW
    suspend fun toggleSelection(productId: Long): Cart {
        VitalApi.service.toggleSelection(ProductIdBody(productId))
        return load()
    }
}
