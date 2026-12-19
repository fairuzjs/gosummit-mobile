package com.example.gosummit.feature.profile.viewmodel

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.UserProfile
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SocialUrlValidator {
    /**
     * Validates Instagram profile URL.
     * Empty URL is considered VALID (used to clear/remove the link).
     * Accepts:
     * - https://instagram.com/username
     * - https://www.instagram.com/username
     * - http://instagram.com/username
     * - instagram.com/username
     * - www.instagram.com/username
     */
    fun isValidInstagramUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return true
        val regex = Regex("^(https?://)?(www\\.)?instagram\\.com/[a-zA-Z0-9_.]+(/.*)?$", RegexOption.IGNORE_CASE)
        return regex.matches(trimmed)
    }

    /**
     * Validates TikTok profile URL.
     * Empty URL is considered VALID (used to clear/remove the link).
     * Accepts:
     * - https://tiktok.com/@username
     * - https://www.tiktok.com/@username
     * - http://tiktok.com/@username
     * - tiktok.com/@username
     * - www.tiktok.com/@username
     * - Also accepts without '@': https://tiktok.com/username
     */
    fun isValidTikTokUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return true
        val regex = Regex("^(https?://)?(www\\.)?tiktok\\.com/@?[a-zA-Z0-9_.]+(/.*)?$", RegexOption.IGNORE_CASE)
        return regex.matches(trimmed)
    }

    /**
     * Normalizes social URL by ensuring https:// prefix
     */
    fun normalizeUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        return if (!trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }
}

/**
 * Model representing hiking metrics derived from confirmed and completed bookings.
 * Highest peak record strictly considers completed ("sudah didaki") bookings only.
 */
@Immutable
data class HikingStats(
    val totalHikes: Int = 0,
    val totalTickets: Int = 0,
    val totalMountains: Int = 0,
    val highestElevationMeters: Int = 0,
    val highestMountainName: String = "",
    val completedHikesCount: Int = 0,
    val primaryProvinceBadge: String = ""
)

/**
 * Single chronological entry inside the user's Climbing Timeline modal.
 */
@Immutable
data class ClimbingTimelineItem(
    val bookingId: String,
    val mountainId: String,
    val mountainName: String,
    val location: String = "",
    val province: String = "",
    val elevationMeters: Int = 0,
    val climbingDate: String = "",
    val displayDate: String = "",
    val status: String = "completed",
    val ticketQuantity: Int = 1,
    val sortTimestamp: Long = 0L,
    val isHighestCompleted: Boolean = false
)

internal fun formatElevationMetersLabel(elevationMeters: Int): String {
    if (elevationMeters <= 0) return ""
    return "${Formatters.formatIntegerId(elevationMeters)} mdpl"
}

private data class KnownMountainFallback(
    val key: String,
    val elevationMeters: Int,
    val location: String,
    val province: String
)

private val KNOWN_MOUNTAIN_FALLBACKS = listOf(
    KnownMountainFallback("kerinci", 3805, "Kerinci, Jambi", "Jambi"),
    KnownMountainFallback("rinjani", 3726, "Lombok, Nusa Tenggara Barat", "Nusa Tenggara Barat"),
    KnownMountainFallback("semeru", 3676, "Lumajang, Jawa Timur", "Jawa Timur"),
    KnownMountainFallback("slamet", 3428, "Purbalingga, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("sumbing", 3371, "Wonosobo, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("raung", 3344, "Banyuwangi, Jawa Timur", "Jawa Timur"),
    KnownMountainFallback("arjuno", 3339, "Pasuruan, Jawa Timur", "Jawa Timur"),
    KnownMountainFallback("lawu", 3265, "Karanganyar, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("welirang", 3156, "Mojokerto, Jawa Timur", "Jawa Timur"),
    KnownMountainFallback("sindoro", 3153, "Temanggung, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("merbabu", 3145, "Boyolali, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("agung", 3142, "Karangasem, Bali", "Bali"),
    KnownMountainFallback("ciremai", 3078, "Kuningan, Jawa Barat", "Jawa Barat"),
    KnownMountainFallback("pangrango", 3019, "Bogor, Jawa Barat", "Jawa Barat"),
    KnownMountainFallback("gede", 2958, "Cianjur, Jawa Barat", "Jawa Barat"),
    KnownMountainFallback("merapi", 2930, "Sleman, DI Yogyakarta", "DI Yogyakarta"),
    KnownMountainFallback("tambora", 2850, "Dompu, Nusa Tenggara Barat", "Nusa Tenggara Barat"),
    KnownMountainFallback("cikuray", 2821, "Garut, Jawa Barat", "Jawa Barat"),
    KnownMountainFallback("papandayan", 2665, "Garut, Jawa Barat", "Jawa Barat"),
    KnownMountainFallback("prau", 2565, "Wonosobo, Jawa Tengah", "Jawa Tengah"),
    KnownMountainFallback("ijen", 2386, "Banyuwangi, Jawa Timur", "Jawa Timur"),
    KnownMountainFallback("batur", 1717, "Bangli, Bali", "Bali"),
    KnownMountainFallback("kelimutu", 1639, "Ende, Nusa Tenggara Timur", "Nusa Tenggara Timur")
)

private val INDONESIAN_MONTH_MAP = mapOf(
    "jan" to 1, "januari" to 1, "january" to 1,
    "feb" to 2, "februari" to 2, "february" to 2,
    "mar" to 3, "maret" to 3, "march" to 3,
    "apr" to 4, "april" to 4,
    "mei" to 5, "may" to 5,
    "jun" to 6, "juni" to 6, "june" to 6,
    "jul" to 7, "juli" to 7, "july" to 7,
    "agu" to 8, "ags" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
    "sep" to 9, "sept" to 9, "september" to 9,
    "okt" to 10, "oktober" to 10, "oct" to 10, "october" to 10,
    "nov" to 11, "november" to 11,
    "des" to 12, "desember" to 12, "dec" to 12, "december" to 12
)

private fun parseClimbingDateEpochMillis(rawDate: String): Long? {
    val clean = rawDate.trim()
    if (clean.isBlank()) return null

    // 1. ISO YYYY-MM-DD
    if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(clean)) {
        runCatching {
            return LocalDate.parse(clean)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }

    // 2. DD/MM/YYYY or DD-MM-YYYY
    Regex("^(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})$").matchEntire(clean)?.let { match ->
        val day = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val year = match.groupValues[3].toIntOrNull() ?: return null
        runCatching {
            return LocalDate.of(year, month, day)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }

    // 3. "14 Nov 2026" / "15 Mei 2026" / "14 November 2026"
    Regex("^(\\d{1,2})\\s+([A-Za-z]+)\\s+(\\d{4})$").matchEntire(clean)?.let { match ->
        val day = match.groupValues[1].toIntOrNull() ?: return null
        val monthName = match.groupValues[2].lowercase(Locale.ROOT)
        val year = match.groupValues[3].toIntOrNull() ?: return null
        val month = INDONESIAN_MONTH_MAP[monthName] ?: return null
        runCatching {
            return LocalDate.of(year, month, day)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }

    return null
}

private fun formatTimelineDisplayDate(rawDate: String, fallbackEpochMs: Long): String {
    val clean = rawDate.trim()
    val parsedEpoch = parseClimbingDateEpochMillis(clean)
    if (parsedEpoch != null) {
        return runCatching {
            val localDate = Instant.ofEpochMilli(parsedEpoch)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            localDate.format(Formatters.displayDateFormatter)
        }.getOrDefault(clean)
    }
    if (clean.isNotBlank()) return clean
    if (fallbackEpochMs > 0L) {
        return runCatching {
            val localDate = Instant.ofEpochMilli(fallbackEpochMs)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            localDate.format(Formatters.displayDateFormatter)
        }.getOrDefault("Tanggal tercatat")
    }
    return "Tanggal tercatat"
}

@Immutable
data class ProfileUiState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val isUploadingBanner: Boolean = false,
    val showLogoutConfirmation: Boolean = false,
    // Hiking Statistics & Timeline
    val hikingStats: HikingStats = HikingStats(),
    val climbingTimeline: List<ClimbingTimelineItem> = emptyList(),
    val showTimelineDialog: Boolean = false,
    val isLoadingStats: Boolean = false,
    // Edit form fields
    val editFullName: String = "",
    val editPhoneNumber: String = "",
    val editBio: String = "",
    val editInstagramUrl: String = "",
    val editTiktokUrl: String = "",
    val selectedPhotoUri: Uri? = null,
    val selectedPhotoBytes: ByteArray? = null,
    val selectedBannerUri: Uri? = null,
    val selectedBannerBytes: ByteArray? = null,
    val removeCustomBanner: Boolean = false,
    // Validation errors
    val fullNameError: String? = null,
    val phoneNumberError: String? = null,
    val bioError: String? = null,
    val instagramUrlError: String? = null,
    val tiktokUrlError: String? = null,
    // Saved Roster management
    val showRosterSheet: Boolean = false,
    val rosterHikers: List<HikerMember> = emptyList(),
    val isSavingRoster: Boolean = false,
    // Account Security & Password Management
    val showSecurityDialog: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val isCurrentPasswordVisible: Boolean = false,
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val currentPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val isChangingPassword: Boolean = false,
    val isSendingResetEmail: Boolean = false,
    val showForgotPasswordSentDialog: Boolean = false,
    val forgotPasswordSentEmail: String? = null,
    // Feedback
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProfileUiState

        if (userProfile != other.userProfile) return false
        if (isLoading != other.isLoading) return false
        if (isEditing != other.isEditing) return false
        if (isSaving != other.isSaving) return false
        if (isUploadingPhoto != other.isUploadingPhoto) return false
        if (isUploadingBanner != other.isUploadingBanner) return false
        if (showLogoutConfirmation != other.showLogoutConfirmation) return false
        if (hikingStats != other.hikingStats) return false
        if (climbingTimeline != other.climbingTimeline) return false
        if (showTimelineDialog != other.showTimelineDialog) return false
        if (isLoadingStats != other.isLoadingStats) return false
        if (editFullName != other.editFullName) return false
        if (editPhoneNumber != other.editPhoneNumber) return false
        if (editBio != other.editBio) return false
        if (editInstagramUrl != other.editInstagramUrl) return false
        if (editTiktokUrl != other.editTiktokUrl) return false
        if (selectedPhotoUri != other.selectedPhotoUri) return false
        if (selectedPhotoBytes != null) {
            if (other.selectedPhotoBytes == null) return false
            if (!selectedPhotoBytes.contentEquals(other.selectedPhotoBytes)) return false
        } else if (other.selectedPhotoBytes != null) return false
        if (selectedBannerUri != other.selectedBannerUri) return false
        if (selectedBannerBytes != null) {
            if (other.selectedBannerBytes == null) return false
            if (!selectedBannerBytes.contentEquals(other.selectedBannerBytes)) return false
        } else if (other.selectedBannerBytes != null) return false
        if (removeCustomBanner != other.removeCustomBanner) return false
        if (fullNameError != other.fullNameError) return false
        if (phoneNumberError != other.phoneNumberError) return false
        if (bioError != other.bioError) return false
        if (instagramUrlError != other.instagramUrlError) return false
        if (tiktokUrlError != other.tiktokUrlError) return false
        if (showRosterSheet != other.showRosterSheet) return false
        if (rosterHikers != other.rosterHikers) return false
        if (isSavingRoster != other.isSavingRoster) return false
        if (showSecurityDialog != other.showSecurityDialog) return false
        if (currentPassword != other.currentPassword) return false
        if (newPassword != other.newPassword) return false
        if (confirmNewPassword != other.confirmNewPassword) return false
        if (isCurrentPasswordVisible != other.isCurrentPasswordVisible) return false
        if (isNewPasswordVisible != other.isNewPasswordVisible) return false
        if (isConfirmPasswordVisible != other.isConfirmPasswordVisible) return false
        if (currentPasswordError != other.currentPasswordError) return false
        if (newPasswordError != other.newPasswordError) return false
        if (confirmPasswordError != other.confirmPasswordError) return false
        if (isChangingPassword != other.isChangingPassword) return false
        if (isSendingResetEmail != other.isSendingResetEmail) return false
        if (showForgotPasswordSentDialog != other.showForgotPasswordSentDialog) return false
        if (forgotPasswordSentEmail != other.forgotPasswordSentEmail) return false

        if (successMessage != other.successMessage) return false
        if (errorMessage != other.errorMessage) return false

        return true
    }

    override fun hashCode(): Int {
        var result = userProfile?.hashCode() ?: 0
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + isEditing.hashCode()
        result = 31 * result + isSaving.hashCode()
        result = 31 * result + isUploadingPhoto.hashCode()
        result = 31 * result + isUploadingBanner.hashCode()
        result = 31 * result + showLogoutConfirmation.hashCode()
        result = 31 * result + hikingStats.hashCode()
        result = 31 * result + climbingTimeline.hashCode()
        result = 31 * result + showTimelineDialog.hashCode()
        result = 31 * result + isLoadingStats.hashCode()
        result = 31 * result + editFullName.hashCode()
        result = 31 * result + editPhoneNumber.hashCode()
        result = 31 * result + editBio.hashCode()
        result = 31 * result + editInstagramUrl.hashCode()
        result = 31 * result + editTiktokUrl.hashCode()
        result = 31 * result + (selectedPhotoUri?.hashCode() ?: 0)
        result = 31 * result + (selectedPhotoBytes?.contentHashCode() ?: 0)
        result = 31 * result + (selectedBannerUri?.hashCode() ?: 0)
        result = 31 * result + (selectedBannerBytes?.contentHashCode() ?: 0)
        result = 31 * result + removeCustomBanner.hashCode()
        result = 31 * result + (fullNameError?.hashCode() ?: 0)
        result = 31 * result + (phoneNumberError?.hashCode() ?: 0)
        result = 31 * result + (bioError?.hashCode() ?: 0)
        result = 31 * result + (instagramUrlError?.hashCode() ?: 0)
        result = 31 * result + (tiktokUrlError?.hashCode() ?: 0)
        result = 31 * result + showRosterSheet.hashCode()
        result = 31 * result + rosterHikers.hashCode()
        result = 31 * result + isSavingRoster.hashCode()
        result = 31 * result + showSecurityDialog.hashCode()
        result = 31 * result + currentPassword.hashCode()
        result = 31 * result + newPassword.hashCode()
        result = 31 * result + confirmNewPassword.hashCode()
        result = 31 * result + isCurrentPasswordVisible.hashCode()
        result = 31 * result + isNewPasswordVisible.hashCode()
        result = 31 * result + isConfirmPasswordVisible.hashCode()
        result = 31 * result + (currentPasswordError?.hashCode() ?: 0)
        result = 31 * result + (newPasswordError?.hashCode() ?: 0)
        result = 31 * result + (confirmPasswordError?.hashCode() ?: 0)
        result = 31 * result + isChangingPassword.hashCode()
        result = 31 * result + isSendingResetEmail.hashCode()
        result = 31 * result + showForgotPasswordSentDialog.hashCode()
        result = 31 * result + (forgotPasswordSentEmail?.hashCode() ?: 0)

        result = 31 * result + (successMessage?.hashCode() ?: 0)
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        return result
    }
}

class ProfileViewModel(
    private val authRepository: AuthRepository? = null,
    private val bookingRepository: BookingRepository? = null,
    private val mountainRepository: MountainRepository? = null
) : ViewModel() {

    private val repository by lazy { authRepository ?: AuthRepository() }
    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }
    private val mountainRepo by lazy { mountainRepository ?: MountainRepository() }

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var latestBookings: List<Booking> = emptyList()
    private var latestMountains: List<Mountain> = emptyList()
    private var profileJob: Job? = null
    private var statsJob: Job? = null
    private var mountainsJob: Job? = null
    private var recomputeJob: Job? = null
    private var loadedUid: String? = null
    private var statsUid: String? = null

    init {
        latestMountains = runCatching { mountainRepo.getStaticMountainsFallback() }.getOrDefault(emptyList())
        loadMountainsCatalog()
        loadProfile()
    }

    private fun loadMountainsCatalog() {
        mountainsJob?.cancel()
        mountainsJob = viewModelScope.launch {
            mountainRepo.getMountains().collect { resource ->
                if (resource is Resource.Success && resource.data.isNotEmpty()) {
                    latestMountains = resource.data
                    if (latestBookings.isNotEmpty()) {
                        recomputeStatsAndTimeline()
                    }
                }
            }
        }
    }

    fun loadProfile(targetUid: String? = null, forceRefresh: Boolean = false) {
        val uid = targetUid ?: repository.currentUid ?: ""
        if (!forceRefresh && loadedUid == uid && (profileJob?.isActive == true || _uiState.value.userProfile != null)) {
            return
        }
        val uidChanged = loadedUid != null && loadedUid != uid
        loadedUid = uid
        if (uidChanged) {
            statsJob?.cancel()
            statsUid = null
            latestBookings = emptyList()
            _uiState.value = _uiState.value.copy(
                userProfile = null,
                hikingStats = HikingStats(),
                climbingTimeline = emptyList(),
                isLoadingStats = false
            )
        }
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            if (_uiState.value.userProfile == null || forceRefresh) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }
            repository.getUserProfile(uid).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        if (_uiState.value.userProfile == null) {
                            _uiState.value = _uiState.value.copy(isLoading = true)
                        }
                    }
                    is Resource.Success -> {
                        val profile = resource.data
                        _uiState.value = _uiState.value.copy(
                            userProfile = profile,
                            isLoading = false,
                            editFullName = profile.fullName,
                            editPhoneNumber = profile.phoneNumber,
                            editBio = profile.bio,
                            editInstagramUrl = profile.instagramUrl,
                            editTiktokUrl = profile.tiktokUrl
                        )
                        // Trigger statistics loading with confirmed profile uid only if not already observing
                        val effectiveUid = if (profile.uid.isNotBlank()) profile.uid else (repository.currentUid ?: uid)
                        loadHikingStats(effectiveUid)
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = resource.message
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                }
            }
        }
        if (uid.isBlank()) {
            loadHikingStats("")
        } else if (statsUid != uid) {
            loadHikingStats(uid)
        }
    }

    fun loadHikingStats(userId: String, forceRefresh: Boolean = false) {
        if (userId.isBlank()) {
            statsUid = null
            latestBookings = emptyList()
            _uiState.value = _uiState.value.copy(
                hikingStats = HikingStats(),
                climbingTimeline = emptyList(),
                isLoadingStats = false
            )
            return
        }
        if (!forceRefresh && statsUid == userId && statsJob?.isActive == true) {
            return
        }
        statsUid = userId
        statsJob?.cancel()
        statsJob = viewModelScope.launch {
            if (latestBookings.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoadingStats = true)
            }
            bookingRepo.getUserBookings(userId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        if (latestBookings.isEmpty()) {
                            _uiState.value = _uiState.value.copy(isLoadingStats = true)
                        }
                    }
                    is Resource.Success -> {
                        latestBookings = resource.data
                        recomputeStatsAndTimeline()
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(isLoadingStats = false)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(isLoadingStats = false)
                    }
                }
            }
        }
    }

    private fun resolveMountainDetails(
        booking: Booking,
        mountains: List<Mountain>
    ): Triple<Int, String, String> {
        val normBookingName = booking.mountainName
            .lowercase(Locale.ROOT)
            .removePrefix("gunung ")
            .trim()

        val matchedMountain = mountains.firstOrNull { m ->
            booking.mountainId.isNotBlank() && m.id.equals(booking.mountainId, ignoreCase = true)
        } ?: mountains.firstOrNull { m ->
            val normMName = m.name.lowercase(Locale.ROOT).removePrefix("gunung ").trim()
            normMName.isNotBlank() && (
                normMName == normBookingName ||
                m.name.equals(booking.mountainName, ignoreCase = true) ||
                (normBookingName.isNotBlank() && (normMName.contains(normBookingName) || normBookingName.contains(normMName)))
            )
        }

        val knownFallback = KNOWN_MOUNTAIN_FALLBACKS.firstOrNull { fb ->
            booking.mountainId.equals(fb.key, ignoreCase = true) ||
            booking.mountainId.contains(fb.key, ignoreCase = true) ||
            normBookingName == fb.key ||
            normBookingName.contains(fb.key)
        }

        val elevation = when {
            matchedMountain != null && matchedMountain.elevationMeters > 0 -> matchedMountain.elevationMeters
            knownFallback != null -> knownFallback.elevationMeters
            else -> 0
        }
        val location = matchedMountain?.location?.takeIf { it.isNotBlank() }
            ?: knownFallback?.location.orEmpty()
        val province = matchedMountain?.province?.takeIf { it.isNotBlank() }
            ?: knownFallback?.province.orEmpty()

        return Triple(elevation, location, province)
    }

    private fun abbreviateProvinceBadge(province: String): String {
        return when (province.trim().lowercase(Locale.ROOT)) {
            "" -> ""
            "jawa tengah" -> "Jateng"
            "jawa timur" -> "Jatim"
            "jawa barat" -> "Jabar"
            "di yogyakarta", "yogyakarta" -> "DIY"
            "nusa tenggara barat" -> "NTB"
            "nusa tenggara timur" -> "NTT"
            "sumatera barat" -> "Sumbar"
            "sumatera utara" -> "Sumut"
            "sumatera selatan" -> "Sumsel"
            "kalimantan timur" -> "Kaltim"
            "kalimantan barat" -> "Kalbar"
            "sulawesi selatan" -> "Sulsel"
            else -> province.trim().take(8)
        }
    }

    private fun recomputeStatsAndTimeline() {
        val bookings = latestBookings
        val mountains = latestMountains
        recomputeJob?.cancel()
        recomputeJob = viewModelScope.launch {
            val computed = withContext(AppDispatchers.default) {
                // Confirmed or completed bookings represent overall valid hikes and tickets
                val validBookings = bookings.filter {
                    it.bookingStatus.equals("confirmed", ignoreCase = true) ||
                    it.bookingStatus.equals("completed", ignoreCase = true) ||
                    it.bookingStatus.equals("active", ignoreCase = true)
                }
                val totalHikes = validBookings.size
                val totalTickets = validBookings.sumOf { it.ticketQuantity }
                val totalMountains = validBookings
                    .map { it.mountainId.ifBlank { it.mountainName } }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .size
                val distinctProvinces = validBookings
                    .map { resolveMountainDetails(it, mountains).third.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                val primaryProvinceBadge = when {
                    distinctProvinces.isEmpty() -> ""
                    distinctProvinces.size == 1 -> abbreviateProvinceBadge(distinctProvinces.first())
                    else -> "${distinctProvinces.size} Prov"
                }

                // Strictly completed ("sudah didaki") bookings determine highest climbed peak
                val completedRaw = bookings.filter {
                    it.bookingStatus.equals("completed", ignoreCase = true)
                }
                val upcomingConfirmedRaw = bookings.filter {
                    it.bookingStatus.equals("confirmed", ignoreCase = true) ||
                    it.bookingStatus.equals("active", ignoreCase = true)
                }

                val completedItems = completedRaw.map { booking ->
                    val (elevation, location, province) = resolveMountainDetails(booking, mountains)
                    val fallbackEpoch = when {
                        booking.completedAt > 0L -> booking.completedAt
                        booking.updatedAt > 0L -> booking.updatedAt
                        else -> booking.createdAt
                    }
                    val sortEpoch = parseClimbingDateEpochMillis(booking.climbingDate) ?: fallbackEpoch
                    val displayDate = formatTimelineDisplayDate(booking.climbingDate, fallbackEpoch)
                    val displayMountainName = booking.mountainName.ifBlank {
                        booking.mountainId.replaceFirstChar { it.uppercase() }.ifBlank { "Gunung" }
                    }
                    ClimbingTimelineItem(
                        bookingId = booking.id,
                        mountainId = booking.mountainId,
                        mountainName = displayMountainName,
                        location = location,
                        province = province,
                        elevationMeters = elevation,
                        climbingDate = booking.climbingDate,
                        displayDate = displayDate,
                        status = "completed",
                        ticketQuantity = booking.ticketQuantity,
                        sortTimestamp = sortEpoch,
                        isHighestCompleted = false
                    )
                }.sortedByDescending { it.sortTimestamp }

                val highestCompletedItem = completedItems
                    .filter { it.elevationMeters > 0 }
                    .maxByOrNull { it.elevationMeters }

                val highestElevationMeters = highestCompletedItem?.elevationMeters ?: 0
                val highestMountainName = highestCompletedItem?.mountainName.orEmpty()

                val taggedCompletedItems = completedItems.map { item ->
                    if (highestElevationMeters > 0 && item.elevationMeters == highestElevationMeters) {
                        item.copy(isHighestCompleted = true)
                    } else {
                        item
                    }
                }

                val upcomingItems = upcomingConfirmedRaw.map { booking ->
                    val (elevation, location, province) = resolveMountainDetails(booking, mountains)
                    val fallbackEpoch = booking.createdAt
                    val sortEpoch = parseClimbingDateEpochMillis(booking.climbingDate) ?: fallbackEpoch
                    val displayDate = formatTimelineDisplayDate(booking.climbingDate, fallbackEpoch)
                    val displayMountainName = booking.mountainName.ifBlank {
                        booking.mountainId.replaceFirstChar { it.uppercase() }.ifBlank { "Gunung" }
                    }
                    ClimbingTimelineItem(
                        bookingId = booking.id,
                        mountainId = booking.mountainId,
                        mountainName = displayMountainName,
                        location = location,
                        province = province,
                        elevationMeters = elevation,
                        climbingDate = booking.climbingDate,
                        displayDate = displayDate,
                        status = "confirmed",
                        ticketQuantity = booking.ticketQuantity,
                        sortTimestamp = sortEpoch,
                        isHighestCompleted = false
                    )
                }.sortedByDescending { it.sortTimestamp }

                Pair(
                    HikingStats(
                        totalHikes = totalHikes,
                        totalTickets = totalTickets,
                        totalMountains = totalMountains,
                        highestElevationMeters = highestElevationMeters,
                        highestMountainName = highestMountainName,
                        completedHikesCount = completedItems.size,
                        primaryProvinceBadge = primaryProvinceBadge
                    ),
                    taggedCompletedItems + upcomingItems
                )
            }

            _uiState.value = _uiState.value.copy(
                hikingStats = computed.first,
                climbingTimeline = computed.second,
                isLoadingStats = false
            )
        }
    }

    fun openClimbingTimeline() {
        _uiState.value = _uiState.value.copy(showTimelineDialog = true)
    }

    fun closeClimbingTimeline() {
        _uiState.value = _uiState.value.copy(showTimelineDialog = false)
    }

    fun startEditing() {
        val current = _uiState.value.userProfile
        _uiState.value = _uiState.value.copy(
            isEditing = true,
            editFullName = current?.fullName ?: "",
            editPhoneNumber = current?.phoneNumber ?: "",
            editBio = current?.bio ?: "",
            editInstagramUrl = current?.instagramUrl ?: "",
            editTiktokUrl = current?.tiktokUrl ?: "",
            selectedPhotoUri = null,
            selectedPhotoBytes = null,
            selectedBannerUri = null,
            selectedBannerBytes = null,
            removeCustomBanner = false,
            fullNameError = null,
            phoneNumberError = null,
            bioError = null,
            instagramUrlError = null,
            tiktokUrlError = null
        )
    }

    fun cancelEditing() {
        if (_uiState.value.isSaving || _uiState.value.isUploadingPhoto || _uiState.value.isUploadingBanner) return
        _uiState.value = _uiState.value.copy(
            isEditing = false,
            selectedPhotoUri = null,
            selectedPhotoBytes = null,
            selectedBannerUri = null,
            selectedBannerBytes = null,
            removeCustomBanner = false,
            fullNameError = null,
            phoneNumberError = null,
            bioError = null,
            instagramUrlError = null,
            tiktokUrlError = null
        )
    }

    fun onFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(editFullName = value, fullNameError = null)
    }

    fun onPhoneNumberChange(value: String) {
        _uiState.value = _uiState.value.copy(editPhoneNumber = value, phoneNumberError = null)
    }

    fun onBioChange(value: String) {
        if (value.length > 150) {
            _uiState.value = _uiState.value.copy(
                editBio = value.take(150),
                bioError = "Bio maksimal 150 karakter"
            )
        } else {
            _uiState.value = _uiState.value.copy(editBio = value, bioError = null)
        }
    }

    fun onPhotoSelected(uri: Uri?, bytes: ByteArray?) {
        _uiState.value = _uiState.value.copy(
            selectedPhotoUri = uri,
            selectedPhotoBytes = bytes
        )
    }

    fun onBannerSelected(uri: Uri?, bytes: ByteArray?) {
        _uiState.value = _uiState.value.copy(
            selectedBannerUri = uri,
            selectedBannerBytes = bytes,
            removeCustomBanner = false
        )
    }

    fun markBannerForReset() {
        _uiState.value = _uiState.value.copy(
            selectedBannerUri = null,
            selectedBannerBytes = null,
            removeCustomBanner = true
        )
    }

    fun clearPendingBannerChanges() {
        _uiState.value = _uiState.value.copy(
            selectedBannerUri = null,
            selectedBannerBytes = null,
            removeCustomBanner = false
        )
    }

    fun onInstagramUrlChange(value: String) {
        _uiState.value = _uiState.value.copy(editInstagramUrl = value, instagramUrlError = null)
    }

    fun onTiktokUrlChange(value: String) {
        _uiState.value = _uiState.value.copy(editTiktokUrl = value, tiktokUrlError = null)
    }

    fun clearInstagramUrl() {
        _uiState.value = _uiState.value.copy(editInstagramUrl = "", instagramUrlError = null)
    }

    fun clearTiktokUrl() {
        _uiState.value = _uiState.value.copy(editTiktokUrl = "", tiktokUrlError = null)
    }

    fun saveProfile() {
        val state = _uiState.value
        val fullName = state.editFullName.trim()
        val phone = state.editPhoneNumber.trim()
        val bio = state.editBio.trim()
        val instagram = state.editInstagramUrl.trim()
        val tiktok = state.editTiktokUrl.trim()

        var hasError = false
        var nameErr: String? = null
        var bioErr: String? = null
        var igErr: String? = null
        var tiktokErr: String? = null

        if (fullName.isEmpty()) {
            nameErr = "Nama lengkap tidak boleh kosong"
            hasError = true
        }

        if (bio.length > 150) {
            bioErr = "Bio maksimal 150 karakter"
            hasError = true
        }

        if (!SocialUrlValidator.isValidInstagramUrl(instagram)) {
            igErr = "Format URL Instagram tidak valid (contoh: https://instagram.com/username)"
            hasError = true
        }

        if (!SocialUrlValidator.isValidTikTokUrl(tiktok)) {
            tiktokErr = "Format URL TikTok tidak valid (contoh: https://tiktok.com/@username)"
            hasError = true
        }

        if (hasError) {
            _uiState.value = state.copy(
                fullNameError = nameErr,
                bioError = bioErr,
                instagramUrlError = igErr,
                tiktokUrlError = tiktokErr
            )
            return
        }

        val normalizedIg = SocialUrlValidator.normalizeUrl(instagram)
        val normalizedTiktok = SocialUrlValidator.normalizeUrl(tiktok)
        val uid = state.userProfile?.uid ?: repository.currentUid ?: ""
        val existingPhotoUrl = state.userProfile?.photoUrl ?: ""
        val existingBannerUrl = state.userProfile?.bannerUrl ?: ""
        val photoBytes = state.selectedPhotoBytes
        val bannerBytes = state.selectedBannerBytes
        val shouldResetBanner = state.removeCustomBanner

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            var finalPhotoUrl = existingPhotoUrl
            var finalBannerUrl: String? = if (shouldResetBanner) "" else null

            // 1. Upload profile photo if a new photo was selected
            if (photoBytes != null && photoBytes.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(isUploadingPhoto = true)
                var uploadFailed = false
                repository.uploadProfilePhoto(uid, photoBytes).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            _uiState.value = _uiState.value.copy(isUploadingPhoto = true)
                        }
                        is Resource.Success -> {
                            finalPhotoUrl = resource.data
                            _uiState.value = _uiState.value.copy(isUploadingPhoto = false)
                        }
                        is Resource.Error -> {
                            uploadFailed = true
                            _uiState.value = _uiState.value.copy(
                                isUploadingPhoto = false,
                                isSaving = false,
                                errorMessage = resource.message
                            )
                        }
                        else -> {}
                    }
                }
                if (uploadFailed) return@launch
            }

            // 2. Upload profile banner if a new banner was selected
            if (bannerBytes != null && bannerBytes.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(isUploadingBanner = true)
                var uploadFailed = false
                repository.uploadProfileBanner(uid, bannerBytes).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            _uiState.value = _uiState.value.copy(isUploadingBanner = true)
                        }
                        is Resource.Success -> {
                            finalBannerUrl = resource.data
                            _uiState.value = _uiState.value.copy(isUploadingBanner = false)
                        }
                        is Resource.Error -> {
                            uploadFailed = true
                            _uiState.value = _uiState.value.copy(
                                isUploadingBanner = false,
                                isSaving = false,
                                errorMessage = resource.message
                            )
                        }
                        else -> {}
                    }
                }
                if (uploadFailed) return@launch
            } else if (!shouldResetBanner && existingBannerUrl.isNotBlank()) {
                finalBannerUrl = existingBannerUrl
            }

            // 3. Update user profile document in Firestore
            repository.updateUserProfile(
                uid = uid,
                fullName = fullName,
                phoneNumber = phone,
                instagramUrl = normalizedIg,
                tiktokUrl = normalizedTiktok,
                bio = bio,
                photoUrl = finalPhotoUrl,
                bannerUrl = finalBannerUrl
            ).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isSaving = true)
                    }
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            userProfile = resource.data,
                            isSaving = false,
                            isUploadingPhoto = false,
                            isUploadingBanner = false,
                            isEditing = false,
                            selectedPhotoUri = null,
                            selectedPhotoBytes = null,
                            selectedBannerUri = null,
                            selectedBannerBytes = null,
                            removeCustomBanner = false,
                            successMessage = "Profil berhasil diperbarui."
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            isUploadingPhoto = false,
                            isUploadingBanner = false,
                            errorMessage = resource.message
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            isUploadingPhoto = false,
                            isUploadingBanner = false
                        )
                    }
                }
            }
        }
    }

    fun requestLogout() {
        _uiState.value = _uiState.value.copy(showLogoutConfirmation = true)
    }

    fun dismissLogoutConfirmation() {
        _uiState.value = _uiState.value.copy(showLogoutConfirmation = false)
    }

    fun openRosterManagement() {
        val currentProfile = _uiState.value.userProfile
        val currentSaved = currentProfile?.savedHikers ?: emptyList()
        val initialList = mutableListOf<HikerMember>()
        for (i in 0 until 5) {
            val existing = currentSaved.getOrNull(i)
            if (existing != null) {
                initialList.add(existing)
            } else if (i == 0) {
                initialList.add(
                    HikerMember(
                        id = "leader_slot",
                        name = currentProfile?.fullName ?: "",
                        idNumber = "",
                        phone = currentProfile?.phoneNumber ?: "",
                        email = currentProfile?.email ?: "",
                        isLeader = true
                    )
                )
            } else {
                initialList.add(
                    HikerMember(
                        id = "member_slot_$i",
                        name = "",
                        idNumber = "",
                        phone = "",
                        email = "",
                        isLeader = false
                    )
                )
            }
        }
        _uiState.value = _uiState.value.copy(showRosterSheet = true, rosterHikers = initialList)
    }

    fun closeRosterManagement() {
        _uiState.value = _uiState.value.copy(showRosterSheet = false)
    }

    fun updateRosterMember(index: Int, updated: HikerMember) {
        val list = _uiState.value.rosterHikers.toMutableList()
        if (index in list.indices) {
            list[index] = updated
            _uiState.value = _uiState.value.copy(rosterHikers = list)
        }
    }

    fun copyMyProfileToLeader() {
        val profile = _uiState.value.userProfile ?: return
        val list = _uiState.value.rosterHikers.toMutableList()
        if (list.isNotEmpty()) {
            list[0] = list[0].copy(
                name = profile.fullName,
                phone = profile.phoneNumber,
                email = profile.email,
                isLeader = true
            )
            _uiState.value = _uiState.value.copy(rosterHikers = list)
        }
    }

    fun saveRoster() {
        val profile = _uiState.value.userProfile ?: return
        val listToSave = _uiState.value.rosterHikers.filter { it.name.isNotBlank() || it.idNumber.isNotBlank() }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSavingRoster = true)
            repository.saveSavedHikers(profile.uid, listToSave).collect { res: Resource<List<HikerMember>> ->
                when (res) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSavingRoster = false,
                            showRosterSheet = false,
                            userProfile = _uiState.value.userProfile?.copy(savedHikers = res.data),
                            successMessage = "Data rombongan 5 pendaki berhasil disimpan!"
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSavingRoster = false,
                            errorMessage = res.message
                        )
                    }
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isSavingRoster = true)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(successMessage = null, errorMessage = null)
    }

    // --- Account Security & Password Methods ---

    fun openSecurityDialog() {
        _uiState.value = _uiState.value.copy(
            showSecurityDialog = true,
            currentPassword = "",
            newPassword = "",
            confirmNewPassword = "",
            isCurrentPasswordVisible = false,
            isNewPasswordVisible = false,
            isConfirmPasswordVisible = false,
            currentPasswordError = null,
            newPasswordError = null,
            confirmPasswordError = null,
            isChangingPassword = false
        )
    }

    fun closeSecurityDialog() {
        _uiState.value = _uiState.value.copy(
            showSecurityDialog = false,
            currentPassword = "",
            newPassword = "",
            confirmNewPassword = "",
            currentPasswordError = null,
            newPasswordError = null,
            confirmPasswordError = null,
            isChangingPassword = false
        )
    }

    fun onCurrentPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            currentPassword = password,
            currentPasswordError = null
        )
    }

    fun onNewPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            newPassword = password,
            newPasswordError = null
        )
    }

    fun onConfirmNewPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            confirmNewPassword = password,
            confirmPasswordError = null
        )
    }

    fun toggleCurrentPasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isCurrentPasswordVisible = !_uiState.value.isCurrentPasswordVisible
        )
    }

    fun toggleNewPasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isNewPasswordVisible = !_uiState.value.isNewPasswordVisible
        )
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isConfirmPasswordVisible = !_uiState.value.isConfirmPasswordVisible
        )
    }

    fun changePassword() {
        val state = _uiState.value
        val currentPass = state.currentPassword
        val newPass = state.newPassword
        val confirmPass = state.confirmNewPassword

        var hasError = false
        var currentErr: String? = null
        var newErr: String? = null
        var confirmErr: String? = null

        if (currentPass.isBlank()) {
            currentErr = "Kata sandi saat ini tidak boleh kosong."
            hasError = true
        }

        if (newPass.length < 6) {
            newErr = "Kata sandi baru minimal 6 karakter."
            hasError = true
        } else if (newPass == currentPass) {
            newErr = "Kata sandi baru tidak boleh sama dengan kata sandi saat ini."
            hasError = true
        }

        if (confirmPass.isBlank()) {
            confirmErr = "Konfirmasi kata sandi baru tidak boleh kosong."
            hasError = true
        } else if (confirmPass != newPass) {
            confirmErr = "Konfirmasi kata sandi tidak cocok."
            hasError = true
        }

        if (hasError) {
            _uiState.value = _uiState.value.copy(
                currentPasswordError = currentErr,
                newPasswordError = newErr,
                confirmPasswordError = confirmErr
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isChangingPassword = true)
            repository.changePassword(currentPass, newPass).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isChangingPassword = false,
                            showSecurityDialog = false,
                            currentPassword = "",
                            newPassword = "",
                            confirmNewPassword = "",
                            currentPasswordError = null,
                            newPasswordError = null,
                            confirmPasswordError = null,
                            successMessage = "Kata sandi berhasil diperbarui!"
                        )
                    }
                    is Resource.Error -> {
                        val msg = res.message
                        if (msg.contains("saat ini", ignoreCase = true) || msg.contains("password", ignoreCase = true)) {
                            _uiState.value = _uiState.value.copy(
                                isChangingPassword = false,
                                currentPasswordError = msg
                            )
                        } else {
                            _uiState.value = _uiState.value.copy(
                                isChangingPassword = false,
                                errorMessage = msg
                            )
                        }
                    }
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isChangingPassword = true)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun sendForgotPasswordEmail() {
        val userEmail = _uiState.value.userProfile?.email
            ?: repository.currentEmail
            ?: ""

        if (userEmail.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Alamat email akun tidak ditemukan."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSendingResetEmail = true)
            repository.sendPasswordResetEmail(userEmail).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSendingResetEmail = false,
                            showForgotPasswordSentDialog = true,
                            forgotPasswordSentEmail = userEmail
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSendingResetEmail = false,
                            errorMessage = res.message
                        )
                    }
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isSendingResetEmail = true)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun dismissForgotPasswordSentDialog() {
        _uiState.value = _uiState.value.copy(
            showForgotPasswordSentDialog = false,
            forgotPasswordSentEmail = null
        )
    }

}
