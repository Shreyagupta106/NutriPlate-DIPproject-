package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_analyses")
data class MealAnalysisEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val containerId: String,
    val vegPct: Float,
    val carbPct: Float,
    val protPct: Float,
    val fruitPct: Float,
    val emptyPct: Float,
    val healthyPlateScore: Int,
    val healthStatus: String,
    val recommendationsJson: String,
    val processingTimeMs: Long
)
