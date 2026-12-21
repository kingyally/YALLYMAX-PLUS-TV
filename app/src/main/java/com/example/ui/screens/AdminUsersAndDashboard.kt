package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.local.UserAccountEntity
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaCyan
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SentNotificationRecord
import com.example.util.AdminConstants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatAdminTimestamp(millis: Long): String {
    if (millis <= 0L) return "—"
    return SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(millis))
}

@Composable
fun AdminOverviewDashboardSection(
    adminUser: UserAccountEntity,
    usersCount: Int,
    activeUsersCount: Int,
    categoriesCount: Int,
    channelsCount: Int,
    moviesCount: Int,
    plansCount: Int,
    recentUsers: List<UserAccountEntity>,
    sentNotifications: List<SentNotificationRecord>,
    isCountdownEnabled: Boolean,
    useSwahili: Boolean,
    onToggleCountdown: (Boolean) -> Unit,
    onSyncAllChannels: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onUserClick: (UserAccountEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Welcome Header Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF28181A), CinemaCard, Color(0xFF141B29))
                    )
                )
                .border(1.dp, CinemaGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaGold.copy(alpha = 0.18f))
                        .border(1.dp, CinemaGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (useSwahili) "Karibu, ${adminUser.fullName}" else "Welcome, ${adminUser.fullName}",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "YALLYMOVIES PLUS • Command Center",
                        color = CinemaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CinemaGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CinemaGreen.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "LIVE",
                        color = CinemaGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 2x2 KPI Metric Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKpiCard(
                label = if (useSwahili) "Watumiaji" else "Users",
                value = "$usersCount",
                subtitle = if (useSwahili) "$activeUsersCount wapo hewani" else "$activeUsersCount online",
                icon = Icons.Rounded.People,
                accentColor = CinemaCyan,
                onClick = { onNavigateTab(1) },
                modifier = Modifier.weight(1f)
            )
            AdminKpiCard(
                label = if (useSwahili) "Chaneli za TV" else "TV Channels",
                value = "$channelsCount",
                subtitle = if (useSwahili) "Kutoka server 82" else "Out of 82 server",
                icon = Icons.Rounded.LiveTv,
                accentColor = CinemaRed,
                onClick = { onNavigateTab(3) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKpiCard(
                label = if (useSwahili) "Filamu" else "Movies",
                value = "$moviesCount",
                subtitle = if (useSwahili) "Maktaba ya ndani" else "Catalog items",
                icon = Icons.Rounded.Movie,
                accentColor = CinemaGreen,
                onClick = { onNavigateTab(4) },
                modifier = Modifier.weight(1f)
            )
            AdminKpiCard(
                label = if (useSwahili) "Vitengo" else "Categories",
                value = "$categoriesCount",
                subtitle = if (useSwahili) "Vifurushi: $plansCount" else "Plans: $plansCount",
                icon = Icons.Rounded.Category,
                accentColor = CinemaGold,
                onClick = { onNavigateTab(2) },
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Actions Strip
        Text(
            text = if (useSwahili) "Hatua za Haraka" else "Quick Actions",
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            item {
                AdminQuickActionTile(
                    title = if (useSwahili) "Watumiaji" else "Users",
                    icon = Icons.Rounded.People,
                    color = CinemaCyan,
                    onClick = { onNavigateTab(1) }
                )
            }
            item {
                AdminQuickActionTile(
                    title = if (useSwahili) "Tuma Taarifa" else "Notify",
                    icon = Icons.Rounded.NotificationsActive,
                    color = CinemaGreen,
                    onClick = { onNavigateTab(5) }
                )
            }
            item {
                AdminQuickActionTile(
                    title = if (useSwahili) "Sync 82 TV" else "Sync 82 TV",
                    icon = Icons.Rounded.Refresh,
                    color = CinemaRed,
                    onClick = onSyncAllChannels
                )
            }
            item {
                AdminQuickActionTile(
                    title = if (useSwahili) "Bei & Pay" else "Plans & Pay",
                    icon = Icons.Rounded.Payment,
                    color = CinemaGold,
                    onClick = { onNavigateTab(6) }
                )
            }
        }

        // 1:30 Free Trial Control Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CinemaCard,
            border = BorderStroke(
                1.dp,
                if (isCountdownEnabled) CinemaGold.copy(alpha = 0.6f) else CinemaBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_countdown_toggle_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isCountdownEnabled) CinemaRed else CinemaDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (isCountdownEnabled) Color.White else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (useSwahili) "Countdown ya Dakika 1:30" else "1:30 Trial Countdown",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isCountdownEnabled) {
                            if (useSwahili) "IMEWASHWA • Sekunde 90 bure kwa TV" else "ACTIVE • 90s free trial"
                        } else {
                            if (useSwahili) "IMEZIMWA • Wote bure bila kikomo" else "OFF • Free unlimited TV"
                        },
                        color = if (isCountdownEnabled) CinemaGreen else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = isCountdownEnabled,
                    onCheckedChange = onToggleCountdown,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CinemaRed,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = CinemaDark
                    ),
                    modifier = Modifier.testTag("countdown_toggle_switch")
                )
            }
        }

        // Recent Users Preview
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CinemaCard,
            border = BorderStroke(1.dp, CinemaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (useSwahili) "Watumiaji wa Hivi Karibuni" else "Recent Users",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    TextButton(
                        onClick = { onNavigateTab(1) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (useSwahili) "Ona Wote ($usersCount)" else "View All ($usersCount)",
                            color = CinemaGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (recentUsers.isEmpty()) {
                    Text(
                        text = if (useSwahili) "Hakuna watumiaji waliosajiliwa bado." else "No registered users yet.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    recentUsers.take(3).forEach { u ->
                        AdminUserCompactRow(user = u, onClick = { onUserClick(u) })
                    }
                }
                Text(
                    text = if (useSwahili) "Kumbuka: Orodha hii inaonyesha watumiaji waliosajiliwa kwenye kifaa hiki (local DB). Ili kuona watumiaji wa simu zote mtandaoni, unganisha Firebase Firestore."
                    else "Note: Shows users registered on this device (local DB). Connect Firebase Firestore to view users across all devices.",
                    color = TextMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

        // Recent Notifications History
        AdminSentNotificationsCard(
            notifications = sentNotifications.take(3),
            useSwahili = useSwahili,
            onViewAllClick = { onNavigateTab(5) }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaCard,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = value,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminQuickActionTile(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaSurface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AdminUsersDirectorySection(
    users: List<UserAccountEntity>,
    useSwahili: Boolean,
    onUserClick: (UserAccountEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Online, 2=Admin, 3=Standard

    val filtered = remember(users, searchQuery, filterIndex) {
        users.filter { u ->
            val matchesFilter = when (filterIndex) {
                1 -> u.isLoggedIn
                2 -> u.isAdmin || AdminConstants.isAdminPhone(u.phoneNumber)
                3 -> !(u.isAdmin || AdminConstants.isAdminPhone(u.phoneNumber))
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isBlank() ||
                u.fullName.contains(q, ignoreCase = true) ||
                u.phoneNumber.contains(q, ignoreCase = true) ||
                u.email.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header stats
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CinemaCard,
            border = BorderStroke(1.dp, CinemaCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (useSwahili) "Orodha ya Watumiaji Wote" else "All Registered Users",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (useSwahili) "Jumla: ${users.size} • Hewani: ${users.count { it.isLoggedIn }}"
                        else "Total: ${users.size} • Online: ${users.count { it.isLoggedIn }}",
                        color = CinemaCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(Icons.Rounded.People, contentDescription = null, tint = CinemaCyan, modifier = Modifier.size(28.dp))
            }
        }

        // Search box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = if (useSwahili) "Tafuta jina, simu au email..." else "Search name, phone or email...",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CinemaGold) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CinemaGold,
                unfocusedBorderColor = CinemaBorder,
                focusedContainerColor = CinemaSurface,
                unfocusedContainerColor = CinemaSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_users_search_input")
        )

        // Filter Chips
        val filterLabels = if (useSwahili) {
            listOf("Wote (${users.size})", "Hewani (${users.count { it.isLoggedIn }})", "Msimamizi", "Wateja")
        } else {
            listOf("All (${users.size})", "Online (${users.count { it.isLoggedIn }})", "Admins", "Members")
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filterLabels.indices.toList()) { idx ->
                val active = idx == filterIndex
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) CinemaGold else CinemaCard,
                    border = BorderStroke(1.dp, if (active) CinemaGold else CinemaBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { filterIndex = idx }
                ) {
                    Text(
                        text = filterLabels[idx],
                        color = if (active) CinemaBlack else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Users List
        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CinemaSurface,
                border = BorderStroke(1.dp, CinemaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (useSwahili) "Hakuna mtumiaji anayelingana na utafutaji huu." else "No users match this filter.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            filtered.forEach { user ->
                AdminUserDetailCard(
                    user = user,
                    useSwahili = useSwahili,
                    onClick = { onUserClick(user) }
                )
            }
        }
    }
}

@Composable
private fun AdminUserCompactRow(
    user: UserAccountEntity,
    onClick: () -> Unit
) {
    val isAdmin = user.isAdmin || AdminConstants.isAdminPhone(user.phoneNumber)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CinemaDark)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AdminUserAvatar(user = user, sizeDp = 38)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.fullName.ifBlank { "Mtumiaji" },
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = user.phoneNumber,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isAdmin) CinemaGold.copy(alpha = 0.2f) else CinemaCyan.copy(alpha = 0.16f)
        ) {
            Text(
                text = if (isAdmin) "ADMIN" else "USER",
                color = if (isAdmin) CinemaGold else CinemaCyan,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun AdminUserDetailCard(
    user: UserAccountEntity,
    useSwahili: Boolean,
    onClick: () -> Unit
) {
    val isAdmin = user.isAdmin || AdminConstants.isAdminPhone(user.phoneNumber)
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CinemaCard),
        border = BorderStroke(
            1.dp,
            if (isAdmin) CinemaGold.copy(alpha = 0.5f) else CinemaBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("admin_user_card_${user.phoneNumber}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AdminUserAvatar(user = user, sizeDp = 48)
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(if (user.isLoggedIn) CinemaGreen else TextMuted)
                        .border(2.dp, CinemaCard, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = user.fullName.ifBlank { "Mtumiaji" },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isAdmin) CinemaGold.copy(alpha = 0.2f) else CinemaCyan.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (isAdmin) "ADMIN" else "USER",
                            color = if (isAdmin) CinemaGold else CinemaCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = user.phoneNumber,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                if (user.email.isNotBlank()) {
                    Text(
                        text = user.email,
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${if (useSwahili) "Alijiunga" else "Joined"}: ${formatAdminTimestamp(user.createdTimestamp)}",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AdminUserAvatar(user: UserAccountEntity, sizeDp: Int) {
    val initial = user.fullName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    if (user.photoUrl.isNotBlank() && user.photoUrl.startsWith("http")) {
        AsyncImage(
            model = user.photoUrl,
            contentDescription = user.fullName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(CinemaDark)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(CinemaRed, CinemaGold))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = (sizeDp * 0.4f).sp
            )
        }
    }
}

@Composable
fun AdminUserDetailDialog(
    user: UserAccountEntity,
    useSwahili: Boolean,
    onDeleteUser: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isAdmin = user.isAdmin || AdminConstants.isAdminPhone(user.phoneNumber)
    var showConfirmDelete by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CinemaCard,
            border = BorderStroke(1.dp, if (isAdmin) CinemaGold.copy(alpha = 0.6f) else CinemaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (useSwahili) "Taarifa za Mtumiaji" else "User Details",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdminUserAvatar(user = user, sizeDp = 58)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = user.fullName.ifBlank { "Mtumiaji" },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (user.isLoggedIn) {
                                if (useSwahili) "● Yupo Hewani (Active)" else "● Online (Active)"
                            } else {
                                if (useSwahili) "○ Hayupo Hewani" else "○ Offline"
                            },
                            color = if (user.isLoggedIn) CinemaGreen else TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AdminInfoLine(Icons.Rounded.Phone, if (useSwahili) "Namba ya Simu" else "Phone", user.phoneNumber)
                AdminInfoLine(
                    Icons.Rounded.Email,
                    "Email",
                    user.email.ifBlank { if (useSwahili) "Haijawekwa" else "Not set" }
                )
                AdminInfoLine(
                    Icons.Rounded.Shield,
                    if (useSwahili) "Cheo / Hali" else "Role",
                    if (isAdmin) "Super Admin" else if (useSwahili) "Mtumiaji wa Kawaida" else "Standard User"
                )
                AdminInfoLine(
                    Icons.Rounded.CalendarMonth,
                    if (useSwahili) "Tarehe ya Kujiunga" else "Registered",
                    formatAdminTimestamp(user.createdTimestamp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CinemaBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (useSwahili) "Funga" else "Close", color = TextPrimary)
                    }
                    if (!isAdmin) {
                        Button(
                            onClick = { showConfirmDelete = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (useSwahili) "Futa" else "Remove", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            containerColor = CinemaSurface,
            title = {
                Text(
                    if (useSwahili) "Futa Akaunti?" else "Delete Account?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (useSwahili) "Unataka kumwondoa ${user.fullName} (${user.phoneNumber})?"
                    else "Remove ${user.fullName} (${user.phoneNumber})?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDelete = false
                        onDeleteUser(user.phoneNumber)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed)
                ) {
                    Text(if (useSwahili) "Ndiyo, Futa" else "Yes, Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text(if (useSwahili) "Ghairi" else "Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminInfoLine(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CinemaDark)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = label, color = TextMuted, fontSize = 10.sp)
            Text(text = value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AdminSentNotificationsCard(
    notifications: List<SentNotificationRecord>,
    useSwahili: Boolean,
    onViewAllClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaCard,
        border = BorderStroke(1.dp, CinemaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (useSwahili) "Taarifa Zilizotumwa" else "Sent Notifications",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                if (onViewAllClick != null) {
                    TextButton(
                        onClick = onViewAllClick,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (useSwahili) "Tuma Mpya" else "Send New",
                            color = CinemaGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (notifications.isEmpty()) {
                Text(
                    text = if (useSwahili) "Bado hujatuma taarifa yoyote." else "No notifications sent yet.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            } else {
                notifications.forEach { n ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaDark)
                            .padding(10.dp)
                    ) {
                        Text(text = n.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = n.message, color = TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = formatAdminTimestamp(n.sentAtMillis), color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
