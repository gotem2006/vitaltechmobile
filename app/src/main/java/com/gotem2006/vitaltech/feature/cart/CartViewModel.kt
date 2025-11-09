package com.gotem2006.vitaltech.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gotem2006.vitaltech.core.model.Cart
import com.gotem2006.vitaltech.core.repo.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CartUiState(
    val loading: Boolean = true,
    val data: Cart? = null,
    val error: String? = null
)

class CartViewModel : ViewModel() {
    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        _state.value = CartUiState(loading = true)
        try {
            _state.value = CartUiState(loading = false, data = CartRepository.load())
        } catch (t: Throwable) {
            _state.value = CartUiState(loading = false, error = t.message)
        }
    }

    fun add(productId: Long) = mutate { CartRepository.add(productId) }
    fun dec(productId: Long) = mutate { CartRepository.decrease(productId) }
    fun delete(productId: Long) = mutate { CartRepository.delete(productId) }

    // NEW
    fun toggle(productId: Long) = mutate { CartRepository.toggleSelection(productId) }

    private fun mutate(block: suspend () -> Cart) = viewModelScope.launch {
        try {
            _state.value = _state.value.copy(loading = true, error = null)
            _state.value = CartUiState(loading = false, data = block())
        } catch (t: Throwable) {
            _state.value = _state.value.copy(loading = false, error = t.message)
        }
    }
}
