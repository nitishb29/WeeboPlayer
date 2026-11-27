package com.shido.weeboplayer.ui.util

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder

class ThumbnailLoaderFactory : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this).components {
            add(VideoFrameDecoder.Factory())
        }
            .crossfade(true)
            .build()
    }
}