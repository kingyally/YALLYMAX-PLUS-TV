package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist_items")
data class WatchlistEntity(
    @PrimaryKey
    val movieId: String,
    val title: String,
    val posterUrl: String,
    val localPosterRes: Int? = null,
    val rating: Float,
    val releaseYear: Int,
    val genres: String,
    val duration: String,
    val isWatched: Boolean = false,
    val userScore: Int = 0, // 0 if unrated, 1..5 stars
    val userReview: String? = null,
    val addedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "booked_tickets")
data class BookedTicketEntity(
    @PrimaryKey
    val ticketId: String,
    val movieId: String,
    val movieTitle: String,
    val posterUrl: String,
    val localPosterRes: Int? = null,
    val cinemaName: String,
    val location: String,
    val hall: String,
    val date: String,
    val time: String,
    val seats: String,
    val ticketCode: String,
    val totalTzs: String,
    val bookedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_movies")
data class AdminMovieEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val swahiliTitle: String,
    val tagline: String,
    val posterUrl: String,
    val backdropUrl: String,
    val rating: Float,
    val releaseYear: Int,
    val duration: String,
    val ageRating: String,
    val categoryName: String,
    val genres: String,
    val overview: String,
    val director: String,
    val trailerTitle: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_channels")
data class AdminChannelEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val currentShow: String,
    val nextShow: String,
    val resolution: String,
    val logoUrl: String,
    val viewersCount: Int,
    val description: String,
    val serverId: String? = null,
    val streamType: String? = null,
    val addedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey
    val phoneNumber: String, // 07XXXXXXXX or +255...
    val pin: String,         // exactly 4 digits
    val email: String,       // user email
    val fullName: String,    // full name
    val photoUrl: String,    // avatar image or selected preset photo
    val isLoggedIn: Boolean = true,
    val isAdmin: Boolean = false, // First registered account gets admin privileges exclusively
    val createdTimestamp: Long = System.currentTimeMillis()
)
