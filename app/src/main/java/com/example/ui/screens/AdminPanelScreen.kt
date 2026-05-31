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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.TournamentEntity
import com.example.data.database.UserEntity
import com.example.data.database.ScreenshotVerificationEntity
import com.example.ui.theme.*
import com.example.viewmodel.ArenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: ArenaViewModel,
    onBack: () -> Unit
) {
    val tournaments by viewModel.tournamentsState.collectAsState()
    val verifications by viewModel.verificationsState.collectAsState()
    val users by viewModel.allUsersState.collectAsState()

    var activeTab by remember { mutableStateOf("CREATE") } // "CREATE" vs "VERIFY" vs "USERS"

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCarbon, titleContentColor = TextPrimary),
                title = { Text("COMMAND COMMANDER", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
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
        ) {
            
            // Sub Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSlate)
                    .padding(vertical = 4.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdminTabButton(
                    text = "CREATE BATTLE",
                    isSelected = activeTab == "CREATE",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "CREATE" }
                )
                AdminTabButton(
                    text = "VERIFY PROOFS",
                    isSelected = activeTab == "VERIFY",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "VERIFY" }
                )
                AdminTabButton(
                    text = "PLAYERS BAN",
                    isSelected = activeTab == "USERS",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "USERS" }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (activeTab) {
                "CREATE" -> CreateTournamentsTab(
                    viewModel = viewModel,
                    tournaments = tournaments
                )
                "VERIFY" -> VerifyScoresTab(
                    viewModel = viewModel,
                    verifications = verifications,
                    tournaments = tournaments
                )
                "USERS" -> ManageUsersTab(
                    viewModel = viewModel,
                    users = users
                )
            }
        }
    }
}

@Composable
fun CreateTournamentsTab(
    viewModel: ArenaViewModel,
    tournaments: List<TournamentEntity>
) {
    var title by remember { mutableStateOf("") }
    var entryFee by remember { mutableStateOf("") }
    var prizePool by remember { mutableStateOf("") }
    var mapType by remember { mutableStateOf("Bermuda") }
    var matchType by remember { mutableStateOf("Solo") }
    var slots by remember { mutableStateOf("48") }

    val maps = listOf("Bermuda", "Kalahari", "Purgatory", "Clash Squad")
    val matchTypes = listOf("Solo", "Duo", "Squad")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, BorderNeon, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "NEW TOURNAMENT DOCKET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonOrange,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tournament Title (e.g. Bermuda Sunday Cup)") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_title_field"),
                        colors = getTextFieldColors(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = entryFee,
                            onValueChange = { entryFee = it },
                            label = { Text("Entry Fee (₹)") },
                            modifier = Modifier.weight(1f).testTag("admin_fee_field"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = prizePool,
                            onValueChange = { prizePool = it },
                            label = { Text("Prize Pool (₹)") },
                            modifier = Modifier.weight(1f).testTag("admin_prize_field"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    // Map selection row
                    Column {
                        Text("SELECT MAP GRID", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            maps.forEach { map ->
                                val selected = mapType == map
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (selected) NeonOrange else CyberSlateElevated),
                                    modifier = Modifier.weight(1f).clickable { mapType = map },
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = map,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.Black else TextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Mode selection row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MATCH MODE", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                matchTypes.forEach { mtype ->
                                        val selected = matchType == mtype
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (selected) NeonOrange else CyberSlateElevated),
                                            modifier = Modifier.weight(1f).clickable { matchType = mtype },
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = mtype,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.Black else TextSecondary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                            )
                                        }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = slots,
                            onValueChange = { slots = it },
                            label = { Text("Total Slots") },
                            modifier = Modifier.weight(0.5f).padding(top = 14.dp).testTag("admin_slots_field"),
                            colors = getTextFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = {
                            val fee = entryFee.toDoubleOrNull() ?: 0.0
                            val prize = prizePool.toDoubleOrNull() ?: 0.0
                            val maxSlots = slots.toIntOrNull() ?: 48
                            if (title.isBlank()) {
                                viewModel.triggerToast("Provide a valid tournament title!")
                            } else {
                                viewModel.adminCreateTournament(
                                    title = title,
                                    entryFee = fee,
                                    prizePool = prize,
                                    mapType = mapType,
                                    matchType = matchType,
                                    totalSlots = maxSlots,
                                    startTimeEpoch = System.currentTimeMillis() + (2 * 60 * 60 * 1000) // Default 2 hours ahead
                                )
                                title = ""
                                entryFee = ""
                                prizePool = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                        modifier = Modifier.fillMaxWidth().testTag("admin_submit_bracket_btn"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("LAUNCH NEW BRACKET BATTLE", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        item {
            Text(
                text = "ACTIVE LINEUPS ROOM MANAGEMENT",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = TextPrimary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(tournaments.filter { it.status != "COMPLETED" }) { tour ->
            var rmId by remember(tour.id) { mutableStateOf(tour.roomId ?: "") }
            var rmPass by remember(tour.id) { mutableStateOf(tour.roomPassword ?: "") }

            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSlate),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, BorderNeon, RoundedCornerShape(8.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tour.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        IconButton(onClick = { viewModel.adminDeleteTournament(tour.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = HotRed)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = rmId,
                            onValueChange = { rmId = it },
                            label = { Text("Room ID") },
                            modifier = Modifier.weight(1f).testTag("room_id_field_${tour.id}"),
                            colors = getTextFieldColors(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = rmPass,
                            onValueChange = { rmPass = it },
                            label = { Text("Password") },
                            modifier = Modifier.weight(1f).testTag("room_password_field_${tour.id}"),
                            colors = getTextFieldColors(),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = { viewModel.adminSetRoomDetails(tour.id, rmId, rmPass) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("action_room_update_${tour.id}"),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("DISPATCH ROOM ID & PASSWORD LIVE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun VerifyScoresTab(
    viewModel: ArenaViewModel,
    verifications: List<ScreenshotVerificationEntity>,
    tournaments: List<TournamentEntity>
) {
    val pendingVerifications = verifications.filter { it.status == "PENDING" }

    if (pendingVerifications.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No pending scoreboard verifications to check.", color = TextSecondary, fontSize = 13.sp)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(pendingVerifications) { verify ->
                val tourTitle = tournaments.find { it.id == verify.tournamentId }?.title ?: "#${verify.tournamentId} Arena"
                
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
                            Column {
                                Text(
                                    text = verify.username,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "UID: ${verify.userUid.takeLast(6)}",
                                    fontSize = 10.sp,
                                    color = NeonOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Card(colors = CardDefaults.cardColors(containerColor = CyberSlateElevated)) {
                                Text(
                                    text = "PENDING CERT",
                                    color = NeonYellow,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = BorderNeon)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Match: $tourTitle", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column {
                                Text("CLAIMED KILLS", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("${verify.kills} Kills", fontSize = 14.sp, color = NeonOrange, fontWeight = FontWeight.Black)
                            }
                            Column {
                                Text("SURVIVAL POSITION", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("Rank #${verify.position}", fontSize = 14.sp, color = NeonGreen, fontWeight = FontWeight.Black)
                            }
                            Column {
                                Text("LOBBY PROOF FILE", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Image Shot", fontSize = 12.sp, color = TextSecondary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.adminRejectProof(verify.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberSlateElevated),
                                modifier = Modifier.weight(1f).testTag("action_reject_verify_${verify.id}"),
                                border = BorderStroke(1.dp, HotRed),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Reject", tint = HotRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("REJECT PROOF", color = HotRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { viewModel.adminApproveProof(verify.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                modifier = Modifier.weight(1f).testTag("action_approve_verify_${verify.id}"),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "Approve", tint = Color.Black, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("APPROVE & PAY", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageUsersTab(
    viewModel: ArenaViewModel,
    users: List<UserEntity>
) {
    if (users.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No registered users inside database yet.", color = TextSecondary)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(users) { player ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSlate),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = player.username,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (player.isBanned) HotRed else Color.White
                                )
                                if (player.isBanned) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Card(colors = CardDefaults.cardColors(containerColor = HotRed.copy(alpha = 0.2f))) {
                                        Text("BANNED", color = HotRed, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text("Free Fire UID: ${player.freeFireUid}", fontSize = 11.sp, color = TextSecondary)
                            Text("Wallet Cash: ₹${"%.2f".format(player.walletBalance)} | Rating: ${player.rankPoints} RP", fontSize = 11.sp, color = TextSecondary)
                        }

                        Button(
                            onClick = { viewModel.adminToggleUserBan(player.uid, !player.isBanned) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (player.isBanned) NeonGreen.copy(alpha = 0.15f) else HotRed.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (player.isBanned) NeonGreen else HotRed),
                            modifier = Modifier.testTag("action_toggle_ban_${player.uid}")
                        ) {
                            Text(
                                text = if (player.isBanned) "RE-INSTATE" else "SUSPEND",
                                color = if (player.isBanned) NeonGreen else HotRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTabButton(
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
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.Black else TextSecondary
        )
    }
}
