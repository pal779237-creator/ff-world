package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: ArenaViewModel,
    userUid: String
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Observe payment count to rotate active QR code (each 10 payments)
    val globalPaymentCount by viewModel.globalPaymentCountState.collectAsState()
    
    // Choose active QR Code in loop (0-9: QR1, 10-19: QR2, 20-29: QR1, ...)
    val qrGroupIndex = (globalPaymentCount / 10) % 2
    val qrImageRes = if (qrGroupIndex == 0) R.drawable.img_qr_one else R.drawable.img_qr_two
    val qrTitle = if (qrGroupIndex == 0) "MERCANTILE CHANNELS (BIRDFLY)" else "GPAY / PHONEPE SECTOR (SECURE)"
    val upiAddress = if (qrGroupIndex == 0) "firebattle.bird@upi" else "firebattle.gpay@upi"

    var utrInput by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberCarbon)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Premium header
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonOrange.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔒 PRE-COMPAT ACTIVATION",
                        color = NeonOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ACTIVATE CHAMPION PASS (₹10)",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "To access battles and prevent bots, a visual verification activation is mandatory. Simply scan screen active QR below, pay ₹10, and put your UTR.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Active QR Display
            Text(
                text = "ACTIVE GATEWAY PIPELINE",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = qrTitle,
                color = NeonGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(2.dp, BorderNeon, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = qrImageRes),
                    contentDescription = "Active Payment QR Code",
                    modifier = Modifier.fillMaxSize().testTag("activation_qr_img"),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Copy UPI address bar
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlateElevated),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .clickable {
                        clipboardManager.setText(AnnotatedString(upiAddress))
                        viewModel.triggerToast("UPI ID Copied: $upiAddress")
                    }
                    .testTag("copy_upi_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = NeonOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "UPI: $upiAddress",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "(TAB TO COPY)",
                        color = NeonOrange,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input Form
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ENTER 12-DIGIT TRANSACTION UTR",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    OutlinedTextField(
                        value = utrInput,
                        onValueChange = { input -> 
                            if (input.length <= 12 && input.all { it.isDigit() }) {
                                utrInput = input
                            }
                        },
                        label = { Text("UTR / Ref Number") },
                        placeholder = { Text("e.g. 611295847361") },
                        leadingIcon = { Icon(Icons.Default.Pin, contentDescription = "UTR", tint = NeonOrange) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("utr_activation_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonOrange,
                            unfocusedBorderColor = BorderNeon,
                            focusedLabelColor = NeonOrange,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = CyberSlateElevated,
                            unfocusedContainerColor = CyberSlateElevated
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isVerifying) {
                        CircularProgressIndicator(
                            color = NeonOrange, 
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(24.dp)
                        )
                    } else {
                        Button(
                            onClick = {
                                if (utrInput.length != 12) {
                                    viewModel.triggerToast("Please enter a valid 12-digit UTR number!")
                                } else {
                                    isVerifying = true
                                    viewModel.activateSubscriptionSemiAuto(userUid, utrInput) { success ->
                                        isVerifying = false
                                        if (success) {
                                            utrInput = ""
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verify_activate_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "VERIFY PAYMENT & UNLOCK APP",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout escape button
            TextButton(
                onClick = { viewModel.handleLogout() },
                modifier = Modifier.testTag("activation_logout_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Logout, contentDescription = "Exit", tint = HotRed, modifier = Modifier.size(16.dp))
                    Text(text = "CANCEL & SIGN OUT", color = HotRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
