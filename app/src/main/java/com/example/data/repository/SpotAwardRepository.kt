package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class SpotAwardRepository(private val database: AppDatabase) {

    private val profileDao = database.userProfileDao()
    private val questionDao = database.quizQuestionDao()
    private val leaderboardDao = database.leaderboardDao()
    private val rewardStoreDao = database.rewardStoreDao()
    private val auditDao = database.securityAuditDao()

    // PROFILE
    val profileFlow: Flow<UserProfile?> = profileDao.getProfileFlow()

    suspend fun getProfileDirect(): UserProfile? = profileDao.getProfileDirect()

    suspend fun saveProfile(profile: UserProfile) {
        profileDao.updateProfile(profile)
    }

    suspend fun updateCoins(newCoins: Int) {
        profileDao.updateCoins(newCoins)
    }

    suspend fun updateTrustScore(newScore: Int) {
        profileDao.updateTrustScore(newScore)
    }

    // QUESTIONS
    suspend fun getQuestionsForTech(tech: String): List<QuizQuestion> {
        return questionDao.getQuestionsByTech(tech)
    }

    suspend fun getAllQuestions(): List<QuizQuestion> {
        return questionDao.getAllQuestions()
    }

    suspend fun insertQuestion(q: QuizQuestion) {
        questionDao.insertQuestion(q)
    }

    suspend fun deleteQuestionById(id: Int) {
        questionDao.deleteQuestionById(id)
    }

    // LEADERBOARD
    fun getLeaderboardByTech(tech: String): Flow<List<LeaderboardEntry>> {
        return leaderboardDao.getLeaderboardByTech(tech)
    }

    suspend fun submitQuizResult(
        username: String,
        tech: String,
        score: Int,
        timeTakenSec: Int,
        coinsEarned: Int
    ) {
        // Create an entry
        val entry = LeaderboardEntry(
            technology = tech,
            username = username,
            score = score,
            timeTakenSec = timeTakenSec,
            submissionTimestamp = System.currentTimeMillis(),
            coinsAwarded = coinsEarned
        )
        leaderboardDao.insertLeaderboardEntry(entry)

        // Award coins directly to profile
        val profile = profileDao.getProfileDirect()
        if (profile != null) {
            val updatedCoins = profile.coins + coinsEarned
            val updatedStreak = if (profile.lastQuizDatePassed != "") {
                // If they did it already today, keep streak, but actually this runs on quiz finish,
                // and users only take quiz once a day. Let's increment streak.
                profile.currentStreak + 1
            } else {
                profile.currentStreak
            }
            val bestStreak = maxOf(profile.maxStreak, updatedStreak)
            val totalCorr = profile.totalCorrect + score

            profileDao.updateProfile(
                profile.copy(
                    coins = updatedCoins,
                    currentStreak = updatedStreak,
                    maxStreak = bestStreak,
                    totalCorrect = totalCorr,
                    lastQuizDatePassed = SimpleDateFormatter.getCurrentDateString()
                )
            )
        }
    }

    // REWARD STORE
    val allRewardsFlow: Flow<List<RedeemableReward>> = rewardStoreDao.getAllRewardsFlow()

    suspend fun redeemReward(rewardId: Int): Boolean {
        val profile = profileDao.getProfileDirect() ?: return false
        val rewards = rewardStoreDao.getAllRewardsFlow().firstOrNull() ?: return false
        val targetReward = rewards.find { it.id == rewardId } ?: return false

        if (profile.coins >= targetReward.coinCost && !targetReward.isRedeemed) {
            val newCoins = profile.coins - targetReward.coinCost
            val generatedCode = "VCH-" + targetReward.title.substring(0, 3).uppercase() + "-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            
            // Deduct coins & update profile
            profileDao.updateProfile(profile.copy(coins = newCoins))
            // Record redeemed item code
            rewardStoreDao.redeemReward(rewardId, generatedCode)
            
            // Audit log this redeem
            insertAudit(
                SecurityAudit(
                    eventType = "REWARD_REDEEM",
                    description = "Redeemed ${targetReward.title} for ${targetReward.coinCost} coins",
                    actionTaken = "COINS_DEDUCTED"
                )
            )
            return true
        }
        return false
    }

    // AUDITS
    val allAudits: Flow<List<SecurityAudit>> = auditDao.getAllAuditsFlow()

    suspend fun insertAudit(audit: SecurityAudit) {
        auditDao.insertAudit(audit)
        
        // Deduct trust score if bad action
        if (audit.eventType == "TAB_SWITCH" || audit.eventType == "TIMEOUT") {
            val profile = profileDao.getProfileDirect()
            if (profile != null) {
                val newTrust = maxOf(30, profile.trustScore - 15) // Reduce but not below 30
                profileDao.updateProfile(profile.copy(trustScore = newTrust))
            }
        }
    }

    // ATTENDED QUESTIONS HISTORY
    private val attendedQuestionDao = database.attendedQuestionDao()

    val allHistoryLogsFlow: Flow<List<AttendedQuestionAttempt>> = attendedQuestionDao.getAllHistoryFlow()

    fun getHistorySinceFlow(sinceEpoch: Long): Flow<List<AttendedQuestionAttempt>> {
        return attendedQuestionDao.getHistorySinceFlow(sinceEpoch)
    }

    suspend fun insertAttendedQuestions(attempts: List<AttendedQuestionAttempt>) {
        attendedQuestionDao.insertAttendedQuestions(attempts)
    }
}

object SimpleDateFormatter {
    fun getCurrentDateString(): String {
        // Simple mock of date representing day (e.g. 2026-06-22)
        val ms = java.util.Calendar.getInstance()
        val year = ms.get(java.util.Calendar.YEAR)
        val month = ms.get(java.util.Calendar.MONTH) + 1
        val day = ms.get(java.util.Calendar.DAY_OF_MONTH)
        return String.format("%04d-%02d-%02d", year, month, day)
    }
}
