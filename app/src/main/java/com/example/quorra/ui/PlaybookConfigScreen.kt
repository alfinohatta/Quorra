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
import com.example.quorra.data.model.Playbook
import com.example.quorra.data.model.PlaybookCategory
import com.example.quorra.data.model.UserRole
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaybookConfigScreen(viewModel: MainViewModel) {
    val playbooks by viewModel.playbooks.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val showDialog by viewModel.showPlaybookDialog.collectAsState()
    val playbookToEdit by viewModel.playbookToEdit.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text(
                    text = "Operational Playbooks",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Configure recommendation templates and decision logic rules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            items(playbooks) { playbook ->
                PlaybookItem(
                    playbook = playbook,
                    onEdit = { viewModel.openPlaybookDialog(playbook) }
                )
            }
        }
        
        if (currentUserRole == UserRole.CONFIGURER || currentUserRole == UserRole.ADMIN) {
            FloatingActionButton(
                onClick = { viewModel.openPlaybookDialog() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Playbook")
            }
        }
    }

    if (showDialog) {
        PlaybookDialog(
            playbook = playbookToEdit,
            onDismiss = { viewModel.closePlaybookDialog() },
            onSave = { viewModel.savePlaybook(it) }
        )
    }
}

@Composable
fun PlaybookItem(playbook: Playbook, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = playbook.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = playbook.category.name, 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = playbook.description ?: "No description provided.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = onEdit,
                    label = { Text("Edit Logic") },
                    shape = MaterialTheme.shapes.medium
                )
                AssistChip(
                    onClick = { /* TODO */ },
                    label = { Text("Data Sources") },
                    shape = MaterialTheme.shapes.medium
                )
                if (playbook.isActive) {
                    SuggestionChip(
                        onClick = { /* TODO */ },
                        label = { Text("Active") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaybookDialog(
    playbook: Playbook?,
    onDismiss: () -> Unit,
    onSave: (Playbook) -> Unit
) {
    var name by remember { mutableStateOf(playbook?.name ?: "") }
    var description by remember { mutableStateOf(playbook?.description ?: "") }
    var category by remember { mutableStateOf(playbook?.category ?: PlaybookCategory.INVENTORY) }
    var isActive by remember { mutableStateOf(playbook?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (playbook == null) "New Playbook" else "Edit Playbook") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playbook Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlaybookCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }) }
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
                        Playbook(
                            id = playbook?.id ?: System.currentTimeMillis(),
                            companyId = playbook?.companyId ?: 1,
                            name = name,
                            category = category,
                            description = description,
                            isActive = isActive,
                            createdAt = playbook?.createdAt ?: java.util.Date().toString()
                        )
                    )
                },
                enabled = name.isNotBlank()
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
