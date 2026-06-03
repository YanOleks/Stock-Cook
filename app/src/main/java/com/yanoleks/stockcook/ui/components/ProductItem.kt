package com.yanoleks.stockcook.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart // NEW IMPORT
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.data.local.ProductEntity
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.utils.UnitConverter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun ProductItem(
    product: ProductEntity,
    userSystem: UnitSystem,
    onDelete: () -> Unit,
    onAddToList: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = product.name, style = MaterialTheme.typography.titleMedium)

                val (displayAmount, displayUnitEnum) = UnitConverter.calculateDisplay(
                    baseQuantity = product.baseQuantity,
                    type = product.measurementType,
                    userSystem = userSystem
                )

                val formattedNumber = if (displayAmount % 1.0 == 0.0) {
                    String.format(Locale.US, "%.0f", displayAmount)
                } else {
                    String.format(Locale.US, "%.2f", displayAmount)
                }
                val translatedUnit = stringResource(id = displayUnitEnum.symbolResId)

                Text(
                    text = stringResource(id = R.string.label_quantity, formattedNumber, translatedUnit),
                    style = MaterialTheme.typography.bodyMedium
                )
                product.expirationDateMillis?.let { expMillis ->
                    val today = LocalDate.now()
                    val expDate = Instant.ofEpochMilli(expMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()

                    val daysLeft = ChronoUnit.DAYS.between(today, expDate).toInt()

                    val (textColor, label) = when {
                        daysLeft < 0 ->
                            MaterialTheme.colorScheme.error to stringResource(R.string.label_expired)
                        daysLeft in 0..1 ->
                            Color(0xFFE6A800) to stringResource(R.string.label_expiring_soon, daysLeft)
                        else ->
                            MaterialTheme.colorScheme.onSurfaceVariant to stringResource(R.string.label_expires_in, daysLeft)
                    }

                    Text(
                        text = label,
                        color = textColor,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Row {
                IconButton(onClick = onAddToList) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = stringResource(id = R.string.nav_shopping),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(id = R.string.cd_delete_product, product.name),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}