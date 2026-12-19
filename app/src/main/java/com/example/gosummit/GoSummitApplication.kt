package com.example.gosummit

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy

/**
 * Application entry point for GoSummit.
 * Configures a global Coil [ImageLoader] with shared memory and disk caches
 * so images across Home, Explore, Detail, Profile, and Reviews decode and
 * reuse bitmaps without redundant network fetches or scrolling hitches.
 */
class GoSummitApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve(DISK_CACHE_DIR))
                    .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false)
            .crossfade(CROSSFADE_DURATION_MS)
            .build()
    }

    companion object {
        private const val DISK_CACHE_DIR = "image_cache"
        private const val DISK_CACHE_MAX_BYTES = 64L * 1024L * 1024L // 64 MB
        private const val CROSSFADE_DURATION_MS = 180
    }
}

