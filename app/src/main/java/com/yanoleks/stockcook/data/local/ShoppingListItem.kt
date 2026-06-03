package com.yanoleks.stockcook.data.local

data class ShoppingListItem(
    val shoppingId: Int,
    val productId: Int,
    val productName: String,
    val amountToBuy: Double,
    val measurementType: MeasurementType
)