package com.phanhongphuc.demobase.student

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.phanhongphuc.demobase.ui.theme.DemoBaseTheme

@Composable
fun StudentListScreen(
    viewModel: StudentListViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Reload data when screen appears
    LaunchedEffect(Unit) {
        viewModel.loadStudents()
    }

    StudentListContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::setSearchQuery,
        onToggleLayout = viewModel::toggleLayout,
        onNavigateToDetail = onNavigateToDetail
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListContent(
    uiState: StudentListUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleLayout: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    var active by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Manager") },
                actions = {
                    IconButton(onClick = onToggleLayout) {
                        Icon(
                            imageVector = if (uiState.isGridLayout) Icons.Default.List else Icons.Default.GridView,
                            contentDescription = "Toggle Layout"
                        )
                    }
                    IconButton(onClick = { onNavigateToDetail("new") }) {
                        Icon(Icons.Default.Add, "Add Student")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Search Bar with Autocomplete behavior
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onSearch = { active = false },
                active = active,
                onActiveChange = { active = it },
                placeholder = { Text("Search students...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                // Suggestions in the search view
                LazyColumn {
                    items(uiState.filteredStudents) { student ->
                        ListItem(
                            headlineContent = { Text(student.fullName) },
                            supportingContent = { Text(student.className) },
                            leadingContent = { Icon(Icons.Default.Person, null) },
                            modifier = Modifier.clickable {
                                onSearchQueryChange(student.fullName)
                                active = false
                                onNavigateToDetail(student.id)
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Main List/Grid View
            if (uiState.isGridLayout) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredStudents) { student ->
                        StudentCard(
                            student = student,
                            onClick = { onNavigateToDetail(student.id) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredStudents) { student ->
                        StudentCard(
                            student = student,
                            onClick = { onNavigateToDetail(student.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentCard(student: Student, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = student.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Class: ${student.className}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Born: ${student.birthday}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Gender: ${student.gender}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentListScreenPreview() {
    val sampleStudents = listOf(
        Student(fullName = "Nguyen Van A", birthday = "01/01/2000", className = "19KTPM1", gender = "Male"),
        Student(fullName = "Tran Thi B", birthday = "02/02/2000", className = "19KTPM2", gender = "Female")
    )
    
    DemoBaseTheme {
        StudentListContent(
            uiState = StudentListUiState(
                students = sampleStudents,
                filteredStudents = sampleStudents
            ),
            onSearchQueryChange = {},
            onToggleLayout = {},
            onNavigateToDetail = {}
        )
    }
}
