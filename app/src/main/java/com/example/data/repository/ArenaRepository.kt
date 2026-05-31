package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

sealed class JoinResult {
    object Success : JoinResult()
    object InsufficientFunds : JoinResult()
    object TournamentFull : JoinResult()
    object AlreadyJoined : JoinResult()
    object UserBanned : JoinResult()
    data class Error(val message: String) : JoinResult()
}

class ArenaRepository(
    private val userDao: UserDao,
    private val tournamentDao: TournamentDao,
    private val participantDao: ParticipantDao,
    private val transactionDao: TransactionDao,
    private val notificationDao: NotificationDao,
    private val verificationDao: ScreenshotVerificationDao
) {
    val currentLoggedInUser: Flow<UserEntity?> = userDao.getCurrentLoggedInUser()
    val allTournaments: Flow<List<TournamentEntity>> = tournamentDao.getTournaments()
    val allVerifications: Flow<List<ScreenshotVerificationEntity>> = verificationDao.getAllVerifications()
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    val globalPaymentCount: Flow<Int> = transactionDao.observeSuccessfulPaymentsCount()

    suspend fun getTournamentById(id: Int): Flow<TournamentEntity?> {
        return tournamentDao.getTournamentById(id)
    }

    suspend fun getParticipantsForTournament(tournamentId: Int): Flow<List<TournamentParticipantEntity>> {
        return participantDao.getParticipantsForTournament(tournamentId)
    }

    suspend fun getWalletHistory(userUid: String): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsForUser(userUid)
    }

    suspend fun getUserNotifications(userUid: String): Flow<List<NotificationEntity>> {
        return notificationDao.getNotificationsForUser(userUid)
    }

    suspend fun signInOrSignUp(
        uid: String,
        email: String,
        username: String,
        freeFireUid: String,
        referredByCode: String?
    ): Boolean {
        // Log out any currently logged-in user
        val currentUser = userDao.getCurrentLoggedInUserSync()
        if (currentUser != null) {
            userDao.updateUser(currentUser.copy(isLoggedIn = false))
        }

        val existingUser = userDao.getUserSync(uid)
        if (existingUser != null) {
            // Log in existing
            userDao.updateUser(existingUser.copy(isLoggedIn = true))
            return true
        } else {
            // Generate referral code for this user (e.g. USER1234)
            val referralCode = "FF" + username.take(4).uppercase() + (1000..9999).random()
            
            // Check referred by
            var walletBalance = 0.0
            
            // Welcome bonus
            walletBalance += 10.0
            
            var referredByUser: UserEntity? = null
            if (!referredByCode.isNullOrBlank()) {
                // Find referrer who owns this code
                val referees = userDao.getAllUsers().firstOrNull() ?: emptyList()
                referredByUser = referees.find { it.referralCode.equals(referredByCode, ignoreCase = true) }
                if (referredByUser != null) {
                    walletBalance += 15.0 // Referral bonus for joining
                }
            }

            val newUser = UserEntity(
                uid = uid,
                username = username,
                freeFireUid = freeFireUid,
                profilePic = "avatar_${(1..5).random()}",
                walletBalance = walletBalance,
                matchCount = 0,
                kills = 0,
                earnings = 0.0,
                referralCode = referralCode,
                referredBy = referredByUser?.username,
                isLoggedIn = true,
                isBanned = false,
                rankPoints = 120 // Start as Bronze II (120)
            )

            userDao.insertUser(newUser)

            // Insert Transactions
            transactionDao.insertTransaction(
                TransactionEntity(
                    userUid = uid,
                    amount = 10.0,
                    type = "DAILY_REWARD",
                    description = "Welcome Registration Bonus"
                )
            )

            if (referredByUser != null) {
                // Reward referrer as well
                val updatedReferrer = referredByUser.copy(
                    walletBalance = referredByUser.walletBalance + 15.0
                )
                userDao.updateUser(updatedReferrer)
                
                transactionDao.insertTransaction(
                    TransactionEntity(
                        userUid = referredByUser.uid,
                        amount = 15.0,
                        type = "REFERRAL_BONUS",
                        description = "Referral Bonus for inviting $username"
                    )
                )

                notificationDao.insertNotification(
                    NotificationEntity(
                        userUid = referredByUser.uid,
                        title = "Referral Reward Credited! 💥",
                        message = "You earned ₹15.00 because $username joined the arena using your referral code."
                    )
                )

                // Join Transaction log for referee
                transactionDao.insertTransaction(
                    TransactionEntity(
                        userUid = uid,
                        amount = 15.0,
                        type = "REFERRAL_BONUS",
                        description = "Referral Bonus for entering code $referredByCode"
                    )
                )
            }

            notificationDao.insertNotification(
                NotificationEntity(
                    userUid = uid,
                    title = "Welcome Combatant! 🎮",
                    message = "Welcome to FireBattle Arena, $username! Get ready to claim your glory. A welcome gift has been added to your wallet."
                )
            )

            return true
        }
    }

    suspend fun logout() {
        val currentUser = userDao.getCurrentLoggedInUserSync()
        if (currentUser != null) {
            userDao.updateUser(currentUser.copy(isLoggedIn = false))
        }
    }

    suspend fun claimDailyReward(): Boolean {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return false
        val uid = currentUser.uid
        
        // Find if user already claimed a daily reward in last 24h
        val transactions = transactionDao.getTransactionsForUser(uid).firstOrNull() ?: emptyList()
        val lastDaily = transactions.find { it.type == "DAILY_REWARD" && it.description.contains("Daily Welcome Reward") }
        if (lastDaily != null && (System.currentTimeMillis() - lastDaily.timestamp) < 24 * 60 * 60 * 1000) {
            return false // Already claimed in past 24 hours
        }

        val rewardAmount = 5.0
        val updatedUser = currentUser.copy(
            walletBalance = currentUser.walletBalance + rewardAmount,
            rankPoints = currentUser.rankPoints + 5 // Free pass to Level ups
        )
        userDao.updateUser(updatedUser)

        transactionDao.insertTransaction(
            TransactionEntity(
                userUid = uid,
                amount = rewardAmount,
                type = "DAILY_REWARD",
                description = "Daily Welcome Reward"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = uid,
                title = "Daily Reward Claimed 💎",
                message = "You received ₹5.00 and +5 Rank Points! Come back tomorrow for more."
            )
        )

        return true
    }

    suspend fun applyPromoCode(code: String): String {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return "Please login first."
        val codeClean = code.trim().uppercase()

        val validPromoCodes = mapOf(
            "FIRE50" to 50.0,
            "BATTLE100" to 100.0,
            "BOOYAH20" to 20.0
        )

        val reward = validPromoCodes[codeClean] ?: return "Invalid Promo Code."

        // Check if already used
        val userTransactions = transactionDao.getTransactionsForUser(currentUser.uid).firstOrNull() ?: emptyList()
        val promoUsed = userTransactions.any { it.description.contains("Promo code: $codeClean") }

        if (promoUsed) {
            return "This promo code is already used."
        }

        val updatedUser = currentUser.copy(
            walletBalance = currentUser.walletBalance + reward
        )
        userDao.updateUser(updatedUser)

        transactionDao.insertTransaction(
            TransactionEntity(
                userUid = currentUser.uid,
                amount = reward,
                type = "ADD_MONEY",
                description = "Applied Promo code: $codeClean"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = currentUser.uid,
                title = "Promo Applied Successfully! 🔥",
                message = "₹$reward.00 cash added to your wallet balance."
            )
        )

        return "Successfully added ₹$reward.00 to your wallet!"
    }

    suspend fun depositMoney(amount: Double): Boolean {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return false
        val updatedUser = currentUser.copy(
            walletBalance = currentUser.walletBalance + amount
        )
        userDao.updateUser(updatedUser)

        transactionDao.insertTransaction(
            TransactionEntity(
                userUid = currentUser.uid,
                amount = amount,
                type = "ADD_MONEY",
                description = "Deposited money via UPI/Razorpay"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = currentUser.uid,
                title = "Wallet Refilled 💳",
                message = "Successfully added ₹$amount.00 cash to your wallet via UPI secure checkout."
            )
        )

        return true
    }

    suspend fun verifyAndDepositSemiAuto(userUid: String, amount: Double, utrCleaned: String): String {
        val user = userDao.getUserSync(userUid) ?: return "User not found."
        
        // 1. Validate UTR format (12 digits numeric)
        if (utrCleaned.length != 12 || !utrCleaned.all { it.isDigit() }) {
            return "Invalid UTR. It must be a 12-digit number."
        }

        // 2. Check if UTR already claimed in database
        val duplicate = transactionDao.getTransactionByUtr(utrCleaned)
        if (duplicate != null) {
            return "This UTR Reference number has already been verified/claimed!"
        }

        // 3. Complete payment
        val updatedUser = user.copy(
            walletBalance = user.walletBalance + amount
        )
        userDao.updateUser(updatedUser)

        val transaction = TransactionEntity(
            userUid = userUid,
            amount = amount,
            type = "ADD_MONEY",
            description = "Semi-Auto Deposit (UTR: $utrCleaned)",
            utr = utrCleaned
        )
        transactionDao.insertTransaction(transaction)

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = userUid,
                title = "Payment Auto-Verified! 💳",
                message = "Successfully deposited ₹$amount.00 cash to your wallet via Semi-Auto UTR processing. Ref: $utrCleaned"
            )
        )

        return "SUCCESS"
    }

    suspend fun activateSubscriptionSemiAuto(userUid: String, utrCleaned: String): String {
        val user = userDao.getUserSync(userUid) ?: return "User not found."
        
        // 1. Validate UTR format (12 digits numeric)
        if (utrCleaned.length != 12 || !utrCleaned.all { it.isDigit() }) {
            return "Invalid UTR. It must be a 12-digit number."
        }

        // 2. Check if UTR already claimed in database
        val duplicate = transactionDao.getTransactionByUtr(utrCleaned)
        if (duplicate != null) {
            return "This UTR Reference number has already been verified/claimed!"
        }

        // 3. Set subscribed and deduct/add transaction
        val updatedUser = user.copy(
            isSubscribed = true
        )
        userDao.updateUser(updatedUser)

        val transaction = TransactionEntity(
            userUid = userUid,
            amount = 10.0,
            type = "SUBSCRIPTION",
            description = "App Subscription Activated (UTR: $utrCleaned)",
            utr = utrCleaned
        )
        transactionDao.insertTransaction(transaction)

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = userUid,
                title = "App Activated! 🎮",
                message = "Your ₹10 subscription has been verified successfully! FireBattle Arena features are now unlocked."
            )
        )

        return "SUCCESS"
    }

    suspend fun withdrawMoney(amount: Double): String {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return "No logged in user"
        if (currentUser.walletBalance < amount) {
            return "Insufficient funds to withdraw of ₹$amount.00"
        }
        if (amount < 50.0) {
            return "Minimum withdrawal amount is ₹50.00"
        }

        val updatedUser = currentUser.copy(
            walletBalance = currentUser.walletBalance - amount
        )
        userDao.updateUser(updatedUser)

        transactionDao.insertTransaction(
            TransactionEntity(
                userUid = currentUser.uid,
                amount = -amount,
                type = "WITHDRAW",
                description = "Withdrew cash instantly to UPI"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = currentUser.uid,
                title = "Withdrawal Requested 💸",
                message = "Requested withdrawal of ₹$amount.00. Winnings will be sent to your linked UPI address within 10 minutes."
            )
        )

        return "Successfully requested payout of ₹$amount.00!"
    }

    suspend fun joinTournament(tournamentId: Int): JoinResult {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return JoinResult.Error("No user logged in.")
        if (currentUser.isBanned) return JoinResult.UserBanned

        val tournament = tournamentDao.getTournamentByIdSync(tournamentId) ?: return JoinResult.Error("Tournament not found")
        if (tournament.joinedSlots >= tournament.totalSlots) return JoinResult.TournamentFull

        val alreadyJoined = participantDao.getParticipantSync(tournamentId, currentUser.uid)
        if (alreadyJoined != null) return JoinResult.AlreadyJoined

        if (currentUser.walletBalance < tournament.entryFee) return JoinResult.InsufficientFunds

        // Register participant
        val slotAllocated = "Slot #${tournament.joinedSlots + 1}"
        val participant = TournamentParticipantEntity(
            tournamentId = tournamentId,
            userUid = currentUser.uid,
            username = currentUser.username,
            freeFireUid = currentUser.freeFireUid,
            slotAllocated = slotAllocated
        )

        participantDao.insertParticipant(participant)

        // Deduct money
        val updatedUser = currentUser.copy(
            walletBalance = currentUser.walletBalance - tournament.entryFee,
            matchCount = currentUser.matchCount + 1
        )
        userDao.updateUser(updatedUser)

        // Increment joined slots
        val updatedTournament = tournament.copy(
            joinedSlots = tournament.joinedSlots + 1
        )
        tournamentDao.updateTournament(updatedTournament)

        // Log transaction
        if (tournament.entryFee > 0) {
            transactionDao.insertTransaction(
                TransactionEntity(
                    userUid = currentUser.uid,
                    amount = -tournament.entryFee,
                    type = "ENTRY_FEE",
                    description = "Entry Fee for: ${tournament.title}"
                )
            )
        }

        // Send confirmation notification
        notificationDao.insertNotification(
            NotificationEntity(
                userUid = currentUser.uid,
                title = "Joined Tournament: ${tournament.title} 🏆",
                message = "Allocated $slotAllocated successfully. Match details will appear in your control board before start time!"
            )
        )

        return JoinResult.Success
    }

    suspend fun createTournament(
        title: String,
        entryFee: Double,
        prizePool: Double,
        mapType: String,
        matchType: String,
        totalSlots: Int,
        dateTimeEpochToStart: Long
    ): Boolean {
        val tournament = TournamentEntity(
            title = title,
            entryFee = entryFee,
            prizePool = prizePool,
            mapType = mapType,
            matchType = matchType,
            totalSlots = totalSlots,
            joinedSlots = 0,
            dateTimeEpoch = dateTimeEpochToStart,
            roomId = null,
            roomPassword = null,
            status = "UPCOMING",
            winnerUid = null,
            winnerUsername = null
        )
        tournamentDao.insertTournament(tournament)
        return true
    }

    suspend fun updateRoomDetails(tournamentId: Int, roomId: String, roomPassword: String): Boolean {
        val tournament = tournamentDao.getTournamentByIdSync(tournamentId) ?: return false
        val updatedTournament = tournament.copy(
            roomId = roomId,
            roomPassword = roomPassword,
            status = "ONGOING"
        )
        tournamentDao.updateTournament(updatedTournament)

        // Notify active participants
        val participants = participantDao.getParticipantsForTournament(tournamentId).firstOrNull() ?: emptyList()
        for (participant in participants) {
            notificationDao.insertNotification(
                NotificationEntity(
                    userUid = participant.userUid,
                    title = "Match Room is LIVE! 🎮",
                    message = "Room ID: $roomId | Password: $roomPassword. Join the Free Fire client immediately to check in!"
                )
            )
        }
        return true
    }

    suspend fun submitResults(tournamentId: Int, kills: Int, position: Int, screenshotUri: String): Boolean {
        val currentUser = userDao.getCurrentLoggedInUserSync() ?: return false
        val isJoined = participantDao.getParticipantSync(tournamentId, currentUser.uid) != null
        if (!isJoined) return false

        val verification = ScreenshotVerificationEntity(
            tournamentId = tournamentId,
            userUid = currentUser.uid,
            username = currentUser.username,
            screenshotUri = screenshotUri,
            kills = kills,
            position = position,
            status = "PENDING"
        )
        verificationDao.insertVerification(verification)

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = currentUser.uid,
                title = "Results Submitted 🛡️",
                message = "Your scoreboard proof of matches is submitted. Admin is verifying results!"
            )
        )
        return true
    }

    suspend fun approveVerificationAndPayout(verificationId: Int): Boolean {
        val verification = verificationDao.getVerificationSync(verificationId) ?: return false
        if (verification.status != "PENDING") return false

        // Update verification status
        val updatedVerification = verification.copy(status = "APPROVED")
        verificationDao.updateVerification(updatedVerification)

        // Find user & tournament
        val user = userDao.getUserSync(verification.userUid) ?: return false
        val tournament = tournamentDao.getTournamentByIdSync(verification.tournamentId) ?: return false

        // Distribute winnings (e.g. ₹10 per kill + positional bonus)
        val killRate = 5.0 // ₹5 per kill
        val positionalBonus = when (verification.position) {
            1 -> tournament.prizePool * 0.50 // 50% pot for Champion winner (or standard Booyah)
            2 -> tournament.prizePool * 0.20 // 20% runner-up slot
            3 -> tournament.prizePool * 0.10 // 10% third slot
            else -> 0.0
        }
        val totalWin = (verification.kills * killRate) + positionalBonus

        val rankGained = (verification.kills * 10) + when (verification.position) {
            1 -> 50
            2 -> 30
            3 -> 20
            else -> 5
        }

        // Credit wallet & update statistics
        val updatedUser = user.copy(
            walletBalance = user.walletBalance + totalWin,
            kills = user.kills + verification.kills,
            earnings = user.earnings + totalWin,
            rankPoints = user.rankPoints + rankGained
        )
        userDao.updateUser(updatedUser)

        // Log transaction
        if (totalWin > 0) {
            transactionDao.insertTransaction(
                TransactionEntity(
                    userUid = user.uid,
                    amount = totalWin,
                    type = "WINNINGS",
                    description = "Winnings for Rank/Kills on ${tournament.title}"
                )
            )
        }

        // Notify user of verification and winnings
        notificationDao.insertNotification(
            NotificationEntity(
                userUid = user.uid,
                title = "Winnings Disbursed! 💰",
                message = "Verification approved! Credited ₹$totalWin.00 (Positional: ₹$positionalBonus + Kills Winnings: ₹${verification.kills * killRate}) & +$rankGained Rank Points!"
            )
        )

        // Mark tournament as completed if position was #1
        if (verification.position == 1) {
            val updatedTournament = tournament.copy(
                status = "COMPLETED",
                winnerUid = user.uid,
                winnerUsername = user.username
            )
            tournamentDao.updateTournament(updatedTournament)
        }

        return true
    }

    suspend fun rejectVerification(verificationId: Int): Boolean {
        val verification = verificationDao.getVerificationSync(verificationId) ?: return false
        if (verification.status != "PENDING") return false

        val updatedVerification = verification.copy(status = "REJECTED")
        verificationDao.updateVerification(updatedVerification)

        notificationDao.insertNotification(
            NotificationEntity(
                userUid = verification.userUid,
                title = "Verification Rejected ❌",
                message = "Administrative rejected score proof. Ensure your Free Fire UID matches and image represents the correct room."
            )
        )
        return true
    }

    suspend fun banUser(uid: String, ban: Boolean) {
        val user = userDao.getUserSync(uid)
        if (user != null) {
            userDao.updateUser(user.copy(isBanned = ban, isLoggedIn = if (ban) false else user.isLoggedIn))
        }
    }

    suspend fun deleteTournament(id: Int): Boolean {
        val tournament = tournamentDao.getTournamentByIdSync(id) ?: return false
        tournamentDao.deleteTournament(tournament)
        return true
    }

    suspend fun checkAndPrepopulate() {
        val currentTournaments = tournamentDao.getTournaments().firstOrNull() ?: emptyList()
        if (currentTournaments.isEmpty()) {
            val offsetHour = 60 * 60 * 1000L
            val mockTournaments = listOf(
                TournamentEntity(
                    title = "Grand Master Bermuda Cup 🏆",
                    entryFee = 15.0,
                    prizePool = 350.0,
                    mapType = "Bermuda",
                    dateTimeEpoch = System.currentTimeMillis() + (2 * offsetHour),
                    totalSlots = 48,
                    joinedSlots = 29,
                    matchType = "Solo",
                    roomId = null,
                    roomPassword = null,
                    status = "UPCOMING",
                    winnerUid = null,
                    winnerUsername = null
                ),
                TournamentEntity(
                    title = "Bermuda Rush Duo Battle 💥",
                    entryFee = 0.0,
                    prizePool = 100.0,
                    mapType = "Bermuda",
                    dateTimeEpoch = System.currentTimeMillis() + (5 * offsetHour),
                    totalSlots = 24,
                    joinedSlots = 18,
                    matchType = "Duo",
                    roomId = null,
                    roomPassword = null,
                    status = "UPCOMING",
                    winnerUid = null,
                    winnerUsername = null
                ),
                TournamentEntity(
                    title = "Clash Squad Kalahari Pro Clash ⚡",
                    entryFee = 25.0,
                    prizePool = 600.0,
                    mapType = "Kalahari",
                    dateTimeEpoch = System.currentTimeMillis() + (12 * offsetHour),
                    totalSlots = 16,
                    joinedSlots = 14,
                    matchType = "Squad",
                    roomId = null,
                    roomPassword = null,
                    status = "UPCOMING",
                    winnerUid = null,
                    winnerUsername = null
                ),
                TournamentEntity(
                    title = "Purgatory Showdown ⚔️",
                    entryFee = 10.0,
                    prizePool = 250.0,
                    mapType = "Purgatory",
                    dateTimeEpoch = System.currentTimeMillis() - 20 * 60 * 1000, // started 20 mins ago
                    totalSlots = 48,
                    joinedSlots = 45,
                    matchType = "Solo",
                    roomId = "FF_ROOM_102",
                    roomPassword = "purg",
                    status = "ONGOING",
                    winnerUid = null,
                    winnerUsername = null
                ),
                TournamentEntity(
                    title = "BOOYAH Championship Bowl 🛡️",
                    entryFee = 20.0,
                    prizePool = 500.0,
                    mapType = "Bermuda",
                    dateTimeEpoch = System.currentTimeMillis() - 4 * offsetHour,
                    totalSlots = 48,
                    joinedSlots = 48,
                    matchType = "Squad",
                    roomId = "FF_ROOM_001",
                    roomPassword = "champ",
                    status = "COMPLETED",
                    winnerUid = "user_demo_1",
                    winnerUsername = "SniperKing_FF"
                )
            )

            for (tour in mockTournaments) {
                tournamentDao.insertTournament(tour)
            }
        }
    }
}
