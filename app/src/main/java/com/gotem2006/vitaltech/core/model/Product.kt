package com.gotem2006.vitaltech.core.model

data class Product(
    val id: String,
    val title: String,
    val price: Long,
    val imageUrl: String? = null
)
