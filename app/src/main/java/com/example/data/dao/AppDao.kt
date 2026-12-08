package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Dramas ---
    @Query("SELECT * FROM dramas")
    fun getAllDramas(): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE id = :id")
    fun getDramaById(id: String): Flow<Drama?>

    @Query("SELECT * FROM dramas WHERE id = :id")
    suspend fun getDramaByIdSync(id: String): Drama?

    @Query("SELECT * FROM dramas WHERE category = :category")
    fun getDramasByCategory(category: String): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE isTrending = 1")
    fun getTrendingDramas(): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE isLatest = 1")
    fun getLatestDramas(): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE isPopular = 1")
    fun getPopularDramas(): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE isRecommended = 1")
    fun getRecommendedDramas(): Flow<List<Drama>>

    @Query("SELECT * FROM dramas WHERE isNewEpisodes = 1")
    fun getNewEpisodesDramas(): Flow<List<Drama>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrama(drama: Drama)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDramas(dramas: List<Drama>)

    @Query("DELETE FROM dramas WHERE id = :id")
    suspend fun deleteDramaById(id: String)

    @Query("DELETE FROM dramas")
    suspend fun clearAllDramas()

    // --- Episodes ---
    @Query("SELECT * FROM episodes WHERE dramaId = :dramaId ORDER BY episodeNumber ASC")
    fun getEpisodesForDrama(dramaId: String): Flow<List<Episode>>

    @Query("SELECT * FROM episodes WHERE id = :id")
    suspend fun getEpisodeById(id: String): Episode?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: Episode)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<Episode>)

    @Query("DELETE FROM episodes WHERE dramaId = :dramaId")
    suspend fun deleteEpisodesByDrama(dramaId: String)

    // --- Favorites ---
    @Query("SELECT * FROM favorites")
    fun getAllFavoritesFlow(): Flow<List<Favorite>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE dramaId = :dramaId)")
    fun isFavoriteFlow(dramaId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE dramaId = :dramaId)")
    suspend fun isFavoriteSync(dramaId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE dramaId = :dramaId")
    suspend fun removeFavorite(dramaId: String)

    // --- Watch History ---
    @Query("SELECT * FROM watch_history ORDER BY timestamp DESC")
    fun getWatchHistoryFlow(): Flow<List<WatchHistory>>

    @Query("SELECT * FROM watch_history WHERE dramaId = :dramaId LIMIT 1")
    suspend fun getWatchHistoryForDrama(dramaId: String): WatchHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWatchHistory(history: WatchHistory)

    @Query("DELETE FROM watch_history WHERE dramaId = :dramaId")
    suspend fun deleteWatchHistoryForDrama(dramaId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearWatchHistory()

    // --- Downloads ---
    @Query("SELECT * FROM downloads ORDER BY id DESC")
    fun getDownloadsFlow(): Flow<List<DownloadItem>>

    @Query("SELECT * FROM downloads WHERE id = :episodeId")
    fun getDownloadFlow(episodeId: String): Flow<DownloadItem?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadItem)

    @Query("DELETE FROM downloads WHERE id = :episodeId")
    suspend fun deleteDownload(episodeId: String)

    // --- Profiles ---
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    fun getUserProfile(userId: String = "default_user"): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    suspend fun getUserProfileSync(userId: String = "default_user"): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotificationsFlow(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItem)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Int)

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    // --- Wallpapers ---
    @Query("SELECT * FROM wallpapers")
    fun getWallpapersFlow(): Flow<List<Wallpaper>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<Wallpaper>)
}
