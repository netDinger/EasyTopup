package com.ppk.easytopup.core.common.share

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.ppk.easytopup.core.common.coroutines.DispatcherProvider
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Saves a bitmap into the device Pictures gallery under a Easy Topup album.
 * On API 29+ uses [MediaStore] (no storage permission). On older APIs writes to
 * public Pictures and relies on legacy [android.Manifest.permission.WRITE_EXTERNAL_STORAGE].
 */
class GalleryImageSaver(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun save(bitmap: Bitmap, fileNamePrefix: String): Uri? = withContext(dispatchers.io) {
        val shareable = bitmap.toSoftwareBitmap()
        val displayName = "$fileNamePrefix-${System.currentTimeMillis()}.png"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(shareable, displayName)
            } else {
                saveViaPublicPictures(shareable, displayName)
            }
        } finally {
            if (shareable !== bitmap) shareable.recycle()
        }
    }

    private fun saveViaMediaStore(bitmap: Bitmap, displayName: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream)) {
                    resolver.delete(uri, null, null)
                    return null
                }
            } ?: run {
                resolver.delete(uri, null, null)
                return null
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun saveViaPublicPictures(bitmap: Bitmap, displayName: String): Uri? {
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            ALBUM,
        ).apply { mkdirs() }
        val file = File(directory, displayName)
        FileOutputStream(file).use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream)) return null
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DATA, file.absolutePath)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
        }
        return context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    }

    private companion object {
        const val ALBUM = "EasyTopup"
        const val PNG_QUALITY = 100
    }
}
