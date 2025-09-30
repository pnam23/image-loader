package com.example.imageloader.cache

class Config(
    val memoryCacheSize: Int = (Runtime.getRuntime()
        .maxMemory() / 1024 / 4).toInt(),
    val diskCacheSize: Long = 50 * 1024 * 1024,
)