package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.TournamentEntity
import com.example.data.database.UserEntity
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(
    viewModel: ArenaViewModel,
    tournamentId: Int,
    user: UserEntity,
    onBack: () -> Unit
) {
    val tournaments by viewModel.tournamentsState.collectAsState()
    val tournament = remember(tournaments, tournamentId) { tournaments.find { it.id == tournamentId } }

    val verifications by viewModel.verificationsState.collectAsState()
    val participants by viewModel.observeTournamentParticipants(tournamentId).collectAsState(initial = emptyList())

    // Score Proof Form States
    var killsInput by remember { mutableStateOf("") }
    var positionInput by remember { mutableStateOf("") }
    var screenshotUriOption by remember { mutableStateOf("ff_scoreboard_screen_capture_${(1000..9999).random()}.png") }
    
    // Countdown Timer State
    var timeRemainingText by remember { mutableStateOf("Calculating...") }

    // Observe particular user registration state
    val userParticipant = remember(participants) { participants.find { it.userUid == user.uid } }
    val userVerification = remember(verifications) { verifications.find { it.tournamentId == tournamentId && it.userUid == user.uid } }

    var selectedSectionTab by remember { mutableStateOf("DETAILS") } // "DETAILS" vs "CONTENDERS"

    LaunchedEffect(tournament) {
        val targetTime = tournament?.dateTimeEpoch ?: 0L
        while (true) {
            val now = System.currentTimeMillis()
            val diff = targetTime - now
            if (diff <= 0) {
                timeRemainingText = if (tournament?.status == "ONGOING") "MATCH LIVE NOW ☠️" else "MATCH COMPLETED 🏆"
            } else {
                val hours = diff / (60 * 60 * 1000)
                val minutes = (diff / (60 * 1000)) % 60
                val seconds = (diff / 1000) % 60
                timeRemainingText = String.format("%02dh : %02dm : %02ds", hours, minutes, seconds)
            }
            delay(1000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCarbon, titleContentColor = TextPrimary),
                title = { Text("FIGHT RADAR", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (tournament == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberCarbon),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonOrange)
            }
        } else {
            val currTournament = tournament!!
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberCarbon)
                    .padding(innerPadding)
            ) {
                // Main Header Poster
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSlate)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NeonOrange.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, NeonOrange)
                        ) {
                            Text(
                                text = currTournament.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NeonOrange,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = currTournament.matchType.uppercase() + " ARENA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currTournament.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Countdown Clock Panel
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberCarbon),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderNeon, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = "Time Left",
                                tint = NeonOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (currTournament.status == "UPCOMING") "STARTS IN" else "BATTLE STATUS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                                Text(
                                    text = timeRemainingText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (currTournament.status == "UPCOMING") NeonYellow else NeonOrange,
                                    modifier = Modifier.testTag("countdown_timer")
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSlateElevated)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionTabButton(
                        text = "INFO SHEET",
                        isSelected = selectedSectionTab == "DETAILS",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedSectionTab = "DETAILS" }
                    )
                    SectionTabButton(
                        text = "CO-COMBATANTS (${participants.size})",
                        isSelected = selectedSectionTab == "CONTENDERS",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedSectionTab = "CONTENDERS" }
                    )
                }

                if (selectedSectionTab == "CONTENDERS") {
                    // Contenders list section
                    if (participants.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No combatants checked-in yet. Be the first one!", color = TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(participants) { participant ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CyberSlate, RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "User",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = participant.username,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "Free Fire ID: ${participant.freeFireUid}",
                                                color = TextSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Text(
                                        text = participant.slotAllocated,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonOrange
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Main details section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Quick specifications cards
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SpecCard(label = "MAP GRID", value = currTournament.mapType, icon = Icons.Default.Map, modifier = Modifier.weight(1f))
                            SpecCard(label = "GAME MODE", value = currTournament.matchType, icon = Icons.Default.SportsEsports, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SpecCard(label = "ENTRY COST", value = if (currTournament.entryFee == 0.0) "FREE" else "₹${currTournament.entryFee.toInt()}", icon = Icons.Default.CurrencyExchange, modifier = Modifier.weight(1f))
                            SpecCard(label = "WIN POT", value = "₹${currTournament.prizePool.toInt()}", icon = Icons.Default.EmojiEvents, iconTint = NeonYellow, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Match Room Credentials Panel (Visible only to joined players when Live/Ongoing)
                        if (userParticipant != null) {
                            Text(
                                text = "WAR CONTROL & CREDENTIALS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonBlue,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CyberSlateElevated),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, NeonBlue.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "YOUR ACTIVE SLOT",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = userParticipant.slotAllocated,
                                            fontSize = 14.sp,
                                            color = NeonOrange,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider(color = BorderNeon, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (!currTournament.roomId.isNullOrBlank()) {
                                        // Room ID is available
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("FREE FIRE LOBBY ROOM ID", fontSize = 10.sp, color = TextSecondary)
                                                Text(
                                                    text = currTournament.roomId!!,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("LOBBY PASSWORD", fontSize = 10.sp, color = TextSecondary)
                                                Text(
                                                    text = currTournament.roomPassword ?: "N/A",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = NeonYellow
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Note: Copy credentials, open Free Fire Max, head to Custom Rooms and input details to check-in.",
                                            fontSize = 10.sp,
                                            color = NeonBlue,
                                            lineHeight = 14.sp
                                        )
                                    } else {
                                        // Upcoming / Credentials locked
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Lobby Room credentials will unlock here 15 mins before start time. Standby!",
                                                fontSize = 11.sp,
                                                color = TextSecondary,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(20.dp))

                            // Score submission Proof Board (Only if tournament is ONGOING or COMPLETED)
                            if (currTournament.status != "UPCOMING") {
                                Text(
                                    text = "SUBMIT SCOREBOARD PROOF",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGreen,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderNeon, RoundedCornerShape(10.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        if (userVerification != null) {
                                            // Already submitted scoreboard results
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column {
                                                    Text("Proved: Kills: ${userVerification!!.kills} | Survival Rank: #${userVerification!!.position}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    Text("Proof Log: ${userVerification!!.screenshotUri}", fontSize = 10.sp, color = TextSecondary)
                                                }
                                                val statusColor = when (userVerification!!.status) {
                                                    "APPROVED" -> NeonGreen
                                                    "REJECTED" -> HotRed
                                                    else -> NeonYellow
                                                }
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.15f))
                                                ) {
                                                    Text(
                                                        text = userVerification!!.status,
                                                        color = statusColor,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            // Forms to input kills & position
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                OutlinedTextField(
                                                    value = killsInput,
                                                    onValueChange = { killsInput = it },
                                                    label = { Text("Confirmed Kills Count") },
                                                    leadingIcon = { Icon(Icons.Default.FlashOn, contentDescription = "Kills") },
                                                    modifier = Modifier.fillMaxWidth().testTag("add_kills_field"),
                                                    colors = getTextFieldColors(),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true
                                                )

                                                OutlinedTextField(
                                                    value = positionInput,
                                                    onValueChange = { positionInput = it },
                                                    label = { Text("Final Position (e.g. 1 for Booyah!)") },
                                                    leadingIcon = { Icon(Icons.Default.MilitaryTech, contentDescription = "Rank") },
                                                    modifier = Modifier.fillMaxWidth().testTag("add_position_field"),
                                                    colors = getTextFieldColors(),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true
                                                )

                                                // Simulated image picker indicator (since we produce real Android code with simple flow, we choose simulator)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(CyberSlateElevated, RoundedCornerShape(6.dp))
                                                        .clickable { 
                                                            screenshotUriOption = "ff_screenshot_captured_${(1000..9999).random()}.png"
                                                            viewModel.triggerToast("Captured dynamic sandbox scoreboard screen photo!")
                                                        }
                                                        .padding(10.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Screenshot", tint = NeonGreen)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Text("Proof Screenshot Selector", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        Text(screenshotUriOption, fontSize = 9.sp, color = TextSecondary)
                                                    }
                                                }

                                                Button(
                                                    onClick = {
                                                        val kills = killsInput.toIntOrNull()
                                                        val pos = positionInput.toIntOrNull()
                                                        if (kills == null || pos == null || pos <= 0) {
                                                            viewModel.triggerToast("Complete score forms with valid numbers please!")
                                                        } else {
                                                            viewModel.submitScoreVerification(currTournament.id, kills, pos, screenshotUriOption)
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                                    modifier = Modifier.fillMaxWidth().testTag("submit_proof_button"),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text("SUBMIT VERIFICATION CERTIFICATE", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Joining Section
                            Text(
                                text = "CHECK IN TO FIGHT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonOrange,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderNeon, RoundedCornerShape(10.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    val slotsLeft = currTournament.totalSlots - currTournament.joinedSlots
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    ) {
                                        Text(
                                            text = "Slots Vacant: ",
                                            fontSize = 13.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "$slotsLeft Slots Available",
                                            fontSize = 13.sp,
                                            color = if (slotsLeft <= 5) HotRed else NeonGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (currTournament.status == "COMPLETED") {
                                        Text(
                                            text = "Match Completed. Sign-ups are closed.",
                                            color = HotRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    } else if (slotsLeft <= 0) {
                                        Text(
                                            text = "Lobby is completely FULL. Check other upcoming lists!",
                                            color = HotRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Button(
                                            onClick = { viewModel.joinTournament(currTournament.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("submit_join_tournament_btn"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.SportsEsports,
                                                    contentDescription = "Join",
                                                    tint = Color.White
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "JOIN BATTLE LOBBY (" + if (currTournament.entryFee == 0.0) "FREE" else "₹${currTournament.entryFee.toInt()}" + ")",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTabButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) NeonOrange else TextSecondary
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(NeonOrange)
            )
        }
    }
}

@Composable
fun SpecCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = NeonOrange
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSlate),
        modifier = modifier.border(1.dp, BorderNeon, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = label, fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                Text(
                    text = value,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
