package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import com.example.auth.AuthViewModel
import com.example.ui.MainViewModel
import com.example.ui.NavTab
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NutriBotScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BentoOnPurpleContainer
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.NutriCitrusOrange
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriPlateTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriPlateTheme {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.uiState.collectAsState()
                val currentUser by authViewModel.currentUserFlow.collectAsState(initial = FirebaseAuth.getInstance().currentUser)

                if (currentUser == null) {
                    SignInScreen(
                        authViewModel = authViewModel,
                        authState = authState
                    )
                } else {
                    NutriPlateMainApp(
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun NutriPlateMainApp(
    viewModel: MainViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val selectedContainer by viewModel.selectedContainer.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val processingStatusText by viewModel.processingStatusText.collectAsState()
    val currentAnalysisResult by viewModel.currentAnalysisResult.collectAsState()
    val historyAnalyses by viewModel.historyAnalyses.collectAsState(initial = emptyList())
    val firestoreMeals by viewModel.firestoreMeals.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isBotThinking by viewModel.isBotThinking.collectAsState()
    val generatedPdfFile by viewModel.generatedPdfFile.collectAsState()
    val isGoogleSearchEnabled by viewModel.isGoogleSearchEnabled.collectAsState()
    val isVerifyingCategory by viewModel.isVerifyingCategory.collectAsState()
    val customClassificationResult by viewModel.customClassificationResult.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = Color(0xFFFBFDF8),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🥗 NutriPlate",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1B5E20)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = "☁️ Firestore Online",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // User Profile / Sign Out Pill
                    val user = FirebaseAuth.getInstance().currentUser
                    val displayName = user?.displayName?.split(" ")?.firstOrNull()
                        ?: userProfile?.displayName?.split(" ")?.firstOrNull()
                        ?: user?.email?.split("@")?.firstOrNull()
                        ?: "Account"

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF1F8E9),
                        border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                        modifier = Modifier
                            .clickable { authViewModel.signOut() }
                            .testTag("sign_out_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = displayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1B5E20)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Sign Out",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentTab != NavTab.ANALYSIS,
                enter = slideInVertically { it } + fadeIn() + scaleIn(),
                exit = slideOutVertically { it } + fadeOut() + scaleOut()
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "fab_pulse")
                val fabScale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.06f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "fabScale"
                )

                Surface(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .clickable { viewModel.selectTab(NavTab.ANALYSIS) }
                        .testTag("floating_camera_scan_fab"),
                    shape = RoundedCornerShape(32.dp),
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f))
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NutriGreenPrimary, NutriCitrusOrange)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Scan Camera",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SNAP PLATE ⚡",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .testTag("bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
            ) {
                NavigationBarItem(
                    selected = currentTab == NavTab.WELCOME,
                    onClick = { viewModel.selectTab(NavTab.WELCOME) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoOnPurpleContainer,
                        indicatorColor = BentoPurpleContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_welcome")
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.ANALYSIS,
                    onClick = { viewModel.selectTab(NavTab.ANALYSIS) },
                    icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Analyze") },
                    label = { Text("Analyze") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoOnPurpleContainer,
                        indicatorColor = BentoPurpleContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_analysis")
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.RESULTS,
                    onClick = { viewModel.selectTab(NavTab.RESULTS) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Results") },
                    label = { Text("Results") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoOnPurpleContainer,
                        indicatorColor = BentoPurpleContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_results")
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.HISTORY,
                    onClick = { viewModel.selectTab(NavTab.HISTORY) },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoOnPurpleContainer,
                        indicatorColor = BentoPurpleContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_history")
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.NUTRIBOT,
                    onClick = { viewModel.selectTab(NavTab.NUTRIBOT) },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "NutriBot") },
                    label = { Text("NutriBot") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoOnPurpleContainer,
                        indicatorColor = BentoPurpleContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_nutribot")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    (slideInVertically { height -> height / 12 } + fadeIn(tween(250))) togetherWith
                    (slideOutVertically { height -> -height / 12 } + fadeOut(tween(200)))
                },
                label = "tab_transition"
            ) { targetTab ->
                when (targetTab) {
                    NavTab.WELCOME -> WelcomeScreen(
                        recentAnalyses = historyAnalyses,
                        onStartAnalysisClicked = { viewModel.selectTab(NavTab.ANALYSIS) },
                        onViewHistoryClicked = { viewModel.selectTab(NavTab.HISTORY) },
                        onSelectRecentScan = { entity ->
                            viewModel.selectTab(NavTab.RESULTS)
                        }
                    )

                    NavTab.ANALYSIS -> AnalysisScreen(
                        selectedContainer = selectedContainer,
                        onContainerSelected = { viewModel.selectContainer(it) },
                        onImageSelected = { viewModel.processUri(it) },
                        onPresetSelected = { viewModel.processSamplePreset(it) },
                        onClassifyFoodItem = { viewModel.classifyFoodItem(it) },
                        customClassificationResult = customClassificationResult,
                        isVerifyingCategory = isVerifyingCategory,
                        isProcessing = isProcessing,
                        processingStatusText = processingStatusText
                    )

                    NavTab.RESULTS -> ResultsScreen(
                        result = currentAnalysisResult,
                        onExportPdfClicked = { viewModel.exportPdfReport() },
                        onAskNutriBotClicked = { viewModel.selectTab(NavTab.NUTRIBOT) },
                        onAnalyzeWithGeminiClicked = { viewModel.analyzeCurrentImageWithGemini() },
                        onVerifyWithGoogleSearchClicked = { viewModel.verifyCategoryWithGoogleSearch() },
                        isVerifyingCategory = isVerifyingCategory,
                        generatedPdfFile = generatedPdfFile
                    )

                    NavTab.HISTORY -> HistoryScreen(
                        analyses = historyAnalyses,
                        firestoreMeals = firestoreMeals,
                        onDeleteFirestoreMeal = { viewModel.deleteFirestoreMeal(it) },
                        onSelectHistoryItem = { entity ->
                            // Switch to Results when selecting a historical record
                            viewModel.selectTab(NavTab.RESULTS)
                        },
                        onClearHistoryClicked = { viewModel.clearHistory() }
                    )

                    NavTab.NUTRIBOT -> NutriBotScreen(
                        messages = chatMessages,
                        isThinking = isBotThinking,
                        isGoogleSearchEnabled = isGoogleSearchEnabled,
                        onToggleGoogleSearch = { viewModel.toggleGoogleSearch() },
                        onSendMessage = { text, thinking ->
                            viewModel.sendChatMessage(text, thinking)
                        },
                        onUploadImageForGeminiAnalysis = { uri ->
                            viewModel.analyzeImageUriWithGemini(uri)
                        }
                    )
                }
            }
        }
    }
}

