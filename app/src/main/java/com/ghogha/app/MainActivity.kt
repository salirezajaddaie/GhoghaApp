package com.ghogha.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.ui.screens.*
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

class MainActivity : ComponentActivity() {
    private val vm: GhoghaViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied */ }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onStop() {
        super.onStop()
        vm.onAppBackgrounded()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GhoghaTheme {
                    GhoghaAppRoot(
                        vm = vm,
                        onRequestPermission = { requestNotifPermission() }
                    )
                }
            }
        }
    }
}

@Composable
private fun GhoghaAppRoot(
    vm: GhoghaViewModel,
    onRequestPermission: () -> Unit
) {
    val state by vm.state.collectAsState()
    val toast by vm.toastMessage.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    if (!state.onboardingCompleted) {
        OnboardingScreen(
            onRequestNotificationPermission = onRequestPermission,
            onComplete = { name, strict, goal, prefs ->
                vm.completeOnboarding(name, strict, goal, prefs)
            }
        )
        return
    }

    Scaffold(
        containerColor = ObsidianBg,
        bottomBar = {
            NavigationBar(containerColor = CardBg) {
                val tabs = listOf(
                    Triple("تمرکز", Icons.Default.Timer, 0),
                    Triple("فرمانده", Icons.Default.Chat, 1),
                    Triple("ماهانه", Icons.Default.CalendarMonth, 2),
                    Triple("دروس", Icons.Default.CheckCircle, 3),
                    Triple("نوتیف", Icons.Default.Notifications, 4)
                )
                tabs.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonEmerald,
                            selectedTextColor = NeonEmerald,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = NeonEmerald.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> FocusScreen(vm)
                1 -> CoachScreen(vm, onJumpToFocus = { selectedTab = 0 })
                2 -> MonthlyScreen(vm)
                3 -> SubjectsTasksScreen(vm)
                4 -> NotificationSettingsScreen(vm, onRequestPermission)
            }

            // Floating Toast
            if (toast != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xEE1E293B))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(toast ?: "", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
