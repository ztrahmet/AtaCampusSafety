package io.github.ztrahmet.atacampussafety.ui.home

/*
 * Copyright (c) 2025 AtaCampusSafety
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.components.NotificationCard
import io.github.ztrahmet.atacampussafety.ui.home.components.EmptyStateUI
import io.github.ztrahmet.atacampussafety.ui.home.components.FilterChipUI
import io.github.ztrahmet.atacampussafety.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateReport: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.homeState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()

    // Root Container
    Box(modifier = Modifier.fillMaxSize()) {

        // Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp), // Side margins for content
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                placeholder = { Text("Search...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Filter Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Static Filters
                item {
                    FilterChipUI("All", activeFilter == "All") { viewModel.onFilterChanged("All") }
                }
                item {
                    FilterChipUI(
                        "Open",
                        activeFilter == "Open"
                    ) { viewModel.onFilterChanged("Open") }
                }
                item {
                    FilterChipUI(
                        "Followed",
                        activeFilter == "Followed"
                    ) { viewModel.onFilterChanged("Followed") }
                }

                // Divider
                item {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.Gray.copy(alpha = 0.3f))
                            .padding(horizontal = 4.dp)
                    )
                }

                // Dynamic Type Filters (from Enum)
                items(NotificationType.entries.filter { it != NotificationType.OTHER }) { type ->
                    FilterChipUI(
                        label = type.name,
                        selected = activeFilter == type.name,
                        onClick = { viewModel.onFilterChanged(type.name) }
                    )
                }
            }

            // List Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Push to fill remaining space
            ) {
                when (val result = state) {
                    is Resource.Loading -> Box(
                        Modifier.fillMaxSize(),
                        Alignment.Center
                    ) { CircularProgressIndicator() }

                    is Resource.Error -> Box(
                        Modifier.fillMaxSize(),
                        Alignment.Center
                    ) { Text(result.message ?: "Error", color = MaterialTheme.colorScheme.error) }

                    is Resource.Success -> {
                        if (result.data.isNullOrEmpty()) {
                            EmptyStateUI()
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 0.dp)
                            ) {
                                items(result.data) { notification ->
                                    NotificationCard(
                                        notification = notification,
                                        onClick = { onNavigateToDetail(notification.id) }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(72.dp)) }
                            }
                        }
                    }
                }
            }
        }

        // Create Button
        FloatingActionButton(
            onClick = onNavigateToCreateReport,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, "Create Report")
        }
    }
}