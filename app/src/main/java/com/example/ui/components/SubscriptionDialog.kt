package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.HarakaPayService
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

data class TvSubscriptionPlan(
    val id: String,
    val name: String,
    val days: Int,
    val priceTzs: String,
    val badge: String,
    val isPopular: Boolean = false,
    val benefits: List<String>
)

@Composable
fun SubscriptionDialog(
    userPhone: String,
    plans: List<TvSubscriptionPlan>,
    harakaPayApiKey: String = "hpk_abb3eb44fe33eb7fe2876a2c2348934f301edbea3c8072da",
    harakaPayMerchantId: String = "M-KINGALLY-01",
    useSwahili: Boolean = true,
    onSubscribe: (planName: String, days: Int, priceTzs: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPlanIndex by remember { mutableIntStateOf(2.coerceAtMost((plans.size - 1).coerceAtLeast(0))) }
    var paymentPhone by remember { mutableStateOf(userPhone.ifEmpty { "0655779081" }) }
    val paymentProviders = listOf("M-Pesa (Vodacom)", "TigoPesa (Tigo)", "Airtel Money", "HaloPesa")
    var selectedProviderIndex by remember { mutableIntStateOf(0) }

    var isProcessingPayment by remember { mutableStateOf(false) }
    var paymentStepMessage by remember { mutableStateOf("") }

    LaunchedEffect(isProcessingPayment) {
        if (isProcessingPayment) {
            val selectedPlan = plans.getOrNull(selectedPlanIndex) ?: plans.firstOrNull() ?: return@LaunchedEffect
            val cleanPrice = selectedPlan.priceTzs.filter { it.isDigit() }.toIntOrNull() ?: 1000
            val providerName = paymentProviders[selectedProviderIndex]

            paymentStepMessage = if (useSwahili)
                "⚡ Inawasiliana na seva ya HarakaPay (harakapay.net)..."
            else
                "⚡ Connecting to HarakaPay server (harakapay.net)..."
            delay(1200)

            paymentStepMessage = if (useSwahili)
                "📱 Ombi la USSD Push limetumwa kwenye simu yako ($paymentPhone). Tafadhali weka PIN ya $providerName..."
            else
                "📱 USSD Push prompt sent to your phone ($paymentPhone). Please enter your $providerName PIN..."

            val response = HarakaPayService.requestUssdPushPayment(
                apiKey = harakaPayApiKey,
                merchantId = harakaPayMerchantId,
                phoneNumber = paymentPhone,
                amountTzs = cleanPrice,
                planName = selectedPlan.name,
                provider = providerName
            )

            delay(2000)

            if (response.success) {
                paymentStepMessage = if (useSwahili)
                    "✅ Malipo ya TZS ${selectedPlan.priceTzs} yamethibitishwa na HarakaPay! Muamala: ${response.transactionId.take(14)}. Inawezesha..."
                else
                    "✅ Payment of TZS ${selectedPlan.priceTzs} confirmed by HarakaPay! Ref: ${response.transactionId.take(14)}. Activating..."
                delay(1200)
                isProcessingPayment = false
                onSubscribe(selectedPlan.name, selectedPlan.days, selectedPlan.priceTzs)
            } else {
                paymentStepMessage = "❌ HarakaPay: ${response.message}"
                delay(2200)
                isProcessingPayment = false
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isProcessingPayment) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CinemaBlack.copy(alpha = 0.95f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, CinemaRed.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .testTag("subscription_paywall_dialog"),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Header Bar with HarakaPay badge
                    item {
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
                                        .size(40.dp)
                                        .background(CinemaRed, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = "Unlock",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "YALLYMAX PLUS TV",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Bolt, null, tint = CinemaGold, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "Automatic Payment via harakapay.net",
                                            color = CinemaGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                enabled = !isProcessingPayment,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(CinemaDark, CircleShape)
                            ) {
                                Icon(Icons.Default.Close, "Funga", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Trial Expired Notice Banner
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CinemaRed.copy(alpha = 0.15f))
                                .border(1.dp, CinemaRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(CinemaRed, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = "Timer",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (useSwahili) "Muda wa Bure (1:30) Umekwisha!" else "Free 1:30 Trial Expired!",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (useSwahili) "Tazama chaneli zote 82+ bila kikomo kwa kulipia kifurushi kupitia HarakaPay (USSD Push ya papo hapo):"
                                        else "Stream all 82+ channels unlimited with HarakaPay instant USSD Push checkout:",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    // Plan Selection Cards
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (useSwahili) "1. Chagua Kifurushi (Bei za Admin)" else "1. Select Pass (Admin Pricing)",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TZS",
                                color = CinemaGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    items(plans.indices.toList()) { index ->
                        val plan = plans[index]
                        val isSelected = selectedPlanIndex == index

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedPlanIndex = index }
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) CinemaRed else CinemaBorder,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) CinemaDark else CinemaCard
                            )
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
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) CinemaRed else CinemaBorder),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = plan.name,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (plan.isPopular) CinemaGold else CinemaRed.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = plan.badge,
                                            color = if (plan.isPopular) Color.Black else CinemaGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        plan.benefits.forEach { benefit ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(vertical = 1.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = CinemaGreen,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = benefit,
                                                    color = TextMuted,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "TZS ${plan.priceTzs}",
                                            color = CinemaGold,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "harakapay.net push",
                                            color = TextMuted,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Payment Provider Selection
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (useSwahili) "2. Chagua Mtandao wa Malipo" else "2. Mobile Money Network",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(paymentProviders.indices.toList()) { index ->
                                val provider = paymentProviders[index]
                                val isSelected = selectedProviderIndex == index
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) CinemaRed else CinemaDark)
                                        .border(1.dp, if (isSelected) CinemaGold else CinemaBorder, RoundedCornerShape(10.dp))
                                        .clickable { selectedProviderIndex = index }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = provider,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Phone Number for Payment
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (useSwahili) "3. Namba ya Simu itakayopokea USSD Push" else "3. Mobile Money Phone Number",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = paymentPhone,
                            onValueChange = { paymentPhone = it },
                            placeholder = { Text("07XXXXXXXX au 06XXXXXXXX") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, null, tint = CinemaRed)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CinemaDark,
                                unfocusedContainerColor = CinemaDark,
                                focusedBorderColor = CinemaRed,
                                unfocusedBorderColor = CinemaBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Payment processing indicator or Action Button
                    item {
                        Spacer(modifier = Modifier.height(20.dp))

                        if (isProcessingPayment) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CinemaDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = CinemaRed,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = paymentStepMessage,
                                        color = CinemaGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        } else {
                            val selectedPlan = plans.getOrNull(selectedPlanIndex) ?: plans.firstOrNull()
                            val priceStr = selectedPlan?.priceTzs ?: "1,000"

                            Button(
                                onClick = {
                                    if (paymentPhone.trim().isNotEmpty()) {
                                        isProcessingPayment = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_subscription_payment_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Payment, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (useSwahili) "Lipa TZS $priceStr Kupitia HarakaPay" else "Pay TZS $priceStr with HarakaPay",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Security, null, tint = CinemaGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Automated Payment Gateway: harakapay.net | Salama & Haraka",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
