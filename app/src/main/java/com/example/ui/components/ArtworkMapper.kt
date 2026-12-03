package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

data class PosterPreset(
    val key: String,
    val labelAr: String,
    @DrawableRes val resId: Int
)

object ArtworkMapper {
    val presets = listOf(
        PosterPreset("anime_cyber", "أنمي سايبربانك", R.drawable.img_anime_cyber_1796251769089),
        PosterPreset("anime_fantasy", "أنمي فانتازيا", R.drawable.img_anime_fantasy_1796251768315),
        PosterPreset("series_scifi", "مسلسل خيال علمي", R.drawable.img_series_scifi_1796251769397),
        PosterPreset("series_mystery", "مسلسل غموض", R.drawable.img_series_mystery_1796251769578)
    )

    @DrawableRes
    fun drawableForKey(key: String): Int {
        return presets.firstOrNull { it.key == key }?.resId ?: R.drawable.img_anime_cyber_1796251769089
    }
}

@Composable
fun ShowArtwork(
    posterResKey: String,
    posterUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackRes = ArtworkMapper.drawableForKey(posterResKey)
    if (posterUrl.isNotBlank()) {
        AsyncImage(
            model = posterUrl,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            contentScale = contentScale,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.fillMaxSize()
        )
    }
}
