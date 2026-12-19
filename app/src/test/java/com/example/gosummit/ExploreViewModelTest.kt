package com.example.gosummit

import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.feature.explore.ui.components.getMountainPrice
import com.example.gosummit.feature.explore.viewmodel.ExploreViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        AppDispatchers.default = testDispatcher
        AppDispatchers.io = testDispatcher
    }

    @After
    fun tearDown() {
        AppDispatchers.reset()
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        mountainRepo: MountainRepository = FakeMountainRepository(),
        reviewRepo: ReviewRepository = FakeReviewRepository()
    ): ExploreViewModel {
        return ExploreViewModel(
            mountainRepository = mountainRepo,
            reviewRepository = reviewRepo
        )
    }

    @Test
    fun exploreViewModel_initialState_hasDefaultFilters() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertEquals("", state.searchQuery)
        assertEquals("Semua", state.selectedProvince)
        assertEquals("Semua", state.selectedDifficulty)
    }

    @Test
    fun exploreViewModel_onSearchQueryChanged_updatesState() {
        val viewModel = createViewModel()
        viewModel.onSearchQueryChanged("Rinjani")

        val state = viewModel.uiState.value
        assertEquals("Rinjani", state.searchQuery)
    }

    @Test
    fun exploreViewModel_onProvinceSelected_updatesState() {
        val viewModel = createViewModel()
        viewModel.onProvinceSelected("Jawa Barat")

        val state = viewModel.uiState.value
        assertEquals("Jawa Barat", state.selectedProvince)
    }

    @Test
    fun exploreViewModel_onCategorySelected_updatesState() {
        val viewModel = createViewModel()
        viewModel.onCategorySelected("Populer")

        val state = viewModel.uiState.value
        assertEquals("Populer", state.selectedCategory)
    }

    @Test
    fun exploreViewModel_toggleViewMode_updatesState() {
        val viewModel = createViewModel()
        assertEquals(false, viewModel.uiState.value.isCompactView)

        viewModel.toggleViewMode()
        assertEquals(true, viewModel.uiState.value.isCompactView)
    }

    @Test
    fun exploreViewModel_resetAllFilters_restoresDefaults() {
        val viewModel = createViewModel()
        viewModel.onSearchQueryChanged("Rinjani")
        viewModel.onCategorySelected("Populer")
        viewModel.onProvinceSelected("Jawa Barat")
        viewModel.onDifficultySelected("Mudah")

        viewModel.resetAllFilters()

        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertEquals("Semua", state.selectedCategory)
        assertEquals("Semua", state.selectedProvince)
        assertEquals("Semua", state.selectedDifficulty)
    }

    @Test
    fun exploreViewModel_mountainRatings_zeroWhenNoReviews() {
        val viewModel = createViewModel(
            mountainRepo = FakeMountainRepository(),
            reviewRepo = FakeReviewRepository(reviews = emptyList())
        )

        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", province = "NTB")
        val state = viewModel.uiState.value

        assertEquals(0.0, state.getRatingForMountain(rinjani), 0.001)
        assertEquals(0, state.getReviewCountForMountain(rinjani))
    }

    @Test
    fun exploreViewModel_mountainRatings_calculatedCorrectlyWhenReviewsExist() {
        val fakeReviews = listOf(
            CommunityReview(id = "rev_1", mountainId = "rinjani", rating = 5),
            CommunityReview(id = "rev_2", mountainId = "rinjani", rating = 4)
        )
        val viewModel = createViewModel(
            mountainRepo = FakeMountainRepository(),
            reviewRepo = FakeReviewRepository(reviews = fakeReviews)
        )

        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", province = "NTB")
        val state = viewModel.uiState.value

        assertEquals(4.5, state.getRatingForMountain(rinjani), 0.001)
        assertEquals(2, state.getReviewCountForMountain(rinjani))
    }

    @Test
    fun exploreViewModel_mountainPrice_usesAdminSchedulePrice() {
        val viewModel = createViewModel(
            mountainRepo = FakeMountainRepository(),
            reviewRepo = FakeReviewRepository()
        )

        // Rinjani has schedule price 220000.0 in FakeMountainRepository
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", province = "NTB")
        val state = viewModel.uiState.value

        assertEquals(220000.0, state.getPriceForMountain(rinjani), 0.001)
    }

    @Test
    fun exploreViewModel_mountainPrice_fallbackWhenNoSchedule() {
        val viewModel = createViewModel(
            mountainRepo = FakeMountainRepository(),
            reviewRepo = FakeReviewRepository()
        )

        // Gede has no schedule in FakeMountainRepository, should fallback to getMountainPrice(gede)
        val gede = Mountain(id = "gede", name = "Gunung Gede", province = "Jawa Barat")
        val state = viewModel.uiState.value

        val expectedFallback = getMountainPrice(gede).toDouble()
        assertEquals(expectedFallback, state.getPriceForMountain(gede), 0.001)
    }
}
