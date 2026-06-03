package com.yanoleks.stockcook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanoleks.stockcook.data.local.ShoppingItemEntity
import com.yanoleks.stockcook.data.local.ShoppingListItem
import com.yanoleks.stockcook.data.local.MeasurementType
import com.yanoleks.stockcook.data.local.StandardUnit
import com.yanoleks.stockcook.data.repository.ShoppingRepository
import com.yanoleks.stockcook.utils.UnitConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {
    val shoppingList: StateFlow<List<ShoppingListItem>> = repository.shoppingListFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun markItemAsBought(item: ShoppingListItem) {
        viewModelScope.launch {
            repository.markAsBought(item)
        }
    }
    fun deleteItem(shoppingId: Int) {
        viewModelScope.launch {
            repository.deleteFromList(shoppingId)
        }
    }
    fun addItemToList(productId: Int, inputAmount: Double, unit: StandardUnit) {
        viewModelScope.launch {
            val baseAmount = inputAmount * unit.toBaseMultiplier
            repository.addToShoppingList(productId, baseAmount, unit.type)
        }
    }
}