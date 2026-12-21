package com.example.ui.components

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MAX_POLL_ATTEMPTS = 35
private const val FAST_POLL_INTERVAL_MS = 2000L
private const val NORMAL_POLL_INTERVAL_MS = 3000L
private const val TOTAL_POLL_SECONDS = 95

private enum class PaymentFlowState {
    IDLE,
    INITIATING,
    WAITING_PIN,
    CHECKING_NOW,
    CONFIRMED,
    TIMEOUT,
    FAILED
}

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
    harakaPayApiKey: String = "",
    harakaPayMerchantId: String = "",
    useSwahili: Boolean = true,
    onSubscribe: (planName: String, days: Int, priceTzs: String) -> Unit,
    onPaymentEvent: (orderId: String, phone: String, planName: String, provider: String, amountTzs: Int, status: String) -> Unit = { _, _, _, _, _, _ -> },
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var activeJob by remember { mutableStateOf<Job?>(null) }

    var selectedPlanIndex by remember {
        mutableIntStateOf(2.coerceAtMost((plans.size - 1).coerceAtLeast(0)))
    }
    var paymentPhone by remember { mutableStateOf(userPhone.trim()) }
    val paymentProviders = listOf("M-Pesa (Vodacom)", "Mixx by Yas / Tigo", "Airtel Money", "HaloPesa")
    var selectedProviderIndex by remember { mutableIntStateOf(0) }

    var flowState by remember { mutableStateOf(PaymentFlowState.IDLE) }
    var paymentStepMessage by remember { mutableStateOf("") }
    var pendingOrderId by remember { mutableStateOf("") }
    var secondsRemaining by remember { mutableIntStateOf(TOTAL_POLL_SECONDS) }
    var lockedPlan by remember { mutableStateOf<TvSubscriptionPlan?>(null) }
    var lockedAmount by remember { mutableIntStateOf(0) }

    val inputsLocked = flowState == PaymentFlowState.INITIATING ||
        flowState == PaymentFlowState.WAITING_PIN ||
        flowState == PaymentFlowState.CHECKING_NOW ||
        flowState == PaymentFlowState.CONFIRMED

    // Pre-warm DNS & TLS immediately when the dialog opens so USSD Push fires faster on tap.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        HarakaPayService.warmUpConnection()
    }

    DisposableEffect(Unit) {
        onDispose {
            activeJob?.cancel()
            activeJob = null
        }
    }

    suspend fun confirmIfPaid(plan: TvSubscriptionPlan, expectedAmount: Int, orderId: String): Boolean {
        val statusRes = HarakaPayService.checkPaymentStatus(harakaPayApiKey, orderId)
        val sanitizedPhone = HarakaPayService.sanitizeTanzanianPhone(paymentPhone)
        val providerName = paymentProviders[selectedProviderIndex]
        if (statusRes.isPaid) {
            if (statusRes.matchesExpectedAmount(expectedAmount)) {
                val paidAmount = if (statusRes.amount > 0) statusRes.amount else expectedAmount
                onPaymentEvent(orderId, sanitizedPhone, plan.name, providerName, paidAmount, "completed")
                flowState = PaymentFlowState.CONFIRMED
                paymentStepMessage = if (useSwahili) {
                    "Malipo ya TZS ${plan.priceTzs} yamethibitishwa! Ref: $orderId. Inafungua kifurushi..."
                } else {
                    "Payment of TZS ${plan.priceTzs} confirmed! Ref: $orderId. Unlocking plan..."
                }
                delay(350)
                onSubscribe(plan.name, plan.days, plan.priceTzs)
                return true
            } else {
                onPaymentEvent(orderId, sanitizedPhone, plan.name, providerName, statusRes.amount, "failed")
                flowState = PaymentFlowState.FAILED
                paymentStepMessage = if (useSwahili) {
                    "Kiasi kilicholipwa (TZS ${statusRes.amount}) hakilingani na bei ya kifurushi (TZS $expectedAmount). Ref: $orderId"
                } else {
                    "Paid amount (TZS ${statusRes.amount}) does not match plan price (TZS $expectedAmount). Ref: $orderId"
                }
                return true
            }
        }

        if (statusRes.isTerminalFailure) {
            onPaymentEvent(orderId, sanitizedPhone, plan.name, providerName, expectedAmount, "failed")
            flowState = PaymentFlowState.FAILED
            val reason = statusRes.error ?: statusRes.normalizedStatus.replaceFirstChar { it.uppercase() }
            paymentStepMessage = if (useSwahili) {
                "Malipo hayakukamilika ($reason). Tafadhali jaribu tena."
            } else {
                "Payment did not complete ($reason). Please try again."
            }
            return true
        }
        return false
    }

    fun startPollingLoop(plan: TvSubscriptionPlan, expectedAmount: Int, orderId: String, providerName: String) {
        activeJob?.cancel()
        activeJob = scope.launch {
            try {
                flowState = PaymentFlowState.WAITING_PIN
                val sanitized = HarakaPayService.sanitizeTanzanianPhone(paymentPhone)
                paymentStepMessage = if (useSwahili) {
                    "Ombi la USSD Push limetumwa kwenda $sanitized. Weka PIN ya $providerName kukamilisha. Tutaangalia malipo kiotomatiki."
                } else {
                    "USSD Push sent to $sanitized. Enter your $providerName PIN to finish. We verify automatically."
                }

                var elapsedMs = 0L
                for (attempt in 1..MAX_POLL_ATTEMPTS) {
                    val waitMs = if (attempt <= 10) FAST_POLL_INTERVAL_MS else NORMAL_POLL_INTERVAL_MS
                    secondsRemaining = (TOTAL_POLL_SECONDS - (elapsedMs / 1000L).toInt()).coerceAtLeast(1)
                    delay(waitMs)
                    elapsedMs += waitMs
                    val resolved = confirmIfPaid(plan, expectedAmount, orderId)
                    if (resolved) return@launch
                }

                secondsRemaining = 0
                onPaymentEvent(orderId, sanitized, plan.name, providerName, expectedAmount, "timeout")
                flowState = PaymentFlowState.TIMEOUT
                paymentStepMessage = if (useSwahili) {
                    "Muda wa kusubiri umeisha kabla ya uthibitisho. Kama tayari umeweka PIN, bonyeza 'Angalia Tena' hapa chini."
                } else {
                    "Auto-check timed out before confirmation. If you already entered your PIN, tap 'Check Status' below."
                }
            } catch (_: CancellationException) {
                // Handled by user cancel or dialog close.
            }
        }
    }

    fun startAutomaticPayment() {
        val selectedPlan = plans.getOrNull(selectedPlanIndex) ?: plans.firstOrNull() ?: return
        val cleanPrice = selectedPlan.priceTzs.filter { it.isDigit() }.toIntOrNull() ?: 1000
        val providerName = paymentProviders[selectedProviderIndex]

        if (harakaPayApiKey.isBlank()) {
            flowState = PaymentFlowState.FAILED
            paymentStepMessage = if (useSwahili) {
                "Mfumo wa malipo haujasanidiwa bado. Tafadhali wasiliana na huduma kwa wateja."
            } else {
                "Payment system is not configured yet. Please contact support."
            }
            return
        }

        if (!HarakaPayService.isValidTanzanianPhone(paymentPhone)) {
            flowState = PaymentFlowState.FAILED
            paymentStepMessage = if (useSwahili) {
                "Weka namba sahihi ya simu ya Tanzania (07XXXXXXXX au 06XXXXXXXX)."
            } else {
                "Enter a valid Tanzanian mobile money number (07XXXXXXXX or 06XXXXXXXX)."
            }
            return
        }

        activeJob?.cancel()
        lockedPlan = selectedPlan
        lockedAmount = cleanPrice
        pendingOrderId = ""

        activeJob = scope.launch {
            try {
                flowState = PaymentFlowState.INITIATING
                paymentStepMessage = if (useSwahili) {
                    "Inatuma ombi la USSD Push kwenye simu yako..."
                } else {
                    "Sending USSD Push request to your phone..."
                }

                val response = HarakaPayService.requestUssdPushPayment(
                    apiKey = harakaPayApiKey,
                    merchantId = harakaPayMerchantId,
                    phoneNumber = paymentPhone,
                    amountTzs = cleanPrice,
                    planName = selectedPlan.name,
                    provider = providerName
                )

                if (response.success && response.orderId.isNotBlank()) {
                    pendingOrderId = response.orderId
                    val sanitized = HarakaPayService.sanitizeTanzanianPhone(paymentPhone)
                    onPaymentEvent(response.orderId, sanitized, selectedPlan.name, providerName, cleanPrice, "pending")
                    startPollingLoop(selectedPlan, cleanPrice, response.orderId, providerName)
                } else {
                    val sanitized = HarakaPayService.sanitizeTanzanianPhone(paymentPhone)
                    val failedRef = response.orderId.ifBlank { "hp_fail_${System.currentTimeMillis()}" }
                    onPaymentEvent(failedRef, sanitized, selectedPlan.name, providerName, cleanPrice, "failed")
                    flowState = PaymentFlowState.FAILED
                    paymentStepMessage = response.message
                }
            } catch (_: CancellationException) {
                // Cancelled.
            }
        }
    }

    fun checkStatusNow() {
        val plan = lockedPlan ?: plans.getOrNull(selectedPlanIndex) ?: return
        val orderId = pendingOrderId
        if (orderId.isBlank()) return
        val providerName = paymentProviders[selectedProviderIndex]
        val wasWaiting = flowState == PaymentFlowState.WAITING_PIN

        activeJob?.cancel()
        activeJob = scope.launch {
            try {
                flowState = PaymentFlowState.CHECKING_NOW
                paymentStepMessage = if (useSwahili) {
                    "Inathibitisha hali ya muamala ($orderId)..."
                } else {
                    "Verifying transaction status ($orderId)..."
                }
                val resolved = confirmIfPaid(plan, lockedAmount, orderId)
                if (!resolved) {
                    if (wasWaiting) {
                        startPollingLoop(plan, lockedAmount, orderId, providerName)
                    } else {
                        flowState = PaymentFlowState.TIMEOUT
                        paymentStepMessage = if (useSwahili) {
                            "Muamala bado unashughulikiwa au haujalipwa bado. Jaribu kuangalia tena baada ya sekunde chache."
                        } else {
                            "Transaction is still processing or unpaid. Please check again in a few seconds."
                        }
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled.
            }
        }
    }

    fun cancelPaymentFlow() {
        activeJob?.cancel()
        activeJob = null
        flowState = PaymentFlowState.IDLE
        paymentStepMessage = ""
        pendingOrderId = ""
        lockedPlan = null
    }

    Dialog(
        onDismissRequest = {
            if (flowState != PaymentFlowState.INITIATING && flowState != PaymentFlowState.CONFIRMED) {
                activeJob?.cancel()
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CinemaBlack.copy(alpha = 0.95f))
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                        .padding(horizontal = 16.dp, vertical = 16.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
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
                                        text = "YALLYMOVIES PLUS",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Bolt, null, tint = CinemaGold, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = if (useSwahili) "Malipo Salama ya Kiotomatiki" else "Secure Automatic Payment",
                                            color = CinemaGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    activeJob?.cancel()
                                    onDismiss()
                                },
                                enabled = flowState != PaymentFlowState.INITIATING && flowState != PaymentFlowState.CONFIRMED,
                                modifier = Modifier.testTag("close_subscription_dialog_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(CinemaDark, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Close, "Funga", tint = TextMuted, modifier = Modifier.size(18.dp))
                                }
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
                                        text = if (useSwahili) "Lipia kifurushi kwa USSD Push. Akaunti inafunguliwa kiotomatiki mara tu malipo yako yakithibitishwa."
                                        else "Pay via instant USSD Push. Access unlocks automatically once your payment is confirmed.",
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
                                text = if (useSwahili) "1. Chagua Kifurushi" else "1. Select Pass",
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
                                .clickable(enabled = !inputsLocked) { selectedPlanIndex = index }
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
                                    Column(modifier = Modifier.weight(1f)) {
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
                                            text = if (useSwahili) "SALAMA" else "SECURE",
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
                                        .clickable(enabled = !inputsLocked) { selectedProviderIndex = index }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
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
                            text = if (useSwahili) "3. Namba ya Simu ya USSD Push" else "3. Mobile Money Phone Number",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = paymentPhone,
                            onValueChange = { if (!inputsLocked) paymentPhone = it },
                            enabled = !inputsLocked,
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
                                disabledContainerColor = CinemaDark.copy(alpha = 0.6f),
                                focusedBorderColor = CinemaRed,
                                unfocusedBorderColor = CinemaBorder,
                                disabledBorderColor = CinemaBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Payment Status & Action Buttons
                    item {
                        Spacer(modifier = Modifier.height(18.dp))

                        when (flowState) {
                            PaymentFlowState.INITIATING,
                            PaymentFlowState.WAITING_PIN,
                            PaymentFlowState.CHECKING_NOW -> {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CinemaGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = CinemaDark),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = CinemaGold,
                                                strokeWidth = 3.dp,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = when (flowState) {
                                                        PaymentFlowState.INITIATING -> if (useSwahili) "Inatuma USSD Push..." else "Sending USSD Push..."
                                                        PaymentFlowState.CHECKING_NOW -> if (useSwahili) "Inathibitisha..." else "Verifying..."
                                                        else -> if (useSwahili) "Inasubiri PIN (${secondsRemaining}s)" else "Waiting for PIN (${secondsRemaining}s)"
                                                    },
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = paymentStepMessage,
                                                    color = CinemaGold,
                                                    fontSize = 11.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }

                                        if (pendingOrderId.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(CinemaCard)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "Order ID: $pendingOrderId",
                                                    color = TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        if (flowState == PaymentFlowState.WAITING_PIN) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { checkStatusNow() },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("check_payment_status_btn")
                                                ) {
                                                    Icon(Icons.Default.Refresh, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (useSwahili) "Angalia Sasa" else "Check Now",
                                                        color = Color.Black,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = { cancelPaymentFlow() },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("cancel_payment_btn")
                                                ) {
                                                    Text(
                                                        text = if (useSwahili) "Ghairi" else "Cancel",
                                                        color = TextSecondary,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            PaymentFlowState.CONFIRMED -> {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CinemaGreen, RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = CinemaGreen.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Confirmed",
                                            tint = CinemaGreen,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Text(
                                            text = paymentStepMessage,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }

                            PaymentFlowState.TIMEOUT -> {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CinemaGold, RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = CinemaDark),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = paymentStepMessage,
                                            color = CinemaGold,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )
                                        if (pendingOrderId.isNotBlank()) {
                                            Text(
                                                text = "Order ID: $pendingOrderId",
                                                color = TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { checkStatusNow() },
                                                colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("check_payment_status_btn")
                                            ) {
                                                Text(
                                                    text = if (useSwahili) "Angalia Tena" else "Check Status",
                                                    color = Color.Black,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { cancelPaymentFlow() },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("retry_payment_btn")
                                            ) {
                                                Text(
                                                    text = if (useSwahili) "Anza Upya" else "Start Over",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            PaymentFlowState.FAILED -> {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CinemaRed, RoundedCornerShape(14.dp)),
                                    colors = CardDefaults.cardColors(containerColor = CinemaRed.copy(alpha = 0.14f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = "Error",
                                            tint = CinemaRed,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = paymentStepMessage,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val selectedPlan = plans.getOrNull(selectedPlanIndex) ?: plans.firstOrNull()
                                val priceStr = selectedPlan?.priceTzs ?: "1,000"
                                Button(
                                    onClick = { startAutomaticPayment() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("retry_payment_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (useSwahili) "Jaribu Tena (TZS $priceStr)" else "Retry Payment (TZS $priceStr)",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            PaymentFlowState.IDLE -> {
                                val selectedPlan = plans.getOrNull(selectedPlanIndex) ?: plans.firstOrNull()
                                val priceStr = selectedPlan?.priceTzs ?: "1,000"

                                Button(
                                    onClick = { startAutomaticPayment() },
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
                                        text = if (useSwahili) "Lipa TZS $priceStr Sasa" else "Pay TZS $priceStr Now",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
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
                                text = if (useSwahili) "Malipo Salama • Uthibitisho wa Kiotomatiki" else "Secure Payment • Automatic Verification",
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
