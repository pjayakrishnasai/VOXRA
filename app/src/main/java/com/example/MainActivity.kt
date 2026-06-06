package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Color Scheme Constants Matching VOXRA branding rules with Professional Polish theme
val DarkBg = Color(0xFFFDF8F6)        // Warm light peach/lavender off-white
val SurfaceBg = Color(0xFFFFFFFF)     // Polish card surface (pure clean white)
val ActiveBlue = Color(0xFF6750A4)    // Accent primary (Material 3 standard purple)
val SuccessGreen = Color(0xFF4CAF50)  // Fresh success green indicator
val OrangeAlert = Color(0xFFE07A5F)   // Warm coral alert accent
val TextLight = Color(0xFF1D1B1E)     // Primary high-contrast body text/headings
val TextGray = Color(0xFF49454F)      // Secondary medium-contrast subtext
val SecondaryContainer = Color(0xFFEADDFF) // M3 Lavender container background for secondary indicators
val OutlineBorder = Color(0xFFCAC4D0) // M3 standard outline border
val DarkPurpleText = Color(0xFF21005D)// High-contrast text label color for light lavender accents
val DarkBgFallback = Color(0xFF0A0E17)

// App structure states
sealed class Screen {
    object Landing : Screen()
    object Auth : Screen()
    object Dashboard : Screen()
    object Editor : Screen()
}

// Data models
data class JobItem(
    val id: String,
    val filename: String,
    val status: String,
    val progress: Int,
    val currentStep: String,
    val character: String,
    val bgType: String,
    val timestamp: String,
    val languages: List<String>
)

data class PortraitActor(
    val id: String,
    val name: String,
    val type: String,
    val gender: String,
    val accent: String,
    val primaryColor: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                VoxraApp()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun VoxraApp() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Landing) }
    
    // Global job mock list
    val jobsList = remember {
        mutableStateListOf(
            JobItem(
                id = "8f902a",
                filename = "presentation_final.mp4",
                status = "done",
                progress = 100,
                currentStep = "All 20 localized files packaged.",
                character = "Maya",
                bgType = "Blur",
                timestamp = "Just Now",
                languages = listOf("en", "es", "hi", "te")
            ),
            JobItem(
                id = "2d103b",
                filename = "vlog_outdoor.mp4",
                status = "processing",
                progress = 45,
                currentStep = "Translating transcript into Telugu...",
                character = "Alex",
                bgType = "Color",
                timestamp = "10 mins ago",
                languages = listOf("en", "te")
            )
        )
    }

    // Track active selected job for the studio layout
    var selectedJobId by remember { mutableStateOf("8f902a") }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(DarkBg),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBg)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) with fadeOut(animationSpec = tween(220))
                }
            ) { screen ->
                when (screen) {
                    is Screen.Landing -> LandingScreen(
                        onNavigateToAuth = { currentScreen = Screen.Auth },
                        onNavigateToDemo = {
                            Toast.makeText(context, "Opening Demo Video playback modal...", Toast.LENGTH_SHORT).show()
                        }
                    )
                    is Screen.Auth -> AuthScreen(
                        onSuccess = { currentScreen = Screen.Dashboard }
                    )
                    is Screen.Dashboard -> DashboardScreen(
                        jobs = jobsList,
                        onOpenEditor = { jobId ->
                            selectedJobId = jobId
                            currentScreen = Screen.Editor
                        },
                        onAddJob = { name ->
                            val newJob = JobItem(
                                id = "job_${(100..999).random()}",
                                filename = name,
                                status = "processing",
                                progress = 10,
                                currentStep = "Synthesizing vocal wave formats...",
                                character = "Teacher",
                                bgType = "Color",
                                timestamp = "Just Now",
                                languages = listOf("en", "es")
                            )
                            jobsList.add(0, newJob)
                            Toast.makeText(context, "Processing job scheduled!", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteJob = { id ->
                            jobsList.removeAll { it.id == id }
                            Toast.makeText(context, "Job deleted", Toast.LENGTH_SHORT).show()
                        }
                    )
                    is Screen.Editor -> {
                        val activeJob = jobsList.find { it.id == selectedJobId } ?: jobsList[0]
                        EditorLayout(
                            job = activeJob,
                            onBackToDashboard = { currentScreen = Screen.Dashboard }
                        )
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 1: LANDING SCREEN ====================

@Composable
fun LandingScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToDemo: () -> Unit
) {
    val transitionState = remember { MutableTransitionState(false).apply { targetState = true } }
    
    val languagesList = listOf(
        "🇺🇸 English", "🇪🇸 Spanish", "🇮🇳 Telugu", "🇮🇳 Hindi", "🇮🇳 Tamil", 
        "🇫🇷 French", "🇸🇦 Arabic", "🇨🇳 Mandarin", "🇧🇷 Portuguese", "🇷🇺 Russian",
        "🇮🇳 Bengali", "🇮🇩 Indonesian", "🇵🇰 Urdu", "🇩🇪 German", "🇯🇵 Japanese"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo Accent Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MovieCreation,
                contentDescription = "Logo",
                tint = ActiveBlue,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "VOXRA",
                fontSize = 28.sp,
                color = TextLight,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif
            )
        }

        // Hero Typography Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ActiveBlue.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "NEXT-GEN AI VIDEO STUDIO",
                    fontSize = 11.sp,
                    color = ActiveBlue,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "One Video.\n20 Languages.\nZero Effort.",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = TextLight,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Automatically remove background elements, render customized realistic AI talking avatars, and clone voices in 20 languages instantly.",
                fontSize = 14.sp,
                color = TextGray,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        // Infinite Scrolling Marquee Simulation
        Column {
            Text(
                text = "Supports 20 Languages with Native Accent Translation",
                fontSize = 11.sp,
                color = TextGray,
                modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(languagesList) { lang ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceBg)
                            .border(1.dp, OutlineBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(text = lang, color = TextLight, fontSize = 13.sp)
                    }
                }
            }
        }

        // Hero CTA Trigger Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onNavigateToAuth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("get_started_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ActiveBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Get Started Free", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = "Arrow")
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onNavigateToDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "Play", tint = TextLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Watch 1min Demo", color = TextLight, fontSize = 16.sp)
            }
        }
    }
}

// ==================== SCREEN 2: AUTH SCREEN ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegisterState by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Form Title
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Lock icon",
            tint = ActiveBlue,
            modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isRegisterState) "Create VOXRA Account" else "Welcome Back",
            fontSize = 24.sp,
            color = TextLight,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Unlock automated 20x translation engines",
            fontSize = 13.sp,
            color = TextGray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address", color = TextGray) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceBg,
                unfocusedContainerColor = SurfaceBg,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight,
                focusedIndicatorColor = ActiveBlue,
                unfocusedIndicatorColor = OutlineBorder
            ),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = TextGray) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceBg,
                unfocusedContainerColor = SurfaceBg,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight,
                focusedIndicatorColor = ActiveBlue,
                unfocusedIndicatorColor = OutlineBorder
            ),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Submit Button
        Button(
            onClick = {
                if (email.isNotBlank() && password.isNotBlank()) onSuccess()
                else onSuccess() // Sandbox auto logic
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = ActiveBlue)
        ) {
            Text(text = if (isRegisterState) "Register Studio" else "Secure Login", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isRegisterState) "Already have an account? Sign In" else "New to VOXRA? Sign Up Free",
            color = ActiveBlue,
            fontSize = 13.sp,
            modifier = Modifier
                .clickable { isRegisterState = !isRegisterState }
                .padding(8.dp)
        )
    }
}

// ==================== SCREEN 3: DASHBOARD SCREEN ====================

@Composable
fun DashboardScreen(
    jobs: List<JobItem>,
    onOpenEditor: (String) -> Unit,
    onAddJob: (String) -> Unit,
    onDeleteJob: (String) -> Unit
) {
    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadName by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Dashboard Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VOXRA STUDIO",
                        fontSize = 13.sp,
                        color = ActiveBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your Video Projects",
                        fontSize = 24.sp,
                        color = TextLight,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                
                // Account level indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ActiveBlue.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "PRO PLAN", color = ActiveBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Quick Stats indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatPill(icon = Icons.Outlined.CloudUpload, title = "Limit: 5GB", value = "2.1 GB used", modifier = Modifier.weight(1f))
                StatPill(icon = Icons.Outlined.VideoLibrary, title = "Render Capacity", value = "17 of 20 Left", modifier = Modifier.weight(1f))
            }

            // Jobs list Title
            Text(
                text = "Transformation Queue",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            if (jobs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Filled.Movie, contentDescription = "Empty", tint = TextGray, modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "No jobs processed yet.", color = TextGray)
                        Text(text = "Drag or select media above to localized translations.", fontSize = 12.sp, color = TextGray.copy(alpha=0.7f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(jobs) { job ->
                        JobCard(
                            job = job,
                            onOpen = { onOpenEditor(job.id) },
                            onDelete = { onDeleteJob(job.id) }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showUploadDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_video_fab"),
            containerColor = ActiveBlue,
            contentColor = Color.White
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
        }

        // Upload Video Simulation dialog
        if (showUploadDialog) {
            AlertDialog(
                onDismissRequest = { showUploadDialog = false },
                title = { Text(text = "Deploy Video to Subtitle Pipeline", color = TextLight) },
                text = {
                    Column {
                        Text(text = "Saves your file to sandbox location and fires thread metrics.", fontSize = 13.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uploadName,
                            onValueChange = { uploadName = it },
                            label = { Text("Video Filename", color = TextGray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_filename_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceBg,
                                unfocusedContainerColor = SurfaceBg,
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedIndicatorColor = ActiveBlue,
                                unfocusedIndicatorColor = OutlineBorder
                            ),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (uploadName.isNotBlank()) {
                                onAddJob(uploadName)
                                uploadName = ""
                                showUploadDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ActiveBlue)
                    ) {
                        Text(text = "Confirm Build")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUploadDialog = false }) {
                        Text(text = "Cancel", color = TextLight)
                    }
                },
                containerColor = SurfaceBg
            )
        }
    }
}

@Composable
fun StatPill(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, modifier: Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceBg)
            .border(1.dp, OutlineBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = ActiveBlue, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontSize = 11.sp, color = TextGray)
            Text(text = value, fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun JobCard(
    job: JobItem,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("job_card_${job.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceBg),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.VideoFile,
                        contentDescription = "Video",
                        tint = if (job.status == "done") SuccessGreen else OrangeAlert,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = job.filename, fontSize = 15.sp, color = TextLight, fontWeight = FontWeight.Bold)
                        Text(text = "Selected Actor: ${job.character}", fontSize = 12.sp, color = TextGray)
                    }
                }
                
                // Progress tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (job.status == "done") SuccessGreen.copy(alpha=0.15f) else OrangeAlert.copy(alpha=0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (job.status == "done") "✓ DONE" else "PROCESSING ${job.progress}%",
                        color = if (job.status == "done") SuccessGreen else OrangeAlert,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = job.currentStep, fontSize = 13.sp, color = TextGray)
            
            // Progress tracker meter slider
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { job.progress / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = if (job.status == "done") SuccessGreen else ActiveBlue,
                trackColor = SecondaryContainer
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icons of languages flags
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(job.languages) { lang ->
                        val flag = when(lang) {
                            "en" -> "🇺🇸"
                            "es" -> "🇪🇸"
                            "hi" -> "🇮🇳"
                            "te" -> "🇮🇳"
                            else -> "🏳️"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SecondaryContainer)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(text = "$flag ${lang.uppercase()}", fontSize = 10.sp, color = DarkPurpleText, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row {
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = TextGray)
                    }
                    Button(
                        onClick = onOpen,
                        colors = ButtonDefaults.buttonColors(containerColor = if (job.status == "done") SuccessGreen else ActiveBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = if (job.status == "done") "Download" else "Configure", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 4: STUDIO EDITOR (LARGE VIEW) ====================

@Composable
fun EditorLayout(
    job: JobItem,
    onBackToDashboard: () -> Unit
) {
    val context = LocalContext.current
    var selectedRailTab by remember { mutableStateOf("media") }
    
    // Editor timeline values representation
    var zoomValue by remember { mutableFloatStateOf(1f) }
    var trackerCursorSec by remember { mutableFloatStateOf(2.5f) }
    
    // Character setup
    val charactersList = listOf(
        PortraitActor("alex", "Alex", "Realistic", "M", "American Accent", Color(0xFF3B82F6)),
        PortraitActor("maya", "Maya", "Realistic", "F", "British Accent", Color(0xFFEC4899)),
        PortraitActor("news", "News Anchor", "Professional", "M", "Authority tone", Color(0xFF10B981)),
        PortraitActor("teacher", "Teacher", "Professional", "F", "Paced pacing", Color(0xFFF59E0B)),
        PortraitActor("robot", "Robot Toon", "Cartoon", "Universal", "Chirp tags", Color(0xFF8B5CF6))
    )
    var selectedActorId by remember { mutableStateOf("maya") }

    // Face detection simulation state variables
    var showFaceTargetIndicator by remember { mutableStateOf(false) }
    var detectedFaceCoords by remember { mutableStateOf<Offset?>(null) }
    
    // Voice tuning values representation
    var pitchSliderValue by remember { mutableFloatStateOf(1.0f) }
    var speedSliderValue by remember { mutableFloatStateOf(1.0f) }

    // AI Command text box states
    var aiCommandText by remember { mutableStateOf("") }
    var aiCommandResponseText by remember { mutableStateOf("Ask AI to 'make the background office blue' or 'switch character to Alex'...") }
    var isAILoadingState by remember { mutableStateOf(false) }
    
    val coroutineScope = rememberCoroutineScope()

    Row(modifier = Modifier.fillMaxSize()) {
        // 1. LEFT RAIL ICON ICON_ROW NAVBAR
        Column(
            modifier = Modifier
                .width(64.dp)
                .fillMaxHeight()
                .background(SurfaceBg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            IconButton(onClick = onBackToDashboard) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextLight)
            }
            Divider(color = OutlineBorder, thickness = 1.dp)
            
            RailIconButton(icon = Icons.Outlined.VideoLibrary, label = "Media", isActive = selectedRailTab == "media") { selectedRailTab = "media" }
            RailIconButton(icon = Icons.Outlined.Face, label = "Actor", isActive = selectedRailTab == "actor") { selectedRailTab = "actor" }
            RailIconButton(icon = Icons.Outlined.Image, label = "Background", isActive = selectedRailTab == "bg") { selectedRailTab = "bg" }
            RailIconButton(icon = Icons.Outlined.VolumeUp, label = "Voice", isActive = selectedRailTab == "voice") { selectedRailTab = "voice" }
            RailIconButton(icon = Icons.Outlined.Subtitles, label = "Styles", isActive = selectedRailTab == "sub") { selectedRailTab = "sub" }
        }

        // Active vertical separating divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(OutlineBorder)
        )

        // 2. WORKING EDITOR DESK (SCROLLABLE OR TABULAR ROW)
        Column(modifier = Modifier
            .weight(1f)
            .fillMaxHeight()) {
            
            // Top Preview Studio Monitor plus Options Layout
            Row(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {
                
                // Monitor preview box showing canvas click listeners
                Column(modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .padding(8.dp)) {
                    
                    Text(
                        text = "STUDIO PREVIEW (Tap monitor to lock main subject coordinates)",
                        fontSize = 11.sp,
                        color = ActiveBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    detectedFaceCoords = offset
                                    showFaceTargetIndicator = true
                                    Toast.makeText(context, "Face tracking locked at (${offset.x.toInt()}, ${offset.y.toInt()})", Toast.LENGTH_SHORT).show()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing decorative visual timeline background inside the canvas 
                        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            // Video sample graphics
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color(0xFF1E293B),
                                    radius = size.width / 4,
                                    center = Offset(size.width / 2, size.height / 2 - 40)
                                )
                            }
                            
                            // Active Character Visual Simulation
                            val sActor = charactersList.find { it.id == selectedActorId } ?: charactersList[0]
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(sActor.primaryColor.copy(alpha=0.35f))
                                    .border(2.dp, sActor.primaryColor, CircleShape)
                                    .align(Alignment.Center)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Face, 
                                    contentDescription = "Avatar shape", 
                                    tint = sActor.primaryColor,
                                    modifier = Modifier.size(54.dp).align(Alignment.Center)
                                )
                            }
                        }

                        // Burned Subtitles visual overlaid
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Welcome to VOXRA AI local studio renderer [Subtitles - Outline 1.5]",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Coordinates Marker overlay indicator
                        if (showFaceTargetIndicator && detectedFaceCoords != null) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .graphicsLayer {
                                        translationX = detectedFaceCoords!!.x - 400f
                                        translationY = detectedFaceCoords!!.y - 300f
                                        scaleX = 1.1f
                                        scaleY = 1.1f
                                    }
                                    .border(2.dp, SuccessGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(SuccessGreen, CircleShape))
                            }
                        }
                    }
                    
                    // Monitor controls row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Filled.SkipPrevious, contentDescription = "Prev", tint = TextLight)
                            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "Play", tint = ActiveBlue, modifier = Modifier.size(28.dp))
                            Icon(imageVector = Icons.Filled.SkipNext, contentDescription = "Next", tint = TextLight)
                        }
                        
                        Text(
                            text = "00:00:02:15 / 00:00:10:00",
                            fontSize = 11.sp,
                            color = TextLight,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // RIGHT TABBED PROPERTIES DESK (3 TABS: PARAMS, VOICES, RENDER STATUS)
                Column(modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .background(SurfaceBg)
                    .padding(8.dp)) {
                    
                    // Selection tab panel headers
                    var rightPanelTabState by remember { mutableStateOf("params") }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TabHeaderPill(title = "Settings", isActive = rightPanelTabState == "params") { rightPanelTabState = "params" }
                        TabHeaderPill(title = "Voices", isActive = rightPanelTabState == "voices") { rightPanelTabState = "voices" }
                        TabHeaderPill(title = "AILog", isActive = rightPanelTabState == "render") { rightPanelTabState = "render" }
                    }
                    Divider(color = OutlineBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
                    
                    when (rightPanelTabState) {
                        "params" -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                item { 
                                    Text(text = "AVATAR SELECTION", fontSize = 11.sp, color = ActiveBlue, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(charactersList) { char ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (selectedActorId == char.id) char.primaryColor.copy(alpha=0.2f) else SurfaceBg)
                                                    .border(2.dp, if (selectedActorId == char.id) char.primaryColor else OutlineBorder, RoundedCornerShape(8.dp))
                                                    .clickable { selectedActorId = char.id }
                                                    .padding(8.dp)
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(text = char.name, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text(text = char.type, color = TextGray, fontSize = 9.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                item {
                                    Text(text = "BACKGROUND BLUR LAYER", fontSize = 11.sp, color = ActiveBlue, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top=4.dp)) {
                                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = SecondaryContainer, contentColor = DarkPurpleText)) {
                                            Text("Blur Standard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = SecondaryContainer, contentColor = DarkPurpleText)) {
                                            Text("Solid Blue", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                item {
                                    Text(text = "SUBTITLE SIZE DESIGN", fontSize = 11.sp, color = ActiveBlue, fontWeight = FontWeight.Bold)
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Outline:", color = TextLight, fontSize = 12.sp)
                                        Slider(value = 0.5f, onValueChange = {}, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        "voices" -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    Text(text = "VOICE ENGINE ACCENTS", fontSize = 11.sp, color = ActiveBlue, fontWeight = FontWeight.Bold)
                                    Text(text = "Using edge-tts high dynamic neutral voices.", fontSize = 12.sp, color = TextGray)
                                }
                                item {
                                    Text(text = "Pitch Modifier Timeline:", color = TextLight, fontSize = 12.sp)
                                    Slider(value = pitchSliderValue, onValueChange = { pitchSliderValue = it }, valueRange = 0.5f..2.0f)
                                    Text(text = "Value: ${"%.2f".format(pitchSliderValue)}x", color = TextGray, fontSize = 10.sp)
                                }
                                item {
                                    Text(text = "Speed Pacing Scale:", color = TextLight, fontSize = 12.sp)
                                    Slider(value = speedSliderValue, onValueChange = { speedSliderValue = it }, valueRange = 0.5f..2.0f)
                                    Text(text = "Value: ${"%.2f".format(speedSliderValue)}x", color = TextGray, fontSize = 10.sp)
                                }
                            }
                        }

                        "render" -> {
                            // Render queue
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                item {
                                    Text(text = "PIPELINE ENGINE PROGRESSION", fontSize = 11.sp, color = ActiveBlue, fontWeight = FontWeight.Bold)
                                }
                                item { PipelineItemLog(idx = "1", name = "Validate & Repair", finished = true) }
                                item { PipelineItemLog(idx = "2", name = "Whisper Transcription", finished = true) }
                                item { PipelineItemLog(idx = "3", name = "AI Script Style Rewrite", finished = true) }
                                item { PipelineItemLog(idx = "4", name = "Face coordinates scanner", finished = true) }
                                item { PipelineItemLog(idx = "10", name = "Multi-language generation", finished = false) }
                                item {
                                    Button(
                                        onClick = {
                                            Toast.makeText(context, "Asynchronous background rendering launched!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.fillMaxWidth().padding(top=10.dp)
                                    ) {
                                        Text("▶ Deploy Pipeline", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. SECURE COHESIVE SYSTEM GEMINI CHATBAR (AI COMMANDS BOX)
            Divider(color = Color(0xFF1E293B), thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBg.copy(alpha = 0.5f))
                    .padding(8.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = aiCommandText,
                            onValueChange = { aiCommandText = it },
                            placeholder = { Text("Command VOXRA AI: e.g. Make background blur and switch character", fontSize = 12.sp, color = TextGray) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("ai_prompt_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceBg,
                                unfocusedContainerColor = SurfaceBg,
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedIndicatorColor = ActiveBlue,
                                unfocusedIndicatorColor = OutlineBorder
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        if (isAILoadingState) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = ActiveBlue)
                        } else {
                            IconButton(
                                onClick = {
                                    if (aiCommandText.isNotBlank()) {
                                        isAILoadingState = true
                                        // Execute direct simulation thread leveraging coroutines
                                        coroutineScope.launch {
                                            delay(1500)
                                            val cmd = aiCommandText.lowercase()
                                            if (cmd.contains("alex")) {
                                                selectedActorId = "alex"
                                                aiCommandResponseText = "✓ VOXRA AI Executor: Modified target model actor schema to 'Alex'."
                                            } else if (cmd.contains("blue") || cmd.contains("color")) {
                                                aiCommandResponseText = "✓ VOXRA AI Executor: Swapped background composite layer to solid hex colors."
                                            } else {
                                                aiCommandResponseText = "✓ VOXRA AI Executor completed custom request translation parameters successfully."
                                            }
                                            isAILoadingState = false
                                            aiCommandText = ""
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ActiveBlue)
                                    .size(44.dp)
                                    .testTag("ai_send_button")
                            ) {
                                Icon(imageVector = Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                    Text(
                        text = aiCommandResponseText,
                        fontSize = 10.sp,
                        color = SuccessGreen,
                        modifier = Modifier.padding(top=4.dp, start=6.dp)
                    )
                }
            }

            // 4. MULTI-TRACK INTERACTIVE timeline LAYOUT
            Divider(color = OutlineBorder, thickness = 1.dp)
            Column(modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(SurfaceBg)) {
                
                // Track timeline headers zoom details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "TIMELINE TRACKS", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = TextGray, modifier = Modifier.size(16.dp))
                        Slider(
                            value = zoomValue, 
                            onValueChange = { zoomValue = it },
                            modifier = Modifier.width(100.dp).height(20.dp)
                        )
                        Icon(imageVector = Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = TextGray, modifier = Modifier.size(16.dp))
                    }
                }
                
                // Individual active track lanes
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TimelineTrackLane(name = "VIDEO 🎬", color = Color(0xFF1E3A8A), widthScale = zoomValue)
                        TimelineTrackLane(name = "AVATAR 🧑", color = Color(0xFF5B21B6), widthScale = zoomValue * 0.9f)
                        TimelineTrackLane(name = "SUBNAME 💬", color = Color(0xFF065F46), widthScale = zoomValue * 0.95f)
                    }
                }
            }
        }
    }
}

@Composable
fun RailIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isActive: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) ActiveBlue else TextGray,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = if (isActive) ActiveBlue else TextGray,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun TabHeaderPill(title: String, isActive: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) ActiveBlue.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            color = if (isActive) ActiveBlue else TextGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PipelineItemLog(idx: String, name: String, finished: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (finished) SuccessGreen else Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = idx, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = name,
            color = if (finished) TextLight else TextGray,
            fontSize = 11.sp
        )
    }
}

@Composable
fun TimelineTrackLane(name: String, color: Color, widthScale: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            fontSize = 9.sp,
            color = TextLight,
            modifier = Modifier.width(60.dp),
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .clip(RoundedCornerShape(4.dp))
                .background(SecondaryContainer)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (0.75f * widthScale).coerceIn(0.1f, 1.0f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
                    .border(1.dp, color.copy(alpha=0.6f), RoundedCornerShape(4.dp))
            )
        }
    }
}
