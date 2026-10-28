package com.example.data.repository

import com.example.R
import com.example.data.local.AdminCategoryEntity
import com.example.data.local.AdminChannelEntity
import com.example.data.local.AdminMovieEntity
import com.example.data.local.BookedTicketEntity
import com.example.data.local.MovieDao
import com.example.data.local.WatchlistEntity
import com.example.data.model.CastMember
import com.example.data.model.Channel
import com.example.data.model.CinemaTicket
import com.example.data.model.CinemaVenue
import com.example.data.model.LiveComment
import com.example.data.model.LiveStream
import com.example.data.model.Movie
import com.example.data.model.MovieCategory
import com.example.util.AdminConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class MovieRepository(private val movieDao: MovieDao) {

    val allWatchlist: Flow<List<WatchlistEntity>> = movieDao.getAllWatchlist()

    val allTickets: Flow<List<CinemaTicket>> = movieDao.getAllBookedTickets().map { entities ->
        entities.map { entity ->
            CinemaTicket(
                id = entity.ticketId,
                movieId = entity.movieId,
                movieTitle = entity.movieTitle,
                posterUrl = entity.posterUrl,
                localPosterRes = entity.localPosterRes,
                cinemaName = entity.cinemaName,
                location = entity.location,
                hall = entity.hall,
                date = entity.date,
                time = entity.time,
                seats = entity.seats.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                ticketCode = entity.ticketCode,
                totalTzs = entity.totalTzs,
                bookedTimestamp = entity.bookedTimestamp
            )
        }
    }

    // Dynamic movies combining pre-seeded catalog + admin added movies
    val allMoviesFlow: Flow<List<Movie>> = movieDao.getAllAdminMovies().map { adminEntities ->
        val customMovies = adminEntities.map { entity ->
            Movie(
                id = entity.id,
                title = entity.title,
                originalTitle = entity.title,
                swahiliTitle = entity.swahiliTitle.ifEmpty { entity.title },
                tagline = entity.tagline,
                posterUrl = entity.posterUrl,
                backdropUrl = entity.backdropUrl,
                rating = entity.rating,
                matchPercentage = (entity.rating * 10).toInt().coerceIn(70, 99),
                voteCount = 120,
                releaseYear = entity.releaseYear,
                duration = entity.duration,
                ageRating = entity.ageRating,
                quality = "HD 1080p",
                genres = entity.genres.split(",").map { it.trim() },
                overviewSwahili = entity.overview,
                overviewEnglish = entity.overview,
                director = entity.director,
                cast = listOf(
                    CastMember("Mwigizaji Mkuu", "Kiongozi", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80"),
                    CastMember("Msaidizi", "Mhusika", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80")
                ),
                category = when (entity.categoryName) {
                    "Bongo & Afrika" -> MovieCategory.BONGO_AFRICAN
                    "Action & Vita" -> MovieCategory.ACTION
                    "Drama & Maisha" -> MovieCategory.DRAMA
                    "Sayansi & Njozi" -> MovieCategory.SCI_FI
                    "Ucheshi & Vicheko" -> MovieCategory.COMEDY
                    "Uhuishaji & Watoto" -> MovieCategory.ANIMATION
                    else -> MovieCategory.TRENDING
                },
                trailerTitle = entity.trailerTitle,
                trailerDuration = "2:10"
            )
        }
        customMovies + getInitialMovies()
    }

    // Channels combining initial + admin added
    val allChannelsFlow: Flow<List<Channel>> = movieDao.getAllAdminChannels().map { adminEntities ->
        val customChannels = adminEntities.map { entity ->
            Channel(
                id = entity.id,
                name = entity.name,
                category = entity.category,
                currentShow = entity.currentShow,
                nextShow = entity.nextShow,
                resolution = entity.resolution,
                logoUrl = entity.logoUrl,
                viewersCount = entity.viewersCount,
                description = entity.description,
                serverId = entity.serverId ?: entity.id,
                streamType = entity.streamType
            )
        }
        (customChannels + getInitialChannels()).distinctBy { it.id }
    }

    suspend fun addAdminMovie(movie: Movie) {
        val entity = AdminMovieEntity(
            id = movie.id,
            title = movie.title,
            swahiliTitle = movie.swahiliTitle ?: movie.title,
            tagline = movie.tagline,
            posterUrl = movie.posterUrl,
            backdropUrl = movie.backdropUrl,
            rating = movie.rating,
            releaseYear = movie.releaseYear,
            duration = movie.duration,
            ageRating = movie.ageRating,
            categoryName = movie.category.swahiliName,
            genres = movie.genres.joinToString(", "),
            overview = movie.overviewSwahili,
            director = movie.director,
            trailerTitle = movie.trailerTitle
        )
        movieDao.insertAdminMovie(entity)
    }

    suspend fun deleteAdminMovie(id: String) {
        movieDao.deleteAdminMovie(id)
    }

    suspend fun addAdminChannel(channel: Channel) {
        val entity = AdminChannelEntity(
            id = channel.id,
            name = channel.name,
            category = channel.category,
            currentShow = channel.currentShow,
            nextShow = channel.nextShow,
            resolution = channel.resolution,
            logoUrl = channel.logoUrl,
            viewersCount = channel.viewersCount,
            description = channel.description,
            serverId = channel.serverId ?: channel.id,
            streamType = channel.streamType
        )
        movieDao.insertAdminChannel(entity)
    }

    suspend fun deleteAdminChannel(id: String) {
        movieDao.deleteAdminChannel(id)
    }

    val defaultCategories = listOf(
        "Bongo Movies",
        "Habari & Taarifa",
        "Michezo (Sports)",
        "Burudani & Tamthilia",
        "Hollywood Action",
        "Sayansi & Njozi",
        "Uhuishaji & Watoto"
    )

    val allCategoriesFlow: Flow<List<String>> = movieDao.getAllAdminCategories().map { adminEntities ->
        if (adminEntities.isEmpty()) {
            defaultCategories
        } else {
            val list = adminEntities.map { it.name }.distinct()
            list.ifEmpty { defaultCategories }
        }
    }

    suspend fun addCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            if (movieDao.getAdminCategoriesCount() == 0) {
                defaultCategories.forEach { def ->
                    movieDao.insertAdminCategory(AdminCategoryEntity(name = def))
                }
            }
            movieDao.insertAdminCategory(AdminCategoryEntity(name = trimmed))
        }
    }

    suspend fun deleteCategory(name: String) {
        if (movieDao.getAdminCategoriesCount() == 0) {
            defaultCategories.forEach { def ->
                if (def != name) {
                    movieDao.insertAdminCategory(AdminCategoryEntity(name = def))
                }
            }
        } else {
            movieDao.deleteAdminCategory(name)
        }
    }

    val activeUser: Flow<com.example.data.local.UserAccountEntity?> = movieDao.getActiveUser()

    suspend fun registerUser(user: com.example.data.local.UserAccountEntity): com.example.data.local.UserAccountEntity {
        val isAdmin = AdminConstants.isAdminPhone(user.phoneNumber)
        val finalUser = user.copy(isAdmin = isAdmin)
        movieDao.logoutAllUsers()
        movieDao.insertUser(finalUser)
        return finalUser
    }

    suspend fun loginUser(phone: String, pin: String): Boolean {
        val user = movieDao.getUserByPhone(phone) ?: return false
        if (user.pin == pin) {
            val shouldBeAdmin = AdminConstants.isAdminPhone(phone)
            if (shouldBeAdmin != user.isAdmin) {
                movieDao.insertUser(user.copy(isAdmin = shouldBeAdmin))
            }
            movieDao.logoutAllUsers()
            movieDao.setLoggedInUser(phone)
            return true
        }
        return false
    }

    suspend fun logoutUser() {
        movieDao.logoutAllUsers()
    }

    suspend fun addToWatchlist(movie: Movie) {
        val entity = WatchlistEntity(
            movieId = movie.id,
            title = movie.title,
            posterUrl = movie.posterUrl,
            localPosterRes = movie.localPosterRes,
            rating = movie.rating,
            releaseYear = movie.releaseYear,
            genres = movie.genres.joinToString(", "),
            duration = movie.duration,
            isWatched = false
        )
        movieDao.insertWatchlist(entity)
    }

    suspend fun removeFromWatchlist(movieId: String) {
        movieDao.removeWatchlist(movieId)
    }

    suspend fun toggleWatched(movieId: String, isWatched: Boolean) {
        movieDao.updateWatchedStatus(movieId, isWatched)
    }

    suspend fun saveUserReview(movieId: String, score: Int, review: String?) {
        movieDao.updateUserReview(movieId, score, review)
    }

    suspend fun bookTicket(ticket: CinemaTicket) {
        val entity = BookedTicketEntity(
            ticketId = ticket.id,
            movieId = ticket.movieId,
            movieTitle = ticket.movieTitle,
            posterUrl = ticket.posterUrl,
            localPosterRes = ticket.localPosterRes,
            cinemaName = ticket.cinemaName,
            location = ticket.location,
            hall = ticket.hall,
            date = ticket.date,
            time = ticket.time,
            seats = ticket.seats.joinToString(", "),
            ticketCode = ticket.ticketCode,
            totalTzs = ticket.totalTzs,
            bookedTimestamp = ticket.bookedTimestamp
        )
        movieDao.insertTicket(entity)
    }

    suspend fun cancelTicket(ticketId: String) {
        movieDao.deleteTicket(ticketId)
    }

    fun getVenues(): List<CinemaVenue> = listOf(
        CinemaVenue(
            id = "c1",
            name = "Century Cinemax",
            location = "Mlimani City Mall, Dar es Salaam",
            hall = "Screen 1 IMAX & VIP",
            showtimes = listOf("13:00", "15:45", "18:30", "21:15"),
            priceTzs = "15,000 TZS"
        ),
        CinemaVenue(
            id = "c2",
            name = "Suncrest Cineplex",
            location = "Haile Selassie Rd, Oysterbay",
            hall = "Hall 2 Dolby Atmos",
            showtimes = listOf("14:15", "17:00", "19:45", "22:00"),
            priceTzs = "14,000 TZS"
        ),
        CinemaVenue(
            id = "c3",
            name = "Nyumbani Cinema Lounge",
            location = "Mikocheni B, Dar es Salaam",
            hall = "Executive Suite 4K",
            showtimes = listOf("16:00", "18:45", "21:30"),
            priceTzs = "18,000 TZS"
        )
    )

    fun getInitialChannels(): List<Channel> = listOf(
        Channel(
            id = "sinema-zetu",
            name = "Sinema Zetu",
            category = "Bongo Movies",
            currentShow = "Safari ya Siri - Sehemu ya 2",
            nextShow = "Binti - Filamu Kamili",
            resolution = "Full HD 1080p",
            logoUrl = "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80",
            viewersCount = 18450,
            description = "Chaneli namba moja nchini ya filamu na tamthilia za Kiswahili masaa 24.",
            serverId = "sinema-zetu",
            streamType = "dash"
        ),
        Channel(
            id = "b4u-movies",
            name = "B4U Movies",
            category = "Hollywood Action",
            currentShow = "Gladiator II & Action Blockbusters",
            nextShow = "Night Action Cinema",
            resolution = "HD 1080p",
            logoUrl = "https://dtil.tmsimg.com/assets/s140063_ld_h9_aa.png?lock=720x540",
            viewersCount = 22400,
            description = "Filamu za kusisimua za mapigano na matukio masaa 24.",
            serverId = "b4u-movies",
            streamType = "hls"
        ),
        Channel(
            id = "azam-sport-1",
            name = "Azam Sport 1",
            category = "Michezo (Sports)",
            currentShow = "Ligi Kuu NBC Tanzania Bara",
            nextShow = "Uchambuzi wa Mechi na Magoli",
            resolution = "Full HD 1080p",
            logoUrl = "https://i.imgur.com/cPHNLqH.png",
            viewersCount = 34500,
            description = "Mechi zote za ligi kuu, soka la kimataifa na matangazo mubashara.",
            serverId = "azam-sport-1",
            streamType = "dash"
        ),
        Channel(
            id = "azam-two",
            name = "AZAM TWO",
            category = "Burudani & Tamthilia",
            currentShow = "Vuta N'Kuvute (Zanzibar Story)",
            nextShow = "Tamthilia ya Usiku: Kivuli cha Mapenzi",
            resolution = "Full HD 1080p",
            logoUrl = "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=400&q=80",
            viewersCount = 14200,
            description = "Burudani kali ya filamu, michezo, na tamthilia pendwa za Afrika Mashariki.",
            serverId = "azam-two",
            streamType = "dash"
        ),
        Channel(
            id = "wasafi-tv",
            name = "Wasafi TV",
            category = "Burudani & Tamthilia",
            currentShow = "Nyara: The Kidnapping Thriller",
            nextShow = "Mziki na Filamu Special",
            resolution = "Full HD 1080p",
            logoUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=400&q=80",
            viewersCount = 11300,
            description = "Muziki, sanaa na filamu za kisasa za vijana wa Kitanzania.",
            serverId = "wasafi-tv",
            streamType = "dash"
        ),
        Channel(
            id = "premier-league",
            name = "PREMIER LEAGUE",
            category = "Michezo (Sports)",
            currentShow = "Premier League Live Matchday",
            nextShow = "Match of the Day Highlights",
            resolution = "4K Ultra HD",
            logoUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=400&q=80",
            viewersCount = 42800,
            description = "Soka la EPL moja kwa moja na uchambuzi wa kiwango cha dunia.",
            serverId = "premier-league",
            streamType = "hls"
        ),
        Channel(
            id = "cartoon",
            name = "CARTOON TV",
            category = "Uhuishaji & Watoto",
            currentShow = "Mfalme Simba na Hadithi za Pride Lands",
            nextShow = "Spider-Man Hero Series",
            resolution = "HD 1080p",
            logoUrl = "https://images.unsplash.com/photo-1546182990-dffeafbe841d?w=400&q=80",
            viewersCount = 8900,
            description = "Katuni na filamu safi za kuelimisha na kuburudisha watoto na familia.",
            serverId = "cartoon",
            streamType = "hls"
        )
    )

    fun getLiveStreams(): List<LiveStream> = listOf(
        LiveStream(
            id = "live1",
            title = "🔴 UZINDUZI WA MOJA KWA MOJA: Safari ya Siri (Red Carpet Premiere)",
            channelName = "Sinema Zetu Live",
            category = "Uzinduzi & Mahojiano",
            viewersCount = 15840,
            streamDuration = "01:42:15",
            thumbnailUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=800&q=80",
            description = "Tazama sherehe ya uzinduzi wa filamu ya 'Safari ya Siri' moja kwa moja kutoka Dar es Salaam, mahojiano na waigizaji, na onyesho la kwanza la dakika 15!",
            isPremier = true,
            relatedMovieId = "m1"
        ),
        LiveStream(
            id = "live2",
            title = "🔴 USIKU WA FILAMU ZA BONGO: Vuta N'Kuvute & Mazungumzo na Waongozaji",
            channelName = "Azam Two Live",
            category = "Bongo Cinema Live",
            viewersCount = 9420,
            streamDuration = "00:54:10",
            thumbnailUrl = "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=800&q=80",
            description = "Onyesho la moja kwa moja la filamu ya kihistoria ya Zanzibar ikifuatiwa na majadiliano ya watazamaji.",
            relatedMovieId = "m3"
        ),
        LiveStream(
            id = "live3",
            title = "🔴 HOLLYWOOD CINEMA MARATHON: Gladiator II & Action Legends",
            channelName = "Cinema Action Max",
            category = "Hollywood Live",
            viewersCount = 24100,
            streamDuration = "02:18:40",
            thumbnailUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=800&q=80",
            description = "Matangazo ya moja kwa moja ya filamu maarufu za mapigano bila kukatiza.",
            relatedMovieId = "m5"
        )
    )

    fun getInitialMovies(): List<Movie> = listOf(
        Movie(
            id = "m1",
            title = "Safari ya Siri",
            swahiliTitle = "Safari ya Siri: Kivuli cha Ukweli",
            tagline = "Siri ikifunuliwa, hakuna anayebaki salama.",
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80",
            localPosterRes = R.drawable.hero_safari_ya_siri,
            rating = 9.2f,
            matchPercentage = 98,
            voteCount = 4280,
            releaseYear = 2025,
            duration = "2h 14m",
            ageRating = "16+",
            quality = "4K Ultra HD",
            genres = listOf("Bongo Movie", "Drama", "Mystery", "Action"),
            overviewSwahili = "Filamu ya kusisimua ya Kiswahili inayosimulia mkasa wa kijana mpekuzi anayegundua njama nzito ya usaliti katika mitaa ya kihistoria ya pwani. Mambo yanapozidi kuwa magumu, lazima achague kati ya familia na ukweli utakaoitikisa jamii nzima.",
            overviewEnglish = "A gripping East African mystery thriller following an investigator who uncovers a web of betrayal in historic coastal streets. As tensions rise, he must choose between family loyalty and the truth that could shake the nation.",
            director = "Amil Shivji & Seko Shamte",
            cast = listOf(
                CastMember("Gudrun Columbus", "Amina", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80"),
                CastMember("Idris Sultan", "Inspector Juma", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80"),
                CastMember("Ernest Napoleon", "Salim", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&q=80"),
                CastMember("Yvonne Cherrie", "Mama Maria", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200&q=80")
            ),
            category = MovieCategory.BONGO_AFRICAN,
            trailerTitle = "Safari ya Siri - Official Swahili Cinema Trailer",
            trailerDuration = "2:18",
            isFeatured = true
        ),
        Movie(
            id = "m2",
            title = "Beyond the Horizon",
            swahiliTitle = "Zaidi ya Upeo: Safari ya Angani",
            tagline = "Katika giza la angani, matumaini yanaangaza.",
            posterUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1200&q=80",
            localPosterRes = R.drawable.hero_scifi_action,
            rating = 8.9f,
            matchPercentage = 95,
            voteCount = 18450,
            releaseYear = 2025,
            duration = "2h 38m",
            ageRating = "PG-13",
            quality = "IMAX 4K",
            genres = listOf("Sci-Fi", "Action", "Adventure"),
            overviewSwahili = "Wakati dunia inakabiliwa na uhaba mkubwa wa nishati, timu ya wanaanga hodari inasafiri kupitia tundu la minyoo kuokoa mustakabali wa binadamu.",
            overviewEnglish = "As Earth faces an unprecedented crisis, a courageous crew of astronauts embarks on a journey through a spatial rift.",
            director = "Denis Villeneuve",
            cast = listOf(
                CastMember("David Oyelowo", "Commander Vance", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=200&q=80"),
                CastMember("Lupita Nyong'o", "Dr. Zola", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80")
            ),
            category = MovieCategory.SCI_FI,
            trailerTitle = "Beyond the Horizon - Teaser Trailer",
            trailerDuration = "2:45",
            isFeatured = true
        ),
        Movie(
            id = "m3",
            title = "Vuta N'Kuvute",
            originalTitle = "Tug of War",
            swahiliTitle = "Vuta N'Kuvute (Mapambano ya Mapenzi)",
            tagline = "Mapenzi yaliyokatazwa katikati ya mapinduzi ya uhuru.",
            posterUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=1200&q=80",
            rating = 8.8f,
            matchPercentage = 94,
            voteCount = 3120,
            releaseYear = 2022,
            duration = "1h 32m",
            ageRating = "16+",
            quality = "Full HD",
            genres = listOf("Bongo Movie", "Drama", "Historia", "Romance"),
            overviewSwahili = "Katika miaka ya 1950 huko Zanzibar chini ya ukoloni wa Uingereza, Denge mpigania uhuru anakutana na Yasmin binti aliyekimbia ndoa ya kulazimishwa.",
            overviewEnglish = "Set in 1950s British colonial Zanzibar, a young revolutionary falls in love with an Indian-Zanzibari woman seeking freedom.",
            director = "Amil Shivji",
            cast = listOf(
                CastMember("Gudrun Columbus", "Denge", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80"),
                CastMember("Ikhlas Gafur", "Yasmin", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80")
            ),
            category = MovieCategory.BONGO_AFRICAN,
            trailerTitle = "Vuta N'Kuvute - Official Cinema Trailer",
            trailerDuration = "1:55"
        ),
        Movie(
            id = "m4",
            title = "Binti",
            swahiliTitle = "Binti: Sauti ya Mwanamke",
            tagline = "Wanawake wanne, ndoto zao na nguvu ya maisha ya Dar es Salaam.",
            posterUrl = "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1514306191717-452ec28c7814?w=1200&q=80",
            rating = 8.6f,
            matchPercentage = 91,
            voteCount = 2890,
            releaseYear = 2021,
            duration = "1h 45m",
            ageRating = "13+",
            quality = "Full HD",
            genres = listOf("Bongo Movie", "Drama", "Jamii"),
            overviewSwahili = "Hadithi inayowakutanisha wanawake wanne katika jiji lenye shamrashamra la Dar es Salaam wakipambana na changamoto za maisha.",
            overviewEnglish = "Four contemporary Tanzanian women navigate love, career ambition, and personal autonomy in vibrant Dar es Salaam.",
            director = "Seko Shamte",
            cast = listOf(
                CastMember("Bertha Robert", "Tumaini", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80")
            ),
            category = MovieCategory.BONGO_AFRICAN,
            trailerTitle = "Binti - Official Trailer",
            trailerDuration = "2:10"
        ),
        Movie(
            id = "m5",
            title = "Gladiator II",
            swahiliTitle = "Gladiator II: Damu na Heshima",
            tagline = "Uwanja wa Colosseum unamwita shujaa mpya.",
            posterUrl = "https://images.unsplash.com/photo-1533928298208-27ff66555d8d?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=1200&q=80",
            rating = 8.7f,
            matchPercentage = 96,
            voteCount = 22100,
            releaseYear = 2024,
            duration = "2h 28m",
            ageRating = "R",
            quality = "4K Ultra HD",
            genres = listOf("Action", "Drama", "Historia"),
            overviewSwahili = "Miaka kadhaa baada ya kifo cha Maximus, Lucius analazimika kuingia kwenye uwanja wa Colosseum.",
            overviewEnglish = "Years after Maximus' sacrifice, Lucius enters the Colosseum after his home is conquered.",
            director = "Ridley Scott",
            cast = listOf(
                CastMember("Paul Mescal", "Lucius", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&q=80")
            ),
            category = MovieCategory.NOW_PLAYING,
            trailerTitle = "Gladiator II - Final Epic Trailer",
            trailerDuration = "2:32",
            isFeatured = true
        ),
        Movie(
            id = "m6",
            title = "Nyara: The Kidnapping",
            swahiliTitle = "Nyara: Vita vya Uokoaji",
            tagline = "Dakika 60 za kuokoa maisha ya mtoto wake.",
            posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=1200&q=80",
            rating = 8.4f,
            matchPercentage = 89,
            voteCount = 1950,
            releaseYear = 2020,
            duration = "1h 50m",
            ageRating = "16+",
            quality = "Full HD",
            genres = listOf("Bongo Movie", "Action", "Thriller"),
            overviewSwahili = "Binti wa tajiri mkubwa anatekwa nyara jijini Dar es Salaam na kikosi kinaingia kazini.",
            overviewEnglish = "When a wealthy merchant's daughter is kidnapped, an elite operative races the clock.",
            director = "Ram Ally",
            cast = listOf(
                CastMember("Godliver Gordian", "Agent Rehema", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80")
            ),
            category = MovieCategory.ACTION,
            trailerTitle = "Nyara: The Kidnapping - Official Action Trailer",
            trailerDuration = "2:04"
        ),
        Movie(
            id = "m7",
            title = "Dune: Part Two",
            swahiliTitle = "Dune: Sehemu ya Pili",
            tagline = "Shujaa atainuka kutoka kwenye mchanga wa jangwa.",
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1469474968028-56623f02e42e?w=1200&q=80",
            rating = 9.1f,
            matchPercentage = 99,
            voteCount = 38900,
            releaseYear = 2024,
            duration = "2h 46m",
            ageRating = "PG-13",
            quality = "IMAX 4K",
            genres = listOf("Sci-Fi", "Adventure", "Drama"),
            overviewSwahili = "Paul Atreides anaungana na wenyeji wa Fremen kutafuta kisasi dhidi ya walioharibu familia yake.",
            overviewEnglish = "Paul Atreides unites with Chani and the Fremen to seek revenge.",
            director = "Denis Villeneuve",
            cast = listOf(
                CastMember("Timothée Chalamet", "Paul Atreides", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&q=80")
            ),
            category = MovieCategory.TOP_RATED,
            trailerTitle = "Dune 2 - Official Cinematic Trailer",
            trailerDuration = "3:02"
        ),
        Movie(
            id = "m8",
            title = "Spider-Man: Across the Spider-Verse",
            swahiliTitle = "Spider-Man: Safari ya Ulimwengu Nyingi",
            tagline = "Si rahisi kuwa shujaa wa kila ulimwengu.",
            posterUrl = "https://images.unsplash.com/photo-1635805737707-575885ab0820?w=800&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=1200&q=80",
            rating = 9.0f,
            matchPercentage = 97,
            voteCount = 34500,
            releaseYear = 2023,
            duration = "2h 20m",
            ageRating = "PG",
            quality = "4K Ultra HD",
            genres = listOf("Animation", "Action", "Adventure"),
            overviewSwahili = "Miles Morales anarushwa kwenye Ulimwengu mwingi ambapo anakutana na timu ya watu wa Spider.",
            overviewEnglish = "Miles Morales catapults across the Multiverse.",
            director = "Joaquim Dos Santos",
            cast = listOf(
                CastMember("Shameik Moore", "Miles Morales", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80")
            ),
            category = MovieCategory.ANIMATION,
            trailerTitle = "Spider-Verse Trailer",
            trailerDuration = "2:25"
        )
    )
}
