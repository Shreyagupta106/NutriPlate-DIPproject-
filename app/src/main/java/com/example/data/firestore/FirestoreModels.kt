package com.example.data.firestore

import com.google.firebase.Timestamp

data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val mealsAnalyzed: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class FirestoreMealRecord(
    val id: String = "",
    val userId: String = "",
    val mealTitle: String = "",
    val containerType: String = "",
    val healthyPlateScore: Long = 0L,
    val healthStatus: String = "",
    val primaryCategory: String = "",
    val vegFoodPct: Double = 0.0,
    val withoutVegFoodPct: Double = 0.0,
    val snacksPct: Double = 0.0,
    val liquidsPct: Double = 0.0,
    val vegetablesPct: Double = 0.0,
    val grainsPct: Double = 0.0,
    val proteinPct: Double = 0.0,
    val fruitsPct: Double = 0.0,
    val fatsPct: Double = 0.0,
    val dairyPct: Double = 0.0,
    val suggestions: List<String> = emptyList(),
    val detectedItems: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
