package com.yanoleks.stockcook.data.local

import androidx.annotation.StringRes
import com.yanoleks.stockcook.R

enum class MeasurementType(@param:StringRes val labelResId: Int) {
    WEIGHT(R.string.type_weight),
    VOLUME(R.string.type_volume),
    COUNT(R.string.type_count)
}

enum class UnitSystem {
    METRIC,
    IMPERIAL
}