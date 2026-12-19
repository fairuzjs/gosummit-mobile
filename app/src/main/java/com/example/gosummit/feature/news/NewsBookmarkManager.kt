package com.example.gosummit.feature.news

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NewsBookmarkManager {
    private const val PREF_NAME = "mountain_news_bookmarks"
    private const val KEY_BOOKMARKS = "saved_news_ids"

    private val _bookmarksFlow = MutableStateFlow<Set<String>>(emptySet())
    val bookmarksFlow: StateFlow<Set<String>> = _bookmarksFlow.asStateFlow()
    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getStringSet(KEY_BOOKMARKS, emptySet()) ?: emptySet()
            _bookmarksFlow.value = saved
            isInitialized = true
        }
    }

    fun isBookmarked(context: Context, newsId: String): Boolean {
        init(context)
        return _bookmarksFlow.value.contains(newsId)
    }

    fun toggleBookmark(context: Context, newsId: String): Boolean {
        init(context)
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = _bookmarksFlow.value.toMutableSet()
        val isNowBookmarked = if (current.contains(newsId)) {
            current.remove(newsId)
            false
        } else {
            current.add(newsId)
            true
        }
        _bookmarksFlow.value = current
        prefs.edit().putStringSet(KEY_BOOKMARKS, current).apply()
        return isNowBookmarked
    }
}

