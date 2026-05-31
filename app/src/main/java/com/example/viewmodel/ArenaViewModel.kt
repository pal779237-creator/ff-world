package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.data.database.*
import com.example.data.repository.ArenaRepository
import com.example.data.repository.JoinResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ArenaViewModel(private val repository: ArenaRepository) : ViewModel() {

    // Reactive states
    val currentUserState: StateFlow<UserEntity?> = repository.currentLoggedInUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournamentsState: StateFlow<List<TournamentEntity>> = repository.allTournaments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val verificationsState: StateFlow<List<ScreenshotVerificationEntity>> = repository.allVerifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsersState: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalPaymentCountState: StateFlow<Int> = repository.globalPaymentCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Live actions feedback
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    private val _joinStatus = MutableStateFlow<JoinResult?>(null)
    val joinStatus = _joinStatus.asStateFlow()

    init {
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    fun clearJoinState() {
        _joinStatus.value = null
    }

    fun triggerToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }

    // AUTH ACTIONS
    fun handleLogin(email: String, username: String, freeFireUid: String, referredBy: String?) {
        viewModelScope.launch {
            if (email.isBlank() || username.isBlank() || freeFireUid.isBlank()) {
                _toastMessage.emit("Please fill in email, username, and Free Fire UID.")
                return@launch
            }
            // Use email prefix or generated UUID for local Uid simulation
            val dummyUid = "UID_" + email.hashCode().toString().take(6)
            val success = repository.signInOrSignUp(
                uid = dummyUid,
                email = email,
                username = username,
                freeFireUid = freeFireUid,
                referredByCode = referredBy
            )
            if (success) {
                _toastMessage.emit("Successfully logged in as $username! Welcome.")
            } else {
                _toastMessage.emit("Login failed. Try again!")
            }
        }
    }

    fun handleLogout() {
        viewModelScope.launch {
            repository.logout()
            _toastMessage.emit("Successfully logged out!")
        }
    }

    // DAILY REWARD
    fun claimDailyReward() {
        viewModelScope.launch {
            val success = repository.claimDailyReward()
            if (success) {
                _toastMessage.emit("Collected Today's Bounty! check wallet 💎")
            } else {
                _toastMessage.emit("Daily bounty already claimed in past 24 hours. Come back tomorrow!")
            }
        }
    }

    // WALLET ACTIONS
    fun addFunds(amount: Double) {
        viewModelScope.launch {
            if (amount <= 0) {
                _toastMessage.emit("Please enter a valid deposit amount.")
                return@launch
            }
            val success = repository.depositMoney(amount)
            if (success) {
                _toastMessage.emit("₹$amount.00 loaded securely via Razorpay/UPI gateway!")
            }
        }
    }

    fun depositFundsSemiAuto(userUid: String, amount: Double, utr: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (amount <= 0) {
                _toastMessage.emit("Please enter a valid deposit amount.")
                onResult(false)
                return@launch
            }
            if (utr.isBlank()) {
                _toastMessage.emit("Please enter the 12-digit UTR number from your payment.")
                onResult(false)
                return@launch
            }
            val result = repository.verifyAndDepositSemiAuto(userUid, amount, utr.trim())
            if (result == "SUCCESS") {
                _toastMessage.emit("₹$amount.00 successfully deposited via auto-verified UTR!")
                onResult(true)
            } else {
                _toastMessage.emit(result)
                onResult(false)
            }
        }
    }

    fun activateSubscriptionSemiAuto(userUid: String, utr: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (utr.isBlank()) {
                _toastMessage.emit("Please enter the 12-digit UTR number from your payment.")
                onResult(false)
                return@launch
            }
            val result = repository.activateSubscriptionSemiAuto(userUid, utr.trim())
            if (result == "SUCCESS") {
                _toastMessage.emit("Subscription activated successfully! Enjoy FireBattle Arena.")
                onResult(true)
            } else {
                _toastMessage.emit(result)
                onResult(false)
            }
        }
    }

    fun requestWithdrawal(amount: Double) {
        viewModelScope.launch {
            if (amount <= 0) {
                _toastMessage.emit("Please enter a valid amount to withdraw.")
                return@launch
            }
            val result = repository.withdrawMoney(amount)
            _toastMessage.emit(result)
        }
    }

    fun applyPromoCode(code: String) {
        viewModelScope.launch {
            if (code.isBlank()) {
                _toastMessage.emit("Please enter a promocode to apply.")
                return@launch
            }
            val result = repository.applyPromoCode(code)
            _toastMessage.emit(result)
        }
    }

    // TOURNAMENT SIGNUP
    fun joinTournament(tournamentId: Int) {
        viewModelScope.launch {
            val result = repository.joinTournament(tournamentId)
            _joinStatus.value = result
            when (result) {
                is JoinResult.Success -> _toastMessage.emit("Enrolled in Tournament successfully! Slot booked.")
                is JoinResult.InsufficientFunds -> _toastMessage.emit("Insufficient funds! Refill your wallet to join.")
                is JoinResult.TournamentFull -> _toastMessage.emit("This match is fully booked!")
                is JoinResult.AlreadyJoined -> _toastMessage.emit("You have already booked a slot in this battle!")
                is JoinResult.UserBanned -> _toastMessage.emit("Account is suspended from participating in matches.")
                is JoinResult.Error -> _toastMessage.emit(result.message)
            }
        }
    }

    fun submitScoreVerification(tournamentId: Int, kills: Int, position: Int, proofUri: String) {
        viewModelScope.launch {
            if (kills < 0 || position <= 0) {
                _toastMessage.emit("Please provide correct kills and final position details.")
                return@launch
            }
            val success = repository.submitResults(tournamentId, kills, position, proofUri)
            if (success) {
                _toastMessage.emit("Match scoreboard proof submitted successfully with $kills kills!")
            } else {
                _toastMessage.emit("Submission failed! Make sure you are registered in this tournament.")
            }
        }
    }

    // UTILITIES
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>> {
        return flow {
            repository.getUserNotifications(uid).collect { emit(it) }
        }
    }

    fun observeWalletLogs(uid: String): Flow<List<TransactionEntity>> {
        return flow {
            repository.getWalletHistory(uid).collect { emit(it) }
        }
    }

    fun observeTournamentParticipants(id: Int): Flow<List<TournamentParticipantEntity>> {
        return flow {
            repository.getParticipantsForTournament(id).collect { emit(it) }
        }
    }

    // ADMIN PRIVILEGED OPERATIONS
    fun adminCreateTournament(
        title: String,
        entryFee: Double,
        prizePool: Double,
        mapType: String,
        matchType: String,
        totalSlots: Int,
        startTimeEpoch: Long
    ) {
        viewModelScope.launch {
            val success = repository.createTournament(
                title = title,
                entryFee = entryFee,
                prizePool = prizePool,
                mapType = mapType,
                matchType = matchType,
                totalSlots = totalSlots,
                dateTimeEpochToStart = startTimeEpoch
            )
            if (success) {
                _toastMessage.emit("Tournament \"$title\" created successfully in dynamic lineup!")
            }
        }
    }

    fun adminSetRoomDetails(tournamentId: Int, roomId: String, pincode: String) {
        viewModelScope.launch {
            if (roomId.isBlank() || pincode.isBlank()) {
                _toastMessage.emit("Room ID and Password must not be blank.")
                return@launch
            }
            val success = repository.updateRoomDetails(tournamentId, roomId, pincode)
            if (success) {
                _toastMessage.emit("Room updated! Connected $roomId live feed & dispatched alerts.")
            }
        }
    }

    fun adminApproveProof(verificationId: Int) {
        viewModelScope.launch {
            val success = repository.approveVerificationAndPayout(verificationId)
            if (success) {
                _toastMessage.emit("Score proof certified. Prize and points deposited!")
            }
        }
    }

    fun adminRejectProof(verificationId: Int) {
        viewModelScope.launch {
            val success = repository.rejectVerification(verificationId)
            if (success) {
                _toastMessage.emit("Score proof rejected. Notification dispatched.")
            }
        }
    }

    fun adminToggleUserBan(uid: String, ban: Boolean) {
        viewModelScope.launch {
            repository.banUser(uid, ban)
            val action = if (ban) "Suspended/Banned" else "Re-instated"
            _toastMessage.emit("Player status modified: $action")
        }
    }

    fun adminDeleteTournament(id: Int) {
        viewModelScope.launch {
            val success = repository.deleteTournament(id)
            if (success) {
                _toastMessage.emit("Tournament wiped from listing successfully.")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val database = AppDatabase.getDatabase(application)
                val repository = ArenaRepository(
                    userDao = database.userDao(),
                    tournamentDao = database.tournamentDao(),
                    participantDao = database.participantDao(),
                    transactionDao = database.transactionDao(),
                    notificationDao = database.notificationDao(),
                    verificationDao = database.screenshotVerificationDao()
                )
                return ArenaViewModel(repository) as T
            }
        }
    }
}
