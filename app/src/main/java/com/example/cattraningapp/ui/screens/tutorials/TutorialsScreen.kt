package com.example.cattraningapp.ui.screens.tutorials

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.model.Difficulty
import com.example.cattraningapp.data.model.TrickData
import com.example.cattraningapp.data.model.TrickProgress
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import com.example.cattraningapp.ui.components.TrickCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialsScreen(
    catRepository: CatRepository,
    trainingRepository: TrainingRepository,
    onTrickClick: (String) -> Unit
) {
    val cats by catRepository.allCats.collectAsState(initial = emptyList())
    var selectedCat by remember { mutableStateOf<Cat?>(null) }

    // Auto-select first cat
    LaunchedEffect(cats) {
        if (selectedCat == null && cats.isNotEmpty()) {
            selectedCat = cats.first()
        }
    }

    val progress by selectedCat?.let { cat ->
        trainingRepository.getProgressForCat(cat.id).collectAsState(initial = emptyList())
    } ?: remember { mutableStateOf(emptyList<TrickProgress>()) }

    val progressMap = remember(progress) {
        progress.associateBy { it.trickId }
    }

    val tricksByDifficulty = remember {
        TrickData.allTricks.groupBy { it.difficulty }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Training Tutorials",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cat selector
            if (cats.isNotEmpty()) {
                item {
                    CatSelector(
                        cats = cats,
                        selectedCat = selectedCat,
                        onCatSelected = { selectedCat = it }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Easy tricks
            item {
                Text(
                    "Easy - Start Here",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(tricksByDifficulty[Difficulty.EASY] ?: emptyList()) { trick ->
                TrickCard(
                    trick = trick,
                    status = progressMap[trick.id]?.status,
                    onClick = { onTrickClick(trick.id) }
                )
            }

            // Medium tricks
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Medium - Level Up",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(tricksByDifficulty[Difficulty.MEDIUM] ?: emptyList()) { trick ->
                TrickCard(
                    trick = trick,
                    status = progressMap[trick.id]?.status,
                    onClick = { onTrickClick(trick.id) }
                )
            }

            // Hard tricks
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Hard - Master Class",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(tricksByDifficulty[Difficulty.HARD] ?: emptyList()) { trick ->
                TrickCard(
                    trick = trick,
                    status = progressMap[trick.id]?.status,
                    onClick = { onTrickClick(trick.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatSelector(
    cats: List<Cat>,
    selectedCat: Cat?,
    onCatSelected: (Cat) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCat?.name ?: "Select a cat",
            onValueChange = {},
            readOnly = true,
            label = { Text("Training with") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            cats.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.name) },
                    onClick = {
                        onCatSelected(cat)
                        expanded = false
                    }
                )
            }
        }
    }
}
