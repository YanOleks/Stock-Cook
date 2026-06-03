package com.yanoleks.stockcook.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shopping_list",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"], unique = true)]
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val shoppingId: Int = 0,
    val productId: Int,
    val amountToBuy: Double,
    val measurementType: MeasurementType
)