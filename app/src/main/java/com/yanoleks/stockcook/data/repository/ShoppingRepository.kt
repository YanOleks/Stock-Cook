package com.yanoleks.stockcook.data.repository

import com.yanoleks.stockcook.data.local.ProductDao
import com.yanoleks.stockcook.data.local.ShoppingItemEntity
import com.yanoleks.stockcook.data.local.ShoppingListDao
import com.yanoleks.stockcook.data.local.ShoppingListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ShoppingRepository @Inject constructor(
    private val shoppingListDao: ShoppingListDao,
    private val productDao: ProductDao
) {
    val shoppingListFlow: Flow<List<ShoppingListItem>> = shoppingListDao.getShoppingListFlow()
    suspend fun addToShoppingList(productId: Int, amountToBuy: Double, measurementType: com.yanoleks.stockcook.data.local.MeasurementType) {
        withContext(Dispatchers.IO) {
            val existingItem = shoppingListDao.getByProductIdSync(productId)

            if (existingItem != null) {
                val updatedAmount = existingItem.amountToBuy + amountToBuy
                shoppingListDao.insertOrUpdate(existingItem.copy(amountToBuy = updatedAmount))
            } else {
                val newItem = ShoppingItemEntity(
                    productId = productId,
                    amountToBuy = amountToBuy,
                    measurementType = measurementType
                )
                shoppingListDao.insertOrUpdate(newItem)
            }
        }
    }
    suspend fun deleteFromList(shoppingId: Int) {
        withContext(Dispatchers.IO) {
            shoppingListDao.deleteById(shoppingId)
        }
    }

    suspend fun markAsBought(shoppingItem: ShoppingListItem) {
        withContext(Dispatchers.IO) {
            val product = productDao.getProductByIdSync(shoppingItem.productId)

            if (product != null) {
                val newQuantity = product.baseQuantity + shoppingItem.amountToBuy
                productDao.updateProduct(product.copy(baseQuantity = newQuantity))
            }
            shoppingListDao.deleteById(shoppingItem.shoppingId)
        }
    }
}