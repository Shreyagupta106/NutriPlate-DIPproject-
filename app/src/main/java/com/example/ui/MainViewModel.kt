package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnalysisResult
import com.example.data.FoodCategoryBreakdown
import com.example.data.FoodCategoryType
import com.example.data.FoodContainer
import com.example.data.SampleMealPreset
import com.example.data.firestore.FirestoreMealRecord
import com.example.data.firestore.UserProfile
import com.example.database.AppDatabase
import com.example.database.MealRepository
import com.example.database.firestore.FirestoreRepository
import com.example.dip.ImageProcessor
import com.example.export.PdfReportGenerator
import com.example.gemini.ChatMessage
import com.example.gemini.NutriBotService
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import java.io.File

enum class NavTab {
    WELCOME,
    ANALYSIS,
    RESULTS,
    HISTORY,
    NUTRIBOT
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealRepository
    private val firestoreRepository: FirestoreRepository
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    init {
        val dao = AppDatabase.getInstance(application).mealAnalysisDao()
        repository = MealRepository(dao)
        firestoreRepository = FirestoreRepository.create(application, auth)
    }

    val historyAnalyses = repository.allAnalyses

    private fun authStateFlow(): Flow<com.google.firebase.auth.FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { fbAuth ->
            trySend(fbAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val firestoreMeals: StateFlow<List<FirestoreMealRecord>> = authStateFlow().flatMapLatest { user ->
        if (user != null) {
            firestoreRepository.observeUserMeals(user.uid)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val userProfile: StateFlow<UserProfile?> = authStateFlow().flatMapLatest { user ->
        if (user != null) {
            firestoreRepository.observeUserProfile(user.uid)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _currentTab = MutableStateFlow(NavTab.WELCOME)
    val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

    private val _selectedContainer = MutableStateFlow(FoodContainer.ROUND_PLATE)
    val selectedContainer: StateFlow<FoodContainer> = _selectedContainer.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _processingStatusText = MutableStateFlow("Initializing DIP Engine...")
    val processingStatusText: StateFlow<String> = _processingStatusText.asStateFlow()

    private val _currentAnalysisResult = MutableStateFlow<AnalysisResult?>(null)
    val currentAnalysisResult: StateFlow<AnalysisResult?> = _currentAnalysisResult.asStateFlow()

    private val _generatedPdfFile = MutableStateFlow<File?>(null)
    val generatedPdfFile: StateFlow<File?> = _generatedPdfFile.asStateFlow()

    // Google Search Grounding toggle
    private val _isGoogleSearchEnabled = MutableStateFlow(true)
    val isGoogleSearchEnabled: StateFlow<Boolean> = _isGoogleSearchEnabled.asStateFlow()

    private val _isVerifyingCategory = MutableStateFlow(false)
    val isVerifyingCategory: StateFlow<Boolean> = _isVerifyingCategory.asStateFlow()

    // Custom Food Classification state for on-demand query differentiation
    private val _customClassificationResult = MutableStateFlow<FoodCategoryBreakdown?>(null)
    val customClassificationResult: StateFlow<FoodCategoryBreakdown?> = _customClassificationResult.asStateFlow()

    // NutriBot Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "bot",
                text = "Hello! I am NutriBot, powered by Gemini 3.1 Pro, Gemini 3.5 Flash, and Google Search data.\n\n" +
                        "I can analyze meal portions, explain 10-stage DIP algorithms, and differentiate between:\n" +
                        "• 🥦 **Vegetable Food** (salads, greens, sabzi)\n" +
                        "• 🍗 **Without-Vegetable Food** (meats, plain grains, rice, roti)\n" +
                        "• 🍟 **All Types of Snacks** (samosas, pakoras, fries, chips)\n" +
                        "• 🥤 **Liquids & Beverages** (soups, juices, smoothies, chai, coffee)\n\n" +
                        "Ask me anything or snap a meal to begin!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isBotThinking = MutableStateFlow(false)
    val isBotThinking: StateFlow<Boolean> = _isBotThinking.asStateFlow()

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
    }

    fun selectContainer(container: FoodContainer) {
        _selectedContainer.value = container
    }

    fun toggleGoogleSearch() {
        _isGoogleSearchEnabled.value = !_isGoogleSearchEnabled.value
    }

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _isProcessing.value = true
            _processingStatusText.value = "AI Analyzing & Understanding Meal with Gemini..."

            val aiResult = NutriBotService.analyzePlateWithAI(bitmap, _selectedContainer.value)

            val percentages = mapOf(
                FoodGroup.VEGETABLES to aiResult.vegetablesPct,
                FoodGroup.CARBOHYDRATES to aiResult.carbsPct,
                FoodGroup.PROTEIN to aiResult.proteinPct,
                FoodGroup.FRUITS to aiResult.fruitsPct,
                FoodGroup.EMPTY_AREA to aiResult.emptyPct
            )

            val categoryBreakdown = FoodCategoryBreakdown(
                primaryType = aiResult.primaryCategory,
                vegFoodPct = aiResult.vegFoodPct,
                withoutVegFoodPct = aiResult.withoutVegFoodPct,
                snacksPct = aiResult.snacksPct,
                liquidsPct = aiResult.liquidsPct,
                detectedItems = aiResult.detectedItems,
                classificationReason = aiResult.explanation,
                healthNotes = aiResult.healthStatus
            )

            val result = AnalysisResult(
                container = _selectedContainer.value,
                originalBitmap = bitmap,
                processedBitmap = bitmap,
                overlayBitmap = bitmap,
                percentages = percentages,
                pixelCounts = mapOf(
                    FoodGroup.VEGETABLES to (aiResult.vegetablesPct * 1000).toLong(),
                    FoodGroup.CARBOHYDRATES to (aiResult.carbsPct * 1000).toLong(),
                    FoodGroup.PROTEIN to (aiResult.proteinPct * 1000).toLong(),
                    FoodGroup.FRUITS to (aiResult.fruitsPct * 1000).toLong(),
                    FoodGroup.EMPTY_AREA to (aiResult.emptyPct * 1000).toLong()
                ),
                totalFoodPixels = 100000L,
                healthyPlateScore = aiResult.healthyPlateScore,
                healthStatus = aiResult.healthStatus,
                recommendations = aiResult.recommendations,
                processingTimeMs = 420L,
                stageSnapshots = emptyList(),
                categoryBreakdown = categoryBreakdown
            )

            _currentAnalysisResult.value = result
            _isProcessing.value = false

            // Save to Room Database
            repository.saveAnalysis(result)

            // Sync to Firebase Firestore cloud database if authenticated
            try {
                if (auth.currentUser != null) {
                    firestoreRepository.saveMealRecord(result)
                }
            } catch (e: Exception) {
                Log.w("MainViewModel", "Firestore sync deferred: ${e.message}")
            }

            // Auto-navigate to Results Dashboard
            _currentTab.value = NavTab.RESULTS
        }
    }

    fun deleteFirestoreMeal(id: String) {
        viewModelScope.launch {
            try {
                firestoreRepository.deleteMealRecord(id)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Failed to delete meal from Firestore", e)
            }
        }
    }

    fun processSamplePreset(preset: SampleMealPreset) {
        _selectedContainer.value = preset.container
        val bmp = preset.generateBitmap()
        processBitmap(bmp)
    }

    fun processUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                if (bitmap != null) {
                    processBitmap(bitmap)
                }
            } catch (e: Exception) {
                _isProcessing.value = false
            }
        }
    }

    fun exportPdfReport() {
        val result = _currentAnalysisResult.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val file = PdfReportGenerator.generatePdfReport(getApplication(), result)
            _generatedPdfFile.value = file
        }
    }

    /**
     * Differentiates and verifies category using Gemini with Google Search Grounding.
     */
    fun verifyCategoryWithGoogleSearch() {
        val currentResult = _currentAnalysisResult.value ?: return
        viewModelScope.launch {
            _isVerifyingCategory.value = true
            val query = "${currentResult.container.displayName} meal with ${currentResult.categoryBreakdown.primaryType.displayName}"
            val groundedBreakdown = NutriBotService.differentiateFoodWithGoogleSearch(
                queryOrFoodName = query,
                bitmap = currentResult.originalBitmap
            )
            _currentAnalysisResult.value = currentResult.copy(
                categoryBreakdown = groundedBreakdown
            )
            _isVerifyingCategory.value = false
        }
    }

    /**
     * Rapid classification for any specific food item or dish name.
     */
    fun classifyFoodItem(foodName: String) {
        if (foodName.isBlank()) return
        viewModelScope.launch {
            _isVerifyingCategory.value = true
            val breakdown = NutriBotService.differentiateFoodWithGoogleSearch(foodName)
            _customClassificationResult.value = breakdown
            _isVerifyingCategory.value = false
        }
    }

    fun analyzeCurrentImageWithGemini(customPrompt: String? = null) {
        val currentResult = _currentAnalysisResult.value ?: return
        viewModelScope.launch {
            _isBotThinking.value = true
            val promptText = customPrompt ?: (
                "Deep analysis: Identify all food items, differentiate between Vegetable Food, Without-Vegetable Food, Snacks, and Liquids/Beverages, " +
                "and verify nutritional values with Google Search data."
            )
            val userMsg = ChatMessage(sender = "user", text = "📸 [Gemini 3.1 Pro Vision + Google Search]: $promptText")
            val currentList = _chatMessages.value.toMutableList()
            currentList.add(userMsg)
            _chatMessages.value = currentList

            val botReply = NutriBotService.analyzeImageWithGemini(
                bitmap = currentResult.originalBitmap,
                customPrompt = promptText,
                useGoogleSearch = _isGoogleSearchEnabled.value
            )
            _isBotThinking.value = false

            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(
                ChatMessage(
                    sender = "bot",
                    text = "✨ Gemini 3.1 Pro Vision Result:\n\n${botReply.text}",
                    isGoogleSearchGrounded = botReply.isGoogleSearchGrounded,
                    googleSearchQueries = botReply.searchQueries,
                    googleSearchSources = botReply.searchSources
                )
            )
            _chatMessages.value = updatedList
            _currentTab.value = NavTab.NUTRIBOT
        }
    }

    fun analyzeImageUriWithGemini(uri: Uri, customPrompt: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                if (bitmap != null) {
                    _isBotThinking.value = true
                    val promptText = customPrompt ?: (
                        "Analyze this food image. Differentiate between Vegetable Food, Without-Vegetable Food, Snacks, and Liquids/Beverages with Google Search verification."
                    )
                    val userMsg = ChatMessage(sender = "user", text = "📷 [Uploaded Image Analysis]: $promptText")
                    withContext(Dispatchers.Main) {
                        val currentList = _chatMessages.value.toMutableList()
                        currentList.add(userMsg)
                        _chatMessages.value = currentList
                    }

                    val botReply = NutriBotService.analyzeImageWithGemini(
                        bitmap = bitmap,
                        customPrompt = promptText,
                        useGoogleSearch = _isGoogleSearchEnabled.value
                    )
                    withContext(Dispatchers.Main) {
                        _isBotThinking.value = false
                        val updatedList = _chatMessages.value.toMutableList()
                        updatedList.add(
                            ChatMessage(
                                sender = "bot",
                                text = "✨ Gemini 3.1 Pro Vision Result:\n\n${botReply.text}",
                                isGoogleSearchGrounded = botReply.isGoogleSearchGrounded,
                                googleSearchQueries = botReply.searchQueries,
                                googleSearchSources = botReply.searchSources
                            )
                        )
                        _chatMessages.value = updatedList
                        _currentTab.value = NavTab.NUTRIBOT
                    }
                }
            } catch (e: Exception) {
                _isBotThinking.value = false
            }
        }
    }

    fun sendChatMessage(text: String, useThinkingMode: Boolean = false) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(sender = "user", text = text)
        val currentList = _chatMessages.value.toMutableList()
        currentList.add(userMsg)
        _chatMessages.value = currentList

        viewModelScope.launch {
            _isBotThinking.value = true
            val botReply = NutriBotService.sendMessage(
                conversationHistory = currentList,
                userMessage = text,
                latestAnalysis = _currentAnalysisResult.value,
                useThinkingMode = useThinkingMode,
                useGoogleSearch = _isGoogleSearchEnabled.value
            )
            _isBotThinking.value = false

            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(
                ChatMessage(
                    sender = "bot",
                    text = botReply.text,
                    isGoogleSearchGrounded = botReply.isGoogleSearchGrounded,
                    googleSearchQueries = botReply.searchQueries,
                    googleSearchSources = botReply.searchSources
                )
            )
            _chatMessages.value = updatedList
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
