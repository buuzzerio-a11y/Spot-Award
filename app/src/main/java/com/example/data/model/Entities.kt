package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single active profile
    val username: String = "GuestProfessional",
    val email: String = "",
    val technology: String = "Java",
    val experienceLevel: String = "3-5 Years",
    val coins: Int = 120, // Default coins to start
    val currentStreak: Int = 1,
    val maxStreak: Int = 1,
    val totalCorrect: Int = 0,
    val dailyRank: Int = 0,
    val weeklyRank: Int = 0,
    val monthlyRank: Int = 0,
    val lastQuizDatePassed: String = "", // e.g., "2026-06-22"
    val trustScore: Int = 98, // Start with high trust. Deducts on tab-switching/timed-outs.
    val suspiciousTriggers: Int = 0,
    val isLoggedIn: Boolean = false,
    val phoneOtpVerified: Boolean = false,
    val referralCode: String = "SA-REF-TEMP",
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val isOnWaitlist: Boolean = false,
    val password: String = "",
    val skills: String = ""
) : Serializable

@Entity(tableName = "leaderboard_entries")
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val technology: String,
    val username: String,
    val score: Int,                // e.g. 9 for 9/10
    val timeTakenSec: Int,         // completion time
    val submissionTimestamp: Long, // lower is earlier
    val coinsAwarded: Int,
    val rank: Int = 0
) : Serializable

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val technology: String,        // e.g. Java, React, AWS, Salesforce, Appian
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,   // 0=A, 1=B, 2=C, 3=D
    val explanation: String,
    val experienceLevel: String = "Any"
) : Serializable

@Entity(tableName = "redeemable_rewards")
data class RedeemableReward(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val provider: String,
    val coinCost: Int,
    val description: String,
    val sponsorName: String, // Sponsored rewards
    val itemType: String,    // e.g., "Voucher", "Gadget", "Merchandise"
    val isRedeemed: Boolean = false,
    val redeemedCode: String? = null
) : Serializable

@Entity(tableName = "security_audit_logs")
data class SecurityAudit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String, // "TAB_SWITCH", "TIMEOUT", "OTP_BYPASS", "RAPID_SUBMIT"
    val description: String,
    val actionTaken: String // "TRUST_REDUCED", "WARNING", "BAN_PROF"
) : Serializable

@Entity(tableName = "attended_questions_history")
data class AttendedQuestionAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val selectedOptionIndex: Int?, // null if skipped or penalized
    val correctOptionIndex: Int,
    val explanation: String,
    val technology: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
