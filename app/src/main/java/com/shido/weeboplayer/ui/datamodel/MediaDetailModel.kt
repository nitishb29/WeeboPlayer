package com.shido.weeboplayer.ui.datamodel

import android.net.Uri

data class MediaDetailModel(
    var id: String = "",
    var mediaTitle: String = "",
    var mediaType: String? = "",
    var duration: String = "",
    var rawDurationMs: Long = 0L,
    var filePath: String = "",
    var mediaURI: Uri = Uri.EMPTY,
    var folderName: String = "",
    var fileSize: String = "",
    var originalSize: String = "",
    var addedDate: String = "",
    var mediaResolution: String = "",
)