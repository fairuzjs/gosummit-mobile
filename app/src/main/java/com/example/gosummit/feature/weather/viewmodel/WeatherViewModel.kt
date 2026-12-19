package com.example.gosummit.feature.weather.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.data.repository.WeatherRepository
import com.example.gosummit.domain.model.WeatherForecast
import com.example.gosummit.domain.model.WeatherLocation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val INDONESIAN_MAJOR_CITIES = listOf(
    WeatherLocation(name = "Bandung", region = "Jawa Barat, Indonesia", latitude = -6.9175, longitude = 107.6191),
    WeatherLocation(name = "Jakarta", region = "DKI Jakarta, Indonesia", latitude = -6.2088, longitude = 106.8456),
    WeatherLocation(name = "Yogyakarta", region = "DI Yogyakarta, Indonesia", latitude = -7.7956, longitude = 110.3695),
    WeatherLocation(name = "Surabaya", region = "Jawa Timur, Indonesia", latitude = -7.2575, longitude = 112.7521),
    WeatherLocation(name = "Semarang", region = "Jawa Tengah, Indonesia", latitude = -6.9667, longitude = 110.4167),
    WeatherLocation(name = "Denpasar", region = "Bali, Indonesia", latitude = -8.6705, longitude = 115.2126),
    WeatherLocation(name = "Medan", region = "Sumatera Utara, Indonesia", latitude = 3.5952, longitude = 98.6722),
    WeatherLocation(name = "Makassar", region = "Sulawesi Selatan, Indonesia", latitude = -5.1477, longitude = 119.4327),
    WeatherLocation(name = "Malang", region = "Jawa Timur, Indonesia", latitude = -7.9797, longitude = 112.6304),
    WeatherLocation(name = "Palembang", region = "Sumatera Selatan, Indonesia", latitude = -2.9761, longitude = 104.7754),
    WeatherLocation(name = "Balikpapan", region = "Kalimantan Timur, Indonesia", latitude = -1.2379, longitude = 116.8529),
    WeatherLocation(name = "Manado", region = "Sulawesi Utara, Indonesia", latitude = 1.4748, longitude = 124.8421)
)

@Immutable
data class WeatherUiState(
    val location: WeatherLocation? = null,
    val majorCities: List<WeatherLocation> = INDONESIAN_MAJOR_CITIES,
    val query: String = "",
    val results: List<WeatherLocation> = emptyList(),
    val searching: Boolean = false,
    val searchComplete: Boolean = false,
    val searchError: String? = null,
    val forecast: WeatherForecast? = null,
    val loading: Boolean = false,
    val cached: Boolean = false,
    val error: String? = null,
    val selectedHour: Long? = null
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository(application)
    private val _state = MutableStateFlow(WeatherUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val initial = repository.lastLocation() ?: INDONESIAN_MAJOR_CITIES.first()
            selectLocation(initial)
        }
    }

    fun setQuery(query: String) {
        searchJob?.cancel()
        _state.update { it.copy(query = query, results = emptyList(), searchError = null,
            searching = query.trim().length >= 2, searchComplete = false) }
        if (query.trim().length < 2) return
        searchJob = viewModelScope.launch {
            delay(400)
            try {
                val clean = query.trim()
                val localMatches = INDONESIAN_MAJOR_CITIES.filter {
                    it.name.contains(clean, ignoreCase = true) || it.region.contains(clean, ignoreCase = true)
                }
                val remoteResults = repository.search(clean)
                val combined = (localMatches + remoteResults).distinctBy { it.key }
                _state.update { it.copy(results = combined, searching = false, searchComplete = true) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _state.update { it.copy(searching = false, searchError = "Pencarian kota gagal. Periksa koneksi dan coba lagi.") }
            }
        }
    }

    fun selectLocation(location: WeatherLocation) {
        loadJob?.cancel()
        searchJob?.cancel()
        _state.update { it.copy(location = location, query = "", results = emptyList(), searching = false,
            searchComplete = false, searchError = null, forecast = null, selectedHour = null, loading = true, error = null, cached = false) }
        loadJob = viewModelScope.launch {
            repository.rememberLocation(location)
            val cached = repository.cached(location)
            _state.update { it.copy(forecast = cached, cached = cached != null) }
            fetch(location)
        }
    }

    fun refresh(onlyIfStale: Boolean = false) {
        val state = _state.value
        val location = state.location ?: return
        if (state.loading) return
        if (onlyIfStale && !state.cached && state.forecast != null &&
            System.currentTimeMillis() - state.forecast.fetchedAt < 15 * 60_000) return
        loadJob?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch { fetch(location) }
    }

    private suspend fun fetch(location: WeatherLocation) {
        try {
            val forecast = repository.forecast(location)
            _state.update { it.copy(forecast = forecast, loading = false, cached = false, error = null,
                selectedHour = it.selectedHour?.takeIf { time -> forecast.nextHours().any { hour -> hour.time == time } }) }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            _state.update { it.copy(loading = false, cached = it.forecast != null,
                error = "Cuaca belum dapat diperbarui. Periksa koneksi atau coba lagi nanti.") }
        }
    }

    fun selectHour(time: Long?) { _state.update { it.copy(selectedHour = time) } }
}
