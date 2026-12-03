package com.example.data.model

enum class MediaType(val code: String, val labelAr: String) {
    SERIES("SERIES", "مسلسلات"),
    ANIME("ANIME", "أنمي");

    companion object {
        fun fromCode(code: String): MediaType =
            entries.firstOrNull { it.code == code } ?: SERIES
    }
}

enum class MediaFilter(val labelAr: String) {
    ALL("الكل"),
    SERIES("مسلسلات"),
    ANIME("أنمي")
}

object CatalogGenres {
    val allGenres = listOf(
        "الكل",
        "أكشن",
        "دراما",
        "غموض",
        "خيال علمي",
        "فانتازيا",
        "مغامرات",
        "إثارة",
        "كوميديا",
        "رومانسي",
        "تاريخي"
    )

    val selectableGenres = allGenres.drop(1)
}
