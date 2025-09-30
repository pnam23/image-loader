package com.example.imageloader.cache


import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.jakewharton.disklrucache.DiskLruCache
import java.io.File
import java.io.OutputStream
import java.math.BigInteger
import java.security.MessageDigest

class DiskCache(context: Context, maxSize: Long) : ImageCache {
    private val cache: DiskLruCache

    init {
        val cacheDir = File(context.cacheDir, "image_loader_disk_cache")
        cache = DiskLruCache.open(cacheDir, 1, 1, maxSize)
    }

    override fun put(url: String, bitmap: Bitmap) {
        val key = hashKeyForDisk(url)
        val editor = cache.edit(key) ?: return
        try {
            val outputStream: OutputStream = editor.newOutputStream(0)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            editor.commit()
        } catch (e: Exception) {
            editor.abort()
        }
    }

    override fun get(url: String): Bitmap? {
        val key = hashKeyForDisk(url)
        val startTime = System.currentTimeMillis()
        val snapshot = cache.get(key) ?: return null

        return try {
            val inputStream = snapshot.getInputStream(0)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val endTime = System.currentTimeMillis()
            if (bitmap != null) {
                Log.d("Cache", "Disk cache hit for: $url, time: ${endTime - startTime}ms")
            }
            bitmap
        } catch (e: Exception) {
            null
        } finally {
            snapshot.close()
        }
    }

    override fun clear() {
        cache.delete()
    }

    private fun hashKeyForDisk(key: String): String {
        val md = MessageDigest.getInstance("MD5")
        md.update(key.toByteArray())
        return BigInteger(1, md.digest()).toString(16).padStart(32, '0')
    }
}