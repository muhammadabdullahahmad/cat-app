package com.example.cattraningapp.ui.screens.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.model.TrickData
import com.example.cattraningapp.data.model.TrickProgress
import com.example.cattraningapp.data.model.TrickStatus
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    catRepository: CatRepository,
    trainingRepository: TrainingRepository
) {
    val cats by catRepository.allCats.collectAsState(initial = emptyList())
    var selectedCat by remember { mutableStateOf<Cat?>(null) }

    LaunchedEffect(cats) {
        if (selectedCat == null && cats.isNotEmpty()) {
            selectedCat = cats.first()
        }
    }

    val progress by selectedCat?.let { cat ->
        trainingRepository.getProgressForCat(cat.id).collectAsState(initial = emptyList())
    } ?: remember { mutableStateOf(emptyList<TrickProgress>()) }

    val sessionCount by selectedCat?.let { cat ->
        trainingRepository.getSessionCount(cat.id).collectAsState(initial = 0)
    } ?: remember { mutableStateOf(0) }

    val totalTime by selectedCat?.let { cat ->
        trainingRepository.getTotalTrainingTime(cat.id).collectAsState(initial = 0)
    } ?: remember { mutableStateOf(0) }

    val progressMap = remember(progress) {
        progress.associateBy { it.trickId }
    }

    val learnedCount = remember(progress) {
        progress.count { it.status == TrickStatus.LEARNED }
    }

    val inProgressCount = remember(progress) {
        progress.count { it.status == TrickStatus.IN_PROGRESS }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Progress",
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
        if (cats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Add a cat to start tracking progress!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cat selector
                item {
                    CatSelector(
                        cats = cats,
                        selectedCat = selectedCat,
                        onCatSelected = { selectedCat = it }
                    )
                }

                // Stats cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "Learned",
                            value = learnedCount.toString(),
                            subtitle = "of ${TrickData.allTricks.size} tricks",
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        StatCard(
                            title = "In Progress",
                            value = inProgressCount.toString(),
                            subtitle = "tricks",
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "Sessions",
                            value = sessionCount.toString(),
                            subtitle = "total",
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                        StatCard(
                            title = "Time",
                            value = formatTime(totalTime ?: 0),
                            subtitle = "trained",
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                }

                // Tricks grid
                item {
                    Text(
                        "All Tricks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(400.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(TrickData.allTricks) { trick ->
                            TrickProgressItem(
                                name = trick.name,
                                status = progressMap[trick.id]?.status
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun TrickProgressItem(
    name: String,
    status: TrickStatus?
) {
    val icon = when (status) {
        TrickStatus.LEARNED -> Icons.Filled.CheckCircle
        TrickStatus.IN_PROGRESS -> Icons.Filled.PlayCircle
        else -> Icons.Outlined.Circle
    }
    val iconColor = when (status) {
        TrickStatus.LEARNED -> MaterialTheme.colorScheme.primary
        TrickStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (status == TrickStatus.LEARNED)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = iconColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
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
            label = { Text("Viewing progress for") },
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

private fun formatTime(seconds: Int): String {
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m"
        else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
    }
}
