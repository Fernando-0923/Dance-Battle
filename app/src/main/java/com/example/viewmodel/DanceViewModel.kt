package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.DanceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = DanceRepository(database.danceDao())
    
    // Core database flows initialized inline to prevent initialization-order conflicts
    val allProfiles: StateFlow<List<DancerProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentProfile: StateFlow<DancerProfile?> = repository.currentProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allChallenges: StateFlow<List<Challenge>> = repository.allChallenges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubmissions: StateFlow<List<DanceSubmission>> = repository.allSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBattles: StateFlow<List<Battle>> = repository.allBattles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active direct messaging recipient state
    private val _activeChatUsername = MutableStateFlow<String?>(null)
    val activeChatUsername: StateFlow<String?> = _activeChatUsername.asStateFlow()

    // Message lists updated reactively based on who we are chatting with
    val activeConversationMessages: StateFlow<List<ChatMessage>> = _activeChatUsername
        .combine(currentProfile) { otherUser, self ->
            Pair(otherUser, self)
        }
        .flatMapLatest { pair ->
            val other = pair.first
            val selfUsername = pair.second?.username ?: ""
            if (other != null && selfUsername.isNotEmpty()) {
                repository.getChatMessagesFlow(selfUsername, other)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Trigger dynamic seeding on first boot
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    // Interactive Actions

    fun setActiveChatPartner(username: String?) {
        _activeChatUsername.value = username
    }

    fun updateCurrentUserProfile(
        fullName: String,
        bio: String,
        specialties: String,
        tiktokUrl: String,
        instagramUrl: String,
        youtubeUrl: String
    ) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            val updated = self.copy(
                fullName = fullName,
                bio = bio,
                specialties = specialties,
                tiktokUrl = tiktokUrl,
                instagramUrl = instagramUrl,
                youtubeUrl = youtubeUrl
            )
            repository.updateProfile(updated)
        }
    }

    fun submitDanceClip(challengeId: Int, videoTitle: String, details: String) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            
            // Add submission to Room
            val submission = DanceSubmission(
                challengeId = challengeId,
                creatorUsername = self.username,
                videoTitle = videoTitle,
                videoDetails = details,
                likesCount = 0,
                commentsCount = 0,
                viewsCount = 5 // initial views
            )
            repository.insertSubmission(submission)

            // Reward creator points (+50 points for a routine submission) and update Division
            val newPoints = self.points + 50
            val newDivision = getUpdatedDivision(newPoints)
            repository.updateProfile(self.copy(points = newPoints, division = newDivision))
        }
    }

    fun createNewChallenge(title: String, description: String, trackName: String, difficulty: String) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            val challenge = Challenge(
                title = title,
                description = description,
                trackName = trackName,
                difficulty = difficulty,
                submissionsCount = 0,
                creatorUsername = self.username
            )
            repository.insertChallenge(challenge)

            // Reward points for starting trends
            val newPoints = self.points + 30
            repository.updateProfile(self.copy(points = newPoints, division = getUpdatedDivision(newPoints)))
        }
    }

    fun castVote(battleId: Int, option: String) {
        viewModelScope.launch {
            val self = currentProfile.value
            repository.voteInBattle(battleId, option, self)
        }
    }

    fun likeSubmission(submissionId: Int) {
        viewModelScope.launch {
            repository.incrementLikes(submissionId, 1)
        }
    }

    fun sendTextMessage(receiver: String, text: String) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            val msg = ChatMessage(
                senderUsername = self.username,
                receiverUsername = receiver,
                text = text,
                isChallengeInvite = false
            )
            repository.insertChatMessage(msg)
        }
    }

    fun sendChallengeInvitation(receiver: String, challengeId: Int, challengeTitle: String) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            val inviteMessage = ChatMessage(
                senderUsername = self.username,
                receiverUsername = receiver,
                text = "Challenged you to a Battle in: \"$challengeTitle\"! Accept below.",
                isChallengeInvite = true,
                linkedChallengeId = challengeId,
                challengeAccepted = false
            )
            repository.insertChatMessage(inviteMessage)
        }
    }

    fun acceptBattleChallenge(messageId: Int, challengeId: Int, otherUsername: String) {
        viewModelScope.launch {
            val self = currentProfile.value ?: return@launch
            repository.acceptChallenge(messageId, challengeId, self.username, otherUsername)
        }
    }

    // Helper dynamically assigns standard dance divisions
    private fun getUpdatedDivision(points: Int): String {
        return when {
            points >= 2500 -> "Diamond"
            points >= 1800 -> "Platinum"
            points >= 1100 -> "Gold"
            else -> "Rookie"
        }
    }
}
