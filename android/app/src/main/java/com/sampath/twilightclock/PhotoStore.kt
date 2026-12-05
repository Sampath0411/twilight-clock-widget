package com.sampath.twilightclock

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Stores the user's chosen background photo in internal storage (copied, so no permissions are needed later). */
object PhotoStore {
    private const val FILE_NAME = "bg_photo.jpg"
    private var cached: Bitmap? = null
    private var loaded = false

    private fun file(context: Context) = File(context.filesDir, FILE_NAME)

    fun load(context: Context): Bitmap? {
        if (loaded) return cached
        loaded = true
        val f = file(context)
        cached = if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        return cached
    }

    fun save(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bmp = BitmapFactory.decodeStream(input) ?: return false
                FileOutputStream(file(context)).use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 90, out) }
                cached = bmp
                loaded = true
                true
            } ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun clear(context: Context) {
        file(context).delete()
        cached = null
        loaded = true
    }
}
