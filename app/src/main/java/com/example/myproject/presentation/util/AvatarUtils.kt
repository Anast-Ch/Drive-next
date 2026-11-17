package com.example.myproject.presentation.util

import android.graphics.BitmapFactory
import android.widget.ImageView
import java.io.File

object AvatarUtils {

    private const val TARGET_SIZE_PX = 480

    fun applyAvatar(imageView: ImageView, file: File?, placeholderRes: Int) {
        val bitmap = file?.takeIf { it.exists() && it.length() > 0L }?.let { existing ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(existing.absolutePath, bounds)
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = maxOf(1, maxSide / TARGET_SIZE_PX)
            BitmapFactory.decodeFile(
                existing.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            )
        }
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap)
        } else {
            imageView.setImageResource(placeholderRes)
        }
    }
}
