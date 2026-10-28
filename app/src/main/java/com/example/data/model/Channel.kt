package com.example.data.model

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val currentShow: String,
    val nextShow: String,
    val resolution: String = "HD 1080p",
    val logoUrl: String,
    val isLive: Boolean = true,
    val viewersCount: Int = 1200,
    val description: String = "Chaneli bora ya kuonyesha filamu na vipindi vya kusisimua masaa 24.",
    val serverId: String? = null,
    val streamType: String? = null
)

data class LiveStream(
    val id: String,
    val title: String,
    val channelName: String,
    val category: String,
    val viewersCount: Int,
    val streamDuration: String,
    val thumbnailUrl: String,
    val description: String,
    val isPremier: Boolean = false,
    val relatedMovieId: String? = null
)

data class LiveComment(
    val id: String,
    val userName: String,
    val userAvatar: String,
    val comment: String,
    val timeAgo: String = "Sasa hivi"
)
