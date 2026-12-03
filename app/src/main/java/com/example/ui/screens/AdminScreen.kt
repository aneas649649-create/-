package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SampleStreams
import com.example.data.model.CatalogGenres
import com.example.data.model.EpisodeEntity
import com.example.data.model.MediaType
import com.example.data.model.SeasonEntity
import com.example.data.model.ShowEntity
import com.example.data.model.UserEntity
import com.example.ui.components.ArtworkMapper
import com.example.ui.components.MediaTypeBadge

@Composable
fun AdminScreen(
    currentUser: UserEntity,
    shows: List<ShowEntity>,
    seasons: List<SeasonEntity>,
    episodes: List<EpisodeEntity>,
    onSaveShow: (ShowEntity) -> Unit,
    onDeleteShow: (Long) -> Unit,
    onAddSeason: (showId: Long, seasonNumber: Int, title: String, releaseYear: Int) -> Unit,
    onDeleteSeason: (Long) -> Unit,
    onSaveEpisode: (EpisodeEntity) -> Unit,
    onDeleteEpisode: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // Hard UI Guard: Non-admins cannot view or operate Admin controls
    if (!currentUser.isAdmin) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "منطقة محصورة بالمشرف فقط",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "حسابك مخصص للمشاهدة فقط ولا يملك صلاحية التعديل أو الإضافة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    var editingShow by remember { mutableStateOf<ShowEntity?>(null) }
    var showFormOpen by remember { mutableStateOf(false) }
    var managingSeasonsForShow by remember { mutableStateOf<ShowEntity?>(null) }
    var confirmDeleteShow by remember { mutableStateOf<ShowEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingShow = null
                    showFormOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("admin_add_show_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة مسلسل أو أنمي")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "لوحة تحكم المشرف",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "أضف أو عدّل المسلسلات والأنمي والمواسم والحلقات. التعديلات محصورة بحسابك فقط.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminStatPill("الأعمال", shows.size.toString(), Modifier.weight(1f))
                            AdminStatPill("المواسم", seasons.size.toString(), Modifier.weight(1f))
                            AdminStatPill("الحلقات", episodes.size.toString(), Modifier.weight(1f))
                        }
                    }
                }
            }

            items(shows, key = { it.id }) { show ->
                val showSeasons = seasons.filter { it.showId == show.id }
                val showEpisodesCount = episodes.count { it.showId == show.id }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MediaTypeBadge(mediaType = show.typeEnum())
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${showSeasons.size} مواسم • $showEpisodesCount حلقة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = show.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = show.genresList().joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    editingShow = show
                                    showFormOpen = true
                                }) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "تعديل العمل",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { confirmDeleteShow = show }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "حذف العمل",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { managingSeasonsForShow = show },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إدارة المواسم والحلقات",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormOpen) {
        ShowEditorDialog(
            initialShow = editingShow,
            onDismiss = { showFormOpen = false },
            onSave = { show ->
                onSaveShow(show)
                showFormOpen = false
            }
        )
    }

    val targetShow = managingSeasonsForShow
    if (targetShow != null) {
        val currentShowSeasons = seasons.filter { it.showId == targetShow.id }.sortedBy { it.seasonNumber }
        val currentShowEpisodes = episodes.filter { it.showId == targetShow.id }
        ManageSeasonsDialog(
            show = targetShow,
            seasons = currentShowSeasons,
            episodes = currentShowEpisodes,
            onDismiss = { managingSeasonsForShow = null },
            onAddSeason = { number, title, year ->
                onAddSeason(targetShow.id, number, title, year)
            },
            onDeleteSeason = onDeleteSeason,
            onSaveEpisode = onSaveEpisode,
            onDeleteEpisode = onDeleteEpisode
        )
    }

    val deleteTarget = confirmDeleteShow
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteShow = null },
            title = { Text("حذف ${deleteTarget.titleAr}؟") },
            text = { Text("سيتم حذف العمل وجميع المواسم والحلقات المرتبطة به نهائياً.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteShow(deleteTarget.id)
                    confirmDeleteShow = null
                }) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteShow = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun AdminStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShowEditorDialog(
    initialShow: ShowEntity?,
    onDismiss: () -> Unit,
    onSave: (ShowEntity) -> Unit
) {
    var titleAr by remember { mutableStateOf(initialShow?.titleAr ?: "") }
    var titleEn by remember { mutableStateOf(initialShow?.titleEn ?: "") }
    var synopsis by remember { mutableStateOf(initialShow?.synopsis ?: "") }
    var mediaType by remember { mutableStateOf(initialShow?.typeEnum() ?: MediaType.SERIES) }
    var selectedGenres by remember {
        mutableStateOf(initialShow?.genresList()?.toSet() ?: setOf("دراما"))
    }
    var releaseYearText by remember { mutableStateOf((initialShow?.releaseYear ?: 2025).toString()) }
    var ratingText by remember { mutableStateOf((initialShow?.rating ?: 8.8).toString()) }
    var posterResKey by remember { mutableStateOf(initialShow?.posterResKey ?: "series_scifi") }
    var posterUrl by remember { mutableStateOf(initialShow?.posterUrl ?: "") }
    var isFeatured by remember { mutableStateOf(initialShow?.isFeatured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialShow == null) "إضافة مسلسل أو أنمي جديد" else "تعديل بيانات العمل")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MediaType.entries.forEach { type ->
                        FilterChip(
                            selected = mediaType == type,
                            onClick = { mediaType = type },
                            label = { Text(type.labelAr) }
                        )
                    }
                }

                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("الاسم بالعربية *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text("الاسم بالإنجليزية (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("القصة / الوصف") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("الأنواع / التصنيفات:", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CatalogGenres.selectableGenres.forEach { genre ->
                        val active = selectedGenres.contains(genre)
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedGenres = if (active && selectedGenres.size > 1) {
                                    selectedGenres - genre
                                } else {
                                    selectedGenres + genre
                                }
                            },
                            label = { Text(genre, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = releaseYearText,
                        onValueChange = { releaseYearText = it.filter(Char::isDigit).take(4) },
                        label = { Text("السنة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ratingText,
                        onValueChange = { ratingText = it.take(4) },
                        label = { Text("التقييم (من 10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("تصميم الغلاف الافتراضي:", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArtworkMapper.presets.forEach { preset ->
                        FilterChip(
                            selected = posterResKey == preset.key,
                            onClick = { posterResKey = preset.key },
                            label = { Text(preset.labelAr, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = posterUrl,
                    onValueChange = { posterUrl = it },
                    label = { Text("رابط صورة غلاف مخصص (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isFeatured = !isFeatured }
                ) {
                    Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                    Text("عرض في الواجهة الرئيسية المميزة")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val year = releaseYearText.toIntOrNull() ?: 2025
                    val rating = ratingText.toDoubleOrNull()?.coerceIn(1.0, 10.0) ?: 8.5
                    val entity = (initialShow ?: ShowEntity(
                        titleAr = titleAr.trim(),
                        titleEn = titleEn.trim(),
                        synopsis = synopsis.trim(),
                        mediaType = mediaType.code,
                        genresCsv = selectedGenres.joinToString(","),
                        releaseYear = year,
                        rating = rating,
                        posterResKey = posterResKey,
                        posterUrl = posterUrl.trim(),
                        isFeatured = isFeatured
                    )).copy(
                        titleAr = titleAr.trim(),
                        titleEn = titleEn.trim(),
                        synopsis = synopsis.trim(),
                        mediaType = mediaType.code,
                        genresCsv = selectedGenres.joinToString(","),
                        releaseYear = year,
                        rating = rating,
                        posterResKey = posterResKey,
                        posterUrl = posterUrl.trim(),
                        isFeatured = isFeatured
                    )
                    onSave(entity)
                }
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun ManageSeasonsDialog(
    show: ShowEntity,
    seasons: List<SeasonEntity>,
    episodes: List<EpisodeEntity>,
    onDismiss: () -> Unit,
    onAddSeason: (seasonNumber: Int, title: String, releaseYear: Int) -> Unit,
    onDeleteSeason: (Long) -> Unit,
    onSaveEpisode: (EpisodeEntity) -> Unit,
    onDeleteEpisode: (Long) -> Unit
) {
    val nextSeasonNumber = (seasons.maxOfOrNull { it.seasonNumber } ?: 0) + 1
    var newSeasonTitle by remember(nextSeasonNumber) { mutableStateOf("الموسم $nextSeasonNumber") }
    var addingEpisodeToSeason by remember { mutableStateOf<SeasonEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("مواسم وحلقات: ${show.titleAr}", maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Add Season Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("إضافة موسم جديد (رقم $nextSeasonNumber)", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newSeasonTitle,
                            onValueChange = { newSeasonTitle = it },
                            label = { Text("عنوان الموسم") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                onAddSeason(nextSeasonNumber, newSeasonTitle, show.releaseYear)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إضافة الموسم")
                        }
                    }
                }

                seasons.forEach { season ->
                    val seasonEps = episodes.filter { it.seasonId == season.id }.sortedBy { it.episodeNumber }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الموسم ${season.seasonNumber}: ${season.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteSeason(season.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "حذف الموسم",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            seasonEps.forEach { ep ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Filled.Movie,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ح${ep.episodeNumber}: ${ep.title}",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteEpisode(ep.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "حذف الحلقة",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { addingEpisodeToSeason = season },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إضافة حلقة للموسم ${season.seasonNumber}")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )

    val epSeason = addingEpisodeToSeason
    if (epSeason != null) {
        val nextEpNumber = (episodes.filter { it.seasonId == epSeason.id }.maxOfOrNull { it.episodeNumber } ?: 0) + 1
        EpisodeEditorDialog(
            showId = show.id,
            season = epSeason,
            defaultEpisodeNumber = nextEpNumber,
            onDismiss = { addingEpisodeToSeason = null },
            onSave = { episode ->
                onSaveEpisode(episode)
                addingEpisodeToSeason = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodeEditorDialog(
    showId: Long,
    season: SeasonEntity,
    defaultEpisodeNumber: Int,
    onDismiss: () -> Unit,
    onSave: (EpisodeEntity) -> Unit
) {
    var epNumberText by remember { mutableStateOf(defaultEpisodeNumber.toString()) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("24") }
    var videoUrl by remember { mutableStateOf(SampleStreams.presets.first().second) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة حلقة — الموسم ${season.seasonNumber}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = epNumberText,
                        onValueChange = { epNumberText = it.filter(Char::isDigit) },
                        label = { Text("رقم الحلقة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit) },
                        label = { Text("المدة (دقيقة)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الحلقة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف مختصر") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("رابط الفيديو (MP4 / HLS) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("روابط بث جاهزة للتجربة:", style = MaterialTheme.typography.labelSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SampleStreams.presets.forEach { (label, url) ->
                        FilterChip(
                            selected = videoUrl == url,
                            onClick = { videoUrl = url },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        EpisodeEntity(
                            seasonId = season.id,
                            showId = showId,
                            episodeNumber = epNumberText.toIntOrNull() ?: defaultEpisodeNumber,
                            title = title.trim(),
                            description = description.trim(),
                            durationMinutes = durationText.toIntOrNull() ?: 24,
                            videoUrl = videoUrl.trim()
                        )
                    )
                }
            ) {
                Text("حفظ الحلقة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
