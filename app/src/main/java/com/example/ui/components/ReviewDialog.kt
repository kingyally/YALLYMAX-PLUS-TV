package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Movie
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ReviewDialog(
    movie: Movie,
    initialRating: Int = 5,
    initialReview: String = "",
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    useSwahili: Boolean = true
) {
    var rating by remember { mutableIntStateOf(if (initialRating > 0) initialRating else 5) }
    var reviewText by remember { mutableStateOf(initialReview) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .testTag("review_dialog_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (useSwahili) "Tathmini Filamu" else "Rate & Review",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = movie.title,
                    color = CinemaGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Star Rating Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Star $i",
                            tint = if (i <= rating) CinemaGold else TextMuted,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { rating = i }
                                .testTag("star_rate_$i")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (rating) {
                        5 -> if (useSwahili) "Bora Zaidi! (Must Watch)" else "Masterpiece!"
                        4 -> if (useSwahili) "Nzuri Sana! (Very Good)" else "Great Movie"
                        3 -> if (useSwahili) "Inaridhisha (Average)" else "Good"
                        2 -> if (useSwahili) "Ya Kawaida (Mediocre)" else "Fair"
                        else -> if (useSwahili) "Haikuniridhisha" else "Poor"
                    },
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = {
                        Text(
                            text = if (useSwahili) "Andika maoni yako hapa..." else "Write your review..."
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("review_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = TextMuted,
                        focusedLabelColor = CinemaRed,
                        unfocusedLabelColor = TextMuted
                    ),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = if (useSwahili) "Ghairi" else "Cancel",
                            color = TextMuted
                        )
                    }

                    Button(
                        onClick = { onSubmit(rating, reviewText) },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        modifier = Modifier.testTag("submit_review_btn")
                    ) {
                        Text(
                            text = if (useSwahili) "Hifadhi Maoni" else "Submit",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
