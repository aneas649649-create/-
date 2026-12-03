package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.EpisodeEntity
import com.example.data.model.FavoriteEntity
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.UserEntity
import com.example.data.model.WatchHistoryEntity

@Database(
    entities = [
        UserEntity::class,
        ShowEntity::class,
        SeasonEntity::class,
        EpisodeEntity::class,
        FavoriteEntity::class,
        WatchHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CinemaDatabase : RoomDatabase() {
    abstract fun cinemaDao(): CinemaDao

    companion object {
        @Volatile
        private var INSTANCE: CinemaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE episodes SET videoUrl = 'https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4' " +
                        "WHERE videoUrl LIKE 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/%'"
                )
            }
        }

        fun getInstance(context: Context): CinemaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDatabase::class.java,
                    "cinema_plus.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
