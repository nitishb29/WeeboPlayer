package com.shido.weeboplayer.ui.util

import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import java.text.SimpleDateFormat
import java.util.Locale

fun formatDuration(duration: Long): String {
    if (duration <= 0L) return "00:00"

    val totalSeconds = duration / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatResolution(resolution: String?): String {
    if (resolution.isNullOrBlank()) return ""
    return if (resolution.contains("×")) {
        "${resolution.substringAfter("×")}p"
    } else if (resolution.contains("x", ignoreCase = true)) {
        "${resolution.substringAfterLast("x").substringAfterLast("X")}p"
    } else {
        resolution
    }
}

fun formatFileSize(size: Long): String {
    if (size <= 0L) return ""
    val mb = size.toDouble() / (1024 * 1024)
    val gb = mb / 1024
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.2f MB", mb)
        else -> String.format(Locale.US, "%.2f KB", size.toDouble() / 1024)
    }
}

fun formatFilePath(filePath: String?): String {
    if (filePath.isNullOrBlank()) return ""
    return filePath.substringAfter("0/").substringBeforeLast("/")
}

fun formatDisplayName(name: String?): String {
    if (name.isNullOrBlank()) return ""
    return name.substringBeforeLast(".")
}

fun fileExtensionType(mimeType: String?): String {
    if (mimeType.isNullOrBlank()) return "VIDEO"
    return when {
        mimeType.contains("matroska", ignoreCase = true) || mimeType.endsWith("/mkv", true) -> "MKV"
        mimeType.endsWith("/mp4", true) -> "MP4"
        else -> mimeType.substringAfterLast("/").uppercase(Locale.US)
    }
}

fun formatDate(date: String?): String {
    val seconds = date?.toLongOrNull() ?: return ""
    if (seconds <= 0L) return ""
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return formatter.format(seconds * 1000L)
}

fun calculateTotalFolderSize(mediaDetails: List<MediaDetailModel>): String {
    val totalSize = mediaDetails.sumOf { it.originalSize.toLongOrNull() ?: 0L }
    return formatFileSize(totalSize)
}

val naturalOrderComparator = Comparator<String> { s1, s2 ->
    val chunkRegex = "(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)".toRegex()
    val chunks1 = s1.split(chunkRegex)
    val chunks2 = s2.split(chunkRegex)

    val limit = minOf(chunks1.size, chunks2.size)
    for (i in 0 until limit) {
        val c1 = chunks1[i]
        val c2 = chunks2[i]

        if (c1 != c2) {
            val num1 = c1.toLongOrNull()
            val num2 = c2.toLongOrNull()

            return@Comparator if (num1 != null && num2 != null) {
                num1.compareTo(num2)
            } else {
                c1.compareTo(c2, ignoreCase = true)
            }
        }
    }
    chunks1.size.compareTo(chunks2.size)
}