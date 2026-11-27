package com.shido.weeboplayer.data.local

import android.annotation.SuppressLint
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val isListMode: Boolean = true,
    val isFolderMode: Boolean = true,
    val sortBy: String = "Name",
    val isAscending: Boolean = true,
    val showRecentlyWatched: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val subtitleSizeIndex: Int = 1, // 0 = Small, 1 = Normal, 2 = Large
    val autoPlayNext: Boolean = true,
    @SuppressLint("UnsafeOptInUsageError") val aspectRatio: Int = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
)