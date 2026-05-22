package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class DanceRepository(private val danceDao: DanceDao) {

    // Flows for UI
    val allProfiles: Flow<List<DancerProfile>> = danceDao.getAllProfiles()
    val currentProfile: Flow<DancerProfile?> = danceDao.getCurrentProfileFlow()
    val allChallenges: Flow<List<Challenge>> = danceDao.getAllChallenges()
    val allSubmissions: Flow<List<DanceSubmission>> = danceDao.getAllSubmissions()
    val allBattles: Flow<List<Battle>> = danceDao.getAllBattles()

    fun getSubmissionsForChallenge(challengeId: Int): Flow<List<DanceSubmission>> =
        danceDao.getSubmissionsForChallenge(challengeId)

    fun getChatMessagesFlow(u1: String, u2: String): Flow<List<ChatMessage>> =
        danceDao.getChatMessagesFlow(u1, u2)

    fun getAllChatMessagesFlow(): Flow<List<ChatMessage>> =
        danceDao.getAllChatMessagesFlow()

    // Suspend operations for database write
    suspend fun insertProfile(profile: DancerProfile) = danceDao.insertProfile(profile)
    suspend fun updateProfile(profile: DancerProfile) = danceDao.updateProfile(profile)
    suspend fun getProfileByUsername(username: String): DancerProfile? = danceDao.getProfileByUsername(username)

    suspend fun insertChallenge(challenge: Challenge): Int =
        danceDao.insertChallenge(challenge).toInt()

    suspend fun insertSubmission(submission: DanceSubmission): Int {
        val id = danceDao.insertSubmission(submission).toInt()
        danceDao.incrementChallengeSubmissions(submission.challengeId)
        return id
    }

    suspend fun incrementLikes(submissionId: Int, delta: Int) =
        danceDao.incrementSubmissionLikes(submissionId, delta)

    suspend fun insertBattle(battle: Battle): Int =
        danceDao.insertBattle(battle).toInt()

    suspend fun updateBattle(battle: Battle) =
        danceDao.updateBattle(battle)

    suspend fun voteInBattle(battleId: Int, option: String, userProfile: DancerProfile?) {
        val battlesList = danceDao.getAllBattles().firstOrNull() ?: return
        val battle = battlesList.find { it.id == battleId } ?: return
        
        if (battle.userVotedFor != null) return // Already voted
        
        val updatedVotesA = if (option == "A") battle.votesA + 1 else battle.votesA
        val updatedVotesB = if (option == "B") battle.votesB + 1 else battle.votesB
        
        val updatedBattle = battle.copy(
            votesA = updatedVotesA,
            votesB = updatedVotesB,
            userVotedFor = option
        )
        danceDao.updateBattle(updatedBattle)

        // Increment user points slightly for participating in voting
        userProfile?.let {
            danceDao.updateProfile(it.copy(points = it.points + 10))
        }
    }

    suspend fun insertChatMessage(message: ChatMessage): Int =
        danceDao.insertChatMessage(message).toInt()

    suspend fun acceptChallenge(messageId: Int, challengeId: Int, selfUsername: String, otherUsername: String) {
        danceDao.setChallengeAccepted(messageId)
        
        // Setup a mutual battle for this challenge
        val battlesList = danceDao.getAllBattles().firstOrNull() ?: emptyList()
        val challengeList = danceDao.getAllChallenges().firstOrNull() ?: emptyList()
        val chal = challengeList.find { it.id == challengeId }
        val title = chal?.title ?: "Clash"
        val genre = chal?.difficulty ?: "Hip Hop"

        val newBattle = Battle(
            title = "Challenge: $title",
            genre = genre,
            dancerAUsername = selfUsername,
            dancerBUsername = otherUsername,
            pointsStake = 150,
            votesA = 0,
            votesB = 0,
            status = "ACTIVE"
        )
        danceDao.insertBattle(newBattle)

        // Send a system chat notification
        val notification = ChatMessage(
            senderUsername = selfUsername,
            receiverUsername = otherUsername,
            text = "Accepted battle challenge! The battle is now LIVE.",
            isChallengeInvite = false
        )
        danceDao.insertChatMessage(notification)
    }

    // Pre-seed Database
    suspend fun checkAndSeedDatabase() {
        // 1. Check if we already have profiles loaded
        val existingProfiles = danceDao.getAllProfiles().firstOrNull() ?: emptyList()
        if (existingProfiles.isNotEmpty()) return // Already seeded!

        // Seed Profiles
        val me = DancerProfile(
            username = "@spin_master",
            fullName = "Alex Rivera",
            bio = "Locking enthusiast and breakdance explorer. Mixing street funk with classical lines.",
            specialties = "Hip-Hop, Locking, Breaking",
            tiktokUrl = "tiktok.com/@spin_master_dance",
            instagramUrl = "instagram.com/alex_spins",
            youtubeUrl = "youtube.com/c/AlexRiveraDance",
            followersCount = 1250,
            points = 800,
            division = "Ruby",
            isCurrentUser = true
        )
        danceDao.insertProfile(me)

        val shari = DancerProfile(
            username = "@bgirl_shari",
            fullName = "Shari Tanaka",
            bio = "Headspins, flares, and frozen locks. Red Bull BC One finalist competing representing Tokyo.",
            specialties = "Breaking, Windmills, Freezes",
            tiktokUrl = "tiktok.com/@bgirl_shari_tokyo",
            instagramUrl = "instagram.com/bgirl_shari",
            youtubeUrl = "youtube.com/bgirl_shari_spins",
            followersCount = 14200,
            points = 2855,
            division = "Diamond"
        )
        danceDao.insertProfile(shari)

        val jay = DancerProfile(
            username = "@popper_jay",
            fullName = "Jay Martinez",
            bio = "Boom-clap-pop. Creating illusions using mechanical animation & slow-mo waving.",
            specialties = "Popping, Animation Styles, Waving",
            tiktokUrl = "tiktok.com/@popper_jay_illusions",
            instagramUrl = "instagram.com/popper_jay_",
            youtubeUrl = "youtube.com/popper_jay_tutorials",
            followersCount = 9800,
            points = 2420,
            division = "Platinum"
        )
        danceDao.insertProfile(jay)

        val beast = DancerProfile(
            username = "@lil_beast_krump",
            fullName = "Marcus Vance",
            bio = "Raw energy from the underground. Buck face and heavy impact steps. Representing LA Krumpers.",
            specialties = "Krump, Chest Pops, Stomps",
            tiktokUrl = "tiktok.com/@lil_beast_krump_la",
            instagramUrl = "instagram.com/marcus_beast_krump",
            youtubeUrl = "youtube.com/lil_beast_raw",
            followersCount = 11000,
            points = 2790,
            division = "Diamond"
        )
        danceDao.insertProfile(beast)

        val queen = DancerProfile(
            username = "@salsa_queen",
            fullName = "Elena Gomez",
            bio = "Infusing Latin rhythm with high-octane hip-hop. Spanning styles from Havana to NY.",
            specialties = "Salsa Fusion, Commercial Hip-Hop",
            tiktokUrl = "tiktok.com/@salsa_queen_grooves",
            instagramUrl = "instagram.com/elena_gomez_salsa",
            youtubeUrl = "youtube.com/elena_salsa_street",
            followersCount = 6400,
            points = 1950,
            division = "Gold"
        )
        danceDao.insertProfile(queen)

        val jack = DancerProfile(
            username = "@locking_jack",
            fullName = "Jack Fletcher",
            bio = "Keeping the funky 70s spirit alive! Continuous split drops and wrist rolls.",
            specialties = "Locking, Funky Steps, Popping",
            tiktokUrl = "tiktok.com/@locking_jack_splits",
            instagramUrl = "instagram.com/jack_locks",
            youtubeUrl = "youtube.com/locking_jack_funky",
            followersCount = 3200,
            points = 1420,
            division = "Rookie"
        )
        danceDao.insertProfile(jack)

        // Seed Challenges (IDs 1, 2, 3)
        val challenge1 = Challenge(
            title = "Electric Slide 2.0 Isolation",
            description = "Ditch the standard wedding slide. Inject hard mechanical joints, popping waves, and street locking isolations. Sync with Funkadelic Electro Bassline!",
            trackName = "Funkadelic Electro Bassline (95 BPM)",
            difficulty = "Medium",
            submissionsCount = 3,
            creatorUsername = "@popper_jay"
        )
        val c1Id = danceDao.insertChallenge(challenge1).toInt()

        val challenge2 = Challenge(
            title = "Triple-Freeze Signature Combo",
            description = "Incorporate three contrasting freeze layers in sequence (e.g. baby freeze -> airchair -> elbow freeze). Each must hold solid for 2 full seconds!",
            trackName = "Retro Breakbeat Breakout (120 BPM)",
            difficulty = "Expert",
            submissionsCount = 2,
            creatorUsername = "@bgirl_shari"
        )
        val c2Id = danceDao.insertChallenge(challenge2).toInt()

        val challenge3 = Challenge(
            title = "Salsa Street Sync",
            description = "Combine classic fast Cuban Salsa salsa step-overs with sudden low hip-hop locks on the 4th syncopated beat. High energy required!",
            trackName = "Street Salsa Bravas (105 BPM)",
            difficulty = "Hard",
            submissionsCount = 1,
            creatorUsername = "@salsa_queen"
        )
        val c3Id = danceDao.insertChallenge(challenge3).toInt()

        // Seed Submissions
        val sub1 = DanceSubmission(
            challengeId = c1Id,
            creatorUsername = "@popper_jay",
            videoTitle = "Robotic Electric Slide Lock",
            videoDetails = "Testing my neck isolations on the first cross-step, then fully locking the shoulder grid during the slide. Hit that pop!",
            likesCount = 345,
            commentsCount = 24,
            viewsCount = 1200
        )
        danceDao.insertSubmission(sub1)

        val sub2 = DanceSubmission(
            challengeId = c1Id,
            creatorUsername = "@locking_jack",
            videoTitle = "Funkified Slide Sequence",
            videoDetails = "Wrist rolls during the backward step-overs and deep knee drops on the slide. Funk elements only!",
            likesCount = 142,
            commentsCount = 12,
            viewsCount = 680
        )
        danceDao.insertSubmission(sub2)

        val sub3 = DanceSubmission(
            challengeId = c2Id,
            creatorUsername = "@bgirl_shari",
            videoTitle = "Shoulder to Hollowback Signature",
            videoDetails = "Standard handglide entry into flat shoulder freeze, popping into a hollowback transition. Locked it down!",
            likesCount = 582,
            commentsCount = 47,
            viewsCount = 2500
        )
        danceDao.insertSubmission(sub3)

        val sub4 = DanceSubmission(
            challengeId = c2Id,
            creatorUsername = "@lil_beast_krump",
            videoTitle = "Aggressive Krump Freeze Hack",
            videoDetails = "Instead of standard break freezes, doing high-stance arm locks and muscular chest isolations held in static pose. Buck logic!",
            likesCount = 492,
            commentsCount = 38,
            viewsCount = 1800
        )
        danceDao.insertSubmission(sub4)

        val sub5 = DanceSubmission(
            challengeId = c3Id,
            creatorUsername = "@salsa_queen",
            videoTitle = "Havana Salsa Street Spin",
            videoDetails = "Triple spin into low hip-hop lock on the clave rhythm. Let's see you try this timing!",
            likesCount = 312,
            commentsCount = 19,
            viewsCount = 952
        )
        danceDao.insertSubmission(sub5)

        // Seed Battles
        val battle1 = Battle(
            title = "Pro Break Freeze Face-Off",
            genre = "Breaking",
            dancerAUsername = "@bgirl_shari",
            dancerBUsername = "@lil_beast_krump",
            pointsStake = 200,
            votesA = 340,
            votesB = 295,
            status = "ACTIVE"
        )
        danceDao.insertBattle(battle1)

        val battle2 = Battle(
            title = "Slide Illusion Clash",
            genre = "Popping",
            dancerAUsername = "@popper_jay",
            dancerBUsername = "@locking_jack",
            pointsStake = 150,
            votesA = 210,
            votesB = 145,
            status = "ACTIVE"
        )
        danceDao.insertBattle(battle2)

        // Closed Battle
        val battle3 = Battle(
            title = "Latin Fusion Groove",
            genre = "Salsa Fusion",
            dancerAUsername = "@salsa_queen",
            dancerBUsername = "@popper_jay",
            pointsStake = 100,
            votesA = 480,
            votesB = 512,
            status = "COMPLETED",
            winnerUsername = "@popper_jay"
        )
        danceDao.insertBattle(battle3)

        // Seed chats with messages
        // Me and @bgirl_shari
        val msg1 = ChatMessage(
            senderUsername = "@bgirl_shari",
            receiverUsername = "@spin_master",
            text = "Yo Alex! Loved your locking clip in the feed. The transition to the floor was tight."
        )
        danceDao.insertChatMessage(msg1)

        val msg2 = ChatMessage(
            senderUsername = "@spin_master",
            receiverUsername = "@bgirl_shari",
            text = "Thanks Shari! That means a lot. I'm trying to practice my freezes. Any advice?"
        )
        danceDao.insertChatMessage(msg2)

        val msg3 = ChatMessage(
            senderUsername = "@bgirl_shari",
            receiverUsername = "@spin_master",
            text = "Focus on your shoulder platform. Try to hold a solid headstand first. I sent you a friendly battle invite so we can compare combos!"
        )
        danceDao.insertChatMessage(msg3)

        val msg4 = ChatMessage(
            senderUsername = "@bgirl_shari",
            receiverUsername = "@spin_master",
            text = "Let's push our freezes to the limits! Do you accept?",
            isChallengeInvite = true,
            linkedChallengeId = c2Id
        )
        danceDao.insertChatMessage(msg4)

        // Me and @popper_jay
        val msg5 = ChatMessage(
            senderUsername = "@popper_jay",
            receiverUsername = "@spin_master",
            text = "Hey Alex! Wanna collab on an Electric Slide dance-off next week?"
        )
        danceDao.insertChatMessage(msg5)

        val msg6 = ChatMessage(
            senderUsername = "@spin_master",
            receiverUsername = "@popper_jay",
            text = "Definitely! Robotic slides are perfect for this track."
        )
        danceDao.insertChatMessage(msg6)
    }
}
