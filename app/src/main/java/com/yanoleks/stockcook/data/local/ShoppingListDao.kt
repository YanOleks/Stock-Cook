package com.yanoleks.stockcook.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query("""
        SELECT s.shoppingId, s.productId, p.name AS productName, s.amountToBuy, s.measurementType 
        FROM shopping_list s 
        INNER JOIN products p ON s.productId = p.id
    """)
    fun getShoppingListFlow(): Flow<List<ShoppingListItem>>

    @Query("SELECT * FROM shopping_list WHERE shoppingId = :id")
    suspend fun getShoppingItemSync(id: Int): ShoppingItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: ShoppingItemEntity)

    @Delete
    suspend fun delete(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_list WHERE shoppingId = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM shopping_list WHERE productId = :productId LIMIT 1")
    suspend fun getByProductIdSync(productId: Int): ShoppingItemEntity?
}