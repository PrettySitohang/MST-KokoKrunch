package com.example.mst_kokokrunch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.ProductCache
import com.example.mst_kokokrunch.data.model.ProductModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed class CatalogState {
    object Loading : CatalogState()
    data class Success(val products: List<ProductModel>) : CatalogState()
    data class Error(val message: String) : CatalogState()
}

class CatalogViewModel : ViewModel() {
    private val _state = MutableLiveData<CatalogState>()
    val state: LiveData<CatalogState> = _state

    fun loadProducts(forceRefresh: Boolean = false) {
        if (!forceRefresh && (_state.value is CatalogState.Success || _state.value is CatalogState.Loading)) {
            return
        }
        _state.value = CatalogState.Loading
        viewModelScope.launch {
            try {
                val items = SupabaseClient.apiService.getProducts()
                ProductCache.items = items
                _state.value = CatalogState.Success(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = CatalogState.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }
}