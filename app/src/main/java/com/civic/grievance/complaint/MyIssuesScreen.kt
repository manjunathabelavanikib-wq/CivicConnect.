package com.civic.grievance.complaint

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.citizenStrings
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.Teal
import kotlinx.coroutines.flow.catch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyIssuesScreen(
    onBack: () -> Unit,
    onComplaintClick: (String) -> Unit = {}
) {
    val strings = citizenStrings()
    val repository = remember { GrievanceRepository() }
    var complaints by remember { mutableStateOf<List<Complaint>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(retryKey) {
        loading = true
        error = null
        repository.observeMyComplaints()
            .catch { failure ->
                complaints = emptyList()
                error = failure.message ?: strings.loadComplaintsFailed
                loading = false
            }
            .collect { latest ->
                complaints = latest
                error = null
                loading = false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
    ) {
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
                    strings.myIssuesTitle,
                    color = Navy,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    strings.myIssuesSubtitle,
                    color = Muted,
                    fontSize = 12.sp
                )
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        error.orEmpty(),
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { retryKey += 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.tryAgain, color = Color.White)
                    }
                }
            }

            complaints.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFE5F7F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Assignment,
                            contentDescription = null,
                            tint = Teal,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        strings.noComplaintsYet,
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        strings.noComplaintsSubtitle,
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(Modifier.height(4.dp)) }
                    items(complaints, key = { it.complaintId }) { complaint ->
                        ComplaintIssueCard(
                            complaint = complaint,
                            strings = strings,
                            onClick = {
                                if (complaint.complaintId.isNotBlank()) {
                                    onComplaintClick(complaint.complaintId)
                                }
                            }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ComplaintIssueCard(
    complaint: Complaint,
    strings: CitizenStrings,
    onClick: () -> Unit
) {
    val priority = remember(complaint.priority) {
        ComplaintPriority.fromString(complaint.priority)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    complaint.complaintId.ifBlank { strings.unknownId },
                    modifier = Modifier.weight(1f),
                    color = Navy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                PriorityBadge(
                    priority = priority,
                    label = strings.priorityLabel(priority)
                )
                StatusPill(complaint.status, strings)
            }
            Spacer(Modifier.height(10.dp))
            if (complaint.title.isNotBlank()) {
                Text(
                    complaint.title,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                strings.categoryLabelFromRaw(complaint.category),
                color = Teal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                complaint.description.ifBlank { strings.noDescription },
                color = Ink,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (complaint.adminResponse.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.adminResponseAvailable,
                    color = Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatSubmittedDate(complaint.submittedAtMillis, strings.dateUnavailable),
                    modifier = Modifier.weight(1f),
                    color = Muted,
                    fontSize = 11.sp
                )
                Text(
                    strings.trackArrow,
                    color = Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatusPill(status: String, strings: CitizenStrings) {
    val rawLabel = status.ifBlank { "Pending" }
    val color = when (rawLabel) {
        "Resolved" -> Color(0xFF1E9E6A)
        "In Progress" -> Teal
        "Pending" -> Color(0xFFD4A52D)
        else -> Muted
    }
    Text(
        strings.statusLabel(rawLabel),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

private fun formatSubmittedDate(millis: Long, unavailableText: String): String {
    if (millis <= 0L) {
        return unavailableText
    }
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}
