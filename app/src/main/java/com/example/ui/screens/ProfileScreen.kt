package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.UserEntity
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ArenaViewModel,
    user: UserEntity,
    isAdminMode: Boolean,
    onToggleAdminMode: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCarbon, titleContentColor = TextPrimary),
                title = { Text("COMBAT PROFILE STATE", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberCarbon)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Major Profile Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderNeon, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(NeonOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.username.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = user.username,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.testTag("profile_username")
                    )

                    Text(
                        text = "FREE FIRE UID: ${user.freeFireUid}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonOrange,
                        modifier = Modifier.testTag("profile_ff_uid")
                    )
                }
            }

            // Stats Board Grid
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.SportsEsports, contentDescription = null, tint = NeonOrange)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("BATTLES", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("${user.matchCount}", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Black)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = NeonYellow)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("TOTAL KILLS", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("${user.kills}", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Black)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.MonetizationOn, contentDescription = null, tint = NeonGreen)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("TOTAL EARNINGS", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("₹${user.earnings.toInt()}", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }

            // Ranked Tier Level Up System
            val currentPoints = user.rankPoints
            val nextTierThreshold = when {
                currentPoints >= 2000 -> 3000
                currentPoints >= 1500 -> 2000
                currentPoints >= 1000 -> 1500
                currentPoints >= 600 -> 1000
                currentPoints >= 300 -> 600
                currentPoints >= 150 -> 300
                else -> 150
            }
            val previousTierThreshold = when {
                currentPoints >= 2000 -> 2000
                currentPoints >= 1500 -> 1500
                currentPoints >= 1000 -> 1000
                currentPoints >= 600 -> 600
                currentPoints >= 300 -> 300
                currentPoints >= 150 -> 150
                else -> 0
            }

            val range = nextTierThreshold - previousTierThreshold
            val filled = currentPoints - previousTierThreshold
            val progress = filled.toFloat() / range.coerceAtLeast(1)

            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, BorderNeon, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COMPETITIVE ARENA RANK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonYellow
                        )
                        Text(
                            text = getRankName(currentPoints).uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonYellow
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = NeonYellow,
                        trackColor = BorderNeon,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$currentPoints RP Secured",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Next Tier: $nextTierThreshold RP",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Referral Affiliate panel
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "AFFILIATE REFERRAL SYSTEM 💥",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Share your referral code with recruits! When they registers on-platform, both you and the combatant instant earn ₹15.00 cash bonus.",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberSlateElevated, RoundedCornerShape(6.dp))
                            .clickable {
                                viewModel.triggerToast("Affiliate code ${user.referralCode} copied to clipboard!")
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("YOUR AFFILIATE REF CODE", fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text(user.referralCode, fontSize = 16.sp, fontWeight = FontWeight.Black, color = NeonOrange)
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("COPY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonOrange)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = NeonOrange, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Admin Override Controller Panel Trigger
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isAdminMode) NeonOrange.copy(alpha = 0.05f) else CyberSlate),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isAdminMode) NeonOrange.copy(alpha = 0.4f) else BorderNeon,
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = if (isAdminMode) NeonOrange else NeonBlue,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ADMIN PRIVILEGE ACCESS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Toggle online to activate custom brackets creation, approve proofs, or moderate users list.",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Switch(
                        checked = isAdminMode,
                        onCheckedChange = {
                            onToggleAdminMode(it)
                            val status = if (it) "Elevated to Grid Commander Mode!" else "Closed commander console."
                            viewModel.triggerToast(status)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonOrange,
                            checkedTrackColor = NeonOrange.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = BorderNeon
                        ),
                        modifier = Modifier.testTag("admin_override_toggle")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Logout Action Card
            Button(
                onClick = { viewModel.handleLogout() },
                colors = ButtonDefaults.buttonColors(containerColor = HotRed),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("logout_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Logout, contentDescription = "Exit")
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("DISENGAGE SECURE COMBAT LINK", fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
