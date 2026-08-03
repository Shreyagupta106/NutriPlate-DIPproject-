package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MealAnalysisDao {
    @Query("SELECT * FROM meal_analyses ORDER BY timestamp DESC")
    fun getAllAnalyses(): Flow<List<MealAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(entity: MealAnalysisEntity)

    @Query("DELETE FROM meal_analyses WHERE id = :id")
    suspend fun deleteAnalysisById(id: String)

    @Query("DELETE FROM meal_analyses")
    suspend fun deleteAllAnalyses()
}
