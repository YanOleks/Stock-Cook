package com.yanoleks.stockcook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.data.local.UnitSystem
import com.yanoleks.stockcook.ui.viewmodel.RecipeUiState
import com.yanoleks.stockcook.ui.viewmodel.RecipeViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(
    viewModel: RecipeViewModel = hiltViewModel(),
    userSystem: UnitSystem,
    onNavigateBack: () -> Unit // NEW: Callback to tell the NavGraph to pop back
) {
    val uiState by viewModel.uiState.collectAsState()

    var servings by remember { mutableFloatStateOf(2f) }
    var maxTime by remember { mutableFloatStateOf(30f) }
    var diet by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.title_ai_chef)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Ensures content isn't hidden under the top bar
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = uiState) {

                is RecipeUiState.Idle -> {
                    Text(
                        text = stringResource(id = R.string.recipe_idle_description),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.title_chef_preferences),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Servings Slider
                            Text(text = stringResource(id = R.string.label_servings, servings.roundToInt()))
                            Slider(
                                value = servings,
                                onValueChange = { servings = it },
                                valueRange = 1f..8f,
                                steps = 6
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Prep Time Slider
                            Text(text = stringResource(id = R.string.label_prep_time, maxTime.roundToInt()))
                            Slider(
                                value = maxTime,
                                onValueChange = { maxTime = it },
                                valueRange = 15f..120f,
                                steps = 6
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Dietary Restrictions
                            OutlinedTextField(
                                value = diet,
                                onValueChange = { diet = it },
                                label = { Text(stringResource(id = R.string.hint_dietary_restrictions)) },
                                placeholder = { Text(stringResource(id = R.string.hint_diet_example)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.generateRecipe(
                                userSystem = userSystem,
                                servings = servings.roundToInt(),
                                maxTimeMinutes = maxTime.roundToInt(),
                                dietaryLimits = diet
                            )
                        },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        Text(stringResource(id = R.string.action_ask_ai_chef))
                    }
                }

                is RecipeUiState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(stringResource(id = R.string.recipe_loading_text))
                }

                is RecipeUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = stringResource(id = R.string.recipe_success_title),
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Text(
                            text = state.recipe,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.resetState() },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(stringResource(id = R.string.action_try_another_recipe))
                        }
                    }
                }

                is RecipeUiState.Error -> {
                    Text(
                        text = state.message, // Just print the raw string
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.generateRecipe(
                                userSystem = userSystem,
                                servings = servings.roundToInt(),
                                maxTimeMinutes = maxTime.roundToInt(),
                                dietaryLimits = diet
                            )
                        }
                    ) {
                        Text(stringResource(id = R.string.action_try_again))
                    }
                }
            }
        }
    }
}