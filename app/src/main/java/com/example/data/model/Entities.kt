package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dramas")
data class Drama(
    @PrimaryKey val id: String,
    val title: String,
    val titleSinhala: String,
    val description: String,
    val descriptionSinhala: String,
    val posterUrl: String,
    val rating: Double,
    val releaseYear: Int,
    val category: String, // e.g. "Action", "Comedy", "Thriller", "Romance", "Horror", "Fantasy", "Historical", "Trending"
    val trailerYoutubeId: String,
    val isTrending: Boolean = false,
    val isLatest: Boolean = false,
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false,
    val isNewEpisodes: Boolean = false
)

@Entity(tableName = "episodes")
data class Episode(
    @PrimaryKey val id: String,
    val dramaId: String,
    val episodeNumber: Int,
    val title: String,
    val titleSinhala: String,
    val durationSec: Int,
    val sizeMb: Int,
    // Quality URL links
    val videoUrl1080p: String,
    val videoUrl720p: String,
    val videoUrl480p: String,
    val videoUrl360p: String
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val dramaId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistory(
    @PrimaryKey val dramaId: String,
    val episodeId: String,
    val watchedPositionMs: Long,
    val totalDurationMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey val id: String, // Episode ID
    val dramaId: String,
    val dramaTitle: String,
    val episodeNumber: Int,
    val episodeTitle: String,
    val progress: Float, // 0.0 to 1.0
    val status: String, // "PENDING", "DOWNLOADING", "COMPLETED", "FAILED"
    val sizeMb: Int,
    val localPath: String = ""
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String = "default_user",
    val username: String = "Shan Guest",
    val email: String = "guest@shankdrama.com",
    val profilePhotoUrl: String = "",
    val selectedWallpaperId: String = "dark_ambient",
    val isLoggedIn: Boolean = false
)

@Entity(tableName = "wallpapers")
data class Wallpaper(
    @PrimaryKey val id: String,
    val nameSinhala: String,
    val colorHex: String,
    val secondColorHex: String
)
