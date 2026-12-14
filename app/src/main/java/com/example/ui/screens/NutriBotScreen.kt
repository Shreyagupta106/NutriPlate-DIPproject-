package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.gemini.ChatMessage
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBorderColor
import com.example.ui.theme.BentoLightPurpleContainer
import com.example.ui.theme.BentoOnBlueContainer
import com.example.ui.theme.BentoOnPurpleContainer
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.SoftWhiteBg
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import java.io.File

@OptIn(ExperimentalLayoutApi::class, ExperimentalPermissionsApi::class)
@Composable
fun NutriBotScreen(
    messages: List<ChatMessage>,
    isThinking: Boolean,
    isGoogleSearchEnabled: Boolean = true,
    onToggleGoogleSearch: () -> Unit = {},
    onSendMessage: (String, Boolean) -> Unit,
    onUploadImageForGeminiAnalysis: (Uri) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var useThinkingMode by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current

    var showAttachOptionsDialog by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Full-resolution Camera Capture Launcher
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            onUploadImageForGeminiAnalysis(tempCameraUri!!)
        }
    }

    // Photo picker launcher (Gallery)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onUploadImageForGeminiAnalysis(uri)
        }
    }

    // Helper to generate temporary file URI via FileProvider
    fun launchCameraDirectly() {
        try {
            val photoFile = File.createTempFile(
                "nutribot_capture_${System.currentTimeMillis()}",
                ".jpg",
                context.cacheDir
            ).apply {
                createNewFile()
                deleteOnExit()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            photoPickerLauncher.launch("image/*")
        }
    }

    // Accompanist Permissions state for Camera access
    val cameraPermissionState = rememberPermissionState(
        permission = android.Manifest.permission.CAMERA
    ) { isGranted ->
        if (isGranted) {
            launchCameraDirectly()
        }
    }

    fun handleCameraClick() {
        showAttachOptionsDialog = false
        if (cameraPermissionState.status.isGranted) {
            launchCameraDirectly()
        } else {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    val quickPrompts = listOf(
        "🥦 Differentiate Veggie vs Without-Veg food",
        "🍟 Classify Snacks: Samosas vs Healthy snacks",
        "🥤 Liquids & Beverages: Soups vs Juices",
        "🔍 Google Search: Glycemic index of white rice",
        "📸 Camera plate analysis"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhiteBg)
            .padding(16.dp)
            .testTag("nutribot_screen")
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BentoPurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Bot",
                        tint = BentoOnPurpleContainer
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "GEMINI 3.1 PRO & 3.5 FLASH",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = BentoPurplePrimary
                    )
                    Text(
                        text = "NutriBot AI Assistant",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1C1B1F)
                    )
                }
            }

            // Controls Row: Google Search Data & Thinking Mode Chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Google Search Grounding Chip
                FilterChip(
                    selected = isGoogleSearchEnabled,
                    onClick = onToggleGoogleSearch,
                    label = { Text("Google Search", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Google Search Data",
                            tint = if (isGoogleSearchEnabled) BentoOnBlueContainer else Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BentoBlueContainer,
                        selectedLabelColor = BentoOnBlueContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("google_search_toggle_chip")
                )

                // Thinking Mode Toggle Chip
                FilterChip(
                    selected = useThinkingMode,
                    onClick = { useThinkingMode = !useThinkingMode },
                    label = { Text("Thinking", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Thinking",
                            tint = if (useThinkingMode) BentoOnPurpleContainer else Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BentoPurpleContainer,
                        selectedLabelColor = BentoOnPurpleContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("thinking_mode_toggle_chip")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Messages List
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (isUser) 20.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 20.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) BentoPurplePrimary else BentoLightPurpleContainer
                        ),
                        border = if (isUser) null else BorderStroke(1.dp, BentoBorderColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUser) "You" else "NutriBot AI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isUser) Color.White.copy(alpha = 0.8f) else BentoOnPurpleContainer.copy(alpha = 0.7f)
                                )

                                if (msg.isGoogleSearchGrounded) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BentoBlueContainer)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "🌐 Google Search Grounded",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = BentoOnBlueContainer
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isUser) Color.White else BentoOnPurpleContainer,
                                lineHeight = 18.sp
                            )

                            // Show Grounding Search Queries
                            if (msg.googleSearchQueries.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Searched on Google:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFF0284C7)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    msg.googleSearchQueries.forEach { q ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.8f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "🔍 $q",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = Color(0xFF0F172A)
                                            )
                                        }
                                    }
                                }
                            }

                            // Show Grounding Sources
                            if (msg.googleSearchSources.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Verified Web Sources:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFF0284C7)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    msg.googleSearchSources.take(3).forEach { src ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.7f))
                                                .clickable {
                                                    try {
                                                        uriHandler.openUri(src.url)
                                                    } catch (e: Exception) {
                                                        // Ignore
                                                    }
                                                }
                                                .padding(horizontal = 6.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = "Web",
                                                tint = BentoPurplePrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = src.title,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = Color(0xFF0284C7),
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

            if (isThinking) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoBlueContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = BentoOnBlueContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isGoogleSearchEnabled) "NutriBot is querying Gemini & searching Google..." else "NutriBot is analyzing...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoOnBlueContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Prompt Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickPrompts) { prompt ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (prompt.contains("Camera plate analysis")) {
                                handleCameraClick()
                            } else {
                                onSendMessage(prompt, useThinkingMode)
                            }
                        }
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = BentoOnPurpleContainer,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { showAttachOptionsDialog = true },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BentoPurpleContainer)
                    .testTag("attach_image_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = "Attach Image",
                    tint = BentoOnPurpleContainer
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about food categories, snacks, liquids, or nutrition...", style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BentoPurplePrimary,
                    unfocusedBorderColor = BentoBorderColor
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendMessage(inputText, useThinkingMode)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(BentoPurplePrimary)
                    .testTag("send_message_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }

        // Attachment Options Dialog (Camera with Accompanist permissions or Gallery)
        if (showAttachOptionsDialog) {
            AlertDialog(
                onDismissRequest = { showAttachOptionsDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = BentoPurplePrimary
                    )
                },
                title = { Text("Attach Meal Photo", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Choose how you want to add your meal picture:")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoPurpleContainer.copy(alpha = 0.5f))
                                .clickable { handleCameraClick() }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = BentoPurplePrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Capture with Camera", fontWeight = FontWeight.Bold, color = BentoOnPurpleContainer)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoBlueContainer.copy(alpha = 0.5f))
                                .clickable {
                                    showAttachOptionsDialog = false
                                    photoPickerLauncher.launch("image/*")
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = BentoPurplePrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Select from Gallery", fontWeight = FontWeight.Bold, color = BentoOnBlueContainer)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showAttachOptionsDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
