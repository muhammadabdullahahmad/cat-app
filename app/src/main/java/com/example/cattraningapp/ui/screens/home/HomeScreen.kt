package com.example.cattraningapp.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import com.example.cattraningapp.ui.components.CatCard
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    catRepository: CatRepository,
    trainingRepository: TrainingRepository,
    onAddCat: () -> Unit,
    onCatClick: (Long) -> Unit
) {
    val cats by catRepository.allCats.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Cats",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddCat,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add Cat") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        if (cats.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                onAddCat = onAddCat
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cats, key = { it.id }) { cat ->
                    CatCardWithStats(
                        cat = cat,
                        trainingRepository = trainingRepository,
                        onClick = { onCatClick(cat.id) }
                    )
                }
                // Add some space at the bottom for the FAB
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
private fun CatCardWithStats(
    cat: Cat,
    trainingRepository: TrainingRepository,
    onClick: () -> Unit
) {
    val tricksLearned by trainingRepository.countLearnedTricks(cat.id)
        .collectAsState(initial = 0)
    val sessionCount by trainingRepository.getSessionCount(cat.id)
        .collectAsState(initial = 0)

    CatCard(
        cat = cat,
        tricksLearned = tricksLearned,
        totalSessions = sessionCount,
        onClick = onClick
    )
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    onAddCat: () -> Unit
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Pets,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No cats yet!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add your first cat to start their training journey",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onAddCat) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Your Cat")
        }
    }
}
