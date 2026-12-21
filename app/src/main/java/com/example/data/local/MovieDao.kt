package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM watchlist_items ORDER BY addedTimestamp DESC")
    fun getAllWatchlist(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist_items WHERE movieId = :movieId LIMIT 1")
    fun getWatchlistItem(movieId: String): Flow<WatchlistEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist_items WHERE movieId = :movieId")
    suspend fun removeWatchlist(movieId: String)

    @Query("UPDATE watchlist_items SET isWatched = :isWatched WHERE movieId = :movieId")
    suspend fun updateWatchedStatus(movieId: String, isWatched: Boolean)

    @Query("UPDATE watchlist_items SET userScore = :score, userReview = :review WHERE movieId = :movieId")
    suspend fun updateUserReview(movieId: String, score: Int, review: String?)

    @Query("SELECT * FROM booked_tickets ORDER BY bookedTimestamp DESC")
    fun getAllBookedTickets(): Flow<List<BookedTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: BookedTicketEntity)

    @Query("DELETE FROM booked_tickets WHERE ticketId = :ticketId")
    suspend fun deleteTicket(ticketId: String)

    // Admin created movies
    @Query("SELECT * FROM admin_movies ORDER BY addedTimestamp DESC")
    fun getAllAdminMovies(): Flow<List<AdminMovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminMovie(movie: AdminMovieEntity)

    @Query("DELETE FROM admin_movies WHERE id = :id")
    suspend fun deleteAdminMovie(id: String)

    // Admin created channels
    @Query("SELECT * FROM admin_channels ORDER BY addedTimestamp DESC")
    fun getAllAdminChannels(): Flow<List<AdminChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminChannel(channel: AdminChannelEntity)

    @Query("DELETE FROM admin_channels WHERE id = :id")
    suspend fun deleteAdminChannel(id: String)

    @Query("DELETE FROM admin_channels")
    suspend fun clearAllAdminChannels()

    // User Accounts Authentication
    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUser(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Query("UPDATE user_accounts SET isLoggedIn = 0")
    suspend fun logoutAllUsers()

    @Query("UPDATE user_accounts SET isLoggedIn = 1 WHERE phoneNumber = :phone")
    suspend fun setLoggedInUser(phone: String)

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun getUserAccountsCount(): Int

    @Query("SELECT * FROM user_accounts ORDER BY createdTimestamp DESC")
    fun getAllUsers(): Flow<List<UserAccountEntity>>

    @Query("DELETE FROM user_accounts WHERE phoneNumber = :phone")
    suspend fun deleteUserByPhone(phone: String)

    // Admin Categories
    @Query("SELECT * FROM admin_categories ORDER BY addedTimestamp ASC")
    fun getAllAdminCategories(): Flow<List<AdminCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminCategory(category: AdminCategoryEntity)

    @Query("DELETE FROM admin_categories WHERE id = :id OR name = :id")
    suspend fun deleteAdminCategory(id: String)

    @Query("SELECT COUNT(*) FROM admin_categories")
    suspend fun getAdminCategoriesCount(): Int
}
