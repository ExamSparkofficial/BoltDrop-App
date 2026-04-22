package com.example.boltdrop.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.boltdrop.models.FileMetadata

object FileUtils {
    fun getFileMetadata(context: Context, uri: Uri): FileMetadata? {
        val contentResolver = context.contentResolver
        val cursor = contentResolver.query(uri, null, null, null, null)

        return cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                
                val name = it.getString(nameIndex)
                val size = it.getLong(sizeIndex)
                val extension = name.substringAfterLast('.', "")
                
                FileMetadata(
                    name = name,
                    size = size,
                    uri = uri.toString(),
                    extension = extension
                )
            } else null
        }
    }
}
