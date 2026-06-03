package com.yanoleks.stockcook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.data.local.ShoppingListItem
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.ui.viewmodel.ShoppingViewModel
import com.yanoleks.stockcook.utils.UnitConverter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    viewModel: ShoppingViewModel = hiltViewModel(),
    userSystem: UnitSystem
) {
    val shoppingList by viewModel.shoppingList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.title_shopping_list)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (shoppingList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.empty_shopping_list),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(shoppingList, key = { it.shoppingId }) { item ->
                    ShoppingItemRow(
                        item = item,
                        userSystem = userSystem,
                        onBought = { viewModel.markItemAsBought(item) },
                        onDelete = { viewModel.deleteItem(item.shoppingId) }
                    )
                }
            }
        }
    }
}

@Composable
fun ShoppingItemRow(
    item: ShoppingListItem,
    userSystem: UnitSystem,
    onBought: () -> Unit,
    onDelete: () -> Unit
) {
    val (displayAmount, displayUnitEnum) = UnitConverter.calculateDisplay(
        baseQuantity = item.amountToBuy,
        type = item.measurementType,
        userSystem = userSystem
    )

    // Formats the number cleanly (e.g., "5" instead of "5.0")
    val formattedNumber = if (displayAmount % 1.0 == 0.0) {
        String.format(java.util.Locale.US, "%.0f", displayAmount)
    } else {
        String.format(java.util.Locale.US, "%.2f", displayAmount)
    }
    val translatedUnit = stringResource(id = displayUnitEnum.symbolResId)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$formattedNumber $translatedUnit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(id = R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.error
                    )
                }

                IconButton(
                    onClick = onBought,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = stringResource(id = R.string.cd_mark_bought)
                    )
                }
            }
        }
    }
}