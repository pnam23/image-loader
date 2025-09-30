package com.example.imageloader.cache

import android.graphics.Bitmap

class CacheRepository(
    private val memoryCache: MemoryCache,
    private val diskCache: DiskCache
) : ImageCache {

    override fun put(url: String, bitmap: Bitmap) {
        memoryCache.put(url, bitmap)
        diskCache.put(url, bitmap)
    }

    override fun get(url: String): Bitmap? {
        return memoryCache.get(url) ?: diskCache.get(url)?.also { memoryCache.put(url, it) }
    }

    override fun clear() {
        memoryCache.clear()
        diskCache.clear()
    }
}