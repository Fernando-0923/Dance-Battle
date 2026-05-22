package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.DanceSubmission
import com.example.data.database.DancerProfile
import com.example.viewmodel.DanceViewModel
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: DanceViewModel,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToRecord: (Int) -> Unit
) {
    val submissions by viewModel.allSubmissions.collectAsState()
    val profiles by viewModel.allProfiles.collectAsState()
    val challenges by viewModel.allChallenges.collectAsState()

    var showCommentSheetForSubId by remember { mutableStateOf<Int?>(null) }
    var userCommentText by remember { mutableStateOf("") }
    
    // Simulate real reviews/comments per video (using simple local state)
    val commentsMap = remember {
        mutableStateMapOf<Int, List<Pair<String, String>>>(
            1 to listOf(
                "@bgirl_shari" to "Those wrist rolls on the slides were pure gold!",
                "@lil_beast_krump" to "So clean. Pop style on point bro!"
            ),
            3 to listOf(
                "@popper_jay" to "The hollowback lock looked so solid! Heavy shoulder power.",
                "@salsa_queen" to "Incredible height on that entrance!"
            ),
            5 to listOf(
                "@locking_jack" to "Dope sync! Latins footwork with urban locks is the future.",
                "@spin_master" to "That timing is crazy hard. Clean footwork!"
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("feed_screen")
    ) {
        if (submissions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.VideoLibrary,
                        contentDescription = "No highlighted videos",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No routine clips uploaded yet", color = MaterialTheme.colorScheme.onBackground)
                    Text("Submit your first clip under Challenges!", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(submissions) { sub ->
                    val creatorProf = profiles.find { it.username == sub.creatorUsername }
                    val linkedChallenge = challenges.find { it.id == sub.challengeId }
                    
                    FeedItemRow(
                        submission = sub,
                        profile = creatorProf,
                        challengeTitle = linkedChallenge?.title ?: "Freelance Routine",
                        onLike = { viewModel.likeSubmission(sub.id) },
                        onCommentClick = { showCommentSheetForSubId = sub.id },
                        onJoin = { onNavigateToRecord(sub.challengeId) },
                        onProfileClick = { onNavigateToProfile(sub.creatorUsername) }
                    )
                }
            }
        }

        // Critique/Comment Sheet Overlay
        if (showCommentSheetForSubId != null) {
            val subId = showCommentSheetForSubId!!
            val subComments = commentsMap[subId] ?: emptyList()
            
            ModalBottomSheet(
                onDismissRequest = { showCommentSheetForSubId = null },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text(
                        "Community Critiques & Feedback",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (subComments.isEmpty()) {
                            Text(
                                "No critiques yet. Drop a helpful tip or hype!",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(subComments) { c ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            c.first,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.padding(end = 8.dp)
                                        )
                                        Text(
                                            c.second,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = userCommentText,
                            onValueChange = { userCommentText = it },
                            placeholder = { Text("Write a feedback/tip...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("critique_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (userCommentText.trim().isNotEmpty()) {
                                    val currentList = commentsMap[subId] ?: emptyList()
                                    commentsMap[subId] = currentList + Pair("@spin_master", userCommentText)
                                    userCommentText = ""
                                }
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .testTag("comment_submit_btn")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedItemRow(
    submission: DanceSubmission,
    profile: DancerProfile?,
    challengeTitle: String,
    onLike: () -> Unit,
    onCommentClick: () -> Unit,
    onJoin: () -> Unit,
    onProfileClick: () -> Unit
) {
    var localLikesCount by remember { mutableStateOf(submission.likesCount) }
    var hasLiked by remember { mutableStateOf(false) }

    // Keep state updated from Room but allow instant UI feedback
    LaunchedEffect(submission.likesCount) {
        localLikesCount = submission.likesCount
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
        ) {
            // Simulated video player canvas (Dynamic graphic representing energetic stage lights)
            SimulatedVideoPlayerCanvas(modifier = Modifier.fillMaxSize(), seedId = submission.id)

            // Bottom Gradient Overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                            startY = 200f
                        )
                    )
            )

            // Action Rails (Right Side)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp, top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Like Button (Flame/Heart style)
                IconButton(
                    onClick = {
                        hasLiked = !hasLiked
                        if (hasLiked) localLikesCount++ else localLikesCount--
                        onLike()
                    },
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("like_button_${submission.id}")
                ) {
                    Icon(
                        imageVector = if (hasLiked) Icons.Filled.LocalFireDepartment else Icons.Outlined.LocalFireDepartment,
                        contentDescription = "Hype/Like",
                        tint = if (hasLiked) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "$localLikesCount",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Comment Button
                IconButton(
                    onClick = onCommentClick,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ModeComment,
                        contentDescription = "Critiques",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "${submission.commentsCount}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Share/Collab
                IconButton(
                    onClick = onJoin,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddAPhoto,
                        contentDescription = "Join Challenge",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Join",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // Top Info Tag (Specialty specialty display)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Album,
                    contentDescription = "Music Track",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = challengeTitle,
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom Profile and Video description block
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 70.dp, bottom = 16.dp)
            ) {
                // Profile Avatar and Username row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onProfileClick() }
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.fullName?.take(1) ?: submission.creatorUsername.drop(1).take(1)).uppercase(),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = submission.creatorUsername,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = profile?.division ?: "Rookie",
                            color = MaterialTheme.colorScheme.tertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title and Details
                Text(
                    text = submission.videoTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                
                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = submission.videoDetails,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Custom visual simulator for standard rendering
@Composable
fun SimulatedVideoPlayerCanvas(modifier: Modifier = Modifier, seedId: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "music_lights")
    
    // Wave animation to show dance vibration/stage vibes
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = Math.PI.toFloat() * 4f,
        animationSpec = infiniteSpec(2500 + seedId * 200),
        label = "light_phase"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Background color
        var baseColor = Color(0xFF161A22)
        if (seedId % 3 == 0) baseColor = Color(0xFF102A43)
        else if (seedId % 3 == 1) baseColor = Color(0xFF241243)
        drawRect(color = baseColor)

        // Draw Stage Spotlight Beams
        val centerH = width / 2
        val path = Path().apply {
            moveTo(centerH, 0f)
            lineTo(centerH - 120f - sin(phase) * 60f, height)
            lineTo(centerH + 120f + sin(phase + 1) * 60f, height)
            close()
        }
        val beamColor = if (seedId % 2 == 0) Color(0xFFFF2B55).copy(alpha = 0.15f) else Color(0xFF00F0FF).copy(alpha = 0.15f)
        drawPath(path = path, color = beamColor)

        // Draw rhythmic sound waves at the bottom
        val wCount = 18
        val spacing = width / (wCount + 1)
        for (i in 0 until wCount) {
            val barX = spacing * (i + 1)
            val indexVal = i.toFloat()
            val amp = (sin(phase + indexVal * 0.4f) * 60f + 60f) * (if (i % 2 == 0) 1.2f else 0.8f)
            val barY = height - 100f
            
            drawLine(
                color = if (i % 2 == 0) Color(0xFFFF2B55).copy(alpha = 0.5f) else Color(0xFF00F0FF).copy(alpha = 0.5f),
                start = androidx.compose.ui.geometry.Offset(barX, barY - amp),
                end = androidx.compose.ui.geometry.Offset(barX, barY + amp),
                strokeWidth = 6f
            )
        }

        // Draw an animated glowing dancer silhouette circle in center
        val dancerColor = if (seedId % 2 == 0) Color(0xFF00F0FF) else Color(0xFFFF2B55)
        drawCircle(
            color = dancerColor.copy(alpha = 0.1f),
            radius = 90f + sin(phase) * 10f,
            center = androidx.compose.ui.geometry.Offset(centerH, height / 2)
        )
        drawCircle(
            color = dancerColor.copy(alpha = 0.3f),
            radius = 60f + sin(phase) * 5f,
            center = androidx.compose.ui.geometry.Offset(centerH, height / 2)
        )

        // Draw geometric stage lines
        drawLine(
            color = Color.White.copy(alpha = 0.2f),
            start = androidx.compose.ui.geometry.Offset(0f, height * 0.7f),
            end = androidx.compose.ui.geometry.Offset(width, height * 0.7f),
            strokeWidth = 4f
        )
    }
}

private fun <T> infiniteSpec(duration: Int): InfiniteRepeatableSpec<T> {
    return infiniteRepeatable(
        animation = tween(duration, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
}
