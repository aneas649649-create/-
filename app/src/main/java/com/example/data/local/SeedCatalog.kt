package com.example.data.local

import com.example.data.model.EpisodeEntity
import com.example.data.model.MediaType
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

object PasswordHasher {
    fun hash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("CinemaPlus::$raw".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

object SampleStreams {
    const val STREAM_BBB = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"
    const val STREAM_ANDROID = "https://storage.googleapis.com/exoplayer-test-media-1/mp4/android-screens-10s.mp4"
    const val STREAM_DIZZY = "https://storage.googleapis.com/exoplayer-test-media-1/mp4/dizzy-with-tx3g.mp4"
    const val STREAM_480P = "https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"

    val presets = listOf(
        "رسوم متحركة — Big Buck Bunny" to STREAM_BBB,
        "عرض سينمائي سريع — Screens" to STREAM_ANDROID,
        "مشهد أكشن قصير — Dizzy" to STREAM_DIZZY,
        "بث عالي الدقة — 480p Stream" to STREAM_480P
    )
}

object SeedCatalog {
    const val ADMIN_EMAIL = "pubg53fv@gmail.com"
    const val VIEWER_EMAIL = "viewer@cinemaplus.app"

    private val seedMutex = Mutex()

    suspend fun ensureSeeded(dao: CinemaDao) {
        seedMutex.withLock {
            if (dao.getUserCount() == 0) {
                dao.insertUser(
                    UserEntity(
                        displayName = "المشرف الرئيسي",
                        email = ADMIN_EMAIL,
                        passwordHash = PasswordHasher.hash("admin2026"),
                        isAdmin = true
                    )
                )
                dao.insertUser(
                    UserEntity(
                        displayName = "حساب مشاهد",
                        email = VIEWER_EMAIL,
                        passwordHash = PasswordHasher.hash("viewer123"),
                        isAdmin = false
                    )
                )
            }

            if (dao.getShowCount() == 0) {
                seedShows(dao)
            } else {
                dao.migrateLegacySampleUrls(
                    legacyPrefix = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/",
                    newUrl = SampleStreams.STREAM_BBB
                )
            }
        }
    }

    private suspend fun seedShows(dao: CinemaDao) {
        // 1. Anime Cyber
        val cyberAnimeId = dao.insertShow(
            ShowEntity(
                titleAr = "شبح النصل السايبري",
                titleEn = "Cyber Blade: Neo Kyoto",
                synopsis = "في مدينة مستقبلية غارقة بالأمطار والأضواء النيونية، يواجه ساموراي رقمي منظمة خفية تسيطر على ذكريات البشر.",
                mediaType = MediaType.ANIME.code,
                genresCsv = "أكشن,خيال علمي,غموض",
                releaseYear = 2025,
                rating = 9.3,
                posterResKey = "anime_cyber",
                isFeatured = true
            )
        )
        val cyberS1 = dao.insertSeason(
            SeasonEntity(showId = cyberAnimeId, seasonNumber = 1, title = "الموسم الأول: شيفرة الظل", releaseYear = 2024)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = cyberS1, showId = cyberAnimeId, episodeNumber = 1,
                title = "استيقاظ الساموراي",
                description = "يتلقى كاي إشارة مشفرة من القطاع المظلم تقوده لأول مواجهة.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = cyberS1, showId = cyberAnimeId, episodeNumber = 2,
                title = "أبراج النيون",
                description = "مطاردة عالية السرعة فوق أسطح ناطحات السحاب تحت المطر.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = cyberS1, showId = cyberAnimeId, episodeNumber = 3,
                title = "الذاكرة المسروقة",
                description = "يكتشف كاي الحقيقة الصادمة حول ماضيه المفقود.",
                durationMinutes = 25,
                videoUrl = SampleStreams.STREAM_ANDROID
            )
        )

        val cyberS2 = dao.insertSeason(
            SeasonEntity(showId = cyberAnimeId, seasonNumber = 2, title = "الموسم الثاني: بروتوكول الفجر", releaseYear = 2025)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = cyberS2, showId = cyberAnimeId, episodeNumber = 1,
                title = "تحالف المتمردين",
                description = "عودة الفريق القديم لإنقاذ شبكة المدينة الرئيسية.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = cyberS2, showId = cyberAnimeId, episodeNumber = 2,
                title = "القلب الحديدي",
                description = "مواجهة مصيرية في قلب المفاعل المركزي.",
                durationMinutes = 26,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )

        // 2. Series Sci-Fi
        val eclipseSeriesId = dao.insertShow(
            ShowEntity(
                titleAr = "أفق الكسوف",
                titleEn = "Eclipse Horizon",
                synopsis = "بعثة فضائية تعثر على إشارة عمرها آلاف السنين تنبعث من كوكب يلفه كسوف ذهبي دائم.",
                mediaType = MediaType.SERIES.code,
                genresCsv = "خيال علمي,دراما,إثارة",
                releaseYear = 2025,
                rating = 9.1,
                posterResKey = "series_scifi",
                isFeatured = true
            )
        )
        val eclipseS1 = dao.insertSeason(
            SeasonEntity(showId = eclipseSeriesId, seasonNumber = 1, title = "الموسم الأول: ما وراء المدار", releaseYear = 2024)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = eclipseS1, showId = eclipseSeriesId, episodeNumber = 1,
                title = "الإشارة الصامتة",
                description = "تلتقط محطة المراقبة نبضة غير مألوفة من حافة المجرة.",
                durationMinutes = 48,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = eclipseS1, showId = eclipseSeriesId, episodeNumber = 2,
                title = "هبوط على الرماد الأسود",
                description = "ينفصل فريق الاستطلاع وسط عاصفة كهرومغناطيسية.",
                durationMinutes = 52,
                videoUrl = SampleStreams.STREAM_ANDROID
            )
        )
        val eclipseS2 = dao.insertSeason(
            SeasonEntity(showId = eclipseSeriesId, seasonNumber = 2, title = "الموسم الثاني: حلقة الزمن", releaseYear = 2025)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = eclipseS2, showId = eclipseSeriesId, episodeNumber = 1,
                title = "عودة من المجهول",
                description = "تصل المركبة إلى الأرض بعد غياب غامض دام عقداً كاملاً.",
                durationMinutes = 50,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )

        // 3. Anime Fantasy
        val astralAnimeId = dao.insertShow(
            ShowEntity(
                titleAr = "حارسة الفانوس السماوي",
                titleEn = "Lantern of the Astral Ruins",
                synopsis = "رحلة ساحرة شابة عبر أطلال معلقة في السماء لاستعادة نجوم الشفق المفقودة قبل حلول الشتاء الأبدي.",
                mediaType = MediaType.ANIME.code,
                genresCsv = "فانتازيا,مغامرات,دراما",
                releaseYear = 2025,
                rating = 9.0,
                posterResKey = "anime_fantasy",
                isFeatured = true
            )
        )
        val astralS1 = dao.insertSeason(
            SeasonEntity(showId = astralAnimeId, seasonNumber = 1, title = "الموسم الأول: بوابة الشفق", releaseYear = 2025)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = astralS1, showId = astralAnimeId, episodeNumber = 1,
                title = "الفانوس المضيء",
                description = "تكتشف ليرا خريطة قديمة تقود إلى السلالم العائمة.",
                durationMinutes = 23,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = astralS1, showId = astralAnimeId, episodeNumber = 2,
                title = "حراس السحاب",
                description = "مواجهة سحرية عند البوابة الأولى للمعبد السماوي.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = astralS1, showId = astralAnimeId, episodeNumber = 3,
                title = "نجمة الشمال",
                description = "تتجمع الخيوط السحرية للكشف عن سر المملكة الغارقة.",
                durationMinutes = 25,
                videoUrl = SampleStreams.STREAM_ANDROID
            )
        )

        // 4. Series Mystery Noir
        val harborSeriesId = dao.insertShow(
            ShowEntity(
                titleAr = "شوارع الميناء الغامض",
                titleEn = "Midnight Harbor",
                synopsis = "محقق مخضرم يطارد سلسلة ألغاز متشابكة في أزقة ميناء عتيق تحت الأمطار الليلية.",
                mediaType = MediaType.SERIES.code,
                genresCsv = "غموض,دراما,إثارة",
                releaseYear = 2024,
                rating = 8.9,
                posterResKey = "series_mystery",
                isFeatured = false
            )
        )
        val harborS1 = dao.insertSeason(
            SeasonEntity(showId = harborSeriesId, seasonNumber = 1, title = "الموسم الأول: ليالي الضباب", releaseYear = 2023)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = harborS1, showId = harborSeriesId, episodeNumber = 1,
                title = "السفينة المهجورة",
                description = "يُعثر على رسالة مشفرة داخل رصيف الميناء المهجور.",
                durationMinutes = 45,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = harborS1, showId = harborSeriesId, episodeNumber = 2,
                title = "شهود في الظلام",
                description = "تحقيق سري يكشف شبكة تهريب قديمة.",
                durationMinutes = 47,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )
        val harborS2 = dao.insertSeason(
            SeasonEntity(showId = harborSeriesId, seasonNumber = 2, title = "الموسم الثاني: ملف القبطان", releaseYear = 2024)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = harborS2, showId = harborSeriesId, episodeNumber = 1,
                title = "عودة الجاني",
                description = "لغز جديد يربط بين جرائم متفرقة عبر القارة.",
                durationMinutes = 49,
                videoUrl = SampleStreams.STREAM_ANDROID
            )
        )

        // 5. Series Historical / Adventure
        val crownSeriesId = dao.insertShow(
            ShowEntity(
                titleAr = "ملحمة السور الذهبي",
                titleEn = "The Golden Citadel",
                synopsis = "صراع الممالك والتحالفات السياسية على طريق القوافل التاريخي في عمل درامي ملحمي.",
                mediaType = MediaType.SERIES.code,
                genresCsv = "تاريخي,دراما,مغامرات",
                releaseYear = 2024,
                rating = 8.7,
                posterResKey = "series_mystery",
                isFeatured = false
            )
        )
        val crownS1 = dao.insertSeason(
            SeasonEntity(showId = crownSeriesId, seasonNumber = 1, title = "الموسم الأول: تأسيس القلعة", releaseYear = 2024)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = crownS1, showId = crownSeriesId, episodeNumber = 1,
                title = "ميثاق الصحراء",
                description = "اجتماع القبائل عند أسوار المدينة المنسية.",
                durationMinutes = 55,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = crownS1, showId = crownSeriesId, episodeNumber = 2,
                title = "سقوط البوابة",
                description = "معركة الدفاع عن القوافل التجارية.",
                durationMinutes = 54,
                videoUrl = SampleStreams.STREAM_ANDROID
            )
        )

        // 6. Anime Action / Comedy / Romance
        val academyAnimeId = dao.insertShow(
            ShowEntity(
                titleAr = "أكاديمية النجوم الخفية",
                titleEn = "Starlight Academy",
                synopsis = "مجموعة طلاب موهوبين يتدربون في أكاديمية سرية لحماية العالم وسط مواقف كوميدية وحماسية.",
                mediaType = MediaType.ANIME.code,
                genresCsv = "أكشن,كوميديا,رومانسي",
                releaseYear = 2025,
                rating = 8.8,
                posterResKey = "anime_fantasy",
                isFeatured = false
            )
        )
        val academyS1 = dao.insertSeason(
            SeasonEntity(showId = academyAnimeId, seasonNumber = 1, title = "الموسم الأول: الفصل الربيعي", releaseYear = 2025)
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = academyS1, showId = academyAnimeId, episodeNumber = 1,
                title = "اختبار القبول المفاجئ",
                description = "يوم حافل بالمفاجآت والمنافسات بين الطلاب الجدد.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_BBB
            )
        )
        dao.insertEpisode(
            EpisodeEntity(
                seasonId = academyS1, showId = academyAnimeId, episodeNumber = 2,
                title = "مهرجان الأضواء",
                description = "فريق الصف الأول يستعد لبطولة الأكاديمية الكبرى.",
                durationMinutes = 24,
                videoUrl = SampleStreams.STREAM_DIZZY
            )
        )
    }
}
