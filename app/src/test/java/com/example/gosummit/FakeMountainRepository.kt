package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeMountainRepository : MountainRepository() {

    override fun getRecommendedMountains(): Flow<Resource<List<Mountain>>> = flow {
        emit(Resource.Success(getSampleMountains().filter { it.isRecommended }))
    }

    override fun getPopularMountains(): Flow<Resource<List<Mountain>>> = flow {
        emit(Resource.Success(getSampleMountains().filter { it.isPopular }))
    }

    override fun getMountains(
        searchQuery: String,
        provinceFilter: String,
        difficultyFilter: String
    ): Flow<Resource<List<Mountain>>> = flow {
        var list = getSampleMountains()
        if (searchQuery.isNotEmpty()) {
            list = list.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
        if (provinceFilter != "Semua") {
            list = list.filter { it.province.equals(provinceFilter, ignoreCase = true) }
        }
        if (difficultyFilter != "Semua") {
            list = list.filter { it.difficulty.equals(difficultyFilter, ignoreCase = true) }
        }
        emit(Resource.Success(list))
    }

    override fun getMountainById(mountainId: String): Flow<Resource<Mountain>> = flow {
        val match = getSampleMountains().find { it.id == mountainId }
        if (match != null) {
            emit(Resource.Success(match))
        } else {
            emit(Resource.Error("Mountain not found"))
        }
    }

    override fun getSchedulesForMountain(mountainId: String): Flow<Resource<List<Schedule>>> = flow {
        emit(Resource.Success(listOf(
            Schedule(id = "sched_1", mountainId = mountainId, startDate = "15 Mei 2026", price = 250000.0, capacity = 50)
        )))
    }

    override fun getAllSchedules(): Flow<Resource<List<Schedule>>> = flow {
        emit(Resource.Success(listOf(
            Schedule(id = "sched_rinjani", mountainId = "rinjani", startDate = "15 Mei 2026", price = 220000.0, capacity = 50),
            Schedule(id = "sched_semeru", mountainId = "semeru", startDate = "15 Mei 2026", price = 180000.0, capacity = 40)
        )))
    }

    private fun getSampleMountains(): List<Mountain> {
        return listOf(
            Mountain(id = "rinjani", name = "Gunung Rinjani", province = "Nusa Tenggara Barat", difficulty = "Sangat Sulit", isRecommended = true, isPopular = true),
            Mountain(id = "semeru", name = "Gunung Semeru", province = "Jawa Timur", difficulty = "Sangat Sulit", isRecommended = true, isPopular = true),
            Mountain(id = "gede", name = "Gunung Gede", province = "Jawa Barat", difficulty = "Sedang", isRecommended = false, isPopular = true)
        )
    }
}
