package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firestore.FirestoreMealRecord
import com.example.database.MealAnalysisEntity
import com.example.ui.theme.BentoBorderColor
import com.example.ui.theme.BentoLightPurpleContainer
import com.example.ui.theme.BentoOnPurpleContainer
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.SoftWhiteBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class HistoryFilter {
    ALL,
    CLOUD_FIRESTORE,
    LOCAL_ROOM
}

@Composable
fun HistoryScreen(
    analyses: List<MealAnalysisEntity>,
    onSelectHistoryItem: (MealAnalysisEntity) -> Unit,
    onClearHistoryClicked: () -> Unit,
    modifier: Modifier = Modifier,
    firestoreMeals: List<FirestoreMealRecord> = emptyList(),
    onDeleteFirestoreMeal: (String) -> Unit = {}
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhiteBg)
            .padding(16.dp)
            .testTag("history_screen")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "STORAGE & CLOUD SYNC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = BentoPurplePrimary
                )
                Text(
                    text = "Saved Meals",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1C1B1F)
                )
            }

            if (analyses.isNotEmpty()) {
                IconButton(
                    onClick = onClearHistoryClicked,
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear History",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Storage Mode Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == HistoryFilter.ALL,
                onClick = { selectedFilter = HistoryFilter.ALL },
                label = { Text("All (${analyses.size + firestoreMeals.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BentoPurplePrimary,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = selectedFilter == HistoryFilter.CLOUD_FIRESTORE,
                onClick = { selectedFilter = HistoryFilter.CLOUD_FIRESTORE },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Cloud (${firestoreMeals.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF1B5E20),
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = selectedFilter == HistoryFilter.LOCAL_ROOM,
                onClick = { selectedFilter = HistoryFilter.LOCAL_ROOM },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Local (${analyses.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BentoPurplePrimary,
                    selectedLabelColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        val hasNoItems = when (selectedFilter) {
            HistoryFilter.ALL -> analyses.isEmpty() && firestoreMeals.isEmpty()
            HistoryFilter.CLOUD_FIRESTORE -> firestoreMeals.isEmpty()
            HistoryFilter.LOCAL_ROOM -> analyses.isEmpty()
        }

        if (hasNoItems) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Empty History",
                            tint = BentoOnPurpleContainer,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Meals Recorded",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnPurpleContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Analyze any plate or choose a preset to persist your results locally and sync to Firebase Firestore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoOnPurpleContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Cloud Firestore Meals
                if (selectedFilter != HistoryFilter.LOCAL_ROOM) {
                    items(firestoreMeals, key = { "cloud_${it.id}" }) { meal ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("firestore_meal_${meal.id}"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2E7D32)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${meal.healthyPlateScore}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = meal.mealTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF1B5E20)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF81C784).copy(alpha = 0.3f)
                                            ) {
                                                Text(
                                                    text = "☁️ Firestore",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1B5E20)
                                                )
                                            }
                                        }

                                        val timeStr = meal.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Just now"
                                        Text(
                                            text = "$timeStr • ${meal.primaryCategory.replace("_", " ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF388E3C)
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Veg: ${meal.vegFoodPct.toInt()}% • No-Veg: ${meal.withoutVegFoodPct.toInt()}% • Snacks: ${meal.snacksPct.toInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteFirestoreMeal(meal.id) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete from Cloud",
                                        tint = Color(0xFFC62828).copy(alpha = 0.7f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Local Room Meals
                if (selectedFilter != HistoryFilter.CLOUD_FIRESTORE) {
                    items(analyses, key = { "room_${it.id}" }) { entity ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_item_${entity.id}")
                                .clickable { onSelectHistoryItem(entity) },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoLightPurpleContainer),
                            border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(BentoPurplePrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${entity.healthyPlateScore}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = entity.containerId.replace("_", " ").uppercase(),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = BentoOnPurpleContainer
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = BentoPurpleContainer
                                            ) {
                                                Text(
                                                    text = "📱 Local Room",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BentoOnPurpleContainer
                                                )
                                            }
                                        }

                                        Text(
                                            text = dateFormat.format(Date(entity.timestamp)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BentoOnPurpleContainer.copy(alpha = 0.7f)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Veg: ${entity.vegPct.toInt()}% • Prot: ${entity.protPct.toInt()}% • Carb: ${entity.carbPct.toInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoOnPurpleContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
