package com.shido.weeboplayer.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey
    val mediaId: String,
    val mediaTitle: String,
    val mediaUriString: String,
    val folderName: String,
    val lastPositionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}