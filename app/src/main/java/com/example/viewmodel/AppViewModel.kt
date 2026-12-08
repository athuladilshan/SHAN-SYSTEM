package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    private val activeDownloadJobs = mutableMapOf<String, Job>()

    // --- State Pools ---
    val allDramas: StateFlow<List<Drama>>
    val trendingDramas: StateFlow<List<Drama>>
    val latestDramas: StateFlow<List<Drama>>
    val popularDramas: StateFlow<List<Drama>>
    val recommendedDramas: StateFlow<List<Drama>>
    val newEpisodesDramas: StateFlow<List<Drama>>
    val favorites: StateFlow<List<Favorite>>
    val watchHistory: StateFlow<List<WatchHistory>>
    val downloads: StateFlow<List<DownloadItem>>
    val userProfile: StateFlow<UserProfile?>
    val notifications: StateFlow<List<NotificationItem>>
    val wallpapers: StateFlow<List<Wallpaper>>

    // --- Interactive Search UI States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("සියල්ල") // "සියල්ල" = All in Sinhala
    val selectedCategory = _selectedCategory.asStateFlow()

    // --- Computed Filtered Dramas Flow ---
    val filteredDramas: StateFlow<List<Drama>>

    // --- Dynamic Background State ---
    val currentWallpaper: StateFlow<Wallpaper?>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())

        // Spark database seeding on thread loop
        viewModelScope.launch {
            repository.initializeDefaultData()
        }

        // Initialize state bindings
        allDramas = repository.allDramas.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        trendingDramas = repository.trendingDramas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        latestDramas = repository.latestDramas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        popularDramas = repository.popularDramas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        recommendedDramas = repository.recommendedDramas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        newEpisodesDramas = repository.newEpisodesDramas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        favorites = repository.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        watchHistory = repository.watchHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        downloads = repository.downloads.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        userProfile = repository.userProfile.stateIn(viewModelScope, SharingStarted.Eagerly, null)
        notifications = repository.notifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        wallpapers = repository.wallpapers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        // Filter engine
        filteredDramas = combine(allDramas, searchQuery, selectedCategory) { dramas, query, cat ->
            dramas.filter { drama ->
                val matchesQuery = query.isBlank() || 
                        drama.title.contains(query, ignoreCase = true) || 
                        drama.titleSinhala.contains(query, ignoreCase = true) ||
                        drama.descriptionSinhala.contains(query, ignoreCase = true)

                val matchesCat = cat == "සියල්ල" || 
                        drama.category.equals(translateCategoryToEnglish(cat), ignoreCase = true)

                matchesQuery && matchesCat
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Connect dynamic wallpaper state to database
        currentWallpaper = combine(userProfile, wallpapers) { profile, wallpaperList ->
            val wallId = profile?.selectedWallpaperId ?: "dark_ambient"
            wallpaperList.find { it.id == wallId } ?: wallpaperList.find { it.id == "dark_ambient" }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    }

    // Translate UI Tamil-Sinhala Categories to Database English Fields
    private fun translateCategoryToEnglish(sinhalaCat: String): String {
        return when (sinhalaCat) {
            "ක්‍රියාදාම" -> "Action"
            "විකට" -> "Comedy"
            "බියජනක" -> "Horror"
            "ආදරණීය" -> "Romance"
            "කුතුහලයෙන්" -> "Thriller"
            "මනඃකල්පිත" -> "Fantasy"
            "ඓතිහාසික" -> "Historical"
            "ජනප්‍රිය" -> "Trending"
            else -> sinhalaCat
        }
    }

    // --- Search Actions ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    // --- Authentication Flow ---
    fun signInWithGoogle(email: String = "athuladilshan2006@gmail.com", name: String = "Athula Dilshan") {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveUserProfile(
                current.copy(
                    username = name,
                    email = email,
                    isLoggedIn = true,
                    profilePhotoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?q=80&w=150&auto=format&fit=crop" // Default avatar
                )
            )
            repository.addNotification(
                "පද්ධතියට සාර්ථකව ඇතුළු විය",
                "සාදරයෙන් පිළිගනිමු $name, ඔබගේ Google ගිණුම සාර්ථකව සම්බන්ධ කරන ලදී."
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveUserProfile(
                current.copy(
                    isLoggedIn = false
                )
            )
        }
    }

    fun updateProfile(username: String, photoUrl: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveUserProfile(
                current.copy(
                    username = username,
                    profilePhotoUrl = photoUrl
                )
            )
        }
    }

    // --- Favorite Toggle ---
    fun toggleFavorite(dramaId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(dramaId)
        }
    }

    fun getEpisodesForDrama(dramaId: String): Flow<List<Episode>> {
        return repository.getEpisodesForDrama(dramaId)
    }

    fun isFavorite(dramaId: String): Flow<Boolean> {
        return repository.isFavorite(dramaId)
    }

    // --- Wallpaper Operations ---
    fun changeWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveUserProfile(current.copy(selectedWallpaperId = wallpaperId))
        }
    }

    // --- Dynamic Mock Download Scheduler ---
    fun startDownload(episode: Episode, dramaTitle: String) {
        val episodeId = episode.id
        // Prevent duplicate downloads
        if (activeDownloadJobs.containsKey(episodeId)) return

        val job = viewModelScope.launch {
            var progress = 0.0f
            val downloadItem = DownloadItem(
                id = episodeId,
                dramaId = episode.dramaId,
                dramaTitle = dramaTitle,
                episodeNumber = episode.episodeNumber,
                episodeTitle = episode.titleSinhala,
                progress = progress,
                status = "DOWNLOADING",
                sizeMb = episode.sizeMb
            )
            repository.saveDownload(downloadItem)

            while (progress < 1.0f) {
                delay(800) // Simulates realistic high-speed broadband progress ticking
                progress += (0.10f + (0.05f * (0..3).random().toFloat()))
                if (progress > 1.0f) progress = 1.0f

                repository.saveDownload(
                    downloadItem.copy(
                        progress = progress,
                        status = if (progress >= 1.0f) "COMPLETED" else "DOWNLOADING",
                        localPath = if (progress >= 1.0f) "/sdcard/Download/shankdrama/${episode.id}.mp4" else ""
                    )
                )
            }
            
            // Add automatic local watch alerts
            repository.addNotification(
                "බාගත කිරීම සාර්ථකයි",
                "කථාංගය '${episode.titleSinhala}' සාර්ථකව බාගත විය. දැන් එය offline නැරඹිය හැක."
            )
            activeDownloadJobs.remove(episodeId)
        }
        activeDownloadJobs[episodeId] = job
    }

    fun cancelDownload(episodeId: String) {
        activeDownloadJobs[episodeId]?.cancel()
        activeDownloadJobs.remove(episodeId)
        viewModelScope.launch {
            repository.deleteDownload(episodeId)
        }
    }

    // --- Watch progress tracker ---
    fun saveWatchProgress(dramaId: String, episodeId: String, currentPositionMs: Long, totalDurationMs: Long) {
        viewModelScope.launch {
            repository.saveWatchHistory(dramaId, episodeId, currentPositionMs, totalDurationMs)
        }
    }

    // --- Admin Control Services ---
    fun adminAddNewDrama(
        title: String,
        titleSinhala: String,
        description: String,
        descriptionSinhala: String,
        category: String,
        releaseYear: Int,
        rating: Double,
        trailerId: String,
        isTrending: Boolean,
        isLatest: Boolean
    ) {
        viewModelScope.launch {
            val newId = "drama_" + System.currentTimeMillis()
            val drama = Drama(
                id = newId,
                title = title,
                titleSinhala = titleSinhala,
                description = description,
                descriptionSinhala = descriptionSinhala,
                posterUrl = "https://images.unsplash.com/photo-1578301978693-85fa9c0320b9?q=80&w=600&auto=format&fit=crop", // Majestic premium dark graphic
                rating = rating,
                releaseYear = releaseYear,
                category = category,
                trailerYoutubeId = trailerId,
                isTrending = isTrending,
                isLatest = isLatest,
                isRecommended = true,
                isPopular = false,
                isNewEpisodes = true
            )
            repository.insertDrama(drama)

            // Seed default episode items for it immediately to make it instantly playable
            val newEpisodes = listOf(
                Episode(
                    id = "${newId}_ep_1",
                    dramaId = newId,
                    episodeNumber = 1,
                    title = "Episode 1",
                    titleSinhala = "කොටස 1 - සාර්ථකව එක් කරන ලදී",
                    durationSec = 3600,
                    sizeMb = 340,
                    videoUrl1080p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    videoUrl720p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    videoUrl480p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    videoUrl360p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                ),
                Episode(
                    id = "${newId}_ep_2",
                    dramaId = newId,
                    episodeNumber = 2,
                    title = "Episode 2",
                    titleSinhala = "කොටස 2 - සාර්ථකව එක් කරන ලදී",
                    durationSec = 3800,
                    sizeMb = 360,
                    videoUrl1080p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    videoUrl720p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    videoUrl480p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    videoUrl360p = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                )
            )
            repository.insertEpisodes(newEpisodes)

            // Notify users dynamically
            sendAdminNotification(
                title = "නව නාට්‍යයක් එක් කරන ලදී!",
                message = "'$titleSinhala' දැන් SHAN K DRAMA හි නැරඹීමට සූදානම්."
            )
        }
    }

    fun sendAdminNotification(title: String, message: String) {
        viewModelScope.launch {
            repository.addNotification(title, message)
        }
    }

    fun deleteDrama(dramaId: String) {
        viewModelScope.launch {
            repository.deleteDrama(dramaId)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }
}
