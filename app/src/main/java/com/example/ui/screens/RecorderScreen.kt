package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Challenge
import com.example.viewmodel.DanceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecorderScreen(
    viewModel: DanceViewModel,
    challengeId: Int,
    onNavigateBack: () -> Unit
) {
    val challenges by viewModel.allChallenges.collectAsState()
    val activeChallenge = challenges.find { it.id == challengeId }

    // State
    var isRecording by remember { mutableStateOf(false) }
    var secondsElapsed by remember { mutableStateOf(0f) }
    var speedMultiplier by remember { mutableStateOf(1.0f) }
    var showGridLines by remember { mutableStateOf(true) }
    var showGhostGuide by remember { mutableStateOf(true) }
    var flashOn by remember { mutableStateOf(false) }
    
    // Recording submission form
    var recordingCompleted by remember { mutableStateOf(false) }
    var clipTitle by remember { mutableStateOf("") }
    var clipDetails by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Timer Tick
    LaunchedEffect(isRecording) {
        if (isRecording) {
            secondsElapsed = 0f
            while (isRecording && secondsElapsed < 15f) {
                delay(100)
                secondsElapsed += 0.1f * speedMultiplier
            }
            if (secondsElapsed >= 15f) {
                isRecording = false
                recordingCompleted = true
            }
        }
    }

    Scaffold(
        containerColor = Color.Black
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("recorder_screen")
        ) {
            if (!recordingCompleted) {
                // Viewfinder Screen
                CameraViewfinderSim(
                    showGrid = showGridLines,
                    showSkeleton = showGhostGuide,
                    isRecording = isRecording,
                    seconds = secondsElapsed,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Controls Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Close", tint = Color.White)
                        }

                        // Challenge indicator
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Camera, contentDescription = "Topic", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activeChallenge?.title ?: "Freelance Style",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { flashOn = !flashOn },
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (flashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                contentDescription = "Toggle Flash",
                                tint = if (flashOn) MaterialTheme.colorScheme.tertiary else Color.White
                            )
                        }
                    }

                    // Floating speed selection
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(4.dp)
                        ) {
                            listOf(0.5f, 1.0f, 2.0f).forEach { scale ->
                                val selected = speedMultiplier == scale
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { speedMultiplier = scale }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        "${scale}x",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Vertical control icons (Right rail)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = { showGridLines = !showGridLines }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.GridOn,
                                contentDescription = "Grid lines",
                                tint = if (showGridLines) MaterialTheme.colorScheme.secondary else Color.White
                            )
                            Text("Grid", fontSize = 9.sp, color = Color.White)
                        }
                    }

                    IconButton(onClick = { showGhostGuide = !showGhostGuide }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsWalk,
                                contentDescription = "Outline guide",
                                tint = if (showGhostGuide) MaterialTheme.colorScheme.primary else Color.White
                            )
                            Text("Guide", fontSize = 9.sp, color = Color.White)
                        }
                    }
                }

                // Bottom Bar Controls (Record trigger and Waveforms)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                                startY = 10f
                            )
                        )
                        .padding(bottom = 32.dp, start = 24.dp, end = 24.dp, top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Audio equalizer wave simulation
                    SimulatedAudioMonitorWave(isRecording = isRecording, modifier = Modifier.height(30.dp))
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(48.dp))

                        // Large Action Button
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .border(4.dp, Color.White, CircleShape)
                                .clickable {
                                    if (isRecording) {
                                        isRecording = false
                                        recordingCompleted = true
                                    } else {
                                        isRecording = true
                                    }
                                }
                                .padding(6.dp)
                                .testTag("record_circle_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(if (isRecording) MaterialTheme.colorScheme.primary else Color.Red)
                            )
                        }

                        // Done shortcut if user wants to snap recording early
                        if (secondsElapsed > 2f) {
                            IconButton(
                                onClick = {
                                    isRecording = false
                                    recordingCompleted = true
                                },
                                modifier = Modifier.background(MaterialTheme.colorScheme.secondary, CircleShape)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Finish Early", tint = Color.Black)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(48.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = if (isRecording) {
                            "RECORDING REC... ${"%.1f".format(secondsElapsed)}s / 15.0s"
                        } else {
                            "HOLD TO RECORD SUBMISSION"
                        },
                        color = if (isRecording) MaterialTheme.colorScheme.primary else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Post-Recording Video Submission Form!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp)
                ) {
                    Text(
                        "🎉 Routine Recorded!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        "Add a title and review descriptions. Your clip will be added to the highlights feed.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Simulated miniature frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(color = Color(0xFF1F1230))
                            drawCircle(color = Color(0xFFFF2B55).copy(alpha = 0.2f), radius = 100f)
                            drawCircle(color = Color(0xFF00F0FF).copy(alpha = 0.4f), radius = 50f)
                        }
                        Text(
                            text = "PREVIEW FRAME",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = clipTitle,
                        onValueChange = { clipTitle = it },
                        label = { Text("Clip Title (e.g. Flare Windmill Finish)") },
                        modifier = Modifier.fillMaxWidth().testTag("recorded_clip_title"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = clipDetails,
                        onValueChange = { clipDetails = it },
                        label = { Text("Choreography Details / Credits") },
                        modifier = Modifier.fillMaxWidth().testTag("recorded_clip_desc"),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = {
                            if (clipTitle.trim().isNotEmpty() && clipDetails.trim().isNotEmpty()) {
                                viewModel.submitDanceClip(
                                    challengeId = challengeId,
                                    videoTitle = clipTitle,
                                    details = clipDetails
                                )
                                onNavigateBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("publish_clip_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Publish, contentDescription = "Publish", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Publish to Highlights Feed", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { recordingCompleted = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete & Record Again", color = Color.Red.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

@Composable
fun CameraViewfinderSim(
    showGrid: Boolean,
    showSkeleton: Boolean,
    isRecording: Boolean,
    seconds: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cam_waves")
    val gridOpacity by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(1000), repeatMode = RepeatMode.Reverse),
        label = "grid_pulse"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Background simulation color (dark purple-indigo)
        drawRect(color = Color(0xFF13111A))

        // Draw camera sensor rings
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = size.minDimension * 0.4f,
            center = androidx.compose.ui.geometry.Offset(width / 2, height / 2)
        )

        // Grid lines overlay
        if (showGrid) {
            val h1 = height / 3
            val h2 = (height / 3) * 2
            val w1 = width / 3
            val w2 = (width / 3) * 2

            // Horizontal lines
            drawLine(
                color = Color.White.copy(alpha = gridOpacity),
                start = androidx.compose.ui.geometry.Offset(0f, h1),
                end = androidx.compose.ui.geometry.Offset(width, h1),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White.copy(alpha = gridOpacity),
                start = androidx.compose.ui.geometry.Offset(0f, h2),
                end = androidx.compose.ui.geometry.Offset(width, h2),
                strokeWidth = 2f
            )

            // Vertical lines
            drawLine(
                color = Color.White.copy(alpha = gridOpacity),
                start = androidx.compose.ui.geometry.Offset(w1, 0f),
                end = androidx.compose.ui.geometry.Offset(w1, height),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White.copy(alpha = gridOpacity),
                start = androidx.compose.ui.geometry.Offset(w2, 0f),
                end = androidx.compose.ui.geometry.Offset(w2, height),
                strokeWidth = 2f
            )
        }

        // Draw "Neon Skeleton Guide" outline for dancer alignment
        if (showSkeleton) {
            val cX = width / 2
            val cY = height / 2
            val baseScale = 220f

            // Head
            drawCircle(
                color = Color(0xFF5FF5A0),
                radius = 35f,
                center = androidx.compose.ui.geometry.Offset(cX, cY - 140f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Spine
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX, cY - 105f),
                end = androidx.compose.ui.geometry.Offset(cX, cY + 50f),
                strokeWidth = 6f
            )

            // Arms (dynamic wave if recording)
            val wave = if (isRecording) sin(seconds * 3f) * 45f else 0f
            
            // Left Arm
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX, cY - 80f),
                end = androidx.compose.ui.geometry.Offset(cX - 100f, cY - 40f + wave),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX - 100f, cY - 40f + wave),
                end = androidx.compose.ui.geometry.Offset(cX - 140f, cY + 30f + wave * 0.5f),
                strokeWidth = 4f
            )

            // Right Arm
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX, cY - 80f),
                end = androidx.compose.ui.geometry.Offset(cX + 100f, cY - 40f - wave),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX + 100f, cY - 40f - wave),
                end = androidx.compose.ui.geometry.Offset(cX + 140f, cY + 30f - wave * 0.5f),
                strokeWidth = 4f
            )

            // Legs
            // Left Leg
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX, cY + 50f),
                end = androidx.compose.ui.geometry.Offset(cX - 60f, cY + 140f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX - 60f, cY + 140f),
                end = androidx.compose.ui.geometry.Offset(cX - 80f, cY + 230f),
                strokeWidth = 4f
            )

            // Right Leg
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX, cY + 50f),
                end = androidx.compose.ui.geometry.Offset(cX + 60f, cY + 140f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF5FF5A0),
                start = androidx.compose.ui.geometry.Offset(cX + 60f, cY + 140f),
                end = androidx.compose.ui.geometry.Offset(cX + 80f, cY + 230f),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun SimulatedAudioMonitorWave(isRecording: Boolean, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = Math.PI.toFloat() * 2f,
        animationSpec = infiniteRepeatable(tween(800), repeatMode = RepeatMode.Restart),
        label = "phase"
    )

    Canvas(modifier = modifier.fillMaxWidth()) {
        val width = size.width
        val height = size.height
        val barsCount = 30
        val space = width / barsCount
        
        for (i in 0 until barsCount) {
            val barX = space * i + (space / 2)
            val baseAmp = if (isRecording) {
                sin(phase + i * 0.5f) * 15f + 18f
            } else {
                sin(i.toFloat()) * 3f + 4f
            }
            val clr = if (isRecording) Color(0xFFFF2B55) else Color.White.copy(alpha = 0.5f)
            
            drawLine(
                color = clr,
                start = androidx.compose.ui.geometry.Offset(barX, (height / 2) - baseAmp),
                end = androidx.compose.ui.geometry.Offset(barX, (height / 2) + baseAmp),
                strokeWidth = 4f
            )
        }
    }
}
