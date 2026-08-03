package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnalysisResult
import com.example.data.FoodContainer
import com.example.data.SampleMealPreset
import com.example.database.AppDatabase
import com.example.database.MealRepository
import com.example.dip.ImageProcessor
import com.example.export.PdfReportGenerator
import com.example.gemini.ChatMessage
import com.example.gemini.NutriBotService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    init {
        val dao = AppDatabase.getInstance(application).mealAnalysisDao()
        repository = MealRepository(dao)
    }

    val historyAnalyses = repository.allAnalyses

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

    // NutriBot Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "bot",
                text = "Hello! I am NutriBot, your AI Nutritionist and DIP Specialist. How can I help you analyze your meal portions or explain the DIP algorithms today?"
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

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _isProcessing.value = true
            _processingStatusText.value = "Executing 10-Stage Classical DIP Pipeline..."

            val result = withContext(Dispatchers.Default) {
                ImageProcessor.processFoodImage(bitmap, _selectedContainer.value)
            }

            _currentAnalysisResult.value = result
            _isProcessing.value = false

            // Save to Room Database
            repository.saveAnalysis(result)

            // Auto-navigate to Results Dashboard
            _currentTab.value = NavTab.RESULTS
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

    fun analyzeCurrentImageWithGemini(customPrompt: String? = null) {
        val currentResult = _currentAnalysisResult.value ?: return
        viewModelScope.launch {
            _isBotThinking.value = true
            val promptText = customPrompt ?: "Identify all food dishes on this plate, estimate calories and macro breakdown, and give personalized health feedback."
            val userMsg = ChatMessage(sender = "user", text = "📸 [Gemini 3.1 Pro Vision Request]: $promptText")
            val currentList = _chatMessages.value.toMutableList()
            currentList.add(userMsg)
            _chatMessages.value = currentList

            val aiResponse = NutriBotService.analyzeImageWithGemini(currentResult.originalBitmap, promptText)
            _isBotThinking.value = false

            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(ChatMessage(sender = "bot", text = "✨ Gemini 3.1 Pro Analysis:\n\n$aiResponse"))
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
                    val promptText = customPrompt ?: "Analyze this food image using Gemini 3.1 Pro. Identify the items and estimate portion balance."
                    val userMsg = ChatMessage(sender = "user", text = "📷 [Uploaded Image Analysis Request]: $promptText")
                    withContext(Dispatchers.Main) {
                        val currentList = _chatMessages.value.toMutableList()
                        currentList.add(userMsg)
                        _chatMessages.value = currentList
                    }

                    val aiResponse = NutriBotService.analyzeImageWithGemini(bitmap, promptText)
                    withContext(Dispatchers.Main) {
                        _isBotThinking.value = false
                        val updatedList = _chatMessages.value.toMutableList()
                        updatedList.add(ChatMessage(sender = "bot", text = "✨ Gemini 3.1 Pro Vision Result:\n\n$aiResponse"))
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
            val botReplyText = NutriBotService.sendMessage(
                conversationHistory = currentList,
                userMessage = text,
                latestAnalysis = _currentAnalysisResult.value,
                useThinkingMode = useThinkingMode
            )
            _isBotThinking.value = false

            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(ChatMessage(sender = "bot", text = botReplyText))
            _chatMessages.value = updatedList
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
