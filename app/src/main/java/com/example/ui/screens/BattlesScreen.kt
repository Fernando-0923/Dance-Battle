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
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Battle
import com.example.data.database.DancerProfile
import com.example.viewmodel.DanceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattlesScreen(
    viewModel: DanceViewModel,
    onNavigateToLiveStream: () -> Unit,
    onNavigateToProfile: (String) -> Unit
) {
    val battles by viewModel.allBattles.collectAsState()
    val profiles by viewModel.allProfiles.collectAsState()

    var showActiveTab by remember { mutableStateOf(true) }

    val activeBattles = battles.filter { it.status == "ACTIVE" }
    val completedBattles = battles.filter { it.status == "COMPLETED" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Live Stream Banner Ad
                LiveBattlePromoBanner(onClick = onNavigateToLiveStream)
                
                // Tabs selection
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showActiveTab = true }
                            .padding(vertical = 12.dp)
                            .background(
                                if (showActiveTab) MaterialTheme.colorScheme.surfaceVariant
                                else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "🔥 LIVE CLASHES (${activeBattles.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (showActiveTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showActiveTab = false }
                            .padding(vertical = 12.dp)
                            .background(
                                if (!showActiveTab) MaterialTheme.colorScheme.surfaceVariant
                                else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "🏆 RECENT DECISIONS (${completedBattles.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (!showActiveTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("battles_screen")
        ) {
            val listToDisplay = if (showActiveTab) activeBattles else completedBattles

            if (listToDisplay.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (showActiveTab) "No active battles. Propose a battle via direct messaging!" else "No battles completed yet.",
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(listToDisplay) { battle ->
                        val profileA = profiles.find { it.username == battle.dancerAUsername }
                        val profileB = profiles.find { it.username == battle.dancerBUsername }

                        BattleItemCard(
                            battle = battle,
                            profileA = profileA,
                            profileB = profileB,
                            onVoteA = { viewModel.castVote(battle.id, "A") },
                            onVoteB = { viewModel.castVote(battle.id, "B") },
                            onDancerClick = onNavigateToProfile
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveBattlePromoBanner(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFF2B55), Color(0xFF8A2BE2))
                )
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 16.dp)
            .testTag("live_battle_promo")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color.Red, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("LIVE NOW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Tokyo vs LA Street Showdown", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Join live commentary & pump the Hype Meters!", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                }
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = "Join Live", tint = Color.White)
        }
    }
}

@Composable
fun BattleItemCard(
    battle: Battle,
    profileA: DancerProfile?,
    profileB: DancerProfile?,
    onVoteA: () -> Unit,
    onVoteB: () -> Unit,
    onDancerClick: (String) -> Unit
) {
    val totalVotes = battle.votesA + battle.votesB
    val pctA = if (totalVotes == 0) 50f else (battle.votesA.toFloat() / totalVotes * 100)
    val pctB = if (totalVotes == 0) 50f else (battle.votesB.toFloat() / totalVotes * 100)

    val animatedPctA by animateFloatAsState(
        targetValue = pctA,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "percentageA"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("battle_card_${battle.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        battle.genre.uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = "Stake",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${battle.pointsStake} Points Stake",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                battle.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Split Comparison Stage (Left VS Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            ) {
                // Dancer A Half Frame
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onDancerClick(battle.dancerAUsername) }
                ) {
                    SimulatedVideoHalfFrame(seed = battle.id, name = "A")
                    // Overlay Details
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            battle.dancerAUsername,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profileA?.division ?: "Rookie",
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Split VS Tag Divider
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "VS",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp
                    )
                }

                // Dancer B Half Frame
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onDancerClick(battle.dancerBUsername) }
                ) {
                    SimulatedVideoHalfFrame(seed = battle.id, name = "B")
                    // Overlay Details
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            battle.dancerBUsername,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = profileB?.division ?: "Rookie",
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Voting Status meters
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${"%.0f".format(animatedPctA)}% (${battle.votesA} votes)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "${"%.0f".format(100f - animatedPctA)}% (${battle.votesB} votes)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Dual Progress Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(animatedPctA.coerceAtLeast(1f))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight((100f - animatedPctA).coerceAtLeast(1f))
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action interactive buttons (Only if ACTIVE)
            if (battle.status == "ACTIVE") {
                if (battle.userVotedFor == null) {
                    // Voting Triggers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onVoteA,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vote_btn_a_${battle.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
                        ) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Vote A", tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Support A", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onVoteB,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vote_btn_b_${battle.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f))
                        ) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Vote B", tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Support B", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Already voted confirmation lock
                    val optedA = battle.userVotedFor == "A"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Voted",
                                tint = if (optedA) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Voted for Dancer ${if (optedA) "A" else "B"} (+10 rep awarded) ✅",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                // COMPLETED Match - winner announced
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val winner = battle.winnerUsername ?: "Tied"
                    Text(
                        text = "🏆 DECIDED: WINNER IS $winner",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatedVideoHalfFrame(seed: Int, name: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        // Select base color
        val tone = if (name == "A") Color(0xFF220F16) else Color(0xFF0C1B2A)
        drawRect(color = tone)

        // Draw structural rings
        drawCircle(
            color = if (name == "A") Color(0xFFFF2B55).copy(alpha = 0.15f) else Color(0xFF00F0FF).copy(alpha = 0.15f),
            radius = width * 0.45f,
            center = androidx.compose.ui.geometry.Offset(width / 2, height / 2)
        )

        // Wave lines representing energy
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, height * 0.5f)
            quadraticTo(width * 0.3f, height * 0.3f, width * 0.6f, height * 0.7f)
            quadraticTo(width * 0.8f, height * 0.8f, width, height * 0.5f)
        }
        drawPath(
            path = path,
            color = if (name == "A") Color(0xFFFF2B55).copy(alpha = 0.3f) else Color(0xFF00F0FF).copy(alpha = 0.3f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
        )
    }
}
