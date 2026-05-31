package com.example.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: ArenaViewModel
) {
    var isSignUp by remember { mutableStateOf(false) }
    
    // Form States
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var freeFireUid by remember { mutableStateOf("") }
    var referredBy by remember { mutableStateOf("") }
    
    // Auth Mode states
    var useSmsOtp by remember { mutableStateOf(false) }
    var phoneNo by remember { mutableStateOf("") }
    var smsOtpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberCarbon)
            .verticalScroll(scrollState)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Header Gaming Title
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(NeonOrange.copy(alpha = 0.1f))
                    .border(1.dp, NeonOrange, RoundedCornerShape(8.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FIREBATTLE",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonOrange,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = "• ARENA CHAMPIONS •",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))

            // Sub title info label
            Text(
                text = if (isSignUp) "CREATE COMBAT PROFILE" else "ACCESS CHAMPION CONTROL",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Dynamic Form Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderNeon, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    
                    // Auth Mode tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TabButton(
                            text = "LOGIN",
                            isSelected = !isSignUp,
                            modifier = Modifier.weight(1f),
                            onClick = { isSignUp = false }
                        )
                        TabButton(
                            text = "SIGN UP",
                            isSelected = isSignUp,
                            modifier = Modifier.weight(1f),
                            onClick = { isSignUp = true }
                        )
                    }

                    if (!isSignUp && useSmsOtp) {
                        // Phone OTP Login Mode
                        Text(
                            text = "Phone Number OTP Authentication",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        
                        OutlinedTextField(
                            value = phoneNo,
                            onValueChange = { phoneNo = it },
                            label = { Text("Phone Number (e.g. +91...)") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("phone_input"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )

                        if (isOtpSent) {
                            OutlinedTextField(
                                value = smsOtpCode,
                                onValueChange = { smsOtpCode = it },
                                label = { Text("4-Digit OTP Code") },
                                leadingIcon = { Icon(Icons.Default.Message, contentDescription = "OTP") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .testTag("otp_input"),
                                colors = getTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }

                        Button(
                            onClick = {
                                if (!isOtpSent) {
                                    if (phoneNo.length >= 10) {
                                        isOtpSent = true
                                        viewModel.triggerToast("OTP dispatched to $phoneNo!")
                                    } else {
                                        viewModel.triggerToast("Please enter a valid phone number.")
                                    }
                                } else {
                                    if (smsOtpCode == "1234" || smsOtpCode == "8888" || smsOtpCode.length == 4) {
                                        val mockEmail = "phone_${phoneNo.takeLast(4)}@firebattle.com"
                                        val mockUser = "Player_${phoneNo.takeLast(4)}"
                                        viewModel.handleLogin(mockEmail, mockUser, "FF" + phoneNo.takeLast(6), null)
                                    } else {
                                        viewModel.triggerToast("Invalid OTP code. Try '1234' for quick guest access.")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("phone_otp_submit_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isOtpSent) "VERIFY & SIGN IN" else "DISPATCH OTP SMS",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Or, sign in via account credentials",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { useSmsOtp = false }
                        )

                    } else {
                        // Standard Email Login / Register Mode
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("email_input"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true
                        )

                        if (isSignUp) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Gamertag / Username") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("username_input"),
                                colors = getTextFieldColors(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = freeFireUid,
                                onValueChange = { freeFireUid = it },
                                label = { Text("Free Fire UID (8-12 digits)") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "FF UID") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("ff_uid_input"),
                                colors = getTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = referredBy,
                                onValueChange = { referredBy = it },
                                label = { Text("Referral / Promo Code (Optional)") },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = "Referral") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 20.dp)
                                    .testTag("referral_code_input"),
                                colors = getTextFieldColors(),
                                singleLine = true
                            )
                        }

                        Button(
                            onClick = {
                                if (isSignUp) {
                                    if (email.isBlank() || username.isBlank() || freeFireUid.isBlank()) {
                                        viewModel.triggerToast("Please provide all required credentials.")
                                    } else if (freeFireUid.length < 8) {
                                        viewModel.triggerToast("Free Fire UID details should contain 8-12 digits.")
                                    } else {
                                        viewModel.handleLogin(email, username, freeFireUid, referredBy)
                                    }
                                } else {
                                    if (email.isBlank()) {
                                        viewModel.triggerToast("Please enter email to log in.")
                                    } else {
                                        // login as existing or trigger registration flow
                                        val tempUser = "User_" + email.takeBefore("@")
                                        viewModel.handleLogin(email, tempUser, "FF" + email.hashCode().toString().takeLast(6), null)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_submit_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isSignUp) "REGISTER & JOIN ARENA" else "SECURE SYSTEM ENGAGE",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (!isSignUp) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Or, authenticate using OTP SMS",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { useSmsOtp = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Simulated Quick Google login
                    Button(
                        onClick = {
                            val suffix = (1000..9999).random()
                            viewModel.handleLogin(
                                "google_combat_$suffix@gmail.com",
                                "Raider_$suffix",
                                "FF" + (55500000..55599999).random().toString(),
                                null
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSlateElevated),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_auth_btn")
                            .border(1.dp, BorderNeon, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = "Google",
                                tint = NeonBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("QUICK GUEST GOOGLE LOGIN", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
            
            // Rules indicator logo
            Text(
                text = "Secure Sandbox Sandbox Mode • All Rights Reserved",
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) NeonOrange else CyberSlateElevated)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.Black else TextSecondary
        )
    }
}

fun String.takeBefore(char: String): String {
    val idx = indexOf(char)
    return if (idx == -1) this else substring(0, idx)
}

@Composable
fun getTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonOrange,
    unfocusedBorderColor = BorderNeon,
    focusedLabelColor = NeonOrange,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = NeonOrange
)
