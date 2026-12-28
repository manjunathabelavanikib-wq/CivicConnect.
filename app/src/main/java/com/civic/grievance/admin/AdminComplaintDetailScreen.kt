package com.civic.grievance.admin

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.civic.grievance.complaint.Complaint
import com.civic.grievance.complaint.ComplaintImages
import com.civic.grievance.complaint.ComplaintPriority
import com.civic.grievance.complaint.ComplaintStatus
import com.civic.grievance.complaint.ComplaintStatusUpdate
import com.civic.grievance.complaint.GrievanceRepository
import com.civic.grievance.complaint.PriorityBadge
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminComplaintDetailScreen(
    complaint: Complaint,
    repository: GrievanceRepository,
    onBack: () -> Unit,
    onManageComplaint: (Complaint) -> Unit,
    onOpenPhotoFullScreen: (String) -> Unit
) {
    val context = LocalContext.current
    val priority = remember(complaint.priority) {
        ComplaintPriority.fromString(complaint.priority)
    }
    var history by remember(complaint.complaintId) { mutableStateOf<List<ComplaintStatusUpdate>>(emptyList()) }
    var historyLoading by remember(complaint.complaintId) { mutableStateOf(true) }
    var historyError by remember(complaint.complaintId) { mutableStateOf<String?>(null) }

    LaunchedEffect(complaint.complaintId) {
        historyLoading = true
        historyError = null
        repository.observeComplaintHistory(complaint.complaintId)
            .catch { error ->
                historyError = error.message ?: "Could not load status history."
                historyLoading = false
            }
            .collect { entries ->
                history = entries
                historyError = null
                historyLoading = false
            }
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Complaint Details",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { onManageComplaint(complaint) }) {
                        Text("Manage", color = Cyan, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero summary card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Navy, NavyLight, Color(0xFF07566A))))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = complaint.complaintId,
                                color = Cyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PriorityBadge(
                                    priority = priority,
                                    onDark = true
                                )
                                AdminStatusBadge(status = complaint.status, onDark = true)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = complaint.title.ifBlank { complaint.category.ifBlank { "Complaint" } },
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = listOfNotNull(
                                complaint.category.takeIf { it.isNotBlank() },
                                complaint.assignedDepartment.takeIf { it.isNotBlank() }
                            ).joinToString("  •  ").ifBlank { "Uncategorized" },
                            color = Color(0xFFB8CADB),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Details Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "COMPLAINT DETAILS",
                            color = Teal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )

                        AdminDetailRow(
                            label = "Description",
                            value = complaint.description.ifBlank { "No description provided." }
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Category",
                            value = complaint.category.ifBlank { "Uncategorized" }
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Assigned Department",
                            value = complaint.assignedDepartment.ifBlank { "Unassigned" }
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Current Status",
                            value = complaint.status.ifBlank { ComplaintStatus.PENDING }
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Priority",
                            value = priority.label
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Submitted On",
                            value = formatAdminTimestamp(complaint.submittedAtMillis)
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Last Updated",
                            value = formatAdminTimestamp(complaint.updatedAtMillis)
                        )
                        HorizontalDivider(color = CardBorder)
                        AdminDetailRow(
                            label = "Admin Response",
                            value = complaint.adminResponse.ifBlank { "No admin response yet." }
                        )
                    }
                }
            }

            // Location Card
            if (complaint.address.isNotBlank() ||
                (complaint.latitude != null && complaint.longitude != null)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Teal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "CITIZEN LOCATION",
                                    color = Teal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                            }

                            if (complaint.address.isNotBlank()) {
                                Text(
                                    text = complaint.address,
                                    color = Ink,
                                    fontSize = 14.sp
                                )
                            }

                            if (complaint.latitude != null && complaint.longitude != null) {
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Coordinates: %.5f, %.5f",
                                        complaint.latitude,
                                        complaint.longitude
                                    ),
                                    color = Muted,
                                    fontSize = 12.sp
                                )
                                OutlinedButton(
                                    onClick = {
                                        val mapUri = Uri.parse(
                                            "https://www.google.com/maps/search/?api=1&query=${complaint.latitude},${complaint.longitude}"
                                        )
                                        context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                                    },
                                    border = BorderStroke(1.dp, Teal)
                                ) {
                                    Text("View Location on Map", color = Teal)
                                }
                            }
                        }
                    }
                }
            }

            // Before Resolution Photo Card
            complaint.imageUrl?.let { imageUrl ->
                item {
                    AdminLabeledPhotoCard(
                        eyebrow = "BEFORE RESOLUTION",
                        badgeLabel = "Before Resolution",
                        badgeColor = NavyLight,
                        imageUrl = imageUrl,
                        onOpenPhotoFullScreen = onOpenPhotoFullScreen,
                        onOpenInBrowser = if (ComplaintImages.isHttpUrl(imageUrl)) {
                            {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(imageUrl))
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }

            // After Resolution Photo Card
            complaint.resolutionImageUrl?.let { resolutionUrl ->
                item {
                    AdminLabeledPhotoCard(
                        eyebrow = "AFTER RESOLUTION",
                        badgeLabel = "After Resolution",
                        badgeColor = Color(0xFF1E9E6A),
                        imageUrl = resolutionUrl,
                        onOpenPhotoFullScreen = onOpenPhotoFullScreen,
                        onOpenInBrowser = if (ComplaintImages.isHttpUrl(resolutionUrl)) {
                            {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(resolutionUrl))
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }

            // Status History Timeline Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "STATUS HISTORY TIMELINE",
                            color = Teal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )

                        when {
                            historyLoading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Teal,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }

                            historyError != null -> {
                                Text(
                                    text = historyError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }

                            history.isEmpty() -> {
                                Text(
                                    text = "No status history available for this complaint yet.",
                                    color = Muted,
                                    fontSize = 13.sp
                                )
                            }

                            else -> {
                                history.forEachIndexed { index, entry ->
                                    AdminTimelineEntryRow(
                                        entry = entry,
                                        isLast = index == history.lastIndex
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onManageComplaint(complaint) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Manage Complaint",
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminDetailRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            color = Ink,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun AdminStatusBadge(
    status: String,
    onDark: Boolean = false
) {
    val label = status.ifBlank { ComplaintStatus.PENDING }
    val color = when (label) {
        ComplaintStatus.RESOLVED -> Color(0xFF1E9E6A)
        ComplaintStatus.IN_PROGRESS -> Teal
        ComplaintStatus.PENDING -> Color(0xFFD4A52D)
        else -> Muted
    }
    Text(
        text = label,
        color = if (onDark) Color.White else color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (onDark) color.copy(alpha = 0.85f) else color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun AdminTimelineEntryRow(
    entry: ComplaintStatusUpdate,
    isLast: Boolean
) {
    val dotColor = when (entry.status) {
        ComplaintStatus.RESOLVED -> Color(0xFF1E9E6A)
        ComplaintStatus.IN_PROGRESS -> Teal
        else -> Color(0xFFD4A52D)
    }
    val actorLabel = when (entry.updatedByRole.lowercase(Locale.US)) {
        "citizen" -> "Citizen"
        "super_admin" -> "Super Admin"
        "admin" -> "Admin"
        else -> entry.updatedByRole.ifBlank {
            if (entry.adminUserId.isNotBlank()) "Admin" else "System"
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(52.dp)
                        .background(CardBorder)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminStatusBadge(status = entry.status)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = formatAdminTimestamp(entry.timestampMillis),
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = buildString {
                    append("Updated by: ")
                    append(actorLabel)
                    if (entry.assignedDepartment.isNotBlank()) {
                        append("  •  ")
                        append(entry.assignedDepartment)
                    }
                },
                color = Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (entry.adminResponse.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Background)
                        .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = entry.adminResponse,
                        color = Ink,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminLabeledPhotoCard(
    eyebrow: String,
    badgeLabel: String,
    badgeColor: Color,
    imageUrl: String,
    onOpenPhotoFullScreen: (String) -> Unit,
    onOpenInBrowser: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        text = eyebrow,
                        color = Teal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = badgeLabel,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onOpenPhotoFullScreen(imageUrl) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = "Zoom photo",
                        tint = Teal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Tap to zoom",
                        color = Teal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AdminComplaintPhotoPreview(
                imageUrl = imageUrl,
                onClick = { onOpenPhotoFullScreen(imageUrl) }
            )

            onOpenInBrowser?.let { openInBrowser ->
                TextButton(
                    onClick = openInBrowser,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Open Photo in Browser", color = Teal)
                }
            }
        }
    }
}

@Composable
private fun AdminComplaintPhotoPreview(
    imageUrl: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val photo by produceState<DetailPhotoResult>(DetailPhotoResult(), imageUrl) {
        value = withContext(Dispatchers.IO) {
            val bitmap = ComplaintImages.loadDisplayBitmap(context, imageUrl, 1200)
            DetailPhotoResult(bitmap = bitmap, failed = bitmap == null)
        }
    }

    when {
        photo.bitmap != null -> {
            Image(
                bitmap = photo.bitmap!!.asImageBitmap(),
                contentDescription = "Complaint photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onClick),
                contentScale = ContentScale.Crop
            )
        }

        photo.failed -> {
            Text(
                text = "Complaint photo could not be loaded or is unreadable.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }

        else -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Teal,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val photo by produceState<DetailPhotoResult>(DetailPhotoResult(), imageUrl) {
        value = withContext(Dispatchers.IO) {
            val bitmap = ComplaintImages.loadDisplayBitmap(context, imageUrl, 1800)
            DetailPhotoResult(bitmap = bitmap, failed = bitmap == null)
        }
    }

    var scale by remember(imageUrl) { mutableFloatStateOf(1f) }
    var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            when {
                photo.bitmap != null -> {
                    Image(
                        bitmap = photo.bitmap!!.asImageBitmap(),
                        contentDescription = "Full-screen complaint photo",
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(imageUrl) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                                    scale = newScale
                                    offset = if (newScale > 1f) {
                                        offset + pan
                                    } else {
                                        Offset.Zero
                                    }
                                }
                            }
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            ),
                        contentScale = ContentScale.Fit
                    )
                }

                photo.failed -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Photo could not be loaded.",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal)
                        ) {
                            Text("Close", color = Color.White)
                        }
                    }
                }

                else -> {
                    CircularProgressIndicator(
                        color = Cyan,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Navy.copy(alpha = 0.75f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close full-screen photo",
                    tint = Color.White
                )
            }

            if (photo.bitmap != null) {
                Text(
                    text = if (scale > 1.05f) {
                        String.format(Locale.US, "Zoom %.1fx • Drag to pan", scale)
                    } else {
                        "Pinch to zoom • Drag to pan"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Navy.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private data class DetailPhotoResult(
    val bitmap: Bitmap? = null,
    val failed: Boolean = false
)

private fun formatAdminTimestamp(millis: Long): String {
    if (millis <= 0L) {
        return "Unavailable"
    }
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}
