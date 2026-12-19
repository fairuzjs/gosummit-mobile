package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.Mountain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class MountainFormState(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val location: String = "",
    val province: String = "Jawa Timur",
    val locationUrl: String = "",
    val elevationMeters: String = "3000",
    val difficulty: String = "Sedang",
    val description: String = "",
    val images: List<String> = emptyList(),
    val requirements: List<String> = listOf(
        "Surat Keterangan Sehat dari Dokter (wajib)",
        "Kartu Identitas Diri (KTP/SIM/Paspor)",
        "Peralatan standar pendakian lengkap"
    ),
    val safetyInformation: String = "",
    val status: String = "active",
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoadingData: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingImage: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavedSuccess: Boolean = false
)

class AdminMountainFormViewModel(
    private val adminRepository: AdminRepository = AdminRepository(),
    private val notificationRepository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _formState = MutableStateFlow(MountainFormState())
    val formState: StateFlow<MountainFormState> = _formState.asStateFlow()

    fun initForm(mountainId: String?) {
        if (!mountainId.isNullOrBlank()) {
            _formState.update { it.copy(id = mountainId, isEditMode = true, isLoadingData = true) }
            viewModelScope.launch {
                adminRepository.getMountainById(mountainId).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _formState.update { it.copy(isLoadingData = true) }
                        is Resource.Success -> {
                            val m = resource.data
                            _formState.update {
                                it.copy(
                                    id = m.id,
                                    name = m.name,
                                    slug = m.slug,
                                    location = m.location,
                                    province = m.province.ifBlank { "Jawa Timur" },
                                    locationUrl = m.locationUrl,
                                    elevationMeters = m.elevationMeters.toString(),
                                    difficulty = m.difficulty.ifBlank { "Sedang" },
                                    description = m.description,
                                    images = m.images,
                                    requirements = if (m.requirements.isNotEmpty()) m.requirements else it.requirements,
                                    safetyInformation = m.safetyInformation,
                                    status = m.status,
                                    isRecommended = m.isRecommended,
                                    isPopular = m.isPopular,
                                    isEditMode = true,
                                    isLoadingData = false
                                )
                            }
                        }
                        is Resource.Error -> {
                            _formState.update {
                                it.copy(isLoadingData = false, errorMessage = resource.message)
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _formState.update { state ->
            val autoSlug = if (!state.isEditMode) {
                value.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
            } else state.slug
            state.copy(name = value, slug = autoSlug)
        }
    }

    fun onSlugChange(value: String) = _formState.update { it.copy(slug = value) }
    fun onLocationChange(value: String) = _formState.update { it.copy(location = value) }
    fun onLocationUrlChange(value: String) = _formState.update { it.copy(locationUrl = value) }
    fun onProvinceChange(value: String) = _formState.update { it.copy(province = value) }
    fun onElevationChange(value: String) = _formState.update { it.copy(elevationMeters = value.filter { c -> c.isDigit() }) }
    fun onDifficultyChange(value: String) = _formState.update { it.copy(difficulty = value) }
    fun onDescriptionChange(value: String) = _formState.update { it.copy(description = value) }
    fun onSafetyInfoChange(value: String) = _formState.update { it.copy(safetyInformation = value) }
    fun onStatusChange(active: Boolean) = _formState.update { it.copy(status = if (active) "active" else "inactive") }
    fun onRecommendedChange(value: Boolean) = _formState.update { it.copy(isRecommended = value) }
    fun onPopularChange(value: Boolean) = _formState.update { it.copy(isPopular = value) }

    fun addRequirement(req: String) {
        if (req.isNotBlank()) {
            _formState.update { it.copy(requirements = it.requirements + req.trim()) }
        }
    }

    fun removeRequirement(index: Int) {
        _formState.update { state ->
            val updated = state.requirements.toMutableList().apply {
                if (index in indices) removeAt(index)
            }
            state.copy(requirements = updated)
        }
    }

    fun uploadImage(bytes: ByteArray) {
        viewModelScope.launch {
            adminRepository.uploadMountainImage(bytes).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _formState.update { it.copy(isUploadingImage = true) }
                    is Resource.Success -> {
                        _formState.update {
                            it.copy(
                                isUploadingImage = false,
                                images = it.images + resource.data,
                                successMessage = "Foto gunung berhasil diunggah ke Cloudinary."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _formState.update {
                            it.copy(
                                isUploadingImage = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun addImageUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isNotBlank() && (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true))) {
            _formState.update {
                it.copy(
                    images = it.images + trimmed,
                    successMessage = "Foto dari link berhasil ditambahkan."
                )
            }
        } else {
            _formState.update {
                it.copy(errorMessage = "Link gambar harus diawali dengan http:// atau https://")
            }
        }
    }

    fun removeImage(url: String) {
        _formState.update { it.copy(images = it.images.filter { img -> img != url }) }
    }

    fun setCoverImage(url: String) {
        _formState.update { state ->
            if (state.images.firstOrNull() == url) return@update state
            val filtered = state.images.filter { img -> img != url }
            state.copy(
                images = listOf(url) + filtered,
                successMessage = "Foto utama (cover) berhasil diperbarui."
            )
        }
    }

    fun saveMountain() {
        val state = _formState.value
        val trimmedName = state.name.trim()
        val trimmedLocation = state.location.trim()

        if (trimmedName.isBlank()) {
            _formState.update { it.copy(errorMessage = "Nama gunung wajib diisi.") }
            return
        }
        if (trimmedLocation.isBlank()) {
            _formState.update { it.copy(errorMessage = "Lokasi gunung wajib diisi.") }
            return
        }

        val elevation = state.elevationMeters.toIntOrNull() ?: 0
        if (elevation <= 0) {
            _formState.update { it.copy(errorMessage = "Ketinggian (mdpl) harus lebih besar dari 0.") }
            return
        }

        val mountain = Mountain(
            id = state.id,
            name = trimmedName,
            slug = state.slug.ifBlank { trimmedName.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-') },
            location = trimmedLocation,
            province = state.province,
            locationUrl = state.locationUrl.trim(),
            description = state.description.trim(),
            elevationMeters = elevation,
            difficulty = state.difficulty,
            images = state.images,
            requirements = state.requirements,
            safetyInformation = state.safetyInformation.trim(),
            status = state.status,
            isRecommended = state.isRecommended,
            isPopular = state.isPopular
        )

        viewModelScope.launch {
            adminRepository.saveMountain(mountain).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _formState.update { it.copy(isSaving = true) }
                    is Resource.Success -> {
                        _formState.update {
                            it.copy(
                                isSaving = false,
                                isSavedSuccess = true,
                                successMessage = if (state.isEditMode) "Data gunung berhasil diperbarui." else "Gunung baru berhasil ditambahkan."
                            )
                        }
                        if (!state.isEditMode && NotificationRepository.cachedSettings.autoNotifyNewMountain) {
                            launch {
                                val cleanName = if (mountain.name.startsWith("Gunung", ignoreCase = true)) mountain.name else "Gunung ${mountain.name}"
                                val notif = AppNotification(
                                    title = "Destinasi Gunung Baru!",
                                    message = "Jalur pendakian $cleanName (${mountain.location}) kini telah resmi dibuka di GoSummit.",
                                    type = "mountain",
                                    targetType = "all",
                                    referenceId = mountain.id
                                )
                                notificationRepository.sendNotification(notif).collect { }
                            }
                        }
                    }
                    is Resource.Error -> {
                        _formState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun clearFeedback() {
        _formState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
