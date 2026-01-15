package com.example.cattraningapp.ui.screens.tutorials

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.model.TrickData
import com.example.cattraningapp.data.model.TrickStatus
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import com.example.cattraningapp.ui.components.DifficultyBadge
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialDetailScreen(
    trickId: String,
    catRepository: CatRepository,
    trainingRepository: TrainingRepository,
    onBack: () -> Unit,
    onStartTraining: () -> Unit
) {
    val trick = remember { TrickData.allTricks.find { it.id == trickId } }
    val scope = rememberCoroutineScope()

    val cats by catRepository.allCats.collectAsState(initial = emptyList())
    var selectedCat by remember { mutableStateOf<Cat?>(null) }

    LaunchedEffect(cats) {
        if (selectedCat == null && cats.isNotEmpty()) {
            selectedCat = cats.first()
        }
    }

    val progress by selectedCat?.let { cat ->
        trainingRepository.getProgressFlow(cat.id, trickId).collectAsState(initial = null)
    } ?: remember { mutableStateOf(null) }

    if (trick == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Trick not found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(trick.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (progress?.status != TrickStatus.LEARNED) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    selectedCat?.let { cat ->
                                        trainingRepository.updateStatus(
                                            cat.id,
                                            trickId,
                                            TrickStatus.LEARNED
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark Learned")
                        }
                    }

                    Button(
                        onClick = onStartTraining,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Training")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cat selector
            if (cats.isNotEmpty()) {
                item {
                    CatSelectorCompact(
                        cats = cats,
                        selectedCat = selectedCat,
                        onCatSelected = { selectedCat = it }
                    )
                }
            }

            // Header with difficulty
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DifficultyBadge(difficulty = trick.difficulty)
                    progress?.let {
                        StatusBadge(status = it.status)
                    }
                }
            }

            // Description
            item {
                Text(
                    text = trick.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Progress stats
            progress?.let { prog ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = prog.sessionsCount.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Sessions",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Steps header
            item {
                Text(
                    "Training Steps",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Steps list
            itemsIndexed(trick.steps) { index, step ->
                StepItem(
                    stepNumber = index + 1,
                    text = step
                )
            }

            // Tip card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Pro Tip",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Keep training sessions short (5-10 minutes) and always end on a positive note!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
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

@Composable
private fun StepItem(stepNumber: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = stepNumber.toString(),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatusBadge(status: TrickStatus) {
    val (text, color) = when (status) {
        TrickStatus.NOT_STARTED -> "Not Started" to MaterialTheme.colorScheme.outline
        TrickStatus.IN_PROGRESS -> "In Progress" to MaterialTheme.colorScheme.tertiary
        TrickStatus.LEARNED -> "Learned!" to MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatSelectorCompact(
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
            value = selectedCat?.name ?: "Select cat",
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
