package com.yanoleks.stockcook.utils

import com.yanoleks.stockcook.data.local.MeasurementType
import com.yanoleks.stockcook.data.local.StandardUnit
import com.yanoleks.stockcook.data.local.UnitSystem

object UnitConverter {
    fun convertToBase(displayQuantity: Double, unit: StandardUnit): Double {
        return displayQuantity * unit.toBaseMultiplier
    }
    fun calculateDisplay(
        baseQuantity: Double,
        type: MeasurementType,
        userSystem: UnitSystem = UnitSystem.METRIC
    ): Pair<Double, StandardUnit> {
        return when (type) {
            MeasurementType.WEIGHT -> {
                if (userSystem == UnitSystem.METRIC) {
                    val kg = baseQuantity / StandardUnit.KILOGRAM.toBaseMultiplier
                    if (kg >= 1.0) Pair(kg, StandardUnit.KILOGRAM)
                    else Pair(baseQuantity, StandardUnit.GRAM)
                } else {
                    val lbs = baseQuantity / StandardUnit.POUND.toBaseMultiplier
                    if (lbs >= 1.0) Pair(lbs, StandardUnit.POUND)
                    else Pair(baseQuantity / StandardUnit.OUNCE.toBaseMultiplier, StandardUnit.OUNCE)
                }
            }
            MeasurementType.VOLUME -> {
                if (userSystem == UnitSystem.METRIC) {
                    val l = baseQuantity / StandardUnit.LITER.toBaseMultiplier
                    if (l >= 1.0) Pair(l, StandardUnit.LITER)
                    else Pair(baseQuantity, StandardUnit.MILLILITER)
                } else {
                    val gal = baseQuantity / StandardUnit.GALLON.toBaseMultiplier
                    if (gal >= 1.0) Pair(gal, StandardUnit.GALLON)
                    else Pair(baseQuantity / StandardUnit.FLUID_OUNCE.toBaseMultiplier, StandardUnit.FLUID_OUNCE)
                }
            }
            MeasurementType.COUNT -> {
                Pair(baseQuantity, StandardUnit.PIECE)
            }
        }
    }
}