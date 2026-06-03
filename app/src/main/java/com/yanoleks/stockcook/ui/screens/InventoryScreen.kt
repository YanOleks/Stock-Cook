package com.yanoleks.stockcook.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.data.local.MeasurementType
import com.yanoleks.stockcook.data.local.ProductEntity
import com.yanoleks.stockcook.data.local.StandardUnit
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.ui.components.ProductItem
import com.yanoleks.stockcook.ui.viewmodel.InventoryViewModel
import com.yanoleks.stockcook.ui.viewmodel.ShoppingViewModel
import com.yanoleks.stockcook.ui.viewmodel.SortOption
import com.yanoleks.stockcook.utils.UnitConverter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel = hiltViewModel(),
    shoppingViewModel: ShoppingViewModel = hiltViewModel(),
    onNavigateToAiChef: () -> Unit
) {
    val inventoryList by viewModel.inventoryList.collectAsState()
    val currentSystem by viewModel.userSystem.collectAsState()
    val currentSort by viewModel.currentSort.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }

    // Shopping Dialog States
    var productToShop by remember { mutableStateOf<ProductEntity?>(null) }
    var shopQuantity by remember { mutableStateOf("") }

    // Snackbar state variables
    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val deletedMessage = stringResource(id = R.string.item_deleted)
    val undoText = stringResource(id = R.string.undo)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = stringResource(id = R.string.cd_sort_options),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(id = option.labelResId),
                                            fontWeight = if (option == currentSort) FontWeight.Bold else null
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOption(option)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    TextButton(onClick = onNavigateToAiChef) {
                        Text(
                            text = stringResource(id = R.string.action_ask_ai_chef),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    TextButton(
                        onClick = { viewModel.toggleUnitSystem() },
                        modifier = Modifier.width(96.dp)
                    ) {
                        Text(
                            text = if (currentSystem == UnitSystem.METRIC)
                                stringResource(id = R.string.system_metric)
                            else
                                stringResource(id = R.string.system_imperial),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                productToEdit = null
                showBottomSheet = true
            }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(id = R.string.cd_add_product)
                )
            }
        }
    ) { paddingValues ->

        if (inventoryList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.empty_inventory_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                items(inventoryList, key = { it.id }) { product ->
                    Box(
                        modifier = Modifier.clickable {
                            productToEdit = product
                            showBottomSheet = true
                        }
                    ) {
                        ProductItem(
                            product = product,
                            userSystem = currentSystem,
                            onDelete = {
                                viewModel.deleteProduct(product)

                                coroutineScope.launch {
                                    val result = snackBarHostState.showSnackbar(
                                        message = deletedMessage,
                                        actionLabel = undoText,
                                        duration = SnackbarDuration.Short
                                    )

                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreDeletedProduct()
                                    }
                                }
                            },
                            onAddToList = { productToShop = product }
                        )
                    }
                }
            }
        }

        if (showBottomSheet) {
            AddProductBottomSheet(
                productToEdit = productToEdit,
                userSystem = currentSystem,
                onDismiss = {
                    showBottomSheet = false
                    productToEdit = null
                },
                onSave = { name, quantity, unit, expirationDate ->
                    if (productToEdit == null) {
                        viewModel.addProduct(name, quantity, unit, expirationDate)
                    } else {
                        viewModel.updateProduct(productToEdit!!.id, name, quantity, unit, expirationDate)
                    }
                    showBottomSheet = false
                    productToEdit = null
                }
            )
        }
        if (productToShop != null) {
            val availableUnits = StandardUnit.entries.filter { it.type == productToShop!!.measurementType }
            val defaultUnit = remember(productToShop) {
                when (productToShop!!.measurementType) {
                    MeasurementType.WEIGHT ->
                        if (currentSystem == UnitSystem.IMPERIAL) StandardUnit.POUND else StandardUnit.KILOGRAM
                    MeasurementType.VOLUME ->
                        if (currentSystem == UnitSystem.IMPERIAL) StandardUnit.FLUID_OUNCE else StandardUnit.LITER
                    MeasurementType.COUNT ->
                        StandardUnit.PIECE
                }
            }
            var selectedUnit by remember(productToShop) { mutableStateOf(defaultUnit) }
            var unitMenuExpanded by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = {
                    productToShop = null
                    shopQuantity = ""
                },
                title = {
                    Text(stringResource(id = R.string.dialog_title_buy, productToShop!!.name))
                },
                text = {
                    Column {
                        Text(stringResource(id = R.string.dialog_message_buy_quantity))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = shopQuantity,
                                onValueChange = { shopQuantity = it },
                                label = { Text(stringResource(id = R.string.hint_quantity)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box {
                                OutlinedButton(onClick = { unitMenuExpanded = true }) {
                                    Text(stringResource(id = selectedUnit.symbolResId))
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = stringResource(id = R.string.cd_select_unit)
                                    )
                                }
                                DropdownMenu(
                                    expanded = unitMenuExpanded,
                                    onDismissRequest = { unitMenuExpanded = false }
                                ) {
                                    availableUnits.forEach { unit ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(id = unit.symbolResId)) },
                                            onClick = {
                                                selectedUnit = unit
                                                unitMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val amount = shopQuantity.toDoubleOrNull() ?: 0.0
                        if (amount > 0.0) {
                            // We now pass the user's explicitly chosen unit!
                            shoppingViewModel.addItemToList(
                                productId = productToShop!!.id,
                                inputAmount = amount,
                                unit = selectedUnit
                            )
                            productToShop = null
                            shopQuantity = ""
                        }
                    }) {
                        Text(stringResource(id = R.string.action_add_to_list))
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        productToShop = null
                        shopQuantity = ""
                    }) {
                        Text(stringResource(id = R.string.action_cancel))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductBottomSheet(
    productToEdit: ProductEntity? = null,
    userSystem: UnitSystem,
    onDismiss: () -> Unit,
    onSave: (String, Double, StandardUnit, Long?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialDisplay = remember(productToEdit, userSystem) {
        productToEdit?.let {
            UnitConverter.calculateDisplay(it.baseQuantity, it.measurementType, userSystem)
        }
    }

    var name by remember(productToEdit) { mutableStateOf(productToEdit?.name ?: "") }

    var quantity by remember(productToEdit) {
        mutableStateOf(
            initialDisplay?.first?.let { amt ->
                if (amt % 1.0 == 0.0) String.format(java.util.Locale.US, "%.0f", amt)
                else String.format(java.util.Locale.US, "%.2f", amt)
            } ?: ""
        )
    }

    var expirationDateMillis by remember(productToEdit) { mutableStateOf(productToEdit?.expirationDateMillis) }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = productToEdit?.expirationDateMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= System.currentTimeMillis() - 86400000L
            }
            override fun isSelectableYear(year: Int): Boolean {
                return year >= java.time.LocalDate.now().year
            }
        }
    )

    val formattedDate = expirationDateMillis?.let {
        java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
    } ?: stringResource(id = R.string.hint_set_expiration_optional)

    var nameError by remember { mutableStateOf(false) }
    var quantityError by remember { mutableStateOf(false) }

    var selectedType by remember(productToEdit) { mutableStateOf(productToEdit?.measurementType ?: MeasurementType.WEIGHT) }
    val availableUnits = remember(selectedType) { StandardUnit.entries.filter { it.type == selectedType } }
    var selectedUnit by remember(productToEdit) { mutableStateOf(initialDisplay?.second ?: availableUnits.first()) }

    LaunchedEffect(selectedType) {
        if (selectedUnit !in availableUnits) {
            selectedUnit = availableUnits.first()
        }
    }

    var typeExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val titleResId = if (productToEdit == null) R.string.title_add_new_product else R.string.title_edit_product
            Text(stringResource(id = titleResId), style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text(stringResource(id = R.string.hint_product_name)) },
                isError = nameError,
                supportingText = if (nameError) { { Text(stringResource(id = R.string.error_empty_name)) } } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = stringResource(id = selectedType.labelResId),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(id = R.string.hint_measurement_type)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    MeasurementType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(stringResource(id = type.labelResId)) },
                            onClick = {
                                selectedType = type
                                typeExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = {
                        quantity = it
                        quantityError = false
                    },
                    label = { Text(stringResource(id = R.string.hint_quantity)) },
                    isError = quantityError,
                    supportingText = if (quantityError) { { Text(stringResource(id = R.string.error_invalid_quantity)) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = !unitExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = stringResource(id = selectedUnit.symbolResId),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(id = R.string.hint_unit)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        availableUnits.forEach { unitEnum ->
                            DropdownMenuItem(
                                text = { Text(stringResource(id = unitEnum.symbolResId)) },
                                onClick = {
                                    selectedUnit = unitEnum
                                    unitExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = stringResource(id = R.string.cd_date))
                Spacer(modifier = Modifier.width(8.dp))
                Text(formattedDate)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val sanitizedQuantity = quantity.replace(',', '.')
                    val qtyDouble = sanitizedQuantity.toDoubleOrNull()

                    nameError = name.isBlank()
                    // Allow 0.0 to deplete inventory, but block negative or invalid numbers
                    quantityError = qtyDouble == null || qtyDouble < 0.0

                    if (!nameError && !quantityError) {
                        onSave(name, qtyDouble!!, selectedUnit, expirationDateMillis)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(id = R.string.btn_save_inventory))
            }
        }

        // DatePickerDialog
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        expirationDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }) {
                        Text(stringResource(id = R.string.action_ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(id = R.string.action_cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}