package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val appDao: AppDao) {

    // --- Flows ---
    val allDramas: Flow<List<Drama>> = appDao.getAllDramas()
    val trendingDramas: Flow<List<Drama>> = appDao.getTrendingDramas()
    val latestDramas: Flow<List<Drama>> = appDao.getLatestDramas()
    val popularDramas: Flow<List<Drama>> = appDao.getPopularDramas()
    val recommendedDramas: Flow<List<Drama>> = appDao.getRecommendedDramas()
    val newEpisodesDramas: Flow<List<Drama>> = appDao.getNewEpisodesDramas()
    val favorites: Flow<List<Favorite>> = appDao.getAllFavoritesFlow()
    val watchHistory: Flow<List<WatchHistory>> = appDao.getWatchHistoryFlow()
    val downloads: Flow<List<DownloadItem>> = appDao.getDownloadsFlow()
    val userProfile: Flow<UserProfile?> = appDao.getUserProfile()
    val notifications: Flow<List<NotificationItem>> = appDao.getNotificationsFlow()
    val wallpapers: Flow<List<Wallpaper>> = appDao.getWallpapersFlow()

    // --- Queries ---
    fun getDramaById(id: String): Flow<Drama?> = appDao.getDramaById(id)
    suspend fun getDramaByIdSync(id: String): Drama? = appDao.getDramaByIdSync(id)
    fun getEpisodesForDrama(dramaId: String): Flow<List<Episode>> = appDao.getEpisodesForDrama(dramaId)
    fun isFavorite(dramaId: String): Flow<Boolean> = appDao.isFavoriteFlow(dramaId)
    fun getDramasByCategory(category: String): Flow<List<Drama>> = appDao.getDramasByCategory(category)
    fun getDownloadFlow(episodeId: String): Flow<DownloadItem?> = appDao.getDownloadFlow(episodeId)

    // --- Writes ---
    suspend fun insertDrama(drama: Drama) = appDao.insertDrama(drama)
    suspend fun deleteDrama(dramaId: String) {
        appDao.deleteDramaById(dramaId)
        appDao.deleteEpisodesByDrama(dramaId)
    }
    suspend fun insertEpisode(episode: Episode) = appDao.insertEpisode(episode)
    suspend fun insertEpisodes(episodes: List<Episode>) = appDao.insertEpisodes(episodes)
    
    suspend fun toggleFavorite(dramaId: String) {
        if (appDao.isFavoriteSync(dramaId)) {
            appDao.removeFavorite(dramaId)
        } else {
            appDao.addFavorite(Favorite(dramaId))
        }
    }

    suspend fun saveWatchHistory(dramaId: String, episodeId: String, positionMs: Long, durationMs: Long) {
        appDao.saveWatchHistory(
            WatchHistory(
                dramaId = dramaId,
                episodeId = episodeId,
                watchedPositionMs = positionMs,
                totalDurationMs = durationMs,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWatchHistory(dramaId: String) = appDao.deleteWatchHistoryForDrama(dramaId)
    suspend fun clearWatchHistory() = appDao.clearWatchHistory()

    suspend fun saveUserProfile(profile: UserProfile) = appDao.saveUserProfile(profile)

    suspend fun saveDownload(download: DownloadItem) = appDao.insertDownload(download)
    suspend fun deleteDownload(episodeId: String) = appDao.deleteDownload(episodeId)

    suspend fun addNotification(title: String, message: String) {
        appDao.insertNotification(NotificationItem(title = title, message = message))
    }
    suspend fun markNotificationRead(id: Int) = appDao.markNotificationAsRead(id)
    suspend fun clearNotifications() = appDao.clearNotifications()

    // --- Dynamic Seeding helper ---
    suspend fun initializeDefaultData() {
        val existingDramas = appDao.getAllDramas().firstOrNull() ?: emptyList()
        if (existingDramas.isNotEmpty()) return

        // 1. Core Wallpaper Presets
        val defaultWallpapers = listOf(
            Wallpaper("dark_ambient", "රාත්‍රී නිහඬතාවය (Deep Blue-Purple)", "#0A0A16", "#14002A"),
            Wallpaper("neon_purple", "නියොන් විදුලිය (Cyberpunk Purple)", "#0C011F", "#031E3D"),
            Wallpaper("cinematic_gold", "සුපිරි සිනමා (Luxury Amber Gold)", "#0A0800", "#1E1200"),
            Wallpaper("galaxy_blue", "විශ්ව නිල් (Galaxy Cobalt Teal)", "#000B1A", "#031F2A")
        )
        appDao.insertWallpapers(defaultWallpapers)

        // 2. Default Logged-Out Guest User Profile
        appDao.saveUserProfile(
            UserProfile(
                id = "default_user",
                username = "අමුත්තා (Guest User)",
                email = "",
                profilePhotoUrl = "",
                selectedWallpaperId = "dark_ambient",
                isLoggedIn = false
            )
        )

        // 3. Prepopulate Premium Localized Korean Dramas
        val mockDramas = listOf(
            Drama(
                id = "cloy",
                title = "Crash Landing on You",
                titleSinhala = "ආදරයේ පියාපත් (Crash Landing on You)",
                description = "A South Korean chaebol heiress accidentally paraglides into North Korea, where an elite army officer decides to help her hide.",
                descriptionSinhala = "දකුණු කොරියානු බිලියනපති වැරදිලාවත් පැරග්ලයිඩරයකින් උතුරු කොරියාවට ඇද වැටේ. ඇයව බේරාගෙන සඟවා තබන හමුදා නිලධාරියෙකු හා ඇය අතර අතිශය දුෂ්කර ආදර අන්දරයක් මෙයින් කියැවේ.",
                posterUrl = "https://images.unsplash.com/photo-1518173946687-a4c8a383392c?q=80&w=600&auto=format&fit=crop", // Warm scenic background
                rating = 9.8,
                releaseYear = 2020,
                category = "Romance",
                trailerYoutubeId = "eXOfg8V-92A", // Real trailer
                isTrending = true,
                isLatest = true,
                isRecommended = true,
                isPopular = true,
                isNewEpisodes = false
            ),
            Drama(
                id = "squid",
                title = "Squid Game",
                titleSinhala = "විෂම ක්‍රීඩාව (Squid Game)",
                description = "Hundreds of cash-strapped players accept a strange invitation to compete in children's games. Inside, a tempting prize awaits with deadly high stakes.",
                descriptionSinhala = "අධික ලෙස ණය වී අතරමං වූ පුද්ගලයින් සිය ගණනක් විශාල මුදල් තෑග්ගක් ලබා ගැනීම සඳහා අද්භූත ළමා ක්‍රීඩා තරඟයකට එක්වෙයි. නමුත් එහි පැරදෙන අයට හිමිවන්නේ මරණයයි.",
                posterUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?q=80&w=600&auto=format&fit=crop", // Neon gaming vibe
                rating = 9.5,
                releaseYear = 2021,
                category = "Thriller",
                trailerYoutubeId = "oqxAJKy0R4I",
                isTrending = true,
                isLatest = false,
                isRecommended = true,
                isPopular = true,
                isNewEpisodes = true
            ),
            Drama(
                id = "goblin",
                title = "Goblin: The Lonely and Great God",
                titleSinhala = "අමරණීය දේවතාවා (Goblin)",
                description = "An immortal goblin needs a human bride to end his eternal life. Along the way, he intersects with a grim reaper and a high school student.",
                descriptionSinhala = "සියවස් ගණනාවක් මුළුල්ලේ ජීවත්වන අමරණීය දේවතාවෙකු තමාගේ මෙම දුක්ඛිත ජීවිතය කෙළවර කිරීම සඳහා මිනිස් මනාලියක් සොයයි. එහිදී මරණයේ දූතයා සහ ශිෂ්‍යාවක ඔහුව මුහුණ දේ.",
                posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?q=80&w=600&auto=format&fit=crop", // Fantasy lighting
                rating = 9.9,
                releaseYear = 2016,
                category = "Fantasy",
                trailerYoutubeId = "6YshYmE4O2c",
                isTrending = false,
                isLatest = false,
                isRecommended = true,
                isPopular = true,
                isNewEpisodes = false
            ),
            Drama(
                id = "kingdom",
                title = "Kingdom",
                titleSinhala = "අළුත් රාජධානිය (Kingdom Zombie)",
                description = "While rumors of an ailing king grip a kingdom, a crown prince becomes their only hope against a mysterious plague overrun by flesh-eating monsters.",
                descriptionSinhala = "ජෝසොන් රාජ්‍යයේ රජු රෝගී වී ඇතැයි පැතිරෙන කටකතා අතරතුර, රාජධානිය පුරා මිනීකන පිසාච වසංගතයක් ව්‍යාප්ත වේ. රට බේරාගැනීමට කිරුළ හිමි කුමාරයාට යුද වදින්නට සිදුවේ.",
                posterUrl = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?q=80&w=600&auto=format&fit=crop", // Dark castle horror
                rating = 9.4,
                releaseYear = 2019,
                category = "Horror",
                trailerYoutubeId = "4l-yI_0uzc8",
                isTrending = true,
                isLatest = true,
                isRecommended = false,
                isPopular = false,
                isNewEpisodes = true
            ),
            Drama(
                id = "mrqueen",
                title = "Mr. Queen",
                titleSinhala = "අගබිසව වූ සූපවේදියා (Mr. Queen)",
                description = "A modern-day chef mysteriously transcends time and gets trapped in the body of a 19th-century Joseon Queen, causing chaotic royal mischief.",
                descriptionSinhala = "වර්තමාන සුපිරි පෝතක සූපවේදියෙකුගේ ආත්මය අත්භූත ලෙස සියවස් ගණනාවක් ආපස්සට ගොස්, ජෝසොන් රාජකීය අගබිසවකගේ ශරීරය තුළ සිරවේ. ඉන්පසුව සිදුවන සිනහවෙන් පිරි කලබැගෑනි පෙළකි.",
                posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?q=80&w=600&auto=format&fit=crop", // Majestic style
                rating = 9.7,
                releaseYear = 2021,
                category = "Comedy",
                trailerYoutubeId = "ZfGf9fKInBw",
                isTrending = false,
                isLatest = true,
                isRecommended = true,
                isPopular = false,
                isNewEpisodes = false
            ),
            Drama(
                id = "healer",
                title = "Healer",
                titleSinhala = "රහස් ආරක්ෂකයා (Healer)",
                description = "An illegal night courier with peak martial art skills teams up with a second-rate tabloid reporter and a famous journalist to solve an old murder.",
                descriptionSinhala = "කිසිවෙකුත් නොදන්නා රහස් රාත්‍රී දූතයෙකු, තරුණ පුවත්පත් වාර්තාකාරියක සහ ජ්‍යෙෂ්ඨ මාධ්‍යවේදියෙකු එක්ව අතීතයේ වළලා දැමූ අපරාධයක සත්‍යය අනාවරණය කරයි.",
                posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?q=80&w=600&auto=format&fit=crop", // Action cyber look
                rating = 9.6,
                releaseYear = 2014,
                category = "Action",
                trailerYoutubeId = "8O6vDIno2Cg",
                isTrending = true,
                isLatest = false,
                isRecommended = false,
                isPopular = true,
                isNewEpisodes = false
            )
        )
        appDao.insertDramas(mockDramas)

        // 4. Seeding Pre-made Localized Episodes with Multiple Qualities
        val mockEpisodes = mutableListOf<Episode>()
        mockDramas.forEach { drama ->
            for (epNum in 1..4) {
                mockEpisodes.add(
                    Episode(
                        id = "${drama.id}_ep_$epNum",
                        dramaId = drama.id,
                        episodeNumber = epNum,
                        title = "Episode $epNum",
                        titleSinhala = "කොටස $epNum - උපසිරැසි සමඟ",
                        durationSec = 3600 + (epNum * 120), // Around 1 hour
                        sizeMb = 320 + (epNum * 15),
                        // Simulated premium links with quality switches
                        videoUrl1080p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                        videoUrl720p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                        videoUrl480p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                        videoUrl360p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                    )
                )
            }
        }
        appDao.insertEpisodes(mockEpisodes)

        // 5. Seeding Notifications
        appDao.insertNotification(
            NotificationItem(
                title = "SHAN K DRAMA වෙත සාදරයෙන් පිළිගනිමු!",
                message = "කොරියානු කොලිටි ඩ්‍රාමා සියල්ලම සිංහල උපසිරැසි සමඟ දැන් ඔබේ ඇඟිලි තුඩටම ලැබී ඇත.",
                timestamp = System.currentTimeMillis() - 86400000
            )
        )
        appDao.insertNotification(
            NotificationItem(
                title = "අලුත්ම කොටස් නිකුත් විය",
                message = "'විෂම ක්‍රීඩාව / Squid Game' නවතම කොටස් දැන් සිංහල උපසිරැසි සමඟ නැරඹිය හැක.",
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
