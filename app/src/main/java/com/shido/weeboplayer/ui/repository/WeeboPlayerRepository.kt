package com.shido.weeboplayer.ui.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import com.shido.weeboplayer.ui.util.fileExtensionType
import com.shido.weeboplayer.ui.util.formatDate
import com.shido.weeboplayer.ui.util.formatDisplayName
import com.shido.weeboplayer.ui.util.formatDuration
import com.shido.weeboplayer.ui.util.formatFilePath
import com.shido.weeboplayer.ui.util.formatFileSize
import com.shido.weeboplayer.ui.util.formatResolution

class WeeboPlayerRepository : WeeboPlayerInterface {
    override fun getAllVideos(context: Context): List<MediaDetailModel> {
        val mediaFileList = mutableListOf<MediaDetailModel>()
        val externalStorageURI = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)

        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.DURATION,
            MediaStore.Files.FileColumns.RESOLUTION,
            MediaStore.Files.FileColumns.DATE_ADDED,
        )

        val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ?"
        val selectionArgs = arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString())

        context.contentResolver.query(
            externalStorageURI,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
        )?.use { cursor ->
            val fileIDColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val fileTitleColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val fileTypeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
            val fileDurationColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DURATION)
            val filePathColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
            val fileResolutionColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.RESOLUTION)
            val fileSizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val fileAddedDateColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)

            while (cursor.moveToNext()) {
                val fileID = cursor.getLong(fileIDColumn)
                val rawTitle = cursor.getStringOrNull(fileTitleColumn).orEmpty()
                val fileDisplayName = formatDisplayName(rawTitle)
                if (fileDisplayName.isBlank()) continue

                val fileType = fileExtensionType(cursor.getStringOrNull(fileTypeColumn))
                val durationMs = cursor.getLongOrNull(fileDurationColumn) ?: 0L
                val fileDuration = formatDuration(durationMs)
                val filePath = formatFilePath(cursor.getStringOrNull(filePathColumn))
                val fileResolution = formatResolution(cursor.getStringOrNull(fileResolutionColumn))
                val folderName = filePath.substringAfterLast("/").ifBlank { "Internal Storage" }
                val rawSize = cursor.getLongOrNull(fileSizeColumn) ?: 0L
                val fileSize = formatFileSize(rawSize)
                val rawDate = cursor.getLongOrNull(fileAddedDateColumn)?.toString().orEmpty()
                val fileAddedDate = formatDate(rawDate)

                val fileURI = ContentUris.withAppendedId(externalStorageURI, fileID)

                mediaFileList.add(
                    MediaDetailModel(
                        id = fileID.toString(),
                        mediaTitle = fileDisplayName,
                        mediaType = fileType,
                        duration = fileDuration,
                        rawDurationMs = durationMs,
                        folderName = folderName,
                        fileSize = fileSize,
                        addedDate = fileAddedDate,
                        filePath = filePath,
                        mediaURI = fileURI,
                        mediaResolution = fileResolution,
                        originalSize = rawSize.toString()
                    )
                )
            }
        }
        return mediaFileList
    }
}