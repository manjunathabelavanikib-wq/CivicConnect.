package com.civic.grievance

import com.google.firebase.auth.FirebaseAuth
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddRoad
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.CivicConnectTheme
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.NavyLight
import com.civic.grievance.ui.theme.Teal
import com.civic.grievance.admin.AdminDashboardScreen
import com.civic.grievance.auth.AuthRepository
import com.civic.grievance.auth.LoginViewModel
import com.civic.grievance.complaint.CitizenLocation
import com.civic.grievance.complaint.Complaint
import com.civic.grievance.complaint.ComplaintStatus
import com.civic.grievance.complaint.ComplaintTrackingScreen
import com.civic.grievance.complaint.GrievanceRepository
import com.civic.grievance.complaint.MyIssuesScreen
import com.civic.grievance.complaint.SubmitGrievanceScreen
import com.civic.grievance.notifications.NotificationHelper
import com.civic.grievance.auth.AuthResult
import com.civic.grievance.i18n.AppLanguage
import com.civic.grievance.i18n.LanguagePreferences
import com.civic.grievance.i18n.LocalCitizenLanguage
import com.civic.grievance.i18n.LocalCitizenStrings
import com.civic.grievance.i18n.citizenStrings
import com.civic.grievance.i18n.stringsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    private var pendingNotification by mutableStateOf<Pair<String, String?>?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationHelper.extractNotificationTarget(intent)?.let { target ->
            pendingNotification = target
            NotificationHelper.clearNotificationExtras(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)
        NotificationHelper.extractNotificationTarget(intent)?.let { target ->
            pendingNotification = target
            NotificationHelper.clearNotificationExtras(intent)
        }

        setContent {
            CivicConnectTheme {
                var citizenLanguage by remember {
                    mutableStateOf(LanguagePreferences.getLanguage(this@MainActivity))
                }
                CompositionLocalProvider(
                    LocalCitizenLanguage provides citizenLanguage,
                    LocalCitizenStrings provides stringsFor(citizenLanguage)
                ) {
                    var currentScreen by remember { mutableStateOf("splash") }
                var selectedCategory by remember { mutableStateOf<String?>(null) }
                var selectedComplaintId by remember { mutableStateOf<String?>(null) }
                var selectedAdminComplaintId by remember { mutableStateOf<String?>(null) }
                var notificationPermissionRequested by remember { mutableStateOf(false) }
                var notificationPermissionGranted by remember {
                    mutableStateOf(NotificationHelper.hasNotificationPermission(this@MainActivity))
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    notificationPermissionGranted = granted
                }

                val isCitizenScreen = currentScreen == "home" ||
                    currentScreen == "my_issues" ||
                    currentScreen == "track_complaint" ||
                    currentScreen == "profile" ||
                    currentScreen == "report"

                // Request Android 13+ notification permission once after sign-in.
                LaunchedEffect(isCitizenScreen, currentScreen) {
                    if ((isCitizenScreen || currentScreen == "admin_dashboard") &&
                        !notificationPermissionRequested &&
                        NotificationHelper.needsRuntimePermission() &&
                        !NotificationHelper.hasNotificationPermission(this@MainActivity)
                    ) {
                        notificationPermissionRequested = true
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                // Route notification taps when the user is already in an authenticated session.
                val currentPending = pendingNotification
                LaunchedEffect(currentPending, currentScreen) {
                    val target = currentPending ?: return@LaunchedEffect
                    when {
                        isCitizenScreen &&
                            target.first == NotificationHelper.TARGET_TRACK_COMPLAINT &&
                            !target.second.isNullOrBlank() -> {
                            selectedComplaintId = target.second
                            currentScreen = "track_complaint"
                            pendingNotification = null
                        }
                        isCitizenScreen &&
                            target.first == NotificationHelper.TARGET_ADMIN_DASHBOARD -> {
                            pendingNotification = null
                        }
                        currentScreen == "admin_dashboard" -> {
                            if (target.first == NotificationHelper.TARGET_ADMIN_DASHBOARD &&
                                !target.second.isNullOrBlank()
                            ) {
                                selectedAdminComplaintId = target.second
                            }
                            pendingNotification = null
                        }
                    }
                }

                var currentUserId by remember {
                    mutableStateOf(FirebaseAuth.getInstance().currentUser?.uid)
                }
                DisposableEffect(Unit) {
                    val auth = FirebaseAuth.getInstance()
                    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                        currentUserId = firebaseAuth.currentUser?.uid
                    }
                    auth.addAuthStateListener(listener)
                    onDispose {
                        auth.removeAuthStateListener(listener)
                    }
                }

                // Live citizen complaint resolution notifications (in-app Firestore listener).
                LaunchedEffect(isCitizenScreen, currentUserId, notificationPermissionGranted) {
                    val activeUid = currentUserId
                    if (!isCitizenScreen || activeUid.isNullOrBlank()) {
                        Log.d(
                            "CivicNotify",
                            "Citizen listener inactive (isCitizenScreen=$isCitizenScreen, uid=$activeUid)"
                        )
                        return@LaunchedEffect
                    }
                    Log.d("CivicNotify", "Starting citizen complaint listener for uid=$activeUid")
                    val repository = GrievanceRepository()
                    var previousById = emptyMap<String, Complaint>()
                    val persistedStatuses = NotificationHelper
                        .getLastSeenComplaintStatuses(this@MainActivity, activeUid)
                        .toMutableMap()

                    while (isActive) {
                        var streamFailed = false
                        repository.observeMyComplaints()
                            .catch { error ->
                                Log.w("CivicNotify", "Citizen complaint stream error; retrying in 5s", error)
                                streamFailed = true
                            }
                            .collect { latest ->
                                val signedInUid = repository.currentUserId()
                                if (signedInUid.isNullOrBlank() || signedInUid != activeUid) {
                                    Log.d("CivicNotify", "Ignoring snapshot: signedInUid=$signedInUid != activeUid=$activeUid")
                                    return@collect
                                }
                                Log.d("CivicNotify", "Received ${latest.size} complaints for uid=$signedInUid")
                                val updatedList = mutableListOf<Complaint>()
                                latest.forEach { complaint ->
                                    if (complaint.userId == signedInUid) {
                                        val priorStatus = previousById[complaint.complaintId]?.status
                                            ?: persistedStatuses[complaint.complaintId]
                                        if (priorStatus != null &&
                                            priorStatus != ComplaintStatus.RESOLVED &&
                                            complaint.status == ComplaintStatus.RESOLVED
                                        ) {
                                            Log.i(
                                                "CivicNotify",
                                                "Detected RESOLVED transition for ${complaint.complaintId}: $priorStatus -> ${complaint.status}"
                                            )
                                            val delivered = NotificationHelper.notifyComplaintResolved(
                                                this@MainActivity,
                                                complaint
                                            )
                                            if (delivered) {
                                                persistedStatuses[complaint.complaintId] = complaint.status
                                                updatedList.add(complaint)
                                            } else {
                                                // Keep priorStatus so notification can retry once permission is granted.
                                                updatedList.add(complaint.copy(status = priorStatus))
                                            }
                                        } else {
                                            persistedStatuses[complaint.complaintId] = complaint.status
                                            updatedList.add(complaint)
                                        }
                                    }
                                }
                                previousById = updatedList.associateBy { it.complaintId }
                                NotificationHelper.saveLastSeenComplaintStatuses(
                                    this@MainActivity,
                                    signedInUid,
                                    updatedList
                                )
                            }
                        if (!streamFailed) {
                            break
                        }
                        delay(5_000L)
                    }
                }

                when (currentScreen) {
                    "splash" -> SplashScreen(
                        onFinished = {
                            val repository = AuthRepository()
                            if (!repository.hasPersistedSession()) {
                                currentScreen = "login"
                            } else {
                                currentScreen = "checking_role"
                            }
                        }
                    )

                    "checking_role" -> {
                        val scope = rememberCoroutineScope()
                        LaunchedEffect(Unit) {
                            val role = AuthRepository().getPersistedUserRole()
                            val pending = pendingNotification
                            currentScreen = if (role == "admin" || role == "super_admin") {
                                if (pending != null &&
                                    pending.first == NotificationHelper.TARGET_ADMIN_DASHBOARD &&
                                    !pending.second.isNullOrBlank()
                                ) {
                                    selectedAdminComplaintId = pending.second
                                }
                                pendingNotification = null
                                "admin_dashboard"
                            } else if (pending != null &&
                                pending.first == NotificationHelper.TARGET_TRACK_COMPLAINT &&
                                !pending.second.isNullOrBlank()
                            ) {
                                selectedComplaintId = pending.second
                                pendingNotification = null
                                "track_complaint"
                            } else {
                                pendingNotification = null
                                "home"
                            }
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    "login" -> LoginScreen(
                        onLoginSuccess = { currentScreen = "home" },
                        onSignUp = { currentScreen = "signup" },
                        onAdminSignUp = { currentScreen = "admin_signup" },
                        onAdminLogin = { currentScreen = "admin_login" }
                    )

                    "admin_login" -> AdminLoginScreen(
                        onLoginSuccess = { currentScreen = "admin_dashboard" },
                        onBack = { currentScreen = "login" }
                    )
                    "admin_signup" -> AdminRegistrationScreen(
                        onBack = { currentScreen = "login" }
                    )

                    "admin_dashboard" -> AdminDashboardScreen(
                        onLogout = {
                            FirebaseAuth.getInstance().signOut()
                            selectedAdminComplaintId = null
                            pendingNotification = null
                            currentScreen = "login"
                        },
                        initialComplaintId = selectedAdminComplaintId,
                        onInitialComplaintConsumed = {
                            selectedAdminComplaintId = null
                        }
                    )

                    "signup" -> SignUpScreen(
                        onAccountCreated = { currentScreen = "login" },
                        onLoginClick = { currentScreen = "login" }
                    )

                    "home" -> CivicConnectHome(
                        onReportClick = {
                            selectedCategory = null
                            currentScreen = "report"
                        },
                        onCategoryClick = { category ->
                            selectedCategory = category
                            currentScreen = "report"
                        },
                        onProfileClick = {
                            currentScreen = "profile"
                        },
                        onMyIssuesClick = {
                            currentScreen = "my_issues"
                        }
                    )

                    "my_issues" -> MyIssuesScreen(
                        onBack = { currentScreen = "home" },
                        onComplaintClick = { complaintId ->
                            selectedComplaintId = complaintId
                            currentScreen = "track_complaint"
                        }
                    )

                    "track_complaint" -> ComplaintTrackingScreen(
                        complaintId = selectedComplaintId.orEmpty(),
                        onBack = { currentScreen = "my_issues" }
                    )

                    "profile" -> ProfileScreen(
                        currentLanguage = citizenLanguage,
                        onLanguageSelected = { selected ->
                            citizenLanguage = selected
                            LanguagePreferences.setLanguage(this@MainActivity, selected)
                        },
                        onBack = {
                            currentScreen = "home"
                        },
                        onLogout = {
                            FirebaseAuth.getInstance().signOut()
                            selectedCategory = null
                            selectedComplaintId = null
                            pendingNotification = null
                            viewModelStore.clear()
                            currentScreen = "login"
                        }
                    )

                    "report" -> ReportIssueScreen(
                        onBack = { currentScreen = "home" },
                        initialCategory = selectedCategory
                    )
                }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUp: () -> Unit,
    onAdminSignUp: () -> Unit,
    onAdminLogin: () -> Unit
) {
    val viewModel = remember { LoginViewModel() }
    val state by viewModel.uiState.collectAsState()
    val strings = citizenStrings()
    val errorRed = Color(0xFFFF8A80)

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf<String?>(null) }
    var resetSuccess by remember { mutableStateOf(false) }
    var isResetting by remember { mutableStateOf(false) }

    val resetScope = rememberCoroutineScope()
    val resetRepository = remember { AuthRepository() }

    LaunchedEffect(Unit) {
        viewModel.loginSucceeded.collect {
            onLoginSuccess()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Cyan,
        unfocusedLabelColor = Color.LightGray,
        focusedBorderColor = Cyan,
        unfocusedBorderColor = Color.LightGray,
        cursorColor = Cyan,
        errorTextColor = Color.White,
        errorLabelColor = errorRed,
        errorBorderColor = errorRed,
        errorCursorColor = errorRed,
        errorTrailingIconColor = errorRed
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .safeDrawingPadding()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "CIVICCONNECT",
            color = Cyan,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(15.dp))

        Text(
            strings.welcomeBack,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text(
            strings.brandTagline,
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(30.dp))

        OutlinedTextField(
            value = state.identifier,
            onValueChange = viewModel::onIdentifierChanged,
            label = { Text(strings.emailOrMobileLabel) },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.identifierError != null,
            colors = fieldColors
        )

        Box(
            modifier = Modifier
                .height(20.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (state.identifierError != null) {
                Text(
                    text = state.identifierError ?: "",
                    color = errorRed,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text(strings.passwordLabel) },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.passwordError != null,
            visualTransformation = if (state.passwordVisible)
                androidx.compose.ui.text.input.VisualTransformation.None
            else
                androidx.compose.ui.text.input.PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(
                    onClick = viewModel::onTogglePasswordVisibility,
                    enabled = !state.isLoading
                ) {
                    Text(
                        text = if (state.passwordVisible) "\uD83D\uDE48" else "\uD83D\uDC41",
                        fontSize = 22.sp
                    )
                }
            },
            colors = fieldColors
        )

        Box(
            modifier = Modifier
                .height(20.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (state.passwordError != null) {
                Text(
                    text = state.passwordError ?: "",
                    color = errorRed,
                    fontSize = 12.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    resetEmail = state.identifier.trim()
                    resetError = null
                    resetSuccess = false
                    showForgotPasswordDialog = true
                },
                enabled = !state.isLoading
            ) {
                Text(
                    strings.forgotPassword,
                    color = Cyan,
                    fontSize = 14.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .height(22.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (state.generalError != null) {
                Text(
                    text = state.generalError ?: "",
                    color = errorRed,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { viewModel.login(strings) },
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(strings.loginButton)
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = strings.noAccountPrompt,
                color = Color.LightGray,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onSignUp,
                enabled = !state.isLoading
            ) {
                Text(
                    text = strings.signUpLink,
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TextButton(
            onClick = onAdminSignUp,
            enabled = !state.isLoading
        ) {
            Text(
                text = strings.adminRegistration,
                color = Cyan,
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onAdminLogin,
            enabled = !state.isLoading
        ) {
            Text(
                text = strings.adminLogin,
                color = Teal,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // FORGOT PASSWORD DIALOG

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isResetting) {
                    showForgotPasswordDialog = false
                }
            },
            title = {
                Text(
                    if (resetSuccess)
                        strings.resetEmailSentTitle
                    else
                        strings.resetPasswordTitle
                )
            },
            text = {
                Column {
                    if (resetSuccess) {
                        Text(strings.resetEmailSentBody)
                    } else {
                        Text(strings.resetPasswordPrompt)

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            label = {
                                Text(strings.emailAddressLabel)
                            },
                            singleLine = true,
                            enabled = !isResetting,
                            isError = resetError != null
                        )

                        if (resetError != null) {
                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = resetError.orEmpty(),
                                color = errorRed,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (resetSuccess) {
                    TextButton(
                        onClick = {
                            showForgotPasswordDialog = false
                        }
                    ) {
                        Text(strings.ok)
                    }
                } else {
                    Button(
                        enabled = !isResetting,
                        onClick = {
                            val cleanedEmail = resetEmail.trim()

                            when {
                                cleanedEmail.isEmpty() -> {
                                    resetError = strings.enterEmailError
                                }

                                !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(cleanedEmail)
                                    .matches() -> {
                                    resetError = strings.validEmailError
                                }

                                else -> {
                                    resetScope.launch {
                                        isResetting = true
                                        resetError = null

                                        try {
                                            when (
                                                val result =
                                                    resetRepository.sendPasswordReset(
                                                        cleanedEmail,
                                                        strings
                                                    )
                                            ) {
                                                AuthResult.Success -> {
                                                    resetSuccess = true
                                                }

                                                is AuthResult.Failure -> {
                                                    resetError = result.message
                                                }
                                            }
                                        } catch (e: Exception) {
                                            resetError =
                                                e.message ?: strings.somethingWentWrong
                                        } finally {
                                            isResetting = false
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        if (isResetting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(strings.sendResetLink)
                        }
                    }
                }
            },
            dismissButton = {
                if (!resetSuccess) {
                    TextButton(
                        enabled = !isResetting,
                        onClick = {
                            showForgotPasswordDialog = false
                        }
                    ) {
                        Text(strings.cancel)
                    }
                }
            }
        )
    }
}

@Composable
fun CivicConnectHome(
    onReportClick: () -> Unit,
    onCategoryClick: (String) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onMyIssuesClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = citizenStrings()
    val locationScope = rememberCoroutineScope()
    var areaLabel by remember { mutableStateOf<String?>(null) }
    var locationLoading by remember { mutableStateOf(true) }
    var locationError by remember { mutableStateOf<String?>(null) }

    fun refreshLocation() {
        locationScope.launch {
            locationLoading = true
            locationError = null
            try {
                areaLabel = CitizenLocation(context).currentAreaLabel()
            } catch (error: Exception) {
                areaLabel = null
                locationError = error.message ?: strings.locationDetectFailed
            } finally {
                locationLoading = false
            }
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            refreshLocation()
        } else {
            locationLoading = false
            areaLabel = null
            locationError = strings.locationPermissionCityError
        }
    }

    fun locationAllowed(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun requestOrRefreshLocation() {
        if (locationAllowed()) {
            refreshLocation()
        } else {
            locationLoading = true
            locationError = null
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        requestOrRefreshLocation()
    }

    val locationText = when {
        locationLoading -> strings.findingLocation
        !locationError.isNullOrBlank() -> locationError.orEmpty()
        !areaLabel.isNullOrBlank() -> areaLabel.orEmpty()
        else -> strings.locationUnavailable
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
    ) {

        // MAIN SCROLLABLE CONTENT
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(17.dp))

            // TOP HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Cyan, Teal, NavyLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "C",
                        color = Color.White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "CIVICCONNECT",
                        color = Navy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        strings.smartCityTagline,
                        color = Muted,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2EAF2), CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "O",
                        fontSize = 25.sp,
                        color = Navy
                    )
                }
            }

            Spacer(Modifier.height(23.dp))

            // LOCATION
            Row(
                modifier = Modifier.clickable { requestOrRefreshLocation() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = "Location",
                    tint = Teal,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(Modifier.width(7.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.yourLocation,
                        color = Muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        locationText,
                        color = if (locationError != null) Color(0xFFB4534A) else Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFE1F7F2))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (locationLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.5.dp,
                            color = Teal
                        )
                    } else {
                        Text(
                            if (locationError != null) strings.retry else strings.live,
                            color = Teal,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // FUTURISTIC HERO SECTION
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Navy,
                                NavyLight,
                                Color(0xFF07566A)
                            )
                        )
                    )
            ) {

                // DECORATIVE CIRCLES
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 65.dp, y = (-55).dp)
                        .clip(CircleShape)
                        .background(Color(0x1836D8E8))
                )

                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 38.dp, y = (-25).dp)
                        .border(
                            1.dp,
                            Color(0x5536D8E8),
                            CircleShape
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(21.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Cyan)
                        )

                        Spacer(Modifier.width(7.dp))

                        Text(
                            strings.heroEyebrow,
                            color = Cyan,
                            fontSize = 9.sp,
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(17.dp))

                    Text(
                        strings.heroTitle,
                        color = Color.White,
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(9.dp))

                    Text(
                        strings.heroSubtitle,
                        color = Color(0xFFB8CADB),
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )

                    Spacer(Modifier.height(15.dp))

                    Button(
                        onClick = onReportClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cyan,
                            contentColor = Navy
                        ),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(
                            horizontal = 17.dp,
                            vertical = 10.dp
                        )
                    ) {
                        Text(
                            strings.reportAnIssueButton,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    // MINI CITY SKYLINE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        SkylineBuilding(45.dp, 0.45f)
                        SkylineBuilding(69.dp, 0.7f)
                        SkylineBuilding(52.dp, 0.5f)
                        SkylineBuilding(83.dp, 0.8f)
                        SkylineBuilding(43.dp, 0.4f)
                        SkylineBuilding(60.dp, 0.65f)
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // SERVICES HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        strings.civicServices,
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        strings.chooseIssueToReport,
                        color = Muted,
                        fontSize = 11.sp
                    )
                }

                Text(
                    strings.exploreArrow,
                    color = Teal,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(15.dp))

            // SERVICE CARDS
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmartServiceCard(
                    Icons.Outlined.AddRoad,
                    strings.roadDamageTitle,
                    strings.roadDamageSubtitle,
                    Color(0xFFE7EEFF),
                    Color(0xFF536DCE),
                    Modifier.weight(1f),
                    exploreLabel = strings.exploreArrow,
                    onClick = { onCategoryClick("Road Damage") }
                )

                SmartServiceCard(
                    Icons.Outlined.DeleteOutline,
                    strings.garbageTitle,
                    strings.garbageSubtitle,
                    Color(0xFFFFEFE5),
                    Color(0xFFDC8C4E),
                    Modifier.weight(1f),
                    exploreLabel = strings.exploreArrow,
                    onClick = { onCategoryClick("Garbage") }
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmartServiceCard(
                    Icons.Outlined.WaterDrop,
                    strings.waterIssuesTitle,
                    strings.waterIssuesSubtitle,
                    Color(0xFFE3F5FF),
                    Color(0xFF2999CC),
                    Modifier.weight(1f),
                    exploreLabel = strings.exploreArrow,
                    onClick = { onCategoryClick("Water Issues") }
                )

                SmartServiceCard(
                    Icons.Outlined.Lightbulb,
                    strings.streetlightsTitle,
                    strings.streetlightsSubtitle,
                    Color(0xFFFFF5DC),
                    Color(0xFFD4A52D),
                    Modifier.weight(1f),
                    exploreLabel = strings.exploreArrow,
                    onClick = { onCategoryClick("Streetlights") }
                )
            }

            Spacer(Modifier.height(24.dp))

            // COMPLAINT TRACKING
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onMyIssuesClick),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(43.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color(0xFFE5F7F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Assignment,
                                contentDescription = null,
                                tint = Teal,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                strings.complaintTrackerTitle,
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                strings.complaintTrackerSubtitle,
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            "->",
                            color = Teal,
                            fontSize = 23.sp
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    HorizontalDivider(
                        color = Color(0xFFEAF0F5)
                    )

                    Spacer(Modifier.height(13.dp))

                    Text(
                        strings.trackYourSubmission,
                        color = Teal,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        strings.stayInformedSubtitle,
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                strings.footerCitizenBuilt,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Muted,
                fontSize = 8.sp,
                letterSpacing = 0.7.sp
            )

            Spacer(Modifier.height(16.dp))
        }

        // BOTTOM NAVIGATION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(
                    width = 0.5.dp,
                    color = Color(0xFFE4EBF1)
                )
                .padding(
                    horizontal = 7.dp,
                    vertical = 9.dp
                ),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            FuturisticNavItem("H", strings.navHome, true)
            FuturisticNavItem("R", strings.navReport, false, onClick = onReportClick)
            FuturisticNavItem("M", strings.navMyIssues, false, onClick = onMyIssuesClick)
            FuturisticNavItem("P", strings.navProfile, false, onClick = onProfileClick)
        }
    }


}
@Composable
fun SkylineBuilding(
    buildingHeight: androidx.compose.ui.unit.Dp,
    brightness: Float
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .width(25.dp)
            .height(buildingHeight)
            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            .background(Color(0xFF1A5269)),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(4) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(
                                Color(
                                    red = 0.20f,
                                    green = 0.83f,
                                    blue = 0.91f,
                                    alpha = brightness
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun SmartServiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    exploreLabel: String = "EXPLORE ->",
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                title,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                subtitle,
                color = Muted,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(5.dp))

            Text(
                exploreLabel,
                color = accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FuturisticNavItem(
    symbol: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    val color = if (selected) Teal else Muted

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            symbol,
            color = color,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(3.dp))

        Text(
            label,
            color = color,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold
            else FontWeight.Medium
        )
    }
}
@Composable
fun ReportIssueScreen(
    onBack: () -> Unit,
    initialCategory: String? = null
) {
    SubmitGrievanceScreen(
        onBack = onBack,
        initialCategory = initialCategory
    )
}
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val strings = citizenStrings()
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .safeDrawingPadding()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            strings.resetPasswordTitle,
            color = Cyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Text(
            strings.forgotPasswordQuestion,
            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            strings.resetPasswordPrompt,
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(strings.emailAddressLabel) },
            singleLine = true
        )

        Spacer(Modifier.height(25.dp))

        Button(onClick = {
            // Reset functionality will be added later
        }) {
            Text(strings.sendResetLink)
        }

        TextButton(onClick = onBack) {
            Text(strings.backToLogin, color = Cyan)
        }
    }
}
@Composable
fun ProfileScreen(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val user = FirebaseAuth.getInstance().currentUser
    val strings = citizenStrings()
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // HEADER
        Text(
            text = strings.myProfileTitle,
            color = Navy,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = strings.manageAccountSubtitle,
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // PROFILE AVATAR
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0F7F7)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user?.displayName
                    ?.firstOrNull()
                    ?.uppercase() ?: "U",
                color = Teal,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = user?.displayName ?: strings.defaultCitizenName,
            color = Navy,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = strings.citizenAccountBadge,
            color = Teal,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // ACCOUNT DETAILS
        Text(
            text = strings.accountInformationHeader,
            color = Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = strings.emailAddressLabel,
                    color = Muted,
                    fontSize = 13.sp
                )

                Text(
                    text = user?.email ?: strings.notAvailable,
                    color = Navy,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = strings.mobileNumberLabel,
                    color = Muted,
                    fontSize = 13.sp
                )

                Text(
                    text = user?.phoneNumber ?: strings.notLinked,
                    color = Navy,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LANGUAGE SELECTION
        Text(
            text = strings.languageSectionHeader,
            color = Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = strings.languagePreferenceSubtitle,
            color = Muted,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppLanguage.entries.forEach { language ->
                    val selected = currentLanguage == language
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Navy else Color(0xFFF3F7FA))
                            .border(
                                width = 1.dp,
                                color = if (selected) Navy else Color(0xFFDDE6EE),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onLanguageSelected(language) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = language.displayName,
                            color = if (selected) Cyan else Navy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // BACK BUTTON
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = strings.backToHome,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // LOGOUT BUTTON
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Navy,
                contentColor = Cyan
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = strings.logout,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = strings.logoutDialogTitle,
                    color = Navy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.logoutDialogBody,
                    color = Ink
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Navy,
                        contentColor = Cyan
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = strings.logout,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text(
                        text = strings.cancel,
                        color = Teal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}






