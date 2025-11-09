package com.gotem2006.vitaltech.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gotem2006.vitaltech.core.api.VitalApi
import com.gotem2006.vitaltech.core.api.toDomain
import com.gotem2006.vitaltech.core.model.Product
import com.gotem2006.vitaltech.core.repo.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CatalogUiState(
    val loading: Boolean = true,
    val items: List<Product> = emptyList(),
    val error: String? = null
)

class CatalogViewModel : ViewModel() {
    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state

    init { load(1, 10, 0) }

    fun load(categoryId: Int, limit: Int, offset: Int) = viewModelScope.launch {
        _state.value = CatalogUiState(loading = true)
        try {
            val dto = VitalApi.service.getCatalog(categoryId, limit, offset)
            _state.value = CatalogUiState(
                loading = false,
                items = dto.products.map { it.toDomain() }
            )
        } catch (t: Throwable) {
            _state.value = CatalogUiState(loading = false, error = t.message)
        }
    }

    fun addToCart(productId: String, onResult: (Boolean, String?) -> Unit) =
        viewModelScope.launch {
            try {
                CartRepository.add(productId.toLong())
                onResult(true, null)
            } catch (t: Throwable) {
                onResult(false, t.message)
            }
        }
}
