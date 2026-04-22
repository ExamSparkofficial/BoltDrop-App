package com.example.boltdrop.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

@Parcelize
data class FileMetadata(
    val name: String,
    val size: Long,
    val uri: String,
    val extension: String
) : Parcelable {
    val formattedSize: String
        get() {
            if (size <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            val digitGroups = (log10(size.toDouble()) / log10(1024.0)).toInt()
            return String.format(Locale.US, "%.1f %s", size / 1024.0.pow(digitGroups.toDouble()), units[digitGroups])
        }
}
