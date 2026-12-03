package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.EpisodeEntity
import com.example.data.model.FavoriteEntity
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.UserEntity
import com.example.data.model.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CinemaDao {

    // Users
    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    // Shows
    @Query("SELECT COUNT(*) FROM shows")
    suspend fun getShowCount(): Int

    @Query("SELECT * FROM shows ORDER BY isFeatured DESC, rating DESC, createdAt DESC")
    fun observeAllShows(): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows WHERE id = :showId LIMIT 1")
    fun observeShowById(showId: Long): Flow<ShowEntity?>

    @Query("SELECT * FROM shows WHERE id = :showId LIMIT 1")
    suspend fun getShowById(showId: Long): ShowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShow(show: ShowEntity): Long

    @Update
    suspend fun updateShow(show: ShowEntity)

    @Query("DELETE FROM shows WHERE id = :showId")
    suspend fun deleteShowById(showId: Long)

    // Seasons
    @Query("SELECT * FROM seasons ORDER BY showId ASC, seasonNumber ASC")
    fun observeAllSeasons(): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons WHERE showId = :showId ORDER BY seasonNumber ASC")
    fun observeSeasonsForShow(showId: Long): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons WHERE id = :seasonId LIMIT 1")
    suspend fun getSeasonById(seasonId: Long): SeasonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeason(season: SeasonEntity): Long

    @Query("DELETE FROM seasons WHERE id = :seasonId")
    suspend fun deleteSeasonById(seasonId: Long)

    // Episodes
    @Query("SELECT * FROM episodes ORDER BY seasonId ASC, episodeNumber ASC")
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE seasonId = :seasonId ORDER BY episodeNumber ASC")
    fun observeEpisodesForSeason(seasonId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE showId = :showId ORDER BY seasonId ASC, episodeNumber ASC")
    fun observeEpisodesForShow(showId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE id = :episodeId LIMIT 1")
    fun observeEpisodeById(episodeId: Long): Flow<EpisodeEntity?>

    @Query("SELECT * FROM episodes WHERE id = :episodeId LIMIT 1")
    suspend fun getEpisodeById(episodeId: Long): EpisodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: EpisodeEntity): Long

    @Update
    suspend fun updateEpisode(episode: EpisodeEntity)

    @Query("DELETE FROM episodes WHERE id = :episodeId")
    suspend fun deleteEpisodeById(episodeId: Long)

    @Query("UPDATE episodes SET videoUrl = :newUrl WHERE videoUrl LIKE :legacyPrefix || '%'")
    suspend fun migrateLegacySampleUrls(legacyPrefix: String, newUrl: String)

    // Favorites
    @Query("SELECT showId FROM favorites WHERE userId = :userId")
    fun observeFavoriteShowIds(userId: Long): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND showId = :showId)")
    suspend fun isFavorite(userId: Long, showId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND showId = :showId")
    suspend fun deleteFavorite(userId: Long, showId: Long)

    // Watch History
    @Query("SELECT * FROM watch_history WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeWatchHistory(userId: Long): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchHistory(history: WatchHistoryEntity)
}
