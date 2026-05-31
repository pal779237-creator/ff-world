package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.database.TransactionEntity
import com.example.data.database.UserEntity
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: ArenaViewModel,
    user: UserEntity,
    onBack: () -> Unit
) {
    val transactions by viewModel.observeWalletLogs(user.uid).collectAsState(initial = emptyList())

    // Forms
    var amountInput by remember { mutableStateOf("") }
    var promoInput by remember { mutableStateOf("") }
    var upiInput by remember { mutableStateOf("") }
    
    var showQrPanel by remember { mutableStateOf(false) }
    var userUtrInput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    
    // Global payment count used to alternate/rotate the active QR code every 10 payments
    val globalPaymentCount by viewModel.globalPaymentCountState.collectAsState()
    
    val presetAmounts = listOf("50", "100", "200", "500")

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCarbon, titleContentColor = TextPrimary),
                title = { Text("WALLET VAULT", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberCarbon)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Balance Board
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .border(1.dp, NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(NeonGreen.copy(alpha = 0.05f), CyberSlate)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Secure",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SECURE WALLET BALANCE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGreen,
                                    letterSpacing = 1.5.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Text(
                                text = "₹${"%.2f".format(user.walletBalance)}",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.testTag("wallet_balance_value")
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = BorderNeon, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("PROFIT WON", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text("₹${"%.2f".format(user.earnings)}", fontSize = 14.sp, color = NeonYellow, fontWeight = FontWeight.ExtraBold)
                                }
                                Box(modifier = Modifier.width(1.dp).height(24.dp).background(BorderNeon))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("RANK RATING", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text("${user.rankPoints} RP", fontSize = 14.sp, color = NeonBlue, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Promo Codes
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("APPLY PROMO / GIFT CODES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Use code 'FIRE50' or 'BOOYAH20' to receive free cash instantly!", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 10.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = promoInput,
                                onValueChange = { promoInput = it },
                                label = { Text("Promo Code (e.g. FIRE50)") },
                                modifier = Modifier.weight(1f).testTag("promo_code_input"),
                                colors = getTextFieldColors(),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    viewModel.applyPromoCode(promoInput)
                                    promoInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                                modifier = Modifier.height(52.dp).testTag("apply_promo_btn"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("APPLY", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Refill Cash Panel
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("REFILL FUNDS ONLINE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        
                        if (showQrPanel) {
                            val amount = amountInput.toDoubleOrNull() ?: 0.0
                            val qrGroupIndex = (globalPaymentCount / 10) % 2
                            val qrImageRes = if (qrGroupIndex == 0) R.drawable.img_qr_one else R.drawable.img_qr_two
                            val qrTitle = if (qrGroupIndex == 0) "MERCANTILE CHANNELS (BIRDFLY)" else "GPAY / PHONEPE SECTOR (SECURE)"
                            val upiAddress = if (qrGroupIndex == 0) "firebattle.bird@upi" else "firebattle.gpay@upi"

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "DEPOSIT AMOUNT: ₹${"%.2f".format(amount)}",
                                color = NeonYellow,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Scan QR below to pay or copy the UPI ID",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // QR Image Box
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .align(Alignment.CenterHorizontally)
                                    .border(1.dp, BorderNeon, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = qrImageRes),
                                    contentDescription = "Active Payment QR Code",
                                    modifier = Modifier.fillMaxSize().testTag("deposit_qr_img"),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Active QR: $qrTitle",
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Copy UPI Bar
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberSlateElevated)
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(upiAddress))
                                        viewModel.triggerToast("UPI Address Copied: $upiAddress")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .testTag("deposit_copy_upi_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = NeonOrange, modifier = Modifier.size(12.dp))
                                    Text("UPI: $upiAddress", color = Color.White, fontSize = 9.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                    Text("(COPY)", color = NeonOrange, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // UTR Field
                            OutlinedTextField(
                                value = userUtrInput,
                                onValueChange = { input ->
                                    if (input.length <= 12 && input.all { it.isDigit() }) {
                                        userUtrInput = input
                                    }
                                },
                                label = { Text("12-Digit Payment UTR Number") },
                                placeholder = { Text("e.g. 611295847361") },
                                leadingIcon = { Icon(Icons.Default.Pin, contentDescription = "UTR") },
                                modifier = Modifier.fillMaxWidth().testTag("deposit_utr_input"),
                                colors = getTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { 
                                        showQrPanel = false 
                                        userUtrInput = ""
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderNeon),
                                    modifier = Modifier.weight(1f).height(44.dp).testTag("cancel_deposit_btn"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("CANCEL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        if (userUtrInput.length != 12) {
                                            viewModel.triggerToast("Please enter a valid 12-digit reference UTR!")
                                        } else {
                                            viewModel.depositFundsSemiAuto(user.uid, amount, userUtrInput) { success ->
                                                if (success) {
                                                    showQrPanel = false
                                                    userUtrInput = ""
                                                    amountInput = ""
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                    modifier = Modifier.weight(1.5f).height(44.dp).testTag("verify_deposit_btn"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("VERIFY & DEPOSIT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text("Secure deposits are semi-automatic. Scan our rotating active QR, make payment, and supply the UTR for auto-deposits.", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 12.dp))
                            
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it },
                                label = { Text("Refill Amount (₹)") },
                                leadingIcon = { Icon(Icons.Default.AddCard, contentDescription = "Cash") },
                                modifier = Modifier.fillMaxWidth().testTag("refill_amount_input"),
                                colors = getTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                presetAmounts.forEach { preset ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CyberSlateElevated),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { amountInput = preset }
                                            .testTag("preset_amount_$preset"),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "+₹$preset",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonOrange,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val amount = amountInput.toDoubleOrNull()
                                    if (amount == null || amount <= 0) {
                                        viewModel.triggerToast("Provide numerical credits Refill Amount please!")
                                    } else {
                                        showQrPanel = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                modifier = Modifier.fillMaxWidth().testTag("confirm_deposit_btn"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("PROCEED TO SECURE QR REFILL", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            // Withdrawal Cashout Panel
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("INSTANT PAYOUT CASHOUT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Min: ₹50 • Sent instantly to your virtual UPI address.", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 12.dp))
                        
                        OutlinedTextField(
                            value = upiInput,
                            onValueChange = { upiInput = it },
                            label = { Text("UPI VPA (e.g. combat@upi)") },
                            leadingIcon = { Icon(Icons.Default.Send, contentDescription = "UPI") },
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_upi_input").padding(bottom = 10.dp),
                            colors = getTextFieldColors(),
                            singleLine = true
                        )

                        var withdrawAmount by remember { mutableStateOf("") }
                        OutlinedTextField(
                            value = withdrawAmount,
                            onValueChange = { withdrawAmount = it },
                            label = { Text("Payout Amount (₹)") },
                            leadingIcon = { Icon(Icons.Default.CurrencyExchange, contentDescription = "Amount") },
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val amount = withdrawAmount.toDoubleOrNull()
                                if (upiInput.isBlank() || amount == null || amount <= 0) {
                                    viewModel.triggerToast("Fill complete UPI and withdrawal amount details.")
                                } else {
                                    viewModel.requestWithdrawal(amount)
                                    withdrawAmount = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                            modifier = Modifier.fillMaxWidth().testTag("confirm_withdraw_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("INITIATE INSTANT WITHDRAWAL", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Transaction History Feed
            item {
                Text(
                    text = "TRANSACTION LOGS HISTORY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No recorded transactions yet. Fund wallet or join battles to log activity.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            } else {
                items(transactions) { log ->
                    TransactionHistoryRow(log = log)
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun TransactionHistoryRow(log: TransactionEntity) {
    val dateStr = remember(log.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }
    
    val isDeposit = log.amount > 0

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDeposit) NeonGreen.copy(alpha = 0.1f) else HotRed.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDeposit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = "TxType",
                        tint = if (isDeposit) NeonGreen else HotRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = log.description,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "$dateStr • Type: ${log.type}",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }
            
            Text(
                text = "${if (isDeposit) "+" else ""}₹${"%.2f".format(log.amount)}",
                fontSize = 14.sp,
                color = if (isDeposit) NeonGreen else HotRed,
                fontWeight = FontWeight.Black
            )
        }
    }
}
