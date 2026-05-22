package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DanceDao {
    // Dancer Profiles
    @Query("SELECT * FROM dancer_profiles ORDER BY points DESC")
    fun getAllProfiles(): Flow<List<DancerProfile>>

    @Query("SELECT * FROM dancer_profiles WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentProfileFlow(): Flow<DancerProfile?>

    @Query("SELECT * FROM dancer_profiles WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentProfile(): DancerProfile?

    @Query("SELECT * FROM dancer_profiles WHERE username = :username LIMIT 1")
    suspend fun getProfileByUsername(username: String): DancerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: DancerProfile)

    @Update
    suspend fun updateProfile(profile: DancerProfile)

    // Challenges
    @Query("SELECT * FROM challenges ORDER BY id DESC")
    fun getAllChallenges(): Flow<List<Challenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge): Long

    @Query("UPDATE challenges SET submissionsCount = submissionsCount + 1 WHERE id = :challengeId")
    suspend fun incrementChallengeSubmissions(challengeId: Int)

    // Submissions
    @Query("SELECT * FROM dance_submissions ORDER BY timestamp DESC")
    fun getAllSubmissions(): Flow<List<DanceSubmission>>

    @Query("SELECT * FROM dance_submissions WHERE challengeId = :challengeId ORDER BY timestamp DESC")
    fun getSubmissionsForChallenge(challengeId: Int): Flow<List<DanceSubmission>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: DanceSubmission): Long

    @Query("UPDATE dance_submissions SET likesCount = likesCount + :delta WHERE id = :submissionId")
    suspend fun incrementSubmissionLikes(submissionId: Int, delta: Int)

    // Battles
    @Query("SELECT * FROM battles ORDER BY timestamp DESC")
    fun getAllBattles(): Flow<List<Battle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattle(battle: Battle): Long

    @Update
    suspend fun updateBattle(battle: Battle)

    // Chats
    @Query("""
        SELECT * FROM chat_messages 
        WHERE (senderUsername = :u1 AND receiverUsername = :u2) 
           OR (senderUsername = :u2 AND receiverUsername = :u1) 
        ORDER BY timestamp ASC
    """)
    fun getChatMessagesFlow(u1: String, u2: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllChatMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage): Long

    @Query("UPDATE chat_messages SET challengeAccepted = 1 WHERE id = :messageId")
    suspend fun setChallengeAccepted(messageId: Int)
}
