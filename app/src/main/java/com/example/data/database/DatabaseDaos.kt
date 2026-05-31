package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserSync(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    fun getCurrentLoggedInUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getCurrentLoggedInUserSync(): UserEntity?

    @Query("SELECT * FROM users ORDER BY rankPoints DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY dateTimeEpoch ASC")
    fun getTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    fun getTournamentById(id: Int): Flow<TournamentEntity?>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentByIdSync(id: Int): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Delete
    suspend fun deleteTournament(tournament: TournamentEntity)
}

@Dao
interface ParticipantDao {
    @Query("SELECT * FROM participants WHERE tournamentId = :tournamentId ORDER BY slotAllocated ASC")
    fun getParticipantsForTournament(tournamentId: Int): Flow<List<TournamentParticipantEntity>>

    @Query("SELECT * FROM participants WHERE userUid = :userUid ORDER BY joinedAt DESC")
    fun getParticipantsForUser(userUid: String): Flow<List<TournamentParticipantEntity>>

    @Query("SELECT * FROM participants WHERE tournamentId = :tournamentId AND userUid = :userUid LIMIT 1")
    suspend fun getParticipantSync(tournamentId: Int, userUid: String): TournamentParticipantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: TournamentParticipantEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userUid = :userUid ORDER BY timestamp DESC")
    fun getTransactionsForUser(userUid: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE utr = :utr LIMIT 1")
    suspend fun getTransactionByUtr(utr: String): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE type = 'ADD_MONEY' OR type = 'SUBSCRIPTION'")
    suspend fun getSuccessfulPaymentsCount(): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE type = 'ADD_MONEY' OR type = 'SUBSCRIPTION'")
    fun observeSuccessfulPaymentsCount(): Flow<Int>
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userUid = :userUid ORDER BY timestamp DESC")
    fun getNotificationsForUser(userUid: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)
}

@Dao
interface ScreenshotVerificationDao {
    @Query("SELECT * FROM screenshot_verifications ORDER BY submittedAt DESC")
    fun getAllVerifications(): Flow<List<ScreenshotVerificationEntity>>

    @Query("SELECT * FROM screenshot_verifications WHERE tournamentId = :tournamentId ORDER BY submittedAt DESC")
    fun getVerificationsForTournament(tournamentId: Int): Flow<List<ScreenshotVerificationEntity>>

    @Query("SELECT * FROM screenshot_verifications WHERE userUid = :userUid ORDER BY submittedAt DESC")
    fun getVerificationsForUser(userUid: String): Flow<List<ScreenshotVerificationEntity>>

    @Query("SELECT * FROM screenshot_verifications WHERE id = :id LIMIT 1")
    suspend fun getVerificationSync(id: Int): ScreenshotVerificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerification(verification: ScreenshotVerificationEntity)

    @Update
    suspend fun updateVerification(verification: ScreenshotVerificationEntity)
}
