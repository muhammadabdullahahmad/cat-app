package com.example.cattraningapp.ui.screens.clicker

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.model.TrainingSession
import com.example.cattraningapp.data.model.TrickData
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClickerScreen(
    catRepository: CatRepository,
    trainingRepository: TrainingRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val cats by catRepository.allCats.collectAsState(initial = emptyList())
    var selectedCat by remember { mutableStateOf<Cat?>(null) }
    var selectedTrickId by remember { mutableStateOf<String?>(null) }

    // Timer state
    var isTimerRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    // Treat reminder
    var treatReminderEnabled by remember { mutableStateOf(false) }
    var treatReminderInterval by remember { mutableIntStateOf(30) }
    var showTreatReminder by remember { mutableStateOf(false) }

    // Click counter
    var clickCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(cats) {
        if (selectedCat == null && cats.isNotEmpty()) {
            selectedCat = cats.first()
        }
    }

    // Timer effect
    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000)
            elapsedSeconds++
        }
    }

    // Treat reminder effect
    LaunchedEffect(isTimerRunning, treatReminderEnabled, elapsedSeconds) {
        if (isTimerRunning && treatReminderEnabled && elapsedSeconds > 0) {
            if (elapsedSeconds % treatReminderInterval == 0) {
                showTreatReminder = true
                delay(2000)
                showTreatReminder = false
            }
        }
    }

    // Save session when stopping
    fun saveSession() {
        if (elapsedSeconds > 0 && selectedCat != null) {
            scope.launch {
                trainingRepository.recordSession(
                    TrainingSession(
                        catId = selectedCat!!.id,
                        trickId = selectedTrickId ?: "general",
                        durationSeconds = elapsedSeconds
                    )
                )
            }
        }
        isTimerRunning = false
        elapsedSeconds = 0
        clickCount = 0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Training Clicker",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cat and trick selectors
            if (cats.isNotEmpty()) {
                CatTrickSelector(
                    cats = cats,
                    selectedCat = selectedCat,
                    selectedTrickId = selectedTrickId,
                    onCatSelected = { selectedCat = it },
                    onTrickSelected = { selectedTrickId = it }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timer display
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatTime(elapsedSeconds),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 56.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$clickCount clicks",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clicker button
            ClickerButton(
                onClick = { clickCount++ },
                enabled = isTimerRunning || cats.isEmpty()
            )

            // Treat reminder popup
            if (showTreatReminder) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Cake,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Time for a treat!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Treat reminder toggle
            Card(
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Treat Reminder",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Every ${treatReminderInterval}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = treatReminderEnabled,
                        onCheckedChange = { treatReminderEnabled = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Start/Stop buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isTimerRunning) {
                    Button(
                        onClick = { saveSession() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("End Session")
                    }
                } else {
                    Button(
                        onClick = {
                            if (selectedCat != null) {
                                isTimerRunning = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = selectedCat != null,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Session")
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun ClickerButton(
    onClick: () -> Unit,
    enabled: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(180.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.TouchApp,
                contentDescription = "Click",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                "TAP",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatTrickSelector(
    cats: List<Cat>,
    selectedCat: Cat?,
    selectedTrickId: String?,
    onCatSelected: (Cat) -> Unit,
    onTrickSelected: (String?) -> Unit
) {
    var catExpanded by remember { mutableStateOf(false) }
    var trickExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Cat selector
        ExposedDropdownMenuBox(
            expanded = catExpanded,
            onExpandedChange = { catExpanded = !catExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedCat?.name ?: "Cat",
                onValueChange = {},
                readOnly = true,
                label = { Text("Cat") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                modifier = Modifier.menuAnchor(),
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = catExpanded,
                onDismissRequest = { catExpanded = false }
            ) {
                cats.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            onCatSelected(cat)
                            catExpanded = false
                        }
                    )
                }
            }
        }

        // Trick selector
        ExposedDropdownMenuBox(
            expanded = trickExpanded,
            onExpandedChange = { trickExpanded = !trickExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedTrickId?.let { id ->
                    TrickData.allTricks.find { it.id == id }?.name
                } ?: "General",
                onValueChange = {},
                readOnly = true,
                label = { Text("Trick") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = trickExpanded) },
                modifier = Modifier.menuAnchor(),
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = trickExpanded,
                onDismissRequest = { trickExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("General Training") },
                    onClick = {
                        onTrickSelected(null)
                        trickExpanded = false
                    }
                )
                TrickData.allTricks.forEach { trick ->
                    DropdownMenuItem(
                        text = { Text(trick.name) },
                        onClick = {
                            onTrickSelected(trick.id)
                            trickExpanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
