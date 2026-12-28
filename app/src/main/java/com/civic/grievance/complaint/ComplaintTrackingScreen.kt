package com.civic.grievance.complaint

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.admin.FullScreenPhotoDialog
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.citizenStrings
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.CardBorder
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.NavyLight
import com.civic.grievance.ui.theme.SurfaceWhite
import com.civic.grievance.ui.theme.Teal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val StatusPendingColor = Color(0xFFD4A52D)
private val StatusInProgressColor = Teal
private val StatusResolvedColor = Color(0xFF1E9E6A)

@Composable
fun ComplaintTrackingScreen(
    complaintId: String,
    onBack: () -> Unit
) {
    val repository = remember { GrievanceRepository() }
    val context = LocalContext.current
    val strings = citizenStrings()

    var complaint by remember(complaintId) { mutableStateOf<Complaint?>(null) }
    var history by remember(complaintId) { mutableStateOf<List<ComplaintStatusUpdate>>(emptyList()) }
    var loading by remember(complaintId) { mutableStateOf(true) }
    var error by remember(complaintId) { mutableStateOf<String?>(null) }
    var historyError by remember(complaintId) { mutableStateOf<String?>(null) }
    var notFound by remember(complaintId) { mutableStateOf(false) }
    var retryKey by remember(complaintId) { mutableIntStateOf(0) }
    var copied by remember(complaintId) { mutableStateOf(false) }
    var fullScreenPhotoUrl by remember(complaintId) { mutableStateOf<String?>(null) }

    LaunchedEffect(complaintId, retryKey) {
        if (complaintId.isBlank()) {
            loading = false
            notFound = true
            return@LaunchedEffect
        }
        loading = true
        error = null
        notFound = false
        repository.observeOwnComplaint(complaintId)
            .catch { failure ->
                error = failure.message ?: strings.loadComplaintDetailsFailed
                loading = false
            }
            .collect { latest ->
                complaint = latest
                notFound = latest == null
                loading = false
            }
    }

    LaunchedEffect(complaintId, retryKey) {
        if (complaintId.isBlank()) {
            return@LaunchedEffect
        }
        historyError = null
        repository.observeComplaintHistory(complaintId)
            .catch { failure ->
                historyError = failure.message ?: strings.loadHistoryFailed
            }
            .collect { entries ->
                history = entries
                historyError = null
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.back,
                    tint = Navy
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    strings.trackComplaintTitle,
                    color = Navy,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    complaintId.ifBlank { strings.complaintDetailsFallback },
                    color = Muted,
                    fontSize = 12.sp
                )
            }
            if (!loading && error == null && !notFound) {
                Row(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE1F7F2))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Teal)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        strings.live,
                        color = Teal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Teal)
                }
            }

            error != null -> {
                TrackingMessageState(
                    title = strings.unableToLoadComplaint,
                    body = error.orEmpty(),
                    buttonText = strings.tryAgain,
                    onAction = { retryKey += 1 }
                )
            }

            notFound || complaint == null -> {
                TrackingMessageState(
                    title = strings.complaintNotFoundTitle,
                    body = strings.complaintNotFoundBody,
                    buttonText = strings.backToMyIssues,
                    onAction = onBack
                )
            }

            else -> {
                val activeComplaint = complaint!!
                val timelineEntries = remember(activeComplaint, history) {
                    if (history.isNotEmpty()) {
                        history
                    } else {
                        buildFallbackTimeline(activeComplaint)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(6.dp))

                    TrackingHeroCard(
                        complaint = activeComplaint,
                        strings = strings,
                        copied = copied,
                        onCopyId = {
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("Complaint ID", activeComplaint.complaintId)
                            )
                            copied = true
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    // 3-Step Visual Progress Stepper
                    StatusProgressCard(currentStatus = activeComplaint.status, strings = strings)

                    // Highlighted latest admin response when present
                    if (activeComplaint.adminResponse.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        AdminResponseCard(
                            response = activeComplaint.adminResponse,
                            updatedAtMillis = activeComplaint.updatedAtMillis,
                            department = activeComplaint.assignedDepartment,
                            strings = strings
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Visual Timestamped Timeline
                    TimelineCard(
                        entries = timelineEntries,
                        usingFallback = history.isEmpty(),
                        historyError = historyError,
                        strings = strings
                    )

                    Spacer(Modifier.height(16.dp))

                    // Complaint Metadata
                    ComplaintDetailsCard(activeComplaint, strings)

                    // Location Card
                    if (activeComplaint.address.isNotBlank() ||
                        (activeComplaint.latitude != null && activeComplaint.longitude != null)
                    ) {
                        Spacer(Modifier.height(16.dp))
                        LocationCard(
                            address = activeComplaint.address,
                            latitude = activeComplaint.latitude,
                            longitude = activeComplaint.longitude,
                            strings = strings,
                            onOpenMap = {
                                val lat = activeComplaint.latitude
                                val lng = activeComplaint.longitude
                                if (lat != null && lng != null) {
                                    val mapUri = Uri.parse(
                                        "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
                                    )
                                    context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                                }
                            }
                        )
                    }

                    // Before Resolution Photo Card
                    activeComplaint.imageUrl?.let { imageUrl ->
                        Spacer(Modifier.height(16.dp))
                        PhotoCard(
                            title = strings.beforeResolutionHeader,
                            badgeLabel = strings.beforeResolutionBadge,
                            badgeColor = NavyLight,
                            imageUrl = imageUrl,
                            strings = strings,
                            onClick = { fullScreenPhotoUrl = imageUrl }
                        )
                    }

                    // After Resolution Photo Card
                    activeComplaint.resolutionImageUrl?.let { resolutionUrl ->
                        Spacer(Modifier.height(16.dp))
                        PhotoCard(
                            title = strings.afterResolutionHeader,
                            badgeLabel = strings.afterResolutionBadge,
                            badgeColor = Color(0xFF1E9E6A),
                            imageUrl = resolutionUrl,
                            strings = strings,
                            onClick = { fullScreenPhotoUrl = resolutionUrl }
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    fullScreenPhotoUrl?.let { imageUrl ->
        FullScreenPhotoDialog(
            imageUrl = imageUrl,
            onDismiss = { fullScreenPhotoUrl = null }
        )
    }
}

@Composable
private fun TrackingHeroCard(
    complaint: Complaint,
    strings: CitizenStrings,
    copied: Boolean,
    onCopyId: () -> Unit
) {
    val priority = ComplaintPriority.fromString(complaint.priority)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Navy, NavyLight, Color(0xFF07566A))))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        complaint.complaintId,
                        color = Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    IconButton(
                        onClick = onCopyId,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = strings.copyComplaintId,
                            tint = Cyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PriorityBadge(
                        priority = priority,
                        onDark = true,
                        label = strings.priorityLabel(priority)
                    )
                    TrackingStatusPill(
                        status = complaint.status,
                        strings = strings,
                        onDark = true
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                complaint.title.ifBlank {
                    if (complaint.category.isNotBlank()) strings.categoryLabelFromRaw(complaint.category)
                    else strings.complaintFallbackTitle
                },
                color = Color.White,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                (if (complaint.category.isNotBlank()) strings.categoryLabelFromRaw(complaint.category) else strings.generalCategory) +
                    if (complaint.assignedDepartment.isNotBlank()) {
                        "  •  ${strings.departmentLabel(complaint.assignedDepartment)}"
                    } else {
                        ""
                    },
                color = Color(0xFFB8CADB),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "${strings.lastUpdatedPrefix} ${formatTrackingTimestamp(complaint.updatedAtMillis.takeIf { it > 0L } ?: complaint.submittedAtMillis, strings.dateUnavailable)}",
                color = Color(0xFFD5E4F1),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StatusProgressCard(currentStatus: String, strings: CitizenStrings) {
    val steps = ComplaintStatus.ALL
    val currentIndex = steps.indexOf(currentStatus).let { if (it == -1) 0 else it }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                strings.resolutionProgressHeader,
                color = Teal,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, label ->
                    val completed = index < currentIndex || (index == currentIndex && label == ComplaintStatus.RESOLVED)
                    val active = index == currentIndex
                    val color = when {
                        completed || active -> statusAccentColor(label)
                        else -> CardBorder
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .background(
                                        when {
                                            index == 0 -> Color.Transparent
                                            index <= currentIndex -> statusAccentColor(steps[index])
                                            else -> CardBorder
                                        }
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (completed || active) color else SurfaceWhite)
                                    .border(
                                        width = 2.dp,
                                        color = color,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    completed -> Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    active -> Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    else -> Text(
                                        "${index + 1}",
                                        color = Muted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .background(
                                        when {
                                            index == steps.lastIndex -> Color.Transparent
                                            index < currentIndex -> statusAccentColor(steps[index + 1])
                                            else -> CardBorder
                                        }
                                    )
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            strings.statusLabel(label),
                            color = if (active || completed) Ink else Muted,
                            fontSize = 11.sp,
                            fontWeight = if (active || completed) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminResponseCard(
    response: String,
    updatedAtMillis: Long,
    department: String,
    strings: CitizenStrings
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE9FAF7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Teal.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        tint = Teal,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.latestAdminResponseHeader,
                        color = Teal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                    if (department.isNotBlank()) {
                        Text(
                            strings.departmentLabel(department),
                            color = Navy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                response,
                color = Ink,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            if (updatedAtMillis > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    formatTrackingTimestamp(updatedAtMillis, strings.dateUnavailable),
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun TimelineCard(
    entries: List<ComplaintStatusUpdate>,
    usingFallback: Boolean,
    historyError: String?,
    strings: CitizenStrings
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                strings.statusTimelineHeader,
                color = Teal,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                strings.statusTimelineSubtitle,
                color = Muted,
                fontSize = 12.sp
            )

            historyError?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it,
                    color = Color(0xFFC4374A),
                    fontSize = 12.sp
                )
            }

            if (usingFallback && historyError == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.showingRecordedTimestamps,
                    color = Muted,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Show oldest -> newest so citizens follow the journey chronologically
            entries.forEachIndexed { index, entry ->
                TimelineRow(
                    entry = entry,
                    isFirst = index == 0,
                    isLast = index == entries.lastIndex,
                    strings = strings
                )
            }
        }
    }
}

@Composable
private fun TimelineRow(
    entry: ComplaintStatusUpdate,
    isFirst: Boolean,
    isLast: Boolean,
    strings: CitizenStrings
) {
    val accent = statusAccentColor(entry.status)
    val actorLabel = when (entry.updatedByRole) {
        GrievanceRepository.ROLE_ADMIN,
        GrievanceRepository.ROLE_SUPER_ADMIN -> strings.updatedByAdmin
        GrievanceRepository.ROLE_CITIZEN -> strings.submittedByCitizen
        else -> if (entry.adminUserId.isNotBlank()) strings.updatedByAdmin else strings.complaintSubmittedActor
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Vertical timeline rail + node
        Column(
            modifier = Modifier.width(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(6.dp)
                    .background(if (isFirst) Color.Transparent else CardBorder)
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isLast) 1f else 0.22f))
                    .border(2.dp, accent, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isLast) Color.Transparent else CardBorder)
            )
        }

        Spacer(Modifier.width(12.dp))

        // Timeline content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrackingStatusPill(status = entry.status, strings = strings, onDark = false)
                Spacer(Modifier.width(8.dp))
                if (isLast) {
                    Text(
                        strings.currentBadge,
                        color = Teal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    formatTrackingTimestamp(entry.timestampMillis, strings.dateUnavailable),
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                actorLabel + if (entry.assignedDepartment.isNotBlank()) {
                    " • ${strings.departmentLabel(entry.assignedDepartment)}"
                } else {
                    ""
                },
                color = Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (entry.adminResponse.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Background)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        entry.adminResponse,
                        color = Ink,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ComplaintDetailsCard(complaint: Complaint, strings: CitizenStrings) {
    val priority = ComplaintPriority.fromString(complaint.priority)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                strings.complaintDetailsHeader,
                color = Teal,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(12.dp))
            TrackingInfoRow(strings.detailDescription, complaint.description.ifBlank { strings.noDescriptionProvided })
            HorizontalDivider(color = Color(0xFFEEF3F8), modifier = Modifier.padding(vertical = 10.dp))
            TrackingInfoRow(strings.detailCategory, strings.categoryLabelFromRaw(complaint.category))
            HorizontalDivider(color = Color(0xFFEEF3F8), modifier = Modifier.padding(vertical = 10.dp))
            TrackingInfoRow(strings.assignedDepartmentLabel, strings.departmentLabel(complaint.assignedDepartment))
            HorizontalDivider(color = Color(0xFFEEF3F8), modifier = Modifier.padding(vertical = 10.dp))
            TrackingInfoRow(strings.detailPriority, strings.priorityLabel(priority))
            HorizontalDivider(color = Color(0xFFEEF3F8), modifier = Modifier.padding(vertical = 10.dp))
            TrackingInfoRow(strings.submittedOnLabel, formatTrackingTimestamp(complaint.submittedAtMillis, strings.dateUnavailable))
        }
    }
}

@Composable
private fun LocationCard(
    address: String,
    latitude: Double?,
    longitude: Double?,
    strings: CitizenStrings,
    onOpenMap: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = Teal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    strings.locationDetailsHeader,
                    color = Teal,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            if (address.isNotBlank()) {
                Text(address, color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
            }
            if (latitude != null && longitude != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    String.format(Locale.US, "%.5f, %.5f", latitude, longitude),
                    color = Muted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenMap,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.viewLocationOnMap, color = Navy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(
    title: String,
    badgeLabel: String,
    badgeColor: Color,
    imageUrl: String,
    strings: CitizenStrings,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val photoState by produceState<TrackingPhotoResult>(TrackingPhotoResult(), imageUrl) {
        value = withContext(Dispatchers.IO) {
            val bitmap = ComplaintImages.loadDisplayBitmap(context, imageUrl, 900)
            TrackingPhotoResult(bitmap = bitmap, failed = bitmap == null)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        title,
                        color = Teal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        badgeLabel,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (photoState.bitmap != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onClick)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = "Zoom photo",
                            tint = Teal,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            strings.tapToZoom,
                            color = Teal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                photoState.bitmap != null -> {
                    Image(
                        bitmap = photoState.bitmap!!.asImageBitmap(),
                        contentDescription = badgeLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onClick),
                        contentScale = ContentScale.Crop
                    )
                }

                photoState.failed -> {
                    Text(
                        strings.complaintPhotoLoadFailed,
                        color = Muted,
                        fontSize = 13.sp
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Teal,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class TrackingPhotoResult(
    val bitmap: Bitmap? = null,
    val failed: Boolean = false
)

@Composable
private fun TrackingInfoRow(label: String, value: String) {
    Column {
        Text(
            label.uppercase(Locale.getDefault()),
            color = Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            color = Ink,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun TrackingStatusPill(status: String, strings: CitizenStrings, onDark: Boolean) {
    val rawLabel = status.ifBlank { ComplaintStatus.PENDING }
    val color = statusAccentColor(rawLabel)
    val bg = if (onDark) color.copy(alpha = 0.24f) else color.copy(alpha = 0.12f)
    val fg = if (onDark) Color.White else color
    Text(
        strings.statusLabel(rawLabel),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun TrackingMessageState(
    title: String,
    body: String,
    buttonText: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            title,
            color = Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            body,
            color = Muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(containerColor = Teal),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(buttonText, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

private fun buildFallbackTimeline(complaint: Complaint): List<ComplaintStatusUpdate> {
    val items = mutableListOf<ComplaintStatusUpdate>()
    items += ComplaintStatusUpdate(
        historyId = GrievanceRepository.INITIAL_HISTORY_DOC_ID,
        status = ComplaintStatus.PENDING,
        adminResponse = "",
        timestampMillis = complaint.submittedAtMillis,
        updatedBy = complaint.userId,
        updatedByRole = GrievanceRepository.ROLE_CITIZEN,
        assignedDepartment = complaint.assignedDepartment
    )
    if (complaint.status != ComplaintStatus.PENDING || complaint.adminResponse.isNotBlank()) {
        items += ComplaintStatusUpdate(
            historyId = "latest",
            status = complaint.status,
            adminResponse = complaint.adminResponse,
            timestampMillis = complaint.updatedAtMillis.takeIf { it > 0L } ?: complaint.submittedAtMillis,
            updatedByRole = GrievanceRepository.ROLE_ADMIN,
            assignedDepartment = complaint.assignedDepartment
        )
    }
    return items
}

private fun statusAccentColor(status: String): Color = when (status) {
    ComplaintStatus.RESOLVED -> StatusResolvedColor
    ComplaintStatus.IN_PROGRESS -> StatusInProgressColor
    ComplaintStatus.PENDING -> StatusPendingColor
    else -> Muted
}

private fun formatTrackingTimestamp(millis: Long, unavailableText: String = "Date unavailable"): String {
    if (millis <= 0L) {
        return unavailableText
    }
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}
