package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.viewmodel.PaymentTransactionRecord
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class PaymentAnalyticsSummary(
    val todayTotal: Long,
    val todayCount: Int,
    val weekTotal: Long,
    val weekCount: Int,
    val monthTotal: Long,
    val monthCount: Int,
    val allTimeTotal: Long,
    val allTimeCompletedCount: Int,
    val failedCount: Int,
    val timeoutCount: Int,
    val maxSinglePayment: Int,
    val lastSevenDaysBars: List<Pair<String, Long>>
)

private fun formatTzs(amount: Long): String {
    return "TZS ${NumberFormat.getNumberInstance(Locale.US).format(amount)}"
}

private fun startOfDayMillis(daysAgo: Int = 0): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    if (daysAgo > 0) cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
    return cal.timeInMillis
}

private fun startOfMonthMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

private fun computePaymentAnalytics(transactions: List<PaymentTransactionRecord>): PaymentAnalyticsSummary {
    val todayStart = startOfDayMillis(0)
    val weekStart = startOfDayMillis(6)
    val monthStart = startOfMonthMillis()
    val dayLabelFmt = SimpleDateFormat("EEE", Locale.getDefault())

    val completed = transactions.filter { it.isCompleted }
    val todayList = completed.filter { it.timestampMillis >= todayStart }
    val weekList = completed.filter { it.timestampMillis >= weekStart }
    val monthList = completed.filter { it.timestampMillis >= monthStart }

    val bars = (6 downTo 0).map { daysAgo ->
        val dayStart = startOfDayMillis(daysAgo)
        val dayEnd = dayStart + 24L * 60L * 60L * 1000L
        val sum = completed
            .filter { it.timestampMillis in dayStart until dayEnd }
            .sumOf { it.amountTzs.toLong() }
        val label = dayLabelFmt.format(Date(dayStart)).take(3)
        label to sum
    }

    return PaymentAnalyticsSummary(
        todayTotal = todayList.sumOf { it.amountTzs.toLong() },
        todayCount = todayList.size,
        weekTotal = weekList.sumOf { it.amountTzs.toLong() },
        weekCount = weekList.size,
        monthTotal = monthList.sumOf { it.amountTzs.toLong() },
        monthCount = monthList.size,
        allTimeTotal = completed.sumOf { it.amountTzs.toLong() },
        allTimeCompletedCount = completed.size,
        failedCount = transactions.count { it.status.equals("failed", ignoreCase = true) },
        timeoutCount = transactions.count { it.status.equals("timeout", ignoreCase = true) },
        maxSinglePayment = completed.maxOfOrNull { it.amountTzs } ?: 0,
        lastSevenDaysBars = bars
    )
}

/**
 * Compact real revenue overview strip shown inside Admin Dashboard (Tab 0).
 */
@Composable
fun AdminPaymentsDashboardSummaryStrip(
    transactions: List<PaymentTransactionRecord>,
    useSwahili: Boolean,
    onOpenPaymentsTab: () -> Unit
) {
    val stats = remember(transactions) { computePaymentAnalytics(transactions) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, CinemaGreen.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .clickable { onOpenPaymentsTab() }
            .testTag("admin_dashboard_payments_strip"),
        colors = CardDefaults.cardColors(containerColor = CinemaSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(CinemaGreen.copy(alpha = 0.14f), CinemaCard, CinemaDark)
                    )
                )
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
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = "Malipo",
                            tint = CinemaGreen,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (useSwahili) "Dashboard ya Malipo Halisi" else "Real Payments Dashboard",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${if (useSwahili) "Malipo ya Simu" else "Mobile Money"} • ${stats.allTimeCompletedCount} ${if (useSwahili) "miamala imekamilika" else "completed"}",
                            color = CinemaGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (useSwahili) "Zote" else "Open",
                        color = CinemaGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = CinemaGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniRevenuePill(
                    label = if (useSwahili) "Leo" else "Day",
                    value = formatTzs(stats.todayTotal),
                    accent = CinemaCyan,
                    modifier = Modifier.weight(1f)
                )
                MiniRevenuePill(
                    label = if (useSwahili) "Wiki" else "Week",
                    value = formatTzs(stats.weekTotal),
                    accent = CinemaGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniRevenuePill(
                    label = if (useSwahili) "Mwezi" else "Month",
                    value = formatTzs(stats.monthTotal),
                    accent = CinemaRed,
                    modifier = Modifier.weight(1f)
                )
                MiniRevenuePill(
                    label = if (useSwahili) "Total Max" else "All-Time",
                    value = formatTzs(stats.allTimeTotal),
                    accent = CinemaGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniRevenuePill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CinemaBlack.copy(alpha = 0.55f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = label, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Full real payments analytics dashboard shown in Admin Panel -> Malipo (Tab 6).
 */
@Composable
fun AdminPaymentsDashboardFullSection(
    transactions: List<PaymentTransactionRecord>,
    useSwahili: Boolean
) {
    val stats = remember(transactions) { computePaymentAnalytics(transactions) }
    var selectedFilter by remember { mutableStateOf("all") }

    val filteredTransactions = remember(transactions, selectedFilter) {
        val todayStart = startOfDayMillis(0)
        val weekStart = startOfDayMillis(6)
        val monthStart = startOfMonthMillis()
        when (selectedFilter) {
            "today" -> transactions.filter { it.timestampMillis >= todayStart }
            "week" -> transactions.filter { it.timestampMillis >= weekStart }
            "month" -> transactions.filter { it.timestampMillis >= monthStart }
            "completed" -> transactions.filter { it.isCompleted }
            "failed" -> transactions.filter { !it.isCompleted }
            else -> transactions
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Total Max Hero Revenue Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, CinemaGreen.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                .testTag("admin_payments_total_max_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(CinemaGreen.copy(alpha = 0.22f), CinemaCard, CinemaDark)
                        )
                    )
                    .padding(18.dp)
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(CinemaGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.TrendingUp, null, tint = CinemaGreen, modifier = Modifier.size(22.dp))
                        }
                        Text(
                            text = if (useSwahili) "JUMLA KUU (TOTAL MAX)" else "ALL-TIME REVENUE (TOTAL MAX)",
                            color = CinemaGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CinemaBlack.copy(alpha = 0.55f))
                            .border(1.dp, CinemaGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "LIVE REAL DATA",
                            color = CinemaGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = formatTzs(stats.allTimeTotal),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✅ ${stats.allTimeCompletedCount} ${if (useSwahili) "imekamilika" else "paid"}",
                        color = CinemaGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "❌ ${stats.failedCount + stats.timeoutCount} ${if (useSwahili) "haijakamilika" else "failed"}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    if (stats.maxSinglePayment > 0) {
                        Text(
                            text = "Max: ${formatTzs(stats.maxSinglePayment.toLong())}",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2x2 KPI Grid: Siku (Leo), Wiki, Mwezi, Mafanikio %
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PaymentKpiCard(
                title = if (useSwahili) "Leo (Siku)" else "Today (Daily)",
                amountText = formatTzs(stats.todayTotal),
                countText = "${stats.todayCount} ${if (useSwahili) "miamala" else "payments"}",
                icon = Icons.Rounded.Today,
                accent = CinemaCyan,
                modifier = Modifier.weight(1f)
            )
            PaymentKpiCard(
                title = if (useSwahili) "Wiki Hii (Siku 7)" else "This Week (7d)",
                amountText = formatTzs(stats.weekTotal),
                countText = "${stats.weekCount} ${if (useSwahili) "miamala" else "payments"}",
                icon = Icons.Rounded.DateRange,
                accent = CinemaGold,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PaymentKpiCard(
                title = if (useSwahili) "Mwezi Huu" else "This Month",
                amountText = formatTzs(stats.monthTotal),
                countText = "${stats.monthCount} ${if (useSwahili) "miamala" else "payments"}",
                icon = Icons.Rounded.CalendarMonth,
                accent = CinemaRed,
                modifier = Modifier.weight(1f)
            )
            val totalAttempts = (stats.allTimeCompletedCount + stats.failedCount + stats.timeoutCount).coerceAtLeast(1)
            val successRate = if (transactions.isEmpty()) 0 else (stats.allTimeCompletedCount * 100) / totalAttempts
            PaymentKpiCard(
                title = if (useSwahili) "Kiwango cha Mafanikio" else "Success Rate",
                amountText = "$successRate%",
                countText = "${transactions.size} ${if (useSwahili) "majaribio yote" else "total attempts"}",
                icon = Icons.Rounded.CheckCircle,
                accent = CinemaGreen,
                modifier = Modifier.weight(1f)
            )
        }

        // Period Share Progress Comparison + 7-Day Real Bar Chart
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.BarChart, null, tint = CinemaGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (useSwahili) "Grafu ya Mapato ya Siku 7 Zilizopita" else "Last 7 Days Real Revenue",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                SevenDayRevenueBarChart(bars = stats.lastSevenDaysBars)

                val denom = stats.allTimeTotal.coerceAtLeast(1L).toFloat()
                RevenueShareBar(
                    label = if (useSwahili) "Leo vs Total Max" else "Today vs All-Time",
                    valueText = formatTzs(stats.todayTotal),
                    progress = (stats.todayTotal / denom).coerceIn(0f, 1f),
                    color = CinemaCyan
                )
                RevenueShareBar(
                    label = if (useSwahili) "Wiki vs Total Max" else "Week vs All-Time",
                    valueText = formatTzs(stats.weekTotal),
                    progress = (stats.weekTotal / denom).coerceIn(0f, 1f),
                    color = CinemaGold
                )
                RevenueShareBar(
                    label = if (useSwahili) "Mwezi vs Total Max" else "Month vs All-Time",
                    valueText = formatTzs(stats.monthTotal),
                    progress = (stats.monthTotal / denom).coerceIn(0f, 1f),
                    color = CinemaRed
                )
            }
        }

        // Real Transactions Filter & List
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.ReceiptLong, null, tint = CinemaGold, modifier = Modifier.size(18.dp))
            Text(
                text = if (useSwahili) "Miamala Halisi ya Malipo (${filteredTransactions.size})" else "Real Payment Transactions (${filteredTransactions.size})",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        val filters = listOf(
            "all" to (if (useSwahili) "Zote" else "All"),
            "today" to (if (useSwahili) "Leo" else "Today"),
            "week" to (if (useSwahili) "Wiki" else "Week"),
            "month" to (if (useSwahili) "Mwezi" else "Month"),
            "completed" to (if (useSwahili) "Zilizokamilika" else "Paid"),
            "failed" to (if (useSwahili) "Zilizoshindwa" else "Failed")
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(filters) { (key, label) ->
                val isSelected = selectedFilter == key
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) CinemaRed else CinemaDark)
                        .border(1.dp, if (isSelected) CinemaRed else CinemaBorder, RoundedCornerShape(18.dp))
                        .clickable { selectedFilter = key }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("payment_filter_$key")
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        if (filteredTransactions.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CinemaBorder, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = CinemaDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, null, tint = TextMuted, modifier = Modifier.size(30.dp))
                    Text(
                        text = if (useSwahili) "Bado hakuna miamala halisi hapa" else "No real transactions yet",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (useSwahili) "Kila malipo yanapokamilika (au kushindwa), yataingia hapa kiotomatiki bila namba za bandia."
                        else "Every real payment will appear here automatically once processed.",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            filteredTransactions.take(40).forEach { tx ->
                PaymentTransactionRow(tx = tx, useSwahili = useSwahili)
            }
        }
    }
}

@Composable
private fun PaymentKpiCard(
    title: String,
    amountText: String,
    countText: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amountText,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countText,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SevenDayRevenueBarChart(
    bars: List<Pair<String, Long>>
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L).toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CinemaDark)
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.46f

            // Subtle baseline
            drawLine(
                color = CinemaBorder,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )

            bars.forEachIndexed { idx, (_, value) ->
                val ratio = (value.toFloat() / maxVal).coerceIn(0f, 1f)
                val barHeight = if (value > 0L) (size.height * ratio).coerceAtLeast(10f) else 4f
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight

                drawRoundRect(
                    color = when {
                        value <= 0L -> CinemaBorder.copy(alpha = 0.45f)
                        idx == bars.lastIndex -> CinemaGreen
                        else -> CinemaGold
                    },
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEachIndexed { idx, (label, value) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        color = if (idx == bars.lastIndex) CinemaGreen else TextMuted,
                        fontSize = 10.sp,
                        fontWeight = if (idx == bars.lastIndex) FontWeight.Bold else FontWeight.Medium
                    )
                    if (value > 0L) {
                        Text(
                            text = if (value >= 1000) "${value / 1000}k" else value.toString(),
                            color = CinemaGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RevenueShareBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextSecondary, fontSize = 11.sp)
            Text(text = valueText, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = CinemaDark
        )
    }
}

@Composable
private fun PaymentTransactionRow(
    tx: PaymentTransactionRecord,
    useSwahili: Boolean
) {
    val (statusLabel, statusColor, statusIcon) = when {
        tx.isCompleted -> Triple(if (useSwahili) "IMEKAMILIKA" else "PAID", CinemaGreen, Icons.Rounded.CheckCircle)
        tx.status.equals("pending", ignoreCase = true) -> Triple(if (useSwahili) "INASUBIRI PIN" else "PENDING", CinemaCyan, Icons.Rounded.Timer)
        tx.status.equals("timeout", ignoreCase = true) -> Triple(if (useSwahili) "MUDA UMEISHA" else "TIMEOUT", CinemaGold, Icons.Rounded.Timer)
        else -> Triple(if (useSwahili) "IMESHINDWA" else "FAILED", CinemaRed, Icons.Rounded.ErrorOutline)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(statusColor.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(statusIcon, contentDescription = statusLabel, tint = statusColor, modifier = Modifier.size(19.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.planName} • ${tx.provider}",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tx.phoneNumber} • Ref: ${tx.orderId.take(14)}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(tx.timestampMillis)),
                    color = TextMuted,
                    fontSize = 9.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTzs(tx.amountTzs.toLong()),
                    color = if (tx.isCompleted) CinemaGreen else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = statusLabel, color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
