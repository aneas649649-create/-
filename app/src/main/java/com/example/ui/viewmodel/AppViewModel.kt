package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.EpisodeEntity
import com.example.data.model.MediaFilter
import com.example.data.model.MediaType
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.UserEntity
import com.example.data.model.WatchHistoryEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.CatalogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val authRepository: AuthRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _mediaFilter = MutableStateFlow(MediaFilter.ALL)
    val mediaFilter: StateFlow<MediaFilter> = _mediaFilter.asStateFlow()

    private val _selectedGenre = MutableStateFlow("الكل")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    val allShows: StateFlow<List<ShowEntity>> = catalogRepository.observeAllShows()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSeasons: StateFlow<List<SeasonEntity>> = catalogRepository.observeAllSeasons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEpisodes: StateFlow<List<EpisodeEntity>> = catalogRepository.observeAllEpisodes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredShows: StateFlow<List<ShowEntity>> = combine(
        allShows,
        _searchQuery,
        _mediaFilter,
        _selectedGenre
    ) { shows, query, typeFilter, genre ->
        val trimmedQuery = query.trim().lowercase()
        shows.filter { show ->
            val matchesType = when (typeFilter) {
                MediaFilter.ALL -> true
                MediaFilter.SERIES -> show.mediaType == MediaType.SERIES.code
                MediaFilter.ANIME -> show.mediaType == MediaType.ANIME.code
            }
            val matchesGenre = genre == "الكل" || show.genresList().any { it == genre }
            val matchesQuery = trimmedQuery.isEmpty() ||
                show.titleAr.lowercase().contains(trimmedQuery) ||
                show.titleEn.lowercase().contains(trimmedQuery) ||
                show.synopsis.lowercase().contains(trimmedQuery) ||
                show.genresCsv.lowercase().contains(trimmedQuery)
            matchesType && matchesGenre && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoriteShowIds: StateFlow<Set<Long>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptySet())
        else catalogRepository.observeFavoriteShowIds(user.id).map { it.toSet() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    val watchHistory: StateFlow<List<WatchHistoryEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else catalogRepository.observeWatchHistory(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            authRepository.initialize()
            _isInitialized.value = true
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateMediaFilter(filter: MediaFilter) {
        _mediaFilter.value = filter
    }

    fun updateSelectedGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            authRepository.login(email, password)
                .onFailure { _authError.value = it.message ?: "تعذر تسجيل الدخول" }
            _authLoading.value = false
        }
    }

    fun registerViewer(displayName: String, email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            authRepository.registerViewer(displayName, email, password)
                .onFailure { _authError.value = it.message ?: "تعذر إنشاء الحساب" }
            _authLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _searchQuery.value = ""
            _mediaFilter.value = MediaFilter.ALL
            _selectedGenre.value = "الكل"
        }
    }

    fun toggleFavorite(showId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.toggleFavorite(user.id, showId)
        }
    }

    fun recordWatchProgress(
        episode: EpisodeEntity,
        positionMs: Long,
        completed: Boolean
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.recordWatchProgress(
                userId = user.id,
                episodeId = episode.id,
                showId = episode.showId,
                seasonId = episode.seasonId,
                positionMs = positionMs,
                completed = completed
            )
        }
    }

    fun observeShow(showId: Long): Flow<ShowEntity?> = catalogRepository.observeShowById(showId)
    fun observeSeasons(showId: Long): Flow<List<SeasonEntity>> = catalogRepository.observeSeasonsForShow(showId)
    fun observeEpisodesForShow(showId: Long): Flow<List<EpisodeEntity>> = catalogRepository.observeEpisodesForShow(showId)
    fun observeEpisodesForSeason(seasonId: Long): Flow<List<EpisodeEntity>> = catalogRepository.observeEpisodesForSeason(seasonId)
    fun observeEpisode(episodeId: Long): Flow<EpisodeEntity?> = catalogRepository.observeEpisodeById(episodeId)

    // Admin-only mutations
    fun saveShow(show: ShowEntity, onSuccess: (Long) -> Unit = {}) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.saveShow(user.id, show)
                .onSuccess { id ->
                    _statusMessage.value = if (show.id == 0L) "تمت إضافة العمل بنجاح" else "تم تحديث بيانات العمل"
                    onSuccess(id)
                }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    fun deleteShow(showId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.deleteShow(user.id, showId)
                .onSuccess { _statusMessage.value = "تم حذف العمل وجميع مواسمه وحلقاته" }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    fun addSeason(showId: Long, seasonNumber: Int, title: String, releaseYear: Int, onSuccess: () -> Unit = {}) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.addSeason(user.id, showId, seasonNumber, title, releaseYear)
                .onSuccess {
                    _statusMessage.value = "تمت إضافة الموسم بنجاح"
                    onSuccess()
                }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    fun deleteSeason(seasonId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.deleteSeason(user.id, seasonId)
                .onSuccess { _statusMessage.value = "تم حذف الموسم وحلقاته" }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    fun saveEpisode(episode: EpisodeEntity, onSuccess: () -> Unit = {}) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.saveEpisode(user.id, episode)
                .onSuccess {
                    _statusMessage.value = if (episode.id == 0L) "تمت إضافة الحلقة بنجاح" else "تم تحديث الحلقة"
                    onSuccess()
                }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    fun deleteEpisode(episodeId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            catalogRepository.deleteEpisode(user.id, episodeId)
                .onSuccess { _statusMessage.value = "تم حذف الحلقة" }
                .onFailure { _statusMessage.value = it.message ?: "غير مصرح بهذه العملية" }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val catalogRepository: CatalogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(authRepository, catalogRepository) as T
        }
    }
}
