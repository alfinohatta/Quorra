package com.example.quorra.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.ConditionOperator
import com.example.quorra.data.model.EscalationRule
import com.example.quorra.data.model.UserRole
import java.math.BigDecimal
import java.util.Locale

@Composable
fun EscalationRulesScreen(viewModel: MainViewModel) {
    val rules by viewModel.escalationRules.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val showDialog by viewModel.showRuleDialog.collectAsState()
    val ruleToEdit by viewModel.ruleToEdit.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text(
                    text = "Operational Governance",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Guardrails that enforce executive review for high-stake decisions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            items(rules) { rule ->
                EscalationRuleItem(
                    rule = rule,
                    onEdit = { viewModel.openRuleDialog(rule) },
                    onToggle = { viewModel.toggleRuleStatus(rule) }
                )
            }
        }
        
        if (currentUserRole == UserRole.ADMIN) {
            FloatingActionButton(
                onClick = { viewModel.openRuleDialog() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Rule")
            }
        }
    }

    if (showDialog) {
        EscalationRuleDialog(
            rule = ruleToEdit,
            onDismiss = { viewModel.closeRuleDialog() },
            onSave = { viewModel.saveEscalationRule(it) }
        )
    }
}

@Composable
fun EscalationRuleItem(rule: EscalationRule, onEdit: () -> Unit, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onEdit
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Condition: ${rule.conditionField.replace('_', ' ').replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Value ${rule.conditionOperator.name.replace('_', ' ').lowercase(Locale.ROOT)} ${rule.thresholdValue}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = rule.isActive, 
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Escalate to:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = rule.escalateToRole.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EscalationRuleDialog(
    rule: EscalationRule?,
    onDismiss: () -> Unit,
    onSave: (EscalationRule) -> Unit
) {
    var conditionField by remember { mutableStateOf(rule?.conditionField ?: "financial_impact_estimate") }
    var operator by remember { mutableStateOf(rule?.conditionOperator ?: ConditionOperator.GREATER_THAN) }
    var threshold by remember { mutableStateOf(rule?.thresholdValue?.toString() ?: "") }
    var escalateToRole by remember { mutableStateOf(rule?.escalateToRole ?: UserRole.APPROVER) }
    var isActive by remember { mutableStateOf(rule?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (rule == null) "New Escalation Rule" else "Edit Escalation Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = conditionField,
                    onValueChange = { conditionField = it },
                    label = { Text("Condition Field") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Operator", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConditionOperator.entries.forEach { op ->
                        FilterChip(
                            selected = operator == op,
                            onClick = { operator = op },
                            label = { Text(op.name.replace('_', ' ').lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }) }
                        )
                    }
                }

                OutlinedTextField(
                    value = threshold,
                    onValueChange = { threshold = it },
                    label = { Text("Threshold Value") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Escalate To", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.filter { it != UserRole.OPERATOR }.forEach { role ->
                        FilterChip(
                            selected = escalateToRole == role,
                            onClick = { escalateToRole = role },
                            label = { Text(role.name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isActive, onCheckedChange = { isActive = it })
                    Text("Is Active")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        EscalationRule(
                            id = rule?.id ?: System.currentTimeMillis(),
                            companyId = rule?.companyId ?: 1,
                            playbookId = rule?.playbookId ?: 1,
                            conditionField = conditionField,
                            conditionOperator = operator,
                            thresholdValue = BigDecimal(threshold.ifBlank { "0" }),
                            escalateToRole = escalateToRole,
                            isActive = isActive
                        )
                    )
                },
                enabled = conditionField.isNotBlank() && threshold.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
