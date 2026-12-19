package com.example.gosummit.feature.explore.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.feature.explore.ui.components.getMountainPrice
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ExploreSortOption(val displayName: String) {
    RECOMMENDED("Rekomendasi"),
    POPULARITY("Paling Populer"),
    ELEVATION_DESC("Ketinggian: Tertinggi"),
    ELEVATION_ASC("Ketinggian: Terendah"),
    NAME_ASC("Nama: A - Z")
}

@Immutable
data class ExploreUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val selectedProvince: String = "Semua",
    val selectedDifficulty: String = "Semua",
    val sortBy: ExploreSortOption = ExploreSortOption.RECOMMENDED,
    val isCompactView: Boolean = false,
    val isFilterSheetVisible: Boolean = false,
    val mountainsResult: Resource<List<Mountain>> = Resource.Loading,
    val mountainRatings: Map<String, Double> = emptyMap(),
    val mountainReviewCounts: Map<String, Int> = emptyMap(),
    val mountainPrices: Map<String, Double> = emptyMap()
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (selectedProvince != "Semua") count++
            if (selectedDifficulty != "Semua") count++
            if (sortBy != ExploreSortOption.RECOMMENDED) count++
            return count
        }

    fun getRatingForMountain(mountain: Mountain): Double {
        return mountainRatings[mountain.id]
            ?: mountainRatings[mountain.name.lowercase()]
            ?: 0.0
    }

    fun getReviewCountForMountain(mountain: Mountain): Int {
        return mountainReviewCounts[mountain.id]
            ?: mountainReviewCounts[mountain.name.lowercase()]
            ?: 0
    }

    fun getPriceForMountain(mountain: Mountain): Double {
        val schedulePrice = mountainPrices[mountain.id]
            ?: mountainPrices[mountain.name.lowercase()]
        return if (schedulePrice != null && schedulePrice > 0) {
            schedulePrice
        } else {
            getMountainPrice(mountain).toDouble()
        }
    }
}

class ExploreViewModel(
    private val mountainRepository: MountainRepository? = null,
    private val reviewRepository: ReviewRepository? = null
) : ViewModel() {

    private val repository by lazy { mountainRepository ?: MountainRepository() }
    private val reviewRepo by lazy { reviewRepository ?: ReviewRepository() }

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var allLoadedMountains: List<Mountain> = emptyList()
    private var allLoadedSchedules: List<Schedule> = emptyList()
    private var allLoadedReviews: List<CommunityReview> = emptyList()
    private var mountainsJob: Job? = null
    private var ratingsJob: Job? = null
    private var filterJob: Job? = null
    private var searchDebounceJob: Job? = null

    val categories = listOf("Semua", "Populer", "Ramah Pemula", "Atap Jawa", "Luar Jawa")
    val provinces = listOf("Semua", "Jawa Barat", "Jawa Tengah", "Jawa Timur", "Nusa Tenggara Barat", "DI Yogyakarta")
    val difficulties = listOf("Semua", "Mudah", "Sedang", "Sangat Sulit")
    val sortOptions = ExploreSortOption.entries

    init {
        loadMountains()
        observeSchedules()
        observeReviews()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        if (query.isBlank()) {
            applyFiltersAndSorting()
        } else {
            searchDebounceJob = viewModelScope.launch {
                delay(120)
                applyFiltersAndSorting()
            }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFiltersAndSorting()
    }

    fun onProvinceSelected(province: String) {
        _uiState.update { it.copy(selectedProvince = province) }
        applyFiltersAndSorting()
    }

    fun onDifficultySelected(difficulty: String) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        applyFiltersAndSorting()
    }

    fun onSortOptionSelected(sortOption: ExploreSortOption) {
        _uiState.update { it.copy(sortBy = sortOption) }
        applyFiltersAndSorting()
    }

    fun toggleViewMode() {
        _uiState.update { it.copy(isCompactView = !it.isCompactView) }
    }

    fun setFilterSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(isFilterSheetVisible = visible) }
    }

    fun resetAllFilters() {
        searchDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = "Semua",
                selectedProvince = "Semua",
                selectedDifficulty = "Semua",
                sortBy = ExploreSortOption.RECOMMENDED
            )
        }
        applyFiltersAndSorting()
    }

    fun loadMountains() {
        mountainsJob?.cancel()
        mountainsJob = viewModelScope.launch {
            _uiState.update { it.copy(mountainsResult = Resource.Loading) }
            repository.getMountains().collect { resource ->
                if (resource is Resource.Success) {
                    allLoadedMountains = resource.data
                    updateMountainRatingsAndPrices()
                    applyFiltersAndSorting()
                } else if (resource is Resource.Error) {
                    _uiState.update { it.copy(mountainsResult = resource) }
                }
            }
        }
    }

    private fun observeSchedules() {
        viewModelScope.launch {
            repository.getAllSchedules().collect { resource ->
                if (resource is Resource.Success) {
                    allLoadedSchedules = resource.data
                    updateMountainRatingsAndPrices()
                }
            }
        }
    }

    private fun observeReviews() {
        viewModelScope.launch {
            reviewRepo.getAllReviews().collect { resource ->
                if (resource is Resource.Success) {
                    allLoadedReviews = resource.data
                    updateMountainRatingsAndPrices()
                }
            }
        }
    }

    private fun updateMountainRatingsAndPrices() {
        val mountainsSnapshot = allLoadedMountains
        val schedulesSnapshot = allLoadedSchedules
        val reviewsSnapshot = allLoadedReviews
        ratingsJob?.cancel()
        ratingsJob = viewModelScope.launch {
            val (priceMap, ratingMap, countMap) = withContext(AppDispatchers.default) {
                val prices = mutableMapOf<String, Double>()
                val ratings = mutableMapOf<String, Double>()
                val counts = mutableMapOf<String, Int>()

                for (m in mountainsSnapshot) {
                    val lowerName = m.name.lowercase()
                    val matchingSchedules = schedulesSnapshot.filter { s ->
                        s.mountainId.equals(m.id, ignoreCase = true) ||
                        (s.mountainId.isNotBlank() && s.mountainId.equals(m.slug, ignoreCase = true)) ||
                        (s.mountainId.isNotBlank() && m.name.contains(s.mountainId, ignoreCase = true))
                    }
                    val minPrice = matchingSchedules.asSequence().map { it.price }.filter { it > 0 }.minOrNull()
                    val resolvedPrice = if (minPrice != null && minPrice > 0) minPrice else getMountainPrice(m).toDouble()
                    prices[m.id] = resolvedPrice
                    prices[lowerName] = resolvedPrice

                    var ratingSum = 0
                    var ratingCount = 0
                    for (r in reviewsSnapshot) {
                        val matches = r.mountainId.equals(m.id, ignoreCase = true) ||
                            (r.mountainName.isNotBlank() && (
                                r.mountainName.contains(m.name, ignoreCase = true) ||
                                m.name.contains(r.mountainName, ignoreCase = true)
                            ))
                        if (matches) {
                            ratingSum += r.rating
                            ratingCount++
                        }
                    }
                    val avg = if (ratingCount > 0) ratingSum.toDouble() / ratingCount else 0.0
                    ratings[m.id] = avg
                    ratings[lowerName] = avg
                    counts[m.id] = ratingCount
                    counts[lowerName] = ratingCount
                }
                Triple(prices, ratings, counts)
            }

            _uiState.update {
                it.copy(
                    mountainPrices = priceMap,
                    mountainRatings = ratingMap,
                    mountainReviewCounts = countMap
                )
            }
        }
    }

    private fun applyFiltersAndSorting() {
        val state = _uiState.value
        val mountainsSnapshot = allLoadedMountains
        if (mountainsSnapshot.isEmpty() && state.mountainsResult is Resource.Loading) return

        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            val filtered = withContext(AppDispatchers.default) {
                var result = mountainsSnapshot

                // 1. Search Query Filter
                if (state.searchQuery.isNotBlank()) {
                    val q = state.searchQuery.trim().lowercase()
                    result = result.filter { m ->
                        m.name.lowercase().contains(q) ||
                        m.location.lowercase().contains(q) ||
                        m.province.lowercase().contains(q) ||
                        m.description.lowercase().contains(q)
                    }
                }

                // 2. Quick Category Filter
                when (state.selectedCategory) {
                    "Populer" -> result = result.filter { it.isPopular || it.isRecommended }
                    "Ramah Pemula" -> result = result.filter { it.difficulty.equals("Mudah", ignoreCase = true) }
                    "Atap Jawa" -> result = result.filter {
                        it.province.contains("Jawa", ignoreCase = true) && it.elevationMeters >= 3000
                    }
                    "Luar Jawa" -> result = result.filter {
                        !it.province.contains("Jawa", ignoreCase = true)
                    }
                }

                // 3. Province Filter
                if (state.selectedProvince != "Semua") {
                    result = result.filter { it.province.equals(state.selectedProvince, ignoreCase = true) }
                }

                // 4. Difficulty Filter
                if (state.selectedDifficulty != "Semua") {
                    val target = state.selectedDifficulty.replace("Tingkat:", "").trim()
                    result = result.filter {
                        it.difficulty.equals(target, ignoreCase = true) ||
                        it.difficulty.contains(target, ignoreCase = true)
                    }
                }

                // 5. Sorting
                when (state.sortBy) {
                    ExploreSortOption.RECOMMENDED -> result.sortedWith(
                        compareByDescending<Mountain> { it.isRecommended }
                            .thenByDescending { it.isPopular }
                    )
                    ExploreSortOption.POPULARITY -> result.sortedByDescending { it.isPopular }
                    ExploreSortOption.ELEVATION_DESC -> result.sortedByDescending { it.elevationMeters }
                    ExploreSortOption.ELEVATION_ASC -> result.sortedBy { it.elevationMeters }
                    ExploreSortOption.NAME_ASC -> result.sortedBy { it.name }
                }
            }

            _uiState.update { it.copy(mountainsResult = Resource.Success(filtered)) }
        }
    }
}
