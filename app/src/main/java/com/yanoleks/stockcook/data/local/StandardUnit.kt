package com.yanoleks.stockcook.data.local

import androidx.annotation.StringRes
import com.yanoleks.stockcook.R

enum class StandardUnit(
    val type: MeasurementType,
    @param:StringRes val symbolResId: Int,
    val toBaseMultiplier: Double
) {
    KILOGRAM(MeasurementType.WEIGHT, R.string.unit_kg, 1000.0),
    GRAM(MeasurementType.WEIGHT, R.string.unit_g, 1.0),
    POUND(MeasurementType.WEIGHT, R.string.unit_lbs, 453.592),
    OUNCE(MeasurementType.WEIGHT, R.string.unit_oz, 28.3495),

    LITER(MeasurementType.VOLUME, R.string.unit_l, 1000.0),
    MILLILITER(MeasurementType.VOLUME, R.string.unit_ml, 1.0),
    GALLON(MeasurementType.VOLUME, R.string.unit_gal, 3785.41),
    FLUID_OUNCE(MeasurementType.VOLUME, R.string.unit_fl_oz, 29.5735),

    PIECE(MeasurementType.COUNT, R.string.unit_pcs, 1.0)
}