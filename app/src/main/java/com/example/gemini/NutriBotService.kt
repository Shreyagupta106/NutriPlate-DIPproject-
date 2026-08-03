package com.example.gemini

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.data.AnalysisResult
import com.example.data.FoodGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

data class ChatMessage(
    val sender: String, // "user" or "bot"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

object NutriBotService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Multimodal Image Analysis using Gemini 3.1 Pro Preview (gemini-3.1-pro-preview)
     * Analyzes uploaded meal images for food items, caloric estimation, and portion breakdown.
     */
    suspend fun analyzeImageWithGemini(
        bitmap: Bitmap,
        customPrompt: String? = null
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Local Gemini Vision Preview: Standard image portion estimate completed. (Configure GEMINI_API_KEY in Secrets for live Gemini 3.1 Pro vision model responses)."
        }

        val modelName = "gemini-3.1-pro-preview"
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

        val base64Image = bitmap.toBase64()
        val promptText = customPrompt ?: "Identify all food items in this image. Estimate the portion percentages for Vegetables, Protein, Carbohydrates, and Fruits. Evaluate overall nutritional quality according to health guidelines."

        val partsArray = JSONArray().apply {
            put(JSONObject().put("text", promptText))
            put(JSONObject().apply {
                put("inlineData", JSONObject().apply {
                    put("mimeType", "image/jpeg")
                    put("data", base64Image)
                })
            })
        }

        val contentObj = JSONObject().apply {
            put("role", "user")
            put("parts", partsArray)
        }

        val requestJsonObj = JSONObject().apply {
            put("contents", JSONArray().put(contentObj))
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", "You are NutriBot powered by Gemini 3.1 Pro Vision. Provide precise food recognition, macronutrient estimations, and clinical dietary feedback.")))
            })
        }

        try {
            val requestBody = requestJsonObj.toString().toRequestBody("application/json".toMediaType())
            val httpRequest = Request.Builder().url(url).post(requestBody).build()
            val response = okHttpClient.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext "Gemini Vision Error (${response.code}): Unable to process image via live API."
            }

            val respObj = JSONObject(responseBody)
            val candidates = respObj.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val replyText = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")

            replyText ?: "Gemini 3.1 Pro analyzed the image but returned empty text."
        } catch (e: Exception) {
            "Error calling Gemini Vision API: ${e.message}"
        }
    }

    suspend fun sendMessage(
        conversationHistory: List<ChatMessage>,
        userMessage: String,
        latestAnalysis: AnalysisResult? = null,
        useThinkingMode: Boolean = false,
        isFastTask: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "NutriBot is running in local offline response mode. (Configure your GEMINI_API_KEY in the Secrets panel for live AI responses!).\n\n" +
                    getOfflineHelpResponse(userMessage, latestAnalysis)
        }

        // Model Selection: gemini-3.1-pro-preview for complex tasks, gemini-3.5-flash for general, gemini-3.1-flash-lite-preview for fast tasks
        val modelName = when {
            useThinkingMode -> "gemini-3.1-pro-preview"
            isFastTask -> "gemini-3.1-flash-lite-preview"
            else -> "gemini-3.5-flash"
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

        val contentsArray = JSONArray()

        // Inject latest analysis context if present
        if (latestAnalysis != null) {
            val contextText = "Context: The user recently analyzed a meal in a ${latestAnalysis.container.displayName}. " +
                    "Portion Breakdown: Vegetables: ${latestAnalysis.percentages[FoodGroup.VEGETABLES]}%, " +
                    "Carbohydrates: ${latestAnalysis.percentages[FoodGroup.CARBOHYDRATES]}%, " +
                    "Protein: ${latestAnalysis.percentages[FoodGroup.PROTEIN]}%, " +
                    "Fruits: ${latestAnalysis.percentages[FoodGroup.FRUITS]}%, " +
                    "Empty Area: ${latestAnalysis.percentages[FoodGroup.EMPTY_AREA]}%. " +
                    "Healthy Plate Score: ${latestAnalysis.healthyPlateScore}/100 (${latestAnalysis.healthStatus})."

            val ctxUser = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", contextText)))
            }
            val ctxModel = JSONObject().apply {
                put("role", "model")
                put("parts", JSONArray().put(JSONObject().put("text", "Understood. I have loaded your latest meal analysis into my context.")))
            }
            contentsArray.put(ctxUser)
            contentsArray.put(ctxModel)
        }

        // Add history turns
        conversationHistory.takeLast(10).forEach { msg ->
            val role = if (msg.sender == "user") "user" else "model"
            val turnObj = JSONObject().apply {
                put("role", role)
                put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
            }
            contentsArray.put(turnObj)
        }

        // Add current prompt
        val currentObj = JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
        }
        contentsArray.put(currentObj)

        val systemInstructionObj = JSONObject().apply {
            put("role", "system")
            put("parts", JSONArray().put(JSONObject().put("text",
                "You are NutriBot, an expert Clinical Dietitian and Digital Image Processing Specialist for the NutriPlate Analyzer app. " +
                        "Your purpose is to help users understand their analyzed meal portion breakdown, " +
                        "explain classical DIP algorithms (Gaussian Blur, CLAHE, HSV Segmentation, Otsu Thresholding, Morphology), " +
                        "and provide healthy dietary advice based on WHO & ICMR guidelines."
            )))
        }

        val requestJsonObj = JSONObject().apply {
            put("contents", contentsArray)
            put("systemInstruction", systemInstructionObj)
            if (useThinkingMode) {
                put("generationConfig", JSONObject().put("thinkingConfig", JSONObject().put("thinkingLevel", "high")))
            }
        }

        try {
            val requestBody = requestJsonObj.toString().toRequestBody("application/json".toMediaType())

            val httpRequest = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext "NutriBot Assistant: Response status ${response.code}.\n\n" +
                        getOfflineHelpResponse(userMessage, latestAnalysis)
            }

            val respObj = JSONObject(responseBody)
            val candidates = respObj.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val contentObj = firstCandidate?.optJSONObject("content")
            val partsArr = contentObj?.optJSONArray("parts")
            val replyText = partsArr?.optJSONObject(0)?.optString("text")

            replyText ?: getOfflineHelpResponse(userMessage, latestAnalysis)
        } catch (e: Exception) {
            getOfflineHelpResponse(userMessage, latestAnalysis)
        }
    }

    private fun getOfflineHelpResponse(msg: String, analysis: AnalysisResult?): String {
        val lower = msg.lowercase()
        return when {
            lower.contains("score") || lower.contains("healthy") -> {
                if (analysis != null) {
                    "Your meal scored ${analysis.healthyPlateScore}/100 (${analysis.healthStatus}). To improve your score, aim for 40-50% Vegetables, 20-30% Protein, and 20-30% Carbohydrates!"
                } else {
                    "The Healthy Plate Score evaluates meals on a 0-100 scale based on WHO portion targets: Vegetables (40-50%), Protein (20-30%), Carbohydrates (20-30%), and Fruits (10-20%)."
                }
            }
            lower.contains("dip") || lower.contains("algorithm") || lower.contains("clahe") || lower.contains("hsv") -> {
                "NutriPlate uses classical DIP combined with Gemini 3.1 Pro Vision! The DIP pipeline executes: 1) Gaussian/Median Filtering, 2) CLAHE Contrast Normalization, 3) RGB-to-HSV Color Space Conversion, 4) Otsu Thresholding, 5) Morphological Opening/Closing, 6) Connected Component Analysis, and 7) 2D Pixel Counting."
            }
            else -> {
                "NutriBot Advice: For optimal health, fill half your plate with colorful vegetables and salads, one quarter with lean protein (dal, paneer, sprouts), and one quarter with whole grain carbs."
            }
        }
    }
}

