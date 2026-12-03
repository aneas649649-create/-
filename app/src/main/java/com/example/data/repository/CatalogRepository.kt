package com.example.data.repository

import com.example.data.local.CinemaDao
import com.example.data.model.EpisodeEntity
import com.example.data.model.FavoriteEntity
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

class CatalogRepository(private val dao: CinemaDao) {

    fun observeAllShows(): Flow<List<ShowEntity>> = dao.observeAllShows()
    fun observeShowById(showId: Long): Flow<ShowEntity?> = dao.observeShowById(showId)
    fun observeAllSeasons(): Flow<List<SeasonEntity>> = dao.observeAllSeasons()
    fun observeSeasonsForShow(showId: Long): Flow<List<SeasonEntity>> = dao.observeSeasonsForShow(showId)
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>> = dao.observeAllEpisodes()
    fun observeEpisodesForSeason(seasonId: Long): Flow<List<EpisodeEntity>> = dao.observeEpisodesForSeason(seasonId)
    fun observeEpisodesForShow(showId: Long): Flow<List<EpisodeEntity>> = dao.observeEpisodesForShow(showId)
    fun observeEpisodeById(episodeId: Long): Flow<EpisodeEntity?> = dao.observeEpisodeById(episodeId)

    fun observeFavoriteShowIds(userId: Long): Flow<List<Long>> = dao.observeFavoriteShowIds(userId)
    fun observeWatchHistory(userId: Long): Flow<List<WatchHistoryEntity>> = dao.observeWatchHistory(userId)

    suspend fun toggleFavorite(userId: Long, showId: Long) {
        if (dao.isFavorite(userId, showId)) {
            dao.deleteFavorite(userId, showId)
        } else {
            dao.insertFavorite(FavoriteEntity(userId = userId, showId = showId))
        }
    }

    suspend fun recordWatchProgress(
        userId: Long,
        episodeId: Long,
        showId: Long,
        seasonId: Long,
        positionMs: Long,
        completed: Boolean
    ) {
        dao.upsertWatchHistory(
            WatchHistoryEntity(
                userId = userId,
                episodeId = episodeId,
                showId = showId,
                seasonId = seasonId,
                positionMs = positionMs,
                completed = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun requireAdmin(actingUserId: Long) {
        val user = dao.getUserById(actingUserId)
        if (user == null || !user.isAdmin) {
            throw SecurityException("عذراً، هذه الصلاحية محصورة بالمشرف فقط.")
        }
    }

    suspend fun saveShow(actingUserId: Long, show: ShowEntity): Result<Long> = runCatching {
        requireAdmin(actingUserId)
        require(show.titleAr.isNotBlank()) { "يرجى كتابة اسم العمل بالعربية" }
        require(show.genresCsv.isNotBlank()) { "يرجى اختيار نوع واحد على الأقل" }
        if (show.id == 0L) {
            val id = dao.insertShow(show)
            // Automatically create Season 1 for newly added show
            dao.insertSeason(
                SeasonEntity(
                    showId = id,
                    seasonNumber = 1,
                    title = "الموسم الأول",
                    releaseYear = show.releaseYear
                )
            )
            id
        } else {
            dao.updateShow(show)
            show.id
        }
    }

    suspend fun deleteShow(actingUserId: Long, showId: Long): Result<Unit> = runCatching {
        requireAdmin(actingUserId)
        dao.deleteShowById(showId)
    }

    suspend fun addSeason(
        actingUserId: Long,
        showId: Long,
        seasonNumber: Int,
        title: String,
        releaseYear: Int
    ): Result<Long> = runCatching {
        requireAdmin(actingUserId)
        require(seasonNumber > 0) { "رقم الموسم يجب أن يكون أكبر من 0" }
        require(title.isNotBlank()) { "يرجى إدخال عنوان الموسم" }
        dao.insertSeason(
            SeasonEntity(
                showId = showId,
                seasonNumber = seasonNumber,
                title = title.trim(),
                releaseYear = releaseYear
            )
        )
    }

    suspend fun deleteSeason(actingUserId: Long, seasonId: Long): Result<Unit> = runCatching {
        requireAdmin(actingUserId)
        dao.deleteSeasonById(seasonId)
    }

    suspend fun saveEpisode(actingUserId: Long, episode: EpisodeEntity): Result<Long> = runCatching {
        requireAdmin(actingUserId)
        require(episode.title.isNotBlank()) { "يرجى إدخال عنوان الحلقة" }
        require(episode.videoUrl.isNotBlank()) { "يرجى إدخال رابط الفيديو" }
        require(episode.episodeNumber > 0) { "رقم الحلقة غير صحيح" }
        if (episode.id == 0L) {
            dao.insertEpisode(episode)
        } else {
            dao.updateEpisode(episode)
            episode.id
        }
    }

    suspend fun deleteEpisode(actingUserId: Long, episodeId: Long): Result<Unit> = runCatching {
        requireAdmin(actingUserId)
        dao.deleteEpisodeById(episodeId)
    }
}
