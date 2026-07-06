package com.example.quorra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.WhatIfScenario
import com.example.quorra.data.model.ScenarioOption
import java.util.Locale

@Composable
fun WhatIfRoom(
    scenarios: List<WhatIfScenario>,
    scenarioOptions: Map<Long, List<ScenarioOption>>,
    currentUserRole: com.example.quorra.data.model.UserRole,
    suggestedAction: String? = null,
    onAsk: (String) -> Unit,
    onOptionSelected: (Long, Long) -> Unit,
    onDecision: (com.example.quorra.data.model.DecisionType) -> Unit,
    modifier: Modifier = Modifier
) {
    var queryText by remember { mutableStateOf("") }
    
    val canApprove = currentUserRole == com.example.quorra.data.model.UserRole.APPROVER || 
                     currentUserRole == com.example.quorra.data.model.UserRole.ADMIN

    Column(modifier = modifier.fillMaxHeight(0.9f).padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Simulation Laboratory",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        
        if (suggestedAction != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = suggestedAction,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (scenarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "No simulations active. Ask a 'What If' question to begin forecasting.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(scenarios) { scenario ->
                        ScenarioBlock(
                            scenario = scenario,
                            options = scenarioOptions[scenario.id] ?: emptyList(),
                            onOptionSelected = { optionId -> onOptionSelected(scenario.id, optionId) }
                        )
                    }
                }
            }
        }
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp).alpha(0.5f))

        SimulationControls(
            queryText = queryText,
            onQueryChange = { queryText = it },
            onAsk = {
                onAsk(it)
                queryText = ""
            },
            canApprove = canApprove,
            onDecision = onDecision
        )
    }
}

@Composable
fun ScenarioBlock(
    scenario: WhatIfScenario,
    options: List<ScenarioOption>,
    onOptionSelected: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = "Query: ${scenario.queryText}",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        if (options.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ScenarioComparisonChart(options = options)
            Spacer(modifier = Modifier.height(16.dp))
            
            options.forEach { option ->
                OptionCard(option = option, onClick = { onOptionSelected(option.id) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OptionCard(option: ScenarioOption, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
        border = if (option.selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (option.selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = option.optionLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (option.selected) {
                    Icon(
                        Icons.Default.Info, 
                        contentDescription = "Selected", 
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = option.projectedOutcome, 
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricSnippet("Cost", "$${String.format(Locale.ROOT, "%,.0f", option.projectedCost)}")
                MetricSnippet("Timeline", "${option.projectedDays ?: 0}d")
            }

            if (option.dataConfidenceImpact != 0.0 || option.modelConfidenceImpact != 0.0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ImpactBadge("Data", option.dataConfidenceImpact)
                    ImpactBadge("Model", option.modelConfidenceImpact)
                }
            }
        }
    }
}

@Composable
fun MetricSnippet(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ImpactBadge(label: String, impact: Double) {
    val color = if (impact >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
    val sign = if (impact >= 0) "+" else ""
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = "$label: $sign$impact%",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SimulationControls(
    queryText: String,
    onQueryChange: (String) -> Unit,
    onAsk: (String) -> Unit,
    canApprove: Boolean,
    onDecision: (com.example.quorra.data.model.DecisionType) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        var simulatedDelay by remember { mutableStateOf(0f) }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Delay Sensitivity: ${simulatedDelay.toInt()} days",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = simulatedDelay,
                onValueChange = { simulatedDelay = it },
                valueRange = 0f..30f,
                modifier = Modifier.width(150.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = queryText,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("What if the cargo is delayed by 2 days?") },
            trailingIcon = {
                IconButton(
                    onClick = { 
                        val augmented = if (simulatedDelay > 0) "$queryText (+${simulatedDelay.toInt()}d delay)" else queryText
                        onAsk(augmented)
                    },
                    enabled = queryText.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Simulate")
                }
            },
            shape = MaterialTheme.shapes.large
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onDecision(com.example.quorra.data.model.DecisionType.APPROVED) },
                modifier = Modifier.weight(1f),
                enabled = canApprove,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(if (canApprove) "Commit Approval" else "Approval Locked")
            }
            OutlinedButton(
                onClick = { onDecision(com.example.quorra.data.model.DecisionType.ESCALATED) },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Escalate Call")
            }
        }
    }
}

@Composable
fun ScenarioComparisonChart(options: List<ScenarioOption>) {
    val maxCost = options.map { it.projectedCost.toDouble() }.maxOrNull() ?: 1.0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Cost-Impact Distribution", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            options.forEach { option ->
                val ratio = (option.projectedCost.toDouble() / maxCost).toFloat()
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = option.optionLabel,
                            modifier = Modifier.width(100.dp),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(modifier = Modifier.weight(1f).height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .background(
                                        if (option.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                                        MaterialTheme.shapes.small
                                    )
                            )
                        }
                        Text(
                            text = "$${String.format(Locale.ROOT, "%,.0f", option.projectedCost)}",
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
