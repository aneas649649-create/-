package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CinemaDatabase
import com.example.data.local.SeedCatalog
import com.example.data.local.SessionPreferences
import com.example.data.model.MediaType
import com.example.data.model.ShowEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.CatalogRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("سينما بلس", appName)
    }

    @Test
    fun `viewer registration stays non-admin and cannot mutate catalog`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CinemaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.cinemaDao()
            val authRepo = AuthRepository(dao, SessionPreferences(context))
            val catalogRepo = CatalogRepository(dao)

            authRepo.initialize()
            val viewerResult = authRepo.registerViewer("أحمد", "ahmed@test.com", "secret123")
            assertTrue(viewerResult.isSuccess)
            val viewer = viewerResult.getOrThrow()
            assertFalse(viewer.isAdmin)

            val saveAttempt = catalogRepo.saveShow(
                actingUserId = viewer.id,
                show = ShowEntity(
                    titleAr = "محاولة غير مصرح بها",
                    titleEn = "Unauthorized",
                    synopsis = "اختبار",
                    mediaType = MediaType.SERIES.code,
                    genresCsv = "دراما",
                    releaseYear = 2025,
                    rating = 8.0
                )
            )
            assertTrue(saveAttempt.isFailure)

            val adminLogin = authRepo.login(SeedCatalog.ADMIN_EMAIL, "admin2026")
            assertTrue(adminLogin.isSuccess)
            val admin = adminLogin.getOrThrow()
            assertTrue(admin.isAdmin)

            val adminSave = catalogRepo.saveShow(
                actingUserId = admin.id,
                show = ShowEntity(
                    titleAr = "مسلسل تجريبي",
                    titleEn = "Test Series",
                    synopsis = "وصف",
                    mediaType = MediaType.SERIES.code,
                    genresCsv = "دراما",
                    releaseYear = 2025,
                    rating = 9.0
                )
            )
            assertTrue(adminSave.isSuccess)
        } finally {
            db.close()
        }
    }
}
