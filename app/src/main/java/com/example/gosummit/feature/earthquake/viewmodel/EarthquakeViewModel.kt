package com.example.gosummit.feature.earthquake.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.EarthquakeRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.Earthquake
import com.example.gosummit.domain.model.EarthquakeFeedTab
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.NearbyMountainDistance
import com.example.gosummit.domain.model.findNearestMountains
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class TabFeedState<T>(
    val data: T? = null,
    val loading: Boolean = false,
    val cached: Boolean = false,
    val error: String? = null,
    val fetchedAt: Long = 0L
)

@Immutable
data class EarthquakeUiState(
    val selectedTab: EarthquakeFeedTab = EarthquakeFeedTab.LATEST,
    val latest: TabFeedState<Earthquake> = TabFeedState(),
    val magnitude5Plus: TabFeedState<List<Earthquake>> = TabFeedState(),
    val felt: TabFeedState<List<Earthquake>> = TabFeedState(),
    val catalogMountains: List<Mountain> = emptyList(),
    val selectedDetail: Earthquake? = null
) {
    val currentLoading: Boolean
        get() = when (selectedTab) {
            EarthquakeFeedTab.LATEST -> latest.loading
            EarthquakeFeedTab.MAGNITUDE_5_PLUS -> magnitude5Plus.loading
            EarthquakeFeedTab.FELT -> felt.loading
        }

    fun nearestMountainsFor(
        earthquake: Earthquake,
        limit: Int = 3
    ): List<NearbyMountainDistance> = findNearestMountains(
        epicenterLat = earthquake.latitude,
        epicenterLon = earthquake.longitude,
        catalogMountains = catalogMountains,
        limit = limit
    )
}

class EarthquakeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EarthquakeRepository(application)
    private val mountainRepository by lazy { MountainRepository() }

    private val _state = MutableStateFlow(EarthquakeUiState())
    val state = _state.asStateFlow()

    private val tabJobs = mutableMapOf<EarthquakeFeedTab, Job>()

    init {
        observeCatalogMountains()
        loadTab(EarthquakeFeedTab.LATEST, onlyIfStale = false)
    }

    private fun observeCatalogMountains() {
        viewModelScope.launch {
            runCatching {
                mountainRepository.getHomeMountains()
                    .catch { /* Fallback ke koordinat gunung referensi Indonesia bila Firestore offline */ }
                    .collect { result ->
                        if (result is Resource.Success) {
                            _state.update { it.copy(catalogMountains = result.data) }
                        }
                    }
            }
        }
    }

    fun selectTab(tab: EarthquakeFeedTab) {
        _state.update { it.copy(selectedTab = tab) }
        loadTab(tab, onlyIfStale = true)
    }

    fun refreshActiveTab(onlyIfStale: Boolean = false) {
        loadTab(_state.value.selectedTab, onlyIfStale = onlyIfStale)
    }

    fun openDetail(earthquake: Earthquake) {
        _state.update { it.copy(selectedDetail = earthquake) }
    }

    fun closeDetail() {
        _state.update { it.copy(selectedDetail = null) }
    }

    private fun loadTab(tab: EarthquakeFeedTab, onlyIfStale: Boolean) {
        when (tab) {
            EarthquakeFeedTab.LATEST -> loadLatest(onlyIfStale)
            EarthquakeFeedTab.MAGNITUDE_5_PLUS -> loadMagnitude5Plus(onlyIfStale)
            EarthquakeFeedTab.FELT -> loadFelt(onlyIfStale)
        }
    }

    private fun isFresh(feed: TabFeedState<*>): Boolean =
        !feed.cached &&
            feed.data != null &&
            feed.fetchedAt > 0L &&
            System.currentTimeMillis() - feed.fetchedAt < STALE_WINDOW_MS

    private fun loadLatest(onlyIfStale: Boolean) {
        val current = _state.value.latest
        if (current.loading) return
        if (onlyIfStale && isFresh(current)) return

        tabJobs[EarthquakeFeedTab.LATEST]?.cancel()
        _state.update { it.copy(latest = it.latest.copy(loading = true, error = null)) }

        tabJobs[EarthquakeFeedTab.LATEST] = viewModelScope.launch {
            if (_state.value.latest.data == null) {
                val cached = repository.cachedLatest()
                if (cached != null) {
                    _state.update {
                        it.copy(
                            latest = it.latest.copy(
                                data = cached,
                                cached = true,
                                fetchedAt = cached.fetchedAt
                            )
                        )
                    }
                }
            }
            try {
                val fresh = repository.fetchLatest()
                _state.update {
                    it.copy(
                        latest = TabFeedState(
                            data = fresh,
                            loading = false,
                            cached = false,
                            error = null,
                            fetchedAt = fresh.fetchedAt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Informasi gempa terbaru belum dapat diperbarui. Periksa koneksi internet Anda."
                _state.update {
                    it.copy(
                        latest = it.latest.copy(
                            loading = false,
                            cached = it.latest.data != null,
                            error = msg
                        )
                    )
                }
            }
        }
    }

    private fun loadMagnitude5Plus(onlyIfStale: Boolean) {
        val current = _state.value.magnitude5Plus
        if (current.loading) return
        if (onlyIfStale && isFresh(current)) return

        tabJobs[EarthquakeFeedTab.MAGNITUDE_5_PLUS]?.cancel()
        _state.update { it.copy(magnitude5Plus = it.magnitude5Plus.copy(loading = true, error = null)) }

        tabJobs[EarthquakeFeedTab.MAGNITUDE_5_PLUS] = viewModelScope.launch {
            if (_state.value.magnitude5Plus.data == null) {
                val cached = repository.cachedMagnitude5Plus()
                if (!cached.isNullOrEmpty()) {
                    _state.update {
                        it.copy(
                            magnitude5Plus = it.magnitude5Plus.copy(
                                data = cached,
                                cached = true,
                                fetchedAt = cached.first().fetchedAt
                            )
                        )
                    }
                }
            }
            try {
                val fresh = repository.fetchMagnitude5Plus()
                val fetchedAt = fresh.firstOrNull()?.fetchedAt ?: System.currentTimeMillis()
                _state.update {
                    it.copy(
                        magnitude5Plus = TabFeedState(
                            data = fresh,
                            loading = false,
                            cached = false,
                            error = null,
                            fetchedAt = fetchedAt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Daftar gempa M 5.0+ belum dapat dimuat. Periksa koneksi internet Anda."
                _state.update {
                    it.copy(
                        magnitude5Plus = it.magnitude5Plus.copy(
                            loading = false,
                            cached = !it.magnitude5Plus.data.isNullOrEmpty(),
                            error = msg
                        )
                    )
                }
            }
        }
    }

    private fun loadFelt(onlyIfStale: Boolean) {
        val current = _state.value.felt
        if (current.loading) return
        if (onlyIfStale && isFresh(current)) return

        tabJobs[EarthquakeFeedTab.FELT]?.cancel()
        _state.update { it.copy(felt = it.felt.copy(loading = true, error = null)) }

        tabJobs[EarthquakeFeedTab.FELT] = viewModelScope.launch {
            if (_state.value.felt.data == null) {
                val cached = repository.cachedFelt()
                if (!cached.isNullOrEmpty()) {
                    _state.update {
                        it.copy(
                            felt = it.felt.copy(
                                data = cached,
                                cached = true,
                                fetchedAt = cached.first().fetchedAt
                            )
                        )
                    }
                }
            }
            try {
                val fresh = repository.fetchFelt()
                val fetchedAt = fresh.firstOrNull()?.fetchedAt ?: System.currentTimeMillis()
                _state.update {
                    it.copy(
                        felt = TabFeedState(
                            data = fresh,
                            loading = false,
                            cached = false,
                            error = null,
                            fetchedAt = fetchedAt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Daftar gempa dirasakan belum dapat dimuat. Periksa koneksi internet Anda."
                _state.update {
                    it.copy(
                        felt = it.felt.copy(
                            loading = false,
                            cached = !it.felt.data.isNullOrEmpty(),
                            error = msg
                        )
                    )
                }
            }
        }
    }

    companion object {
        private const val STALE_WINDOW_MS = 5 * 60_000L
    }
}
