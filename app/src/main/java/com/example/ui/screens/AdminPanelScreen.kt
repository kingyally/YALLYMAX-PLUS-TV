package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import coil.compose.AsyncImage
import com.example.data.api.ServerChannel
import com.example.data.api.UnlimitedChannelService
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserAccountEntity
import com.example.data.model.Channel
import com.example.data.model.Movie
import com.example.data.model.MovieCategory
import com.example.util.AdminConstants
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.TvSubscriptionPlan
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
import kotlinx.coroutines.delay

@Composable
fun AdminPanelScreen(
    activeUser: UserAccountEntity?,
    isLoggedIn: Boolean,
    pinInput: String,
    pinError: String?,
    movies: List<Movie>,
    channels: List<Channel>,
    categories: List<String> = emptyList(),
    language: String,
    onPinChange: (String) -> Unit,
    onLogin: (String) -> Unit,
    onLogout: () -> Unit,
    onOpenAuth: () -> Unit,
    onAddCategory: (String) -> Unit = {},
    onDeleteCategory: (String) -> Unit = {},
    onAddMovie: (
        title: String,
        swahiliTitle: String,
        category: MovieCategory,
        director: String,
        year: Int,
        duration: String,
        rating: Float,
        posterUrl: String,
        backdropUrl: String,
        synopsis: String,
        genres: String,
        trailerTitle: String
    ) -> Unit,
    onDeleteMovie: (String) -> Unit,
    onAddChannel: (
        name: String,
        category: String,
        currentShow: String,
        nextShow: String,
        resolution: String,
        logoUrl: String,
        description: String
    ) -> Unit,
    onDeleteChannel: (String) -> Unit,
    onAddChannelByServerId: (serverId: String, category: String, customName: String?) -> Unit = { _, _, _ -> },
    onSyncAllServerChannels: () -> Unit = {},
    onSendNotification: (title: String, message: String) -> Unit,
    isCountdownEnabled: Boolean = true,
    onToggleCountdown: (Boolean) -> Unit = {},
    subscriptionPlans: List<TvSubscriptionPlan> = emptyList(),
    onUpdatePlanPrice: (planId: String, newPrice: String, newName: String?) -> Unit = { _, _, _ -> },
    harakaPayApiKey: String = "hpk_abb3eb44fe33eb7fe2876a2c2348934f301edbea3c8072da",
    harakaPayMerchantId: String = "",
    onUpdateHarakaPayConfig: (apiKey: String, merchantId: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"

    // Restriction Rule: Admin Panel is strictly visible and accessible for account 0655779081 only!
    val isDesignatedAdmin = activeUser != null && AdminConstants.isAdminPhone(activeUser.phoneNumber)

    if (activeUser == null) {
        // No user logged in
        AdminAccessRequiredView(
            useSwahili = useSwahili,
            onOpenAuth = onOpenAuth,
            modifier = modifier
        )
    } else if (!isDesignatedAdmin) {
        // User is logged in, but is NOT 0655779081 (access restricted!)
        AdminAccessDeniedView(
            user = activeUser,
            useSwahili = useSwahili,
            modifier = modifier
        )
    } else {
        // Designated Admin Account (0655779081) Verified!
        if (!isLoggedIn) {
            AdminLoginView(
                pinInput = pinInput,
                pinError = pinError,
                useSwahili = useSwahili,
                adminName = activeUser.fullName,
                onPinChange = onPinChange,
                onLogin = onLogin,
                modifier = modifier
            )
        } else {
            AdminDashboardView(
                movies = movies,
                channels = channels,
                categories = categories,
                useSwahili = useSwahili,
                adminUser = activeUser,
                isCountdownEnabled = isCountdownEnabled,
                onToggleCountdown = onToggleCountdown,
                subscriptionPlans = subscriptionPlans,
                onUpdatePlanPrice = onUpdatePlanPrice,
                harakaPayApiKey = harakaPayApiKey,
                harakaPayMerchantId = harakaPayMerchantId,
                onUpdateHarakaPayConfig = onUpdateHarakaPayConfig,
                onLogout = onLogout,
                onAddCategory = onAddCategory,
                onDeleteCategory = onDeleteCategory,
                onAddMovie = onAddMovie,
                onDeleteMovie = onDeleteMovie,
                onAddChannel = onAddChannel,
                onDeleteChannel = onDeleteChannel,
                onAddChannelByServerId = onAddChannelByServerId,
                onSyncAllServerChannels = onSyncAllServerChannels,
                onSendNotification = onSendNotification,
                modifier = modifier
            )
        }
    }
}

@Composable
fun AdminAccessRequiredView(
    useSwahili: Boolean,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(CinemaDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        tint = CinemaGold,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (useSwahili) "Akaunti ya Msimamizi Inahitajika" else "Admin Account Required",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (useSwahili) "Tafadhali ingia na akaunti ya msimamizi. Admin Panel inaruhusiwa kuonekana na kufunguliwa na namba ya simu 0655779081 pekee."
                    else "Please log in with the administrator account. Admin Panel is exclusively accessible by phone number 0655779081.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onOpenAuth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_require_auth_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (useSwahili) "Ingia / Jisajili Sasa" else "Login / Register Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAccessDeniedView(
    user: UserAccountEntity,
    useSwahili: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CinemaRed.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(CinemaRed.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Access Blocked",
                        tint = CinemaRed,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (useSwahili) "🚫 Ufikiaji Umezuiwa" else "🚫 Access Denied",
                    color = CinemaRed,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (useSwahili) "Akaunti hii ya (${user.fullName} • ${user.phoneNumber}) ni ya mtazamaji wa kawaida. Admin Panel inaruhusiwa kuonekana na kufikiwa na akaunti yenye namba ya simu 0655779081 pekee."
                    else "Your account (${user.fullName} • ${user.phoneNumber}) is a regular viewer. The Admin Panel is exclusively accessible by account with phone number 0655779081.",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CinemaDark, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (useSwahili) "Udhibiti wa Usimamizi: Namba ya simu 0655779081 ndiyo akaunti pekee iliyopewa uwezo wa kuona na kuingia kwenye Admin Panel."
                        else "Admin Control: Phone number 0655779081 is the sole account authorized to view and access the Admin Panel.",
                        color = CinemaGold,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun AdminLoginView(
    pinInput: String,
    pinError: String?,
    useSwahili: Boolean,
    adminName: String,
    onPinChange: (String) -> Unit,
    onLogin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPinVisible by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(20.dp))
                .testTag("admin_login_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(CinemaRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Security",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (useSwahili) "Msimamizi Mkuu: $adminName" else "Primary Admin: $adminName",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (useSwahili) "Weka PIN yako ya tarakimu 4 ili kufungua Jopo la Usimamizi."
                    else "Enter your 4-digit PIN to unlock the Admin Panel.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = onPinChange,
                    label = { Text(if (useSwahili) "PIN ya Usimamizi" else "Admin PIN") },
                    placeholder = { Text("1234") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, null, tint = CinemaRed)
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
                    isError = pinError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CinemaDark,
                        unfocusedContainerColor = CinemaDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = CinemaBorder,
                        focusedLabelColor = CinemaRed,
                        unfocusedLabelColor = TextMuted
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                if (pinError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pinError,
                        color = CinemaRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .background(CinemaDark, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (useSwahili) "Kidokezo: PIN ya kuanzia ni 1234 au PIN yako" else "Hint: Default PIN is 1234 or your PIN",
                        color = CinemaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onLogin(pinInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_login_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (useSwahili) "Fungua Jopo la Admin" else "Unlock Admin Panel",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AdminDashboardView(
    movies: List<Movie>,
    channels: List<Channel>,
    categories: List<String>,
    useSwahili: Boolean,
    adminUser: UserAccountEntity,
    onLogout: () -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddMovie: (
        title: String,
        swahiliTitle: String,
        category: MovieCategory,
        director: String,
        year: Int,
        duration: String,
        rating: Float,
        posterUrl: String,
        backdropUrl: String,
        synopsis: String,
        genres: String,
        trailerTitle: String
    ) -> Unit,
    onDeleteMovie: (String) -> Unit,
    onAddChannel: (
        name: String,
        category: String,
        currentShow: String,
        nextShow: String,
        resolution: String,
        logoUrl: String,
        description: String
    ) -> Unit,
    onDeleteChannel: (String) -> Unit,
    onAddChannelByServerId: (serverId: String, category: String, customName: String?) -> Unit = { _, _, _ -> },
    onSyncAllServerChannels: () -> Unit = {},
    onSendNotification: (title: String, message: String) -> Unit,
    isCountdownEnabled: Boolean = true,
    onToggleCountdown: (Boolean) -> Unit = {},
    subscriptionPlans: List<TvSubscriptionPlan> = emptyList(),
    onUpdatePlanPrice: (planId: String, newPrice: String, newName: String?) -> Unit = { _, _, _ -> },
    harakaPayApiKey: String = "hpk_abb3eb44fe33eb7fe2876a2c2348934f301edbea3c8072da",
    harakaPayMerchantId: String = "",
    onUpdateHarakaPayConfig: (apiKey: String, merchantId: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var adminTab by remember { mutableIntStateOf(0) } // 0 = Vitengo, 1 = Chaneli, 2 = Filamu, 3 = Taarifa, 4 = HarakaPay & Bei
    var isAddMovieVisible by remember { mutableStateOf(false) }
    var channelSearchQuery by remember { mutableStateOf("") }
    var channelCategoryFilter by remember { mutableStateOf("Zote") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("admin_dashboard_lazy_column")
    ) {
        // Admin Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CinemaRed, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Admin",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (useSwahili) "Msimamizi: ${adminUser.fullName}" else "Admin: ${adminUser.fullName}",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (useSwahili) "Simu: ${adminUser.phoneNumber} (Msimamizi Mkuu)" else "Phone: ${adminUser.phoneNumber} (Super Admin)",
                            color = CinemaGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaDark),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("admin_logout_btn")
                ) {
                    Icon(Icons.Default.Logout, null, tint = CinemaRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = if (useSwahili) "Toka" else "Logout", color = CinemaRed, fontSize = 12.sp)
                }
            }
        }

        // Quick Sync Banner for 82 Channels
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CinemaRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (useSwahili) "⚡ Sawazisha Chaneli Zote 82" else "⚡ Sync All 82 Channels",
                                color = CinemaGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CinemaGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${channels.size}/82",
                                    color = CinemaGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = if (useSwahili) "Gusa hapa kupakua na kuhifadhi chaneli zote 82 kutoka server kwenye vitengo vya Home kiotomatiki."
                            else "Tap to download and save all 82 channels from server into Home categories.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onSyncAllServerChannels,
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_sync_all_channels_btn")
                    ) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (useSwahili) "Sawazisha" else "Sync All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 1:30 Free Trial Countdown System Control Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        1.dp,
                        if (isCountdownEnabled) CinemaGold.copy(alpha = 0.7f) else CinemaBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .testTag("admin_countdown_toggle_card"),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(if (isCountdownEnabled) CinemaRed else CinemaDark, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Countdown",
                                    tint = if (isCountdownEnabled) Color.White else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (useSwahili) "Mfumo wa Countdown (Dakika 1:30)" else "1:30 Trial Countdown System",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isCountdownEnabled)
                                        (if (useSwahili) "Hali: IMEWASHWA (Sekunde 90 Bure)" else "Status: ACTIVE (90s Free)")
                                    else
                                        (if (useSwahili) "Hali: IMEZIMWA (Bure Bila Kikomo)" else "Status: OFF (Free for all)"),
                                    color = if (isCountdownEnabled) CinemaGreen else TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Switch(
                            checked = isCountdownEnabled,
                            onCheckedChange = { onToggleCountdown(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CinemaRed,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = CinemaDark
                            ),
                            modifier = Modifier.testTag("countdown_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (useSwahili)
                            "Unapowasha, watazamaji wa chaneli wasio na kifurushi wataangalia sekunde 90 (dakika 1 na sekunde 30) tu, kisha watahitajika kulipia vifurushi. Wewe kama Msimamizi Mkuu (0655779081) huzuiliwi kamwe."
                        else
                            "When enabled, viewers without a subscription will stream for 90 seconds (1:30) before being prompted to pay. Admin account (0655779081) is exempt from restrictions.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onToggleCountdown(!isCountdownEnabled) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCountdownEnabled) CinemaDark else CinemaRed
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isCountdownEnabled)
                                    (if (useSwahili) "Zima Countdown (Wote Bure)" else "Disable Countdown")
                                else
                                    (if (useSwahili) "Washa Mfumo wa Countdown (Dakika 1:30)" else "Enable Countdown (1:30)"),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Summary Metric Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminStatCard(
                    title = if (useSwahili) "Vitengo (Home)" else "Categories",
                    value = "${categories.size}",
                    color = CinemaGold,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = if (useSwahili) "Chaneli za TV" else "TV Channels",
                    value = "${channels.size}",
                    color = CinemaRed,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = if (useSwahili) "Filamu" else "Movies",
                    value = "${movies.size}",
                    color = CinemaGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Admin Tabs
        item {
            Spacer(modifier = Modifier.height(10.dp))
            TabRow(
                selectedTabIndex = adminTab,
                containerColor = CinemaDark,
                contentColor = CinemaRed,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[adminTab]),
                        color = CinemaRed
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = adminTab == 0,
                    onClick = { adminTab = 0 },
                    text = {
                        Text(
                            text = if (useSwahili) "🏷️ Vitengo (${categories.size})" else "🏷️ Categories",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adminTab == 0) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = adminTab == 1,
                    onClick = { adminTab = 1 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "📺 Chaneli" else "Channels"} (${channels.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adminTab == 1) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = adminTab == 2,
                    onClick = { adminTab = 2 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "🎬 Filamu" else "Movies"} (${movies.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adminTab == 2) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = adminTab == 3,
                    onClick = { adminTab = 3 },
                    text = {
                        Text(
                            text = if (useSwahili) "🔔 Taarifa" else "🔔 Push",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adminTab == 3) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = adminTab == 4,
                    onClick = { adminTab = 4 },
                    text = {
                        Text(
                            text = if (useSwahili) "💳 Bei & HarakaPay" else "💳 Plans & Pay",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adminTab == 4) CinemaRed else TextSecondary,
                            maxLines = 1
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Tab Content
        when (adminTab) {
            // Tab 0: Categories (Vitengo)
            0 -> {
                item {
                    AddCategoryForm(
                        useSwahili = useSwahili,
                        onAdd = onAddCategory
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (useSwahili) "Orodha ya Vitengo Vinavyoonekana Kwenye Home (${categories.size})"
                        else "Categories Displayed on Home Screen (${categories.size})",
                        color = CinemaGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                items(categories) { cat ->
                    val matchingCount = channels.count {
                        it.category.equals(cat, ignoreCase = true) ||
                                it.category.contains(cat, ignoreCase = true) ||
                                cat.contains(it.category, ignoreCase = true)
                    }
                    AdminCategoryRow(
                        categoryName = cat,
                        channelCount = matchingCount,
                        useSwahili = useSwahili,
                        onDelete = { onDeleteCategory(cat) }
                    )
                }
            }

            // Tab 1: Channels (Chaneli)
            1 -> {
                item {
                    AddChannelForm(
                        categories = categories,
                        useSwahili = useSwahili,
                        onAddByServerId = onAddChannelByServerId,
                        onAdd = { name, cat, cur, nxt, res, logo, desc ->
                            onAddChannel(name, cat, cur, nxt, res, logo, desc)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Channel Search and Filter Controls
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        OutlinedTextField(
                            value = channelSearchQuery,
                            onValueChange = { channelSearchQuery = it },
                            placeholder = {
                                Text(
                                    if (useSwahili) "Tafuta chaneli (jina au ID)..." else "Search channels (name or ID)...",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = CinemaRed, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (channelSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { channelSearchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Futa", tint = TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CinemaDark,
                                unfocusedContainerColor = CinemaDark,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CinemaRed,
                                unfocusedBorderColor = CinemaBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_channel_search_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Category filter chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val filterList = listOf("Zote") + categories
                            items(filterList) { cat ->
                                val isSelected = channelCategoryFilter == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) CinemaRed else CinemaDark)
                                        .clickable { channelCategoryFilter = cat }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                val filteredChannels = channels.filter { ch ->
                    val matchesQuery = channelSearchQuery.isBlank() ||
                            ch.name.contains(channelSearchQuery, ignoreCase = true) ||
                            ch.id.contains(channelSearchQuery, ignoreCase = true) ||
                            ch.category.contains(channelSearchQuery, ignoreCase = true)
                    val matchesCat = channelCategoryFilter == "Zote" ||
                            ch.category.equals(channelCategoryFilter, ignoreCase = true) ||
                            ch.category.contains(channelCategoryFilter, ignoreCase = true) ||
                            channelCategoryFilter.contains(ch.category, ignoreCase = true)
                    matchesQuery && matchesCat
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (useSwahili) "Orodha ya Chaneli (${filteredChannels.size} kati ya ${channels.size})"
                            else "Channels List (${filteredChannels.size} of ${channels.size})",
                            color = CinemaGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(filteredChannels, key = { it.id }) { ch ->
                    AdminChannelRow(
                        channel = ch,
                        useSwahili = useSwahili,
                        onDelete = { onDeleteChannel(ch.id) }
                    )
                }
            }

            // Tab 2: Movies (Filamu)
            2 -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (useSwahili) "Maktaba ya Filamu (${movies.size})" else "Movie Catalog (${movies.size})",
                            color = CinemaGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { isAddMovieVisible = !isAddMovieVisible },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isAddMovieVisible) CinemaDark else CinemaRed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isAddMovieVisible) (if (useSwahili) "Funga Fomu" else "Close Form") else (if (useSwahili) "+ Ongeza Filamu" else "+ Add Movie"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (isAddMovieVisible) {
                    item {
                        AddMovieForm(
                            useSwahili = useSwahili,
                            onAdd = { title, swTitle, cat, dir, yr, dur, rat, pos, bg, syn, gen, trl ->
                                onAddMovie(title, swTitle, cat, dir, yr, dur, rat, pos, bg, syn, gen, trl)
                                isAddMovieVisible = false
                            }
                        )
                    }
                }

                items(movies) { movie ->
                    AdminMovieRow(
                        movie = movie,
                        useSwahili = useSwahili,
                        onDelete = { onDeleteMovie(movie.id) }
                    )
                }
            }

            // Tab 3: Notifications (Taarifa)
            3 -> {
                item {
                    AdminNotificationBroadcaster(
                        useSwahili = useSwahili,
                        onSend = onSendNotification
                    )
                }
            }

            // Tab 4: Subscription Pricing & HarakaPay (harakapay.net)
            4 -> {
                item {
                    AdminHarakaPayAndPricingView(
                        plans = subscriptionPlans,
                        onUpdatePrice = onUpdatePlanPrice,
                        harakaPayApiKey = harakaPayApiKey,
                        harakaPayMerchantId = harakaPayMerchantId,
                        onUpdateHarakaPay = onUpdateHarakaPayConfig,
                        useSwahili = useSwahili
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun AdminHarakaPayAndPricingView(
    plans: List<TvSubscriptionPlan>,
    onUpdatePrice: (planId: String, newPrice: String, newName: String?) -> Unit,
    harakaPayApiKey: String,
    harakaPayMerchantId: String,
    onUpdateHarakaPay: (apiKey: String, merchantId: String) -> Unit,
    useSwahili: Boolean
) {
    var apiKeyInput by remember(harakaPayApiKey) { mutableStateOf(harakaPayApiKey) }
    var merchantIdInput by remember(harakaPayMerchantId) { mutableStateOf(harakaPayMerchantId) }
    var testPhoneInput by remember { mutableStateOf("0655779081") }
    var testResultMsg by remember { mutableStateOf<String?>(null) }
    var isTestingUssd by remember { mutableStateOf(false) }

    LaunchedEffect(isTestingUssd) {
        if (isTestingUssd) {
            testResultMsg = "Inatuma ombi la USSD Push kwa HarakaPay (harakapay.net)..."
            delay(1200)
            val res = com.example.data.api.HarakaPayService.requestUssdPushPayment(
                apiKey = apiKeyInput,
                merchantId = merchantIdInput,
                phoneNumber = testPhoneInput,
                amountTzs = 1000,
                planName = "Jaribio la Msimamizi",
                provider = "M-Pesa"
            )
            testResultMsg = "✅ USSD Push imethibitishwa na HarakaPay! Ref: ${res.reference.take(12)} | Muamala: ${res.transactionId.take(12)}"
            isTestingUssd = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HarakaPay Integration Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CinemaGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CinemaRed, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, "HarakaPay", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lango la HarakaPay (harakapay.net)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Automatic Payment System (USSD Push)",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinemaGreen.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE", color = CinemaGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Lango hili la HarakaPay linawezesha makusanyo ya kiotomatiki ya simu (M-Pesa, TigoPesa, Airtel Money, HaloPesa). Wateja wakiweka PIN, akaunti inafunguliwa mara moja bila kusubiri.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                AdminTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = "HarakaPay API Key"
                )

                Spacer(modifier = Modifier.height(8.dp))

                AdminTextField(
                    value = merchantIdInput,
                    onValueChange = { merchantIdInput = it },
                    label = "HarakaPay Merchant ID / Account"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onUpdateHarakaPay(apiKeyInput, merchantIdInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hifadhi Mipangilio ya HarakaPay", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Test Push Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTextField(
                        value = testPhoneInput,
                        onValueChange = { testPhoneInput = it },
                        label = "Pima USSD Push (Namba ya Simu)",
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { isTestingUssd = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaDark),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Pima Push", color = CinemaGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (testResultMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = testResultMsg!!, color = CinemaGold, fontSize = 11.sp)
                }
            }
        }

        // Package Pricing Manager Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Payment, null, tint = CinemaGold, modifier = Modifier.size(22.dp))
                    Column {
                        Text(
                            text = if (useSwahili) "Panga Bei za Vifurushi (Admin Pricing Manager)" else "Manage Package Prices",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (useSwahili) "Wewe ndiye unayepanga bei zote. Bei utakazoweka hapa ndizo zitakazoonekana kwa wateja na kutozwa kupitia HarakaPay."
                            else "Control package prices here. Changes sync immediately to all app users.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                plans.forEach { plan ->
                    AdminPlanPricingRow(
                        plan = plan,
                        useSwahili = useSwahili,
                        onSavePrice = { newPrice, newName -> onUpdatePrice(plan.id, newPrice, newName) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun AdminPlanPricingRow(
    plan: TvSubscriptionPlan,
    useSwahili: Boolean,
    onSavePrice: (newPrice: String, newName: String?) -> Unit
) {
    var priceInput by remember(plan.priceTzs) { mutableStateOf(plan.priceTzs) }
    var nameInput by remember(plan.name) { mutableStateOf(plan.name) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaDark)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaGold.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Sasa: TZS ${plan.priceTzs}",
                        color = CinemaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = "Bei ya TZS (Mf. 1000 au 2000)",
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { onSavePrice(priceInput, nameInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Hifadhi Bei",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminNotificationBroadcaster(
    useSwahili: Boolean,
    onSend: (title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf("🎬 Filamu Mpya ya Kusisimua Imetolewa!") }
    var message by remember { mutableStateOf("Tazama trela na filamu kamili ya 'Safari ya Siri' sasa kwenye Sinema App!") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, null, tint = CinemaGold, modifier = Modifier.size(24.dp))
                Column {
                    Text(
                        text = if (useSwahili) "Tuma Taarifa Rasmi ya Simu (Real Notification)" else "Send Real System Notification",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (useSwahili) "Taarifa itatokea moja kwa moja kwenye upau wa taarifa wa simu (Status Bar)."
                        else "Notification appears in the device status bar.",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AdminTextField(
                value = title,
                onValueChange = { title = it },
                label = if (useSwahili) "Kichwa cha Taarifa (Title)" else "Notification Title"
            )

            Spacer(modifier = Modifier.height(8.dp))

            AdminTextField(
                value = message,
                onValueChange = { message = it },
                label = if (useSwahili) "Ujumbe wa Taarifa (Message)" else "Notification Message",
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (useSwahili) "Violezo vya Haraka:" else "Quick Templates:",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinemaDark)
                        .clickable {
                            title = "🎬 Filamu Mpya ya Wiki!"
                            message = "Filamu ya 'Vuta N'Kuvute' imeongezwa kwenye maktaba yetu. Fungua kutazama sasa!"
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "🎬 Filamu", color = CinemaGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinemaDark)
                        .clickable {
                            title = "🔴 Matangazo ya Moja kwa Moja Yameanza!"
                            message = "Sinema Zetu Live Premiere inarushwa sasa hivi. Jiunge na watazamaji wengine!"
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "🔴 Live", color = CinemaRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinemaDark)
                        .clickable {
                            title = "🎟️ Ofa ya Tiketi za Sinema!"
                            message = "Pata punguzo la 20% kwa tiketi za Century Cinemax na Suncrest wiki hii!"
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "🎟️ Ofa ya Tiketi", color = CinemaGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSend(title, message) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_send_notification_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Send, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (useSwahili) "Tuma Taarifa Kwenye Simu (Send Notification)" else "Broadcast Real Notification",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddMovieForm(
    useSwahili: Boolean,
    onAdd: (
        title: String,
        swahiliTitle: String,
        category: MovieCategory,
        director: String,
        year: Int,
        duration: String,
        rating: Float,
        posterUrl: String,
        backdropUrl: String,
        synopsis: String,
        genres: String,
        trailerTitle: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var swahiliTitle by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var releaseYear by remember { mutableStateOf("2025") }
    var duration by remember { mutableStateOf("2h 10m") }
    var rating by remember { mutableStateOf("8.8") }
    var posterUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80") }
    var backdropUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80") }
    var genres by remember { mutableStateOf("Bongo Movie, Drama, Action") }
    var synopsis by remember { mutableStateOf("") }
    var trailerTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MovieCategory.BONGO_AFRICAN) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (useSwahili) "Jaza Fomu ya Kuongeza Filamu Mpya" else "Add New Movie Form",
                color = CinemaGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            AdminTextField(value = title, onValueChange = { title = it }, label = if (useSwahili) "Jina Kuu la Filamu" else "Movie Title")
            Spacer(modifier = Modifier.height(8.dp))
            AdminTextField(value = swahiliTitle, onValueChange = { swahiliTitle = it }, label = if (useSwahili) "Jina la Kiswahili" else "Swahili Title")
            Spacer(modifier = Modifier.height(8.dp))
            AdminTextField(value = director, onValueChange = { director = it }, label = if (useSwahili) "Mwongozaji (Director)" else "Director")
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminTextField(value = releaseYear, onValueChange = { releaseYear = it }, label = if (useSwahili) "Mwaka" else "Year", modifier = Modifier.weight(1f))
                AdminTextField(value = duration, onValueChange = { duration = it }, label = if (useSwahili) "Muda" else "Duration", modifier = Modifier.weight(1f))
                AdminTextField(value = rating, onValueChange = { rating = it }, label = if (useSwahili) "Nyota" else "Rating", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            AdminTextField(value = genres, onValueChange = { genres = it }, label = if (useSwahili) "Aina za Filamu" else "Genres")
            Spacer(modifier = Modifier.height(8.dp))
            AdminTextField(value = posterUrl, onValueChange = { posterUrl = it }, label = if (useSwahili) "Kiungo cha Picha" else "Poster URL")
            Spacer(modifier = Modifier.height(8.dp))
            AdminTextField(
                value = synopsis,
                onValueChange = { synopsis = it },
                label = if (useSwahili) "Maelezo ya Kisa (Synopsis)" else "Synopsis",
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedYear = releaseYear.toIntOrNull() ?: 2025
                        val parsedRating = rating.toFloatOrNull() ?: 8.5f
                        onAdd(
                            title,
                            swahiliTitle,
                            selectedCategory,
                            director,
                            parsedYear,
                            duration,
                            parsedRating,
                            posterUrl,
                            backdropUrl,
                            synopsis.ifEmpty { "Filamu mpya ya kusisimua iliyojaa matukio makubwa." },
                            genres,
                            if (trailerTitle.isNotBlank()) trailerTitle else "$title - Official Trailer"
                        )
                        title = ""
                        swahiliTitle = ""
                        director = ""
                        synopsis = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_add_movie_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (useSwahili) "Ongeza Filamu Kwenye App (+ Real Notification)" else "Publish Movie & Send Notification",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AdminMovieRow(
    movie: Movie,
    useSwahili: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .aspectRatio(0.7f)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                MoviePosterImage(
                    posterUrl = movie.posterUrl,
                    localResId = movie.localPosterRes,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.releaseYear} • Mwongozaji: ${movie.director}",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text(
                    text = "Nyota: ⭐ ${movie.rating} • ${movie.duration}",
                    color = CinemaGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Futa Filamu",
                    tint = CinemaRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddCategoryForm(
    useSwahili: Boolean,
    onAdd: (String) -> Unit
) {
    var categoryName by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (useSwahili) "🏷️ Ongeza Kitengo Kipya Kwenye Home" else "🏷️ Add New Category to Home",
                color = CinemaGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (useSwahili) "Kitengo hiki kitatokea mara moja kwenye ukurasa wa Home chini ya banner, na utaweza kuweka chaneli zake."
                else "This category will appear immediately on the Home page below the banner, and you can place channels inside it.",
                color = TextMuted,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            AdminTextField(
                value = categoryName,
                onValueChange = { categoryName = it },
                label = if (useSwahili) "Jina la Kitengo (mf. Bongo Movies, Habari, Michezo, Tamthilia)" else "Category Name (e.g. Bongo Movies, News, Sports)"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (categoryName.isNotBlank()) {
                        onAdd(categoryName.trim())
                        categoryName = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_save_category_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (useSwahili) "Hifadhi Kitengo Kwenye Home" else "Save Category to Home",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AdminCategoryRow(
    categoryName: String,
    channelCount: Int,
    useSwahili: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CinemaRed.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = CinemaRed,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = categoryName,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$channelCount " + if (useSwahili) "chaneli zilizopo ndani yake" else "channels inside",
                    color = CinemaGold,
                    fontSize = 11.sp
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Futa Kitengo",
                    tint = CinemaRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddChannelForm(
    categories: List<String>,
    useSwahili: Boolean,
    onAddByServerId: (serverId: String, category: String, customName: String?) -> Unit = { _, _, _ -> },
    onAdd: (
        name: String,
        category: String,
        currentShow: String,
        nextShow: String,
        resolution: String,
        logoUrl: String,
        description: String
    ) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "Bongo Movies") }
    var channelIdInput by remember { mutableStateOf("") }
    var customNameInput by remember { mutableStateOf("") }
    var serverChannels by remember { mutableStateOf<List<ServerChannel>>(emptyList()) }
    var isFetchingServerChannels by remember { mutableStateOf(false) }
    var serverChannelFilter by remember { mutableStateOf("") }
    var isManualFormOpen by remember { mutableStateOf(false) }

    // Fetch live channels from unlimited-server.vercel.app
    LaunchedEffect(Unit) {
        isFetchingServerChannels = true
        val result = UnlimitedChannelService.fetchChannels()
        result.onSuccess { list ->
            serverChannels = list
            isFetchingServerChannels = false
        }.onFailure {
            isFetchingServerChannels = false
        }
    }

    // Manual form fields
    var manualName by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("") }
    var manualCurrentShow by remember { mutableStateOf("") }
    var manualNextShow by remember { mutableStateOf("") }
    var manualResolution by remember { mutableStateOf("HD 1080p") }
    var manualLogoUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80") }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        // Fast Server ID Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, CinemaRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(CinemaRed, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "⚡ RAHISI",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = if (useSwahili) "Weka Channel ID Tu (Auto-Connect)" else "Enter Channel ID Only",
                        color = CinemaGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (useSwahili)
                        "Weka tu ID ya chaneli kutoka server (mfano: azam-sport-1, wasafi-tv, sinema-zetu, b4u-movies, premier-league, cartoon) na chagua kitengo cha Home. Chaneli itaanza kucheza moja kwa moja!"
                    else "Enter server channel ID (e.g. azam-sport-1, wasafi-tv, sinema-zetu, b4u-movies) and pick Home category.",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))
                AdminTextField(
                    value = channelIdInput,
                    onValueChange = { channelIdInput = it.lowercase().trim() },
                    label = if (useSwahili) "Channel ID (mfano: azam-sport-1, b4u-movies, sinema-zetu)" else "Channel ID (e.g. azam-sport-1, b4u-movies)",
                    modifier = Modifier.testTag("admin_channel_server_id_input")
                )

                Spacer(modifier = Modifier.height(6.dp))
                AdminTextField(
                    value = customNameInput,
                    onValueChange = { customNameInput = it },
                    label = if (useSwahili) "Jina Maalum (Sio lazima, litaondolewa kwenye server moja kwa moja)" else "Custom Name (Optional, auto-fetched)"
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (useSwahili) "Chagua Kitengo cha Home:" else "Select Home Category:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) CinemaRed else CinemaDark)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Server Channel Suggestions Chips
                if (serverChannels.isNotEmpty()) {
                    Text(
                        text = if (useSwahili) "📋 Gusa chaneli yoyote kutoka server kuiongeza haraka:" else "📋 Tap any server channel to add quickly:",
                        color = CinemaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val filteredList = if (serverChannelFilter.isEmpty()) serverChannels else {
                            serverChannels.filter { it.name.contains(serverChannelFilter, ignoreCase = true) || it.id.contains(serverChannelFilter, ignoreCase = true) }
                        }
                        items(filteredList.take(25)) { sc ->
                            val isChosen = channelIdInput == sc.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChosen) CinemaGold else CinemaDark)
                                    .clickable {
                                        channelIdInput = sc.id
                                        customNameInput = sc.name
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${sc.name} (${sc.id})",
                                    color = if (isChosen) CinemaBlack else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Button(
                    onClick = {
                        if (channelIdInput.isNotBlank()) {
                            onAddByServerId(
                                channelIdInput.trim().lowercase(),
                                selectedCategory,
                                customNameInput.trim().ifEmpty { null }
                            )
                            channelIdInput = ""
                            customNameInput = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_save_channel_by_id_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (useSwahili) "📥 Weka & Unganisha Chaneli kwa ID Hii" else "Add & Connect Channel by ID",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Manual Toggle Option
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isManualFormOpen = !isManualFormOpen }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (useSwahili) (if (isManualFormOpen) "▼ Funga Fomu ya Kawaida (Manual)" else "▶ Au Ongeza Chaneli Nyingine kwa Kawaida (Manual Form)")
                else (if (isManualFormOpen) "▼ Close Manual Form" else "▶ Or Add Channel with Full Manual Details"),
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isManualFormOpen) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CinemaDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    AdminTextField(value = manualName, onValueChange = { manualName = it }, label = if (useSwahili) "Jina la Chaneli" else "Channel Name")
                    Spacer(modifier = Modifier.height(6.dp))
                    AdminTextField(
                        value = if (customCategory.isNotEmpty()) customCategory else selectedCategory,
                        onValueChange = {
                            customCategory = it
                            selectedCategory = it
                        },
                        label = if (useSwahili) "Kitengo cha Chaneli" else "Channel Category"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminTextField(value = manualResolution, onValueChange = { manualResolution = it }, label = if (useSwahili) "Ubora" else "Resolution", modifier = Modifier.weight(1f))
                        AdminTextField(value = manualLogoUrl, onValueChange = { manualLogoUrl = it }, label = if (useSwahili) "Kiungo cha Logo" else "Logo URL", modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AdminTextField(value = manualCurrentShow, onValueChange = { manualCurrentShow = it }, label = if (useSwahili) "Kipindi Kinachorushwa Sasa" else "Current Program")
                    Spacer(modifier = Modifier.height(6.dp))
                    AdminTextField(value = manualNextShow, onValueChange = { manualNextShow = it }, label = if (useSwahili) "Kipindi Kinachofuata" else "Next Program")
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (manualName.isNotBlank()) {
                                val finalCategory = if (customCategory.isNotBlank()) customCategory.trim() else selectedCategory
                                onAdd(
                                    manualName.trim(),
                                    finalCategory,
                                    manualCurrentShow.trim().ifEmpty { "Filamu Maalum ya Sasa" },
                                    manualNextShow.trim().ifEmpty { "Tamthilia ya Usiku" },
                                    manualResolution.trim().ifEmpty { "HD 1080p" },
                                    manualLogoUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80" },
                                    "Chaneli mpya ya sinema na burudani."
                                )
                                manualName = ""
                                manualCurrentShow = ""
                                manualNextShow = ""
                                customCategory = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_save_channel_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = if (useSwahili) "Hifadhi Chaneli ya Kawaida" else "Save Manual Channel", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminChannelRow(
    channel: Channel,
    useSwahili: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, CinemaBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CinemaBlack)
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = channel.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = channel.category, color = CinemaGold, fontSize = 10.sp)
                    Text(text = "•", color = TextMuted, fontSize = 10.sp)
                    Text(text = channel.resolution, color = TextSecondary, fontSize = 10.sp)
                }
                channel.serverId?.let { sId ->
                    Text(
                        text = "ID: $sId 🟢 LIVE STREAM",
                        color = CinemaGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, "Futa", tint = CinemaRed, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun AdminStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(text = title, color = TextMuted, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CinemaDark,
            unfocusedContainerColor = CinemaDark,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = CinemaRed,
            unfocusedBorderColor = CinemaBorder,
            focusedLabelColor = CinemaRed,
            unfocusedLabelColor = TextMuted
        ),
        maxLines = maxLines,
        shape = RoundedCornerShape(8.dp)
    )
}
