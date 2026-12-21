package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    language: String,
    isMandatoryGate: Boolean = false,
    isGoogleSignInLoading: Boolean = false,
    onGoogleSignInClick: () -> Unit = {},
    onLoginSuccess: (phone: String, pin: String) -> Unit,
    onRegisterSuccess: (phone: String, pin: String, email: String, name: String, photoUrl: String) -> Unit,
    onSkipOrClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    var authMode by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(24.dp))
                .testTag("auth_screen_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo & Header
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(CinemaRed, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalMovies,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "YALLYMAX PLUS TV",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Text(
                    text = if (useSwahili) "Burudani Bila Kikomo ya Chaneli & Sinema" else "Unlimited TV Channels & Movies",
                    color = CinemaGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                if (isMandatoryGate) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaRed.copy(alpha = 0.15f))
                            .border(1.dp, CinemaRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (useSwahili)
                                "🔒 KUJISAJILI AU KUINGIA NI LAZIMA: Huwezi kuona ndani ya YALLYMAX PLUS TV mpaka ufungue akaunti yako kwanza."
                            else
                                "🔒 LOGIN OR REGISTER REQUIRED: You must create an account or sign in to access YALLYMAX PLUS TV.",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cloud-Synced Google Sign-In (Survives updates, reinstalls, and phone switches)
                GoogleSignInButton(
                    isLoading = isGoogleSignInLoading,
                    useSwahili = useSwahili,
                    onClick = onGoogleSignInClick
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (useSwahili)
                        "Akaunti na vifurushi vyako huhifadhiwa Cloud milele — havipotei kwenye update."
                    else
                        "Your account & paid packages stay backed up in the cloud across updates.",
                    color = TextMuted,
                    fontSize = 10.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(CinemaBorder)
                    )
                    Text(
                        text = if (useSwahili) "AU SIMU & PIN" else "OR PHONE & PIN",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(CinemaBorder)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Auth Mode Tabs (Ingia / Jisajili)
                TabRow(
                    selectedTabIndex = authMode,
                    containerColor = CinemaDark,
                    contentColor = CinemaRed,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[authMode]),
                            color = CinemaRed
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = authMode == 0,
                        onClick = { authMode = 0 },
                        text = {
                            Text(
                                text = if (useSwahili) "Ingia (Login)" else "Login",
                                fontWeight = FontWeight.Bold,
                                color = if (authMode == 0) CinemaRed else TextSecondary,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.testTag("auth_tab_login")
                    )
                    Tab(
                        selected = authMode == 1,
                        onClick = { authMode = 1 },
                        text = {
                            Text(
                                text = if (useSwahili) "Jisajili (Register)" else "Register",
                                fontWeight = FontWeight.Bold,
                                color = if (authMode == 1) CinemaRed else TextSecondary,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.testTag("auth_tab_register")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(
                    targetState = authMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "AuthModeTransition"
                ) { mode ->
                    if (mode == 0) {
                        // Login Form
                        LoginFormView(
                            useSwahili = useSwahili,
                            onLogin = onLoginSuccess,
                            onSwitchToRegister = { authMode = 1 }
                        )
                    } else {
                        // Multi-Step Register Form (Simu & PIN -> Email -> Jina & Picha)
                        MultiStepRegisterFormView(
                            useSwahili = useSwahili,
                            onRegister = onRegisterSuccess,
                            onSwitchToLogin = { authMode = 0 }
                        )
                    }
                }

                if (!isMandatoryGate) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onSkipOrClose) {
                        Text(
                            text = if (useSwahili) "Endelea kama Mgeni (Skip for now)" else "Continue as Guest",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (useSwahili) "Akaunti yako inalinda ununuzi wa vifurushi na orodha ya vipindi vyako."
                        else "Your account protects your active packages and watchlists.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun LoginFormView(
    useSwahili: Boolean,
    onLogin: (phone: String, pin: String) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isPinVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Phone Input
        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it.filter { c -> c.isDigit() || c == '+' }
                errorMessage = null
            },
            label = { Text(if (useSwahili) "Nambari ya Simu" else "Phone Number") },
            placeholder = { Text("07XXXXXXXX / 06XXXXXXXX") },
            leadingIcon = {
                Icon(Icons.Default.Phone, null, tint = CinemaRed)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_phone_input"),
            colors = authTextFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4-Digit PIN Input with Show / Hide Eye
        OutlinedTextField(
            value = pin,
            onValueChange = { input ->
                // Restrict strictly to 4 digits
                val filtered = input.filter { it.isDigit() }.take(4)
                pin = filtered
                errorMessage = null
            },
            label = { Text(if (useSwahili) "PIN ya Nambari 4" else "4-Digit PIN") },
            placeholder = { Text("••••") },
            leadingIcon = {
                Icon(Icons.Default.Lock, null, tint = CinemaGold)
            },
            trailingIcon = {
                IconButton(onClick = { isPinVisible = !isPinVisible }) {
                    Icon(
                        imageVector = if (isPinVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Onyesha/Ficha PIN",
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_pin_input"),
            colors = authTextFieldColors(),
            shape = RoundedCornerShape(12.dp),
            supportingText = {
                Text(
                    text = "${pin.length}/4 ${if (useSwahili) "tarakimu" else "digits"}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage!!,
                color = CinemaRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (phone.length < 8) {
                    errorMessage = if (useSwahili) "Tafadhali weka nambari ya simu sahihi" else "Please enter a valid phone number"
                } else if (pin.length != 4) {
                    errorMessage = if (useSwahili) "PIN lazima iwe ya tarakimu 4 kamili" else "PIN must be exactly 4 digits"
                } else {
                    onLogin(phone, pin)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("login_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (useSwahili) "Ingia kwenye Akaunti" else "Log In",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (useSwahili) "Huna akaunti bado?" else "Don't have an account?",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (useSwahili) "Jisajili Hapa" else "Register Now",
                color = CinemaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSwitchToRegister() }
            )
        }
    }
}

@Composable
fun MultiStepRegisterFormView(
    useSwahili: Boolean,
    onRegister: (phone: String, pin: String, email: String, name: String, photoUrl: String) -> Unit,
    onSwitchToLogin: () -> Unit
) {
    // Current Step: 1 (Phone & 4-digit PIN), 2 (Email), 3 (Name & Photo)
    var step by remember { mutableIntStateOf(1) }

    // Form Fields
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isPinVisible by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }

    var fullName by remember { mutableStateOf("") }
    var selectedPhotoUrl by remember {
        mutableStateOf("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&q=80")
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Preset avatar options
    val avatarPresets = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&q=80",
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300&q=80",
        "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=300&q=80",
        "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=300&q=80"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Step Progress Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepIndicatorItem(stepNumber = 1, currentStep = step, title = if (useSwahili) "Simu & PIN" else "Phone & PIN")
            StepDivider(isCompleted = step > 1)
            StepIndicatorItem(stepNumber = 2, currentStep = step, title = if (useSwahili) "Barua Pepe" else "Email")
            StepDivider(isCompleted = step > 2)
            StepIndicatorItem(stepNumber = 3, currentStep = step, title = if (useSwahili) "Jina & Picha" else "Name & Photo")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 1: Phone and 4-digit PIN (with show/hide toggle and max 4 digits)
        if (step == 1) {
            Column {
                Text(
                    text = if (useSwahili) "Hatua ya 1: Nambari ya Simu & PIN" else "Step 1: Phone Number & PIN",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (useSwahili) "Weka nambari ya simu na PIN ya tarakimu 4 pekee unayoweza kuionyesha au kuificha."
                    else "Enter phone number and a 4-digit PIN with show/hide toggle.",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { c -> c.isDigit() || c == '+' }
                        errorMessage = null
                    },
                    label = { Text(if (useSwahili) "Nambari ya Simu" else "Phone Number") },
                    placeholder = { Text("07XXXXXXXX / 06XXXXXXXX") },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, null, tint = CinemaRed)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_phone_input"),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        // Strictly 4 digits max
                        val filtered = input.filter { it.isDigit() }.take(4)
                        pin = filtered
                        errorMessage = null
                    },
                    label = { Text(if (useSwahili) "PIN ya Siri (Mwisho 4)" else "Secret PIN (Max 4)") },
                    placeholder = { Text("••••") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, null, tint = CinemaGold)
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPinVisible = !isPinVisible }) {
                            Icon(
                                imageVector = if (isPinVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Onyesha/Ficha PIN",
                                tint = TextMuted
                            )
                        }
                    },
                    visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_pin_input"),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (useSwahili) "Tarakimu 4 pekee (Unaweza kuonyesha/kuficha)" else "4 digits only (Show/Hide)",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "${pin.length}/4",
                                color = if (pin.length == 4) CinemaGreen else CinemaGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = errorMessage!!, color = CinemaRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (phone.length < 8) {
                            errorMessage = if (useSwahili) "Tafadhali weka nambari ya simu sahihi" else "Please enter a valid phone number"
                        } else if (pin.length != 4) {
                            errorMessage = if (useSwahili) "PIN lazima iwe na tarakimu 4 kamili!" else "PIN must be exactly 4 digits!"
                        } else {
                            errorMessage = null
                            step = 2
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reg_next_to_step2_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = if (useSwahili) "Endelea (Hatua ya 2: Barua Pepe)" else "Continue to Email", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Step 2: Email Step
        if (step == 2) {
            Column {
                Text(
                    text = if (useSwahili) "Hatua ya 2: Barua Pepe (Email)" else "Step 2: Email Address",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (useSwahili) "Weka barua pepe yako kwa ajili ya uthibitisho na risiti za tiketi."
                    else "Enter your email for account recovery and ticket receipts.",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.trim()
                        errorMessage = null
                    },
                    label = { Text(if (useSwahili) "Barua Pepe (Email)" else "Email Address") },
                    placeholder = { Text("mfano: juma@gmail.com") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, null, tint = CinemaRed)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_email_input"),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = errorMessage!!, color = CinemaRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            step = 1
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (useSwahili) "Rudi" else "Back")
                    }

                    Button(
                        onClick = {
                            if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
                                errorMessage = if (useSwahili) "Tafadhali weka barua pepe sahihi yenye @ na ." else "Please enter a valid email address"
                            } else {
                                errorMessage = null
                                step = 3
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("reg_next_to_step3_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = if (useSwahili) "Endelea (Hatua ya Mwisho)" else "Next: Profile", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Step 3: Name & Profile Photo Final Step
        if (step == 3) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (useSwahili) "Hatua ya Mwisho: Jina & Picha" else "Final Step: Full Name & Photo",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (useSwahili) "Weka jina lako kamili na chagua picha ya wasifu wako wa sinema."
                    else "Enter your full name and choose your cinema avatar photo.",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Avatar preview with camera badge
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, CinemaGold, CircleShape)
                ) {
                    AsyncImage(
                        model = selectedPhotoUrl,
                        contentDescription = "Profile Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .background(CinemaRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (useSwahili) "Chagua Picha ya Wasifu:" else "Select an Avatar:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Avatar presets picker
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(avatarPresets) { preset ->
                        val isSelected = preset == selectedPhotoUrl
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (isSelected) CinemaRed else CinemaBorder,
                                    CircleShape
                                )
                                .clickable { selectedPhotoUrl = preset }
                        ) {
                            AsyncImage(
                                model = preset,
                                contentDescription = "Preset Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full Name Input
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        errorMessage = null
                    },
                    label = { Text(if (useSwahili) "Jina Kamili" else "Full Name") },
                    placeholder = { Text("mfano: Juma Bakari") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, null, tint = CinemaGold)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_fullname_input"),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = errorMessage!!, color = CinemaRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            step = 2
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (useSwahili) "Rudi" else "Back")
                    }

                    Button(
                        onClick = {
                            if (fullName.trim().length < 2) {
                                errorMessage = if (useSwahili) "Tafadhali weka jina lako kamili" else "Please enter your full name"
                            } else {
                                onRegister(phone, pin, email, fullName.trim(), selectedPhotoUrl)
                            }
                        },
                        modifier = Modifier
                            .weight(1.8f)
                            .height(48.dp)
                            .testTag("reg_complete_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (useSwahili) "Kamilisha Usajili" else "Finish Register",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (useSwahili) "Tayari una akaunti?" else "Already have an account?",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (useSwahili) "Ingia Hapa" else "Log In Here",
                color = CinemaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSwitchToLogin() }
            )
        }
    }
}

@Composable
fun StepIndicatorItem(stepNumber: Int, currentStep: Int, title: String) {
    val isCompleted = currentStep > stepNumber
    val isCurrent = currentStep == stepNumber

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> CinemaGreen
                        isCurrent -> CinemaRed
                        else -> CinemaDark
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(14.dp))
            } else {
                Text(
                    text = "$stepNumber",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = if (isCurrent) CinemaGold else TextMuted,
            fontSize = 9.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun StepDivider(isCompleted: Boolean) {
    Box(
        modifier = Modifier
            .width(28.dp)
            .height(2.dp)
            .background(if (isCompleted) CinemaGreen else CinemaBorder)
    )
}

@Composable
fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CinemaDark,
    unfocusedContainerColor = CinemaDark,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = CinemaRed,
    unfocusedBorderColor = CinemaBorder,
    focusedLabelColor = CinemaRed,
    unfocusedLabelColor = TextMuted
)
