package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.TournamentEntity
import com.example.data.database.UserEntity
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ArenaViewModel,
    user: UserEntity,
    onNavigateToDetails: (Int) -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val tournaments by viewModel.tournamentsState.collectAsState()
    
    var selectedMapFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All") }
    val mapOptions = listOf("All", "Bermuda", "Kalahari", "Purgatory")
    val typeOptions = listOf("All", "Solo", "Duo", "Squad")

    val filteredTournaments = tournaments.filter { tournament ->
        val matchesMap = selectedMapFilter == "All" || tournament.mapType.equals(selectedMapFilter, ignoreCase = true)
        val matchesType = selectedTypeFilter == "All" || tournament.matchType.equals(selectedTypeFilter, ignoreCase = true)
        matchesMap && matchesType
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberCarbon,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NeonOrange)
                                .clickable { onNavigateToProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.username.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        
                        Column {
                            Text(
                                text = user.username,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Rank",
                                    tint = NeonYellow,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = getRankName(user.rankPoints),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NeonYellow
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Wallet quick action
                    Card(
                        onClick = onNavigateToWallet,
                        colors = CardDefaults.cardColors(containerColor = CyberSlateElevated),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("wallet_balance_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet",
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "₹${"%.2f".format(user.walletBalance)}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bell notifications icon
                    IconButton(
                        onClick = onNavigateToNotifications,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = NeonOrange
                        )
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
                .padding(horizontal = 16.dp)
        ) {
            // App Banner - Daily bounty alert
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSlate)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonOrange.copy(alpha = 0.2f), CyberSlate)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Flash",
                                tint = NeonOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BATTLEFIELD ACTIVE",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = NeonOrange,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Claim your Free Cash by spinning daily! Win prizes, complete lobbies & dominate the leaderboards.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.claimDailyReward() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("claim_daily_bounty_btn")
                        ) {
                            Text("CLAIM BREAD (₹5)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Ongoing Section Headline
            val ongoingMatches = tournaments.filter { it.status == "ONGOING" }
            if (ongoingMatches.isNotEmpty()) {
                Text(
                    text = "LIVE ONGOING MATCHES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = NeonBlue,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                )

                LazyColumn(
                    modifier = Modifier.heightIn(max = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ongoingMatches) { match ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberSlate)
                                .border(1.dp, NeonBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .clickable { onNavigateToDetails(match.id) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = match.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Map: ${match.mapType} | Mode: ${match.matchType}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NeonBlue.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(NeonBlue)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LIVE NOW",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = NeonBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Headers & Filters Area
            Text(
                text = "UPCOMING ARENAS",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
            )

            // Map Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mapOptions.forEach { filter ->
                    val isSelected = selectedMapFilter == filter
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) NeonOrange else CyberSlate
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedMapFilter = filter }
                            .testTag("filter_map_$filter"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = filter,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        )
                    }
                }
            }

            // Mode Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                typeOptions.forEach { filter ->
                    val isSelected = selectedTypeFilter == filter
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) NeonOrange else CyberSlate
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTypeFilter = filter }
                            .testTag("filter_mode_$filter"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = filter,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        )
                    }
                }
            }

            // Tournament list representation
            if (filteredTournaments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "No Matches",
                            tint = TextSecondary,
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No tournaments in matching criteria.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTournaments) { tournament ->
                        TournamentCard(
                            tournament = tournament,
                            onClick = { onNavigateToDetails(tournament.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    onClick: () -> Unit
) {
    val progress = tournament.joinedSlots.toFloat() / tournament.totalSlots.coerceAtLeast(1)
    val isUpcoming = tournament.status == "UPCOMING"
    val isCompleted = tournament.status == "COMPLETED"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CyberSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isCompleted) BorderNeon else NeonOrange.copy(alpha = 0.15f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Game version and mode
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Gamepad,
                        contentDescription = "Controller",
                        tint = NeonOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${tournament.gameVersion} • ${tournament.matchType}",
                        fontSize = 10.sp,
                        color = NeonOrange,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Map pill
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlateElevated),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = tournament.mapType,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Title
            Text(
                text = tournament.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Date / Time Epoch Representation
            val dateFormatted = remember(tournament.dateTimeEpoch) {
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                sdf.format(Date(tournament.dateTimeEpoch))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Time",
                    tint = TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dateFormatted,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            // Stats row (Entry Fee and Prize Pool)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSlateElevated, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ENTRY FEE", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (tournament.entryFee == 0.0) "FREE" else "₹${tournament.entryFee.toInt()}",
                        color = if (tournament.entryFee == 0.0) NeonGreen else Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("PRIZE POOL", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(
                        text = "₹${tournament.prizePool.toInt()}",
                        color = NeonYellow,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Participant slots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SLOTS FILLED: ${tournament.joinedSlots}/${tournament.totalSlots}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                val percentage = (progress * 100).toInt()
                Text(
                    text = "$percentage% Full",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (percentage >= 100) HotRed else NeonOrange
                )
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (progress >= 1f) HotRed else NeonOrange,
                trackColor = BorderNeon,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action tags under completed vs upcoming
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isCompleted) {
                    Text(
                        text = "Winner: ${tournament.winnerUsername ?: "N/A"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonYellow
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (tournament.status == "ONGOING") "VIEW LIVE CONTROL" else "VIEW FIGHT DETAILS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tournament.status == "ONGOING") NeonBlue else NeonOrange
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Details",
                            tint = if (tournament.status == "ONGOING") NeonBlue else NeonOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

// Global utility for rank points representation
fun getRankName(points: Int): String {
    return when {
        points >= 2000 -> "Grandmaster ⭐"
        points >= 1500 -> "Heroic 💀"
        points >= 1000 -> "Diamond 💎"
        points >= 600 -> "Platinum 🛡️"
        points >= 300 -> "Gold 🏆"
        points >= 150 -> "Silver 🎯"
        else -> "Bronze"
    }
}
