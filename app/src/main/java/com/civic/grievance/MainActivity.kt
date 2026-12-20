package com.civic.grievance

import com.google.firebase.auth.FirebaseAuth
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.ui.theme.Background
import com.civic.grievance.ui.theme.CivicConnectTheme
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Ink
import com.civic.grievance.ui.theme.Muted
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.NavyLight
import com.civic.grievance.ui.theme.Teal
import com.civic.grievance.auth.AuthRepository
import com.civic.grievance.auth.LoginViewModel
import com.civic.grievance.complaint.SubmitGrievanceScreen
import com.civic.grievance.auth.AuthResult
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CivicConnectTheme {
                var currentScreen by remember { mutableStateOf("splash") }
                var selectedCategory by remember { mutableStateOf<String?>(null) }

                when (currentScreen) {
                    "splash" -> SplashScreen(
                        onFinished = { currentScreen = "login" }
                    )

                    "login" -> LoginScreen(
                        onLoginSuccess = { currentScreen = "home" },
                        onSignUp = { currentScreen = "signup" }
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
                        }
                    )

                    "profile" -> ProfileScreen(
                        onBack = {
                            currentScreen = "home"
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

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUp: () -> Unit
) {
    val viewModel = remember { LoginViewModel() }
    val state by viewModel.uiState.collectAsState()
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
            "Welcome Back!",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "Your city. Your voice. Your future.",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(30.dp))

        OutlinedTextField(
            value = state.identifier,
            onValueChange = viewModel::onIdentifierChanged,
            label = { Text("Email or Mobile Number") },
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
            label = { Text("Password") },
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
                    "Forgot Password?",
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
            onClick = viewModel::login,
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("LOGIN")
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Don't have an account?",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onSignUp,
                enabled = !state.isLoading
            ) {
                Text(
                    text = "Sign Up",
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }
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
                        "RESET EMAIL SENT"
                    else
                        "RESET PASSWORD"
                )
            },
            text = {
                Column {
                    if (resetSuccess) {
                        Text(
                            "If this email is registered, Firebase has sent a password reset link. Check your inbox and spam folder."
                        )
                    } else {
                        Text("Enter your registered email address.")

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            label = {
                                Text("Email Address")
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
                        Text("OK")
                    }
                } else {
                    Button(
                        enabled = !isResetting,
                        onClick = {
                            val cleanedEmail = resetEmail.trim()

                            when {
                                cleanedEmail.isEmpty() -> {
                                    resetError =
                                        "Please enter your email address."
                                }

                                !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(cleanedEmail)
                                    .matches() -> {
                                    resetError =
                                        "Please enter a valid email address."
                                }

                                else -> {
                                    resetScope.launch {
                                        isResetting = true
                                        resetError = null

                                        try {
                                            when (
                                                val result =
                                                    resetRepository.sendPasswordReset(
                                                        cleanedEmail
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
                                                e.message ?: "Something went wrong."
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
                            Text("SEND RESET LINK")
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
                        Text("CANCEL")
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
    onProfileClick: () -> Unit = {}
) {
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
                        "SMART CITY  SMART CITIZENS",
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
                        "?",
                        fontSize = 25.sp,
                        color = Navy
                    )
                }
            }

            Spacer(Modifier.height(23.dp))

            // LOCATION
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "?",
                    color = Teal,
                    fontSize = 21.sp
                )

                Spacer(Modifier.width(7.dp))

                Column {
                    Text(
                        "YOUR LOCATION",
                        color = Muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "City location will appear here",
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFE1F7F2))
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        "? LIVE",
                        color = Teal,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                            "THE FUTURE IS IN OUR HANDS",
                            color = Cyan,
                            fontSize = 9.sp,
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(17.dp))

                    Text(
                        "Build a smarter\ncity, together.",
                        color = Color.White,
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(9.dp))

                    Text(
                        "Report problems. Create change.\nMake every street better.",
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
                            "+  REPORT AN ISSUE",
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
                        "Civic Services",
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "Choose an issue to report",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }

                Text(
                    "EXPLORE  ?",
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
                    "?",
                    "Road Damage",
                    "Roads & potholes",
                    Color(0xFFE7EEFF),
                    Color(0xFF536DCE),
                    Modifier.weight(1f),
                    onClick = { onCategoryClick("Road Damage") }
                )

                SmartServiceCard(
                    "?",
                    "Garbage",
                    "Waste management",
                    Color(0xFFFFEFE5),
                    Color(0xFFDC8C4E),
                    Modifier.weight(1f),
                    onClick = { onCategoryClick("Garbage") }
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmartServiceCard(
                    "≈",
                    "Water Issues",
                    "Leaks & drainage",
                    Color(0xFFE3F5FF),
                    Color(0xFF2999CC),
                    Modifier.weight(1f),
                    onClick = { onCategoryClick("Water Issues") }
                )

                SmartServiceCard(
                    "?",
                    "Streetlights",
                    "Public lighting",
                    Color(0xFFFFF5DC),
                    Color(0xFFD4A52D),
                    Modifier.weight(1f),
                    onClick = { onCategoryClick("Streetlights") }
                )
            }

            Spacer(Modifier.height(24.dp))

            // COMPLAINT TRACKING
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            Text(
                                "?",
                                color = Teal,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Complaint Tracker",
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Your reports, all in one place",
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            "?",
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
                        "TRACK YOUR SUBMISSION",
                        color = Teal,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Stay informed from submission to resolution.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "POWERED BY CITIZENS  |  BUILT FOR BETTER CITIES",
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

            FuturisticNavItem("H", "Home", true)
            FuturisticNavItem("R", "Report", false, onClick = onReportClick)
            FuturisticNavItem("M", "My Issues", false)
            FuturisticNavItem("?", "Profile", false, onClick = onProfileClick)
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
    symbol: String,
    title: String,
    subtitle: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier,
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
                Text(
                    symbol,
                    color = accent,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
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
                "EXPLORE ?",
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
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit
) {
    val viewModel = remember { LoginViewModel() }
    val state by viewModel.uiState.collectAsState()
    val errorRed = Color(0xFFFF8A80)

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
            .background(Background)
            .safeDrawingPadding()
            .padding(20.dp),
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
            "Welcome Back!",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "Your city. Your voice. Your future.",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(30.dp))

        OutlinedTextField(
            value = state.identifier,
            onValueChange = viewModel::onIdentifierChanged,
            label = { Text("Email or Mobile Number") },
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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text("Password") },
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
                onClick = onForgotPassword,
                enabled = !state.isLoading
            ) {
                Text(
                    "Forgot Password?",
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
            onClick = viewModel::login,
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("LOGIN")
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Don't have an account?",
                color = Color.LightGray,
                fontSize = 13.sp
            )
            TextButton(
                onClick = onSignUp,
                enabled = !state.isLoading
            ) {
                Text(
                    text = "Sign Up",
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {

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
            "RESET PASSWORD",
            color = Cyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "Forgot your password?",
            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Enter your registered email address.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            singleLine = true
        )

        Spacer(Modifier.height(25.dp))

        Button(onClick = {
            // Reset functionality will be added later
        }) {
            Text("SEND RESET LINK")
        }

        TextButton(onClick = onBack) {
            Text("BACK TO LOGIN", color = Cyan)
        }
    }
}
@Composable
fun ProfileScreen(
    onBack: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {

        // HEADER
        Text(
            text = "My Profile",
            color = Navy,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Manage your account",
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
            text = user?.displayName ?: "CivicConnect User",
            color = Navy,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Citizen Account",
            color = Teal,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // ACCOUNT DETAILS
        Text(
            text = "ACCOUNT INFORMATION",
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
                    text = "Email Address",
                    color = Muted,
                    fontSize = 13.sp
                )

                Text(
                    text = user?.email ?: "Not available",
                    color = Navy,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Mobile Number",
                    color = Muted,
                    fontSize = 13.sp
                )

                Text(
                    text = user?.phoneNumber ?: "Not linked",
                    color = Navy,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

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
                text = "Back to Home",
                color = Color.White
            )
        }
    }
}


