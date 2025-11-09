package com.gotem2006.vitaltech.core.common

import androidx.compose.runtime.mutableStateListOf
import com.gotem2006.vitaltech.core.model.Product

object CartStore {
    val items = mutableStateListOf<Product>()

    fun add(p: Product)    { items.add(p) }
    fun remove(p: Product) { items.remove(p) }
    fun clear()            { items.clear() }

    fun total(): Long = items.sumOf { it.price }

    val isEmpty: Boolean get() = items.isEmpty()
}

fun Long.asRub(): String = "₽ %,d".format(this)