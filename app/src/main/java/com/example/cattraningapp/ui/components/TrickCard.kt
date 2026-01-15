package com.example.cattraningapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cattraningapp.data.model.Difficulty
import com.example.cattraningapp.data.model.Trick
import com.example.cattraningapp.data.model.TrickStatus

@Composable
fun TrickCard(
    trick: Trick,
    status: TrickStatus?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status icon
            val statusIcon = when (status) {
                TrickStatus.LEARNED -> Icons.Filled.CheckCircle
                TrickStatus.IN_PROGRESS -> Icons.Filled.PlayCircle
                else -> Icons.Outlined.Circle
            }
            val statusColor = when (status) {
                TrickStatus.LEARNED -> MaterialTheme.colorScheme.primary
                TrickStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.outline
            }

            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = statusColor
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trick.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = trick.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            DifficultyBadge(difficulty = trick.difficulty)
        }
    }
}

@Composable
fun DifficultyBadge(difficulty: Difficulty) {
    val (text, color) = when (difficulty) {
        Difficulty.EASY -> "Easy" to MaterialTheme.colorScheme.primary
        Difficulty.MEDIUM -> "Medium" to MaterialTheme.colorScheme.tertiary
        Difficulty.HARD -> "Hard" to MaterialTheme.colorScheme.error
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
