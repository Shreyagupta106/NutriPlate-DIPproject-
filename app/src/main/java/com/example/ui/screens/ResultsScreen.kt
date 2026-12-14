package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnalysisResult
import com.example.data.FoodCategoryBreakdown
import com.example.data.FoodCategoryType
import com.example.data.FoodGroup
import com.example.data.GoogleSearchSource
import com.example.ui.components.DipStageViewer
import com.example.ui.components.FoodGroupBarChart
import com.example.ui.components.FoodPieChart
import com.example.ui.components.GlassCard
import com.example.ui.components.HealthyScoreGauge
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBorderColor
import com.example.ui.theme.BentoDarkCard
import com.example.ui.theme.BentoLightPurpleContainer
import com.example.ui.theme.BentoOnBlueContainer
import com.example.ui.theme.BentoOnDarkCard
import com.example.ui.theme.BentoOnPurpleContainer
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.ColorCarbs
import com.example.ui.theme.ColorEmpty
import com.example.ui.theme.ColorFruits
import com.example.ui.theme.ColorProtein
import com.example.ui.theme.ColorVegetables
import com.example.ui.theme.NutriCitrusOrange
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.SoftWhiteBg
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultsScreen(
    result: AnalysisResult?,
    onExportPdfClicked: () -> Unit,
    onAskNutriBotClicked: () -> Unit,
    onAnalyzeWithGeminiClicked: () -> Unit,
    onVerifyWithGoogleSearchClicked: () -> Unit = {},
    isVerifyingCategory: Boolean = false,
    generatedPdfFile: File?,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    if (result == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SoftWhiteBg),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer),
                modifier = Modifier.padding(32.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No Analysis",
                        tint = BentoOnPurpleContainer,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Plate Analyzed Yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoOnPurpleContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Go to the Analysis tab or choose a sample preset from the Welcome tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoOnPurpleContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhiteBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("results_screen")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GEMINI AI ANALYSIS REPORT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = BentoPurplePrimary
                )
                Text(
                    text = "Meal Evaluation",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1C1B1F)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(BentoPurpleContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = result.container.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BentoOnPurpleContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bento Grid Top Row: Score & Processed Image
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Healthy Score Bento Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(210.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer),
                border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HealthyScoreGauge(
                        score = result.healthyPlateScore,
                        statusText = result.healthStatus,
                        modifier = Modifier.size(130.dp)
                    )
                }
            }

            // Segmented Overlay Image Bento Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(210.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoDarkCard)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = result.overlayBitmap.asImageBitmap(),
                        contentDescription = "Segmented Result",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "AI Visual Analysis",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // =========================================================================
        // CATEGORY DIFFERENTIATION HUB (Veg vs No-Veg vs Snacks vs Liquids & Beverages)
        // =========================================================================
        CategoryDifferentiationCard(
            categoryBreakdown = result.categoryBreakdown,
            isVerifying = isVerifyingCategory,
            onVerifyClicked = onVerifyWithGoogleSearchClicked
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Food Group Percentage Bento Grid Cards (5 Categories)
        Text(
            text = "Food Portion Percentages (DIP Pixel Count)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF1C1B1F)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FoodGroupStatTile(
                modifier = Modifier.weight(1f),
                title = "Veggie",
                percent = result.percentages[FoodGroup.VEGETABLES] ?: 0f,
                color = ColorVegetables
            )
            FoodGroupStatTile(
                modifier = Modifier.weight(1f),
                title = "Protein",
                percent = result.percentages[FoodGroup.PROTEIN] ?: 0f,
                color = ColorProtein
            )
            FoodGroupStatTile(
                modifier = Modifier.weight(1f),
                title = "Carbs",
                percent = result.percentages[FoodGroup.CARBOHYDRATES] ?: 0f,
                color = ColorCarbs
            )
            FoodGroupStatTile(
                modifier = Modifier.weight(1f),
                title = "Fruits",
                percent = result.percentages[FoodGroup.FRUITS] ?: 0f,
                color = ColorFruits
            )
            FoodGroupStatTile(
                modifier = Modifier.weight(1f),
                title = "Empty",
                percent = result.percentages[FoodGroup.EMPTY_AREA] ?: 0f,
                color = ColorEmpty
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bento Grid Charts Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pie Chart Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(220.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoLightPurpleContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Distribution Pie",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoOnPurpleContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FoodPieChart(
                        percentages = result.percentages,
                        modifier = Modifier.size(150.dp)
                    )
                }
            }

            // Bar Chart Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(220.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoBlueContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Target vs Actual",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoOnPurpleContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FoodGroupBarChart(
                        percentages = result.percentages,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI NutriBot Feedback Bento Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoLightPurpleContainer),
            border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "NutriBot Advice",
                            tint = BentoPurplePrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NutriBot AI & Google Search",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnPurpleContainer
                        )
                    }

                    OutlinedButton(
                        onClick = onAskNutriBotClicked,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("ask_nutribot_button")
                    ) {
                        Text(text = "Chat with Bot", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (result.healthyPlateScore >= 80) {
                        "Excellent plate balance! Your meal aligns well with WHO recommended dietary ratios for vegetable food and lean protein sources."
                    } else if (result.healthyPlateScore >= 50) {
                        "Moderate balance. Consider adding more green vegetable food to replace high-carb or snack portions for better metabolic response."
                    } else {
                        "High carbohydrate or low vegetable ratio detected. Try increasing vegetable portion to half of your plate."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoOnPurpleContainer.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onAnalyzeWithGeminiClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_31_pro_vision_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Gemini Vision",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "✨ Gemini 3.1 Pro Deep Vision Analysis",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 10-Stage Visual Inspector Component
        DipStageViewer(
            snapshots = result.stageSnapshots,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Export PDF Action Button
        Button(
            onClick = onExportPdfClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("export_pdf_button"),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
        ) {
            Icon(imageVector = Icons.Default.Download, contentDescription = "PDF")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (generatedPdfFile != null) "PDF Exported Successfully!" else "Export PDF Minor Project Report",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryDifferentiationCard(
    categoryBreakdown: FoodCategoryBreakdown,
    isVerifying: Boolean,
    onVerifyClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_differentiation_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(categoryBreakdown.primaryType.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = categoryBreakdown.primaryType.iconEmoji,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CATEGORY DIFFERENTIATION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = categoryBreakdown.primaryType.color
                        )
                        Text(
                            text = "Food Type & Phase Split",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1C1B1F)
                        )
                    }
                }

                // Primary Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(categoryBreakdown.primaryType.color.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = categoryBreakdown.primaryType.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = categoryBreakdown.primaryType.color
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4-Pillars Comparison Grid (Veg vs Without Veg vs Snacks vs Liquids)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategorySplitTile(
                    modifier = Modifier.weight(1f),
                    emoji = "🥦",
                    title = "Veggie Food",
                    percent = categoryBreakdown.vegFoodPct,
                    color = FoodCategoryType.VEGETABLE_FOOD.color,
                    isPrimary = categoryBreakdown.primaryType == FoodCategoryType.VEGETABLE_FOOD
                )
                CategorySplitTile(
                    modifier = Modifier.weight(1f),
                    emoji = "🍗",
                    title = "No-Veg",
                    percent = categoryBreakdown.withoutVegFoodPct,
                    color = FoodCategoryType.WITHOUT_VEGETABLE_FOOD.color,
                    isPrimary = categoryBreakdown.primaryType == FoodCategoryType.WITHOUT_VEGETABLE_FOOD
                )
                CategorySplitTile(
                    modifier = Modifier.weight(1f),
                    emoji = "🍟",
                    title = "Snacks",
                    percent = categoryBreakdown.snacksPct,
                    color = FoodCategoryType.ALL_TYPES_SNACKS.color,
                    isPrimary = categoryBreakdown.primaryType == FoodCategoryType.ALL_TYPES_SNACKS
                )
                CategorySplitTile(
                    modifier = Modifier.weight(1f),
                    emoji = "🥤",
                    title = "Liquids",
                    percent = categoryBreakdown.liquidsPct,
                    color = FoodCategoryType.LIQUIDS_BEVERAGES.color,
                    isPrimary = categoryBreakdown.primaryType == FoodCategoryType.LIQUIDS_BEVERAGES
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rationale explanation box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftWhiteBg)
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "Classification Rationale:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = categoryBreakdown.classificationReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF334155),
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "💡 Health Guidance: ${categoryBreakdown.healthNotes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF0F766E),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Google Search Grounding Verification Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BentoBlueContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Google Search Data",
                                tint = BentoOnBlueContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Google Search Data Grounding",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BentoOnBlueContainer
                            )
                        }

                        Button(
                            onClick = onVerifyClicked,
                            enabled = !isVerifying,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                            modifier = Modifier.testTag("verify_google_search_button")
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Searching...", fontSize = 11.sp, color = Color.White)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Verify with Google", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }

                    if (categoryBreakdown.googleSearchQueries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Web Search Queries:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnBlueContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoryBreakdown.googleSearchQueries.forEach { query ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.8f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "🔍 $query",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color(0xFF1E293B)
                                    )
                                }
                            }
                        }
                    }

                    if (categoryBreakdown.googleSearchSources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Verified Grounding Sources:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnBlueContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            categoryBreakdown.googleSearchSources.take(3).forEach { source ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.7f))
                                        .clickable {
                                            try {
                                                uriHandler.openUri(source.url)
                                            } catch (e: Exception) {
                                                // Ignore invalid uri
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = "Source",
                                        tint = BentoPurplePrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = source.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = Color(0xFF0369A1),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySplitTile(
    emoji: String,
    title: String,
    percent: Float,
    color: Color,
    isPrimary: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(86.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrimary) color.copy(alpha = 0.16f) else SoftWhiteBg
        ),
        border = BorderStroke(
            width = if (isPrimary) 2.dp else 1.dp,
            color = if (isPrimary) color else BentoBorderColor.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 16.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (isPrimary) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (isPrimary) color else Color(0xFF475569),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${percent.toInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = Color(0xFF1C1B1F)
            )
        }
    }
}

@Composable
private fun FoodGroupStatTile(
    title: String,
    percent: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${percent.toInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF1C1B1F)
            )
        }
    }
}
