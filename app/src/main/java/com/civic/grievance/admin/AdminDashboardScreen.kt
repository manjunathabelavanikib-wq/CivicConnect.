package com.civic.grievance.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.complaint.Complaint
import com.civic.grievance.complaint.ComplaintCategory
import com.civic.grievance.complaint.ComplaintImages
import com.civic.grievance.complaint.ComplaintPriority
import com.civic.grievance.complaint.ComplaintStatus
import com.civic.grievance.complaint.GrievanceRepository
import com.civic.grievance.complaint.PriorityBadge
import com.civic.grievance.notifications.NotificationHelper
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.CardBorder
import com.civic.grievance.ui.theme.CivicDropdownDefaults
import com.civic.grievance.ui.theme.CivicDropdownMenuItem
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.NavyLight
import com.civic.grievance.ui.theme.SurfaceWhite
import com.civic.grievance.ui.theme.Teal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminStatusFilter(val label: String) {
    ALL_ACTIVE("All Active"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}

private enum class AdminSortOrder(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    PRIORITY_HIGHEST_FIRST("Priority: Critical First")
}

private const val ALL_DEPARTMENTS = "All Departments"
private const val ALL_CATEGORIES = "All Categories"
private const val ALL_PRIORITIES = "All Priorities"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    initialComplaintId: String? = null,
    onInitialComplaintConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { GrievanceRepository() }
    val scope = rememberCoroutineScope()

    var complaints by remember { mutableStateOf<List<Complaint>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var selectedComplaint by remember { mutableStateOf<Complaint?>(null) }
    var detailComplaintId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialComplaintId) {
        if (!initialComplaintId.isNullOrBlank()) {
            detailComplaintId = initialComplaintId
            onInitialComplaintConsumed()
        }
    }
    var fullScreenPhotoUrl by remember { mutableStateOf<String?>(null) }
    var response by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Pending") }
    var selectedAssignedDepartment by remember { mutableStateOf("") }
    var departmentDropdownExpanded by remember { mutableStateOf(false) }
    var resolutionPhotoUri by remember { mutableStateOf<String?>(null) }
    var isReadingResolutionPhoto by remember { mutableStateOf(false) }
    var keepExistingResolutionPhoto by remember { mutableStateOf(false) }
    var cameraCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var updating by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    fun openManageDialog(complaint: Complaint) {
        resolutionPhotoUri?.let { oldUri ->
            scope.launch(Dispatchers.IO) {
                ComplaintImages.deleteOwnedCopy(context, Uri.parse(oldUri))
            }
        }
        selectedComplaint = complaint
        selectedStatus = complaint.status
        selectedAssignedDepartment = complaint.assignedDepartment
        departmentDropdownExpanded = false
        resolutionPhotoUri = null
        isReadingResolutionPhoto = false
        keepExistingResolutionPhoto = !complaint.resolutionImageUrl.isNullOrBlank()
        response = complaint.adminResponse
        updateError = null
    }

    fun closeManageDialog() {
        resolutionPhotoUri?.let { oldUri ->
            scope.launch(Dispatchers.IO) {
                ComplaintImages.deleteOwnedCopy(context, Uri.parse(oldUri))
            }
        }
        resolutionPhotoUri = null
        isReadingResolutionPhoto = false
        keepExistingResolutionPhoto = false
        departmentDropdownExpanded = false
        selectedComplaint = null
        updateError = null
    }

    fun handleResolutionPhotoPicked(uri: Uri) {
        isReadingResolutionPhoto = true
        updateError = null
        scope.launch {
            try {
                val persisted = withContext(Dispatchers.IO) {
                    ComplaintImages.persistSelection(context, uri)
                }
                val previous = resolutionPhotoUri
                resolutionPhotoUri = persisted.toString()
                keepExistingResolutionPhoto = false
                isReadingResolutionPhoto = false
                if (!previous.isNullOrBlank() && previous != persisted.toString()) {
                    withContext(Dispatchers.IO) {
                        ComplaintImages.deleteOwnedCopy(context, Uri.parse(previous))
                    }
                }
            } catch (error: Exception) {
                isReadingResolutionPhoto = false
                updateError = error.message ?: "Could not read the selected photo."
            }
        }
    }

    val takeResolutionPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraCaptureUri?.let(::handleResolutionPhotoPicked)
        }
    }

    fun startResolutionCamera() {
        val uri = ComplaintImages.createCameraCaptureUri(context)
        cameraCaptureUri = uri
        takeResolutionPictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startResolutionCamera()
        } else {
            updateError = "Camera permission is required to take a resolution photo. You can also choose one from the gallery."
        }
    }

    val resolutionGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleResolutionPhotoPicked(uri)
        }
    }

    fun launchResolutionGallery() {
        resolutionGalleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun launchResolutionCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startResolutionCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(AdminStatusFilter.ALL_ACTIVE) }
    var selectedDepartment by remember { mutableStateOf(ALL_DEPARTMENTS) }
    var selectedCategory by remember { mutableStateOf(ALL_CATEGORIES) }
    var selectedPriority by remember { mutableStateOf(ALL_PRIORITIES) }
    var sortOrder by remember { mutableStateOf(AdminSortOrder.NEWEST_FIRST) }

    val totalCount = complaints.size
    val pendingCount = remember(complaints) {
        complaints.count { it.status == ComplaintStatus.PENDING }
    }
    val inProgressCount = remember(complaints) {
        complaints.count { it.status == ComplaintStatus.IN_PROGRESS }
    }
    val resolvedCount = remember(complaints) {
        complaints.count { it.status == ComplaintStatus.RESOLVED }
    }
    val activeCount = pendingCount + inProgressCount
    val priorityCounts = remember(complaints) {
        complaints.groupingBy { ComplaintPriority.fromString(it.priority) }.eachCount()
    }

    val departmentOptions = remember(complaints) {
        val known = ComplaintCategory.entries.map { it.department }
        val fromComplaints = complaints.mapNotNull { it.assignedDepartment.trim().takeIf(String::isNotEmpty) }
        listOf(ALL_DEPARTMENTS) + (known + fromComplaints).distinct().sorted()
    }

    val categoryOptions = remember(complaints) {
        val known = ComplaintCategory.entries.map { it.label }
        val fromComplaints = complaints.mapNotNull { it.category.trim().takeIf(String::isNotEmpty) }
        listOf(ALL_CATEGORIES) + (known + fromComplaints).distinct().sorted()
    }

    val priorityOptions = remember {
        listOf(ALL_PRIORITIES) + ComplaintPriority.entries.map { it.label }
    }

    val displayedComplaints = remember(
        complaints,
        searchQuery,
        statusFilter,
        selectedDepartment,
        selectedCategory,
        selectedPriority,
        sortOrder
    ) {
        val query = searchQuery.trim()
        val filtered = complaints.filter { complaint ->
            val matchesStatus = when (statusFilter) {
                AdminStatusFilter.ALL_ACTIVE -> complaint.status != ComplaintStatus.RESOLVED
                AdminStatusFilter.PENDING -> complaint.status == ComplaintStatus.PENDING
                AdminStatusFilter.IN_PROGRESS -> complaint.status == ComplaintStatus.IN_PROGRESS
                AdminStatusFilter.RESOLVED -> complaint.status == ComplaintStatus.RESOLVED
            }
            if (!matchesStatus) return@filter false

            if (selectedDepartment != ALL_DEPARTMENTS &&
                !complaint.assignedDepartment.equals(selectedDepartment, ignoreCase = true)
            ) {
                return@filter false
            }

            if (selectedCategory != ALL_CATEGORIES &&
                !complaint.category.equals(selectedCategory, ignoreCase = true)
            ) {
                return@filter false
            }

            if (selectedPriority != ALL_PRIORITIES) {
                val level = ComplaintPriority.fromString(complaint.priority)
                if (!level.label.equals(selectedPriority, ignoreCase = true)) {
                    return@filter false
                }
            }

            if (query.isNotEmpty()) {
                val matchesSearch = complaint.complaintId.contains(query, ignoreCase = true) ||
                    complaint.title.contains(query, ignoreCase = true) ||
                    complaint.description.contains(query, ignoreCase = true) ||
                    complaint.address.contains(query, ignoreCase = true)
                if (!matchesSearch) return@filter false
            }

            true
        }

        when (sortOrder) {
            AdminSortOrder.NEWEST_FIRST -> filtered.sortedByDescending { it.submittedAtMillis }
            AdminSortOrder.OLDEST_FIRST -> filtered.sortedBy { it.submittedAtMillis }
            AdminSortOrder.PRIORITY_HIGHEST_FIRST -> filtered.sortedWith(
                compareBy<Complaint> { ComplaintPriority.fromString(it.priority).sortRank }
                    .thenByDescending { it.submittedAtMillis }
            )
        }
    }

    LaunchedEffect(refreshKey) {
        loading = true
        error = null
        var baselineLoaded = false
        var knownIds = emptySet<String>()

        repository.observeAllComplaints()
            .catch { e ->
                Log.w("CivicNotify", "Admin complaint stream error", e)
                error = e.message ?: "Unable to load complaints."
                loading = false
            }
            .collect { latest ->
                val adminUid = repository.currentUserId().orEmpty()
                if (!baselineLoaded) {
                    knownIds = latest.map { it.complaintId }.toSet()
                    baselineLoaded = true
                    Log.d(
                        "CivicNotify",
                        "Admin listener baseline loaded for uid=$adminUid (${knownIds.size} existing complaints)"
                    )
                } else {
                    val newComplaints = latest.filter {
                        it.complaintId.isNotBlank() && it.complaintId !in knownIds
                    }
                    newComplaints.forEach { complaint ->
                        if (adminUid.isNotBlank()) {
                            Log.i(
                                "CivicNotify",
                                "New complaint detected for admin=$adminUid: ${complaint.complaintId}"
                            )
                            val delivered = NotificationHelper.notifyAdminNewComplaint(
                                context = context,
                                adminUserId = adminUid,
                                complaint = complaint
                            )
                            if (delivered) {
                                knownIds = knownIds + complaint.complaintId
                            }
                        }
                    }
                    knownIds = knownIds + latest
                        .filter { it.complaintId !in newComplaints.map { n -> n.complaintId }.toSet() }
                        .map { it.complaintId }
                }

                complaints = latest
                error = null
                loading = false
            }
    }

    val activeDetail = remember(complaints, detailComplaintId) {
        detailComplaintId?.let { id -> complaints.firstOrNull { it.complaintId == id } }
    }

    BackHandler(enabled = activeDetail != null && fullScreenPhotoUrl == null && selectedComplaint == null) {
        detailComplaintId = null
    }

    if (activeDetail != null) {
        AdminComplaintDetailScreen(
            complaint = activeDetail,
            repository = repository,
            onBack = { detailComplaintId = null },
            onManageComplaint = { complaint ->
                openManageDialog(complaint)
            },
            onOpenPhotoFullScreen = { url ->
                fullScreenPhotoUrl = url
            }
        )
    } else {
        Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "CivicConnect Admin",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = Color.White,
                    actionIconContentColor = Cyan
                ),
                actions = {
                    IconButton(
                        onClick = { refreshKey += 1 },
                        enabled = !loading
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh complaints",
                            tint = Cyan
                        )
                    }
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = Color.White)
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    // 4 Dashboard Statistics Cards (2x2 responsive grid)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatCard(
                            label = "Total Complaints",
                            count = totalCount,
                            accentColor = Navy,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "Pending",
                            count = pendingCount,
                            accentColor = Color(0xFFD4A52D),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatCard(
                            label = "In Progress",
                            count = inProgressCount,
                            accentColor = Teal,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "Resolved",
                            count = resolvedCount,
                            accentColor = Color(0xFF1E9E6A),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Compact Priority Breakdown Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ComplaintPriority.entries.forEach { priority ->
                            val count = priorityCounts[priority] ?: 0
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.clickable {
                                    selectedPriority = if (selectedPriority == priority.label) {
                                        ALL_PRIORITIES
                                    } else {
                                        priority.label
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(priority.color)
                                    )
                                    Text(
                                        text = "${priority.label}: $count",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Ink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Teal
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = Muted
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            "Search by ID, title, description, or address",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = Teal,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = Ink,
                        unfocusedTextColor = Ink
                    )
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Status Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatusFilter.entries.forEach { filter ->
                            val count = when (filter) {
                                AdminStatusFilter.ALL_ACTIVE -> activeCount
                                AdminStatusFilter.PENDING -> pendingCount
                                AdminStatusFilter.IN_PROGRESS -> inProgressCount
                                AdminStatusFilter.RESOLVED -> resolvedCount
                            }
                            FilterChip(
                                selected = statusFilter == filter,
                                onClick = { statusFilter = filter },
                                label = { Text("${filter.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceWhite,
                                    labelColor = Ink
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = statusFilter == filter,
                                    borderColor = CardBorder,
                                    selectedBorderColor = Navy
                                )
                            )
                        }
                    }

                    // Department, Category, Priority & Sort Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminDropdownChip(
                            label = selectedDepartment,
                            isActive = selectedDepartment != ALL_DEPARTMENTS,
                            options = departmentOptions,
                            onSelected = { selectedDepartment = it }
                        )
                        AdminDropdownChip(
                            label = selectedCategory,
                            isActive = selectedCategory != ALL_CATEGORIES,
                            options = categoryOptions,
                            onSelected = { selectedCategory = it }
                        )
                        AdminDropdownChip(
                            label = selectedPriority,
                            isActive = selectedPriority != ALL_PRIORITIES,
                            options = priorityOptions,
                            onSelected = { selectedPriority = it }
                        )
                        AdminDropdownChip(
                            label = sortOrder.label,
                            isActive = sortOrder != AdminSortOrder.NEWEST_FIRST,
                            options = AdminSortOrder.entries.map { it.label },
                            onSelected = { chosen ->
                                sortOrder = AdminSortOrder.entries.first { it.label == chosen }
                            }
                        )
                    }

                    val hasActiveFilters = searchQuery.isNotBlank() ||
                        selectedDepartment != ALL_DEPARTMENTS ||
                        selectedCategory != ALL_CATEGORIES ||
                        selectedPriority != ALL_PRIORITIES ||
                        statusFilter != AdminStatusFilter.ALL_ACTIVE ||
                        sortOrder != AdminSortOrder.NEWEST_FIRST

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Showing ${displayedComplaints.size} of $totalCount complaints",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                        if (hasActiveFilters) {
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    statusFilter = AdminStatusFilter.ALL_ACTIVE
                                    selectedDepartment = ALL_DEPARTMENTS
                                    selectedCategory = ALL_CATEGORIES
                                    selectedPriority = ALL_PRIORITIES
                                    sortOrder = AdminSortOrder.NEWEST_FIRST
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Reset filters", color = Teal)
                            }
                        }
                    }
                }
            }

            if (loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Teal)
                    }
                }
            }

            error?.let { errorMessage ->
                item {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (!loading && displayedComplaints.isEmpty() && error == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank() ||
                                selectedDepartment != ALL_DEPARTMENTS ||
                                selectedCategory != ALL_CATEGORIES
                            ) {
                                "No complaints match your current search or filters."
                            } else if (statusFilter == AdminStatusFilter.RESOLVED) {
                                "No resolved complaints yet."
                            } else {
                                "No complaints in this view."
                            },
                            modifier = Modifier.padding(16.dp),
                            color = Muted
                        )
                    }
                }
            }

            items(
                items = displayedComplaints,
                key = { it.complaintId }
            ) { complaint ->
                val priority = remember(complaint.priority) {
                    ComplaintPriority.fromString(complaint.priority)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { detailComplaintId = complaint.complaintId },
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                complaint.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Navy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            PriorityBadge(priority = priority)
                        }

                        Spacer(Modifier.height(4.dp))
                        Text("ID: ${complaint.complaintId}", color = Ink)
                        Text("Category: ${complaint.category}", color = Ink)
                        Text("Description: ${complaint.description}", color = Ink)
                        Text("Department: ${complaint.assignedDepartment}", color = Ink)
                        Text("Status: ${complaint.status}", color = Teal, fontWeight = FontWeight.SemiBold)
                            Text("Address: ${complaint.address}")

                            Text(
                                "Submitted: ${
                                    if (complaint.submittedAtMillis > 0) {
                                        SimpleDateFormat(
                                            "dd MMM yyyy, hh:mm a",
                                            Locale.getDefault()
                                        ).format(Date(complaint.submittedAtMillis))
                                    } else {
                                        "Unknown"
                                    }
                                }"
                            )

                            if (complaint.updatedAtMillis > 0) {
                                Text(
                                    "Updated: ${
                                        SimpleDateFormat(
                                            "dd MMM yyyy, hh:mm a",
                                            Locale.getDefault()
                                        ).format(Date(complaint.updatedAtMillis))
                                    }"
                                )
                            }

                            if (complaint.adminResponse.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Admin Response: ${complaint.adminResponse}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            complaint.imageUrl?.let { imageUrl ->
                                Spacer(Modifier.height(8.dp))

                                AdminComplaintPhoto(
                                    imageUrl = imageUrl,
                                    onClick = { fullScreenPhotoUrl = imageUrl }
                                )

                                if (ComplaintImages.isHttpUrl(imageUrl)) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Open Photo in Browser",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            val intent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(imageUrl)
                                            )
                                            context.startActivity(intent)
                                        }
                                    )
                                }
                            }

                            if (complaint.latitude != null &&
                                complaint.longitude != null
                            ) {
                                TextButton(
                                    onClick = {
                                        val mapUri = Uri.parse(
                                            "https://www.google.com/maps/search/?api=1&query=${complaint.latitude},${complaint.longitude}"
                                        )
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, mapUri)
                                        )
                                    }
                                ) {
                                    Text("View Location on Map")
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        openManageDialog(complaint)
                                    }
                                ) {
                                    Text("Manage Complaint")
                                }
                                TextButton(
                                    onClick = { detailComplaintId = complaint.complaintId }
                                ) {
                                    Text("View Details", color = Teal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedComplaint?.let { complaint ->
        val dialogDepartments = remember(complaint.assignedDepartment) {
            val defined = ComplaintCategory.entries.map { it.department }.distinct()
            val current = complaint.assignedDepartment.trim()
            if (current.isNotEmpty() && current !in defined) {
                defined + current
            } else {
                defined
            }
        }

        AlertDialog(
            onDismissRequest = {
                if (!updating && !isReadingResolutionPhoto) {
                    closeManageDialog()
                }
            },
            title = {
                Text("Update Complaint")
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Complaint ID: ${complaint.complaintId}")

                    Spacer(Modifier.height(12.dp))

                    Text("Select Status")

                    listOf(
                        "Pending",
                        "In Progress",
                        "Resolved"
                    ).forEach { status ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !updating) {
                                    selectedStatus = status
                                    updateError = null
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(
                                selected = selectedStatus == status,
                                onClick = {
                                    if (!updating) {
                                        selectedStatus = status
                                        updateError = null
                                    }
                                }
                            )

                            Text(
                                status,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }

                    if (selectedStatus == ComplaintStatus.RESOLVED) {
                        Spacer(Modifier.height(12.dp))

                        val previewModel = resolutionPhotoUri
                            ?: complaint.resolutionImageUrl.takeIf { keepExistingResolutionPhoto }

                        Text(
                            text = "Resolution Photo (Required)",
                            fontWeight = FontWeight.SemiBold,
                            color = Navy
                        )
                        Spacer(Modifier.height(6.dp))

                        if (isReadingResolutionPhoto) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Teal,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        } else if (!previewModel.isNullOrBlank()) {
                            AdminComplaintPhoto(
                                imageUrl = previewModel,
                                onClick = { fullScreenPhotoUrl = previewModel }
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    enabled = !updating,
                                    onClick = { launchResolutionGallery() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Replace (Gallery)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    enabled = !updating,
                                    onClick = { launchResolutionCamera() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Replace (Camera)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            TextButton(
                                enabled = !updating,
                                onClick = {
                                    resolutionPhotoUri?.let { oldUri ->
                                        scope.launch(Dispatchers.IO) {
                                            ComplaintImages.deleteOwnedCopy(context, Uri.parse(oldUri))
                                        }
                                    }
                                    resolutionPhotoUri = null
                                    keepExistingResolutionPhoto = false
                                    updateError = null
                                }
                            ) {
                                Text("Remove Photo", color = MaterialTheme.colorScheme.error)
                            }
                        } else {
                            Text(
                                text = "Attach a photo showing the resolved issue before saving.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    enabled = !updating,
                                    onClick = { launchResolutionGallery() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Gallery")
                                }
                                OutlinedButton(
                                    enabled = !updating,
                                    onClick = { launchResolutionCamera() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Camera")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = departmentDropdownExpanded,
                        onExpandedChange = {
                            if (!updating) {
                                departmentDropdownExpanded = !departmentDropdownExpanded
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedAssignedDepartment.ifBlank { "Unassigned" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Assigned Department") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = departmentDropdownExpanded
                                )
                            },
                            colors = CivicDropdownDefaults.fieldColors(),
                            shape = CivicDropdownDefaults.Shape,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = departmentDropdownExpanded,
                            onDismissRequest = { departmentDropdownExpanded = false },
                            shape = CivicDropdownDefaults.Shape,
                            containerColor = CivicDropdownDefaults.ContainerColor,
                            tonalElevation = CivicDropdownDefaults.TonalElevation,
                            shadowElevation = CivicDropdownDefaults.ShadowElevation,
                            border = CivicDropdownDefaults.Border
                        ) {
                            dialogDepartments.forEach { department ->
                                CivicDropdownMenuItem(
                                    label = department,
                                    selected = department == selectedAssignedDepartment,
                                    onClick = {
                                        selectedAssignedDepartment = department
                                        departmentDropdownExpanded = false
                                        updateError = null
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = response,
                        onValueChange = {
                            response = it
                            updateError = null
                        },
                        label = { Text("Admin Response") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    updateError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !updating && !isReadingResolutionPhoto,
                    onClick = {
                        val hasValidResolutionPhoto = resolutionPhotoUri != null ||
                            (keepExistingResolutionPhoto && !complaint.resolutionImageUrl.isNullOrBlank())

                        if (selectedStatus == ComplaintStatus.RESOLVED && !hasValidResolutionPhoto) {
                            updateError = "Please select or capture a resolution photo before marking this complaint as Resolved."
                            return@Button
                        }

                        scope.launch {
                            updating = true
                            updateError = null
                            departmentDropdownExpanded = false

                            try {
                                repository.updateComplaintStatus(
                                    complaintId = complaint.complaintId,
                                    status = selectedStatus,
                                    adminResponse = response,
                                    assignedDepartment = selectedAssignedDepartment,
                                    context = context.applicationContext,
                                    resolutionImageUri = if (selectedStatus == ComplaintStatus.RESOLVED) {
                                        resolutionPhotoUri
                                    } else {
                                        null
                                    }
                                )

                                closeManageDialog()

                            } catch (e: Exception) {
                                updateError = e.message ?: "Update failed."
                            }

                            updating = false
                        }
                    }
                ) {
                    Text(if (updating) "Saving..." else "Save Changes")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !updating && !isReadingResolutionPhoto,
                    onClick = {
                        closeManageDialog()
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    fullScreenPhotoUrl?.let { imageUrl ->
        FullScreenPhotoDialog(
            imageUrl = imageUrl,
            onDismiss = { fullScreenPhotoUrl = null }
        )
    }
}

@Composable
private fun AdminComplaintPhoto(
    imageUrl: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val photo by produceState<AdminPhotoResult>(AdminPhotoResult(), imageUrl) {
        value = withContext(Dispatchers.IO) {
            val bitmap = ComplaintImages.loadDisplayBitmap(context, imageUrl, 900)
            AdminPhotoResult(bitmap = bitmap, failed = bitmap == null)
        }
    }

    when {
        photo.bitmap != null -> {
            Image(
                bitmap = photo.bitmap!!.asImageBitmap(),
                contentDescription = "Complaint photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onClick),
                contentScale = ContentScale.Crop
            )
        }

        photo.failed -> {
            Text(
                text = "Complaint photo could not be loaded.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        else -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

private data class AdminPhotoResult(
    val bitmap: Bitmap? = null,
    val failed: Boolean = false
)

@Composable
private fun AdminStatCard(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = count.toString(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Navy
                )
            }
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun AdminDropdownChip(
    label: String,
    isActive: Boolean,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        FilterChip(
            selected = isActive,
            onClick = { expanded = true },
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Select $label"
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NavyLight,
                selectedLabelColor = Color.White,
                selectedTrailingIconColor = Cyan,
                containerColor = SurfaceWhite,
                labelColor = Ink,
                iconColor = Muted
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isActive,
                borderColor = CardBorder,
                selectedBorderColor = NavyLight
            )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = CivicDropdownDefaults.Shape,
            containerColor = CivicDropdownDefaults.ContainerColor,
            tonalElevation = CivicDropdownDefaults.TonalElevation,
            shadowElevation = CivicDropdownDefaults.ShadowElevation,
            border = CivicDropdownDefaults.Border
        ) {
            options.forEach { option ->
                CivicDropdownMenuItem(
                    label = option,
                    selected = option == label,
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}