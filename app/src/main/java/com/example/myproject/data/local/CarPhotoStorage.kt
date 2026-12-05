package com.example.myproject.data.local

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.Bitmap
import android.net.Uri
import java.io.File

object CarPhotoStorage {

    fun copyPhoto(context: Context, uri: Uri): String {
        val directory = File(context.cacheDir, "car_photos").apply { mkdirs() }
        val file = File.createTempFile("car_", ".jpg", directory)

        try {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > 1600) {
                    val scale = 1600.0 / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }

            try {
                file.outputStream().use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output))
                }
            } finally {
                bitmap.recycle()
            }

            return file.absolutePath
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }
}
