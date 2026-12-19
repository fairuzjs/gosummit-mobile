package com.example.gosummit

import android.graphics.Bitmap
import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.core.common.*
import com.example.gosummit.feature.booking.ui.components.BookingFlowTheme
import com.example.gosummit.ui.theme.GoSummitTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

class FeedbackComponentsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun rosterFeedbackAppearsAboveNavigationAndSurvivesPageChange() {
        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                val notifications = LocalGoSummitNotifications.current
                var page by remember { mutableStateOf(false) }
                Box(Modifier.fillMaxSize()) {
                    Text(if (page) "Halaman baru" else "Profil", Modifier.align(Alignment.Center))
                    Button(onClick = {
                        notifications.show("Data rombongan 5 pendaki berhasil disimpan!")
                        page = true
                    }, modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) { Text("Simpan rombongan") }
                }
            }
        }
        compose.onNodeWithText("Simpan rombongan").performClick()
        compose.onNodeWithText("Halaman baru").assertIsDisplayed()
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Berhasil memperbarui data rombongan").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Berhasil memperbarui data rombongan").assertIsDisplayed()
        val notification = compose.onNodeWithText("Berhasil memperbarui data rombongan").fetchSemanticsNode().boundsInWindow
        val navigation = compose.onNodeWithText("Simpan rombongan").fetchSemanticsNode().boundsInWindow
        assertTrue(notification.bottom < navigation.top)
        screenshot("notification-light")
        compose.onNodeWithContentDescription("Tutup notifikasi").performClick()
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Berhasil memperbarui data rombongan").fetchSemanticsNodes().isEmpty() }
    }

    @Test fun feedbackUsesActiveDialogLayerAndActionsStillWork() {
        var confirmed = 0
        compose.setContent {
            GoSummitTheme(darkTheme = true) {
                val notifications = LocalGoSummitNotifications.current
                var open by remember { mutableStateOf(false) }
                Button(onClick = { open = true }) { Text("Buka konfirmasi") }
                GoSummitModalVisibility(open) {
                    GoSummitConfirmationDialog(
                        onDismissRequest = { open = false },
                        title = { Text("Simpan data rombongan?") },
                        text = {
                            Column {
                                Text("Pastikan identitas seluruh pendaki sudah sesuai.")
                                TextButton(onClick = { notifications.show("Data pendaki siap disimpan") }) { Text("Periksa data") }
                            }
                        },
                        confirmButton = { GoSummitConfirmButton(onClick = { confirmed++; open = false }) { Text("Simpan") } },
                        dismissButton = { GoSummitDismissButton(onClick = { open = false }) { Text("Batal") } }
                    )
                }
            }
        }
        compose.onNodeWithText("Buka konfirmasi").performClick()
        compose.onNodeWithText("Pastikan identitas seluruh pendaki sudah sesuai.").performClick()
        compose.onNodeWithText("Simpan data rombongan?").assertIsDisplayed()
        compose.onNodeWithText("Periksa data").performClick()
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Data pendaki siap disimpan").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Data pendaki siap disimpan").assertIsDisplayed()
        val notifRange = screenYRange(compose.onNodeWithText("Data pendaki siap disimpan").fetchSemanticsNode())
        val dialogRange = screenYRange(compose.onNodeWithText("Simpan data rombongan?").fetchSemanticsNode())
        assertTrue(
            "Expected notification ($notifRange) strictly above dialog title ($dialogRange)",
            notifRange.second < dialogRange.first
        )
        screenshot("confirmation-dark-notification")
        compose.onNodeWithText("Simpan", useUnmergedTree = true).performClick()
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Simpan data rombongan?").fetchSemanticsNodes().isEmpty() }
        compose.runOnIdle { assertEquals(1, confirmed) }
        compose.onAllNodesWithText("Data pendaki siap disimpan").assertCountEquals(1)
    }

    @Test fun clearedSelectionRemainsDuringExitThenDisposes() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                var selection by remember { mutableStateOf<String?>(null) }
                Button(onClick = { selection = "Pendaki A" }) { Text("Pilih pendaki") }
                GoSummitModalItem(selection) { selected ->
                    GoSummitConfirmationDialog(
                        onDismissRequest = { selection = null },
                        title = { Text(selected) },
                        confirmButton = { GoSummitConfirmButton(onClick = { selection = null }, destructive = true) { Text("Hapus") } }
                    )
                }
            }
        }
        compose.onNodeWithText("Pilih pendaki").performClick()
        compose.mainClock.advanceTimeBy(300)
        compose.onNodeWithText("Pendaki A").assertIsDisplayed()
        screenshot("confirmation-light")
        compose.onNodeWithText("Hapus").performClick()
        compose.mainClock.advanceTimeBy(32)
        compose.onNodeWithText("Pendaki A").assertExists()
        compose.onNodeWithText("Hapus").assertIsNotEnabled()
        compose.mainClock.advanceTimeBy(300)
        compose.onNodeWithText("Pendaki A").assertDoesNotExist()
    }

    @Test fun longConfirmationKeepsActionsReachableAtLargeFontScale() {
        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.8f)) {
                    GoSummitModalVisibility(true) {
                        GoSummitConfirmationDialog(
                            onDismissRequest = {},
                            title = { Text("Konfirmasi data pendaki") },
                            text = { Column { repeat(25) { Text("Pendaki ${it + 1}") } } },
                            confirmButton = { GoSummitConfirmButton(onClick = {}) { Text("Lanjutkan") } },
                            dismissButton = { GoSummitDismissButton(onClick = {}) { Text("Kembali") } }
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("Lanjutkan").assertIsDisplayed()
        compose.onNodeWithText("Kembali").assertIsDisplayed()
        compose.onNodeWithText("Pendaki 25").performScrollTo().assertIsDisplayed()
        screenshot("confirmation-large-font")
    }

    @Test fun standaloneBookingThemeProvidesNotifications() {
        compose.setContent {
            BookingFlowTheme {
                val notifications = LocalGoSummitNotifications.current
                Box(Modifier.fillMaxSize()) {
                    Button(
                        onClick = { notifications.show("Pembayaran sedang diverifikasi", NotificationStatus.Info) },
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text("Kirim status")
                    }
                }
            }
        }
        compose.onNodeWithText("Kirim status").performClick()
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Pembayaran sedang diverifikasi").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Pembayaran sedang diverifikasi").assertIsDisplayed()
    }

    private fun screenYRange(node: SemanticsNode): Pair<Float, Float> {
        val location = IntArray(2)
        (node.root as? View)?.getLocationOnScreen(location)
        val bounds = node.boundsInRoot
        return (location[1] + bounds.top) to (location[1] + bounds.bottom)
    }

    private fun screenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        val file = File(instrumentation.targetContext.getExternalFilesDir(null), "feedback-$name.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
