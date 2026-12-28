package com.civic.grievance.complaint

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.civic.grievance.ai.ComplaintRelevanceAnalyzer
import com.civic.grievance.ai.RelevanceStatus
import com.civic.grievance.ai.VerificationResult
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.LanguagePreferences
import com.civic.grievance.i18n.stringsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class FormPhase {
    Editing,
    Review,
    Success,
    Viewing
}

data class GrievanceFormState(
    val title: String = "",
    val description: String = "",
    val category: ComplaintCategory = ComplaintCategory.ROAD_DAMAGE,
    val priority: ComplaintPriority? = null,
    val imageUri: String? = null,
    val isReadingPhoto: Boolean = false,
    val isAnalyzingImage: Boolean = false,
    val verificationResult: VerificationResult? = null,
    val hasConfirmedSuggestions: Boolean = false,
    val needsManualReview: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String = "",
    val isLocating: Boolean = false,
    val isSubmitting: Boolean = false,
    val phase: FormPhase = FormPhase.Editing,
    val fieldErrors: ComplaintFieldErrors = ComplaintFieldErrors(),
    val message: String? = null,
    val notice: String? = null,
    val draftId: String? = null,
    val submitted: Complaint? = null
)

class GrievanceViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = GrievanceRepository()
    private val relevanceAnalyzer = ComplaintRelevanceAnalyzer()
    private val _uiState = MutableStateFlow(GrievanceFormState())
    val uiState: StateFlow<GrievanceFormState> = _uiState.asStateFlow()
    private var generation = 0
    private var imageRequest = 0

    private fun currentStrings(): CitizenStrings {
        return stringsFor(LanguagePreferences.getLanguage(getApplication()))
    }

    fun startNewComplaint(categoryLabel: String?) {
        val strings = currentStrings()
        val previous = _uiState.value
        imageRequest += 1
        val carriedNotice = when (previous.phase) {
            FormPhase.Success, FormPhase.Viewing ->
                previous.submitted?.complaintId?.let { "${strings.complaintSavedNoticePrefix} $it" }
            else -> previous.notice
        }
        generation += 1
        _uiState.value = GrievanceFormState(
            category = ComplaintCategory.fromLabel(categoryLabel),
            notice = carriedNotice
        )
        previous.imageUri?.let { dropOwnedPhoto(it) }
    }

    fun onTitleChanged(value: String) {
        _uiState.update {
            it.copy(
                title = value,
                message = null,
                verificationResult = null,
                hasConfirmedSuggestions = false,
                needsManualReview = false,
                fieldErrors = it.fieldErrors.copy(title = null)
            )
        }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update {
            it.copy(
                description = value,
                message = null,
                verificationResult = null,
                hasConfirmedSuggestions = false,
                needsManualReview = false,
                fieldErrors = it.fieldErrors.copy(description = null)
            )
        }
    }

    fun onAddressChanged(value: String) {
        _uiState.update {
            it.copy(
                address = value,
                message = null,
                fieldErrors = it.fieldErrors.copy(address = null)
            )
        }
    }

    fun onCategorySelected(category: ComplaintCategory) {
        _uiState.update { it.copy(category = category, message = null) }
    }

    fun onPrioritySelected(priority: ComplaintPriority) {
        _uiState.update {
            it.copy(
                priority = priority,
                message = null,
                fieldErrors = it.fieldErrors.copy(priority = null)
            )
        }
    }

    fun onConfirmSuggestionsChanged(confirmed: Boolean) {
        _uiState.update {
            it.copy(hasConfirmedSuggestions = confirmed, message = null)
        }
    }

    fun verifyImageRelevance() {
        val strings = currentStrings()
        val current = _uiState.value
        val uri = current.imageUri?.takeIf { it.isNotBlank() } ?: return
        if (current.isAnalyzingImage || current.isReadingPhoto || current.isSubmitting) {
            return
        }
        if (current.title.isBlank() && current.description.isBlank()) {
            _uiState.update { it.copy(message = strings.aiEnterDescriptionFirst) }
            return
        }

        val generationAtCall = generation
        val requestAtCall = imageRequest
        _uiState.update { it.copy(isAnalyzingImage = true, message = null) }

        viewModelScope.launch {
            val result = relevanceAnalyzer.analyze(
                context = getApplication(),
                imageUri = uri,
                title = current.title,
                description = current.description,
                fallbackCategory = current.category,
                strings = strings
            )
            if (generation != generationAtCall || requestAtCall != imageRequest) {
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    isAnalyzingImage = false,
                    verificationResult = result,
                    category = result.suggestedCategory,
                    priority = result.recommendedPriority,
                    hasConfirmedSuggestions = false,
                    needsManualReview = result.status == RelevanceStatus.UNCERTAIN,
                    fieldErrors = state.fieldErrors.copy(priority = null)
                )
            }
        }
    }

    fun onImageSelected(uri: Uri) {
        val request = ++imageRequest
        val generationAtCall = generation
        _uiState.update { it.copy(isReadingPhoto = true, message = null) }
        viewModelScope.launch {
            val stable = try {
                withContext(Dispatchers.IO) {
                    ComplaintImages.persistSelection(getApplication(), uri)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (request != imageRequest || generation != generationAtCall) {
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isReadingPhoto = false,
                        message = error.message ?: currentStrings().photoReadFailed
                    )
                }
                return@launch
            }
            if (request != imageRequest || generation != generationAtCall) {
                withContext(Dispatchers.IO) {
                    ComplaintImages.deleteOwnedCopy(getApplication(), stable)
                }
                return@launch
            }
            val previous = _uiState.value.imageUri
            _uiState.update {
                it.copy(
                    imageUri = stable.toString(),
                    isReadingPhoto = false,
                    verificationResult = null,
                    hasConfirmedSuggestions = false,
                    needsManualReview = false,
                    fieldErrors = it.fieldErrors.copy(photo = null),
                    message = null
                )
            }
            if (!previous.isNullOrBlank() && previous != stable.toString()) {
                dropOwnedPhoto(previous)
            }
            val latest = _uiState.value
            if (latest.title.isNotBlank() || latest.description.isNotBlank()) {
                verifyImageRelevance()
            }
        }
    }

    fun onImageRemoved() {
        imageRequest += 1
        val previous = _uiState.value.imageUri
        _uiState.update {
            it.copy(
                imageUri = null,
                isReadingPhoto = false,
                isAnalyzingImage = false,
                verificationResult = null,
                hasConfirmedSuggestions = false,
                needsManualReview = false,
                message = null
            )
        }
        if (!previous.isNullOrBlank()) {
            dropOwnedPhoto(previous)
        }
    }

    private fun dropOwnedPhoto(uri: String) {
        viewModelScope.launch(Dispatchers.IO) {
            ComplaintImages.deleteOwnedCopy(getApplication(), Uri.parse(uri))
        }
    }

    fun dismissNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }

    fun editComplaint() {
        _uiState.update { it.copy(phase = FormPhase.Editing, message = null) }
    }

    fun backToResult() {
        _uiState.update { it.copy(phase = FormPhase.Success, message = null) }
    }

    fun review() {
        val strings = currentStrings()
        val current = _uiState.value
        if (current.isSubmitting || current.isReadingPhoto || current.isAnalyzingImage) {
            return
        }
        val errors = ComplaintValidator.validate(
            current.title,
            current.description,
            current.address,
            current.priority,
            current.imageUri,
            strings
        )
        if (errors.hasAny()) {
            _uiState.update {
                it.copy(
                    fieldErrors = errors,
                    phase = FormPhase.Editing,
                    message = if (errors.photo != null &&
                        errors.title == null &&
                        errors.description == null &&
                        errors.address == null &&
                        errors.priority == null
                    ) {
                        errors.photo
                    } else {
                        strings.completeHighlightedFields
                    }
                )
            }
            return
        }
        val imageUri = current.imageUri
        if (imageUri.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    fieldErrors = it.fieldErrors.copy(photo = strings.photoRequiredError),
                    phase = FormPhase.Editing,
                    message = strings.photoRequiredError
                )
            }
            return
        }
        val verification = current.verificationResult
        if (verification == null) {
            verifyImageRelevance()
            return
        }
        if (verification.status == RelevanceStatus.NOT_RELEVANT) {
            _uiState.update {
                it.copy(
                    phase = FormPhase.Editing,
                    message = strings.aiNotRelevantSubmitBlocked
                )
            }
            return
        }
        if (!current.hasConfirmedSuggestions) {
            _uiState.update {
                it.copy(
                    phase = FormPhase.Editing,
                    message = strings.aiConfirmSuggestionsRequiredError
                )
            }
            return
        }
        if (repository.currentUserId() == null) {
            _uiState.update { it.copy(message = strings.signInBeforeSubmitting) }
            return
        }
        _uiState.update {
            it.copy(fieldErrors = ComplaintFieldErrors(), phase = FormPhase.Review, message = null)
        }
    }

    fun detectLocation() {
        val strings = currentStrings()
        val current = _uiState.value
        if (current.isLocating || current.isSubmitting) {
            return
        }
        val generationAtCall = generation
        _uiState.update { it.copy(isLocating = true, message = null) }
        viewModelScope.launch {
            try {
                val place = CitizenLocation(getApplication()).detect()
                if (generation != generationAtCall) {
                    return@launch
                }
                _uiState.update { state ->
                    val resolvedAddress = if (state.address.isBlank()) {
                        place.address.orEmpty()
                    } else {
                        state.address
                    }
                    state.copy(
                        isLocating = false,
                        latitude = place.latitude,
                        longitude = place.longitude,
                        address = resolvedAddress,
                        fieldErrors = state.fieldErrors.copy(address = null),
                        message = if (place.address.isNullOrBlank() && resolvedAddress.isBlank()) {
                            strings.locationFoundAddLandmark
                        } else {
                            null
                        }
                    )
                }
            } catch (error: Exception) {
                if (generation != generationAtCall) {
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isLocating = false,
                        message = error.message ?: strings.locationDetectFailed
                    )
                }
            }
        }
    }

    fun submit() {
        val strings = currentStrings()
        val current = _uiState.value
        if (current.isSubmitting || current.isReadingPhoto || current.isAnalyzingImage) {
            return
        }
        val errors = ComplaintValidator.validate(
            current.title,
            current.description,
            current.address,
            current.priority,
            current.imageUri,
            strings
        )
        if (errors.hasAny()) {
            _uiState.update {
                it.copy(
                    fieldErrors = errors,
                    phase = FormPhase.Editing,
                    message = if (errors.photo != null &&
                        errors.title == null &&
                        errors.description == null &&
                        errors.address == null &&
                        errors.priority == null
                    ) {
                        errors.photo
                    } else {
                        strings.completeHighlightedFields
                    }
                )
            }
            return
        }
        if (current.imageUri.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    fieldErrors = it.fieldErrors.copy(photo = strings.photoRequiredError),
                    phase = FormPhase.Editing,
                    message = strings.photoRequiredError
                )
            }
            return
        }
        val verification = current.verificationResult
        if (verification == null || verification.status == RelevanceStatus.NOT_RELEVANT) {
            _uiState.update {
                it.copy(
                    phase = FormPhase.Editing,
                    message = strings.aiNotRelevantSubmitBlocked
                )
            }
            return
        }
        if (!current.hasConfirmedSuggestions) {
            _uiState.update {
                it.copy(
                    phase = FormPhase.Editing,
                    message = strings.aiConfirmSuggestionsRequiredError
                )
            }
            return
        }
        if (repository.currentUserId() == null) {
            _uiState.update { it.copy(message = strings.signInBeforeSubmitting) }
            return
        }

        val selectedPriority = current.priority ?: return
        val complaintId = current.draftId ?: ComplaintIds.create()
        val generationAtSubmit = generation
        val draft = ComplaintDraft(
            complaintId = complaintId,
            title = current.title,
            description = current.description,
            category = current.category,
            priority = selectedPriority,
            imageUri = current.imageUri,
            latitude = current.latitude,
            longitude = current.longitude,
            address = current.address
        )
        _uiState.update { it.copy(isSubmitting = true, draftId = complaintId, message = null) }

        viewModelScope.launch {
            try {
                val complaint = repository.submit(getApplication(), draft)
                if (generation != generationAtSubmit) {
                    _uiState.update {
                        it.copy(notice = "${strings.complaintSavedNoticePrefix} ${complaint.complaintId}")
                    }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        phase = FormPhase.Success,
                        submitted = complaint,
                        draftId = complaint.complaintId,
                        message = null
                    )
                }
            } catch (error: Exception) {
                val text = error.message ?: strings.complaintSaveFailed
                if (generation != generationAtSubmit) {
                    _uiState.update { it.copy(notice = text) }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        phase = FormPhase.Review,
                        message = text
                    )
                }
            }
        }
    }

    fun viewSubmitted() {
        val complaint = _uiState.value.submitted ?: return
        _uiState.update { it.copy(phase = FormPhase.Viewing, message = null) }
        val generationAtCall = generation
        viewModelScope.launch {
            try {
                val fresh = repository.getOwnComplaint(complaint.complaintId) ?: return@launch
                if (generation != generationAtCall) {
                    return@launch
                }
                _uiState.update { state ->
                    if (state.phase != FormPhase.Viewing) {
                        state
                    } else {
                        state.copy(submitted = fresh)
                    }
                }
            } catch (_: Exception) {
                if (generation != generationAtCall) {
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        message = "Showing this complaint as submitted. It could not be reloaded from the server."
                    )
                }
            }
        }
    }
}
