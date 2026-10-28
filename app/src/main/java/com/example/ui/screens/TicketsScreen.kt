package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CinemaTicket
import com.example.ui.components.MoviePosterImage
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
fun TicketsScreen(
    tickets: List<CinemaTicket>,
    language: String,
    onCancelTicket: (String) -> Unit,
    onBrowseMovies: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("tickets_screen_lazy_column")
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (useSwahili) "Tiketi Zangu za Sinema" else "My Cinema Tickets",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (useSwahili) "Pasi za kuingilia kumbi za filamu na msimbo wa QR" else "Digital passes and barcodes for cinema entry",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        if (tickets.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(CinemaDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (useSwahili) "Huna tiketi za sinema zilizokatiwa" else "No active cinema tickets",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (useSwahili) "Chagua filamu inayochezwa sasa kisha bofya 'Kata Tiketi' ili kupata pasi yako ya ukumbini."
                        else "Browse now-playing movies and tap 'Book Tickets' to secure your cinema seats.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onBrowseMovies,
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (useSwahili) "Angalia Filamu za Sinema Sasa" else "Browse Movies In Theaters",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            items(tickets) { ticket ->
                TicketPassCard(
                    ticket = ticket,
                    useSwahili = useSwahili,
                    onCancel = { onCancelTicket(ticket.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun TicketPassCard(
    ticket: CinemaTicket,
    useSwahili: Boolean,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Movie info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .aspectRatio(0.7f)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    MoviePosterImage(
                        posterUrl = ticket.posterUrl,
                        localResId = ticket.localPosterRes,
                        contentDescription = ticket.movieTitle,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.movieTitle,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = ticket.cinemaName,
                        color = CinemaGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = ticket.hall,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(CinemaGreen.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (useSwahili) "IMETHIBITISHWA" else "VALID",
                        color = CinemaGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dashed Divider simulation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CinemaBorder)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Details Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CalendarToday, null, tint = CinemaGold, modifier = Modifier.size(12.dp))
                        Text(text = if (useSwahili) "Tarehe" else "Date", color = TextMuted, fontSize = 10.sp)
                    }
                    Text(text = ticket.date, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.AccessTime, null, tint = CinemaGold, modifier = Modifier.size(12.dp))
                        Text(text = if (useSwahili) "Muda" else "Time", color = TextMuted, fontSize = 10.sp)
                    }
                    Text(text = ticket.time, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.EventSeat, null, tint = CinemaGold, modifier = Modifier.size(12.dp))
                        Text(text = if (useSwahili) "Viti" else "Seats", color = TextMuted, fontSize = 10.sp)
                    }
                    Text(text = ticket.seats.joinToString(", "), color = CinemaRed, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barcode & Pass Code Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Code",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = ticket.ticketCode,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (useSwahili) "Gharama" else "Total"}: ${ticket.totalTzs}",
                            color = CinemaGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(onClick = onCancel) {
                    Text(
                        text = if (useSwahili) "Ghairi" else "Cancel",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
