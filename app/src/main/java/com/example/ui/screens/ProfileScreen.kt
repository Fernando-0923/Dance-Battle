package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.DancerProfile
import com.example.data.database.DanceSubmission
import com.example.viewmodel.DanceViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: DanceViewModel,
    username: String, // Username to look up or "self" for me
    onChatClicked: () -> Unit
) {
    val profiles by viewModel.allProfiles.collectAsState()
    val submissions by viewModel.allSubmissions.collectAsState()
    val currentProfile by viewModel.currentProfile.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var socialRedirectAlertText by remember { mutableStateOf<String?>(null) }

    // Selected profile resolving logic (If "self" or currently logged in username, view own)
    val isSelf = username == "self" || (currentProfile != null && username == currentProfile!!.username)
    val activeProfile = if (isSelf) currentProfile else profiles.find { it.username == username }

    // Filter submissions uploaded specifically by this dancer
    val relevantSubmissions = remember(submissions, activeProfile) {
        val targetUser = activeProfile?.username ?: ""
        submissions.filter { it.creatorUsername == targetUser }
    }

    // Edit form fields state holder
    var editFullName by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }
    var editSpecialties by remember { mutableStateOf("") }
    var editTikTok by remember { mutableStateOf("") }
    var editInstagram by remember { mutableStateOf("") }
    var editYouTube by remember { mutableStateOf("") }

    // Load initial edit variables when dialog triggers
    LaunchedEffect(showEditDialog) {
        if (showEditDialog && activeProfile != null) {
            editFullName = activeProfile.fullName
            editBio = activeProfile.bio
            editSpecialties = activeProfile.specialties
            editTikTok = activeProfile.tiktokUrl
            editInstagram = activeProfile.instagramUrl
            editYouTube = activeProfile.youtubeUrl
        }
    }

    if (activeProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("profile_screen_$username")
        ) {
            // Upper Profile Card Banner block
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Profile Header (Avatar and handle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                activeProfile.fullName.take(1).uppercase(),
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontSize = 24.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                activeProfile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                activeProfile.username,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${activeProfile.division} Division",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bio and Specialty Description
                    Text(
                        activeProfile.bio,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Specialties flows
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        activeProfile.specialties.split(",").forEach { s ->
                            if (s.trim().isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        s.trim(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Key Statistics Counters (Followers, Points)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("FOLLOWERS", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text("${activeProfile.followersCount}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("REPUTATION POINTS", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text("${activeProfile.points}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Column {
                            Text("BATTLES DEPLOYED", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text("${relevantSubmissions.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Social Media Handle Shortcuts Panel!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("TikTok", activeProfile.tiktokUrl, Icons.Filled.MusicVideo),
                            Triple("Instagram", activeProfile.instagramUrl, Icons.Filled.CameraAlt),
                            Triple("YouTube", activeProfile.youtubeUrl, Icons.Filled.Tv)
                        ).forEach { (platform, url, icon) ->
                            val linkFilled = url.trim().isNotEmpty()
                            Button(
                                onClick = {
                                    if (linkFilled) {
                                        socialRedirectAlertText = "Routing connection out of applet safety to secure external handle:\nsocial://$platform/link -> $url"
                                    } else {
                                        if (isSelf) {
                                            showEditDialog = true
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (linkFilled) MaterialTheme.colorScheme.surfaceVariant 
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    contentColor = if (linkFilled) MaterialTheme.colorScheme.onSurface 
                                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("social_btn_$platform"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(icon, contentDescription = platform, modifier = Modifier.size(16.dp), tint = if (linkFilled) MaterialTheme.colorScheme.secondary else Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(platform, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Main Action Triggers (Edit profile if self, Chat list coordination if competitor)
                    if (isSelf) {
                        Button(
                            onClick = { showEditDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("setup_profile_trigger"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set up Account Profile", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.setActiveChatPartner(activeProfile.username)
                                onChatClicked()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("direct_message_trigger_${activeProfile.username}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = "Coordinate Collaboration", tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Message Competitor", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Portfolio /Routine Clips uploaded section
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Column {
                    Text(
                        "🎥 Skill Portfolio & Routine Highlights",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (relevantSubmissions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No routine clips in portfolio.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            items(relevantSubmissions) { sub ->
                                PortfolioGridItem(sub)
                            }
                        }
                    }
                }
            }
        }

        // Account Profile Forms Setup Dialog Overlay
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = {
                    Text(
                        "Set up User Profile Handles",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editFullName,
                            onValueChange = { editFullName = it },
                            label = { Text("Display Name") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_display_name"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Short Dance Bio") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_bio"),
                            maxLines = 3
                        )

                        OutlinedTextField(
                            value = editSpecialties,
                            onValueChange = { editSpecialties = it },
                            label = { Text("Specialties (comma-separated)") },
                            placeholder = { Text("e.g. Breaking, Locking, Popping") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_specialties"),
                            singleLine = true
                        )

                        Text("External Social Platforms Connect:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = editTikTok,
                            onValueChange = { editTikTok = it },
                            label = { Text("TikTok Link handle") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_tiktok"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editInstagram,
                            onValueChange = { editInstagram = it },
                            label = { Text("Instagram Link handle") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_instagram"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editYouTube,
                            onValueChange = { editYouTube = it },
                            label = { Text("YouTube Link handle") },
                            modifier = Modifier.fillMaxWidth().testTag("edit_youtube"),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editFullName.trim().isNotEmpty()) {
                                viewModel.updateCurrentUserProfile(
                                    fullName = editFullName,
                                    bio = editBio,
                                    specialties = editSpecialties.ifEmpty { "Freestyle Dancer" },
                                    tiktokUrl = editTikTok,
                                    instagramUrl = editInstagram,
                                    youtubeUrl = editYouTube
                                )
                                showEditDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("save_profile_btn")
                    ) {
                        Text("Save Account", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // Social Media Link Redirection Simulator
        if (socialRedirectAlertText != null) {
            AlertDialog(
                onDismissRequest = { socialRedirectAlertText = null },
                title = { Text("Connecting Social Page", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold) },
                text = { Text(socialRedirectAlertText!!) },
                confirmButton = {
                    Button(onClick = { socialRedirectAlertText = null }) {
                        Text("Accept Redirect", color = Color.White)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
fun PortfolioGridItem(submission: DanceSubmission) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .testTag("portfolio_grid_item_${submission.id}"),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Graphical backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = Color(0xFF1E232D))
                drawCircle(color = Color(0xFFFF2B55).copy(alpha = 0.12f), radius = 80f)
            }

            // Bottom title row
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(8.dp)
            ) {
                Text(
                    text = submission.videoTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Likes", tint = Color.Red, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${submission.likesCount}", color = Color.White, fontSize = 9.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Visibility, contentDescription = "Views", tint = Color.White, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${submission.viewsCount}", color = Color.White, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}
