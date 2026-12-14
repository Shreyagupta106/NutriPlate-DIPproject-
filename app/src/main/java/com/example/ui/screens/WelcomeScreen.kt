package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.database.MealAnalysisEntity
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBorderColor
import com.example.ui.theme.BentoDarkCard
import com.example.ui.theme.BentoLightPurpleContainer
import com.example.ui.theme.BentoOnBlueContainer
import com.example.ui.theme.BentoOnDarkCard
import com.example.ui.theme.BentoOnPurpleContainer
import com.example.ui.theme.BentoOnRedContainer
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoRedContainer
import com.example.ui.theme.SoftWhiteBg

data class DisplayScan(
    val title: String,
    val containerName: String,
    val calories: Int,
    val healthyScore: Int,
    val vegPct: Int,
    val protPct: Int,
    val carbPct: Int,
    val isSample: Boolean = false,
    val entity: MealAnalysisEntity? = null
)

@Composable
fun WelcomeScreen(
    recentAnalyses: List<MealAnalysisEntity> = emptyList(),
    onStartAnalysisClicked: () -> Unit,
    onViewHistoryClicked: (() -> Unit)? = null,
    onSelectRecentScan: ((MealAnalysisEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhiteBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("welcome_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Gen Z Sleek Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoPurpleContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Tag",
                            tint = BentoPurplePrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AURA & MACRO CHECK ⚡",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = BentoOnPurpleContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "How much nutrition in your plate?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = Color(0xFF666666)
                )

                Text(
                    text = "NutriPlate",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp
                    ),
                    color = BentoPurplePrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BentoPurplePrimary, BentoPurpleContainer)
                        )
                    )
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon_logo_1785757827248),
                    contentDescription = "NutriPlate Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Bento Banner Card (Snap & Flex)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoDarkCard),
            border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1785754427716),
                    contentDescription = "Hero Meal",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    BentoDarkCard.copy(alpha = 0.9f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoPurplePrimary)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "🔥 Gym Bro Approved",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "⚡ Zero Cap DIP",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Scan • Snap • Flex 📸",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Text(
                        text = "Instant computer vision macro split & portion area check.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Food Category Differentiation Feature Strip
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onStartAnalysisClicked() }
                .testTag("welcome_category_strip"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer.copy(alpha = 0.6f)),
            border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🥗", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Food Category Differentiator",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnPurpleContainer
                        )
                        Text(
                            text = "🥦 Veggie • 🍗 No-Veg • 🍟 Snacks • 🥤 Liquids & Drinks",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = BentoOnPurpleContainer.copy(alpha = 0.85f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BentoPurplePrimary)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "TRY ⚡",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daily Goal Progress Card with Subtle Pulse Animation
        DailyGoalProgressCard(
            recentAnalyses = recentAnalyses
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Recent Scans Section (Bento Grid Tiles with Calorie Counts)
        RecentScansBentoSection(
            recentAnalyses = recentAnalyses,
            onStartAnalysisClicked = onStartAnalysisClicked,
            onViewHistoryClicked = onViewHistoryClicked,
            onSelectRecentScan = onSelectRecentScan
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Gym Lovers & Health-Conscious Bento Row (2 Grid Cards)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Gym Lovers: Muscle Fuel Target Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoRedContainer),
                border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = "Gym Gains",
                                tint = BentoOnRedContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.5f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "GAINS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BentoOnRedContainer
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Protein Target",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = BentoOnRedContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "25 - 30%+ Area",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnRedContainer
                        )
                    }
                }
            }

            // Health Conscious: Fiber & Micronutrient Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoBlueContainer),
                border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Clean Fuel",
                                tint = BentoOnBlueContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.5f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CLEAN 🌿",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BentoOnBlueContainer
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Veggies & Fiber",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = BentoOnBlueContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "40 - 50% Half Plate",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnBlueContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Pre/Post Workout Fueling Guide Bento Card (Dark Sleek)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoDarkCard)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = "Workout",
                            tint = BentoPurpleContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FITNESS FUEL STRATEGY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = BentoPurpleContainer
                        )
                    }

                    Text(
                        text = "OPTIMAL RATIO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pre-workout badge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "⚡ Pre-Workout",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "30% Carbs for Glycogen Pump",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Post-workout badge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "💪 Post-Workout",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "30%+ Protein for Muscle Repair",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 10-Stage DIP Engine Features Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoLightPurpleContainer),
            border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "100% Classical DIP Pipeline",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoOnPurpleContainer
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(BentoPurpleContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NO AI CAP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BentoOnPurpleContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Pure computer vision mathematics: Gaussian Blur • CLAHE Contrast • HSV Color Segmentation • Otsu Thresholding • Morphological Contours.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoOnPurpleContainer.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // "Check My Meal Aura" CTA Button
        Button(
            onClick = onStartAnalysisClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .testTag("start_analysis_button"),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BentoPurplePrimary,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Scan"
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Check My Plate Nutrition Now",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Start"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun RecentScansBentoSection(
    recentAnalyses: List<MealAnalysisEntity>,
    onStartAnalysisClicked: () -> Unit,
    onViewHistoryClicked: (() -> Unit)?,
    onSelectRecentScan: ((MealAnalysisEntity) -> Unit)?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(BentoPurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Recent Scans",
                        tint = BentoPurplePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Recent Scans 📸",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1C1B1F)
                    )
                    Text(
                        text = "Last 3 plate macro & calorie checks",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Color(0xFF757575)
                    )
                }
            }

            if (onViewHistoryClicked != null) {
                TextButton(
                    onClick = onViewHistoryClicked,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "View All →",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = BentoPurplePrimary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val displayScans = getDisplayScans(recentAnalyses)
            displayScans.forEach { scan ->
                RecentScanBentoTile(
                    scan = scan,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (scan.entity != null && onSelectRecentScan != null) {
                            onSelectRecentScan(scan.entity)
                        } else {
                            onStartAnalysisClicked()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RecentScanBentoTile(
    scan: DisplayScan,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(155.dp)
            .clickable { onClick() }
            .testTag("recent_scan_tile_${scan.title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (scan.healthyScore >= 80) BentoLightPurpleContainer else BentoPurpleContainer.copy(alpha = 0.6f)
        ),
        border = BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            scan.title.contains("Thali", ignoreCase = true) -> "🍲"
                            scan.title.contains("Bento", ignoreCase = true) -> "🍱"
                            scan.title.contains("Bowl", ignoreCase = true) -> "🥗"
                            else -> "🍽️"
                        },
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (scan.healthyScore >= 80) Color(0xFF2E7D32) else Color(0xFFE65100)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${scan.healthyScore}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Column {
                Text(
                    text = scan.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = BentoOnPurpleContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Veg ${scan.vegPct}% • Prot ${scan.protPct}%",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = BentoOnPurpleContainer.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Calorie Count Highlight Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BentoPurplePrimary)
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Calories",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${scan.calories} kcal",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun getDisplayScans(historyList: List<MealAnalysisEntity>): List<DisplayScan> {
    val items = mutableListOf<DisplayScan>()

    historyList.take(3).forEach { entity ->
        val cals = ((entity.vegPct * 1.5f) + (entity.carbPct * 4.5f) + (entity.protPct * 3.8f) + (entity.fruitPct * 2.2f)).toInt().coerceIn(280, 820)
        val name = when (entity.containerId) {
            "round_plate" -> "Round Plate"
            "bento_box" -> "Bento Box"
            "thali_plate" -> "Thali Plate"
            "bowl" -> "Grain Bowl"
            "square_plate" -> "Square Plate"
            "compartment_tray" -> "Tray Meal"
            "oval_platter" -> "Oval Platter"
            else -> entity.containerId.replace("_", " ").uppercase()
        }
        items.add(
            DisplayScan(
                title = name,
                containerName = "Plate Scan",
                calories = cals,
                healthyScore = entity.healthyPlateScore,
                vegPct = entity.vegPct.toInt(),
                protPct = entity.protPct.toInt(),
                carbPct = entity.carbPct.toInt(),
                isSample = false,
                entity = entity
            )
        )
    }

    val samples = listOf(
        DisplayScan(
            title = "Gym Thali",
            containerName = "Thali Plate",
            calories = 540,
            healthyScore = 88,
            vegPct = 45,
            protPct = 30,
            carbPct = 25,
            isSample = true
        ),
        DisplayScan(
            title = "Macro Bowl",
            containerName = "Grain Bowl",
            calories = 420,
            healthyScore = 92,
            vegPct = 50,
            protPct = 25,
            carbPct = 25,
            isSample = true
        ),
        DisplayScan(
            title = "Power Bento",
            containerName = "Bento Box",
            calories = 610,
            healthyScore = 78,
            vegPct = 35,
            protPct = 35,
            carbPct = 30,
            isSample = true
        )
    )

    var sampleIdx = 0
    while (items.size < 3 && sampleIdx < samples.size) {
        items.add(samples[sampleIdx])
        sampleIdx++
    }

    return items
}

@Composable
fun DailyGoalProgressCard(
    recentAnalyses: List<MealAnalysisEntity>,
    modifier: Modifier = Modifier
) {
    var displayUnit by remember { mutableStateOf("g") } // "g", "kcal", "%"

    val targetCalories = 1800
    val targetCarbsG = 225
    val targetProtG = 110
    val targetFatG = 55
    val targetVegPct = 50

    val totalScannedCals = if (recentAnalyses.isNotEmpty()) {
        recentAnalyses.sumOf { entity ->
            ((entity.vegPct * 1.5f) + (entity.carbPct * 4.5f) + (entity.protPct * 3.8f) + (entity.fruitPct * 2.2f)).toInt().coerceIn(280, 820)
        }
    } else {
        1480 // Realistic baseline metric
    }

    val currentCarbsG = if (recentAnalyses.isNotEmpty()) {
        (recentAnalyses.map { (it.carbPct * 2.2f).toInt() }.sum()).coerceIn(120, 240)
    } else 185

    val currentProtG = if (recentAnalyses.isNotEmpty()) {
        (recentAnalyses.map { (it.protPct * 1.8f).toInt() }.sum()).coerceIn(60, 120)
    } else 92

    val currentFatG = if (recentAnalyses.isNotEmpty()) {
        (recentAnalyses.map { (it.emptyPct * 0.8f + 30).toInt() }.sum()).coerceIn(30, 65)
    } else 46

    val currentVegPct = if (recentAnalyses.isNotEmpty()) {
        (recentAnalyses.map { it.vegPct.toInt() }.average()).toInt().coerceIn(20, 60)
    } else 48

    val progress = (totalScannedCals.toFloat() / targetCalories.toFloat()).coerceIn(0.15f, 1.00f)
    val percentageInt = (progress * 100).toInt()
    val isCloseToGoal = progress >= 0.70f

    // Colors for Macronutrient Chart
    val carbColor = Color(0xFFF59E0B)  // Amber Gold
    val protColor = Color(0xFFE11D48)  // Crimson Rose
    val fatColor = Color(0xFF06B6D4)   // Cyan
    val vegColor = Color(0xFF10B981)   // Emerald Green

    // Pulse Animation for Goal Progress
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_animation")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlowAlpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_goal_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = BentoDarkCard),
        border = BorderStroke(
            width = if (isCloseToGoal) 1.5.dp else 1.dp,
            color = if (isCloseToGoal) BentoPurplePrimary.copy(alpha = pulseGlowAlpha) else BentoBorderColor.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row with Title and Pulse Badge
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
                            .background(BentoPurpleContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = "Dashboard Chart",
                            tint = BentoPurplePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Daily Nutrition Dashboard",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Macronutrient Breakdown & Goal Summary",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                // Pulse Badge
                if (isCloseToGoal) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BentoPurplePrimary,
                                        Color(0xFF00C853).copy(alpha = pulseGlowAlpha)
                                    )
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "🔥 $percentageInt% ALMOST THERE!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Visualizer Row: Donut Chart Canvas + Calorie Target Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Donut Chart Canvas
                Box(
                    modifier = Modifier.size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(125.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val carbSweep = (currentCarbsG.toFloat() / targetCarbsG) * 90f
                        val protSweep = (currentProtG.toFloat() / targetProtG) * 80f
                        val fatSweep = (currentFatG.toFloat() / targetFatG) * 70f
                        val vegSweep = (currentVegPct.toFloat() / targetVegPct) * 100f

                        // Background ring
                        drawArc(
                            color = Color.White.copy(alpha = 0.10f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth)
                        )

                        // Segment 1: Veggies
                        drawArc(
                            color = vegColor,
                            startAngle = -90f,
                            sweepAngle = vegSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Segment 2: Carbs
                        drawArc(
                            color = carbColor,
                            startAngle = -90f + vegSweep + 10f,
                            sweepAngle = carbSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Segment 3: Protein
                        drawArc(
                            color = protColor,
                            startAngle = -90f + vegSweep + carbSweep + 20f,
                            sweepAngle = protSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Segment 4: Fats
                        drawArc(
                            color = fatColor,
                            startAngle = -90f + vegSweep + carbSweep + protSweep + 30f,
                            sweepAngle = fatSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Center Donut Display
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$totalScannedCals",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Right Summary Column & Unit Toggle Buttons
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Unit Toggle Row
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("g", "kcal", "%").forEach { unit ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (displayUnit == unit) BentoPurplePrimary else Color.Transparent
                                    )
                                    .clickable { displayUnit = unit }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unit,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (displayUnit == unit) Color.White else Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    // Goal Status Text
                    Text(
                        text = "$percentageInt% of Daily Calorie Target ($targetCalories kcal)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    // Overall Goal Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(BentoPurplePrimary, Color(0xFF00E676))
                                    )
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Macronutrient Intake Progress Items
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MacroIntakeRow(
                    label = "Carbohydrates",
                    currentVal = when (displayUnit) {
                        "kcal" -> "${currentCarbsG * 4} kcal"
                        "%" -> "${((currentCarbsG.toFloat() / targetCarbsG) * 100).toInt()}%"
                        else -> "${currentCarbsG}g"
                    },
                    targetVal = when (displayUnit) {
                        "kcal" -> "${targetCarbsG * 4} kcal"
                        "%" -> "100%"
                        else -> "${targetCarbsG}g"
                    },
                    progress = (currentCarbsG.toFloat() / targetCarbsG).coerceIn(0f, 1f),
                    color = carbColor
                )

                MacroIntakeRow(
                    label = "Proteins",
                    currentVal = when (displayUnit) {
                        "kcal" -> "${currentProtG * 4} kcal"
                        "%" -> "${((currentProtG.toFloat() / targetProtG) * 100).toInt()}%"
                        else -> "${currentProtG}g"
                    },
                    targetVal = when (displayUnit) {
                        "kcal" -> "${targetProtG * 4} kcal"
                        "%" -> "100%"
                        else -> "${targetProtG}g"
                    },
                    progress = (currentProtG.toFloat() / targetProtG).coerceIn(0f, 1f),
                    color = protColor
                )

                MacroIntakeRow(
                    label = "Fats & Lipids",
                    currentVal = when (displayUnit) {
                        "kcal" -> "${currentFatG * 9} kcal"
                        "%" -> "${((currentFatG.toFloat() / targetFatG) * 100).toInt()}%"
                        else -> "${currentFatG}g"
                    },
                    targetVal = when (displayUnit) {
                        "kcal" -> "${targetFatG * 9} kcal"
                        "%" -> "100%"
                        else -> "${targetFatG}g"
                    },
                    progress = (currentFatG.toFloat() / targetFatG).coerceIn(0f, 1f),
                    color = fatColor
                )

                MacroIntakeRow(
                    label = "Veggies & Fiber",
                    currentVal = "$currentVegPct%",
                    targetVal = "$targetVegPct%",
                    progress = (currentVegPct.toFloat() / targetVegPct).coerceIn(0f, 1f),
                    color = vegColor
                )
            }
        }
    }
}

@Composable
private fun MacroIntakeRow(
    label: String,
    currentVal: String,
    targetVal: String,
    progress: Float,
    color: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Text(
                text = "$currentVal / $targetVal",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.85f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}



