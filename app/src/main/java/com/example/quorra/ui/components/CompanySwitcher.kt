package com.example.quorra.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.Company

@Composable
fun CompanySwitcher(
    companies: List<Company>,
    selectedCompany: Company?,
    onCompanySelected: (Company?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Home,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedCompany?.name ?: "All Facilities",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
        }
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { 
                    Text(
                        "All Facilities", 
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selectedCompany == null) FontWeight.Bold else FontWeight.Normal
                    ) 
                },
                onClick = {
                    onCompanySelected(null)
                    expanded = false
                },
                leadingIcon = {
                    RadioButton(selected = selectedCompany == null, onClick = null)
                }
            )
            companies.forEach { company ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = company.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (company.id == selectedCompany?.id) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onCompanySelected(company)
                        expanded = false
                    },
                    leadingIcon = {
                        RadioButton(selected = company.id == selectedCompany?.id, onClick = null)
                    }
                )
            }
        }
    }
}
