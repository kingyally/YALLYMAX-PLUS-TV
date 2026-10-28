package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CinemaVenue
import com.example.data.model.Movie
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaCyan
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TicketBookingDialog(
    movie: Movie,
    venues: List<CinemaVenue>,
    selectedVenue: CinemaVenue?,
    selectedDate: String,
    selectedTime: String,
    selectedSeats: Set<String>,
    onSelectVenue: (CinemaVenue) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectTime: (String) -> Unit,
    onToggleSeat: (String) -> Unit,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
    useSwahili: Boolean = true
) {
    val dates = listOf("Leo, 28 Okt", "Kesho, 29 Okt", "Ijumaa, 30 Okt", "Jumamosi, 31 Okt")
    val venue = selectedVenue ?: venues.first()
    val scrollState = rememberScrollState()

    val rows = listOf("A", "B", "C", "D", "E")
    val cols = listOf(1, 2, 3, 4, 5, 6)

    // Pre-occupied mock seats
    val reservedSeats = setOf("B2", "B3", "C4", "E1", "E2")

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(20.dp))
                .testTag("booking_dialog_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (useSwahili) "Kata Tiketi ya Sinema" else "Book Movie Tickets",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = movie.title,
                            color = CinemaGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(32.dp)
                            .background(CinemaDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Funga",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Cinema Venue Selection
                Text(
                    text = if (useSwahili) "1. Chagua Jumba la Sinema" else "1. Select Cinema",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(venues) { v ->
                        val isSelected = v.id == venue.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CinemaRed else CinemaDark)
                                .clickable { onSelectVenue(v) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = v.name,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = v.hall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Date Selection
                Text(
                    text = if (useSwahili) "2. Tarehe na Siku" else "2. Select Date",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dates) { d ->
                        val isSelected = d == selectedDate
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CinemaGold else CinemaDark)
                                .clickable { onSelectDate(d) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = d,
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Showtime Selection
                Text(
                    text = if (useSwahili) "3. Saa ya Maonyesho" else "3. Select Showtime",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    venue.showtimes.forEach { time ->
                        val isSelected = time == selectedTime
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    if (isSelected) CinemaRed else CinemaBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .background(if (isSelected) CinemaRed.copy(alpha = 0.25f) else CinemaDark)
                                .clickable { onSelectTime(time) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = time,
                                color = if (isSelected) CinemaRed else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cinema Screen Arc Indicator
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(6.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, CinemaCyan, Color.Transparent)
                                ),
                                RoundedCornerShape(3.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (useSwahili) "SKRINI KUU YA SINEMA" else "CINEMA SCREEN",
                        color = CinemaCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Seats Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    rows.forEach { r ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = r,
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(12.dp)
                            )

                            cols.forEach { c ->
                                val seatCode = "$r$c"
                                val isReserved = reservedSeats.contains(seatCode)
                                val isSelected = selectedSeats.contains(seatCode)

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when {
                                                isReserved -> Color.White.copy(alpha = 0.1f)
                                                isSelected -> CinemaRed
                                                else -> CinemaDark
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) CinemaRed else CinemaBorder,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable(enabled = !isReserved) {
                                            onToggleSeat(seatCode)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$c",
                                        color = when {
                                            isReserved -> TextMuted.copy(alpha = 0.4f)
                                            isSelected -> Color.White
                                            else -> TextSecondary
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SeatLegendItem(color = CinemaDark, label = if (useSwahili) "Iko Wazi" else "Available")
                    SeatLegendItem(color = CinemaRed, label = if (useSwahili) "Uliyochagua" else "Selected")
                    SeatLegendItem(color = Color.White.copy(alpha = 0.2f), label = if (useSwahili) "Imejaa" else "Reserved")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total Summary & Confirm Button
                val seatCount = selectedSeats.size
                val totalPrice = 14000 * seatCount
                val totalStr = String.format("%,d TZS", totalPrice)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${if (useSwahili) "Viti" else "Seats"}: ${selectedSeats.sorted().joinToString(", ")}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = totalStr,
                            color = CinemaGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        modifier = Modifier.testTag("confirm_booking_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = "Thibitisha",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (useSwahili) "Thibitisha Tiketi" else "Confirm Booking",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}
