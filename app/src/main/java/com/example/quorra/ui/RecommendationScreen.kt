package com.example.quorra.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.PlaybookCategory
import com.example.quorra.data.model.RecommendationStatus
import com.example.quorra.ui.components.RecommendationItem
import com.example.quorra.ui.components.WhatIfRoom
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationScreen(viewModel: MainViewModel) {
    val recommendations by viewModel.recommendations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedRecommendation by viewModel.selectedRecommendation.collectAsState()
    val scenarios by viewModel.scenarios.collectAsState()
    val scenarioOptions by viewModel.scenarioOptions.collectAsState()
    val suggestedAction by viewModel.suggestedAction.collectAsState()
    val pendingDecision by viewModel.pendingDecision.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()

    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter & Sort Section
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("All Playbooks") }
                        )
                    }
                    items(PlaybookCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { 
                                Text(
                                    category.name.lowercase(Locale.ROOT).replace('_', ' ')
                                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                                ) 
                            }
                        )
                    }
                }
                
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    item {
                        Text(
                            "Sort by:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(SortOrder.entries) { order ->
                        SuggestionChip(
                            onClick = { viewModel.setSortOrder(order) },
                            label = { 
                                Text(
                                    order.name.lowercase(Locale.ROOT)
                                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                                    fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal
                                ) 
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (sortOrder == order) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                labelColor = if (sortOrder == order) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading && recommendations.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (recommendations.isEmpty()) {
                EmptyState(
                    message = "No recommendations found for this facility.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(recommendations, key = { it.id }) { recommendation ->
                        Column {
                            RecommendationItem(
                                recommendation = recommendation,
                                modifier = Modifier.clickable {
                                    viewModel.selectRecommendation(recommendation)
                                }
                            )
                            if (recommendation.status == RecommendationStatus.APPROVED) {
                                Button(
                                    onClick = { 
                                        viewModel.submitOutcome(
                                            recommendation.id,
                                            true,
                                            recommendation.financialImpactEstimate,
                                            "Outcome verified by ${currentUserRole.name}"
                                        )
                                    },
                                    modifier = Modifier
                                        .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                        .fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Text("Verify Outcome & Close Loop", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedRecommendation != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelection() },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            WhatIfRoom(
                scenarios = scenarios,
                scenarioOptions = scenarioOptions,
                currentUserRole = currentUserRole,
                suggestedAction = suggestedAction,
                onAsk = { query -> viewModel.askScenario(query) },
                onOptionSelected = { scenarioId, optionId ->
                    viewModel.selectScenarioOption(scenarioId, optionId)
                },
                onDecision = { type ->
                    viewModel.initiateDecision(type)
                },
                modifier = Modifier.navigationBarsPadding()
            )
        }
    }

    if (pendingDecision != null) {
        DecisionReasoningDialog(
            type = pendingDecision!!,
            onDismiss = { viewModel.cancelDecision() },
            onConfirm = { notes ->
                viewModel.makeDecision(pendingDecision!!, notes)
            }
        )
    }
}

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "¯\\_(ツ)_/¯",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun DecisionReasoningDialog(
    type: com.example.quorra.data.model.DecisionType,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var notes by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text("Confirm ${type.name.lowercase(Locale.ROOT).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}") 
        },
        text = {
            Column {
                Text(
                    "Provide reasoning for this decision. This entry is immutable and will be stored in the audit log.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes & Reasoning") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(notes) },
                enabled = notes.isNotBlank(),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Commit to Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = MaterialTheme.shapes.large
    )
}
