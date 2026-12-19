package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.CommunityReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeReviewRepository(
    private val reviews: List<CommunityReview> = emptyList()
) : ReviewRepository() {

    override fun getAllReviews(): Flow<Resource<List<CommunityReview>>> = flow {
        emit(Resource.Success(reviews))
    }
}

