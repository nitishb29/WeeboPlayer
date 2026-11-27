package com.shido.weeboplayer.ui.repository

import android.content.Context
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel

interface WeeboPlayerInterface {
    fun getAllVideos(context: Context) : List<MediaDetailModel>
}