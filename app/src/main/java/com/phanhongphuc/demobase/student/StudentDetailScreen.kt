package com.phanhongphuc.demobase.student

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.phanhongphuc.demobase.ui.theme.DemoBaseTheme

@Composable
fun StudentDetailScreen(
    studentId: String,
    viewModel: StudentDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(studentId) {
        viewModel.initialize(studentId)
    }

    StudentDetailContent(
        uiState = uiState,
        onFullNameChange = viewModel::updateFullName,
        onBirthdayChange = viewModel::updateBirthday,
        onClassNameChange = viewModel::updateClassName,
        onGenderChange = viewModel::updateGender,
        onSave = {
            viewModel.saveStudent()
            onNavigateBack()
        },
        onDelete = {
            viewModel.deleteStudent()
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailContent(
    uiState: StudentDetailUiState,
    onFullNameChange: (String) -> Unit,
    onBirthdayChange: (String) -> Unit,
    onClassNameChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isNew) "Add Student" else "Edit Student") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (!uiState.isNew) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.fullName,
                onValueChange = onFullNameChange,
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = uiState.birthday,
                onValueChange = onBirthdayChange,
                label = { Text("Birthday") },
                modifier = Modifier.fillMaxWidth()
            )

            // Class Selection Dropdown
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = uiState.className,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Class") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    uiState.availableClasses.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(text = item) },
                            onClick = {
                                onClassNameChange(item)
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.gender,
                onValueChange = onGenderChange,
                label = { Text("Gender") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentDetailScreenPreview() {
    DemoBaseTheme {
        StudentDetailContent(
            uiState = StudentDetailUiState(
                fullName = "Nguyen Van A",
                birthday = "01/01/2000",
                className = "19KTPM1",
                gender = "Male",
                isNew = false
            ),
            onFullNameChange = {},
            onBirthdayChange = {},
            onClassNameChange = {},
            onGenderChange = {},
            onSave = {},
            onDelete = {},
            onNavigateBack = {}
        )
    }
}
