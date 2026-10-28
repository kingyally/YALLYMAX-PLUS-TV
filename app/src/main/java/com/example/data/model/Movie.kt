package com.example.data.model

data class Movie(
    val id: String,
    val title: String,
    val originalTitle: String = title,
    val swahiliTitle: String? = null,
    val tagline: String,
    val posterUrl: String,
    val backdropUrl: String,
    val localPosterRes: Int? = null,
    val rating: Float,
    val matchPercentage: Int,
    val voteCount: Int,
    val releaseYear: Int,
    val duration: String,
    val ageRating: String,
    val quality: String = "4K Ultra HD",
    val genres: List<String>,
    val overviewSwahili: String,
    val overviewEnglish: String,
    val director: String,
    val cast: List<CastMember>,
    val category: MovieCategory,
    val trailerTitle: String,
    val trailerDuration: String = "2:30",
    val audioLanguages: List<String> = listOf("Kiswahili", "English"),
    val isFeatured: Boolean = false
)

data class CastMember(
    val name: String,
    val character: String,
    val avatarUrl: String
)

enum class MovieCategory(val swahiliName: String, val englishName: String) {
    ALL("Zote", "All"),
    BONGO_AFRICAN("Bongo & Afrika", "African Hits"),
    TRENDING("Zinazovuma", "Trending"),
    NOW_PLAYING("Sinema Sasa", "In Theaters"),
    TOP_RATED("Zaidi Pendwa", "Top Rated"),
    ACTION("Action & Vita", "Action"),
    DRAMA("Drama & Maisha", "Drama"),
    SCI_FI("Sayansi & Njozi", "Sci-Fi"),
    COMEDY("Ucheshi & Vicheko", "Comedy"),
    ANIMATION("Uhuishaji & Watoto", "Animation")
}

data class CinemaVenue(
    val id: String,
    val name: String,
    val location: String,
    val hall: String,
    val showtimes: List<String>,
    val priceTzs: String
)

data class CinemaTicket(
    val id: String,
    val movieId: String,
    val movieTitle: String,
    val posterUrl: String,
    val localPosterRes: Int? = null,
    val cinemaName: String,
    val location: String,
    val hall: String,
    val date: String,
    val time: String,
    val seats: List<String>,
    val ticketCode: String,
    val totalTzs: String,
    val bookedTimestamp: Long = System.currentTimeMillis()
)
