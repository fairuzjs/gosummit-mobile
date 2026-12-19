package com.example.gosummit.feature.mountain_detail.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class MountainDetailUiState(
    val mountainResult: Resource<Mountain> = Resource.Loading,
    val schedulesResult: Resource<List<Schedule>> = Resource.Loading,
    val selectedSchedule: Schedule? = null,
    val reviews: List<CommunityReview> = emptyList(),
    val totalReviews: Int = 0,
    val averageRating: Double = 0.0,
    val satisfactionPercent: Int = 100
)

class MountainDetailViewModel(
    private val mountainRepository: MountainRepository? = null,
    private val reviewRepository: ReviewRepository? = null
) : ViewModel() {

    private val repository by lazy { mountainRepository ?: MountainRepository() }
    private val reviewRepo by lazy { reviewRepository ?: ReviewRepository() }

    private val _uiState = MutableStateFlow(MountainDetailUiState())
    val uiState: StateFlow<MountainDetailUiState> = _uiState.asStateFlow()

    fun loadMountainDetail(mountainId: String) {
        viewModelScope.launch {
            repository.getMountainById(mountainId).collect { resource ->
                _uiState.value = _uiState.value.copy(mountainResult = resource)
            }
        }

        viewModelScope.launch {
            repository.getSchedulesForMountain(mountainId).collect { resource ->
                _uiState.value = _uiState.value.copy(schedulesResult = resource)
            }
        }

        viewModelScope.launch {
            reviewRepo.getReviewsForMountain(mountainId).collect { resource ->
                if (resource is Resource.Success) {
                    val reviewsList = resource.data
                    val count = reviewsList.size
                    val avg = if (count > 0) reviewsList.map { it.rating }.average() else 0.0
                    val satisfaction = if (count > 0) (reviewsList.count { it.rating >= 4 } * 100 / count) else 100
                    _uiState.value = _uiState.value.copy(
                        reviews = reviewsList,
                        totalReviews = count,
                        averageRating = avg,
                        satisfactionPercent = satisfaction
                    )
                }
            }
        }
    }

    fun selectSchedule(schedule: Schedule) {
        _uiState.value = _uiState.value.copy(selectedSchedule = schedule)
    }
}
