package com.example.database

import com.example.data.AnalysisResult
import com.example.data.FoodGroup
import kotlinx.coroutines.flow.Flow

class MealRepository(private val dao: MealAnalysisDao) {
    val allAnalyses: Flow<List<MealAnalysisEntity>> = dao.getAllAnalyses()

    suspend fun saveAnalysis(result: AnalysisResult) {
        val jsonRecs = result.recommendations.joinToString("|||")
        val entity = MealAnalysisEntity(
            id = result.id,
            timestamp = result.timestamp,
            containerId = result.container.id,
            vegPct = result.percentages[FoodGroup.VEGETABLES] ?: 0f,
            carbPct = result.percentages[FoodGroup.CARBOHYDRATES] ?: 0f,
            protPct = result.percentages[FoodGroup.PROTEIN] ?: 0f,
            fruitPct = result.percentages[FoodGroup.FRUITS] ?: 0f,
            emptyPct = result.percentages[FoodGroup.EMPTY_AREA] ?: 0f,
            healthyPlateScore = result.healthyPlateScore,
            healthStatus = result.healthStatus,
            recommendationsJson = jsonRecs,
            processingTimeMs = result.processingTimeMs
        )
        dao.insertAnalysis(entity)
    }

    suspend fun deleteAnalysis(id: String) {
        dao.deleteAnalysisById(id)
    }

    suspend fun clearHistory() {
        dao.deleteAllAnalyses()
    }
}
