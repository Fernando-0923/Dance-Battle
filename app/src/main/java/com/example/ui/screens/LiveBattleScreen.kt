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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.DanceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveBattleScreen(
    viewModel: DanceViewModel,
    onNavigateBack: () -> Unit
) {
    val currentProfile by viewModel.currentProfile.collectAsState()

    var hypePercent by remember { mutableStateOf(50f) }
    var viewersCount by remember { mutableStateOf(2450) }
    var showReviewSummary by remember { mutableStateOf(false) }

    // Floating reaction elements
    var reactionsList = remember { mutableStateListOf<ReactionParticle>() }
    var chatsList = remember { mutableStateListOf<Pair<String, String>>() }
    var userChatText by remember { mutableStateOf("") }
    val chatsLazyState = rememberLazyListState()

    val coroutine = rememberCoroutineScope()

    // Prepopulate some initial chats
    LaunchedEffect(Unit) {
        chatsList.add("@bgirl_shari" to "Let's work this floor!")
        chatsList.add("@lil_beast_krump" to "LA energy active! Let's go")
        chatsList.add("@locking_jack" to "That wrist lock on the intro beat is insane")

        // Periodically spawn artificial audience critiques/chats
        val audienceHandles = listOf("@b_boy_spin", "@hip_hop_sam", "@clover_dancer", "@freestyle_k", "@stage_lights", "@tempo_queen")
        val audiencePhrases = listOf(
            "OMG that transition was crazy!!",
            "Vote for Shari's headspin!",
            "Krump energy is off the charts today",
            "This beat is so heavy, what track is this?",
            "Look at those wrist rotations, clean!!",
            "LA style winning this round easily",
            "Flame flame flame emoji limit broke",
            "PUMP THE HYPE METER!!! 🔥"
        )

        while (!showReviewSummary) {
            delay(2000 + Random.nextLong(2000))
            val handle = audienceHandles.random()
            val text = audiencePhrases.random()
            chatsList.add(handle to text)
            viewersCount += Random.nextInt(5) - 2

            // Auto scroll chat to bottom
            if (chatsList.size > 25) chatsList.removeAt(0)
            coroutine.launch {
                chatsLazyState.animateScrollToItem(chatsList.size - 1)
            }

            // Slowly decrease hype back to 50% to maintain challenge feel
            if (hypePercent > 50f) {
                hypePercent = (hypePercent - 1.5f).coerceAtLeast(50f)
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
                .testTag("live_screen")
        ) {
            if (!showReviewSummary) {
                // Split Screen Video Stream Canvas
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Dancer Block (Shari)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        SimulatedLiveDancerStream(seed = 10, dancerName = "@bgirl_shari")
                        
                        // Top info badge
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .background(Color.Red, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE SHOWCASE A", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Bottom Dancer Block (Beast)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        SimulatedLiveDancerStream(seed = 25, dancerName = "@lil_beast_krump")
                        
                        // Bottom info badge
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE SHOWCASE B", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Render floating aesthetic reactions
                Box(modifier = Modifier.fillMaxSize()) {
                    reactionsList.forEach { reaction ->
                        FloatingReactionBubble(reaction = reaction)
                    }
                }

                // Top Status HUD (Hype progress bar + viewers)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent),
                                startY = 10f
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color.Red, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "REAL-TIME DUEL",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Filled.Group, contentDescription = "Viewers", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "$viewersCount viewers",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { showReviewSummary = true },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Leave", tint = Color.White)
                        }
                    }

                    // Hype meter gauge bar (A vs B)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("HYPE LEVEL: ${hypePercent.toInt()}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("AUDIENCE BOOST", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        LinearProgressIndicator(
                            progress = { hypePercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Bottom Interface: Floating Chat List & Message Sender Input
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f)),
                                startY = 10f
                            )
                        )
                        .padding(bottom = 12.dp, start = 16.dp, end = 16.dp, top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chat ticker
                    LazyColumn(
                        state = chatsLazyState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(chatsList) { chat ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    chat.first,
                                    color = if (chat.first.startsWith("@bgirl")) Color.Red else MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                                Text(
                                    chat.second,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Input & Hype tap actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = userChatText,
                            onValueChange = { userChatText = it },
                            placeholder = { Text("Comment live...", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_chat_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Submit comment
                        IconButton(
                            onClick = {
                                if (userChatText.isNotEmpty()) {
                                    chatsList.add((currentProfile?.username ?: "@spin_master") to userChatText)
                                    userChatText = ""
                                    coroutine.launch {
                                        chatsLazyState.animateScrollToItem(chatsList.size - 1)
                                    }
                                }
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Pump hype trigger button (Fires floating actions)
                        Button(
                            onClick = {
                                isRecordingBlock {
                                    hypePercent = (hypePercent + 4.5f).coerceAtMost(100f)
                                    
                                    // Generate a random reaction ticker
                                    val symbols = listOf("🔥", "❤️", "🚀", "💥", "👑")
                                    val num = Random.nextInt(3) + 2
                                    for (i in 0 until num) {
                                        reactionsList.add(
                                            ReactionParticle(
                                                symbol = symbols.random(),
                                                startX = Random.nextInt(200) + 150f,
                                                startY = 600f,
                                                duration = Random.nextInt(800) + 700
                                            )
                                        )
                                    }
                                    
                                    // Clear stale particles to optimize performance
                                    if (reactionsList.size > 30) {
                                        reactionsList.removeRange(0, 10)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("hype_circle_pump"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Filled.FlashOn, contentDescription = "Pump Hype", tint = Color.Black)
                        }
                    }
                }
            } else {
                // Live Stream Summary Review Overlay
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "🔥 Live Battle Completed!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Excellent presence! The community active feedback gave you unmatched exposure.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("New Live Followers:", fontWeight = FontWeight.Bold)
                                Text("+125 Followers", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Reputation Gained:", fontWeight = FontWeight.Bold)
                                Text("+80 Points", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Dual Stream Peak Viewers:", fontWeight = FontWeight.Bold)
                                Text("${viewersCount} Peak", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Button(
                        onClick = {
                            showReviewSummary = false
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("exit_live_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Return to Duel Deck", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedLiveDancerStream(seed: Int, dancerName: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "duel_lights")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = Math.PI.toFloat() * 2f,
        animationSpec = infiniteRepeatable(tween(2000 + seed * 100), repeatMode = RepeatMode.Restart),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Dark stage color
        val bgColor = if (seed % 2 == 0) Color(0xFF140D1B) else Color(0xFF0C141E)
        drawRect(color = bgColor)

        // Spotlight
        val spotlightCenter = width / 2 + sin(phase) * 120f
        val spotlightColor = if (seed % 2 == 0) Color(0xFFFF2B55).copy(alpha = 0.12f) else Color(0xFF00F0FF).copy(alpha = 0.12f)
        drawCircle(
            color = spotlightColor,
            radius = 160f,
            center = androidx.compose.ui.geometry.Offset(spotlightCenter, height / 2)
        )

        // Draw simple abstract dancing shapes representing rhythmic flow
        val pathOfPower = androidx.compose.ui.graphics.Path().apply {
            moveTo(spotlightCenter - 30f, height / 2 + 30f)
            lineTo(spotlightCenter + sin(phase * 2f) * 20f, height / 2 - 30f)
            lineTo(spotlightCenter + 30f, height / 2 + 50f)
        }
        drawPath(
            path = pathOfPower,
            color = if (seed % 2 == 0) Color(0xFFFF2B55).copy(alpha = 0.5f) else Color(0xFF00F0FF).copy(alpha = 0.5f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
        )

        // Overlay text handle label
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = 40f,
            center = androidx.compose.ui.geometry.Offset(spotlightCenter, height / 2 - 30f)
        )
    }

    // Overlay handle string
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(dancerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

// Float reactions simulator
data class ReactionParticle(
    val symbol: String,
    val startX: Float,
    val startY: Float,
    val duration: Int
)

@Composable
fun FloatingReactionBubble(reaction: ReactionParticle) {
    val transitionState = remember { MutableTransitionState(false).apply { targetState = true } }
    
    val heightAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Float upwards
        heightAnim.animateTo(
            targetValue = -350f,
            animationSpec = tween(reaction.duration, easing = LinearOutSlowInEasing)
        )
    }

    LaunchedEffect(Unit) {
        // Fade out
        delay((reaction.duration * 0.6f).toLong())
        alphaAnim.animateTo(0f, animationSpec = tween((reaction.duration * 0.4f).toInt()))
    }

    Box(
        modifier = Modifier
            .offset(x = reaction.startX.dp, y = (reaction.startY + heightAnim.value).dp)
            .background(Color.Transparent)
    ) {
        Text(
            text = reaction.symbol,
            fontSize = 24.sp,
            modifier = Modifier.alpha(alphaAnim.value)
        )
    }
}

inline fun isRecordingBlock(block: () -> Unit) {
    block()
}
