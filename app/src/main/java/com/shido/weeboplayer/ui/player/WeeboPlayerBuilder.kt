package com.shido.weeboplayer.ui.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel

class WeeboPlayerBuilder {

    fun exoPlayerInstance(context: Context): ExoPlayer {
        return ExoPlayer.Builder(context).build()
    }

    fun createMediaItem(data: MediaDetailModel): MediaItem {
        return MediaItem.Builder()
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(data.mediaTitle)
                    .setDisplayTitle(data.id)
                    .build()
            ).setUri(data.mediaURI)
            .setMediaId(data.mediaURI.toString())
            .build()
    }

    fun createMediaItemPlaylists(mediaList: List<MediaDetailModel>): List<MediaItem> {
        val playlistMediaItem = mutableListOf<MediaItem>()
        mediaList.forEach { data ->
            val mediaItem = createMediaItem(data)
            playlistMediaItem.add(mediaItem)
        }
        return playlistMediaItem
    }

}