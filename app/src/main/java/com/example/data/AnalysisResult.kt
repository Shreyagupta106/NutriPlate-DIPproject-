package com.example.data

import android.graphics.Bitmap

data class DipStageSnapshot(
    val stageIndex: Int,
    val title: String,
    val techDescription: String,
    val bitmap: Bitmap
)

data class AnalysisResult(
    val id: String = System.currentTimeMillis().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val container: FoodContainer,
    val originalBitmap: Bitmap,
    val processedBitmap: Bitmap,
    val overlayBitmap: Bitmap,
    val percentages: Map<FoodGroup, Float>,
    val pixelCounts: Map<FoodGroup, Long>,
    val totalFoodPixels: Long,
    val healthyPlateScore: Int,
    val healthStatus: String,
    val recommendations: List<String>,
    val processingTimeMs: Long,
    val stageSnapshots: List<DipStageSnapshot>,
    val categoryBreakdown: FoodCategoryBreakdown = FoodCategoryBreakdown(
        primaryType = FoodCategoryType.VEGETABLE_FOOD,
        vegFoodPct = 45f,
        withoutVegFoodPct = 40f,
        snacksPct = 5f,
        liquidsPct = 10f,
        detectedItems = listOf("Vegetables", "Main Course"),
        classificationReason = "Default balanced classification",
        healthNotes = "Standard wholesome meal balance"
    )
)
