package com.yanoleks.stockcook.data.repository

import com.yanoleks.stockcook.data.local.ProductDao
import com.yanoleks.stockcook.data.local.ProductEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class InventoryRepository @Inject constructor(
    private val productDao: ProductDao
){

    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()

    suspend fun addProduct(product: ProductEntity) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: ProductEntity){
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }

    suspend fun getAllProductsSync() : List<ProductEntity> {
        return productDao.getAllProductsSync()
    }
}