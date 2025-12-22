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
import io.github.ztrahmet.atacampussafety.ui.home.components.*
import io.github.ztrahmet.atacampussafety.utils.Resource

// The Home screen that handles the overall layout, search bar, filter lists

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateReport: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    // Collect UI states from the ViewModel
    val state by viewModel.homeState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateReport,
                containerColor = MaterialTheme.colorScheme.primary
            ) { Icon(Icons.Default.Add, "Create Report") }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 2. Filter Row (Horizontal Scroll)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Static Filters (Status & User specific)
                item {
                    FilterChipUI(
                        "All",
                        activeFilter == "All"
                    ) { viewModel.onFilterChanged("All") }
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

                // Visual Divider between static and dynamic filters
                item {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.Gray.copy(0.3f))
                            .padding(horizontal = 4.dp)
                    )
                }

                // Dynamic Type Filters (to create colorful filters automatically)
                items(NotificationType.values().filter { it != NotificationType.OTHER }) { type ->
                    val color = getTypeColor(type.name)
                    FilterChipUI(
                        label = type.name,
                        selected = activeFilter == type.name,
                        customColor = color,
                        onClick = { viewModel.onFilterChanged(type.name) }
                    )
                }
            }

            // 3. Content List (State Handling)
            when (val result = state) {
                is Resource.Loading -> Box(
                    Modifier.fillMaxSize(),
                    Alignment.Center
                ) { CircularProgressIndicator() }

                is Resource.Error -> Box(
                    Modifier.fillMaxSize(),
                    Alignment.Center
                ) { Text(result.message ?: "Error", color = Color.Red) }

                is Resource.Success -> {
                    // Check if list is empty and show appropriate UI
                    if (result.data.isNullOrEmpty()) {
                        EmptyStateUI()
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(result.data) { note -> NotificationItem(note) }
                        }
                    }
                }
            }
        }
    }
}