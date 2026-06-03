package com.yanoleks.stockcook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.data.repository.InventoryRepository
import com.yanoleks.stockcook.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RecipeUiState {
    object Idle : RecipeUiState()
    object Loading : RecipeUiState()
    data class Success(val recipe: String) : RecipeUiState()
    data class Error(val message: String) : RecipeUiState()
}

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Idle)
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    fun generateRecipe(
        userSystem: UnitSystem,
        servings: Int = 2,
        maxTimeMinutes: Int = 30,
        dietaryLimits: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = RecipeUiState.Loading

            try {
                val currentInventory = inventoryRepository.getAllProductsSync()

                val safeInventoryList = currentInventory
                    .sortedBy { it.expirationDateMillis ?: Long.MAX_VALUE }
                    .take(40)

                val result = recipeRepository.generateRecipe(
                    inventory = safeInventoryList,
                    userSystem = userSystem,
                    servings = servings,
                    maxTimeMinutes = maxTimeMinutes,
                    dietaryLimits = dietaryLimits
                )

                _uiState.value = RecipeUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error(e.localizedMessage ?: "Unknown Error")
            }
        }
    }

    fun resetState() {
        _uiState.value = RecipeUiState.Idle
    }
}