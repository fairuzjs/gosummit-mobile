package com.example.gosummit.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Central coroutine dispatchers so heavy computations and I/O stay off the Main Thread
 * in production while remaining deterministically overridable in unit tests.
 */
object AppDispatchers {
    @Volatile
    var default: CoroutineDispatcher = Dispatchers.Default

    @Volatile
    var io: CoroutineDispatcher = Dispatchers.IO

    fun reset() {
        default = Dispatchers.Default
        io = Dispatchers.IO
    }
}

