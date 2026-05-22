package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dancer_profiles")
data class DancerProfile(
    @PrimaryKey val username: String, // e.g., "@b_girl_storm"
    val fullName: String,
    val bio: String,
    val specialties: String, // comma-separated e.g., "Breaking, Popping, Hip-Hop"
    val tiktokUrl: String,
    val instagramUrl: String,
    val youtubeUrl: String,
    val followersCount: Int,
    val points: Int,
    val division: String, // "Diamond", "Platinum", "Gold", "Rookie"
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val trackName: String,
    val difficulty: String, // "Expert", "Medium", "Easy"
    val submissionsCount: Int,
    val creatorUsername: String
)

@Entity(tableName = "dance_submissions")
data class DanceSubmission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val challengeId: Int,
    val creatorUsername: String,
    val videoTitle: String,
    val videoDetails: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val viewsCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "battles")
data class Battle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val genre: String,
    val dancerAUsername: String,
    val dancerBUsername: String,
    val pointsStake: Int = 150,
    val votesA: Int = 0,
    val votesB: Int = 0,
    val status: String = "ACTIVE", // "ACTIVE", "COMPLETED"
    val winnerUsername: String? = null,
    val userVotedFor: String? = null, // "A" or "B" or null
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderUsername: String,
    val receiverUsername: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isChallengeInvite: Boolean = false,
    val linkedChallengeId: Int? = null,
    val challengeAccepted: Boolean = false
)
