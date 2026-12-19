package com.example.gosummit

import com.example.gosummit.core.common.*
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedbackNotificationsTest {
    @Test fun messagesStayVisibleForThreeSecondsAndNeverOverlap() = runTest {
        val state = GoSummitNotificationState()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.run {} }
        state.show("Pesan pertama")
        state.show("Pesan kedua")
        runCurrent()
        assertEquals("Pesan pertama", state.current?.message)
        advanceTimeBy(FEEDBACK_MOTION_MS + NOTIFICATION_DURATION_MS - 1)
        assertTrue(state.visible)
        advanceTimeBy(1)
        runCurrent()
        assertFalse(state.visible)
        assertEquals("Pesan pertama", state.current?.message)
        advanceTimeBy(FEEDBACK_MOTION_MS.toLong())
        runCurrent()
        assertEquals("Pesan kedua", state.current?.message)
        assertTrue(state.visible)
    }

    @Test fun navigatingAwayDoesNotCancelAlreadyQueuedFeedback() = runTest {
        val state = GoSummitNotificationState()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.run {} }
        val page = launch { state.showSnackbar("Berhasil memperbarui profil") }
        runCurrent()
        page.cancel()
        runCurrent()
        assertEquals("Berhasil memperbarui profil", state.current?.message)
        assertTrue(state.visible)
        advanceTimeBy(NOTIFICATION_DURATION_MS + FEEDBACK_MOTION_MS * 2L)
        runCurrent()
        assertNull(state.current)
    }

    @Test fun manualDismissReleasesQueueWithoutWaitingForTimeout() = runTest {
        val state = GoSummitNotificationState()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.run {} }
        val result = async { state.showSnackbar("Tersimpan") }
        runCurrent()
        state.show("Pesan lanjutan")
        runCurrent()
        // Dismiss the first visible message and ensure the next message can enter.
        state.currentSnackbarData?.dismiss()
        advanceTimeBy(FEEDBACK_MOTION_MS * 2L)
        runCurrent()
        assertEquals("Pesan lanjutan", state.current?.message)
        assertEquals(androidx.compose.material3.SnackbarResult.Dismissed, result.await())
    }

    @Test fun errorAndWarningTakePriorityOverSuccessWords() {
        assertEquals(NotificationStatus.Error, notificationStatus("Gagal menyimpan data yang berhasil dimuat"))
        assertEquals(NotificationStatus.Warning, notificationStatus("Lengkapi identitas sebelum disimpan"))
        assertEquals(NotificationStatus.Success, notificationStatus("Profil berhasil diperbarui."))
    }

    @Test fun rosterFeedbackIsConciseAndBlankMessagesAreIgnored() = runTest {
        val state = GoSummitNotificationState()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.run {} }
        state.show(" ")
        runCurrent()
        assertNull(state.current)
        state.show("Data rombongan 5 pendaki berhasil disimpan!")
        runCurrent()
        assertEquals("Berhasil memperbarui data rombongan", state.current?.message)
        assertEquals(NotificationStatus.Success, state.current?.status)
    }
}
