package com.example.imageloader.cache

import android.graphics.Bitmap
import android.util.Log
import android.util.LruCache

class MemoryCache(private val maxSize: Int) : ImageCache {
    private val cache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(maxSize) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount / 1024
        }
    }

    override fun put(url: String, bitmap: Bitmap) {
        cache.put(url, bitmap)
    }

    override fun get(url: String): Bitmap? {
        val startTime = System.currentTimeMillis()
        val bitmap = cache.get(url)
        val endTime = System.currentTimeMillis()
        if (bitmap != null) {
            Log.d("Cache", "Memory cache hit for: $url, time: ${endTime - startTime}ms")
        }
        return bitmap
    }

    override fun clear() {
        cache.evictAll()
    }
}