package com.civic.grievance.complaint

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.civic.grievance.ai.RelevanceStatus
import com.civic.grievance.ai.VerificationResult
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.citizenStrings
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.CardBorder
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.NavyLight
import com.civic.grievance.ui.theme.Teal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ErrorRed = Color(0xFFC4374A)

@Composable
fun SubmitGrievanceScreen(
    onBack: () -> Unit,
    initialCategory: String? = null
) {
    val viewModel: GrievanceViewModel = viewModel()
    remember(initialCategory) {
        viewModel.startNewComplaint(initialCategory)
        initialCategory
    }
    val state by viewModel.uiState.collectAsState()
    val strings = citizenStrings()
    val context = LocalContext.current
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let(viewModel::onImageSelected)
        }
    }

    fun startCamera() {
        val directory = File(context.cacheDir, "complaint_images").apply { mkdirs() }
        val file = File(directory, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        cameraUri = uri
        takePicture.launch(uri)
    }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            viewModel.showMessage(strings.cameraPermissionRequired)
        }
    }

    val gallery = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.detectLocation()
        } else {
            viewModel.showMessage(strings.locationPermissionDenied)
        }
    }

    fun useCurrentLocation() {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            viewModel.detectLocation()
        } else {
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        TextButton(onClick = onBack, enabled = !state.isSubmitting) {
            Text(strings.backHomeArrow, color = Teal, fontWeight = FontWeight.Bold)
        }

        AnimatedContent(
            targetState = state.phase,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "complaint-step"
        ) { phase ->
            when (phase) {
                FormPhase.Editing -> ComplaintEditor(
                    state = state,
                    onTitleChanged = viewModel::onTitleChanged,
                    onDescriptionChanged = viewModel::onDescriptionChanged,
                    onAddressChanged = viewModel::onAddressChanged,
                    onCategorySelected = viewModel::onCategorySelected,
                    onPrioritySelected = viewModel::onPrioritySelected,
                    onPickGallery = {
                        gallery.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onTakePhoto = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) startCamera() else cameraPermission.launch(Manifest.permission.CAMERA)
                    },
                    onRemovePhoto = viewModel::onImageRemoved,
                    onVerifyPhoto = viewModel::verifyImageRelevance,
                    onConfirmSuggestionsChanged = viewModel::onConfirmSuggestionsChanged,
                    onUseLocation = ::useCurrentLocation,
                    onReview = viewModel::review,
                    onDismissNotice = viewModel::dismissNotice
                )

                FormPhase.Review -> ComplaintReview(
                    state = state,
                    onEdit = viewModel::editComplaint,
                    onSubmit = viewModel::submit,
                    onDismissNotice = viewModel::dismissNotice
                )

                FormPhase.Success -> ComplaintSuccess(
                    complaint = state.submitted,
                    onView = viewModel::viewSubmitted,
                    onHome = onBack
                )

                FormPhase.Viewing -> ComplaintDetail(
                    state = state,
                    onBackToResult = viewModel::backToResult,
                    onHome = onBack
                )
            }
        }
    }
}

@Composable
private fun ComplaintEditor(
    state: GrievanceFormState,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    onCategorySelected: (ComplaintCategory) -> Unit,
    onPrioritySelected: (ComplaintPriority) -> Unit,
    onPickGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onVerifyPhoto: () -> Unit,
    onConfirmSuggestionsChanged: (Boolean) -> Unit,
    onUseLocation: () -> Unit,
    onReview: () -> Unit,
    onDismissNotice: () -> Unit
) {
    val strings = citizenStrings()
    val colors = complaintFieldColors()
    Column {
        HeaderCard(
            eyebrow = strings.reportEyebrow,
            title = strings.reportHeroTitle,
            subtitle = strings.reportHeroSubtitle
        )
        Spacer(Modifier.height(18.dp))
        state.notice?.let {
            NoticeCard(it, strings.dismiss, onDismissNotice)
            Spacer(Modifier.height(12.dp))
        }
        state.message?.let {
            MessageCard(it)
            Spacer(Modifier.height(12.dp))
        }

        SectionLabel(strings.complaintTitleLabel)
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChanged,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSubmitting,
            isError = state.fieldErrors.title != null,
            singleLine = true,
            label = { Text(strings.shortTitleHint) },
            colors = colors
        )
        FieldError(state.fieldErrors.title)

        Spacer(Modifier.height(14.dp))
        SectionLabel(strings.descriptionLabel)
        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChanged,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSubmitting,
            isError = state.fieldErrors.description != null,
            minLines = 4,
            label = { Text(strings.descriptionHint) },
            colors = colors
        )
        FieldError(state.fieldErrors.description)

        Spacer(Modifier.height(14.dp))
        SectionLabel(strings.categoryLabel)
        Text(
            "${strings.assignedDepartmentPrefix} ${strings.departmentLabel(state.category.department)}",
            color = Muted,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
        ComplaintCategory.entries.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { category ->
                    CategoryChip(
                        label = strings.categoryLabel(category),
                        selected = state.category == category,
                        onClick = { onCategorySelected(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(8.dp))
        SectionLabel(strings.priorityRequiredLabel)
        Text(
            strings.priorityHelperText,
            color = Muted,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
        ComplaintPriority.entries.forEach { option ->
            PrioritySelectionCard(
                priority = option,
                strings = strings,
                selected = state.priority == option,
                enabled = !state.isSubmitting,
                onClick = { onPrioritySelected(option) }
            )
            Spacer(Modifier.height(8.dp))
        }
        FieldError(state.fieldErrors.priority)

        Spacer(Modifier.height(8.dp))
        SectionLabel(strings.photographLabel)
        Text(
            strings.photographHelperText,
            color = Muted,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
        if (!state.imageUri.isNullOrBlank()) {
            ComplaintPhoto(state.imageUri, strings.photographLabel, strings.photoLoadFailed)
            TextButton(onClick = onRemovePhoto, enabled = !state.isSubmitting) {
                Text(strings.removePhoto, color = ErrorRed, fontWeight = FontWeight.Bold)
            }
        } else {
            EmptyPhoto(
                reading = state.isReadingPhoto,
                emptyText = strings.noPhotoSelected,
                isError = state.fieldErrors.photo != null
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onPickGallery,
                enabled = !state.isSubmitting && !state.isReadingPhoto,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.gallery, color = Navy, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onTakePhoto,
                enabled = !state.isSubmitting && !state.isReadingPhoto,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.camera, color = Navy, fontWeight = FontWeight.Bold)
            }
        }
        FieldError(state.fieldErrors.photo)

        if (!state.imageUri.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            AiVerificationCard(
                isAnalyzing = state.isAnalyzingImage,
                result = state.verificationResult,
                hasConfirmed = state.hasConfirmedSuggestions,
                enabled = !state.isSubmitting && !state.isReadingPhoto,
                strings = strings,
                onVerifyClick = onVerifyPhoto,
                onConfirmChanged = onConfirmSuggestionsChanged
            )
        }

        Spacer(Modifier.height(16.dp))
        SectionLabel(strings.locationLabel)
        Text(
            strings.locationHelperText,
            color = Muted,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onUseLocation,
            enabled = !state.isSubmitting && !state.isLocating,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (state.isLocating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Teal,
                    strokeWidth = 2.dp
                )
            } else {
                Text(strings.useCurrentLocation, color = Navy, fontWeight = FontWeight.Bold)
            }
        }
        if (state.latitude != null && state.longitude != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                formatCoordinates(state.latitude, state.longitude, strings.notDetected),
                color = Teal,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.address,
            onValueChange = onAddressChanged,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSubmitting,
            isError = state.fieldErrors.address != null,
            minLines = 2,
            label = { Text(strings.addressOrLandmarkHint) },
            colors = colors
        )
        FieldError(state.fieldErrors.address)

        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = strings.reviewComplaintButton,
            enabled = !state.isSubmitting && !state.isLocating && !state.isReadingPhoto && !state.isAnalyzingImage,
            loading = false,
            onClick = onReview
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ComplaintReview(
    state: GrievanceFormState,
    onEdit: () -> Unit,
    onSubmit: () -> Unit,
    onDismissNotice: () -> Unit
) {
    val strings = citizenStrings()
    Column {
        HeaderCard(
            eyebrow = strings.reviewEyebrow,
            title = strings.reviewHeroTitle,
            subtitle = strings.reviewHeroSubtitle
        )
        Spacer(Modifier.height(18.dp))
        state.notice?.let {
            NoticeCard(it, strings.dismiss, onDismissNotice)
            Spacer(Modifier.height(12.dp))
        }
        state.message?.let {
            MessageCard(it)
            Spacer(Modifier.height(12.dp))
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                DetailRow(strings.detailTitle, state.title.trim())
                DetailRow(strings.detailDescription, state.description.trim())
                DetailRow(strings.detailCategory, strings.categoryLabel(state.category))
                DetailRow(strings.detailDepartment, strings.departmentLabel(state.category.department))
                DetailRow(strings.detailPriority, state.priority?.let { strings.priorityLabel(it) } ?: strings.notSelected)
                DetailRow(strings.detailStatus, strings.statusPending)
                DetailRow(strings.detailAddress, state.address.trim())
                DetailRow(strings.detailCoordinates, formatCoordinates(state.latitude, state.longitude, strings.notDetected))
                DetailRow(strings.detailPhoto, if (state.imageUri == null) strings.notAttached else strings.attached)
                if (state.needsManualReview) {
                    DetailRow(strings.aiNeedsReviewBadge, strings.aiNeedsReviewAdminNote)
                }
            }
        }
        if (state.imageUri != null) {
            Spacer(Modifier.height(12.dp))
            ComplaintPhoto(state.imageUri, strings.photographLabel, strings.photoLoadFailed)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = strings.submitComplaintButton,
            enabled = !state.isSubmitting,
            loading = state.isSubmitting,
            onClick = onSubmit
        )
        TextButton(
            onClick = onEdit,
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.editDetails, color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ComplaintSuccess(
    complaint: Complaint?,
    onView: () -> Unit,
    onHome: () -> Unit
) {
    val strings = citizenStrings()
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HeaderCard(
            eyebrow = strings.submissionCompleteEyebrow,
            title = strings.submissionCompleteTitle,
            subtitle = strings.submissionCompleteSubtitle
        )
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    strings.complaintIdHeader,
                    color = Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    complaint?.complaintId ?: strings.savedFallback,
                    color = Navy,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${strings.statusPrefix} ${strings.statusLabel(complaint?.status ?: ComplaintStatus.PENDING)}",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                val id = complaint?.complaintId ?: return@OutlinedButton
                clipboard.setText(AnnotatedString(id))
                copied = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (copied) strings.copied else strings.copyComplaintId, color = Navy, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = strings.viewComplaintButton,
            enabled = complaint != null,
            loading = false,
            onClick = onView
        )
        TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
            Text(strings.backToHomeLower, color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ComplaintDetail(
    state: GrievanceFormState,
    onBackToResult: () -> Unit,
    onHome: () -> Unit
) {
    val strings = citizenStrings()
    val complaint = state.submitted
    Column {
        HeaderCard(
            eyebrow = strings.yourComplaintEyebrow,
            title = complaint?.title ?: strings.complaintFallbackTitle,
            subtitle = complaint?.complaintId ?: ""
        )
        Spacer(Modifier.height(18.dp))
        state.message?.let {
            MessageCard(it)
            Spacer(Modifier.height(12.dp))
        }
        if (complaint == null) {
            MessageCard(strings.complaintUnavailable)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    DetailRow(strings.detailComplaintId, complaint.complaintId)
                    DetailRow(strings.detailStatus, strings.statusLabel(complaint.status))
                    DetailRow(strings.detailPriority, strings.priorityLabel(ComplaintPriority.fromString(complaint.priority)))
                    DetailRow(strings.detailCategory, strings.categoryLabelFromRaw(complaint.category))
                    DetailRow(strings.detailDepartment, strings.departmentLabel(complaint.assignedDepartment))
                    DetailRow(strings.detailDescription, complaint.description)
                    DetailRow(strings.detailAddress, complaint.address)
                    DetailRow(strings.detailCoordinates, formatCoordinates(complaint.latitude, complaint.longitude, strings.notDetected))
                    DetailRow(strings.detailSubmitted, formatWhen(complaint.submittedAtMillis, strings.justNow))
                }
            }
            val photo = state.imageUri ?: complaint.imageUrl
            if (photo != null) {
                Spacer(Modifier.height(12.dp))
                ComplaintPhoto(photo, strings.photographLabel, strings.photoLoadFailed)
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = strings.backToComplaintIdButton,
            enabled = true,
            loading = false,
            onClick = onBackToResult
        )
        TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
            Text(strings.backToHomeLower, color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AiVerificationCard(
    isAnalyzing: Boolean,
    result: VerificationResult?,
    hasConfirmed: Boolean,
    enabled: Boolean,
    strings: CitizenStrings,
    onVerifyClick: () -> Unit,
    onConfirmChanged: (Boolean) -> Unit
) {
    val badgeColor = when (result?.status) {
        RelevanceStatus.RELEVANT -> Color(0xFF1E9E6A)
        RelevanceStatus.NOT_RELEVANT -> ErrorRed
        RelevanceStatus.UNCERTAIN -> Color(0xFFD4A52D)
        null -> Teal
    }
    val badgeLabel = when (result?.status) {
        RelevanceStatus.RELEVANT -> strings.aiVerifiedBadge
        RelevanceStatus.NOT_RELEVANT -> strings.aiNotRelevantBadge
        RelevanceStatus.UNCERTAIN -> strings.aiNeedsReviewBadge
        null -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    strings.aiVerificationHeader,
                    color = Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                if (badgeLabel != null && !isAnalyzing) {
                    Text(
                        badgeLabel,
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            when {
                isAnalyzing -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Teal,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(strings.aiAnalyzingPhoto, color = Ink, fontSize = 13.sp)
                    }
                }

                result == null -> {
                    OutlinedButton(
                        onClick = onVerifyClick,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.aiVerifyPhotoButton, color = Navy, fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    Text(
                        result.explanation,
                        color = if (result.status == RelevanceStatus.NOT_RELEVANT) ErrorRed else Ink,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(10.dp))

                    if (!result.modelUnavailable) {
                        val confidencePercent = (result.confidence * 100).toInt().coerceIn(0, 100)
                        DetailRow(strings.aiRelevanceConfidenceLabel, "$confidencePercent%")
                        DetailRow(strings.aiDetectedIssueLabel, result.detectedIssue)

                        if (result.detectedLabels.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                strings.aiVisualLabelsHeader.uppercase(Locale.getDefault()),
                                color = Teal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                result.detectedLabels.joinToString(", ") {
                                    "${it.text} (${(it.confidence * 100).toInt()}%)"
                                },
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    DetailRow(strings.aiSuggestedCategoryLabel, strings.categoryLabel(result.suggestedCategory))
                    DetailRow(strings.aiRecommendedPriorityLabel, strings.priorityLabel(result.recommendedPriority))

                    if (result.status == RelevanceStatus.UNCERTAIN) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            strings.aiNeedsReviewAdminNote,
                            color = Color(0xFF9A7210),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (result.status != RelevanceStatus.NOT_RELEVANT) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = enabled) { onConfirmChanged(!hasConfirmed) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = hasConfirmed,
                                onCheckedChange = onConfirmChanged,
                                enabled = enabled,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Teal,
                                    uncheckedColor = Muted
                                )
                            )
                            Text(
                                strings.aiConfirmSuggestionsLabel,
                                color = Ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onVerifyClick,
                            enabled = enabled,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.aiVerifyPhotoButton, color = Navy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCard(eyebrow: String, title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Navy, NavyLight, Color(0xFF07566A))))
            .padding(21.dp)
    ) {
        Column {
            Text(
                eyebrow,
                color = Cyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                title,
                color = Color.White,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = Color(0xFFB8CADB), fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = if (selected) Navy else Color.White
    val content = if (selected) Cyan else Ink
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .border(1.dp, if (selected) Navy else CardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = content,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyPhoto(
    reading: Boolean = false,
    emptyText: String = "No photo selected",
    isError: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, if (isError) ErrorRed else CardBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (reading) {
            CircularProgressIndicator(color = Teal, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(emptyText, color = Muted, fontSize = 13.sp)
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ComplaintPhoto(
    model: String,
    contentDescription: String,
    failedText: String = "Photo could not be shown."
) {
    val context = LocalContext.current
    val photo by produceState(PhotoResult(), model) {
        value = withContext(Dispatchers.IO) {
            val bitmap = ComplaintImages.loadDisplayBitmap(context, model, 900)
            PhotoResult(bitmap = bitmap, failed = bitmap == null)
        }
    }
    val bitmap = photo.bitmap
    when {
        bitmap != null -> {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }
        photo.failed -> {
            Text(failedText, color = Muted, fontSize = 12.sp)
        }
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Teal, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            }
        }
    }
}

private data class PhotoResult(
    val bitmap: Bitmap? = null,
    val failed: Boolean = false
)

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label.uppercase(Locale.getDefault()), color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Spacer(Modifier.height(2.dp))
        Text(value.ifBlank { "—" }, color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(message, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun MessageCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2))
    ) {
        Text(
            message,
            color = ErrorRed,
            fontSize = 13.sp,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun NoticeCard(message: String, dismissLabel: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F7F2))
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(message, color = Navy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = Teal, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cyan,
            contentColor = Navy,
            disabledContainerColor = Cyan.copy(alpha = 0.45f),
            disabledContentColor = Navy
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = Navy,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
        }
    }
}

@Composable
private fun PrioritySelectionCard(
    priority: ComplaintPriority,
    strings: CitizenStrings,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) priority.color else CardBorder
    val containerColor = if (selected) priority.color.copy(alpha = 0.08f) else Color.White
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(priority.color)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.priorityLabel(priority),
                    color = if (selected) priority.color else Navy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.priorityDescription(priority),
                    color = if (selected) Ink else Muted,
                    fontSize = 12.sp
                )
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
                colors = RadioButtonDefaults.colors(
                    selectedColor = priority.color,
                    unselectedColor = Muted
                )
            )
        }
    }
}

@Composable
private fun complaintFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
    disabledTextColor = Ink,
    focusedLabelColor = Navy,
    unfocusedLabelColor = Muted,
    focusedBorderColor = Teal,
    unfocusedBorderColor = CardBorder,
    cursorColor = Teal,
    errorTextColor = Ink,
    errorLabelColor = ErrorRed,
    errorBorderColor = ErrorRed,
    errorCursorColor = ErrorRed,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color.White,
    errorContainerColor = Color.White
)

private fun formatCoordinates(latitude: Double?, longitude: Double?, notDetectedText: String = "Not detected"): String {
    if (latitude == null || longitude == null) {
        return notDetectedText
    }
    return String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
}

private fun formatWhen(millis: Long, justNowText: String = "Just now"): String {
    if (millis <= 0L) {
        return justNowText
    }
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}
