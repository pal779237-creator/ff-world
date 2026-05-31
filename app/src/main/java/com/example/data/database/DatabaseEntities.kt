package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val username: String,
    val freeFireUid: String,
    val profilePic: String,
    val walletBalance: Double,
    val matchCount: Int,
    val kills: Int,
    val earnings: Double,
    val referralCode: String,
    val referredBy: String?,
    val isLoggedIn: Boolean = false,
    val isBanned: Boolean = false,
    val rankPoints: Int = 100, // Starts at Bronze (100)
    val isSubscribed: Boolean = false
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val entryFee: Double,
    val prizePool: Double,
    val mapType: String, // Bermuda, Clash Squad, Purgatory, Kalahari
    val dateTimeEpoch: Long, // Countdown start timestamp
    val totalSlots: Int,
    val joinedSlots: Int,
    val matchType: String, // Solo, Duo, Squad
    val roomId: String?,
    val roomPassword: String?,
    val status: String, // "UPCOMING", "ONGOING", "COMPLETED"
    val winnerUid: String?,
    val winnerUsername: String?,
    val gameVersion: String = "Free Fire Max"
)

@Entity(tableName = "participants")
data class TournamentParticipantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tournamentId: Int,
    val userUid: String,
    val username: String,
    val freeFireUid: String,
    val slotAllocated: String, // e.g. "Slot 14"
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userUid: String,
    val amount: Double,
    val type: String, // "ADD_MONEY", "ENTRY_FEE", "WINNINGS", "REFERRAL_BONUS", "DAILY_REWARD", "WITHDRAW"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val utr: String? = null
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userUid: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "screenshot_verifications")
data class ScreenshotVerificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tournamentId: Int,
    val userUid: String,
    val username: String,
    val screenshotUri: String, // simulated local path or file descriptor
    val kills: Int,
    val position: Int,
    val status: String, // "PENDING", "APPROVED", "REJECTED"
    val submittedAt: Long = System.currentTimeMillis()
)
