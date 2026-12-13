package com.prismfiles.app.backend

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object ThumbnailLoader {
    var isEnabled by mutableStateOf(true)
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadThumbnail(file: File, reqSize: Int = 128): ImageBitmap? {
        if (!isEnabled) return null
        val key = file.absolutePath
        cache[key]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(key, options)

                var inSampleSize = 1
                if (options.outHeight > reqSize || options.outWidth > reqSize) {
                    val halfHeight = options.outHeight / 2
                    val halfWidth = options.outWidth / 2
                    while ((halfHeight / inSampleSize) >= reqSize && (halfWidth / inSampleSize) >= reqSize) {
                        inSampleSize *= 2
                    }
                }

                val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
                val bitmap = BitmapFactory.decodeFile(key, decodeOptions)?.asImageBitmap()
                if (bitmap != null) cache[key] = bitmap
                bitmap
            } catch (e: Exception) {
                null
            }
        }
    }
}
