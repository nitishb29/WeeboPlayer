package com.shido.weeboplayer.ui.viewmodel

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.shido.weeboplayer.data.local.UserSettingsEntity
import com.shido.weeboplayer.data.local.WatchHistoryEntity
import com.shido.weeboplayer.data.local.WeeboDatabase
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import com.shido.weeboplayer.ui.repository.WeeboPlayerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(UnstableApi::class)
class WeeboViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext
    private val dao = WeeboDatabase.getInstance(appContext).weeboDao()
    private val repo = WeeboPlayerRepository()

    var isVideoPermGranted = mutableStateOf(false)

    // Persisted User Settings
    var isListModeSelected = mutableStateOf(true)
    var isFolderModeSelected = mutableStateOf(true)
    var defaultSortBy = mutableStateOf("Name")
    var isSortAscending = mutableStateOf(true)
    var continueWatching = mutableStateOf(true)
    var defaultPlaybackSpeed = mutableFloatStateOf(1.0f)
    var subtitleSizeIndex = mutableIntStateOf(1)
    var autoPlayNext = mutableStateOf(true)
    var defaultAspectRatio = mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_ZOOM)

    // Preferred Audio & Subtitle Tracks across media items
    var preferredAudioTrackLabel = mutableStateOf<String?>(null)
    var preferredSubtitleTrackLabel = mutableStateOf<String?>(null)
    var preferredSubtitlesDisabled = mutableStateOf(false)

    // Media & Navigation State
    val allFileList = mutableStateListOf<MediaDetailModel>()
    var folderWithVideosMap = mutableStateOf(emptyMap<String, List<MediaDetailModel>>())
    var selectedVideoID = mutableStateOf("")
    var selectedFolderName = mutableStateOf("")
    var selectedPlaylist = mutableStateListOf<MediaDetailModel>()

    // Watch History State
    val watchHistoryMap = mutableStateMapOf<String, WatchHistoryEntity>()
    var latestWatched = mutableStateOf<WatchHistoryEntity?>(null)

    init {
        observeDatabase()
        refetchFiles(appContext)
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            dao.observeSettings().collectLatest { settings ->
                if (settings != null) {
                    isListModeSelected.value = settings.isListMode
                    isFolderModeSelected.value = settings.isFolderMode
                    defaultSortBy.value = settings.sortBy
                    isSortAscending.value = settings.isAscending
                    continueWatching.value = settings.showRecentlyWatched
                    defaultPlaybackSpeed.floatValue = settings.defaultPlaybackSpeed
                    subtitleSizeIndex.intValue = settings.subtitleSizeIndex
                    autoPlayNext.value = settings.autoPlayNext
                    defaultAspectRatio.intValue = settings.aspectRatio
                } else {
                    dao.upsertSettings(UserSettingsEntity())
                }
            }
        }

        viewModelScope.launch {
            dao.observeWatchHistory().collectLatest { historyList ->
                watchHistoryMap.clear()
                historyList.forEach { entry ->
                    watchHistoryMap[entry.mediaId] = entry
                }
                latestWatched.value = historyList.firstOrNull()
            }
        }
    }

    fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = dao.getSettingsOnce() ?: UserSettingsEntity()
            dao.upsertSettings(transform(current))
        }
    }

    fun savePlaybackProgress(
        item: MediaDetailModel,
        positionMs: Long,
        durationMs: Long
    ) {
        if (item.id.isBlank() || durationMs <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertWatchHistory(
                WatchHistoryEntity(
                    mediaId = item.id,
                    mediaTitle = item.mediaTitle,
                    mediaUriString = item.mediaURI.toString(),
                    folderName = item.folderName,
                    lastPositionMs = positionMs.coerceIn(0L, durationMs),
                    durationMs = durationMs,
                    lastWatchedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun getSavedPositionMs(mediaId: String): Long {
        if (mediaId.isBlank()) return 0L
        val record = withContext(Dispatchers.IO) {
            dao.getWatchHistoryById(mediaId)
        } ?: return 0L

        return if (record.progressFraction >= 0.95f) 0L else record.lastPositionMs
    }

    fun clearWatchHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearWatchHistory()
        }
    }

    fun refetchFiles(context: Context = appContext) {
        viewModelScope.launch {
            val videos = withContext(Dispatchers.IO) {
                repo.getAllVideos(context)
            }
            allFileList.clear()
            allFileList.addAll(videos)
            folderWithVideosMap.value = if (videos.isNotEmpty()) {
                videos.groupBy { it.folderName }
            } else {
                emptyMap()
            }
        }
    }
}