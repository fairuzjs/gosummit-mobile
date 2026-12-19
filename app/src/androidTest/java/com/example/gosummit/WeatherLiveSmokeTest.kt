package com.example.gosummit

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.domain.model.WeatherLocation
import com.example.gosummit.feature.weather.ui.WeatherScreen
import com.example.gosummit.feature.weather.viewmodel.WeatherViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant
import java.time.format.DateTimeFormatter

/** Explicit opt-in network smoke test: -Pandroid.testInstrumentationRunnerArguments.weatherLive=true */
@RunWith(AndroidJUnit4::class)
class WeatherLiveSmokeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fetchWeatherSelectForecastAndInspectDetails() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("weatherLive") == "true")
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = WeatherViewModel(app)
        compose.setContent { GoSummitTheme(darkTheme = false) {
            WeatherScreen(onNavigateBack = {}, viewModel = viewModel)
        } }
        compose.onNodeWithText("Animasi").performClick()
        compose.runOnIdle {
            viewModel.selectLocation(WeatherLocation("Bandung", "Jawa Barat, Indonesia", -6.9175, 107.6191))
        }
        compose.waitUntil(45_000) { !viewModel.state.value.loading }
        assertNull(viewModel.state.value.error)
        val forecast = requireNotNull(viewModel.state.value.forecast)
        assertEquals(7, forecast.daily.size)
        assertEquals(24, forecast.nextHours().size)
        compose.onNodeWithText("CUACA TERKINI").assertExists()
        screenshot(app, "weather-current.png")

        scrollTo("Prakiraan 24 jam")
        compose.onNodeWithText("Hujan", useUnmergedTree = true).performClick()
        val hour = forecast.nextHours()[1]
        val label = DateTimeFormatter.ofPattern("HH.mm").format(Instant.ofEpochSecond(hour.time).atZone(forecast.zone))
        compose.onNodeWithText(label).performClick()
        compose.runOnIdle { assertEquals(hour.time, viewModel.state.value.selectedHour) }
        screenshot(app, "weather-hourly.png")
        scrollTo("PRAKIRAAN PILIHAN")
        compose.onNodeWithText("Kembali ke sekarang").performClick()
        compose.runOnIdle { assertNull(viewModel.state.value.selectedHour) }
        scrollTo("Kelembapan")
        compose.onNodeWithText("Kelembapan").performClick()
        compose.onNodeWithText("Mengerti").assertIsDisplayed().performClick()
        screenshot(app, "weather-details.png")
        scrollTo("Prakiraan 7 hari")
        screenshot(app, "weather-daily.png")
    }

    private fun scrollTo(text: String) {
        compose.onNodeWithTag("weather-content").performScrollToNode(hasText(text))
        compose.onNodeWithText(text).assertIsDisplayed()
    }

    private fun screenshot(app: Application, name: String) {
        compose.waitForIdle()
        // Let SurfaceFlinger present the frame before capturing the physical display.
        android.os.SystemClock.sleep(500)
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(app.getExternalFilesDir(null), name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
