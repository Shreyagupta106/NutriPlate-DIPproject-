package com.example.database.firestore

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.AnalysisResult
import com.example.data.FoodGroup
import com.example.data.firestore.FirestoreMealRecord
import com.example.data.firestore.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        private const val TAG = "FirestoreRepository"

        fun create(context: Context, auth: FirebaseAuth = FirebaseAuth.getInstance()): FirestoreRepository {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            return FirestoreRepository(db, auth)
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid ?: throw IllegalStateException("User must be authenticated to perform Firestore operations")
    }

    fun observeUserMeals(userId: String): Flow<List<FirestoreMealRecord>> {
        return db.collection("users")
            .document(userId)
            .collection("meals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(
                            FirestoreMealRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error deserializing meal doc ${doc.id}", e)
                        null
                    }
                }
            }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        return db.collection("users")
            .document(userId)
            .snapshots()
            .map { doc ->
                if (doc.exists()) {
                    doc.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
    }

    suspend fun syncOrCreateUserProfile(user: FirebaseUser) = withContext(Dispatchers.IO) {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        val snapshot = userRef.get().await()

        if (!snapshot.exists()) {
            val initialProfile = mapOf<String, Any>(
                "userId" to uid,
                "displayName" to (user.displayName ?: "NutriPlate User"),
                "email" to (user.email ?: ""),
                "mealsAnalyzed" to 0L,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            userRef.set(initialProfile).await()
            Log.d(TAG, "Created user profile in Firestore for UID: $uid")
        } else {
            // Update displayName or photo if present
            val updates = mutableMapOf<String, Any>(
                "displayName" to (user.displayName ?: "NutriPlate User"),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.photoUrl?.let { updates["photoUrl"] = it.toString() }
            userRef.update(updates).await()
        }
    }

    suspend fun saveMealRecord(result: AnalysisResult): String = withContext(Dispatchers.IO) {
        val uid = requireUserId()
        val mealId = result.id.ifBlank { "meal_${System.currentTimeMillis()}" }

        val cat = result.categoryBreakdown
        val percentages = result.percentages

        val mealPayload = mutableMapOf<String, Any>(
            "id" to mealId,
            "userId" to uid,
            "mealTitle" to (cat.detectedItems.firstOrNull()?.let { "$it Meal" } ?: "NutriPlate Analysis"),
            "containerType" to result.container.id,
            "healthyPlateScore" to result.healthyPlateScore.toLong(),
            "healthStatus" to result.healthStatus,
            "primaryCategory" to cat.primaryType.name,
            "vegFoodPct" to cat.vegFoodPct.toDouble(),
            "withoutVegFoodPct" to cat.withoutVegFoodPct.toDouble(),
            "snacksPct" to cat.snacksPct.toDouble(),
            "liquidsPct" to cat.liquidsPct.toDouble(),
            "vegetablesPct" to (percentages[FoodGroup.VEGETABLES] ?: 0f).toDouble(),
            "grainsPct" to (percentages[FoodGroup.CARBOHYDRATES] ?: 0f).toDouble(),
            "proteinPct" to (percentages[FoodGroup.PROTEIN] ?: 0f).toDouble(),
            "fruitsPct" to (percentages[FoodGroup.FRUITS] ?: 0f).toDouble(),
            "fatsPct" to 0.0,
            "dairyPct" to 0.0,
            "suggestions" to result.recommendations.take(15),
            "detectedItems" to cat.detectedItems.take(30),
            "createdAt" to FieldValue.serverTimestamp()
        )

        val mealRef = db.collection("users").document(uid).collection("meals").document(mealId)
        mealRef.set(mealPayload).await()

        // Increment mealsAnalyzed on profile
        val userRef = db.collection("users").document(uid)
        userRef.update(
            mapOf(
                "mealsAnalyzed" to FieldValue.increment(1),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        Log.d(TAG, "Successfully saved meal $mealId to Firestore for user $uid")
        mealId
    }

    suspend fun deleteMealRecord(mealId: String) = withContext(Dispatchers.IO) {
        val uid = requireUserId()
        db.collection("users").document(uid).collection("meals").document(mealId).delete().await()
        Log.d(TAG, "Successfully deleted meal $mealId from Firestore for user $uid")
    }
}
