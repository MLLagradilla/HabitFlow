package com.example.habitflow.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.habitflow.domain.model.FilterStatus
import com.example.habitflow.domain.model.FilterType

/**
 * Filter chips row allowing users to filter list items by Status (All / Active / Completed)
 * and Type (All / Tasks / Habits).
 */
@Composable
fun FilterChipsRow(
    selectedStatus: FilterStatus,
    onStatusSelected: (FilterStatus) -> Unit,
    selectedType: FilterType,
    onTypeSelected: (FilterType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Status Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterStatus.entries.forEach { status ->
                val label = when (status) {
                    FilterStatus.ALL -> "All Status"
                    FilterStatus.ACTIVE -> "Active"
                    FilterStatus.COMPLETED -> "Completed"
                }
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = { onStatusSelected(status) },
                    label = { Text(text = label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            // Type Filters Divider / Items
            FilterType.entries.forEach { type ->
                val label = when (type) {
                    FilterType.ALL -> "All Types"
                    FilterType.TASK -> "Tasks Only"
                    FilterType.HABIT -> "Habits Only"
                }
                FilterChip(
                    selected = selectedType == type,
                    onClick = { onTypeSelected(type) },
                    label = { Text(text = label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }
    }
}
