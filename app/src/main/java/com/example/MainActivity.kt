package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CyberCarbon
import com.example.viewmodel.ArenaViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize().background(CyberCarbon),
          color = CyberCarbon
        ) {
          val context = LocalContext.current
          val viewModel: ArenaViewModel = viewModel(factory = ArenaViewModel.Factory)
          val navController = rememberNavController()
          val currentUser by viewModel.currentUserState.collectAsState()

          var isAdminMode by remember { mutableStateOf(false) }

          // Observe custom general toast broadcasts
          LaunchedEffect(Unit) {
            viewModel.toastMessage.collect { msg ->
              Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
          }

          // Safe reactive navigation auth guards
          LaunchedEffect(currentUser) {
            val user = currentUser
            if (user == null) {
              navController.navigate("login") {
                popUpTo(0) { inclusive = true }
              }
            } else if (!user.isSubscribed) {
              navController.navigate("subscription") {
                popUpTo("login") { inclusive = true }
              }
            } else {
              // Automatically onboard to tournament grid when logged in
              navController.navigate("dashboard") {
                popUpTo("login") { inclusive = true }
              }
            }
          }

          NavHost(navController = navController, startDestination = "login") {
            composable("login") {
              LoginScreen(viewModel = viewModel)
            }

            composable("subscription") {
              val user = currentUser
              if (user != null) {
                SubscriptionScreen(
                  viewModel = viewModel,
                  userUid = user.uid
                )
              }
            }

            composable("dashboard") {
              val user = currentUser
              if (user != null) {
                DashboardNavHandler(
                  viewModel = viewModel,
                  user = user,
                  isAdminMode = isAdminMode,
                  onNavigateToDetails = { id -> navController.navigate("tournament_detail/$id") },
                  onNavigateToWallet = { navController.navigate("wallet") },
                  onNavigateToProfile = { navController.navigate("profile") },
                  onNavigateToNotifications = { navController.navigate("notifications") },
                  onNavigateToAdmin = { navController.navigate("admin") }
                )
              }
            }

            composable(
              route = "tournament_detail/{id}",
              arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
              val id = backStackEntry.arguments?.getInt("id") ?: 0
              val user = currentUser
              if (user != null) {
                TournamentDetailScreen(
                  viewModel = viewModel,
                  tournamentId = id,
                  user = user,
                  onBack = { navController.popBackStack() }
                )
              }
            }

            composable("wallet") {
              val user = currentUser
              if (user != null) {
                WalletScreen(
                  viewModel = viewModel,
                  user = user,
                  onBack = { navController.popBackStack() }
                )
              }
            }

            composable("profile") {
              val user = currentUser
              if (user != null) {
                ProfileScreen(
                  viewModel = viewModel,
                  user = user,
                  isAdminMode = isAdminMode,
                  onToggleAdminMode = { isAdminMode = it },
                  onBack = { navController.popBackStack() }
                )
              }
            }

            composable("notifications") {
              val user = currentUser
              if (user != null) {
                NotificationsScreen(
                  viewModel = viewModel,
                  userUid = user.uid,
                  onBack = { navController.popBackStack() }
                )
              }
            }

            composable("admin") {
              AdminPanelScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
              )
            }
          }
        }
      }
    }
  }
}

@androidx.compose.runtime.Composable
fun DashboardNavHandler(
  viewModel: ArenaViewModel,
  user: com.example.data.database.UserEntity,
  isAdminMode: Boolean,
  onNavigateToDetails: (Int) -> Unit,
  onNavigateToWallet: () -> Unit,
  onNavigateToProfile: () -> Unit,
  onNavigateToNotifications: () -> Unit,
  onNavigateToAdmin: () -> Unit
) {
  Box(modifier = Modifier.fillMaxSize()) {
    DashboardScreen(
      viewModel = viewModel,
      user = user,
      onNavigateToDetails = onNavigateToDetails,
      onNavigateToWallet = onNavigateToWallet,
      onNavigateToProfile = onNavigateToProfile,
      onNavigateToNotifications = onNavigateToNotifications
    )

    // Floating Admin quick shortcut if expanded
    if (isAdminMode) {
      FloatingActionButton(
        onClick = onNavigateToAdmin,
        containerColor = com.example.ui.theme.NeonOrange,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(bottom = 24.dp, end = 24.dp)
          .testTag("admin_floating_shortcut_btn")
      ) {
        Icon(
          imageVector = Icons.Default.AdminPanelSettings,
          contentDescription = "Admin Cockpit",
          tint = Color.White
        )
      }
    }
  }
}

// Quick type alias helper matching
typealias Color = androidx.compose.ui.graphics.Color
