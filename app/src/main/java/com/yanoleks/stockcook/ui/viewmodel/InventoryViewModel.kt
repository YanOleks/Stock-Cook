package com.yanoleks.stockcook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.data.local.ProductEntity
import com.yanoleks.stockcook.data.local.StandardUnit
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.data.repository.InventoryRepository
import com.yanoleks.stockcook.utils.UnitConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption(val labelResId: Int) {
    EXPIRY_ASC(R.string.sort_expiry),
    NAME_ASC(R.string.sort_name),
    QUANTITY_DESC(R.string.sort_quantity)
}

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _userSystem = MutableStateFlow(UnitSystem.METRIC)
    val userSystem: StateFlow<UnitSystem> = _userSystem.asStateFlow()
    private val _currentSort = MutableStateFlow(SortOption.EXPIRY_ASC)
    val currentSort: StateFlow<SortOption> = _currentSort.asStateFlow()
    private var recentlyDeletedProduct: ProductEntity? = null
    fun toggleUnitSystem() {
        _userSystem.value = if (_userSystem.value == UnitSystem.METRIC) {
            UnitSystem.IMPERIAL
        } else {
            UnitSystem.METRIC
        }
    }

    fun setSortOption(option: SortOption) {
        _currentSort.value = option
    }

    val inventoryList: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _currentSort
    ) { products, sortOption ->
        when (sortOption) {
            SortOption.NAME_ASC -> products.sortedBy { it.name.lowercase() }
            SortOption.QUANTITY_DESC -> products.sortedByDescending { it.baseQuantity }
            SortOption.EXPIRY_ASC -> products.sortedWith(compareBy(nullsLast()) { it.expirationDateMillis })
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addProduct(name: String, inputAmount: Double, unit: StandardUnit, expirationDateMillis: Long?) {
        viewModelScope.launch {
            val baseAmount = inputAmount * unit.toBaseMultiplier
            repository.addProduct(
                ProductEntity(
                    name = name,
                    baseQuantity = baseAmount,
                    measurementType = unit.type,
                    expirationDateMillis = expirationDateMillis
                )
            )
        }
    }

    fun updateProduct(id: Int, name: String, quantity: Double, unit: StandardUnit, expirationDateMillis: Long?) {
        viewModelScope.launch {
            val baseQty = UnitConverter.convertToBase(quantity, unit)

            val finalExpiration = if (baseQty <= 0.0) null else expirationDateMillis

            val updatedProduct = ProductEntity(
                id = id,
                name = name,
                baseQuantity = baseQty,
                measurementType = unit.type,
                expirationDateMillis = finalExpiration
            )

            repository.updateProduct(updatedProduct)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            recentlyDeletedProduct = product
            repository.deleteProduct(product)
        }
    }

    fun restoreDeletedProduct() {
        recentlyDeletedProduct?.let { product ->
            viewModelScope.launch {
                repository.addProduct(product)
                recentlyDeletedProduct = null
            }
        }
    }
}